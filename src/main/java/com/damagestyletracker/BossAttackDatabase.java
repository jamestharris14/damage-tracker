package com.damagestyletracker;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.SpotanimID;

public final class BossAttackDatabase
{
	@Getter
	@RequiredArgsConstructor
	public static class ProjectileProfile
	{
		private final AttackStyle style;
		private final String defaultSourceName;
	}

	@Getter
	@RequiredArgsConstructor
	public static class AnimationProfile
	{
		private final AttackStyle style;
		private final int tickDelay;
		private final boolean multiTargetOrAoe;
		private final boolean expectsProjectile;
	}

	private static final Map<Integer, ProjectileProfile> PROJECTILE_PROFILES = new HashMap<>();
	private static final Map<Integer, AnimationProfile> ANIMATION_PROFILES = new HashMap<>();
	private static final Set<Integer> IGNORED_NON_ATTACK_ANIMATIONS = new HashSet<>();
	private static final Map<String, AttackStyle> SINGLE_STYLE_NPCS = new HashMap<>();
	private static final Set<String> AOE_BOSS_NAMES = new HashSet<>();

	static
	{
		registerGodWarsDungeon();
		registerDagannothKings();
		registerTombsOfAmascut();
		registerChambersOfXeric();
		registerTheatreOfBlood();
		registerSlayerAndMidGameBosses();
		registerSoloAndEndgameBosses();
		registerDesertTreasure2Bosses();
		registerFightCavesInfernoAndColosseum();
		registerCommonSpellAndRangedProjectiles();
	}

	private BossAttackDatabase()
	{
	}

	private static void registerProjectile(int projectileId, AttackStyle style, String defaultSource)
	{
		PROJECTILE_PROFILES.put(projectileId, new ProjectileProfile(style, defaultSource));
	}

	private static void registerAnimation(int animId, AttackStyle style, int tickDelay, boolean aoe, boolean expectsProj)
	{
		ANIMATION_PROFILES.put(animId, new AnimationProfile(style, tickDelay, aoe, expectsProj));
	}

	private static void ignoreAnimations(int... animIds)
	{
		for (int id : animIds)
		{
			IGNORED_NON_ATTACK_ANIMATIONS.add(id);
		}
	}

	private static void registerSingleStyleNpc(String lowerName, AttackStyle style)
	{
		SINGLE_STYLE_NPCS.put(lowerName.toLowerCase(Locale.ROOT), style);
	}

	private static void registerAoeBoss(String... names)
	{
		for (String name : names)
		{
			AOE_BOSS_NAMES.add(name.toLowerCase(Locale.ROOT));
		}
	}

	private static void registerGodWarsDungeon()
	{
		registerAoeBoss(
			"general graardor",
			"k'ril tsutsaroth",
			"commander zilyana",
			"kree'arra",
			"nex"
		);

		// Bandos
		registerAnimation(AnimationID.GODWARS_BANDOS_ATTACK, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.GODWARS_BANDOS_ATTACK_NOSOUND, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.GODWARS_BANDOS_RANGED, AttackStyle.RANGED, 2, true, true);
		registerAnimation(AnimationID.GODWARS_BANDOS_RANGED_NOSOUND, AttackStyle.RANGED, 2, true, true);
		registerProjectile(SpotanimID.GODWARS_BANDOS_PROJ, AttackStyle.RANGED, "General Graardor");
		ignoreAnimations(
			AnimationID.GODWARS_BANDOS_WALK,
			AnimationID.GODWARS_BANDOS_READY,
			AnimationID.GODWARS_BANDOS_DEFEND,
			AnimationID.GODWARS_BANDOS_DEATH
		);

		registerAnimation(AnimationID.SLICE_SURFACE_GOBLIN_SERGENT_ATTACK, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.GODWARS_SERGEANT_GOBLIN2_SONIC, AttackStyle.MAGIC, 2, false, true);
		registerAnimation(AnimationID.GODWARS_SERGEANT_GOBLIN3_RANGED, AttackStyle.RANGED, 2, false, true);
		registerProjectile(SpotanimID.GODWARS_GOBLIN2_SONIC_ATTK_PROJ, AttackStyle.MAGIC, "Sergeant Steelwill");
		registerProjectile(SpotanimID.GODWARS_GOBLIN3_HANDAXE_PROJ, AttackStyle.RANGED, "Sergeant Grimspike");
		registerSingleStyleNpc("sergeant strongstack", AttackStyle.MELEE);
		registerSingleStyleNpc("sergeant steelwill", AttackStyle.MAGIC);
		registerSingleStyleNpc("sergeant grimspike", AttackStyle.RANGED);

		// Zamorak
		registerAnimation(AnimationID.GODWARS_ZAMORAK_ATTACK, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.GODWARS_ZAMORAK_MAGIC_ATTACK, AttackStyle.MAGIC, 1, true, true);
		registerProjectile(SpotanimID.GODWARS_ZAMORAK_MAGIC_ATTACK_PROJ, AttackStyle.MAGIC, "K'ril Tsutsaroth");
		ignoreAnimations(
			AnimationID.GODWARS_ZAMORAK_WALK,
			AnimationID.GODWARS_ZAMORAK_READY,
			AnimationID.GODWARS_ZAMORAK_DEFEND,
			AnimationID.GODWARS_ZAMORAK_DEATH
		);

		registerAnimation(AnimationID.DEMON_ATTACK, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.DEMON_UPDATE_FIREBALL_CAST, AttackStyle.MAGIC, 2, false, true);
		registerAnimation(AnimationID.GODWARS_ZAMORAK_BDYGRD_RANGED, AttackStyle.RANGED, 2, false, true);
		registerProjectile(SpotanimID.GODWARS_BLACK_DEMON_FIREBALL_PROJ, AttackStyle.MAGIC, "Balfrug Kreeyath");
		registerProjectile(SpotanimID.GODWARS_ZAMORAK_BDYGRD_RANGED_PROJ, AttackStyle.RANGED, "Zakl'n Gritch");
		registerSingleStyleNpc("tstanon karlak", AttackStyle.MELEE);
		registerSingleStyleNpc("balfrug kreeyath", AttackStyle.MAGIC);
		registerSingleStyleNpc("zakl'n gritch", AttackStyle.RANGED);

		// Saradomin
		registerAnimation(AnimationID.GODWARS_SARADOMIN_ATTACK, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.GODWARS_SARADOMIN_MAGIC_ATTACK, AttackStyle.MAGIC, 1, true, false);
		ignoreAnimations(
			AnimationID.GODWARS_SARADOMIN_WALK,
			AnimationID.GODWARS_SARADOMIN_READY,
			AnimationID.GODWARS_SARADOMIN_DEFEND,
			AnimationID.GODWARS_SARADOMIN_DEATH
		);

		registerAnimation(AnimationID.GODWARS_LION_ATTACK, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.GODWARS_LION_MAGIC_ATTACK, AttackStyle.MAGIC, 2, false, true);
		registerAnimation(AnimationID.GODWARS_CENTAUR_ATTACK_RANGED, AttackStyle.RANGED, 2, false, true);
		registerProjectile(SpotanimID.GODWARS_LION_MAGIC_PROJ, AttackStyle.MAGIC, "Growler");
		registerProjectile(SpotanimID.GODWARS_CENTAUR_ARROW_PROJ, AttackStyle.RANGED, "Bree");
		ignoreAnimations(
			AnimationID.GODWARS_LION_DEFEND,
			AnimationID.GODWARS_LION_DEATH,
			AnimationID.GODWARS_CENTAUR_DEFEND,
			AnimationID.GODWARS_CENTAUR_DEATH
		);
		registerSingleStyleNpc("starlight", AttackStyle.MELEE);
		registerSingleStyleNpc("growler", AttackStyle.MAGIC);
		registerSingleStyleNpc("bree", AttackStyle.RANGED);

		// Armadyl
		registerAnimation(AnimationID.GODWARS_ARMADYL_AVATAR_CLAW_ATTACK, AttackStyle.MELEE, 0, false, false);
		registerProjectile(SpotanimID.GODWARS_ARMADYL_AVATAR_WIND_ATTACK_SPOTANIM, AttackStyle.RANGED, "Kree'arra");
		registerProjectile(SpotanimID.GODWARS_ARMADYL_AVATAR_MAGIC_ATTACK_SPOTANIM, AttackStyle.MAGIC, "Kree'arra");
		ignoreAnimations(
			AnimationID.GODWARS_ARMADYL_AVATAR_READY,
			AnimationID.GODWARS_ARMADYL_AVATAR_WALK,
			AnimationID.GODWARS_ARMADYL_AVATAR_DEFEND,
			AnimationID.GODWARS_ARMADYL_AVATAR_DEATH,
			AnimationID.GODWARS_ARMADYL_AVATAR_WIND_ATTACK,
			AnimationID.GODWARS_ARMADYL_DEFEND,
			AnimationID.GODWARS_ARMADYL_DEATH
		);

		registerAnimation(AnimationID.GODWARS_SPIRITUAL_ARMADYL_WARRIOR_MAGIC, AttackStyle.MAGIC, 2, false, true);
		registerAnimation(AnimationID.GODWARS_ARMADYL_SPEAR_ATTACK, AttackStyle.RANGED, 2, false, true);
		registerAnimation(AnimationID.GODWARS_ARMADYL_SWORD_ATTACK, AttackStyle.MELEE, 0, false, false);
		registerProjectile(SpotanimID.GODWARS_SPIRITUAL_ARMADYL_WARRIOR_MAGIC_SPOTANIM, AttackStyle.MAGIC, "Wingman Skree");
		registerProjectile(SpotanimID.GODWARS_ARMADYL_SPEAR_TRAVEL_SPOTANIM, AttackStyle.RANGED, "Flockleader Geerin");
		registerProjectile(SpotanimID.GODWARS_ARMADYL_AXE_TRAVEL_SPOTANIM, AttackStyle.RANGED, "Flockleader Geerin");
		registerProjectile(SpotanimID.GODWARS_ARMADYL_BOLT_ATTACK_PROJANIM, AttackStyle.RANGED, "Flockleader Geerin");
		registerSingleStyleNpc("wingman skree", AttackStyle.MAGIC);
		registerSingleStyleNpc("flockleader geerin", AttackStyle.RANGED);
		registerSingleStyleNpc("flight kilisa", AttackStyle.MELEE);

		// Nex
		registerAnimation(AnimationID.NEX_ATTACK, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.NEX_SMASH_ATTACK, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.NEX_DASH_ATTACK, AttackStyle.TYPELESS, 1, true, false);
		registerAnimation(AnimationID.NEX_BLAST_AWAY, AttackStyle.TYPELESS, 1, true, false);
		registerProjectile(SpotanimID.NEX_SMOKE_ATTACK_PROJ, AttackStyle.MAGIC, "Nex");
		registerProjectile(SpotanimID.NEX_SMOKE_ATTACK_PROJ_BIG, AttackStyle.MAGIC, "Nex");
		registerProjectile(SpotanimID.NEX_SHADOW_ATTACK_PROJ, AttackStyle.RANGED, "Nex");
		registerProjectile(SpotanimID.NEX_BLOOD_ATTACK_PROJ, AttackStyle.MAGIC, "Nex");
		registerProjectile(SpotanimID.NEX_ICE_ATTACK_PROJ, AttackStyle.MAGIC, "Nex");
		registerProjectile(SpotanimID.NEX_FINALE_ATTACK_PROJ, AttackStyle.MAGIC, "Nex");
		registerProjectile(SpotanimID.NEX_SOULSPLIT_PROJANIM, AttackStyle.MAGIC, "Nex");
		registerProjectile(SpotanimID.NEX_SPOT_LEECH_PROJANIM_DEFENCE, AttackStyle.MAGIC, "Nex");
		registerProjectile(SpotanimID.NEX_ICE_PRISON_PROJ, AttackStyle.TYPELESS, "Nex");
		registerProjectile(SpotanimID.NEX_MUSHROOM_CLOUD_PROJANIM, AttackStyle.TYPELESS, "Nex");
		ignoreAnimations(
			AnimationID.NEX_READY,
			AnimationID.NEX_RUN,
			AnimationID.NEX_DEFEND,
			AnimationID.NEX_DEATH,
			AnimationID.NEX_BLOOD_SIPHON,
			AnimationID.NEX_SUMMON,
			AnimationID.NEX_TURMOIL,
			AnimationID.NEX_CAST_ATTACK,
			AnimationID.NEX_ALTERNATE_CAST_ATTACK
		);
		registerSingleStyleNpc("fumus", AttackStyle.MAGIC);
		registerSingleStyleNpc("umbra", AttackStyle.MAGIC);
		registerSingleStyleNpc("cruor", AttackStyle.MAGIC);
		registerSingleStyleNpc("glacies", AttackStyle.MAGIC);
		registerSingleStyleNpc("blood reaver", AttackStyle.MAGIC);

		registerSingleStyleNpc("spiritual warrior", AttackStyle.MELEE);
		registerSingleStyleNpc("spiritual ranger", AttackStyle.RANGED);
		registerSingleStyleNpc("spiritual mage", AttackStyle.MAGIC);
	}

