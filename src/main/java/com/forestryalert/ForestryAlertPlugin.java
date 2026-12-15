package com.forestryalert;

import com.google.inject.Provides;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import javax.inject.Inject;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameObject;
import net.runelite.api.GameState;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.CommandExecuted;
import net.runelite.api.events.GameObjectDespawned;
import net.runelite.api.events.GameObjectSpawned;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.NpcSpawned;
import net.runelite.client.Notifier;
import net.runelite.client.chat.ChatColorType;
import net.runelite.client.chat.ChatMessageBuilder;
import net.runelite.client.chat.ChatMessageManager;
import net.runelite.client.chat.QueuedMessage;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

@Slf4j
@PluginDescriptor(
	name = "Forestry Event Alert",
	description = "Plays a sound and flashes/highlights the screen when a Forestry event appears near you",
	tags = {"forestry", "woodcutting", "event", "alert", "notification", "sound", "flash"}
)
public class ForestryAlertPlugin extends Plugin
{
	private static final String TEST_COMMAND = "forestryalert";
	private static final String IDLE_TEST_COMMAND = "forestryidle";

	@Inject
	private Client client;

	@Inject
	private ForestryAlertConfig config;

	@Inject
	private Notifier notifier;

	@Inject
	private ChatMessageManager chatMessageManager;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private AlertSoundPlayer soundPlayer;

	@Inject
	private ScreenFlashOverlay flashOverlay;

	@Inject
	private EventHighlightOverlay highlightOverlay;

	@Inject
	private EventBannerOverlay bannerOverlay;

	/**
	 * NPCs and game objects currently in the scene, grouped by the Forestry event they belong to.
	 */
	@Getter(AccessLevel.PACKAGE)
	private final Map<ForestryEvent, Set<Object>> activeEvents = new EnumMap<>(ForestryEvent.class);

	/**
	 * When each event type was last seen leaving the scene, used to avoid re-alerting after a loading screen.
	 */
	private final Map<ForestryEvent, Long> lastSeen = new EnumMap<>(ForestryEvent.class);

	/**
	 * Events that alerted recently, most recent last, and when. Read by the banner overlay.
	 */
	@Getter(AccessLevel.PACKAGE)
	private final Map<ForestryEvent, Long> recentAlerts = Collections.synchronizedMap(new LinkedHashMap<>());

	/**
	 * When the player was last seen with a woodcutting animation.
	 */
	private long lastChopMillis;

	/**
	 * True while the player has been chopping and the idle alert hasn't fired yet.
	 */
	private boolean idleArmed;

