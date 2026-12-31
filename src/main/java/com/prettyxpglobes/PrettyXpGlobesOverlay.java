package com.prettyxpglobes;

import java.awt.AlphaComposite;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import javax.inject.Inject;
import net.runelite.api.Client;
import static net.runelite.api.MenuAction.RUNELITE_OVERLAY_CONFIG;
import net.runelite.api.Point;
import net.runelite.client.game.SkillIconManager;
import net.runelite.client.ui.overlay.Overlay;
import static net.runelite.client.ui.overlay.OverlayManager.OPTION_CONFIGURE;
import net.runelite.client.ui.overlay.OverlayPosition;

class PrettyXpGlobesOverlay extends Overlay
{
	private static final int GAP = 2;

	private final Client client;
	private final PrettyXpGlobesPlugin plugin;
	private final PrettyXpGlobesConfig config;
	private final GlobeTooltip tooltip;

	private final Map<GlobeStyle, GlobeRenderer> renderers = new EnumMap<>(GlobeStyle.class);

	// The globes as of the last frame, which is what the overlay's current position is based on
	private final List<XpGlobe> row = new ArrayList<>();

	@Inject
	PrettyXpGlobesOverlay(
		Client client,
		PrettyXpGlobesPlugin plugin,
		PrettyXpGlobesConfig config,
		SkillIconManager skillIconManager,
		GlobeTooltip tooltip)
	{
		super(plugin);
		this.client = client;
		this.plugin = plugin;
		this.config = config;
		this.tooltip = tooltip;
		// Load the sprites up front, rather than while drawing a frame
		for (GlobeStyle style : GlobeStyle.values())
		{
			renderers.put(style, new GlobeRenderer(style, skillIconManager));
		}

		setPosition(OverlayPosition.TOP_CENTER);
		addMenuEntry(RUNELITE_OVERLAY_CONFIG, OPTION_CONFIGURE, "Pretty XP Globes overlay");
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		final long now = PrettyXpGlobesPlugin.now();
		final long displayTime = TimeUnit.SECONDS.toMillis(config.displayTime());
		final List<XpGlobe> globes = plugin.getGlobes();
		globes.removeIf(globe -> globe.isExpired(now, displayTime));

		final GlobeRenderer renderer = renderers.get(config.style());
		final int size = renderer.getStyle().getSize();

		final Composite originalComposite = graphics.getComposite();
		int x = 0;
		for (XpGlobe globe : row)
		{
			// Leave a gap for a globe that has just been removed, until the row is positioned without it
			if (globes.contains(globe))
			{
				drawGlobe(graphics, renderer, globe, x, now, displayTime);
			}
			x += size + GAP;
		}
		graphics.setComposite(originalComposite);

		// RuneLite positions an overlay using its size from the last frame. When globes are added or removed,
		// only tell it the new size for now, and draw them next frame once the position is right for them.
		row.clear();
		row.addAll(globes);
		return row.isEmpty()
			? null
			: new Dimension(row.size() * (size + GAP) - GAP, size);
	}

	private void drawGlobe(Graphics2D graphics, GlobeRenderer renderer, XpGlobe globe, int x, long now, long displayTime)
	{
		final boolean hovered = isHovered(renderer.getStyle(), x);
		if (hovered)
		{
			globe.keepVisible(now);
			if (config.showTooltips())
			{
				tooltip.show(globe.getSkill(), plugin.getXp(globe.getSkill()));
			}
		}

		globe.redraw(renderer, now, hovered);
		// Fade the finished image, as fading each layer would let them show through each other
		graphics.setComposite(AlphaComposite.SrcOver.derive((float) globe.opacityAt(now, displayTime)));
		graphics.drawImage(globe.getImage(), x, 0, null);
	}

	boolean isHovered(GlobeStyle style, int globeX)
	{
		final Point mouse = client.getMouseCanvasPosition();
		final Rectangle bounds = getBounds();
		final double spriteRadius = style.getSize() / 2.0;
		final double centerX = bounds.x + globeX + spriteRadius;
		final double centerY = bounds.y + spriteRadius;
		return Math.hypot(mouse.getX() - centerX, mouse.getY() - centerY) <= spriteRadius - style.getPadding();
	}
}
