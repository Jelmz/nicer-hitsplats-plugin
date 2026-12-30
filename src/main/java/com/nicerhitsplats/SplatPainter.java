package com.nicerhitsplats;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.inject.Inject;

/**
 * Draws a single number.
 */
class SplatPainter
{
	static final Color OUTLINE = new Color(8, 8, 12);
	private static final Color SHADOW = new Color(0, 0, 0, 90);
	private static final Color PILL = new Color(22, 23, 31);
	private static final Color GLOSS = new Color(255, 255, 255, 30);
	private static final Color CLEAR = new Color(255, 255, 255, 0);
	private static final int CACHE_SIZE = 256;

	private static final double POP_NANOS = 160e6;
	private static final double FADE_FROM = 0.65;
	private static final double SLAM_NANOS = 120e6;
	private static final double FADE_IN_NANOS = 200e6;
	private static final double MAX_HIT_SCALE = 1.25;
	private static final double SMALL_HIT_SCALE = 0.7;
	/**
	 * Icons would dwarf a number shorter than this.
	 */
	private static final int MIN_HEIGHT_FOR_ICON = 8;
	private static final Color UNKNOWN = new Color(0xF2F2F2);
	/**
	 * Hits this big or bigger are drawn at the largest size.
	 */
	private static final double BIGGEST_HIT = 50;

	private final NicerHitsplatsConfig config;

	private final Map<List<Object>, BufferedImage> images = new LinkedHashMap<List<Object>, BufferedImage>(16, 0.75f, true)
	{
		@Override
		protected boolean removeEldestEntry(Map.Entry<List<Object>, BufferedImage> eldest)
		{
			return size() > CACHE_SIZE;
		}
	};

	@Inject
	SplatPainter(NicerHitsplatsConfig config)
	{
		this.config = config;
	}

	/**
	 * @param x middle of the actor on the canvas
	 * @param y middle of the actor on the canvas
	 * @param onPlayer if the hit is on a player rather than a monster
	 * @return whether the settings let it be shown
	 */
	boolean paint(Graphics2D graphics, Splat splat, int slot, int x, int y, boolean onPlayer, long nanos)
	{
		HitKind kind = HitKind.of(splat.getType());
		boolean small = kind.isDamage() && splat.getAmount() < config.smallHitsBelow();
		String text = text(splat, kind);
		if (text == null || splat.isOthers() && !config.showOthers()
			|| small && config.smallHits() == NicerHitsplatsConfig.SmallHits.HIDE)
		{
			return false;
		}

		boolean floating = config.style() == NicerHitsplatsConfig.Style.FLOATING;
		int baseSize = config.fontSize();
		// Change the font size rather than scaling what we draw, which would blur it
		int size = config.typeface().sharpSize(baseSize * sizeScale(splat, kind, small));

		double scale = 1;
		double rise = 0;
		double alpha = splat.isOthers() ? config.othersOpacity() / 100.0 : 1;
		if (config.animate())
		{
			double age = Math.max(0, nanos - splat.getStartNanos());
			double progress = Math.min(1, age / splat.getDurationNanos());
			alpha *= progress < FADE_FROM ? 1 : (1 - progress) / (1 - FADE_FROM);
			rise = baseSize * (floating ? 1.4 : 0.4) * (1 - Math.pow(1 - progress, 2)) * config.floatDistance() / 100;
			switch (config.entrance())
			{
				case POP:
					scale = pop(age / POP_NANOS);
					break;
				case SLAM:
					scale = 1 + Math.pow(1 - Math.min(1, age / SLAM_NANOS), 2);
					break;
				case FADE:
					alpha *= Math.min(1, age / FADE_IN_NANOS);
					break;
				default:
					break;
			}
		}

		BufferedImage image = image(splat, kind, text, size, onPlayer);
		Color colour = colour(kind, onPlayer);

		double height = floating ? size : Math.round(size * 1.3);
		double width = floating ? image.getWidth() : Math.max(height, image.getWidth() + Math.round(size * 0.6));

		AffineTransform transform = graphics.getTransform();
		Composite composite = graphics.getComposite();

		// Whole pixels only, or edges get smeared over two of them
		graphics.translate(
			Math.round(x + offsetX(slot, width, baseSize)),
			Math.round(y + offsetY(slot, height) - rise));
		graphics.scale(scale, scale);
		graphics.setComposite(AlphaComposite.SrcOver.derive((float) Math.max(0, Math.min(1, alpha))));
		if (!floating)
		{
			paintPill(graphics, width, height, colour, size);
		}
		graphics.drawImage(image, -image.getWidth() / 2, -image.getHeight() / 2, null);

		graphics.setComposite(composite);
		graphics.setTransform(transform);
		return true;
	}