	private static void registerDagannothKings()
	{
		registerAnimation(AnimationID.DAGANNOTH_MEGANOTH_ATTACK_MELEE, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.DAGANNOTH_MEGANOTH_ATTACK_MAGE, AttackStyle.MAGIC, 2, false, true);
		registerAnimation(AnimationID.DAGANNOTH_MEGANOTH_ATTACK_RANGE, AttackStyle.RANGED, 2, false, true);

		registerProjectile(SpotanimID.DAGANNOTH_SPINE_SPOTANIM_TRAVEL, AttackStyle.RANGED, "Dagannoth Supreme");
		registerProjectile(SpotanimID.DAGANNOTH_SPINE_SPOTANIM_TRAVEL2, AttackStyle.RANGED, "Dagannoth Supreme");
		registerProjectile(SpotanimID.ECHO_DAGANNOTH_SPINE_SPOTANIM_TRAVEL, AttackStyle.RANGED, "Dagannoth Supreme");
		registerProjectile(SpotanimID.LEAGUES_6_DAGANNOTH_SPINE_SPOTANIM_TRAVEL, AttackStyle.RANGED, "Dagannoth Supreme");
		registerProjectile(SpotanimID.DAGANNOTH_ARROW_SPOTANIM_TRAVEL, AttackStyle.RANGED, "Spinolyp");

		ignoreAnimations(
			AnimationID.DAGANNOTH_MEGANOTH_WALK,
			AnimationID.DAGANNOTH_MEGANOTH_READY,
			AnimationID.DAGANNOTH_MEGANOTH_DEFEND,
			AnimationID.DAGANNOTH_MEGANOTH_DEATH,
			AnimationID.DAGANNOTH_WATER_CREATURE_WALK,
			AnimationID.DAGANNOTH_WATER_CREATURE_READY,
			AnimationID.DAGANNOTH_WATER_CREATURE_DEFEND,
			AnimationID.DAGANNOTH_WATER_CREATURE_DEATH,
			AnimationID.DAGANNOTH_WATER_CREATURE_ATTACK
		);

		registerSingleStyleNpc("dagannoth rex", AttackStyle.MELEE);
		registerSingleStyleNpc("dagannoth prime", AttackStyle.MAGIC);
		registerSingleStyleNpc("dagannoth supreme", AttackStyle.RANGED);
	}

