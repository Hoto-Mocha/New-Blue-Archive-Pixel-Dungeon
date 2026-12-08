/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * Blue Archive Pixel Dungeon
 * Copyright (C) 2023-2026 Hoto-Mocha
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.QuickSlot;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.YuzuStatus;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.aris.BatteryChange;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.aris.Division;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.aris.ExtendedLaser;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.cleric.AscendedForm;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.cleric.PowerOfMany;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.cleric.Trinity;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.Challenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.ElementalStrike;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.Feint;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.hoshino.Chase;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.hoshino.ShieldParry;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.hoshino.SpikeShield;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.huntress.NaturesPower;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.huntress.SpectralBlades;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.huntress.SpiritHawk;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.izuna.Blink;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.izuna.SmokeSpread;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.izuna.ThrowingThunder;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.kurumi.DefensivePosition;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.kurumi.LineClear;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.kurumi.SniperSupport;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mage.ElementalBlast;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mage.WarpBeacon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mage.WildMagic;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mari.IdolConcert;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mari.LightMagazineReload;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mari.MariTrinity;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mika.PerfectDeception;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mika.RollCakeThrow;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mika.SuperMeteor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.miyako.CloseAirSupport;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.miyako.Helicopter;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.miyako.WireHook;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.miyu.AntiMaterialRifle;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.miyu.Flashbang;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.miyu.HPBullet;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.noa.Hologram;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.noa.SuperNovaBeam;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.noa.TrapDuplicate;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.nonomi.Bipod;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.nonomi.BlackCard;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.nonomi.Present;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.DeathMark;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.ShadowClone;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.SmokeBomb;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.shiroko.GPSRoute;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.shiroko.PenetrationShot;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.shiroko.WeakeningGrenade;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.warrior.Endure;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.warrior.HeroicLeap;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.warrior.Shockwave;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.yuzu.Cabinet;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.yuzu.PVP;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.yuzu.VIPMembership;
import com.shatteredpixel.shatteredpixeldungeon.items.BrokenSeal;
import com.shatteredpixel.shatteredpixeldungeon.items.ConversionKit;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KingsCrown;
import com.shatteredpixel.shatteredpixeldungeon.items.Teleporter;
import com.shatteredpixel.shatteredpixeldungeon.items.TengusMask;
import com.shatteredpixel.shatteredpixeldungeon.items.Waterskin;
import com.shatteredpixel.shatteredpixeldungeon.items.active.Bicycle;
import com.shatteredpixel.shatteredpixeldungeon.items.active.Claymore;
import com.shatteredpixel.shatteredpixeldungeon.items.active.FlashBang;
import com.shatteredpixel.shatteredpixeldungeon.items.active.HandGrenade;
import com.shatteredpixel.shatteredpixeldungeon.items.active.IronHorus;
import com.shatteredpixel.shatteredpixeldungeon.items.active.Laptop;
import com.shatteredpixel.shatteredpixeldungeon.items.active.TrashBin;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.PlateArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.AlchemistsToolkit;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CrossNecklace;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.NinjaCape;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Scrunchie;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.SkeletonKey;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfInvisibility;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLevitation;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfMindVision;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfPurity;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfHoneyedHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfAccuracy;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEnergy;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfMight;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfLullaby;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMirrorImage;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRage;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRetribution;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.MagicalInfusion;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Cudgel;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Dagger;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Gloves;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Rapier;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.SuperNova;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WornShortsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.AR.AR_T1;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.AR.AR_T5;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.GL.GL_T1;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.Gun;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.HG.HG_T1;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.MG.MG_T1;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.SG.SG_T1;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.SMG.SMG_T1;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.SR.SR_T1;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.quick.AssassinsKunai;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.special.FlashShield;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingKnife;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingSpike;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingStone;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.DeviceCompat;

public enum HeroClass {

