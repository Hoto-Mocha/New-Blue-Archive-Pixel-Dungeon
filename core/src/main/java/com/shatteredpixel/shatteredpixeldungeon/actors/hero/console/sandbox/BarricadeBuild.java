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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.watabou.noosa.audio.Sample;

public class BarricadeBuild extends SandboxConsoleContent {
    public static final BarricadeBuild INSTANCE = new BarricadeBuild();

    @Override
    public int icon() {
        return HeroIcon.SANDBOX_BARRICADE;
    }

    @Override
    public boolean canBuild(int target) {
        return super.canBuild(target)
                && (Dungeon.level.map[target] == Terrain.DOOR || (Dungeon.level.passable[target] && !Dungeon.level.avoid[target]))
                && Actor.findChar(target) == null;
    }

    @Override
    public boolean execute(Hero hero, int target) {
        if (Dungeon.level.distance(hero.pos, target) > 1) {
            hero.yellW("need_to_be_adjacent");
            return false;
        }
        if ((target == hero.pos && Dungeon.level.map[target] == Terrain.OPEN_DOOR) || !canBuild(target)) {
            hero.yellW("cannot_do");
            return false;
        }

        hero.sprite.zap(target);
        if (Dungeon.level.map[target] != Terrain.OPEN_DOOR && Dungeon.level.map[target] != Terrain.DOOR) {
            if (Dungeon.level.map[target] == Terrain.EMPTY_SP) {
                Level.set(target, Terrain.STATUE_SP);
            } else {
                Level.set(target, Terrain.STATUE);
            }
        } else {
            Level.set(target, Terrain.BARRICADE);
        }
        hero.spendAndNext(1);

        GameScene.updateMap(target);
        CellEmitter.get( target - Dungeon.level.width() ).start(Speck.factory(Speck.ROCK), 0.07f, 10);
        Sample.INSTANCE.play(Assets.Sounds.ROCKS);
        if (Dungeon.level.heroFOV[target]) Dungeon.observe();
        return true;
    }

    @Override
    public int countUse() {
        return 2;
    }

    @Override
    public boolean canSelect(Hero hero) {
        return super.canSelect(hero) && Dungeon.depth % 5 != 0 && Dungeon.depth != 26;
    }
}
