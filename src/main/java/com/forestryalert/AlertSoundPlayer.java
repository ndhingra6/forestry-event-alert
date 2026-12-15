package com.forestryalert;

import java.io.File;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.client.audio.AudioPlayer;
import net.runelite.client.callback.ClientThread;

@Slf4j
@Singleton
class AlertSoundPlayer
{
	private static final String CHIME_RESOURCE = "chime.wav";
	private static final long REPEAT_GAP_MS = 900;

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private AudioPlayer audioPlayer;

	@Inject
	private ScheduledExecutorService executor;

	@Inject
	private ForestryAlertConfig config;

	void play()
	{
		AlertSound type = config.soundType();
		int volume = config.soundVolume();
		if (type == AlertSound.NONE || volume <= 0)
		{
			return;
		}

		int repeats = Math.max(1, config.soundRepeats());
		for (int i = 0; i < repeats; i++)
		{
			executor.schedule(() -> playOnce(type, volume), i * REPEAT_GAP_MS, TimeUnit.MILLISECONDS);
		}
	}

	private void playOnce(AlertSound type, int volume)
	{
		switch (type)
		{
			case GAME_SOUND:
				// The in-game sound engine plays even if the player muted sound effects.
				int gameVolume = Math.round(volume / 100f * 127);
				int id = config.gameSoundId();
				clientThread.invoke(() -> client.playSoundEffect(id, gameVolume));
				break;
			case CUSTOM_FILE:
				String path = config.customSoundPath().trim();
				File file = new File(path);
				if (path.isEmpty() || !file.isFile())
				{
					log.warn("Forestry alert custom sound file not found: {}", path);
					playChime(volume);
					break;
				}
				try
				{
					audioPlayer.play(file, gain(volume));
				}
				catch (Exception e)
				{
					log.warn("Unable to play custom forestry alert sound {}", path, e);
				}
				break;
			case CHIME:
			default:
				playChime(volume);
				break;
		}
	}

	private void playChime(int volume)
	{
		try
		{
			audioPlayer.play(AlertSoundPlayer.class, CHIME_RESOURCE, gain(volume));
		}
		catch (Exception e)
		{
			log.warn("Unable to play forestry alert chime", e);
		}
	}

	/**
	 * Converts a 1-100 volume into a decibel gain (100% = 0 dB).
	 */
	private static float gain(int volume)
	{
		float v = Math.max(1, Math.min(100, volume)) / 100f;
		return (float) (20 * Math.log10(v));
	}
}