	ARIS(HeroSubClass.LIGHT_HERO, HeroSubClass.BATTERY_CHARGE),
	NONOMI(HeroSubClass.SHOOT_ALL, HeroSubClass.SPREAD_SHOT),
	MIYAKO(HeroSubClass.RABBIT_SQUAD, HeroSubClass.SUPPORT_DRONE),
	HOSHINO(HeroSubClass.SHIELD_BASH, HeroSubClass.SWIFT_MOVEMENT),
	SHIROKO(HeroSubClass.PROFESSIONAL_RIDING, HeroSubClass.BANK_ROBBER),
	NOA(HeroSubClass.DOUBLE_BARREL, HeroSubClass.CONVERSATION),
	MIYU(HeroSubClass.TELESCOPE, HeroSubClass.CAMOUFLAGE),
	YUZU(HeroSubClass.AVANT_GARDE_KUN, HeroSubClass.GAME_START),
	IZUNA(HeroSubClass.SWITCHING, HeroSubClass.CHASE),
	MIKA(HeroSubClass.CALL_OF_STAR, HeroSubClass.SHOOTING_STAR),
	MARI(HeroSubClass.DEVOUT_PRAYER, HeroSubClass.SYMBOL_OF_PEACE),
	KURUMI(HeroSubClass.GUN_STORM, HeroSubClass.SHIELD_DEPLOY),

	WARRIOR( HeroSubClass.BERSERKER, HeroSubClass.GLADIATOR ),
	MAGE( HeroSubClass.BATTLEMAGE, HeroSubClass.WARLOCK ),
	ROGUE( HeroSubClass.ASSASSIN, HeroSubClass.FREERUNNER ),
	HUNTRESS( HeroSubClass.SNIPER, HeroSubClass.WARDEN ),
	DUELIST( HeroSubClass.CHAMPION, HeroSubClass.MONK ),
	CLERIC( HeroSubClass.PRIEST, HeroSubClass.PALADIN );

	private HeroSubClass[] subClasses;

	HeroClass( HeroSubClass...subClasses ) {
		this.subClasses = subClasses;
	}

	public void initHero( Hero hero ) {

		hero.heroClass = this;
		Talent.initClassTalents(hero);

		Item i = new ClothArmor().identify();
		if (!Challenges.isItemBlocked(i)) hero.belongings.armor = (ClothArmor)i;

		i = new Food();
		if (!Challenges.isItemBlocked(i)) i.collect();

		new VelvetPouch().collect();
		Dungeon.LimitedDrops.VELVET_POUCH.drop();

		Waterskin waterskin = new Waterskin();
		waterskin.collect();

		if (DeviceCompat.isDebug() || Dungeon.customSeedText.contains("test")) {
			new RingOfMight().identify().upgrade(10).collect();
			new RingOfEnergy().identify().upgrade(10).collect();
			new RingOfHaste().identify().upgrade(100).collect();
			new RingOfAccuracy().identify().upgrade(100).collect();
			new AlchemistsToolkit().identify().upgrade(10).collect();
			new SkeletonKey().identify().upgrade(10).collect();
//			new TalismanOfForesight().identify().upgrade(10).collect();
			new ElixirOfHoneyedHealing().identify().quantity(500).collect();
			new AR_T5().identify().upgrade(100).collect();
			new PlateArmor().identify().upgrade(100).collect();
			new Teleporter().collect();
			new TengusMask().collect();
			new KingsCrown().collect();
			new MagicalInfusion().quantity(10).collect();
		}

		new ScrollOfIdentify().identify();

		switch (this) {
			case ARIS:
				initAris( hero );
				break;

			case NONOMI:
				initNonomi( hero );
				break;

			case MIYAKO:
				initMiyako( hero );
				break;

			case HOSHINO:
				initHoshino( hero );
				break;

			case SHIROKO:
				initShiroko( hero );
				break;

			case NOA:
				initNoa( hero );
				break;

			case MIYU:
				initMiyu( hero );
				break;

			case YUZU:
				initYuzu( hero );
				break;

			case IZUNA:
				initIzuna( hero );
				break;

			case MIKA:
				initMika( hero );
				break;

			case MARI:
				initMari( hero );
				break;

			case KURUMI:
				initKurumi( hero );
				break;



			case WARRIOR:
				initWarrior( hero );
				break;

			case MAGE:
				initMage( hero );
				break;

			case ROGUE:
				initRogue( hero );
				break;

			case HUNTRESS:
				initHuntress( hero );
				break;

			case DUELIST:
				initDuelist( hero );
				break;

			case CLERIC:
				initCleric( hero );
				break;
		}

		if (SPDSettings.quickslotWaterskin()) {
			for (int s = 0; s < QuickSlot.SIZE; s++) {
				if (Dungeon.quickslot.getItem(s) == null) {
					Dungeon.quickslot.setSlot(s, waterskin);
					break;
				}
			}
		}

	}

//	public Badges.Badge masteryBadge() {
//		switch (this) {
//			case WARRIOR:
//				return Badges.Badge.MASTERY_WARRIOR;
//			case MAGE:
//				return Badges.Badge.MASTERY_MAGE;
//			case ROGUE:
//				return Badges.Badge.MASTERY_ROGUE;
//			case HUNTRESS:
//				return Badges.Badge.MASTERY_HUNTRESS;
//			case DUELIST:
//				return Badges.Badge.MASTERY_DUELIST;
//			case CLERIC:
//				return Badges.Badge.MASTERY_CLERIC;
//		}
//		return null;
//	}

