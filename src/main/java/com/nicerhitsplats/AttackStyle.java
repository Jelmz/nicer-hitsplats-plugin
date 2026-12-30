package com.nicerhitsplats;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.runelite.api.gameval.AnimationID;
import net.runelite.client.game.ItemEquipmentStats;

@Getter
@RequiredArgsConstructor
enum AttackStyle
{
	MELEE(HitIcon.SWORD),
	RANGED(HitIcon.BOW),
	MAGIC(HitIcon.WIZARD_HAT),
	CANNON(HitIcon.CANNONBALL),
	THRALL(HitIcon.SKULL);

	private final HitIcon icon;

	/**
	 * @return how a weapon attacks when it isn't used to cast a spell, going by what it gives the most accuracy in
	 */
	static AttackStyle ofWeapon(ItemEquipmentStats stats)
	{
		int melee = Math.max(stats.getAstab(), Math.max(stats.getAslash(), stats.getAcrush()));
		if (stats.getArange() > melee && stats.getArange() >= stats.getAmagic())
		{
			return RANGED;
		}
		return stats.getAmagic() > melee ? MAGIC : MELEE;
	}

	/**
	 * @return whether an animation is of a player casting a combat spell, which can be done with any weapon
	 */
	static boolean isSpell(int animation)
	{
		switch (animation)
		{
			case AnimationID.HUMAN_CASTIBANBLAST:
			case AnimationID.HUMAN_IBANS_ORN_CAST:
			case AnimationID.HUMAN_IBANS_ORN_SEA_CAST:
			case AnimationID.HUMAN_IBANS_ORN_SWAMP_CAST:
			case AnimationID.HUMAN_CASTENTANGLE:
			case AnimationID.HUMAN_CASTENTANGLE_STAFF:
			case AnimationID.HUMAN_CASTSTRIKE:
			case AnimationID.HUMAN_CASTSTRIKE_STAFF:
			case AnimationID.HUMAN_CASTSTRIKE_WALKMERGE:
			case AnimationID.HUMAN_CASTSTRIKE_STAFF_WALKMERGE:
			case AnimationID.HUMAN_CASTCRUMBLEUNDEAD:
			case AnimationID.HUMAN_CASTCRUMBLEUNDEAD_STAFF:
			case AnimationID.HUMAN_CASTWAVE:
			case AnimationID.HUMAN_CASTWAVE_STAFF:
			case AnimationID.HUMAN_CASTWAVE_WALKMERGE:
			case AnimationID.HUMAN_CASTWAVE_STAFF_WALKMERGE:
			case AnimationID.HUMAN_CAST_SURGE:
			case AnimationID.HUMAN_CAST_SURGE_FAST:
			case AnimationID.HUMAN_CAST_SURGE_WALKMERGE:
			case AnimationID.HUMAN_CASTING:
			case AnimationID.HUMAN_SPELLCAST_GRASP:
			case AnimationID.HUMAN_SPELLCAST_DEMONBANE:
			case AnimationID.SLAYER_MAGICDART_CAST:
			case AnimationID.ZAROS_CASTING:
			case AnimationID.ZAROS_CASTING_WALKMERGE:
			case AnimationID.ZAROS_VERTICAL_CASTING:
			case AnimationID.ZAROS_VERTICAL_CASTING_PRIORITY:
			case AnimationID.ZAROS_VERTICAL_CASTING_WALKMERGE:
				return true;
			default:
				return false;
		}
	}
}
