package com.nicerhitsplats;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.runelite.api.HitsplatID;

/**
 * Groups the game's hitsplat types by how we show them.
 */
@Getter
@RequiredArgsConstructor
enum HitKind
{
	DAMAGE(null),
	MAX(HitIcon.STAR),
	MISS(HitIcon.SHIELD),
	HEAL(HitIcon.HEART),
	POISON(HitIcon.DROP),
	VENOM(HitIcon.DROP),
	DISEASE(HitIcon.DROP),
	BLEED(HitIcon.DROP),
	BURN(HitIcon.FLAME),
	CORRUPTION(HitIcon.SPARKLE),
	PRAYER(HitIcon.SPARKLE),
	SANITY(HitIcon.SPARKLE),
	SHIELD(HitIcon.SHIELD),
	ARMOUR(HitIcon.SHIELD),
	CHARGE(null),
	UNCHARGE(null),
	POISE(null),
	/**
	 * Types added to the game after this was written.
	 */
	UNKNOWN(null);

	/**
	 * The symbol to show beside the number, or null for none.
	 */
	private final HitIcon icon;

	/**
	 * @return whether it is ordinary damage, rather than something worth seeing however small it is
	 */
	boolean isDamage()
	{
		switch (this)
		{
			case DAMAGE:
			case POISON:
			case VENOM:
			case DISEASE:
			case BLEED:
			case BURN:
				return true;
			default:
				return false;
		}
	}

	static HitKind of(int type)
	{
		switch (type)
		{
			case HitsplatID.DAMAGE_ME:
			case HitsplatID.DAMAGE_OTHER:
				return DAMAGE;
			case HitsplatID.DAMAGE_MAX_ME:
			case HitsplatID.DAMAGE_MAX_ME_CYAN:
			case HitsplatID.DAMAGE_MAX_ME_ORANGE:
			case HitsplatID.DAMAGE_MAX_ME_YELLOW:
			case HitsplatID.DAMAGE_MAX_ME_WHITE:
			case HitsplatID.DAMAGE_MAX_ME_POISE:
				return MAX;
			case HitsplatID.BLOCK_ME:
			case HitsplatID.BLOCK_OTHER:
				return MISS;
			case HitsplatID.HEAL:
				return HEAL;
			case HitsplatID.POISON:
				return POISON;
			case HitsplatID.VENOM:
				return VENOM;
			case HitsplatID.DISEASE:
			case HitsplatID.DISEASE_BLOCKED:
				return DISEASE;
			case HitsplatID.BLEED:
				return BLEED;
			case HitsplatID.BURN:
				return BURN;
			case HitsplatID.CORRUPTION:
			case HitsplatID.DOOM:
				return CORRUPTION;
			case HitsplatID.PRAYER_DRAIN:
				return PRAYER;
			case HitsplatID.SANITY_DRAIN:
			case HitsplatID.SANITY_RESTORE:
				return SANITY;
			case HitsplatID.DAMAGE_ME_CYAN:
			case HitsplatID.DAMAGE_OTHER_CYAN:
				return SHIELD;
			case HitsplatID.DAMAGE_ME_ORANGE:
			case HitsplatID.DAMAGE_OTHER_ORANGE:
				return ARMOUR;
			case HitsplatID.DAMAGE_ME_YELLOW:
			case HitsplatID.DAMAGE_OTHER_YELLOW:
			case HitsplatID.CYAN_UP:
				return CHARGE;
			case HitsplatID.DAMAGE_ME_WHITE:
			case HitsplatID.DAMAGE_OTHER_WHITE:
			case HitsplatID.CYAN_DOWN:
				return UNCHARGE;
			case HitsplatID.DAMAGE_ME_POISE:
			case HitsplatID.DAMAGE_OTHER_POISE:
				return POISE;
			default:
				return UNKNOWN;
		}
	}
}