	private static void initAris(Hero hero) {
		(hero.belongings.weapon = new WornShortsword()).identify();
		SuperNova superNova = new SuperNova();
		superNova.collect();
		Dungeon.quickslot.setSlot(0, superNova);

		ThrowingStone stones = new ThrowingStone();
		stones.identify().quantity(3).collect();
		Dungeon.quickslot.setSlot(1, stones);

		if (hero.belongings.armor != null){
			hero.belongings.armor.affixSeal(new BrokenSeal());
			Catalog.setSeen(BrokenSeal.class); //as it's not added to the inventory
		}

		new PotionOfHealing().identify();
		new ScrollOfRage().identify();
	}

	private static void initNonomi(Hero hero) {
		MG_T1 mgT1 = new MG_T1();
		(hero.belongings.weapon = mgT1).identify();
		Dungeon.quickslot.setSlot(0, mgT1);

		new PotionOfExperience().identify();
		new ScrollOfLullaby().identify();
	}

	private static void initMiyako(Hero hero) {
		SMG_T1 smgT1 = new SMG_T1();
		(hero.belongings.weapon = smgT1).identify();
		Dungeon.quickslot.setSlot(0, smgT1);
		Claymore claymore = new Claymore();
		claymore.collect();
		Dungeon.quickslot.setSlot(1, claymore);
		HandGrenade handGrenade = new HandGrenade();
		handGrenade.collect();
		Dungeon.quickslot.setSlot(2, handGrenade);

		new PotionOfMindVision().identify();
		new ScrollOfMirrorImage().identify();
	}

	private static void initHoshino(Hero hero) {
		SG_T1 sgT1 = new SG_T1();
		(hero.belongings.weapon = sgT1).identify();
		Dungeon.quickslot.setSlot(0, sgT1);
		IronHorus ironHorus = new IronHorus();
		ironHorus.collect();
		Dungeon.quickslot.setSlot(1, ironHorus);

		new PotionOfLevitation().identify();
		new ScrollOfLullaby().identify();
	}

	private static void initShiroko(Hero hero) {
		AR_T1 arT1 = new AR_T1();
		(hero.belongings.weapon = arT1).identify();
		Dungeon.quickslot.setSlot(0, arT1);

		Bicycle bicycle = new Bicycle();
		bicycle.collect();
		Dungeon.quickslot.setSlot(1, bicycle);

		new PotionOfHaste().identify();
		new ScrollOfMagicMapping().identify();
	}

	private static void initNoa(Hero hero) {
		HG_T1 hgT1 = new HG_T1();
		(hero.belongings.weapon = hgT1).identify();
		Dungeon.quickslot.setSlot(0, hgT1);

		if (hero.belongings.weapon instanceof Gun){
			((Gun) hero.belongings.weapon).affixKit(new ConversionKit());
			((Gun) hero.belongings.weapon).quickReload();
			Catalog.setSeen(ConversionKit.class); //as it's not added to the inventory
		}

		new PotionOfMindVision().identify();
		new ScrollOfMagicMapping().identify();
	}

