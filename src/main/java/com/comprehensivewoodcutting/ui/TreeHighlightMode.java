package com.comprehensivewoodcutting.ui;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TreeHighlightMode
{
	OFF("Off"),
	CUTTABLE("Trees I can cut"),
	ALL("All trees (red if level too low)");

	private final String label;

	@Override
	public String toString()
	{
		return label;
	}
}
