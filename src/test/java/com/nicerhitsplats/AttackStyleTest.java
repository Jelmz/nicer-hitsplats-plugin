package com.nicerhitsplats;

import static org.junit.Assert.assertEquals;
import net.runelite.client.game.ItemEquipmentStats;
import org.junit.Test;

public class AttackStyleTest
{
	private static AttackStyle weapon(int slash, int magic, int ranged)
	{
		return AttackStyle.ofWeapon(ItemEquipmentStats.builder().aslash(slash).amagic(magic).arange(ranged).build());
	}

	@Test
	public void goesByTheHighestAccuracy()
	{
		assertEquals(AttackStyle.MELEE, weapon(82, 0, 0));
		assertEquals(AttackStyle.RANGED, weapon(0, 0, 69));
		assertEquals(AttackStyle.MAGIC, weapon(0, 25, 0));
	}

	@Test
	public void weaponsWithoutBonusesAreMelee()
	{
		assertEquals(AttackStyle.MELEE, weapon(0, 0, 0));
		assertEquals(AttackStyle.MELEE, weapon(-1, -5, -5));
	}
}
