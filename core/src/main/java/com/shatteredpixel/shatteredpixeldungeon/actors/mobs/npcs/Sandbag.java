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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.CounterBuff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SheepSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

public class Sandbag extends NPC {

	{
		spriteClass = SheepSprite.class;
		HP = HT = 10;
		properties.add(Property.IMMOVABLE);
		properties.add(Property.DEMONIC);
		properties.add(Property.STATIC);
		properties.add(Property.INORGANIC);
	}

	@Override
	public int drRoll() {
		return 0;
	}

	@Override
	public int defenseSkill(Char enemy) {
		return 0;
	}

	@Override
	public void damage( int dmg, Object src ) {
		sprite.showStatus( CharSprite.NEGATIVE, Integer.toString(dmg) );
		Buff.affect(this, DPTTracker.class).countUp(dmg);
	}

	@Override
	public boolean heroShouldInteract() {
		return false;
	}

	@Override
	public boolean interact(Char c) {
		return true;
	}

	public static class DPTTracker extends CounterBuff {
		{
			actPriority = HERO_PRIO+1;
		}

		@Override
		public void detach() {
			GLog.i(Messages.get(Sandbag.class, "damage", Integer.toString((int)count())));
			super.detach();
		}

		@Override
		public boolean act() {
			detach();
			return true;
		}
	}
}