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

package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.console.YuzuConsoleContent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.miracles.MariMiracle;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.shops.YuzuShopContent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.ClericSpell;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;

//icons for hero subclasses and abilities atm, maybe add classes?
public class HeroIcon extends Image {

	private static TextureFilm film;
	private static final int SIZE = 16;

	//transparent icon
	public static final int NONE    = 127;

	public static final int CUSTOM_THRESHOLD = 10_000;
	public static final int CUST = CUSTOM_THRESHOLD; //shorthand that's quicker to use
	/***********************
	 * Hero icons added with spritesheet IDs beyond CUSTOM_THRESHOLD use Assets.Custom.HERO_ICONS_CUSTOM,
	 * instead of Assets.Interface.HERO_ICONS. This makes it easier for other devs to add new hero icons
	 * to Shattered without having to mess with the base icons file, and manage upstream changes
	 ***********************/

	//subclasses
	public static final int BERSERKER   = 0;
	public static final int GLADIATOR   = 1;
	public static final int BATTLEMAGE  = 2;
	public static final int WARLOCK     = 3;
	public static final int ASSASSIN    = 4;
	public static final int FREERUNNER  = 5;
	public static final int SNIPER      = 6;
	public static final int WARDEN      = 7;
	public static final int CHAMPION    = 8;
	public static final int MONK        = 9;
	public static final int PRIEST      = 10;
	public static final int PALADIN     = 11;

	//abilities
	public static final int HEROIC_LEAP     = 16;
	public static final int SHOCKWAVE       = 17;
	public static final int ENDURE          = 18;
	public static final int ELEMENTAL_BLAST = 19;
	public static final int WILD_MAGIC      = 20;
	public static final int WARP_BEACON     = 21;
	public static final int SMOKE_BOMB      = 22;
	public static final int DEATH_MARK      = 23;
	public static final int SHADOW_CLONE    = 24;
	public static final int SPECTRAL_BLADES = 25;
	public static final int NATURES_POWER   = 26;
	public static final int SPIRIT_HAWK     = 27;
	public static final int CHALLENGE       = 28;
	public static final int ELEMENTAL_STRIKE= 29;
	public static final int FEINT           = 30;
	public static final int ASCENDED_FORM   = 31;
	public static final int TRINITY         = 32;
	public static final int POWER_OF_MANY   = 33;
	public static final int RATMOGRIFY      = 34;

	//cleric spells
	public static final int GUIDING_LIGHT   = 40;
	public static final int HOLY_WEAPON     = 41;
	public static final int HOLY_WARD       = 42;
	public static final int HOLY_INTUITION  = 43;
	public static final int SHIELD_OF_LIGHT = 44;
	public static final int RECALL_GLYPH    = 45;
	public static final int SUNRAY          = 46;
	public static final int DIVINE_SENSE    = 47;
	public static final int BLESS           = 48;
	public static final int CLEANSE         = 49;
	public static final int RADIANCE        = 50;
	public static final int HOLY_LANCE      = 51;
	public static final int HALLOWED_GROUND = 52;
	public static final int MNEMONIC_PRAYER = 53;
	public static final int SMITE           = 54;
	public static final int LAY_ON_HANDS    = 55;
	public static final int AURA_OF_PROTECTION = 56;
	public static final int WALL_OF_LIGHT   = 57;
	public static final int DIVINE_INTERVENTION = 58;
	public static final int JUDGEMENT       = 59;
	public static final int FLASH           = 60;
	public static final int BODY_FORM       = 61;
	public static final int MIND_FORM       = 62;
	public static final int SPIRIT_FORM     = 63;
	public static final int BEAMING_RAY     = 64;
	public static final int LIFE_LINK       = 65;
	public static final int STASIS          = 66;

	//all cleric spells have a separate icon with no background for the action indicator
	public static final int SPELL_ACTION_OFFSET      = 32;

	//action indicator visuals
	public static final int BERSERK         = 104;
	public static final int COMBO           = 105;
	public static final int PREPARATION     = 106;
	public static final int MOMENTUM        = 107;
	public static final int SNIPERS_MARK    = 108;
	public static final int WEAPON_SWAP     = 109;
	public static final int MONK_ABILITIES  = 110;

	private static TextureFilm custFilm;

