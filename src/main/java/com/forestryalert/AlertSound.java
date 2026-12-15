package com.forestryalert;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AlertSound
{
	NONE("None"),
	CHIME("Chime"),
	GAME_SOUND("Game sound"),
	CUSTOM_FILE("Custom file");

	private final String name;

	@Override
	public String toString()
	{
		return name;
	}
}
