package com.nicerhitsplats;

import java.awt.Rectangle;
import java.util.Arrays;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class PixelPatchTest
{
	private static final int WIDTH = 8;
	private static final int HEIGHT = 6;

	private static int[] frame()
	{
		int[] pixels = new int[WIDTH * HEIGHT];
		Arrays.setAll(pixels, i -> i);
		return pixels;
	}

	@Test
	public void restoresOnlyItsOwnArea()
	{
		int[] pixels = frame();
		PixelPatch patch = new PixelPatch(pixels, WIDTH, HEIGHT, new Rectangle(2, 1, 3, 2));
		Arrays.fill(pixels, -1);
		patch.restore(pixels, WIDTH, HEIGHT);

		for (int i = 0; i < pixels.length; i++)
		{
			int x = i % WIDTH, y = i / WIDTH;
			boolean inside = x >= 2 && x < 5 && y >= 1 && y < 3;
			assertEquals(inside ? i : -1, pixels[i]);
		}
	}

	@Test
	public void clipsAtTheEdgesOfTheFrame()
	{
		for (Rectangle area : new Rectangle[]{
			new Rectangle(-3, -3, 5, 5), new Rectangle(6, 4, 9, 9), new Rectangle(50, 50, 4, 4), new Rectangle(-9, 0, 4, 4)})
		{
			int[] pixels = frame();
			new PixelPatch(pixels, WIDTH, HEIGHT, area).restore(pixels, WIDTH, HEIGHT);
			assertArrayEquals(frame(), pixels);
		}
	}

	@Test
	public void doesNothingIfTheFrameShrank()
	{
		PixelPatch patch = new PixelPatch(frame(), WIDTH, HEIGHT, new Rectangle(5, 3, 3, 3));
		int[] smaller = new int[4 * 4];
		patch.restore(smaller, 4, 4);
		assertArrayEquals(new int[4 * 4], smaller);
	}
}
