package com.nicerhitsplats;

import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayDeque;
import java.util.Deque;
import lombok.Getter;

/**
 * A shape made of whole pixels, each either on or off, so that it has no soft edges.
 */
@Getter
class PixelShape
{
	private static final int[][] STEPS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

	private final int width;
	private final int height;
	private final boolean[] pixels;

	PixelShape(int width, int height)
	{
		this.width = width;
		this.height = height;
		this.pixels = new boolean[width * height];
	}

	/**
	 * Draws text without smoothing, which also makes the font use its own instructions for lining up with pixels.
	 *
	 * @return the text, without any empty space around it
	 */
	static PixelShape of(Font font, String text)
	{
		Rectangle2D bounds = font.getStringBounds(text, new FontRenderContext(null, false, false));
		int width = (int) Math.ceil(bounds.getWidth()) + font.getSize() * 2;
		int height = (int) Math.ceil(bounds.getHeight()) + font.getSize() * 2;
		BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = image.createGraphics();
		graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
		graphics.setFont(font);
		graphics.drawString(text, font.getSize(), font.getSize() - (int) Math.floor(bounds.getY()));
		graphics.dispose();

		PixelShape shape = new PixelShape(width, height);
		for (int y = 0; y < height; y++)
		{
			for (int x = 0; x < width; x++)
			{
				shape.set(x, y, image.getRGB(x, y) >>> 24 != 0);
			}
		}
		return shape.trim();
	}

	void set(int x, int y, boolean on)
	{
		pixels[y * width + x] = on;
	}

	boolean get(int x, int y)
	{
		return x >= 0 && y >= 0 && x < width && y < height && pixels[y * width + x];
	}

	/**
	 * @return this shape with every pixel made into a square of them
	 */
	PixelShape enlarge(int times)
	{
		PixelShape result = new PixelShape(width * times, height * times);
		for (int y = 0; y < result.height; y++)
		{
			for (int x = 0; x < result.width; x++)
			{
				result.set(x, y, get(x / times, y / times));
			}
		}
		return result;
	}

	/**
	 * @return this shape made one pixel bigger on every side
	 */
	PixelShape grow(boolean corners)
	{
		PixelShape result = new PixelShape(width + 2, height + 2);
		for (int y = 0; y < result.height; y++)
		{
			for (int x = 0; x < result.width; x++)
			{
				int ax = x - 1;
				int ay = y - 1;
				boolean on = get(ax, ay) || get(ax - 1, ay) || get(ax + 1, ay) || get(ax, ay - 1) || get(ax, ay + 1);
				if (corners)
				{
					on |= get(ax - 1, ay - 1) || get(ax + 1, ay - 1) || get(ax - 1, ay + 1) || get(ax + 1, ay + 1);
				}
				result.set(x, y, on);
			}
		}
		return result;
	}

	/**
	 * @return this shape with the holes in it, such as the middle of a 0, filled in
	 */
	PixelShape fillHoles()
	{
		// Spread inwards from the edges: whatever can't be reached is either part of the shape or a hole in it
		boolean[] reached = new boolean[pixels.length];
		Deque<Integer> queue = new ArrayDeque<>();
		for (int i = 0; i < pixels.length; i++)
		{
			int x = i % width;
			int y = i / width;
			if (!pixels[i] && (x == 0 || y == 0 || x == width - 1 || y == height - 1))
			{
				reached[i] = true;
				queue.add(i);
			}
		}
		while (!queue.isEmpty())
		{
			int i = queue.remove();
			int x = i % width;
			int y = i / width;
			for (int[] step : STEPS)
			{
				int nx = x + step[0];
				int ny = y + step[1];
				int next = ny * width + nx;
				if (nx >= 0 && ny >= 0 && nx < width && ny < height && !pixels[next] && !reached[next])
				{
					reached[next] = true;
					queue.add(next);
				}
			}
		}

		PixelShape result = new PixelShape(width, height);
		for (int i = 0; i < pixels.length; i++)
		{
			result.pixels[i] = !reached[i];
		}
		return result;
	}

	PixelShape trim()
	{
		int left = width;
		int right = -1;
		int top = height;
		int bottom = -1;
		for (int y = 0; y < height; y++)
		{
			for (int x = 0; x < width; x++)
			{
				if (get(x, y))
				{
					left = Math.min(left, x);
					right = Math.max(right, x);
					top = Math.min(top, y);
					bottom = Math.max(bottom, y);
				}
			}
		}
		if (right < 0)
		{
			return new PixelShape(1, 1);
		}

		PixelShape result = new PixelShape(right - left + 1, bottom - top + 1);
		for (int y = 0; y < result.height; y++)
		{
			for (int x = 0; x < result.width; x++)
			{
				result.set(x, y, get(left + x, top + y));
			}
		}
		return result;
	}

	/**
	 * Fills this shape on an image with a solid colour.
	 */
	void paint(BufferedImage image, int left, int top, int rgb)
	{
		for (int y = 0; y < height; y++)
		{
			for (int x = 0; x < width; x++)
			{
				if (get(x, y))
				{
					image.setRGB(left + x, top + y, rgb);
				}
			}
		}
	}
}
