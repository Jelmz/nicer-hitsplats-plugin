package com.nicerhitsplats;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class PixelShapeTest
{
	private static PixelShape shape(String... rows)
	{
		PixelShape shape = new PixelShape(rows[0].length(), rows.length);
		for (int y = 0; y < rows.length; y++)
		{
			for (int x = 0; x < rows[y].length(); x++)
			{
				shape.set(x, y, rows[y].charAt(x) == '#');
			}
		}
		return shape;
	}

	@Test
	public void fillsOnlyWhatIsClosedOff()
	{
		assertTrue(shape("###", "#.#", "###").fillHoles().get(1, 1));
		assertFalse(shape("###", "#..", "###").fillHoles().get(1, 1));
		assertFalse(shape("#.#", "#.#", "###").fillHoles().get(1, 0));
	}
}
