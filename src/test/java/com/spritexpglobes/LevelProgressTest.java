package com.spritexpglobes;

import net.runelite.api.Experience;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class LevelProgressTest
{
	private static final double DELTA = 1e-9;

	@Test
	public void countsFromTheStartOfTheLevel()
	{
		assertEquals(1, LevelProgress.fromXp(0), DELTA);
		assertEquals(2, LevelProgress.fromXp(83), DELTA);

		final int start = Experience.getXpForLevel(50);
		final int end = Experience.getXpForLevel(51);
		assertEquals(50, LevelProgress.fromXp(start), DELTA);
		assertEquals(50.5, LevelProgress.fromXp((start + end) / 2), 0.001);
	}

	@Test
	public void continuesPastLevel99()
	{
		assertEquals(99, LevelProgress.fromXp(Experience.getXpForLevel(99)), DELTA);
		assertEquals(100, LevelProgress.fromXp(Experience.getXpForLevel(100)), DELTA);
		assertEquals(126, LevelProgress.fromXp(Experience.getXpForLevel(126)), DELTA);
	}

	@Test
	public void barIsFullAtMaxXp()
	{
		final double progress = LevelProgress.fromXp(Experience.MAX_SKILL_XP);
		assertEquals(1, LevelProgress.fraction(progress), 0.001);
	}
}
