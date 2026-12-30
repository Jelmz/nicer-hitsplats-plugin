package com.nicerhitsplats;

import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.Map;
import javax.inject.Inject;
import net.runelite.api.Actor;
import net.runelite.api.Client;
import net.runelite.api.Hitsplat;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.PlayerComposition;
import net.runelite.api.Projectile;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.SpotanimID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.api.kit.KitType;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.ItemStats;

/**
 * Works out what a hit was dealt with: a player's attack and its style, a cannon or a thrall. Hits from monsters are left alone, since the game gives
 * nothing that tells their ranged and magic attacks apart.
 */
class AttackTracker
{
	private static final float CYCLES_PER_TICK = 30;
	private static final int CANNON_BUILT = 4;
	private static final int CANNON_SIZE = 3;
	private static final int CANNON_EXPERIENCE_TICKS = 4;
	private static final int CANNONBALL_MAX_AGE = 20;
	private static final int THRALL_MAX_HIT = 3;

	private final Client client;
	private final ItemManager itemManager;
	private final AttackLog log = new AttackLog();
	/**
	 * Cannonballs already in the log, and when they were added.
	 */
	private final Map<Projectile, Integer> cannonballs = new IdentityHashMap<>();
	private int cannonFiredTick = Integer.MIN_VALUE;
	private int specialTick = -1;
	private int specialEnergy = -1;
	private final Map<Skill, Integer> experience = new EnumMap<>(Skill.class);

	@Inject
	AttackTracker(Client client, ItemManager itemManager)
	{
		this.client = client;
		this.itemManager = itemManager;
	}

	void onAnimation(Actor actor)
	{
		int animation = actor.getAnimation();
		if (animation != -1 && actor instanceof NPC && actor.getInteracting() != null)
		{
			AttackStyle style = thrallStyle(((NPC) actor).getId());
			if (style != null)
			{
				int tick = client.getTickCount();
				int distance = actor.getWorldLocation().distanceTo(actor.getInteracting().getWorldLocation());
				log.addHelper(actor, actor.getInteracting(), AttackStyle.THRALL, tick, tick + AttackLog.delay(style, distance));
			}
			return;
		}
		if (animation != -1 && actor instanceof Player && actor.getInteracting() != null)
		{
			AttackStyle style = AttackStyle.isSpell(animation) ? AttackStyle.MAGIC : weaponStyle((Player) actor);
			add(actor, style, false);
		}
	}

	void onProjectile(Projectile projectile)
	{
		Actor target = projectile.getTargetActor();
		if (target == null || !isCannonball(projectile.getId()) || cannonballs.containsKey(projectile))
		{
			return;
		}
		int tick = client.getTickCount();
		cannonballs.put(projectile, tick);
		boolean mine = isMyCannon(projectile.getSourcePoint());
		if (mine)
		{
			cannonFiredTick = tick;
		}
		log.addHelper(mine ? client.getLocalPlayer() : null, target, AttackStyle.CANNON, tick,
			tick + Math.round((float) projectile.getRemainingCycles() / CYCLES_PER_TICK));
	}

	/**
	 * Special attacks use up special attack energy, in the same tick as the attack.
	 */
	void onSpecialEnergy(int energy)
	{
		if (energy < specialEnergy)
		{
			specialTick = client.getTickCount();
			log.markSpecial(client.getLocalPlayer(), specialTick);
		}
		specialEnergy = energy;
	}

	private boolean isMyCannon(WorldPoint source)
	{
		if (source == null || client.getVarpValue(VarPlayerID.DROPCANNON) != CANNON_BUILT)
		{
			return false;
		}
		WorldPoint cannon = WorldPoint.fromCoord(client.getVarpValue(VarPlayerID.OWNEDMCANNON));
		return cannon.distanceTo(source) <= CANNON_SIZE;
	}

	private static boolean isCannonball(int projectile)
	{
		switch (projectile)
		{
			case SpotanimID.CANNONBALL_TRAVEL:
			case SpotanimID.CANNONBALL_TRAVEL_GRANITE:
			case SpotanimID.CANNONBALL_TRAVEL_LEAGUE:
			case SpotanimID.CANNONBALL_TRAVEL_GRANITE_LEAGUE:
				return true;
			default:
				return false;
		}
	}

	/**
	 * @return how a thrall attacks, or null if the NPC isn't one
	 */
	private static AttackStyle thrallStyle(int npc)
	{
		switch (npc)
		{
			case NpcID.ARCEUUS_THRALL_GHOST_LESSER:
			case NpcID.ARCEUUS_THRALL_GHOST_SUPERIOR:
			case NpcID.ARCEUUS_THRALL_GHOST_GREATER:
			case NpcID.THRALL_IMP_MAGIC_LESSER:
			case NpcID.THRALL_IMP_MAGIC_SUPERIOR:
			case NpcID.THRALL_IMP_MAGIC_GREATER:
				return AttackStyle.MAGIC;
			case NpcID.ARCEUUS_THRALL_SKELETON_LESSER:
			case NpcID.ARCEUUS_THRALL_SKELETON_SUPERIOR:
			case NpcID.ARCEUUS_THRALL_SKELETON_GREATER:
			case NpcID.THRALL_IMP_RANGED_LESSER:
			case NpcID.THRALL_IMP_RANGED_SUPERIOR:
			case NpcID.THRALL_IMP_RANGED_GREATER:
				return AttackStyle.RANGED;
			case NpcID.ARCEUUS_THRALL_ZOMBIE_LESSER:
			case NpcID.ARCEUUS_THRALL_ZOMBIE_SUPERIOR:
			case NpcID.ARCEUUS_THRALL_ZOMBIE_GREATER:
			case NpcID.THRALL_IMP_MELEE_LESSER:
			case NpcID.THRALL_IMP_MELEE_SUPERIOR:
			case NpcID.THRALL_IMP_MELEE_GREATER:
				return AttackStyle.MELEE;
			default:
				return null;
		}
	}

