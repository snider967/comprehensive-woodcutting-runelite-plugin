package com.comprehensivewoodcutting;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PriceMode
{
	GRAND_EXCHANGE("Grand Exchange"),
	HIGH_ALCH("High alch"),
	HIDDEN("Don't show");

	private final String label;

	@Override
	public String toString()
	{
		return label;
	}
}
