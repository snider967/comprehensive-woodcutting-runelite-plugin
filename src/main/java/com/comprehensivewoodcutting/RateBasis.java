package com.comprehensivewoodcutting;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum RateBasis
{
	ACTIVE("Active time (chopping and Forestry)"),
	TOTAL("Total session time");

	private final String label;

	@Override
	public String toString()
	{
		return label;
	}
}
