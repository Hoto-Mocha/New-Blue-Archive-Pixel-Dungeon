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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero.console.fantasy;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.console.YuzuConsoleContent;
import com.watabou.noosa.Image;

public abstract class FantasyConsoleContent extends YuzuConsoleContent {
    @Override
    public boolean usesTargeting() {
        return true;
    }

    @Override
    public boolean hideWindow() {
        return true;
    }

    @Override
    public boolean canSelect(Hero hero) {
        return hero.buff(FantasyConsoleBuff.class) != null && hero.buff(FantasyConsoleBuff.class).count() >=0;
    }

    @Override
    public void onContentExecuted(Hero hero) {
        Buff.affect(hero, FantasyConsoleBuff.class).countDown(countUse());
    }

    public int min(Hero hero) {
        return 5*hero.pointsInTalent(Talent.YUZU_EX2_2)+hero.lvl/3;
    }

    public int max(Hero hero) {
        return 10*(hero.pointsInTalent(Talent.YUZU_EX2_2)+1)+hero.lvl;
    }

    public int damageRoll(Hero hero) {
        return Hero.heroDamageIntRange(min(hero), max(hero));
    }

    //판타지 콘솔 버프
    public static class FantasyConsoleBuff extends ConsoleBuff {
        @Override
        public void tintIcon(Image icon) {
            icon.hardlight(0f, 0, 1f);
        }
    }
}