	//new subclasses
	public static final int HERO_OF_LIGHT	= CUST+0;
	public static final int BATTERY_CHARGE	= CUST+1;
	public static final int SHOOT_ALL		= CUST+2;
	public static final int SPREAD_SHOT		= CUST+3;
	public static final int RABBIT_SQUAD	= CUST+4;
	public static final int SUPPORT_DRONE	= CUST+5;
	public static final int SHIELD_BASH		= CUST+6;
	public static final int SWIFT_MOVEMENT	= CUST+7;
	public static final int PROFESSIONAL_RIDING	= CUST+8;
	public static final int BANK_ROBBER		= CUST+9;
	public static final int DOUBLE_BARREL	= CUST+10;
	public static final int CONVERSATION	= CUST+11;
	public static final int TELESCOPE	 	= CUST+12;
	public static final int CAMOUFLAGE	 	= CUST+13;
	public static final int AVANT_GARDE_KUN = CUST+14;
	public static final int GAME_START		= CUST+15;
	public static final int SWITCHING		= CUST+16;
	public static final int CHASE			= CUST+17;
	public static final int CALL_OF_STAR	= CUST+18;
	public static final int SHOOTING_STAR 	= CUST+19;
	public static final int DEVOUT_PRAYER	= CUST+20;
	public static final int SYMBOL_OF_PEACE	= CUST+21;
	public static final int GUN_STORM		= CUST+22;
	public static final int SHIELD_DEPLOY	= CUST+23;

	//new armor abilities
	public static final int ARIS_1			= CUST+24;
	public static final int ARIS_2			= CUST+25;
	public static final int ARIS_3			= CUST+26;
	public static final int NONOMI_1		= CUST+27;
	public static final int NONOMI_2		= CUST+28;
	public static final int NONOMI_3		= CUST+29;
	public static final int MIYAKO_1		= CUST+30;
	public static final int MIYAKO_2		= CUST+31;
	public static final int MIYAKO_3		= CUST+32;
	public static final int HOSHINO_1		= CUST+33;
	public static final int HOSHINO_2		= CUST+34;
	public static final int HOSHINO_3		= CUST+35;
	public static final int SHIROKO_1		= CUST+36;
	public static final int SHIROKO_2		= CUST+37;
	public static final int SHIROKO_3		= CUST+38;
	public static final int NOA_1			= CUST+39;
	public static final int NOA_2			= CUST+40;
	public static final int NOA_3			= CUST+41;
	public static final int MIYU_1			= CUST+42;
	public static final int MIYU_2			= CUST+43;
	public static final int MIYU_3			= CUST+44;
	public static final int YUZU_1			= CUST+45;
	public static final int YUZU_2			= CUST+46;
	public static final int YUZU_3			= CUST+47;
	public static final int IZUNA_1			= CUST+48;
	public static final int IZUNA_2			= CUST+49;
	public static final int IZUNA_3			= CUST+50;
	public static final int MIKA_1			= CUST+51;
	public static final int MIKA_2			= CUST+52;
	public static final int MIKA_3			= CUST+53;
	public static final int MARI_1			= CUST+54;
	public static final int MARI_2			= CUST+55;
	public static final int MARI_3			= CUST+56;
	public static final int KURUMI_1		= CUST+57;
	public static final int KURUMI_2		= CUST+58;
	public static final int KURUMI_3		= CUST+59;

	//new action indicator visuals
  	public static final int CHARGE						= CUST+64;
  	public static final int SHOOT_ALL_ACTION			= CUST+65;
  	public static final int SPREAD_SHOT_ACTION			= CUST+66;
  	public static final int RABBIT_SQUAD_ACTION			= CUST+67;
  	public static final int SHIELD_BASH_ACTION			= CUST+68;
  	public static final int SWIFT_MOVEMENT_ACTION		= CUST+69;
  	public static final int PROFESSIONAL_RIDING_ACTION	= CUST+70;
  	public static final int BANK_ROBBER_ACTION			= CUST+71;
  	public static final int DOUBLE_BARREL_ACTION		= CUST+72;
  	public static final int CONVERSATION_ACTION			= CUST+73;
  	public static final int TELESCOPE_ACTION			= CUST+74;
  	public static final int AVANT_GARDE_KUN_ACTION		= CUST+75;
  	public static final int CHASE_ACTION				= CUST+76;
  	public static final int CALL_OF_STAR_ACTION			= CUST+77;
  	public static final int SHOOTING_STAR_ACTION 		= CUST+78;
  	public static final int SHIELD_DEPLOY_ACTION 		= CUST+79;

	//Yuzu abilities
	public static final int SHOP_1			= CUST + 88;
	public static final int SHOP_2			= CUST + 89;
	public static final int SHOP_3			= CUST + 90;
	public static final int SHOP_4			= CUST + 91;
	public static final int SHOP_5			= CUST + 92;
	public static final int SHOP_6			= CUST + 93;
	public static final int SHOP_7			= CUST + 94;
	public static final int SHOP_8			= CUST + 95;
	public static final int SHOP_9			= CUST + 96;
	public static final int SHOP_10			= CUST + 97;
	public static final int CONTINUE_CONSOLE= CUST + 98;
	public static final int FIGHTER_CONSOLE	= CUST + 99;
	public static final int FANTASY_CONSOLE = CUST + 100;
	public static final int SANDBOX_CONSOLE	= CUST + 101;
	public static final int SHOP_11			= CUST + 102;
	public static final int SHOP_12			= CUST + 103;
	public static final int SHOP_13			= CUST + 104;

