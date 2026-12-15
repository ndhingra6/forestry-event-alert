package com.forestryalert;

import java.awt.Color;
import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Notification;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;

@ConfigGroup(ForestryAlertConfig.GROUP)
public interface ForestryAlertConfig extends Config
{
	String GROUP = "forestryeventalert";

	@ConfigSection(name = "Events", description = "Which Forestry events trigger an alert", position = 0)
	String eventsSection = "events";

	@ConfigSection(name = "Sound", description = "Sound played when an event appears", position = 1)
	String soundSection = "sound";

	@ConfigSection(name = "Visual", description = "Screen flash, highlights and banner", position = 2)
	String visualSection = "visual";

	@ConfigSection(name = "General", description = "Notification and timing options", position = 3)
	String generalSection = "general";

	@ConfigSection(name = "Idle alert", description = "Alert when you stop woodcutting", position = 4)
	String idleSection = "idle";

	// ---------------------------------------------------------------- Idle

	@ConfigItem(keyName = "idleAlert", name = "Alert when idle", description = "Alert when you stop woodcutting (tree depleted, inventory full, etc.)", section = idleSection, position = 0)
	default boolean idleAlert()
	{
		return true;
	}

	@Range(min = 1, max = 60)
	@Units(Units.SECONDS)
	@ConfigItem(keyName = "idleDelay", name = "Idle delay", description = "How long you must stop chopping before the idle alert fires", section = idleSection, position = 1)
	default int idleDelay()
	{
		return 3;
	}

	@ConfigItem(keyName = "idlePauseDuringEvents", name = "Pause during events", description = "Don't send idle alerts while a Forestry event is active nearby (you're probably doing the event)", section = idleSection, position = 2)
	default boolean idlePauseDuringEvents()
	{
		return true;
	}

	@ConfigItem(keyName = "idleSound", name = "Play sound", description = "Play the alert sound (Sound section settings) when idle", section = idleSection, position = 3)
	default boolean idleSound()
	{
		return true;
	}

	@ConfigItem(keyName = "idleFlash", name = "Flash screen", description = "Flash the screen (Visual section style and duration) when idle", section = idleSection, position = 4)
	default boolean idleFlash()
	{
		return true;
	}

	@Alpha
	@ConfigItem(keyName = "idleFlashColor", name = "Idle flash color", description = "Flash color for the idle alert, so it looks different from an event alert", section = idleSection, position = 5)
	default Color idleFlashColor()
	{
		return new Color(255, 140, 0, 110);
	}

	@ConfigItem(keyName = "idleNotification", name = "RuneLite notification", description = "Send a RuneLite notification when idle", section = idleSection, position = 6)
	default Notification idleNotification()
	{
		return Notification.ON;
	}

	@ConfigItem(keyName = "idleChatMessage", name = "Chat message", description = "Print a message in the chatbox when idle", section = idleSection, position = 7)
	default boolean idleChatMessage()
	{
		return false;
	}

	// ---------------------------------------------------------------- Events

	@ConfigItem(keyName = "alertRisingRoots", name = "Rising Roots", description = "Alert for Rising Roots", section = eventsSection, position = 0)
	default boolean alertRisingRoots()
	{
		return true;
	}

	@ConfigItem(keyName = "alertStrugglingSapling", name = "Struggling Sapling", description = "Alert for Struggling Sapling", section = eventsSection, position = 1)
	default boolean alertStrugglingSapling()
	{
		return true;
	}

	@ConfigItem(keyName = "alertFloweringBush", name = "Flowering Bush", description = "Alert for Flowering Bush", section = eventsSection, position = 2)
	default boolean alertFloweringBush()
	{
		return true;
	}

	@ConfigItem(keyName = "alertPheasantControl", name = "Pheasant Control", description = "Alert for Pheasant Control", section = eventsSection, position = 3)
	default boolean alertPheasantControl()
	{
		return true;
	}

	@ConfigItem(keyName = "alertBeeHive", name = "Bee Hive", description = "Alert for Bee Hive", section = eventsSection, position = 4)
	default boolean alertBeeHive()
	{
		return true;
	}

	@ConfigItem(keyName = "alertFriendlyEnt", name = "Friendly Ent", description = "Alert for Friendly Ent", section = eventsSection, position = 5)
	default boolean alertFriendlyEnt()
	{
		return true;
	}

	@ConfigItem(keyName = "alertPoachers", name = "Poachers", description = "Alert for Poachers", section = eventsSection, position = 6)
	default boolean alertPoachers()
	{
		return true;
	}

