package com.comprehensivewoodcutting.goals;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum GoalScope
{
	SESSION("This session"),
	ACROSS_SESSIONS("Across sessions");

	private final String label;

	@Override
	public String toString()
	{
		return label;
	}
}