	@Provides
	ForestryAlertConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(ForestryAlertConfig.class);
	}

	@Override
	protected void startUp()
	{
		overlayManager.add(flashOverlay);
		overlayManager.add(highlightOverlay);
		overlayManager.add(bannerOverlay);
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(flashOverlay);
		overlayManager.remove(highlightOverlay);
		overlayManager.remove(bannerOverlay);
		activeEvents.clear();
		lastSeen.clear();
		recentAlerts.clear();
		flashOverlay.stop();
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		GameState state = event.getGameState();
		if (state == GameState.LOGIN_SCREEN || state == GameState.HOPPING)
		{
			// New world (or logged out): everything is fresh, so any event seen next deserves an alert.
			activeEvents.clear();
			lastSeen.clear();
			recentAlerts.clear();
			flashOverlay.stop();
			idleArmed = false;
		}
	}

	@Subscribe
	public void onGameTick(GameTick tick)
	{
		Player player = client.getLocalPlayer();
		if (player == null)
		{
			return;
		}

		long now = System.currentTimeMillis();
		if (WoodcuttingAnimations.CHOPPING.contains(player.getAnimation()))
		{
			lastChopMillis = now;
			idleArmed = true;
			return;
		}

		if (!idleArmed || now - lastChopMillis < config.idleDelay() * 1000L)
		{
			return;
		}

		// Fire at most once per chopping session.
		idleArmed = false;
		if (config.idleAlert() && !(config.idlePauseDuringEvents() && anyEnabledEventActive()))
		{
			idleAlert(false);
		}
	}

	@Subscribe
	public void onNpcSpawned(NpcSpawned event)
	{
		NPC npc = event.getNpc();
		ForestryEvent fe = ForestryEvent.forNpc(npc.getId());
		if (fe != null)
		{
			track(fe, npc, npc.getWorldLocation());
		}
	}

	@Subscribe
	public void onNpcDespawned(NpcDespawned event)
	{
		NPC npc = event.getNpc();
		ForestryEvent fe = ForestryEvent.forNpc(npc.getId());
		if (fe != null)
		{
			untrack(fe, npc);
		}
	}

	@Subscribe
	public void onGameObjectSpawned(GameObjectSpawned event)
	{
		GameObject obj = event.getGameObject();
		ForestryEvent fe = ForestryEvent.forObject(obj.getId());
		if (fe != null)
		{
			track(fe, obj, obj.getWorldLocation());
		}
	}

	@Subscribe
	public void onGameObjectDespawned(GameObjectDespawned event)
	{
		GameObject obj = event.getGameObject();
		ForestryEvent fe = ForestryEvent.forObject(obj.getId());
		if (fe != null)
		{
			untrack(fe, obj);
		}
	}

	@Subscribe
	public void onCommandExecuted(CommandExecuted event)
	{
		// "::forestryalert" lets the user preview their sound and visual settings.
		if (TEST_COMMAND.equalsIgnoreCase(event.getCommand()))
		{
			alert(ForestryEvent.RISING_ROOTS, true);
		}
		else if (IDLE_TEST_COMMAND.equalsIgnoreCase(event.getCommand()))
		{
			idleAlert(true);
		}
	}

	private boolean anyEnabledEventActive()
	{
		for (ForestryEvent fe : activeEvents.keySet())
		{
			if (fe.isEnabled(config))
			{
				return true;
			}
		}
		return false;
	}

	private void idleAlert(boolean test)
	{
		String message = (test ? "[Test] " : "") + "You have stopped woodcutting!";
		log.debug(message);

		if (config.idleSound())
		{
			soundPlayer.play();
		}
		if (config.idleFlash())
		{
			flashOverlay.start(config.idleFlashColor());
		}
		notifier.notify(config.idleNotification(), message);
		if (config.idleChatMessage())
		{
			sendChat(message);
		}
	}

	private void track(ForestryEvent fe, Object anchor, WorldPoint location)
	{
		Set<Object> anchors = activeEvents.computeIfAbsent(fe, k -> new HashSet<>());
		boolean wasActive = !anchors.isEmpty();
		anchors.add(anchor);

		if (wasActive || !fe.isEnabled(config) || !withinRange(location))
		{
			return;
		}

		Long seen = lastSeen.get(fe);
		long rearmMillis = config.rearmDelay() * 1000L;
		if (seen != null && System.currentTimeMillis() - seen < rearmMillis)
		{
			log.debug("{} reappeared within re-alert delay, skipping alert", fe);
			return;
		}

		alert(fe, false);
	}

	private void untrack(ForestryEvent fe, Object anchor)
	{
		Set<Object> anchors = activeEvents.get(fe);
		if (anchors == null || !anchors.remove(anchor))
		{
			return;
		}

		lastSeen.put(fe, System.currentTimeMillis());
		if (anchors.isEmpty())
		{
			activeEvents.remove(fe);
			recentAlerts.remove(fe);
			log.debug("{} is no longer in the scene", fe);
		}
	}

	private boolean withinRange(WorldPoint location)
	{
		int max = config.maxDistance();
		Player player = client.getLocalPlayer();
		if (max <= 0 || player == null || location == null)
		{
			return true;
		}
		WorldPoint me = player.getWorldLocation();
		return me.getPlane() == location.getPlane() && me.distanceTo2D(location) <= max;
	}

	private void alert(ForestryEvent fe, boolean test)
	{
		String message = (test ? "[Test] " : "") + "Forestry event: " + fe.getDisplayName() + "!";
		log.debug(message);

		recentAlerts.remove(fe);
		recentAlerts.put(fe, System.currentTimeMillis());

		soundPlayer.play();
		flashOverlay.start();
		notifier.notify(config.notification(), message);

		if (config.chatMessage())
		{
			sendChat(message);
		}
	}

	private void sendChat(String message)
	{
		String chat = new ChatMessageBuilder()
			.append(ChatColorType.HIGHLIGHT)
			.append(message)
			.build();
		chatMessageManager.queue(QueuedMessage.builder()
			.type(ChatMessageType.GAMEMESSAGE)
			.runeLiteFormattedMessage(chat)
			.build());
	}
}
