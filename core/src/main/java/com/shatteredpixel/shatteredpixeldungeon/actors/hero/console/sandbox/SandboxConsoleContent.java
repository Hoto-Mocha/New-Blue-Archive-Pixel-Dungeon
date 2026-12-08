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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero.console.sandbox;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.console.YuzuConsoleContent;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.Image;

public abstract class SandboxConsoleContent extends YuzuConsoleContent {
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
        return hero.buff(SandboxConsoleBuff.class) != null && hero.buff(SandboxConsoleBuff.class).count() >=0;
    }

    @Override
    public String desc() {
        return Messages.get(this, "desc") + "\n\n" + Messages.get(this, "token_cost", countUse());
    }

    @Override
    public void onContentExecuted(Hero hero) {
        Buff.affect(hero, SandboxConsoleBuff.class).countDown(countUse());
    }

    public boolean canBuild(int target) {
        return Dungeon.level.map[target] != Terrain.ENTRANCE
                && Dungeon.level.map[target] != Terrain.ENTRANCE_SP
                && Dungeon.level.map[target] != Terrain.EXIT;
    }

    //판타지 콘솔 버프
    public static class SandboxConsoleBuff extends ConsoleBuff {
        @Override
        public void tintIcon(Image icon) {
            icon.hardlight(1f, 1f, 0);
        }
    }
}