	private double sizeScale(Splat splat, HitKind kind, boolean small)
	{
		double scale = kind == HitKind.MAX && config.emphasiseMax() ? MAX_HIT_SCALE : 1;
		if (config.growWithDamage())
		{
			scale *= 0.9 + 0.3 * Math.sqrt(Math.min(1, Math.max(0, splat.getAmount()) / BIGGEST_HIT));
		}
		if (small)
		{
			scale *= SMALL_HIT_SCALE;
		}
		if (splat.isOthers())
		{
			scale *= config.othersSize() / 100.0;
		}
		return scale;
	}

	/**
	 * @return the number with its icon and outline
	 */
	private BufferedImage image(Splat splat, HitKind kind, String text, int size, boolean onPlayer)
	{
		AttackStyle style = kind == HitKind.DAMAGE || kind == HitKind.MAX ? splat.getCause().getStyle() : null;
		if (!config.showHelpers() && (style == AttackStyle.CANNON || style == AttackStyle.THRALL))
		{
			style = null;
		}

		HitIcon icon = null;
		if (config.showIcons())
		{
			icon = kind.getIcon();
			if (style != null)
			{
				icon = splat.getCause().isSpecial() && config.showSpecials() ? HitIcon.BOLT : style.getIcon();
			}
		}

		Color colour = colour(kind, onPlayer);
		Color styleColour = style != null ? colour(style) : null;
		return image(text, size, icon, colour, styleColour != null ? styleColour : colour,
			config.outlineStyles() ? styleColour : null);
	}

	/**
	 * Keeps the game's arrangement, one in the middle, one above and one to each side, but with enough room for ours.
	 * Uses a typical width for the ones in the middle, so that nothing jumps sideways when another hit lands.
	 */
	private static double offsetX(int slot, double width, int size)
	{
		return Integer.signum(ActorSplats.OFFSET_X[slot]) * (width / 2 + size * 1.6);
	}

	private static double offsetY(int slot, double height)
	{
		return ActorSplats.OFFSET_Y[slot] / 20.0 * height * 1.3;
	}

	/**
	 * @param ring colour of the line around the number, or null for none
	 */
	private BufferedImage image(String text, int size, HitIcon icon, Color colour, Color iconColour, Color ring)
	{
		NicerHitsplatsConfig.Typeface typeface = config.typeface();
		int ringThickness = ring == null ? 0 : config.outlineThickness();
		boolean iconRight = config.iconSide() == NicerHitsplatsConfig.Side.RIGHT;
		int iconScale = config.iconSize() == NicerHitsplatsConfig.IconSize.LARGE ? 2 : 1;
		List<Object> key = Arrays.asList(typeface, text, size, icon, colour, iconColour, ring, ringThickness, iconRight, iconScale);
		BufferedImage cached = images.get(key);
		if (cached != null)
		{
			return cached;
		}

		PixelShape number = PixelShape.of(typeface.font(size), text);
		int edge = Math.max(1, size / 20);
		int ringWidth = ringThickness * edge;
		int margin = edge + Math.max(edge, ringWidth);
		int iconSpace = 0;
		int height = number.getHeight();

		PixelShape symbol = null;
		int times = 1;
		if (icon != null && number.getHeight() >= MIN_HEIGHT_FOR_ICON)
		{
			// Slightly smaller than the number looks better than much bigger
			times = Math.max(1, (number.getHeight() + 3) / icon.getShape().getHeight()) * iconScale;
			symbol = icon.getShape().enlarge(times);
			iconSpace = symbol.getWidth() + edge * 2 + Math.max(edge, ringWidth);
			height = Math.max(height, symbol.getHeight());
		}

		BufferedImage image = new BufferedImage(iconSpace + number.getWidth() + margin * 2, height + margin * 2,
			BufferedImage.TYPE_INT_ARGB);
		if (symbol != null)
		{
			int left = iconRight ? image.getWidth() - margin - symbol.getWidth() : margin;
			int top = margin + (height - symbol.getHeight()) / 2;
			paintOutlined(image, symbol, left, top, edge, iconColour, null, 0);
			icon.paint(image, left, top, times, iconColour);
		}
		paintOutlined(image, number, iconRight ? margin : margin + iconSpace, margin + (height - number.getHeight()) / 2,
			edge, colour, ring, ringWidth);
		images.put(key, image);
		return image;
	}

