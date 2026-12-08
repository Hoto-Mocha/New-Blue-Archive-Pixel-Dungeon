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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero.console.fighter;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;

public class Charge extends FighterConsoleContent {
    public static final Charge INSTANCE = new Charge();

    @Override
    public int icon() {
        return HeroIcon.FIGHTER_CHARGE;
    }

    @Override
    public boolean execute(Hero hero, int target) {
        if (!super.execute(hero, target)) return false;

        if (isEnhanced(hero)) Buff.affect(hero, FighterConsoleBuff.class).countUp(1);
        Buff.affect(hero, FighterConsoleBuff.class).enhance();
        hero.spendAndNext(1f);
        return !isEnhanced(hero);
    }

    @Override
    public boolean canSelect(Hero hero) {
        return super.canSelect(hero) && hero.buff(FighterConsoleBuff.class) != null && hero.buff(FighterConsoleBuff.class).count() > 1;
    }
}
