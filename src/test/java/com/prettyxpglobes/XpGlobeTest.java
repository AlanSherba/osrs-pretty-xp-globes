package com.prettyxpglobes;

import net.runelite.api.Skill;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class XpGlobeTest
{
	private static final double DELTA = 1e-9;
	private static final long START = 10_000;
	private static final long DISPLAY_TIME = 5_000;
	private static final long FADE_OUT_START = START + XpGlobe.BAR_TIME + DISPLAY_TIME;

	@Test
	public void barMovesToNewProgress()
	{
		final XpGlobe globe = new XpGlobe(Skill.MAGIC, 50.25, 50.75, START);

		assertEquals(0.25, globe.progressAt(START), DELTA);
		final double halfway = globe.progressAt(START + XpGlobe.BAR_TIME / 2);
		assertTrue(halfway > 0.25 && halfway < 0.75);
		assertEquals(0.75, globe.progressAt(START + XpGlobe.BAR_TIME), DELTA);
		assertEquals(0.75, globe.progressAt(FADE_OUT_START), DELTA);
	}

	@Test
	public void barFillsThenRestartsOnLevelUp()
	{
		final XpGlobe globe = new XpGlobe(Skill.MAGIC, 50.9, 51.1, START);

		double highest = 0;
		for (int t = 0; t <= XpGlobe.BAR_TIME; t++)
		{
			highest = Math.max(highest, globe.progressAt(START + t));
		}
		assertTrue(highest > 0.99);
		assertEquals(0.1, globe.progressAt(START + XpGlobe.BAR_TIME), DELTA);
	}

	@Test
	public void barGoesAroundOnceForSeveralLevels()
	{
		final XpGlobe globe = new XpGlobe(Skill.MAGIC, 1.5, 30.25, START);

		int restarts = 0;
		double previous = globe.progressAt(START);
		assertEquals(0.5, previous, DELTA);
		for (int t = 1; t <= XpGlobe.BAR_TIME; t++)
		{
			final double progress = globe.progressAt(START + t);
			if (progress < previous)
			{
				restarts++;
			}
			previous = progress;
		}
		assertEquals(1, restarts);
		assertEquals(0.25, previous, DELTA);
	}

	@Test
	public void appearsInstantlyThenFadesOut()
	{
		final XpGlobe globe = new XpGlobe(Skill.MAGIC, 50.25, 50.75, START);

		assertEquals(1, globe.opacityAt(START, DISPLAY_TIME), DELTA);
		assertEquals(1, globe.opacityAt(FADE_OUT_START, DISPLAY_TIME), DELTA);
		assertEquals(0.5, globe.opacityAt(FADE_OUT_START + XpGlobe.FADE_OUT_TIME / 2, DISPLAY_TIME), DELTA);
		assertFalse(globe.isExpired(FADE_OUT_START + XpGlobe.FADE_OUT_TIME - 1, DISPLAY_TIME));
		assertTrue(globe.isExpired(FADE_OUT_START + XpGlobe.FADE_OUT_TIME, DISPLAY_TIME));
	}

	@Test
	public void staysVisibleWhileHovered()
	{
		final XpGlobe globe = new XpGlobe(Skill.MAGIC, 50.25, 50.75, START);

		// Hovering while it's fading out shows it fully again, without moving the bar
		final long now = FADE_OUT_START + XpGlobe.FADE_OUT_TIME / 2;
		globe.keepVisible(now);
		assertEquals(1, globe.opacityAt(now, DISPLAY_TIME), DELTA);
		assertEquals(0.75, globe.progressAt(now), DELTA);
		assertEquals(1, globe.opacityAt(now + DISPLAY_TIME, DISPLAY_TIME), DELTA);
		assertTrue(globe.isExpired(now + XpGlobe.BAR_TIME + DISPLAY_TIME + XpGlobe.FADE_OUT_TIME, DISPLAY_TIME));
	}

	@Test
	public void gainingAgainContinuesWithoutJumping()
	{
		final XpGlobe globe = new XpGlobe(Skill.MAGIC, 50.25, 50.75, START);

		// While the bar is still moving
		long now = START + 300;
		final double progress = globe.progressAt(now);
		globe.gain(50.9, now);
		assertEquals(progress, globe.progressAt(now), DELTA);
		assertEquals(0.9, globe.progressAt(now + XpGlobe.BAR_TIME), DELTA);

		// While the globe is fading out
		now += XpGlobe.BAR_TIME + DISPLAY_TIME + XpGlobe.FADE_OUT_TIME / 2;
		globe.gain(50.95, now);
		assertEquals(0.9, globe.progressAt(now), DELTA);
		assertEquals(1, globe.opacityAt(now, DISPLAY_TIME), DELTA);
	}
}
