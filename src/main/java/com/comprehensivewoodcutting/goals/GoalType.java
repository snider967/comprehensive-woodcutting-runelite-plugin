package com.comprehensivewoodcutting.goals;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum GoalType
{
	LEVEL("Reach level", false),
	TOTAL_XP("Reach total XP", false),
	XP_GAINED("Gain XP", true),
	LOGS("Cut logs (any)", true),
	LOGS_OF_TYPE("Cut logs (one type)", true),
	TIME("Chop for minutes (active)", true),
	GP("Earn GP", true),
	NESTS("Collect nests", true),
	FORESTRY_EVENTS("Join Forestry events", true);

	private final String label;

	/**
	 * Whether the goal can be scoped to one session or counted across sessions.
	 * Level and total XP goals always use your actual Woodcutting XP.
	 */
	private final boolean scoped;

	@Override
	public String toString()
	{
		return label;
	}
}
