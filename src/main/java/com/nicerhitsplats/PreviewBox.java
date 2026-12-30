package com.nicerhitsplats;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.swing.JComponent;
import lombok.Value;
import net.runelite.client.ui.FontManager;

/**
 * Shows sample hits over and over, drawn the same way as in the game.
 */
class PreviewBox extends JComponent
{
	private static final int WIDTH = 212;
	private static final int HEIGHT = 124;
	/**
	 * A lone hit is drawn larger than in the game, to make it easier to see. Several need the room.
	 */
	private static final int LONE_HIT_ZOOM = 2;
	/**
	 * How long the game shows a hit for.
	 */
	private static final long HIT_NANOS = 70 * HitsplatRenderer.NANOS_PER_CYCLE;
	private static final long PAUSE_NANOS = 350_000_000L;

	private final SplatPainter painter;
	private final NicerHitsplatsConfig config;
	private final List<Scene> scenes;
	private final long started = System.nanoTime();

	/**
	 * Some hits landing together.
	 */
	@Value
	static class Scene
	{
		String label;
		boolean onPlayer;
		List<Hit> hits;
	}

	@Value
	static class Hit
	{
		int type;
		int amount;
		AttackStyle style;
		boolean special;
		boolean others;
	}

	PreviewBox(SplatPainter painter, NicerHitsplatsConfig config, List<Scene> scenes)
	{
		this.painter = painter;
		this.config = config;
		this.scenes = scenes;
		setPreferredSize(new Dimension(WIDTH, HEIGHT));
	}

	@Override
	protected void paintComponent(Graphics graphics)
	{
		paintAt(graphics, System.nanoTime() - started);
	}

	void paintAt(Graphics graphics, long elapsed)
	{
		long duration = HIT_NANOS * config.duration() / 100;
		long turn = duration + PAUSE_NANOS;
		Scene scene = scenes.get((int) (elapsed / turn % scenes.size()));
		long age = elapsed % turn;

		int zoom = scene.getHits().size() == 1 ? LONE_HIT_ZOOM : 1;
		int width = getWidth() / zoom;
		int height = getHeight() / zoom;
		if (width <= 0 || height <= 0)
		{
			return;
		}

		BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
		Graphics2D canvas = image.createGraphics();
		canvas.setPaint(new GradientPaint(0, 0, new Color(0x56683A), 0, height, new Color(0x3A4828)));
		canvas.fillRect(0, 0, width, height);
		canvas.setColor(new Color(0x5C5046));
		canvas.fillRoundRect(width / 2 - 13, height / 2 - 12, 26, height, 12, 12);
		canvas.setColor(new Color(0x78685A));
		canvas.fillOval(width / 2 - 9, height / 2 - 28, 18, 18);

		boolean hidden = age < duration;
		if (age < duration)
		{
			List<Hit> hits = scene.getHits();
			for (int slot = 0; slot < hits.size(); slot++)
			{
				Hit hit = hits.get(slot);
				Splat splat = new Splat(hit.getType(), hit.getAmount(), new Cause(hit.getStyle(), hit.isSpecial()),
					hit.isOthers(), 0, 0, 0, duration);
				hidden &= !painter.paint(canvas, splat, slot, width / 2, height / 2 + 6, scene.isOnPlayer(), age);
			}
		}
		canvas.dispose();
		graphics.drawImage(image, 0, 0, width * zoom, height * zoom, null);

		graphics.setFont(FontManager.getRunescapeSmallFont());
		String label = hidden ? scene.getLabel() + " (hidden)" : scene.getLabel();
		graphics.setColor(Color.BLACK);
		graphics.drawString(label, 7, getHeight() - 5);
		graphics.setColor(Color.WHITE);
		graphics.drawString(label, 6, getHeight() - 6);
	}
}
