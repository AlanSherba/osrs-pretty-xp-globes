package com.spritexpglobes;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import net.runelite.api.Skill;
import net.runelite.api.events.StatChanged;
import net.runelite.client.game.SkillIconManager;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameter;
import org.junit.runners.Parameterized.Parameters;

@RunWith(Parameterized.class)
public class SpriteXpGlobesOverlayTest
{
	private static final int CANVAS_WIDTH = 1300;

	@Parameters(name = "{0}")
	public static GlobeStyle[] styles()
	{
		return GlobeStyle.values();
	}

	@Parameter
	public GlobeStyle style;

	private final SpriteXpGlobesPlugin plugin = new SpriteXpGlobesPlugin();
	private int hoveredX = -1;
	private final SpriteXpGlobesOverlay overlay = new SpriteXpGlobesOverlay(
		null,
		plugin,
		new SpriteXpGlobesConfig()
		{
			@Override
			public GlobeStyle style()
			{
				return style;
			}

			@Override
			public boolean showTooltips()
			{
				return false;
			}
		},
		new SkillIconManager(),
		null)
	{
		@Override
		boolean isHovered(GlobeStyle style, int globeX)
		{
			return globeX == hoveredX;
		}
	};

	@Test
	public void showsPercentageOnlyWhileHovered()
	{
		plugin.onStatChanged(new StatChanged(Skill.HITPOINTS, 1_000, 1, 1));
		plugin.onStatChanged(new StatChanged(Skill.HITPOINTS, 1_100, 1, 1));
		renderFrame();

		// The Hitpoints icon is the only thing with this much red in the middle of the globe
		assertTrue(hasRedCenter(renderFrame()));
		hoveredX = 0;
		assertFalse(hasRedCenter(renderFrame()));
		hoveredX = -1;
		assertTrue(hasRedCenter(renderFrame()));
	}

	@Test
	public void rowStaysCenteredWhenGlobesAreAdded()
	{
		for (Skill skill : Skill.values())
		{
			plugin.onStatChanged(new StatChanged(skill, 1_000, 1, 1));
			plugin.onStatChanged(new StatChanged(skill, 1_100, 1, 1));

			// The new globe is allowed to take a frame to show up
			for (int frame = 0; frame < 3; frame++)
			{
				assertCentered(renderFrame());
			}
		}
	}

	/**
	 * Positions and renders the overlay in the same order as RuneLite, which uses the size from the last frame.
	 */
	private BufferedImage renderFrame()
	{
		final BufferedImage canvas = new BufferedImage(CANVAS_WIDTH, style.getSize(), BufferedImage.TYPE_INT_ARGB);
		final Graphics2D graphics = canvas.createGraphics();
		final int x = (CANVAS_WIDTH - overlay.getBounds().width) / 2;
		overlay.getBounds().setLocation(x, 0);
		graphics.translate(x, 0);
		final Dimension size = overlay.render(graphics);
		overlay.getBounds().setSize(size);
		graphics.dispose();
		return canvas;
	}

	private static void assertCentered(BufferedImage canvas)
	{
		int left = 0;
		int right = CANVAS_WIDTH - 1;
		while (left < right && isEmpty(canvas, left))
		{
			left++;
		}
		while (right > left && isEmpty(canvas, right))
		{
			right--;
		}

		if (left < right)
		{
			assertEquals(CANVAS_WIDTH - 1, left + right);
		}
	}

	private static boolean hasRedCenter(BufferedImage canvas)
	{
		final Color center = new Color(canvas.getRGB(CANVAS_WIDTH / 2, canvas.getHeight() / 2));
		return center.getRed() > center.getBlue() + 100;
	}

	private static boolean isEmpty(BufferedImage canvas, int x)
	{
		return canvas.getRGB(x, canvas.getHeight() / 2) == 0;
	}
}