	private static void registerTombsOfAmascut()
	{
		registerAoeBoss(
			"akkha",
			"akkha's shadow",
			"ba-ba",
			"kephri",
			"zebak",
			"obelisk",
			"elidinis' warden",
			"tumeken's warden"
		);

		// Akkha
		registerAnimation(AnimationID.NPC_AKKHA_ATTACK_MELEE_SPEAR, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.NPC_AKKHA_ATTACK_MELEE_SWORD, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.NPC_AKKHA_ATTACK_MELEE_SWORD_HIGHPRIO, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.NPC_AKKHA_ATTACK_RANGED_SPEAR, AttackStyle.RANGED, 2, true, true);
		registerAnimation(AnimationID.NPC_AKKHA_ATTACK_RANGED_SWORD, AttackStyle.RANGED, 2, true, true);
		registerAnimation(AnimationID.NPC_AKKHA_ATTACK_MAGIC_SPEAR, AttackStyle.MAGIC, 2, true, true);
		registerAnimation(AnimationID.NPC_AKKHA_ATTACK_MAGIC_SWORD, AttackStyle.MAGIC, 2, true, true);
		registerProjectile(SpotanimID.AKKHA_MAGIC_TRAVEL, AttackStyle.MAGIC, "Akkha");
		registerProjectile(SpotanimID.AKKHA_RANGED_TRAVEL, AttackStyle.RANGED, "Akkha");
		ignoreAnimations(
			AnimationID.NPC_AKKHA_IDLE_SPEAR,
			AnimationID.NPC_AKKHA_IDLE_SWORD,
			AnimationID.NPC_AKKHA_DEATH_SPEAR,
			AnimationID.NPC_AKKHA_DEATH_SWORD,
			AnimationID.NPC_AKKHA_SPAWN_SPEAR,
			AnimationID.NPC_AKKHA_SPAWN_SWORD
		);

		// Ba-Ba & Baboons
		registerAnimation(AnimationID.NPC_BABA_ATTACK_MELEE, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.NPC_MANDRILL_ATTACK_MELEE, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.NPC_MANDRILL_ATTACK_RANGED_01, AttackStyle.RANGED, 2, false, true);
		registerAnimation(AnimationID.NPC_MANDRILL_ATTACK_RANGED_02, AttackStyle.RANGED, 2, false, true);
		registerAnimation(AnimationID.NPC_MANDRILL_ATTACK_SPECIAL_RANGED01, AttackStyle.RANGED, 2, true, true);
		registerAnimation(AnimationID.NPC_MANDRILL_ATTACK_MAGIC, AttackStyle.MAGIC, 2, false, true);
		registerAnimation(AnimationID.NPC_MANDRILL_ATTACK_MAGIC_02, AttackStyle.MAGIC, 2, false, true);
		registerAnimation(AnimationID.NPC_MANDRILL_EXPLODE, AttackStyle.TYPELESS, 0, true, false);
		registerProjectile(SpotanimID.TOA_BABA_RANGED_TRAVEL, AttackStyle.RANGED, "Ba-Ba");
		registerProjectile(SpotanimID.TOA_BABA_BALLS_TRAVEL, AttackStyle.TYPELESS, "Ba-Ba");
		registerProjectile(SpotanimID.TOA_BABA_SKULL_PROJ, AttackStyle.TYPELESS, "Ba-Ba");
		registerProjectile(SpotanimID.TOA_BABA_ROCK_FALL, AttackStyle.TYPELESS, "Ba-Ba");
		registerProjectile(SpotanimID.TOA_BABA_ROCK_FALL_FASTER, AttackStyle.TYPELESS, "Ba-Ba");
		registerProjectile(SpotanimID.TOA_BABA_ROCK_FALL_FASTEST, AttackStyle.TYPELESS, "Ba-Ba");
		registerProjectile(SpotanimID.TOA_BABOON_RANGED_TRAVEL_1, AttackStyle.RANGED, "Baboon Thrower");
		registerProjectile(SpotanimID.TOA_BABOON_RANGED_TRAVEL_2, AttackStyle.RANGED, "Baboon Thrower");
		registerProjectile(SpotanimID.TOA_BABOON_MAGIC_TRAVEL_1, AttackStyle.MAGIC, "Baboon Mage");
		registerProjectile(SpotanimID.TOA_BABOON_MAGIC_TRAVEL_2, AttackStyle.MAGIC, "Baboon Mage");
		registerSingleStyleNpc("baboon brawler", AttackStyle.MELEE);
		registerSingleStyleNpc("baboon thrall", AttackStyle.MELEE);
		registerSingleStyleNpc("cursed baboon", AttackStyle.MELEE);
		registerSingleStyleNpc("baboon thrower", AttackStyle.RANGED);
		registerSingleStyleNpc("baboon mage", AttackStyle.MAGIC);
		registerSingleStyleNpc("baboon shaman", AttackStyle.MAGIC);
		registerSingleStyleNpc("volatile baboon", AttackStyle.TYPELESS);

		// Kephri & Scarabs
		registerAnimation(AnimationID.NPC_KEPHRI_ATTACK_RANGED, AttackStyle.TYPELESS, 2, true, true);
		registerAnimation(AnimationID.NPC_KEPHRI_ATTACK_RANGED_RADIAL, AttackStyle.TYPELESS, 2, true, true);
		registerAnimation(AnimationID.NPC_KEPHRI_ATTACK_MAGIC_RADIAL, AttackStyle.TYPELESS, 2, true, true);
		registerAnimation(AnimationID.NPC_SCARAB_ATTACK, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.NPC_SCARAB_RANGED_ATTACK, AttackStyle.RANGED, 2, false, true);
		registerAnimation(AnimationID.NPC_SCARAB_FLYING_ATTACK, AttackStyle.MAGIC, 2, false, true);
		registerProjectile(SpotanimID.VFX_SCARAB_TRAVEL, AttackStyle.TYPELESS, "Kephri");
		registerProjectile(SpotanimID.KEPHRI_KAMIKAZE_SCARAB, AttackStyle.TYPELESS, "Kephri");
		registerProjectile(SpotanimID.TOA_SCARAB_RANGED_PROJECTILE01, AttackStyle.RANGED, "Spitting Scarab");
		registerProjectile(SpotanimID.TOA_SCARAB_RANGED_PROJECTILE02, AttackStyle.RANGED, "Agile Scarab");
		registerProjectile(SpotanimID.TOA_KEPHRI_MAGE_CHARGE, AttackStyle.MAGIC, "Arcane Scarab");
		registerSingleStyleNpc("soldier scarab", AttackStyle.MELEE);
		registerSingleStyleNpc("spitting scarab", AttackStyle.RANGED);
		registerSingleStyleNpc("agile scarab", AttackStyle.RANGED);
		registerSingleStyleNpc("arcane scarab", AttackStyle.MAGIC);

		// Zebak
		registerAnimation(AnimationID.NPC_ZEBAK01_ATTACK_MELEE, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.NPC_ZEBAK02_ATTACK_MELEE, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.NPC_ZEBAK01_ATTACK_MELEE_ENRAGED, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.NPC_ZEBAK02_ATTACK_MELEE_ENRAGED, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.NPC_ZEBAK01_ATTACK_ROAR, AttackStyle.TYPELESS, 1, true, false);
		registerAnimation(AnimationID.NPC_ZEBAK02_ATTACK_ROAR, AttackStyle.TYPELESS, 1, true, false);
		registerProjectile(SpotanimID.ZEBAK_MELEE_PROJANIM_INITIAL, AttackStyle.MELEE, "Zebak");
		registerProjectile(SpotanimID.ZEBAK_MELEE_PROJANIM_SPLIT, AttackStyle.MELEE, "Zebak");
		registerProjectile(SpotanimID.ZEBAK_MAGE_PROJANIM_INITIAL, AttackStyle.MAGIC, "Zebak");
		registerProjectile(SpotanimID.ZEBAK_MAGE_PROJANIM_INITIAL_ENRAGED, AttackStyle.MAGIC, "Zebak");
		registerProjectile(SpotanimID.ZEBAK_MAGE_PROJANIM_SPLIT, AttackStyle.MAGIC, "Zebak");
		registerProjectile(SpotanimID.ZEBAK_MAGE_SPLIT, AttackStyle.MAGIC, "Zebak");
		registerProjectile(SpotanimID.ZEBAK_RANGE_PROJANIM_INITIAL, AttackStyle.RANGED, "Zebak");
		registerProjectile(SpotanimID.ZEBAK_RANGE_PROJANIM_INITIAL_ENRAGED, AttackStyle.RANGED, "Zebak");
		registerProjectile(SpotanimID.ZEBAK_RANGE_PROJANIM_SPLIT, AttackStyle.RANGED, "Zebak");
		registerProjectile(SpotanimID.ZEBAK_RANGED_SPLIT, AttackStyle.RANGED, "Zebak");
		registerProjectile(SpotanimID.ZEBAK_RANGED_FRAGMENT01, AttackStyle.RANGED, "Zebak");
		registerProjectile(SpotanimID.ZEBAK_RANGED_FRAGMENT02, AttackStyle.RANGED, "Zebak");
		registerProjectile(SpotanimID.ZEBAK_RANGED_FRAGMENT03, AttackStyle.RANGED, "Zebak");
		registerProjectile(SpotanimID.ZEBAK_RANGED_FRAGMENT04, AttackStyle.RANGED, "Zebak");
		registerProjectile(SpotanimID.ZEBAK_VOMIT_PROJECTILE0, AttackStyle.TYPELESS, "Zebak");
		registerProjectile(SpotanimID.ZEBAK_ROCK_FALL, AttackStyle.TYPELESS, "Zebak");
		ignoreAnimations(
			AnimationID.NPC_ZEBAK01_IDLE,
			AnimationID.NPC_ZEBAK02_IDLE,
			AnimationID.NPC_ZEBAK01_ATTACK_RANGED,
			AnimationID.NPC_ZEBAK02_ATTACK_RANGED,
			AnimationID.NPC_ZEBAK01_ATTACK_RANGED_ENRAGED,
			AnimationID.NPC_ZEBAK02_ATTACK_RANGED_ENRAGED,
			AnimationID.NPC_ZEBAK01_DEATH,
			AnimationID.NPC_ZEBAK02_DEATH
		);

		// The Wardens
		registerAnimation(AnimationID.NPC_WARDENS_MELEE01, AttackStyle.MELEE, 1, false, false);
		registerAnimation(AnimationID.NPC_WARDENS_RANGED01, AttackStyle.RANGED, 2, true, true);
		registerAnimation(AnimationID.NPC_WARDENS_MAGIC01, AttackStyle.MAGIC, 2, true, true);
		registerAnimation(AnimationID.NPC_WARDENS_ATTACKLEFT01, AttackStyle.TYPELESS, 1, true, false);
		registerAnimation(AnimationID.NPC_WARDENS_ATTACKLEFT02, AttackStyle.TYPELESS, 1, true, false);
		registerAnimation(AnimationID.NPC_WARDENS_ATTACKRIGHT01, AttackStyle.TYPELESS, 1, true, false);
		registerAnimation(AnimationID.NPC_WARDENS_ATTACKRIGHT02, AttackStyle.TYPELESS, 1, true, false);
		registerAnimation(AnimationID.NPC_WARDENS_ATTACKCENTER01, AttackStyle.TYPELESS, 1, true, false);
		registerAnimation(AnimationID.NPC_WARDENS_ATTACKCENTER02, AttackStyle.TYPELESS, 1, true, false);
		registerProjectile(SpotanimID.TOA_WARDENS_PRAYER_MELEE_TRAVEL, AttackStyle.MELEE, "The Wardens");
		registerProjectile(SpotanimID.TOA_WARDENS_PRAYER_RANGED_TRAVEL, AttackStyle.RANGED, "The Wardens");
		registerProjectile(SpotanimID.PROJECTILE_WARDEN_RANGED01, AttackStyle.RANGED, "The Wardens");
		registerProjectile(SpotanimID.TOA_WARDENS_PRAYER_MAGIC_TRAVEL, AttackStyle.MAGIC, "The Wardens");
		registerProjectile(SpotanimID.TOA_WARDENS_PRAYER_MAGIC_TRAVEL_SMALL, AttackStyle.MAGIC, "The Wardens");
		registerProjectile(SpotanimID.SPOTANIM_WARDENS01_MAGIC01_ACTIVATE01, AttackStyle.MAGIC, "The Wardens");
		registerProjectile(SpotanimID.SPOTANIM_WARDENS01_MAGIC02_ACTIVATE01, AttackStyle.MAGIC, "The Wardens");
		registerProjectile(SpotanimID.TOA_WARDENS_ENTOMB_TRAVEL, AttackStyle.TYPELESS, "The Wardens");
		registerProjectile(SpotanimID.FX_WARDENS_BOMB01, AttackStyle.TYPELESS, "Obelisk");
		registerProjectile(SpotanimID.FX_WARDENS_BOMB02, AttackStyle.TYPELESS, "Obelisk");
		registerProjectile(SpotanimID.FX_WARDENS_BOMB03, AttackStyle.TYPELESS, "Obelisk");
		registerProjectile(SpotanimID.SPOTANIM_WARDENS_PHASE01_BALL01, AttackStyle.TYPELESS, "Obelisk");
		registerProjectile(SpotanimID.SPOTANIM_WARDENS_PHASE01_BALL02, AttackStyle.TYPELESS, "Obelisk");
	}

