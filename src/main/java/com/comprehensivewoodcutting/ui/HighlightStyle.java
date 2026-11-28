package com.comprehensivewoodcutting.ui;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum HighlightStyle
{
	OUTLINE("Outline"),
	HULL("Hull"),
	TILE("Tile");

	private final String label;

	@Override
	public String toString()
	{
		return label;
	}
}