	private static void initMiyu(Hero hero) {
		SR_T1 srT1 = new SR_T1();
		(hero.belongings.weapon = srT1).identify();

		ThrowingKnife knives = new ThrowingKnife();
		knives.identify().collect();

		TrashBin bin = new TrashBin();
		bin.collect();

		Dungeon.quickslot.setSlot(0, srT1);
		Dungeon.quickslot.setSlot(1, bin);
		Dungeon.quickslot.setSlot(2, knives);

		new PotionOfInvisibility().identify();
		new ScrollOfTeleportation().identify();
	}

	private static void initYuzu(Hero hero) {
		GL_T1 glT1 = new GL_T1();
		(hero.belongings.weapon = glT1).identify();
		Laptop laptop = new Laptop();
		laptop.collect();

		Dungeon.quickslot.setSlot(0, glT1);
		Dungeon.quickslot.setSlot(1, laptop);

		Buff.affect(hero, YuzuStatus.class);

		new PotionOfLiquidFlame().identify();
		new ScrollOfUpgrade().identify();
	}

	private static void initIzuna(Hero hero) {
		SMG_T1 smgT1 = new SMG_T1();
		(hero.belongings.weapon = smgT1).identify();

		NinjaCape cape = new NinjaCape();
		(hero.belongings.artifact = cape).identify();
		hero.belongings.artifact.activate( hero );

		AssassinsKunai kunai = new AssassinsKunai();
		kunai.identify().collect();

		ThrowingKnife knives = new ThrowingKnife();
		knives.identify().collect();

		Dungeon.quickslot.setSlot(0, smgT1);
		Dungeon.quickslot.setSlot(1, cape);
		Dungeon.quickslot.setSlot(2, kunai);
		Dungeon.quickslot.setSlot(3, knives);


		new PotionOfHaste().identify();
		new ScrollOfMirrorImage().identify();
	}

	private static void initMika(Hero hero) {
		SMG_T1 smgT1 = new SMG_T1();
		(hero.belongings.weapon = smgT1).identify();

		Scrunchie scrunchie = new Scrunchie();
		(hero.belongings.artifact = scrunchie).identify();
		hero.belongings.artifact.activate( hero );

		Dungeon.quickslot.setSlot(0, smgT1);
		Dungeon.quickslot.setSlot(1, scrunchie);

		new PotionOfLevitation().identify();
		new ScrollOfRetribution().identify();
	}
	private static void initMari(Hero hero) {
		HG_T1 hgT1 = new HG_T1();
		(hero.belongings.weapon = hgT1).identify();

		CrossNecklace necklace = new CrossNecklace();
		(hero.belongings.artifact = necklace).identify();
		hero.belongings.artifact.activate( hero );

		Dungeon.quickslot.setSlot(0, necklace);
		Dungeon.quickslot.setSlot(1, hgT1);

		new PotionOfPurity().identify();
		new ScrollOfRemoveCurse().identify();
	}
	private static void initKurumi(Hero hero) {
        FlashShield shield = new FlashShield();
		(hero.belongings.weapon = shield).identify();

		SMG_T1 smgT1 = new SMG_T1();
		(hero.belongings.secondWep = smgT1).identify();

		FlashBang flashBang = new FlashBang();
		flashBang.collect();

		Dungeon.quickslot.setSlot(0, smgT1);
		Dungeon.quickslot.setSlot(1, flashBang);

		new PotionOfStrength().identify();
		new ScrollOfRage().identify();
	}

	private static void initWarrior( Hero hero ) {
		(hero.belongings.weapon = new WornShortsword()).identify();
		ThrowingStone stones = new ThrowingStone();
		stones.identify().collect();

		Dungeon.quickslot.setSlot(0, stones);

		if (hero.belongings.armor != null){
			hero.belongings.armor.affixSeal(new BrokenSeal());
			Catalog.setSeen(BrokenSeal.class); //as it's not added to the inventory
		}

		new PotionOfHealing().identify();
		new ScrollOfRage().identify();
	}

