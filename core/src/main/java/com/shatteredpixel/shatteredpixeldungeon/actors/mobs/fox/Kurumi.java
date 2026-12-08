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
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.SMG.SMG;
import com.shatteredpixel.shatteredpixeldungeon.sprites.KurumiSprite;
import com.watabou.utils.Random;

public class Kurumi extends Fox {

	{
		spriteClass = KurumiSprite.class; //쿠루미 스프라이트 사용
		loot = new SMG();
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 1 + level/2, 1 + level + level/2 ); //낮은 공격력
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 3 + level); //높은 방어력
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return super.canAttack(enemy); //근접 공격만 가능
	}

	public void adjustStats( int level ) {
		HP = HT = (1 + level) * 8; //높은 체력
		defenseSkill = 1 + level/3; //낮은 회피
	}

	@Override
	public Fox findPartner() {
		if (otogiID != -1) return (Fox) Actor.findById(otogiID);
		if (yukinoID != -1) return (Fox) Actor.findById(yukinoID);
		if (nikoID != -1) return (Fox) Actor.findById(nikoID);
		return null;
	}
	
}