	private static void registerChambersOfXeric()
	{
		registerAoeBoss(
			"great olm",
			"tekton",
			"vasa nistirio",
			"muttadile",
			"vespula",
			"ice demon",
			"vanguard"
		);

		// Great Olm
		registerProjectile(SpotanimID.OLM_FIREBREATH_TRAVEL, AttackStyle.MAGIC, "Great Olm");
		registerProjectile(SpotanimID.OLM_WEAK_MAGE_PROJ, AttackStyle.MAGIC, "Great Olm");
		registerProjectile(SpotanimID.OLM_GENERIC_RANGE_PROJ, AttackStyle.RANGED, "Great Olm");
		registerProjectile(SpotanimID.OLM_WEAK_RANGE_PROJ, AttackStyle.RANGED, "Great Olm");
		registerProjectile(SpotanimID.OLM_WEAK_MELEE_PROJ, AttackStyle.MELEE, "Great Olm");
		registerProjectile(SpotanimID.RAIDS_OLM_SHATTERCRYSTAL, AttackStyle.TYPELESS, "Great Olm");
		registerProjectile(SpotanimID.RAIDS_OLM_CENTRAL_SHATTERCRYSTAL, AttackStyle.TYPELESS, "Great Olm");
		registerProjectile(SpotanimID.OLM_FIREWALL_TRAVEL, AttackStyle.TYPELESS, "Great Olm");
		registerProjectile(SpotanimID.OLM_FIREWALL_TRAVEL_2, AttackStyle.TYPELESS, "Great Olm");
		registerProjectile(SpotanimID.OLM_BURNWITHME_TRAVEL, AttackStyle.TYPELESS, "Great Olm");
		registerProjectile(SpotanimID.OLM_BURNWITHME_TRAVEL_PL, AttackStyle.TYPELESS, "Great Olm");
		registerProjectile(SpotanimID.OLM_CRYSTAL_BOMB_TRAVEL, AttackStyle.TYPELESS, "Great Olm");
		registerProjectile(SpotanimID.OLM_ACID_SPIT, AttackStyle.TYPELESS, "Great Olm");
		registerProjectile(SpotanimID.OLM_HEALME_SPIT, AttackStyle.TYPELESS, "Great Olm");
		registerProjectile(SpotanimID.OLM_CRYSTALROCK_FALLING, AttackStyle.TYPELESS, "Great Olm");

		// Tekton
		registerAnimation(AnimationID.TEKTON_ATTACK_STAB, AttackStyle.MELEE, 0, true, false);
		registerAnimation(AnimationID.TEKTON_SLASH, AttackStyle.MELEE, 0, true, false);
		registerAnimation(AnimationID.TEKTON_HAMMER_CRUSH, AttackStyle.MELEE, 0, true, false);
		registerAnimation(AnimationID.TEKTON_HAMMER_CRUSH_ENRAGED, AttackStyle.MELEE, 0, true, false);
		registerAnimation(AnimationID.TEKTON_ATTACK_STAB_ENRAGED, AttackStyle.MELEE, 0, true, false);
		registerAnimation(AnimationID.TEKTON_SLASH_ENRAGED, AttackStyle.MELEE, 0, true, false);
		ignoreAnimations(
			AnimationID.TEKTON_IDLE,
			AnimationID.TEKTON_WALK,
			AnimationID.TEKTON_READY,
			AnimationID.TEKTON_READY_DEFEND,
			AnimationID.TEKTON_IDLE_ENRAGED,
			AnimationID.TEKTON_WALK_ENRAGED,
			AnimationID.TEKTON_READY_ENRAGED,
			AnimationID.TEKTON_READY_DEFEND_ENRAGED,
			AnimationID.TEKTON_DEATH
		);
		registerSingleStyleNpc("tekton", AttackStyle.MELEE);

		// Vanguards
		registerAnimation(AnimationID.VANGUARD_ATTACK_MELEE, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.VANGUARD_ATTACK_RANGED, AttackStyle.RANGED, 2, true, true);
		registerAnimation(AnimationID.VANGUARD_ATTACK_MAGIC, AttackStyle.MAGIC, 2, true, true);
		registerProjectile(SpotanimID.RAIDS_VANGUARD_MAGIC, AttackStyle.MAGIC, "Vanguard");
		registerProjectile(SpotanimID.RAIDS_VANGUARD_RANGE_0, AttackStyle.RANGED, "Vanguard");
		registerProjectile(SpotanimID.RAIDS_VANGUARD_RANGE_1, AttackStyle.RANGED, "Vanguard");
		registerProjectile(SpotanimID.RAIDS_VANGUARD_RANGE_2, AttackStyle.RANGED, "Vanguard");
		ignoreAnimations(
			AnimationID.VANGUARD_WALK,
			AnimationID.VANGUARD_DEFEND_MELEE,
			AnimationID.VANGUARD_DEFEND_RANGED,
			AnimationID.VANGUARD_DEFEND_MAGIC,
			AnimationID.VANGUARD_DEATH
		);

		// Vasa Nistirio
		registerProjectile(SpotanimID.RAIDS_VASANISTIRIO_MAGIC_TRAVEL, AttackStyle.MAGIC, "Vasa Nistirio");
		registerProjectile(SpotanimID.RAIDS_VASANISTIRIO_RANGE_TRAVEL, AttackStyle.RANGED, "Vasa Nistirio");
		ignoreAnimations(
			AnimationID.VASA_WALK,
			AnimationID.VASA_IDLE,
			AnimationID.VASA_DEATH,
			AnimationID.VASA_ATTACK
		);

		// Muttadile
		registerAnimation(AnimationID.DOHGADYLE_BITE, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.DOHGADYLE_BARK, AttackStyle.RANGED, 2, true, true);
		registerAnimation(AnimationID.DOHGADYLE_LAZOR, AttackStyle.MAGIC, 2, true, true);
		registerAnimation(AnimationID.DOHGADYLE_SLAM, AttackStyle.TYPELESS, 0, true, false);
		ignoreAnimations(
			AnimationID.DOHGADYLE_IDLE,
			AnimationID.DOHGADYLE_DEFEND,
			AnimationID.DOHGADYLE_WALK,
			AnimationID.DOHGADYLE_DEATH
		);

		// Vespula & other rooms
		registerAnimation(AnimationID.VESPULA_ATTACK_MELEE_FLYING, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.VESPULA_ATTACK_RANGED, AttackStyle.RANGED, 1, false, true);
		registerAnimation(AnimationID.VESPULA_ATTACK_RANGED_FLYING, AttackStyle.RANGED, 1, false, true);
		registerProjectile(SpotanimID.RAIDS_VESPULA_POISON, AttackStyle.RANGED, "Vespula");
		registerProjectile(SpotanimID.RAIDS_VESPULA_PORTAL_ATTACK, AttackStyle.RANGED, "Vespula");
		registerSingleStyleNpc("vespine soldier", AttackStyle.MELEE);

		registerProjectile(SpotanimID.RAIDS_ICEDEMON_ICEBALL_TRAVEL, AttackStyle.RANGED, "Ice Demon");
		registerProjectile(SpotanimID.LIZARDMAN_SPIT, AttackStyle.RANGED, "Lizardman shaman");
		registerProjectile(SpotanimID.LIZARDSHAMAN_SPIT_ACID, AttackStyle.TYPELESS, "Lizardman shaman");
		registerSingleStyleNpc("guardian", AttackStyle.MELEE);
		registerSingleStyleNpc("deathly ranger", AttackStyle.RANGED);
		registerSingleStyleNpc("deathly mage", AttackStyle.MAGIC);
	}

	private static void registerTheatreOfBlood()
	{
		registerAoeBoss(
			"the maiden of sugadinti",
			"pestilent bloat",
			"nylocas vasilias",
			"sotetseg",
			"xarpus",
			"verzik vitur"
		);

		// Maiden
		registerProjectile(SpotanimID.MAIDEN_BLOOD_PROJ, AttackStyle.MAGIC, "The Maiden of Sugadinti");
		registerProjectile(SpotanimID.MAIDEN_SHADOW_PROJ, AttackStyle.TYPELESS, "The Maiden of Sugadinti");
		ignoreAnimations(AnimationID.MAIDEN_IDLE, AnimationID.MAIDEN_ATTACK_BLOOD, AnimationID.MAIDEN_ATTACK_SPECIAL);

		// Bloat
		registerProjectile(SpotanimID.TOB_BLOAT_FLIES_LARGE, AttackStyle.RANGED, "Pestilent Bloat");
		registerProjectile(SpotanimID.TOB_BLOAT_FLIES_SMALL, AttackStyle.RANGED, "Pestilent Bloat");

		// Nylocas waves & Vasilias
		registerAnimation(AnimationID.NYLOCAS_QUEEN_MELEE, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.NYLOCAS_QUEEN_RANGED, AttackStyle.RANGED, 1, false, true);
		registerAnimation(AnimationID.NYLOCAS_QUEEN_MAGIC, AttackStyle.MAGIC, 1, false, true);
		registerProjectile(SpotanimID.TOB_NYLOCAS_RANGEDPROJECTILE_SIZE1, AttackStyle.RANGED, "Nylocas Toxobolos");
		registerProjectile(SpotanimID.TOB_NYLOCAS_RANGEDPROJECTILE_SIZEMID, AttackStyle.RANGED, "Nylocas Toxobolos");
		registerProjectile(SpotanimID.TOB_NYLOCAS_RANGEDPROJECTILE_SIZE2, AttackStyle.RANGED, "Nylocas Vasilias");
		registerSingleStyleNpc("nylocas ischyros", AttackStyle.MELEE);
		registerSingleStyleNpc("nylocas toxobolos", AttackStyle.RANGED);
		registerSingleStyleNpc("nylocas hagios", AttackStyle.MAGIC);

		// Sotetseg
		registerAnimation(AnimationID.TOB_SOTETSEG_ATTACK_MELEE, AttackStyle.MELEE, 0, false, false);
		registerProjectile(SpotanimID.TOB_SOTETSEG_MAGING, AttackStyle.MAGIC, "Sotetseg");
		registerProjectile(SpotanimID.TOB_SOTETSEG_RANGING, AttackStyle.RANGED, "Sotetseg");
		registerProjectile(SpotanimID.TOB_SOTETSEG_SHAREDATTACK, AttackStyle.TYPELESS, "Sotetseg");
		ignoreAnimations(AnimationID.TOB_SOTETSEG_IDLE, AnimationID.TOB_SOTETSEG_WALK, AnimationID.TOB_SOTETSEG_ATTACK_RANGED);

		// Xarpus
		registerProjectile(SpotanimID.TOB_XARPUS_ACIDSPIT, AttackStyle.TYPELESS, "Xarpus");
		registerProjectile(SpotanimID.TOB_XARPUS_GUANO, AttackStyle.TYPELESS, "Xarpus");
		ignoreAnimations(AnimationID.TOB_XARPUS_IDLE, AnimationID.TOB_XARPUS_ATTACK_RANGED);

		// Verzik Vitur
		registerAnimation(AnimationID.VERZIK_PHASE2_ATTACK_MELEE, AttackStyle.MELEE, 0, true, false);
		registerAnimation(AnimationID.VERZIK_PHASE3_ATTACK_MELEE, AttackStyle.MELEE, 0, false, false);
		registerProjectile(SpotanimID.VERZIK_PHASE1_PROJECTILE, AttackStyle.TYPELESS, "Verzik Vitur");
		registerProjectile(SpotanimID.VERZIK_PHASE2_RANGED, AttackStyle.RANGED, "Verzik Vitur");
		registerProjectile(SpotanimID.VERZIK_PHASE2_LIGHTNING, AttackStyle.MAGIC, "Verzik Vitur");
		registerProjectile(SpotanimID.VERZIK_PHASE2_BLOODPROJ, AttackStyle.MAGIC, "Verzik Vitur");
		registerProjectile(SpotanimID.VERZIK_PHASE3_RANGEPROJ, AttackStyle.RANGED, "Verzik Vitur");
		registerProjectile(SpotanimID.VERZIK_PHASE3_MAGEPROJ, AttackStyle.MAGIC, "Verzik Vitur");
		registerProjectile(SpotanimID.VERZIK_ACIDBOMB_PROJANIM, AttackStyle.TYPELESS, "Verzik Vitur");
		registerProjectile(SpotanimID.VERZIK_P3_WEB_PROJ, AttackStyle.TYPELESS, "Verzik Vitur");
		ignoreAnimations(
			AnimationID.VERZIK_PHASE1_IDLE,
			AnimationID.VERZIK_PHASE1_ATTACK_MAGIC,
			AnimationID.VERZIK_PHASE2_IDLE,
			AnimationID.VERZIK_PHASE2_ATTACK_MAGIC,
			AnimationID.VERZIK_PHASE3_IDLE,
			AnimationID.VERZIK_PHASE3_WALK,
			AnimationID.VERZIK_PHASE3_ATTACK_MAGIC,
			AnimationID.VERZIK_PHASE3_ATTACK_RANGED
		);
	}