	/**
	 * Fills a shape and puts a dark edge around it, so that it stands out on anything, then the ring around that.
	 */
	private static void paintOutlined(BufferedImage image, PixelShape shape, int left, int top, int edgeWidth,
		Color colour, Color ring, int ringWidth)
	{
		PixelShape edge = shape;
		for (int i = 0; i < edgeWidth; i++)
		{
			edge = edge.grow(true);
		}
		if (ring != null)
		{
			PixelShape filled = edge.fillHoles();
			PixelShape outside = filled;
			for (int i = 0; i < ringWidth; i++)
			{
				// Taking turns with the corners keeps thick rings round
				outside = outside.grow(i % 2 == 1);
			}
			outside.paint(image, left - edgeWidth - ringWidth, top - edgeWidth - ringWidth, ring.getRGB() | 0xFF000000);
			// Keep the ring out of the holes, where it would make the number harder to read
			filled.paint(image, left - edgeWidth, top - edgeWidth, 0);
		}
		edge.paint(image, left - edgeWidth, top - edgeWidth, OUTLINE.getRGB());
		shape.paint(image, left, top, colour.getRGB() | 0xFF000000);
	}

	private static void paintPill(Graphics2D graphics, double width, double height, Color colour, int size)
	{
		Object antialiasing = graphics.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
		Object strokeControl = graphics.getRenderingHint(RenderingHints.KEY_STROKE_CONTROL);
		graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		graphics.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

		Shape pill = new RoundRectangle2D.Double(-width / 2, -height / 2, width, height, height, height);
		float top = (float) (-height / 2);
		float bottom = (float) (height / 2);

		graphics.translate(0, size / 10.0);
		graphics.setColor(SHADOW);
		graphics.fill(pill);
		graphics.setStroke(roundStroke(size / 8f));
		graphics.draw(pill);
		graphics.translate(0, -size / 10.0);

		graphics.setPaint(new GradientPaint(0, top, mix(PILL, colour, 0.42), 0, bottom, mix(PILL, colour, 0.08)));
		graphics.fill(pill);
		graphics.setPaint(new GradientPaint(0, top, GLOSS, 0, top + (float) height * 0.55f, CLEAR));
		graphics.fill(pill);
		graphics.setPaint(new GradientPaint(
			0, top, mix(colour, Color.WHITE, 0.45),
			0, bottom, mix(colour, Color.BLACK, 0.3)));
		graphics.setStroke(roundStroke(Math.max(1.3f, size / 14f)));
		graphics.draw(pill);

		graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, antialiasing);
		graphics.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, strokeControl);
	}

	private static BasicStroke roundStroke(float width)
	{
		return new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
	}

	private String text(Splat splat, HitKind kind)
	{
		if (kind == HitKind.MISS)
		{
			switch (config.missText())
			{
				case HIDDEN:
					return null;
				case WORD:
					return "Miss";
				default:
					return "0";
			}
		}
		return kind == HitKind.HEAL ? "+" + splat.getAmount() : Integer.toString(splat.getAmount());
	}

	private Color colour(HitKind kind, boolean onPlayer)
	{
		switch (kind)
		{
			case MISS:
				return config.missColour();
			case MAX:
				return config.maxColour();
			case HEAL:
				return config.healColour();
			case DAMAGE:
				return onPlayer ? config.takenColour() : config.dealtColour();
			case POISON:
				return config.poisonColour();
			case VENOM:
				return config.venomColour();
			case DISEASE:
				return config.diseaseColour();
			case BLEED:
				return config.bleedColour();
			case BURN:
				return config.burnColour();
			case CORRUPTION:
				return config.corruptionColour();
			case PRAYER:
				return config.prayerColour();
			case SANITY:
				return config.sanityColour();
			case SHIELD:
				return config.shieldColour();
			case ARMOUR:
				return config.armourColour();
			case CHARGE:
				return config.chargeColour();
			case UNCHARGE:
				return config.unchargeColour();
			case POISE:
				return config.poiseColour();
			default:
				return UNKNOWN;
		}
	}

	private Color colour(AttackStyle style)
	{
		switch (style)
		{
			case RANGED:
				return config.rangedColour();
			case MAGIC:
				return config.magicColour();
			case CANNON:
				return config.cannonColour();
			case THRALL:
				return config.thrallColour();
			default:
				return config.meleeColour();
		}
	}

	/**
	 * Grows from half size to slightly too big, then settles.
	 */
	private static double pop(double t)
	{
		if (t >= 1)
		{
			return 1;
		}
		return t < 0.6 ? 0.5 + 0.7 * (t / 0.6) : 1.2 - 0.2 * ((t - 0.6) / 0.4);
	}

	static Color mix(Color a, Color b, double amount)
	{
		return new Color(
			(int) (a.getRed() + (b.getRed() - a.getRed()) * amount),
			(int) (a.getGreen() + (b.getGreen() - a.getGreen()) * amount),
			(int) (a.getBlue() + (b.getBlue() - a.getBlue()) * amount));
	}
}
