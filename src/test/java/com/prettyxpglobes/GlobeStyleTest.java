package com.prettyxpglobes;

import java.awt.image.BufferedImage;
import net.runelite.client.util.ImageUtil;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import org.junit.Test;

/**
 * Checks each style's measurements against its sprites.
 */
public class GlobeStyleTest
{
	private static final int GROOVE_WIDTH = 3;

	@Test
	public void globeMeasurementsMatchSprites()
	{
		for (GlobeStyle style : GlobeStyle.values())
		{
			final BufferedImage sprite = ImageUtil.loadImageResource(GlobeStyle.class, style.getGlobeSprite());
			final int size = style.getSize();
			final int middle = size / 2;
			final String name = style.name();

			assertEquals(name, size, sprite.getWidth());
			assertEquals(name, size, sprite.getHeight());

			// Go in from the left edge: padding, then the rim, then the groove
			for (int x = 0; x < style.getPadding(); x++)
			{
				assertEquals(name, 0, sprite.getRGB(x, middle) >>> 24);
			}
			assertEquals(name, 0xFF, sprite.getRGB(style.getPadding(), middle) >>> 24);

			final int groove = middle - style.getGrooveRadius();
			final int grooveColor = sprite.getRGB(groove, middle);
			assertNotEquals(name, grooveColor, sprite.getRGB(groove - 1, middle));
			for (int i = 0; i < GROOVE_WIDTH; i++)
			{
				assertEquals(name, grooveColor, sprite.getRGB(groove + i, middle));
			}
			assertNotEquals(name, grooveColor, sprite.getRGB(groove + GROOVE_WIDTH, middle));
		}
	}

	@Test
	public void pointerWidthsMatchSprites()
	{
		for (GlobeStyle style : GlobeStyle.values())
		{
			final BufferedImage sprite = ImageUtil.loadImageResource(GlobeStyle.class, style.getPointerSprite());
			int left = sprite.getWidth();
			int right = -1;
			for (int y = 0; y < sprite.getHeight(); y++)
			{
				for (int x = 0; x < sprite.getWidth(); x++)
				{
					if (sprite.getRGB(x, y) >>> 24 != 0)
					{
						left = Math.min(left, x);
						right = Math.max(right, x);
					}
				}
			}

			assertEquals(style.name(), style.getPointerWidth(), right - left + 1);
			// It has to be centered in its sprite, as the bar starts and ends at its edges
			assertEquals(style.name(), sprite.getWidth() - 1, left + right);
		}
	}
}