	private static void initMage( Hero hero ) {
		MagesStaff staff;

		staff = new MagesStaff(new WandOfMagicMissile());

		(hero.belongings.weapon = staff).identify();
		hero.belongings.weapon.activate(hero);

		Dungeon.quickslot.setSlot(0, staff);

		new ScrollOfUpgrade().identify();
		new PotionOfLiquidFlame().identify();
	}

	private static void initRogue( Hero hero ) {
		(hero.belongings.weapon = new Dagger()).identify();

		CloakOfShadows cloak = new CloakOfShadows();
		(hero.belongings.artifact = cloak).identify();
		hero.belongings.artifact.activate( hero );

		ThrowingKnife knives = new ThrowingKnife();
		knives.identify().collect();

		Dungeon.quickslot.setSlot(0, cloak);
		Dungeon.quickslot.setSlot(1, knives);

		new ScrollOfMagicMapping().identify();
		new PotionOfInvisibility().identify();
	}

	private static void initHuntress( Hero hero ) {

		(hero.belongings.weapon = new Gloves()).identify();
		SpiritBow bow = new SpiritBow();
		bow.identify().collect();

		Dungeon.quickslot.setSlot(0, bow);

		new PotionOfMindVision().identify();
		new ScrollOfLullaby().identify();
	}

	private static void initDuelist( Hero hero ) {

		(hero.belongings.weapon = new Rapier()).identify();
		hero.belongings.weapon.activate(hero);

		ThrowingSpike spikes = new ThrowingSpike();
		spikes.quantity(2).identify().collect(); //set quantity is 3, but Duelist starts with 2

		Dungeon.quickslot.setSlot(0, hero.belongings.weapon);
		Dungeon.quickslot.setSlot(1, spikes);

		new PotionOfStrength().identify();
		new ScrollOfMirrorImage().identify();
	}

	private static void initCleric( Hero hero ) {

		(hero.belongings.weapon = new Cudgel()).identify();
		hero.belongings.weapon.activate(hero);

		HolyTome tome = new HolyTome();
		(hero.belongings.artifact = tome).identify();
		hero.belongings.artifact.activate( hero );

		Dungeon.quickslot.setSlot(0, tome);

		new PotionOfPurity().identify();
		new ScrollOfRemoveCurse().identify();
	}

	public String title() {
		return Messages.get(HeroClass.class, name());
	}

	public String desc(){
		return Messages.get(HeroClass.class, name()+"_desc");
	}

	public String shortDesc(){
		return Messages.get(HeroClass.class, name()+"_desc_short");
	}

	public HeroSubClass[] subClasses() {
		return subClasses;
	}

	public ArmorAbility[] armorAbilities(){
		switch (this) {
			case ARIS: default:
				return new ArmorAbility[]{new ExtendedLaser(), new Division(), new BatteryChange()};
			case NONOMI:
				return new ArmorAbility[]{new Present(), new BlackCard(), new Bipod()};
			case MIYAKO:
				return new ArmorAbility[]{new WireHook(), new Helicopter(), new CloseAirSupport()};
			case HOSHINO:
				return new ArmorAbility[]{new Chase(), new SpikeShield(), new ShieldParry()};
			case SHIROKO:
				return new ArmorAbility[]{new PenetrationShot(), new WeakeningGrenade(), new GPSRoute()};
			case NOA:
				return new ArmorAbility[]{new TrapDuplicate(), new Hologram(), new SuperNovaBeam()};
			case MIYU:
				return new ArmorAbility[]{new Flashbang(), new HPBullet(), new AntiMaterialRifle()};
			case YUZU:
				return new ArmorAbility[]{new PVP(), new Cabinet(), new VIPMembership()};
			case IZUNA:
				return new ArmorAbility[]{new SmokeSpread(), new Blink(), new ThrowingThunder()};
			case MIKA:
				return new ArmorAbility[]{new RollCakeThrow(), new SuperMeteor(), new PerfectDeception()};
			case MARI:
				return new ArmorAbility[]{new LightMagazineReload(), new MariTrinity(), new IdolConcert()};
			case KURUMI:
				return new ArmorAbility[]{new DefensivePosition(), new LineClear(), new SniperSupport()};

			case WARRIOR:
				return new ArmorAbility[]{new HeroicLeap(), new Shockwave(), new Endure()};
			case MAGE:
				return new ArmorAbility[]{new ElementalBlast(), new WildMagic(), new WarpBeacon()};
			case ROGUE:
				return new ArmorAbility[]{new SmokeBomb(), new DeathMark(), new ShadowClone()};
			case HUNTRESS:
				return new ArmorAbility[]{new SpectralBlades(), new NaturesPower(), new SpiritHawk()};
			case DUELIST:
				return new ArmorAbility[]{new Challenge(), new ElementalStrike(), new Feint()};
			case CLERIC:
				return new ArmorAbility[]{new AscendedForm(), new Trinity(), new PowerOfMany()};
		}
	}