	private static void registerSlayerAndMidGameBosses()
	{
		registerAoeBoss(
			"hespori",
			"scurrius",
			"sarachnis",
			"kalphite queen",
			"cerberus",
			"alchemical hydra",
			"araxxor",
			"dusk",
			"dawn",
			"tormented demon",
			"branda the fire queen",
			"eldric the ice king"
		);

		// Hespori (Magic single vine spell vs Ranged double vine darts + entangle special)
		registerProjectile(SpotanimID.HESPORI_RANGE_PROJ, AttackStyle.RANGED, "Hespori");
		registerProjectile(SpotanimID.HESPORI_RANGE_PROJ_ECHO, AttackStyle.RANGED, "Hespori");
		registerProjectile(SpotanimID.LEAGUES_6_HESPORI_RANGE_PROJ, AttackStyle.RANGED, "Hespori");
		registerProjectile(SpotanimID.TOBQUEST_HESPORI_RANGE_PROJ, AttackStyle.RANGED, "Hespori");
		registerProjectile(SpotanimID.HESPORI_MAGIC_PROJ, AttackStyle.MAGIC, "Hespori");
		registerProjectile(SpotanimID.HESPORI_MAGIC_PROJ_ECHO, AttackStyle.MAGIC, "Hespori");
		registerProjectile(SpotanimID.LEAGUES_6_HESPORI_MAGIC_PROJ, AttackStyle.MAGIC, "Hespori");
		registerProjectile(SpotanimID.TOBQUEST_HESPORI_MAGIC_PROJ, AttackStyle.MAGIC, "Hespori");
		registerProjectile(SpotanimID.HESPORI_VINE_PROJ, AttackStyle.TYPELESS, "Hespori");
		registerProjectile(SpotanimID.HESPORI_VINE_PROJ_ECHO, AttackStyle.TYPELESS, "Hespori");
		registerProjectile(SpotanimID.LEAGUES_6_HESPORI_VINE_PROJ, AttackStyle.TYPELESS, "Hespori");
		registerProjectile(SpotanimID.TOBQUEST_HESPORI_VINE_PROJ, AttackStyle.TYPELESS, "Hespori");
		ignoreAnimations(
			AnimationID.HESPORI_SPAWN,
			AnimationID.HESPORI_READY,
			AnimationID.HESPORI_ATTACK_RANGED,
			AnimationID.HESPORI_ATTACK_SPECIAL,
			AnimationID.HESPORI_DEATH
		);

		// Scurrius
		registerAnimation(AnimationID.NPC_RAT_BOSS_ATTACK_MELEE_01, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.NPC_RAT_BOSS_ATTACK_MELEE_02, AttackStyle.MELEE, 0, false, false);
		registerProjectile(SpotanimID.VFX_RAT_BOSS_PROJ_RANGED_01, AttackStyle.RANGED, "Scurrius");
		registerProjectile(SpotanimID.VFX_RAT_BOSS_PROJ_MAGIC_01, AttackStyle.MAGIC, "Scurrius");
		ignoreAnimations(
			AnimationID.NPC_RAT_BOSS_IDLE_01,
			AnimationID.NPC_RAT_BOSS_WALK_01,
			AnimationID.NPC_RAT_BOSS_ATTACK_RANGED_01,
			AnimationID.NPC_RAT_BOSS_FEEDING_ATTACK_RANGED_01,
			AnimationID.NPC_RAT_BOSS_ATTACK_MAGIC_01,
			AnimationID.NPC_RAT_BOSS_FEEDING_ATTACK_MAGIC_01,
			AnimationID.NPC_RAT_BOSS_DEATH_01
		);

		// Sarachnis
		registerProjectile(SpotanimID.SARACHNIS_RANGEPROJ, AttackStyle.RANGED, "Sarachnis");
		registerProjectile(SpotanimID.SARACHNIS_WEB_PROJ, AttackStyle.TYPELESS, "Sarachnis");

		// Royal Titans & Moons of Peril
		registerProjectile(SpotanimID.VFX_FIRE_GIANT_BRANDA_QUEEN_ATTACK_AOE_PROJ01, AttackStyle.MAGIC, "Branda the Fire Queen");
		registerProjectile(SpotanimID.VFX_ICE_GIANT_ELDRIC_KING_ATTACK_AOE_PROJ01, AttackStyle.MAGIC, "Eldric the Ice King");
		registerProjectile(SpotanimID.VFX_ICE_GIANT_ELDRIC_KING_MELEE01_PROJ01, AttackStyle.MELEE, "Eldric the Ice King");
		registerSingleStyleNpc("blood moon", AttackStyle.MELEE);
		registerSingleStyleNpc("blue moon", AttackStyle.MELEE);
		registerSingleStyleNpc("eclipse moon", AttackStyle.MELEE);

		// Kalphite Queen
		registerAnimation(AnimationID.KALPHITE_QUEEN_ATTACK_CLAWS, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.KALPHITE_ATTACK_MANDIBLES, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.KALPHITE_UPDATE_QUEEN_JAWS_ATTACK, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.KALPHITE_UPDATE_FLYING_QUEEN_STINGER_ATTACK, AttackStyle.MELEE, 0, false, false);
		registerProjectile(SpotanimID.KALPHITE_SPINE, AttackStyle.RANGED, "Kalphite Queen");
		registerProjectile(SpotanimID.KALPHITE_QUEEN_SPINE, AttackStyle.RANGED, "Kalphite Queen");
		registerProjectile(SpotanimID.ECHO_KALPHITE_SPINE, AttackStyle.RANGED, "Kalphite Queen");
		registerProjectile(SpotanimID.ECHO_KALPHITE_QUEEN_SPINE, AttackStyle.RANGED, "Kalphite Queen");
		registerProjectile(SpotanimID.LEAGUES_6_KALPHITE_QUEEN_SPINE, AttackStyle.RANGED, "Kalphite Queen");
		registerProjectile(SpotanimID.KALPHITE_GLOW_TRAVEL, AttackStyle.MAGIC, "Kalphite Queen");
		registerProjectile(SpotanimID.ECHO_KALPHITE_GLOW_TRAVEL, AttackStyle.MAGIC, "Kalphite Queen");
		registerProjectile(SpotanimID.LEAGUES_6_KALPHITE_GLOW_TRAVEL, AttackStyle.MAGIC, "Kalphite Queen");
		ignoreAnimations(
			AnimationID.KALPHITE_UPDATE_QUEEN_RANGED_ATTACK,
			AnimationID.KALPHITE_UPDATE_FLYING_QUEEN_RANGED_ATTACK,
			AnimationID.KALPHITE_UPDATE_QUEEN_DEFEND,
			AnimationID.KALPHITE_UPDATE_FLYING_QUEEN_DEFEND,
			AnimationID.KALPHITE_UPDATE_QUEEN_DEATH,
			AnimationID.KALPHITE_UPDATE_FLYING_QUEEN_DEATH
		);

		// Cerberus
		registerAnimation(AnimationID.CERBERUS_BITE, AttackStyle.MELEE, 0, false, false);
		registerProjectile(SpotanimID.HH_BONE_BALL_SPIN, AttackStyle.RANGED, "Cerberus");
		registerProjectile(SpotanimID.HH_BONE_BALL_BURST, AttackStyle.RANGED, "Cerberus");
		registerProjectile(SpotanimID.HH_HELLFIRE_BURST, AttackStyle.MAGIC, "Cerberus");
		registerProjectile(SpotanimID.CERBERUS_SPECIAL_ATTACK_FLAME, AttackStyle.MAGIC, "Cerberus");
		registerProjectile(SpotanimID.FIRE_LIQUID, AttackStyle.TYPELESS, "Cerberus");
		registerProjectile(SpotanimID.LEAGUE_5_CERBERUS_SPECIAL_ATTACK_FLAME, AttackStyle.TYPELESS, "Cerberus");
		registerProjectile(SpotanimID.LEAGUES_6_CERBERUS_SPECIAL_ATTACK_FLAME, AttackStyle.TYPELESS, "Cerberus");
		ignoreAnimations(
			AnimationID.CERBERUS_IDLE,
			AnimationID.CERBERUS_WALK,
			AnimationID.CERBERUS_DEFEND,
			AnimationID.CERBERUS_DEATH,
			AnimationID.CERBERUS_HOWL,
			AnimationID.CERBERUS_ATTACK_RANGE,
			AnimationID.CERBERUS_FIRE_BREATH
		);

		// Alchemical Hydra
		registerProjectile(SpotanimID.HYDRABOSS_RANGED_PROJ, AttackStyle.RANGED, "Alchemical Hydra");
		registerProjectile(SpotanimID.HYDRABOSS_MAGIC_PROJ, AttackStyle.MAGIC, "Alchemical Hydra");
		registerProjectile(SpotanimID.HYDRABOSS_POOLS_PROJ, AttackStyle.TYPELESS, "Alchemical Hydra");
		registerProjectile(SpotanimID.HYDRABOSS_LIGHTNING_TRAVEL, AttackStyle.TYPELESS, "Alchemical Hydra");
		registerProjectile(SpotanimID.HYDRABOSS_FIRE_TRAVEL, AttackStyle.TYPELESS, "Alchemical Hydra");
		ignoreAnimations(
			AnimationID.HYDRA_STAGE_1_ATTACK_RANGED,
			AnimationID.HYDRA_STAGE_1_ATTACK_MAGIC,
			AnimationID.HYDRA_STAGE_2_ATTACK_RANGED,
			AnimationID.HYDRA_STAGE_2_ATTACK_MAGIC,
			AnimationID.HYDRA_STAGE_3_ATTACK_RANGED,
			AnimationID.HYDRA_STAGE_3_ATTACK_MAGIC,
			AnimationID.HYDRA_STAGE_4_ATTACK_RANGED,
			AnimationID.HYDRA_STAGE_4_ATTACK_MAGIC
		);

		// Araxxor
		registerAnimation(AnimationID.NPC_ARAXXOR_01_ATTACK_MELEE_01, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.NPC_ARAXXOR_01_ATTACK_SLOW_MELEE_01, AttackStyle.MELEE, 1, false, false);
		registerAnimation(AnimationID.NPC_ARAXXOR_01_ATTACK_MELEE_ENRAGED_01, AttackStyle.MELEE, 0, true, false);
		registerProjectile(SpotanimID.ARAXXOR_RANGED_PROJECTILE, AttackStyle.RANGED, "Araxxor");
		registerProjectile(SpotanimID.ARAXXOR_MAGIC_PROJECTILE, AttackStyle.MAGIC, "Araxxor");
		registerProjectile(SpotanimID.ARAXXOR_POOLS_PROJ, AttackStyle.TYPELESS, "Araxxor");
		ignoreAnimations(
			AnimationID.NPC_ARAXXOR_01_IDLE_01,
			AnimationID.NPC_ARAXXOR_01_WALK_01,
			AnimationID.NPC_ARAXXOR_01_ATTACK_RANGED_01,
			AnimationID.NPC_ARAXXOR_01_ATTACK_SLOW_RANGED_01,
			AnimationID.NPC_ARAXXOR_01_ATTACK_MAGIC_01,
			AnimationID.NPC_ARAXXOR_01_DEATH_01
		);

		// Grotesque Guardians
		registerAnimation(AnimationID.GG_DUSK_ATTACK_SLASH, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.GG_DUSK_ATTACK_SLASH_DEFENSIVE, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.GG_DUSK_ATTACK_SWEEP, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.GG_DUSK_ATTACK_SWEEP_DEFENSIVE, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.GG_DUSK_ENRAGE_ATTACK_SLASH, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.GG_DAWN_ATTACK_SLASH, AttackStyle.MELEE, 0, false, false);
		registerProjectile(SpotanimID.GARGBOSS_STANDARD_RANGED_PROJECTILE, AttackStyle.RANGED, "Dawn");
		registerProjectile(SpotanimID.GARGBOSS_STUN_RANGED_PROJECTILE, AttackStyle.TYPELESS, "Dawn");
		ignoreAnimations(
			AnimationID.GG_DAWN_ATTACK_RANGED,
			AnimationID.GG_DUSK_ENRAGE_ATTACK_RANGED,
			AnimationID.GG_DUSK_DEFEND,
			AnimationID.GG_DAWN_DEFEND
		);

		// Demonic Gorillas & Tormented Demons
		registerAnimation(AnimationID.DEMONIC_GORILLA_PUNCH, AttackStyle.MELEE, 0, false, false);
		registerProjectile(SpotanimID.MM2_GORILLA_STONE, AttackStyle.RANGED, "Demonic gorilla");
		registerProjectile(SpotanimID.MM2_GORILLA_SPELL, AttackStyle.MAGIC, "Demonic gorilla");
		ignoreAnimations(
			AnimationID.DEMONIC_GORILLA_DEFEND,
			AnimationID.DEMONIC_GORILLA_DEATH,
			AnimationID.DEMONIC_GORILLA_SMASH_CHEST,
			AnimationID.DEMONIC_GORILLA_MAGIC,
			AnimationID.DEMONIC_GORILLA_RANGE
		);

		registerProjectile(SpotanimID.LUC2_RIB_BONE_SHARD_PROJECTILE, AttackStyle.RANGED, "Tormented Demon");
		registerProjectile(SpotanimID.LUC2_UNDEAD_DEMON_FIREBALL_PROJ, AttackStyle.MAGIC, "Tormented Demon");
		registerProjectile(SpotanimID.LUC2_UNDEAD_DEMON_FIREBALL_LARGE_PROJ, AttackStyle.TYPELESS, "Tormented Demon");

		// Barrows Brothers
		registerSingleStyleNpc("dharok the wretched", AttackStyle.MELEE);
		registerSingleStyleNpc("guthan the infested", AttackStyle.MELEE);
		registerSingleStyleNpc("torag the corrupted", AttackStyle.MELEE);
		registerSingleStyleNpc("verac the defiled", AttackStyle.MELEE);
		registerSingleStyleNpc("karil the tainted", AttackStyle.RANGED);
		registerSingleStyleNpc("ahrim the blighted", AttackStyle.MAGIC);
	}