	/**
	 * The experience you get is the surest sign of the style you used.
	 */
	void onExperience(Skill skill, int xp)
	{
		Integer before = experience.put(skill, xp);
		Player player = client.getLocalPlayer();
		if (before == null || xp <= before || player == null || player.getInteracting() == null)
		{
			return;
		}

		switch (skill)
		{
			case RANGED:
				// Cannons give ranged experience too
				if (client.getTickCount() - (long) cannonFiredTick > CANNON_EXPERIENCE_TICKS)
				{
					add(player, AttackStyle.RANGED, true);
				}
				break;
			case MAGIC:
				add(player, AttackStyle.MAGIC, true);
				break;
			case ATTACK:
			case STRENGTH:
				add(player, AttackStyle.MELEE, true);
				break;
		}
	}

	private void add(Actor attacker, AttackStyle style, boolean certain)
	{
		if (style != null)
		{
			Actor target = attacker.getInteracting();
			int distance = attacker.getWorldLocation().distanceTo(target.getWorldLocation());
			int tick = client.getTickCount();
			log.add(attacker, target, style, distance, certain, tick);
			if (tick == specialTick && attacker == client.getLocalPlayer())
			{
				log.markSpecial(attacker, tick);
			}
		}
	}

	Cause causeOf(Actor target, Hitsplat hitsplat)
	{
		HitKind kind = HitKind.of(hitsplat.getHitsplatType());
		if (kind != HitKind.DAMAGE && kind != HitKind.MAX && kind != HitKind.MISS)
		{
			return Cause.UNKNOWN;
		}

		Player me = client.getLocalPlayer();
		int tick = client.getTickCount();

		if (target instanceof Player)
		{
			// Hits on you count as yours, whoever dealt them
			return cause(log.find(target, attack -> attack.getTarget() == target, tick), null);
		}

		if (hitsplat.getAmount() <= THRALL_MAX_HIT
			&& (!hitsplat.isMine() || client.getVarbitValue(VarbitID.ARCEUUS_RESURRECTION_ACTIVE) == 1))
		{
			AttackLog.Attack thrall = log.find(target,
				attack -> attack.getStyle() == AttackStyle.THRALL && attack.getTarget() == target, tick);
			if (thrall != null)
			{
				return cause(thrall, null);
			}
		}

		if (hitsplat.isMine())
		{
			// Not only on your target, as some attacks hit everything around it
			return cause(log.find(target, attack -> attack.getAttacker() == me
				&& (!attack.isHelper() || attack.getTarget() == target), tick), me);
		}

		AttackLog.Attack attack = log.find(target, a -> a.getAttacker() != me && a.getTarget() == target
			&& a.getStyle() != AttackStyle.THRALL, tick);
		return attack != null ? cause(attack, null) : new Cause(sharedStyle(target, me), false);
	}

	/**
	 * @param fallback whose weapon to go by if there is no attack, or null for nobody's
	 */
	private Cause cause(AttackLog.Attack attack, Player fallback)
	{
		if (attack != null)
		{
			return new Cause(attack.getStyle(), attack.isSpecial());
		}
		return fallback != null ? new Cause(weaponStyle(fallback), false) : Cause.UNKNOWN;
	}

	/**
	 * @return the style of the other players fighting a target if they all use the same one, otherwise null
	 */
	private AttackStyle sharedStyle(Actor target, Player me)
	{
		AttackStyle shared = null;
		for (Player player : client.getTopLevelWorldView().players())
		{
			if (player == null || player == me || player.getInteracting() != target)
			{
				continue;
			}
			AttackStyle style = weaponStyle(player);
			if (style == null || shared != null && shared != style)
			{
				return null;
			}
			shared = style;
		}
		return shared;
	}

	private AttackStyle weaponStyle(Player player)
	{
		PlayerComposition composition = player.getPlayerComposition();
		if (composition == null)
		{
			return null;
		}
		int weapon = composition.getEquipmentId(KitType.WEAPON);
		if (weapon < 0)
		{
			return AttackStyle.MELEE;
		}
		ItemStats stats = itemManager.getItemStats(weapon);
		return stats == null || stats.getEquipment() == null ? null : AttackStyle.ofWeapon(stats.getEquipment());
	}

	void removeOld()
	{
		int tick = client.getTickCount();
		log.removeOld(tick);
		cannonballs.values().removeIf(added -> tick - added > CANNONBALL_MAX_AGE);
	}

	void clear()
	{
		log.clear();
		experience.clear();
		cannonballs.clear();
		cannonFiredTick = Integer.MIN_VALUE;
		specialTick = -1;
	}
}
