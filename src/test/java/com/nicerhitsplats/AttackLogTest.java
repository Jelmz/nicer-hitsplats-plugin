package com.nicerhitsplats;

import static com.nicerhitsplats.AttackStyle.CANNON;
import static com.nicerhitsplats.AttackStyle.MAGIC;
import static com.nicerhitsplats.AttackStyle.MELEE;
import static com.nicerhitsplats.AttackStyle.RANGED;
import java.lang.reflect.Proxy;
import net.runelite.api.Actor;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class AttackLogTest
{
	private final AttackLog log = new AttackLog();
	private final Actor me = actor();
	private final Actor someone = actor();
	private final Actor monster = actor();

	private static Actor actor()
	{
		// The log only ever compares actors by identity
		return (Actor) Proxy.newProxyInstance(Actor.class.getClassLoader(), new Class[]{Actor.class}, (p, m, a) -> null);
	}

	@Test
	public void switchingWeaponsBeforeAnArrowLandsKeepsBothStyles()
	{
		// An arrow from 10 tiles away takes 3 ticks to land, a sword 1
		log.add(me, monster, RANGED, 10, false, 100);
		assertEquals(RANGED, log.find(monster, a -> true, 102).getStyle());
		log.add(me, monster, MELEE, 1, false, 104);
		assertEquals(RANGED, log.find(monster, a -> true, 103).getStyle());
		assertEquals(MELEE, log.find(monster, a -> true, 105).getStyle());
	}

	@Test
	public void experienceBeatsAGuessWhicheverComesFirst()
	{
		log.add(me, monster, MELEE, 1, false, 100);
		log.add(me, monster, MAGIC, 1, true, 100);
		assertEquals(MAGIC, log.find(monster, a -> true, 101).getStyle());
		log.add(me, monster, MELEE, 1, false, 100);
		assertEquals(MAGIC, log.find(monster, a -> true, 101).getStyle());
	}

	@Test
	public void tellsAttackersApart()
	{
		log.add(me, monster, MELEE, 1, false, 100);
		log.add(someone, monster, RANGED, 1, false, 100);
		assertEquals(MELEE, log.find(monster, a -> a.getAttacker() == me, 101).getStyle());
		assertEquals(RANGED, log.find(monster, a -> a.getAttacker() == someone, 101).getStyle());
	}

	@Test
	public void doesNotExplainAHitWithAnOldAttack()
	{
		log.add(me, monster, MELEE, 1, false, 100);
		assertNull(log.find(monster, a -> true, 104));
	}

	@Test
	public void givesTheSecondOfTwoHitsToTheCannon()
	{
		log.add(me, monster, MELEE, 1, false, 100);
		log.addHelper(me, monster, CANNON, 100, 101);
		assertEquals(MELEE, log.find(monster, a -> true, 101).getStyle());
		assertEquals(CANNON, log.find(monster, a -> true, 101).getStyle());
		// The cannonball is spent, so anything more is from an attack that hits several times
		assertEquals(MELEE, log.find(monster, a -> true, 101).getStyle());
	}

	@Test
	public void marksOnlyThePlayersOwnAttackAsSpecial()
	{
		log.addHelper(me, monster, CANNON, 100, 101);
		log.add(me, monster, MELEE, 1, false, 100);
		log.markSpecial(me, 100);
		// Learning the style for certain doesn't lose the special attack
		log.add(me, monster, RANGED, 1, true, 100);
		assertTrue(log.find(monster, a -> a.getStyle() == RANGED, 101).isSpecial());
		assertFalse(log.find(monster, a -> a.getStyle() == CANNON, 101).isSpecial());
	}
}