	private static void registerSoloAndEndgameBosses()
	{
		registerAoeBoss(
			"zulrah",
			"vorkath",
			"phantom muspah",
			"corporeal beast",
			"the nightmare",
			"phosani's nightmare",
			"crystalline hunllef",
			"corrupted hunllef"
		);

		// Zulrah
		registerAnimation(AnimationID.SNAKEBOSS_ATTACK_TAIL_LEFT, AttackStyle.MELEE, 1, true, false);
		registerAnimation(AnimationID.SNAKEBOSS_ATTACK_TAIL_RIGHT, AttackStyle.MELEE, 1, true, false);
		registerProjectile(SpotanimID.SNAKEBOSS_ORB, AttackStyle.RANGED, "Zulrah");
		registerProjectile(SpotanimID.SNAKEBOSS_FIREBALL, AttackStyle.MAGIC, "Zulrah");
		registerProjectile(SpotanimID.SNAKEBOSS_MINION_SPELL, AttackStyle.MAGIC, "Snakeling");
		ignoreAnimations(
			AnimationID.SNAKEBOSS_IDLE,
			AnimationID.SNAKEBOSS_DEFEND,
			AnimationID.SNAKEBOSS_DEATH,
			AnimationID.SNAKEBOSS_BLOWPIPE_ATTACK,
			AnimationID.SNAKEBOSS_ATTACK_ACIDX1,
			AnimationID.SNAKEBOSS_ATTACK_ACIDX3
		);

		// Vorkath
		registerAnimation(AnimationID.DS2_VORKATH_ATTACK_MELEE, AttackStyle.MELEE, 0, false, false);
		registerProjectile(SpotanimID.VORKATH_RANGED_TRAVEL, AttackStyle.RANGED, "Vorkath");
		registerProjectile(SpotanimID.VORKATH_MAGIC_TRAVEL, AttackStyle.MAGIC, "Vorkath");
		registerProjectile(SpotanimID.VORKATH_AREA_TRAVEL, AttackStyle.TYPELESS, "Vorkath");
		registerProjectile(SpotanimID.VORKATH_AREA_SMALL_TRAVEL, AttackStyle.TYPELESS, "Vorkath");
		registerProjectile(SpotanimID.VORKATH_AREA_TRAVEL_SMALL, AttackStyle.TYPELESS, "Vorkath");
		registerProjectile(SpotanimID.VORKATH_ACID_TRAVEL, AttackStyle.TYPELESS, "Vorkath");
		registerProjectile(SpotanimID.VORKATH_SPAWN_TRAVEL, AttackStyle.TYPELESS, "Vorkath");
		// Standard & Vorkath dragonfire breath projectiles (pink, venom, ice, normal)
		registerProjectile(393, AttackStyle.MAGIC, "Vorkath");
		registerProjectile(394, AttackStyle.MAGIC, "Vorkath");
		registerProjectile(395, AttackStyle.MAGIC, "Vorkath");
		registerProjectile(396, AttackStyle.MAGIC, "Vorkath");
		registerProjectile(1470, AttackStyle.MAGIC, "Vorkath");
		registerProjectile(1471, AttackStyle.MAGIC, "Vorkath");
		ignoreAnimations(
			AnimationID.DS2_VORKATH_IDLE,
			AnimationID.DS2_VORKATH_WALK,
			AnimationID.DS2_VORKATH_RANGED,
			AnimationID.DS2_VORKATH_RANGED_UP,
			AnimationID.DS2_VORKATH_ACID,
			AnimationID.DS2_VORKATH_DEATH
		);

		// Phantom Muspah
		registerAnimation(AnimationID.NPC_MUSPAH_ATTACK_MELEE_01, AttackStyle.MELEE, 0, false, false);
		registerProjectile(SpotanimID.PROJECTILE_MUSPAH_ATTACK_RANGED_01, AttackStyle.RANGED, "Phantom Muspah");
		registerProjectile(SpotanimID.PROJECTILE_MUSPAH_ATTACK_MAGIC_01, AttackStyle.MAGIC, "Phantom Muspah");
		registerProjectile(SpotanimID.PROJECTILE_MUSPAH_ATTACK_MAGIC_01_SMALL, AttackStyle.MAGIC, "Phantom Muspah");
		ignoreAnimations(
			AnimationID.NPC_MUSPAH_IDLE_01,
			AnimationID.NPC_MUSPAH_WALK_FORWARD_01,
			AnimationID.NPC_MUSPAH_ATTACK_RANGED_01,
			AnimationID.NPC_MUSPAH_ATTACK_MAGIC_01,
			AnimationID.NPC_MUSPAH_DEATH_01,
			AnimationID.NPC_MUSPAH_DEATH_02
		);

		// Corporeal Beast
		registerAnimation(AnimationID.CORPBEAST_STOMP_ATTACK, AttackStyle.MELEE, 0, true, false);
		registerAnimation(AnimationID.CORPBEAST_SWIPING_ATTACK, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.CORP_DOUBLE_STOMP, AttackStyle.MELEE, 0, false, false);
		registerProjectile(SpotanimID.CORP_SPIRIT_BEAST_WEAK_PROJ, AttackStyle.MAGIC, "Corporeal Beast");
		registerProjectile(SpotanimID.CORP_SPIRIT_BEAST_MID_PROJ, AttackStyle.MAGIC, "Corporeal Beast");
		registerProjectile(SpotanimID.CORP_SPIRIT_BEAST_STRONG_PROJ, AttackStyle.MAGIC, "Corporeal Beast");
		ignoreAnimations(
			AnimationID.CORPBEAST_IDLE,
			AnimationID.CORPBEAST_DEFEND,
			AnimationID.CORPBEAST_DEATH,
			AnimationID.CORPBEAST_SPRITE_SHOOT_1,
			AnimationID.CORPBEAST_SPRITE_SHOOT_2,
			AnimationID.CORPBEAST_SPRITE_SHOOT_3
		);
		registerSingleStyleNpc("dark energy core", AttackStyle.TYPELESS);

		// The Nightmare / Phosani's Nightmare
		registerAnimation(AnimationID.NIGHTMARE_ATTACK_MELEE, AttackStyle.MELEE, 1, true, false);
		registerProjectile(SpotanimID.NIGHTMARE_RANGED_TRAVEL, AttackStyle.RANGED, "The Nightmare");
		registerProjectile(SpotanimID.NIGHTMARE_MAGIC_TRAVEL, AttackStyle.MAGIC, "The Nightmare");
		registerProjectile(SpotanimID.NIGHTMARE_PARASITE_RANGED_TRAVEL, AttackStyle.RANGED, "Parasite");
		registerProjectile(SpotanimID.NIGHTMARE_PARASITE_MAGIC_TRAVEL, AttackStyle.MAGIC, "Parasite");
		registerProjectile(SpotanimID.NIGHTMARE_HUSK_RANGED_TRAVEL, AttackStyle.RANGED, "Husk");
		registerProjectile(SpotanimID.NIGHTMARE_HUSK_MAGIC_TRAVEL, AttackStyle.MAGIC, "Husk");
		ignoreAnimations(
			AnimationID.NIGHTMARE_IDLE,
			AnimationID.NIGHTMARE_WALK,
			AnimationID.NIGHTMARE_ATTACK_MAGIC,
			AnimationID.NIGHTMARE_ATTACK_RANGED,
			AnimationID.NIGHTMARE_DEATH
		);

		// The Gauntlet (Crystalline & Corrupted Hunllef)
		registerAnimation(AnimationID.HUNLLEF_ATTACK_MELEE, AttackStyle.TYPELESS, 0, true, false);
		registerProjectile(SpotanimID.CRYSTAL_HUNLLEF_RANGE_TRAVEL, AttackStyle.RANGED, "Crystalline Hunllef");
		registerProjectile(SpotanimID.CRYSTAL_HUNLLEF_RANGE_TRAVEL_HM, AttackStyle.RANGED, "Corrupted Hunllef");
		registerProjectile(SpotanimID.CRYSTAL_HUNLLEF_MAGIC_TRAVEL, AttackStyle.MAGIC, "Crystalline Hunllef");
		registerProjectile(SpotanimID.CRYSTAL_HUNLLEF_MAGIC_TRAVEL_HM, AttackStyle.MAGIC, "Corrupted Hunllef");
		registerProjectile(SpotanimID.CRYSTAL_HUNLLEF_PRAYER_TRAVEL, AttackStyle.MAGIC, "Crystalline Hunllef");
		registerProjectile(SpotanimID.CRYSTAL_HUNLLEF_PRAYER_TRAVEL_HM, AttackStyle.MAGIC, "Corrupted Hunllef");
		registerProjectile(SpotanimID.ECHO_HUNLLEF_ANTIPRAYER_TRAVEL, AttackStyle.MAGIC, "Corrupted Hunllef");
		ignoreAnimations(
			AnimationID.HUNLLEF_WALK,
			AnimationID.HUNLLEF_READY,
			AnimationID.HUNLLEF_ATTACK_RANGED,
			AnimationID.HUNLLEF_ATTACK_SPECIAL,
			AnimationID.HUNLLEF_ATTACK_TRANSITION_MAGIC,
			AnimationID.HUNLLEF_ATTACK_TRANSITION_RANGED,
			AnimationID.HUNLLEF_DEATH_PART_A,
			AnimationID.HUNLLEF_DEATH_PART_B
		);
	}