	public String spritesheet() {
		switch (this) {
			case ARIS: default:
				return Assets.Sprites.ARIS;
			case NONOMI:
				return Assets.Sprites.NONOMI;
			case MIYAKO:
				return Assets.Sprites.MIYAKO;
			case HOSHINO:
				return Assets.Sprites.HOSHINO;
			case SHIROKO:
				return Assets.Sprites.SHIROKO;
			case NOA:
				return Assets.Sprites.NOA;
			case MIYU:
				return Assets.Sprites.MIYU;
			case YUZU:
				return Assets.Sprites.YUZU;
			case IZUNA:
				return Assets.Sprites.IZUNA;
			case MIKA:
				return Assets.Sprites.MIKA;
			case MARI:
				return Assets.Sprites.MARI;
			case KURUMI:
				return Assets.Sprites.KURUMI;
			case WARRIOR:
				return Assets.Sprites.WARRIOR;
			case MAGE:
				return Assets.Sprites.MAGE;
			case ROGUE:
				return Assets.Sprites.ROGUE;
			case HUNTRESS:
				return Assets.Sprites.HUNTRESS;
			case DUELIST:
				return Assets.Sprites.DUELIST;
			case CLERIC:
				return Assets.Sprites.CLERIC;
		}
	}

	public String splashArt(){
		switch (this) {
			case ARIS: default:
				return Assets.Splashes.ARIS;
			case NONOMI:
				return Assets.Splashes.NONOMI;
			case MIYAKO:
				return Assets.Splashes.MIYAKO;
			case HOSHINO:
				return Assets.Splashes.HOSHINO;
			case SHIROKO:
				return Assets.Splashes.SHIROKO;
			case NOA:
				return Assets.Splashes.NOA;
			case MIYU:
				return Assets.Splashes.MIYU;
			case YUZU:
				return Assets.Splashes.YUZU;
			case IZUNA:
				return Assets.Splashes.IZUNA;
			case MIKA:
				return Assets.Splashes.MIKA;
			case MARI:
				return Assets.Splashes.MARI;
			case KURUMI:
				return Assets.Splashes.KURUMI;
			case WARRIOR:
				return Assets.Splashes.WARRIOR;
			case MAGE:
				return Assets.Splashes.MAGE;
			case ROGUE:
				return Assets.Splashes.ROGUE;
			case HUNTRESS:
				return Assets.Splashes.HUNTRESS;
			case DUELIST:
				return Assets.Splashes.DUELIST;
			case CLERIC:
				return Assets.Splashes.CLERIC;
		}
	}
	
	public boolean isUnlocked(){
		//always unlock on debug builds
		if (DeviceCompat.isDebug()) return true;

		switch (this){
			case WARRIOR: case MAGE: case ROGUE: case HUNTRESS: case DUELIST: case CLERIC:
				return false;
			default:
				return true;
		}
	}
	
	public String unlockMsg() {
		return shortDesc() + "\n\n" + Messages.get(HeroClass.class, name()+"_unlock");
	}

}
