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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.watabou.noosa.audio.Sample;

public class WellDig extends SandboxConsoleContent {
    public static final WellDig INSTANCE = new WellDig();

    @Override
    public int icon() {
        return HeroIcon.SANDBOX_WELL;
    }

    @Override
    public boolean execute(Hero hero, int target) {
        if (Dungeon.level.distance(hero.pos, target) > 1) {
            hero.yellW("need_to_be_adjacent");
            return false;
        }
        if (!canBuild(target)) {
            hero.yellW("cannot_do");
            return false;
        }

        hero.sprite.zap(target);
        hero.spendAndNext(1);

        Dungeon.level.map[target] = Terrain.EMPTY_WELL;
        CellEmitter.get( target ).start(Speck.factory(Speck.ROCK), 0.07f, 10);
        CellEmitter.center( target ).burst( Speck.factory( Speck.STAR ), 7 );
        Sample.INSTANCE.play(Assets.Sounds.ROCKS);
        Sample.INSTANCE.play(Assets.Sounds.EVOKE);

        GameScene.updateMap(target);

        return true;
    }

    @Override
    public int countUse() {
        return 10;
    }

    @Override
    public boolean canBuild(int target) {
        return super.canBuild(target)
                && Dungeon.level.passable[target]
                && !Dungeon.level.avoid[target]
                && Dungeon.level.map[target] != Terrain.OPEN_DOOR;
    }
}