	private static void registerDesertTreasure2Bosses()
	{
		registerAoeBoss(
			"the leviathan",
			"vardorvis",
			"the whisperer",
			"duke sucellus"
		);

		// The Leviathan
		registerProjectile(SpotanimID.VFX_LEVIATHAN_01_PROJECTILE_RANGED_01, AttackStyle.RANGED, "The Leviathan");
		registerProjectile(SpotanimID.VFX_LEVIATHAN_01_PROJECTILE_RANGED_01_SMALL, AttackStyle.RANGED, "The Leviathan");
		registerProjectile(SpotanimID.VFX_LEVIATHAN_01_PROJECTILE_MAGIC_01, AttackStyle.MAGIC, "The Leviathan");
		registerProjectile(SpotanimID.VFX_LEVIATHAN_01_PROJECTILE_MAGIC_01_SMALL, AttackStyle.MAGIC, "The Leviathan");
		registerProjectile(SpotanimID.VFX_LEVIATHAN_01_PROJECTILE_MELEE_01, AttackStyle.MELEE, "The Leviathan");
		registerProjectile(SpotanimID.DT2_LEVIATHAN_BOMB01, AttackStyle.TYPELESS, "The Leviathan");
		ignoreAnimations(
			AnimationID.NPC_LEVIATHAN_01_IDLE_01,
			AnimationID.NPC_LEVIATHAN_01_IDLE_02,
			AnimationID.NPC_LEVIATHAN_01_PROJECTILE_START_01,
			AnimationID.NPC_LEVIATHAN_01_PROJECTILE_LOOP_01,
			AnimationID.NPC_LEVIATHAN_01_PROJECTILE_END_01,
			AnimationID.NPC_LEVIATHAN_01_PROJECTILE_SINGLE_01,
			AnimationID.NPC_LEVIATHAN_01_DEATH
		);

		// Vardorvis
		registerAnimation(AnimationID.NPC_VARDORVIS_01_MELEE_01, AttackStyle.MELEE, 0, false, false);
		registerProjectile(SpotanimID.VFX_VARDORVIS_HEAD_PROJECTILE_RANGED_01, AttackStyle.RANGED, "Vardorvis");
		registerProjectile(SpotanimID.VFX_VARDORVIS_HEAD_PROJECTILE_MAGIC_01, AttackStyle.MAGIC, "Vardorvis");
		ignoreAnimations(
			AnimationID.NPC_VARDORVIS_01_IDLE_01,
			AnimationID.NPC_VARDORVIS_01_WALK_FORWARD_01,
			AnimationID.NPC_VARDORVIS_01_DASH_01,
			AnimationID.NPC_VARDORVIS_01_DEATH_01
		);

		// The Whisperer
		registerAnimation(AnimationID.NPC_WHISPERER_01_ATTACK_MELEE_01, AttackStyle.MELEE, 0, false, false);
		registerProjectile(SpotanimID.PROJ_WHISPERER_01_RANGED_01, AttackStyle.RANGED, "The Whisperer");
		registerProjectile(SpotanimID.PROJ_WHISPERER_01_MAGIC_01, AttackStyle.MAGIC, "The Whisperer");
		registerProjectile(SpotanimID.WHISPERER_SCREECH_PROJ, AttackStyle.TYPELESS, "The Whisperer");
		ignoreAnimations(
			AnimationID.NPC_WHISPERER_01_IDLE_01,
			AnimationID.NPC_WHISPERER_01_WALK_01,
			AnimationID.NPC_WHISPERER_01_ATTACK_RANGED_01,
			AnimationID.NPC_WHISPERER_01_ATTACK_RANGED_02,
			AnimationID.NPC_WHISPERER_01_ATTACK_RANGED_03,
			AnimationID.NPC_WHISPERER_01_ATTACK_MAGIC_01,
			AnimationID.NPC_WHISPERER_01_ATTACK_MAGIC_02,
			AnimationID.NPC_WHISPERER_01_ATTACK_MAGIC_03,
			AnimationID.NPC_WHISPERER_01_DEATH_01
		);

		// Duke Sucellus
		registerAnimation(AnimationID.NPC_DUKE_SUCELLUS01_ATTACK_MELEE_01, AttackStyle.MELEE, 1, true, false);
		registerAnimation(AnimationID.NPC_DUKE_SUCELLUS01_SIGHT_ATTACK_01, AttackStyle.TYPELESS, 1, true, false);
		registerProjectile(SpotanimID.VFX_DUKE_SUCELLUS_ATTACK_MAGIC_PROJECTILE_01, AttackStyle.MAGIC, "Duke Sucellus");
		ignoreAnimations(
			AnimationID.NPC_DUKE_SUCELLUS01_IDLE_SLEEP_01,
			AnimationID.NPC_DUKE_SUCELLUS01_RIG_IDLE_AWAKE_01,
			AnimationID.NPC_DUKE_SUCELLUS01_MAGIC_ATTACK_01,
			AnimationID.NPC_DUKE_SUCELLUS01_MAGIC_ATTACK_FASTER01,
			AnimationID.NPC_DUKE_SUCELLUS01_DEATH_01
		);
	}

