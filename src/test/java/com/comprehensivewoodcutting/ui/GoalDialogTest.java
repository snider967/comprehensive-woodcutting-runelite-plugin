package com.comprehensivewoodcutting.ui;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class GoalDialogTest
{
	@Test
	public void parsesPlainAndSuffixedAmounts()
	{
		assertEquals(500, GoalDialog.parseAmount("500"));
		assertEquals(1500, GoalDialog.parseAmount("1,500"));
		assertEquals(25_000, GoalDialog.parseAmount("25k"));
		assertEquals(1_500_000, GoalDialog.parseAmount(" 1.5M "));
		assertEquals(2_000_000_000L, GoalDialog.parseAmount("2b"));
	}

	@Test
	public void rejectsGarbage()
	{
		assertEquals(-1, GoalDialog.parseAmount(""));
		assertEquals(-1, GoalDialog.parseAmount("abc"));
		assertEquals(-1, GoalDialog.parseAmount(null));
	}
}
