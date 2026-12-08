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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.fox;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.SG.SG;
import com.shatteredpixel.shatteredpixeldungeon.sprites.NikoSprite;
import com.watabou.utils.Random;

public class Niko extends Fox {

	{
		spriteClass = NikoSprite.class; //니코 스프라이트 사용
		loot = new SG();
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 1 + level, 3 + 3*level); //높은 공격력
	}

	@Override
	public int attackSkill( Char target ) {
		return 10 + level; //높은 정확성
	}

	@Override
	public float speed() {
		if (this.state == HUNTING) return super.speed() * 2; //이동 속도 2배
		else return super.speed();
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return super.canAttack(enemy); //근접에서만 공격 가능
	}

	@Override
	public Fox findPartner() {
		if (kurumiID != -1) return (Fox) Actor.findById(kurumiID);
		if (otogiID != -1) return (Fox) Actor.findById(otogiID);
		if (yukinoID != -1) return (Fox) Actor.findById(yukinoID);
		return null;
	}
}