	private static void registerFightCavesInfernoAndColosseum()
	{
		registerAoeBoss("tztok-jad", "jaltok-jad", "tzkal-zuk", "sol heredit");

		// TzTok-Jad & JalTok-Jad
		registerAnimation(AnimationID.LORDMAGMUS_ATTACK, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.LORDMAGMUS_SMASH, AttackStyle.RANGED, 2, false, false);
		registerAnimation(AnimationID.LORDMAGMUS_FIRE, AttackStyle.MAGIC, 2, false, true);
		registerAnimation(AnimationID.JALTOKJAD_ATTACK_MELEE, AttackStyle.MELEE, 0, false, false);
		registerAnimation(AnimationID.JALTOKJAD_ATTACK_RANGED, AttackStyle.RANGED, 2, false, false);
		registerAnimation(AnimationID.JALTOKJAD_ATTACK_MAGIC, AttackStyle.MAGIC, 2, false, true);
		registerProjectile(SpotanimID.TZHAAR_FIRE_SPIT_TRAVEL, AttackStyle.MAGIC, "TzTok-Jad");
		registerProjectile(SpotanimID.TZHAAR_FIRE_SPIT_FOLLOW_TRAVEL, AttackStyle.MAGIC, "TzTok-Jad");
		registerProjectile(SpotanimID.TZHAAR_FIRE_SPIT_END_TRAVEL, AttackStyle.MAGIC, "TzTok-Jad");
		registerProjectile(SpotanimID.TZHAAR_FIRE_LAUNCH_TRAVEL, AttackStyle.MAGIC, "Ket-Zek");
		ignoreAnimations(
			AnimationID.LORDMAGMUS_READY,
			AnimationID.LORDMAGMUS_WALK,
			AnimationID.LORDMAGMUS_DEFEND,
			AnimationID.LORDMAGMUS_DEATH,
			AnimationID.JALTOKJAD_READY,
			AnimationID.JALTOKJAD_WALK,
			AnimationID.JALTOKJAD_DEFEND,
			AnimationID.JALTOKJAD_DEATH
		);

		// Inferno & Fight Caves waves
		registerProjectile(SpotanimID.INFERNO_ZUK_PROJECTILE, AttackStyle.TYPELESS, "TzKal-Zuk");
		registerProjectile(SpotanimID.INFERNO_ZEK_PROJECTILE, AttackStyle.MAGIC, "Jal-Zek");
		registerProjectile(SpotanimID.INFERNO_XIL_PROJECTILE, AttackStyle.RANGED, "Jal-Xil");
		registerProjectile(SpotanimID.INFERNO_SPLITTER_RANGE, AttackStyle.RANGED, "Jal-Ak");
		registerProjectile(SpotanimID.INFERNO_BABYSPLITTER_RANGE, AttackStyle.RANGED, "Jal-AkRek-Xil");
		registerProjectile(SpotanimID.INFERNO_SPLITTER_MAGE, AttackStyle.MAGIC, "Jal-Ak");
		registerProjectile(SpotanimID.INFERNO_BABYSPLITTER_MAGE, AttackStyle.MAGIC, "Jal-AkRek-Ket");
		registerProjectile(SpotanimID.INFERNO_BABYSPLITTER_MAGE_BIG, AttackStyle.MAGIC, "Jal-Ak");
		registerProjectile(SpotanimID.INFERNO_BABYSPLITTER_MAGE_BIGGEST, AttackStyle.MAGIC, "Jal-Ak");
		registerProjectile(SpotanimID.INFERNO_HARPIE_PROJ, AttackStyle.RANGED, "Jal-MejRah");
		registerSingleStyleNpc("yt-mejkot", AttackStyle.MELEE);
		registerSingleStyleNpc("jal-imkot", AttackStyle.MELEE);
		registerSingleStyleNpc("jal-mejrah", AttackStyle.RANGED);
		registerSingleStyleNpc("jal-akrek-mej", AttackStyle.MELEE);
		registerSingleStyleNpc("jal-akrek-xil", AttackStyle.RANGED);
		registerSingleStyleNpc("jal-akrek-ket", AttackStyle.MAGIC);

		// Fortis Colosseum
		registerProjectile(SpotanimID.VFX_MANTICORE_01_PROJECTILE_MAGIC_01, AttackStyle.MAGIC, "Manticore");
		registerProjectile(SpotanimID.VFX_MANTICORE_01_PROJECTILE_RANGED_01, AttackStyle.RANGED, "Manticore");
		registerProjectile(SpotanimID.VFX_MANTICORE_01_PROJECTILE_MELEE_01, AttackStyle.MELEE, "Manticore");
		ignoreAnimations(
			AnimationID.NPC_MANTICORE_01_IDLE,
			AnimationID.NPC_MANTICORE_01_WALK,
			AnimationID.NPC_MANTICORE_01_TRIPLE_CHARGE,
			AnimationID.NPC_MANTICORE_01_TRIPLE_THROW,
			AnimationID.NPC_MANTICORE_01_DEATH
		);
		registerSingleStyleNpc("sol heredit", AttackStyle.MELEE);
		registerSingleStyleNpc("jaguar warrior", AttackStyle.MELEE);
		registerSingleStyleNpc("minotaur", AttackStyle.MELEE);
		registerSingleStyleNpc("javelin colossus", AttackStyle.RANGED);
		registerSingleStyleNpc("shockwave colossus", AttackStyle.MAGIC);
		registerSingleStyleNpc("serpent shaman", AttackStyle.MAGIC);
		registerSingleStyleNpc("fremennik warband berserker", AttackStyle.MELEE);
		registerSingleStyleNpc("fremennik warband archer", AttackStyle.RANGED);
		registerSingleStyleNpc("fremennik warband seer", AttackStyle.MAGIC);
	}

	private static void registerCommonSpellAndRangedProjectiles()
	{
		int[] magicProjectiles = {
			SpotanimID.WINDSTRIKE_TRAVEL,
			SpotanimID.WATERSTRIKE_TRAVEL,
			SpotanimID.EARTHSTRIKE_TRAVEL,
			SpotanimID.FIRESTRIKE_TRAVEL,
			SpotanimID.WINDBOLT_TRAVEL,
			SpotanimID.WATERBOLT_TRAVEL,
			SpotanimID.EARTHBOLT_TRAVEL,
			SpotanimID.FIREBOLT_TRAVEL,
			SpotanimID.WINDBLAST_TRAVEL,
			SpotanimID.WATERBLAST_TRAVEL,
			SpotanimID.EARTHBLAST_TRAVEL,
			SpotanimID.FIREBLAST_TRAVEL,
			SpotanimID.CRUMBLEUNDEAD_TRAVEL,
			SpotanimID.WINDWAVE_TRAVEL,
			SpotanimID.WATERWAVE_TRAVEL,
			SpotanimID.EARTHWAVE_TRAVEL,
			SpotanimID.FIREWAVE_TRAVEL,
			SpotanimID.VULNERABILITY_TRAVEL,
			SpotanimID.NECHRYAEL_SPELL_TRAVEL,
			54, 55, 70 // Chromatic & metal dragonfire projectiles
		};
		for (int id : magicProjectiles)
		{
			PROJECTILE_PROFILES.putIfAbsent(id, new ProjectileProfile(AttackStyle.MAGIC, null));
		}

		int[] rangedProjectiles = {
			10, 11, 12, 13, 14, 15, 16, 17, 27, 249, 294,
			SpotanimID.DRAGON_JAVELIN_TRAVEL,
			SpotanimID.GARGOYLE_ROCK_TRAVEL,
			SpotanimID.DRAGON_TAXE_TRAVEL,
			SpotanimID.DRAGON_TAXE_TRAVEL_SPEC
		};
		for (int id : rangedProjectiles)
		{
			PROJECTILE_PROFILES.putIfAbsent(id, new ProjectileProfile(AttackStyle.RANGED, null));
		}
	}

	public static ProjectileProfile lookupProjectile(int projectileId)
	{
		return PROJECTILE_PROFILES.get(projectileId);
	}

	public static AnimationProfile lookupAnimation(int animationId)
	{
		return ANIMATION_PROFILES.get(animationId);
	}

	public static boolean isIgnoredNonAttackAnimation(int animationId)
	{
		return animationId <= 0 || IGNORED_NON_ATTACK_ANIMATIONS.contains(animationId);
	}

	public static AttackStyle lookupSingleStyleNpc(String npcName)
	{
		if (npcName == null)
		{
			return null;
		}
		return SINGLE_STYLE_NPCS.get(cleanName(npcName));
	}

	public static boolean isAoeBoss(String npcName)
	{
		if (npcName == null)
		{
			return false;
		}
		String cleaned = cleanName(npcName);
		if (AOE_BOSS_NAMES.contains(cleaned))
		{
			return true;
		}
		for (String boss : AOE_BOSS_NAMES)
		{
			if (cleaned.contains(boss))
			{
				return true;
			}
		}
		return false;
	}

	public static AttackStyle inferFallbackStyle(String npcName, boolean inMeleeDistance, boolean hasProjectile)
	{
		String cleaned = cleanName(npcName);

		AttackStyle explicitNpc = SINGLE_STYLE_NPCS.get(cleaned);
		if (explicitNpc != null)
		{
			return explicitNpc;
		}

		if (!hasProjectile && inMeleeDistance)
		{
			if (containsAny(cleaned, "mage", "wizard", "sorcerer", "warlock", "banshee"))
			{
				return AttackStyle.MAGIC;
			}
			return AttackStyle.MELEE;
		}

		if (containsAny(cleaned, "mage", "wizard", "mystic", "warlock", "sorcerer", "dragon", "wyrm",
			"drake", "kraken", "smoke devil", "spectre", "banshee", "infernal", "pyrelord", "zulrah",
			"ket-zek", "jal-zek"))
		{
			return AttackStyle.MAGIC;
		}

		if (containsAny(cleaned, "ranger", "archer", "thrower", "sniper", "bowman", "aviansie",
			"dark beast", "tzhaar-xil", "tok-xil", "jal-xil", "blowpipe", "crossbow", "ballista"))
		{
			return AttackStyle.RANGED;
		}

		return hasProjectile ? AttackStyle.RANGED : (inMeleeDistance ? AttackStyle.MELEE : AttackStyle.TYPELESS);
	}

	static String cleanName(String rawName)
	{
		if (rawName == null)
		{
			return "";
		}
		return rawName.replaceAll("<[^>]+>", "").trim().toLowerCase(Locale.ROOT);
	}

	private static boolean containsAny(String haystack, String... needles)
	{
		for (String needle : needles)
		{
			if (haystack.contains(needle.toLowerCase(Locale.ROOT)))
			{
				return true;
			}
		}
		return false;
	}
}
