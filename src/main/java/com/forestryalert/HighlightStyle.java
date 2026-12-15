package com.forestryalert;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum HighlightStyle
{
	NONE("None"),
	OUTLINE("Outline"),
	HULL("Hull"),
	TILE("Tile");

	private final String name;

	@Override
	public String toString()
	{
		return name;
	}
}
