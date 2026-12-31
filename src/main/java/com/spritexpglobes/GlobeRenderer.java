package com.spritexpglobes;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.TexturePaint;
import java.awt.geom.Arc2D;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.Map;
import lombok.Getter;
import net.runelite.api.Skill;
import net.runelite.client.game.SkillIconManager;
import net.runelite.client.ui.FontManager;
import net.runelite.client.util.ColorUtil;
import net.runelite.client.util.ImageUtil;

/**
 * Draws globes in one style, by layering the globe sprite, progress bar, pointer sprite, and skill icon or percentage.
 */
class GlobeRenderer
{
	private static final Color BAR_START_COLOR = new Color(0xFFB13A);
	private static final Color BAR_END_COLOR = new Color(0xFF6400);

	// How far pointer sprites go past the bottom of the globe, including their padding
	private static final int POINTER_OVERHANG = 2;

	@Getter
	private final GlobeStyle style;
	private final SkillIconManager skillIconManager;
	private final Map<Skill, BufferedImage> icons = new EnumMap<>(Skill.class);

	private final BufferedImage globeSprite;
	private final BufferedImage pointerSprite;
	private final TexturePaint barPaint;
	private final double barRadius;
	private final double pointerHalfAngle;

	GlobeRenderer(GlobeStyle style, SkillIconManager skillIconManager)
	{
		this.style = style;
		this.skillIconManager = skillIconManager;

		globeSprite = ImageUtil.loadImageResource(GlobeRenderer.class, style.getGlobeSprite());
		pointerSprite = ImageUtil.loadImageResource(GlobeRenderer.class, style.getPointerSprite());
		barPaint = createBarPaint(style.getSize());
		// The bar sits against the outer edge of the groove
		barRadius = style.getGrooveRadius() - style.getBarWidth() / 2;
		pointerHalfAngle = Math.toDegrees(Math.asin(style.getPointerWidth() / 2.0 / barRadius));
	}

	BufferedImage createImage()
	{
		return new BufferedImage(style.getSize(), style.getSize(), BufferedImage.TYPE_INT_ARGB);
	}

	/**
	 * @param showPercentage whether to show the progress as a percentage, instead of the skill icon
	 */
	void draw(BufferedImage target, Skill skill, double progress, boolean showPercentage)
	{
		final Graphics2D graphics = target.createGraphics();

		// Replace whatever was drawn last time
		graphics.setComposite(AlphaComposite.Src);
		graphics.drawImage(globeSprite, 0, 0, null);
		graphics.setComposite(AlphaComposite.SrcOver);

		drawBar(graphics, progress);
		drawPointer(graphics);
		if (showPercentage)
		{
			drawPercentage(graphics, progress);
		}
		else
		{
			drawIcon(graphics, skill);
		}
		graphics.dispose();
	}

	private void drawBar(Graphics2D graphics, double progress)
	{
		final double corner = style.getSize() / 2.0 - barRadius;
		// The bar runs from one side of the pointer to the other, so that none of it is hidden behind the pointer.
		// Arc2D measures anticlockwise from 3 o'clock, so -90 is 6 o'clock.
		final double startAngle = -90 - pointerHalfAngle;
		final double fullAngle = 360 - 2 * pointerHalfAngle;

		graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		graphics.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
		graphics.setPaint(barPaint);
		graphics.setStroke(new BasicStroke((float) style.getBarWidth(), BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
		graphics.draw(new Arc2D.Double(
			corner, corner,
			barRadius * 2, barRadius * 2,
			startAngle, -fullAngle * progress,
			Arc2D.OPEN));
	}

	private void drawPointer(Graphics2D graphics)
	{
		final int globeBottom = style.getSize() - style.getPadding();
		graphics.drawImage(
			pointerSprite,
			(style.getSize() - pointerSprite.getWidth()) / 2,
			globeBottom + POINTER_OVERHANG - pointerSprite.getHeight(),
			null);
	}

	private void drawIcon(Graphics2D graphics, Skill skill)
	{
		final BufferedImage icon = icons.computeIfAbsent(skill, this::createIcon);
		graphics.drawImage(
			icon,
			(style.getSize() - icon.getWidth() + 1) / 2,
			(style.getSize() - icon.getHeight() + 1) / 2,
			null);
	}

	private BufferedImage createIcon(Skill skill)
	{
		final BufferedImage icon = skillIconManager.getSkillImage(skill, style.isSmallIcons());
		return ImageUtil.resizeImage(
			icon,
			(int) Math.round(icon.getWidth() * style.getIconScale()),
			(int) Math.round(icon.getHeight() * style.getIconScale()));
	}

	private void drawPercentage(Graphics2D graphics, double progress)
	{
		// Rounded down, so that it doesn't reach 100% before the level up
		final String text = String.format(style.getPercentageFormat(), (int) (progress * 100));
		final Font font = FontManager.getRunescapeSmallFont();
		final Rectangle bounds = font.createGlyphVector(graphics.getFontRenderContext(), text).getPixelBounds(null, 0, 0);
		final int x = (style.getSize() - bounds.width) / 2 - bounds.x;
		final int y = (style.getSize() - bounds.height) / 2 - bounds.y;

		graphics.setFont(font);
		graphics.setColor(Color.BLACK);
		graphics.drawString(text, x + 1, y + 1);
		graphics.setColor(Color.WHITE);
		graphics.drawString(text, x, y);
	}

	/**
	 * Creates a gradient that goes clockwise around the globe, which Java has no built-in paint for.
	 */
	private static TexturePaint createBarPaint(int size)
	{
		final double center = size / 2.0;
		final BufferedImage gradient = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
		for (int y = 0; y < size; y++)
		{
			for (int x = 0; x < size; x++)
			{
				// Clockwise from 6 o'clock, as a fraction of a full turn
				double turn = Math.atan2(center - (x + 0.5), y + 0.5 - center) / (2 * Math.PI);
				if (turn < 0)
				{
					turn++;
				}
				gradient.setRGB(x, y, ColorUtil.colorLerp(BAR_START_COLOR, BAR_END_COLOR, turn).getRGB());
			}
		}
		return new TexturePaint(gradient, new Rectangle(size, size));
	}
}