	@ConfigItem(keyName = "alertEnchantmentRitual", name = "Enchantment Ritual", description = "Alert for Enchantment Ritual", section = eventsSection, position = 7)
	default boolean alertEnchantmentRitual()
	{
		return true;
	}

	@ConfigItem(keyName = "alertLeprechaun", name = "Woodcutting Leprechaun", description = "Alert for the Woodcutting Leprechaun", section = eventsSection, position = 8)
	default boolean alertLeprechaun()
	{
		return true;
	}

	// ---------------------------------------------------------------- Sound

	@ConfigItem(keyName = "soundType", name = "Sound", description = "Which sound to play. Custom file uses the path below", section = soundSection, position = 0)
	default AlertSound soundType()
	{
		return AlertSound.CHIME;
	}

	@Range(max = 100)
	@Units(Units.PERCENT)
	@ConfigItem(keyName = "soundVolume", name = "Volume", description = "Volume of the alert sound", section = soundSection, position = 1)
	default int soundVolume()
	{
		return 80;
	}

	@Range(min = 1, max = 5)
	@ConfigItem(keyName = "soundRepeats", name = "Repeats", description = "How many times to play the sound", section = soundSection, position = 2)
	default int soundRepeats()
	{
		return 1;
	}

	@ConfigItem(keyName = "gameSoundId", name = "Game sound ID", description = "Sound effect ID used when Sound is set to Game sound", section = soundSection, position = 3)
	default int gameSoundId()
	{
		return 3925; // GE "dingaling"
	}

	@ConfigItem(keyName = "customSoundPath", name = "Custom sound file", description = "Full path to a .wav file, used when Sound is set to Custom file", section = soundSection, position = 4)
	default String customSoundPath()
	{
		return "";
	}

	// ---------------------------------------------------------------- Visual

	@ConfigItem(keyName = "flashStyle", name = "Screen flash", description = "How the screen flashes when an event appears", section = visualSection, position = 0)
	default FlashStyle flashStyle()
	{
		return FlashStyle.PULSE;
	}

	@Alpha
	@ConfigItem(keyName = "flashColor", name = "Flash color", description = "Color of the screen flash", section = visualSection, position = 1)
	default Color flashColor()
	{
		return new Color(46, 204, 64, 110);
	}

	@Range(min = 1, max = 30)
	@Units(Units.SECONDS)
	@ConfigItem(keyName = "flashDuration", name = "Flash duration", description = "How long the screen flash lasts", section = visualSection, position = 2)
	default int flashDuration()
	{
		return 3;
	}

	@ConfigItem(keyName = "highlightStyle", name = "Highlight", description = "How event NPCs and objects are highlighted while the event is active", section = visualSection, position = 3)
	default HighlightStyle highlightStyle()
	{
		return HighlightStyle.OUTLINE;
	}

	@Alpha
	@ConfigItem(keyName = "highlightColor", name = "Highlight color", description = "Color used to highlight event NPCs and objects", section = visualSection, position = 4)
	default Color highlightColor()
	{
		return new Color(0, 255, 120);
	}

	@ConfigItem(keyName = "showLabels", name = "Show labels", description = "Draw the event name above highlighted NPCs and objects", section = visualSection, position = 5)
	default boolean showLabels()
	{
		return true;
	}

	@ConfigItem(keyName = "showBanner", name = "Show banner", description = "Show an on-screen panel listing active Forestry events", section = visualSection, position = 6)
	default boolean showBanner()
	{
		return true;
	}

	// ---------------------------------------------------------------- General

	@ConfigItem(keyName = "notification", name = "RuneLite notification", description = "Send a RuneLite notification (tray, focus, etc.) when an event appears", section = generalSection, position = 0)
	default Notification notification()
	{
		return Notification.ON;
	}

	@ConfigItem(keyName = "chatMessage", name = "Chat message", description = "Print a message in the chatbox when an event appears", section = generalSection, position = 1)
	default boolean chatMessage()
	{
		return true;
	}

	@Range(max = 104)
	@Units(" tiles")
	@ConfigItem(keyName = "maxDistance", name = "Max distance", description = "Only alert for events within this many tiles of you (0 = anywhere in the loaded area)", section = generalSection, position = 2)
	default int maxDistance()
	{
		return 0;
	}

	@Range(min = 0, max = 600)
	@Units(Units.SECONDS)
	@ConfigItem(keyName = "rearmDelay", name = "Re-alert delay", description = "An event of the same type that reappears within this time (e.g. after a loading screen) won't alert again", section = generalSection, position = 3)
	default int rearmDelay()
	{
		return 20;
	}
}
