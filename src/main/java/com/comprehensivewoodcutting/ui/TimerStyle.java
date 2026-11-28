package com.comprehensivewoodcutting.ui;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TimerStyle
{
	PIE("Pie"),
	TEXT("Seconds"),
	BOTH("Pie and seconds");

	private final String label;

	@Override
	public String toString()
	{
		return label;
	}
}
