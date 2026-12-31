package com.prettyxpglobes;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import net.runelite.api.Skill;
import net.runelite.client.plugins.xptracker.XpTrackerService;
import net.runelite.client.ui.overlay.components.LayoutableRenderableEntity;
import net.runelite.client.ui.overlay.tooltip.TooltipManager;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class GlobeTooltipTest
{
	@Test
	public void backgroundCoversTheText()
	{
		final TooltipManager tooltipManager = new TooltipManager();
		final GlobeTooltip globeTooltip = new GlobeTooltip(new NoXpTracked(), tooltipManager);
		final Graphics2D graphics = new BufferedImage(200, 200, BufferedImage.TYPE_INT_ARGB).createGraphics();

		// The background fits from the second frame on
		LayoutableRenderableEntity panel = null;
		for (int frame = 0; frame < 2; frame++)
		{
			tooltipManager.clear();
			globeTooltip.show(Skill.DEFENCE, 993_474);
			panel = tooltipManager.getTooltips().get(0).getComponent();
			panel.render(graphics);
		}
		graphics.dispose();

		assertEquals(150, panel.getBounds().width);
		// Skill, current XP and XP left
		assertTrue(panel.getBounds().height > 3 * 10);
	}

	@Test
	public void formatsTime()
	{
		assertEquals("< 1m", GlobeTooltip.formatTime(0));
		assertEquals("59m", GlobeTooltip.formatTime(59));
		assertEquals("1h 0m", GlobeTooltip.formatTime(60));
		assertEquals("23h 59m", GlobeTooltip.formatTime(24 * 60 - 1));
		assertEquals("2d 3h", GlobeTooltip.formatTime(51 * 60 + 30));
	}

	@Test
	public void scalesActionsToTheNextLevel()
	{
		// The goal is the next level
		assertEquals(37, GlobeTooltip.actionsLeft(1_000, 37, 1_000));
		// The goal is further away
		assertEquals(10, GlobeTooltip.actionsLeft(1_000, 100, 10_000));
		assertEquals(1, GlobeTooltip.actionsLeft(1, 100, 10_000));
	}

	private static class NoXpTracked implements XpTrackerService
	{
		@Override
		public int getActions(Skill skill)
		{
			return 0;
		}

		@Override
		public int getActionsHr(Skill skill)
		{
			return 0;
		}

		@Override
		public int getActionsLeft(Skill skill)
		{
			return Integer.MAX_VALUE;
		}

		@Override
		public int getXpHr(Skill skill)
		{
			return 0;
		}

		@Override
		public int getStartGoalXp(Skill skill)
		{
			return 0;
		}

		@Override
		public int getEndGoalXp(Skill skill)
		{
			return 0;
		}

		@Override
		public String getTimeTilGoal(Skill skill)
		{
			return "";
		}
	}
}
