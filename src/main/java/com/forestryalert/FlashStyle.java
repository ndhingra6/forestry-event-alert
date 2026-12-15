package com.forestryalert;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum FlashStyle
{
	NONE("None"),
	SOLID("Solid"),
	PULSE("Pulse"),
	BORDER("Border");

	private final String name;

	@Override
	public String toString()
	{
		return name;
	}
}
