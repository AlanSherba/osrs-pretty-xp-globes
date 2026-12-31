package com.prettyxpglobes;

import net.runelite.api.Experience;

/**
 * Expresses XP as a level plus the fraction of the way to the next one, e.g. 50.25.
 * Having both in a single number lets the bar animate through a level up.
 */
final class LevelProgress
{
	// Keeps a skill at the XP cap showing a full bar, rather than rolling over to an empty one
	private static final double MAX_FRACTION = 0.9999;

	private LevelProgress()
	{
	}

	static double fromXp(int xp)
	{
		// This includes virtual levels, so skills past 99 keep progressing
		final int level = Experience.getLevelForXp(xp);
		final int start = Experience.getXpForLevel(level);
		final int end = nextLevelXp(xp);

		return level + Math.min((double) (xp - start) / (end - start), MAX_FRACTION);
	}

	/**
	 * The XP that fills the bar. After the last virtual level, that's the XP cap.
	 */
	static int nextLevelXp(int xp)
	{
		final int level = Experience.getLevelForXp(xp);
		return level >= Experience.MAX_VIRT_LEVEL
			? Experience.MAX_SKILL_XP
			: Experience.getXpForLevel(level + 1);
	}

	static double fraction(double levelProgress)
	{
		return levelProgress - Math.floor(levelProgress);
	}
}