	public static final int FIGHTER_WEAK_ATK= CUST + 112;
	public static final int FIGHTER_STROING_ATK= CUST + 113;
	public static final int FIGHTER_CHARGE	= CUST + 114;
	public static final int FIGHTER_LEFT	= CUST + 115;
	public static final int FIGHTER_UP		= CUST + 116;
	public static final int FIGHTER_DOWN	= CUST + 117;
	public static final int FIGHTER_RIGHT	= CUST + 118;

	public static final int FANTASY_FIREBALL= CUST + 119;
	public static final int FANTASY_HYDROPUMP= CUST + 120;
	public static final int FANTASY_LIGHTNING= CUST + 121;
	public static final int FANTASY_ICE_LANCE= CUST + 122;
	public static final int FANTASY_BLACKHOLE= CUST + 123;

	public static final int SANDBOX_FARMING	= CUST + 124;
	public static final int SANDBOX_BARRICADE	= CUST + 125;
	public static final int SANDBOX_BRIDGE	= CUST + 126;
	public static final int SANDBOX_DIG		= CUST + 127;
	public static final int SANDBOX_WELL	= CUST + CUST;

	//mari miracles
	public static final int LIGHT_BULLET	= CUST + 136;
	public static final int PROTECTION		= CUST + 137;
	public static final int PRAY			= CUST + 138;
	public static final int UNHOLY_DETECTION= CUST + 139;
	public static final int SILVER_BULLET	= CUST + 140;
	public static final int MIND_BIND		= CUST + 141;
	public static final int BLESS_OF_CHARITY= CUST + 142;
	public static final int HOLY_PROTECTION = CUST + 143;
	public static final int HOLY_BULLET		= CUST + 144;
	public static final int HOLY_BLAST		= CUST + 145;
	public static final int THUNDER_LANCE	= CUST + 146;
	public static final int HOLY_MANTLE		= CUST + 147;
	public static final int HEALING_TOUCH	= CUST + 148;
	public static final int BAPTIZE			= CUST + 149;
	public static final int SALVATION		= CUST + 150;
	public static final int REPENT			= CUST + 151;
	public static final int FLASH_MIRACLE	= CUST + 152;
	public static final int BLESS_OF_LIGHT	= CUST + 153;
	public static final int PUNISHMENT_BULLET	= CUST + 154;
	public static final int TOUGH_BODY			= CUST + 155;
	public static final int CRYSTAL_MIND		= CUST + 156;
	public static final int HOLY_SOUL			= CUST + 157;
	public static final int ENCORE			= CUST + 158;
	public static final int CHARITY_KISS	= CUST + 159;
	public static final int HEART_OVERFLOW	= CUST + 160;


	public HeroIcon(HeroSubClass subCls){
		this(subCls.icon());
	}

	public HeroIcon(ArmorAbility abil){
		this(abil.icon());
	}

	public HeroIcon(ActionIndicator.Action action){
		this(action.actionIcon());
	}

	public HeroIcon(ClericSpell spell){
		this(spell.icon());
	}

	private HeroIcon(int icon){
		super();
		if (icon < CUSTOM_THRESHOLD){
			texture( Assets.Interfaces.HERO_ICONS );
			if (film == null){
				film = new TextureFilm(texture, SIZE, SIZE);
			}
			frame(film.get(icon));
		} else {
			texture( Assets.Custom.HERO_ICONS_CUSTOM );
			if (custFilm == null){
				custFilm = new TextureFilm(texture, SIZE, SIZE);
			}
			frame(custFilm.get(icon-CUSTOM_THRESHOLD));
		}
	}

	public HeroIcon(MariMiracle miracle){
		super( Assets.Custom.HERO_ICONS_CUSTOM );
		if (film == null){
			film = new TextureFilm(texture, SIZE, SIZE);
		}
		frame(film.get(miracle.icon()-CUSTOM_THRESHOLD));
	}

	public HeroIcon(YuzuShopContent content){
		super( Assets.Custom.HERO_ICONS_CUSTOM );
		if (film == null){
			film = new TextureFilm(texture, SIZE, SIZE);
		}
		frame(film.get(content.icon()-CUSTOM_THRESHOLD));
	}

	public HeroIcon(YuzuConsoleContent content){
		super( Assets.Custom.HERO_ICONS_CUSTOM );
		if (film == null){
			film = new TextureFilm(texture, SIZE, SIZE);
		}
		frame(film.get(content.icon()-CUSTOM_THRESHOLD));
	}

}
