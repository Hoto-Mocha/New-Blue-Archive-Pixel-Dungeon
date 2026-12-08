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

package com.shatteredpixel.shatteredpixeldungeon.items.active;
import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BulletParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ConeAOE;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Claymore extends Grenade {

    {
        image = ItemSpriteSheet.CLAYMORE;

        max_amount = 1;
        amount = max_amount;
        dropChance = 0.10f;
    }

    @Override
    public int maxAmount() { //최대 장탄수
        int max = max_amount;

        if (Dungeon.hero != null && Dungeon.hero.pointsInTalent(Talent.MIYAKO_T2_2) > 1) max++;

        return max;
    }

    @Override
    public int explodeMinDmg(int lvl) {
        return super.explodeMinDmg(lvl)*2;
    }

    @Override
    public int explodeMaxDmg(int lvl) {
        return super.explodeMaxDmg(lvl)*2;
    }

    @Override
    public Boomer knockItem(){
        return new Blaster();
    }

    public class Blaster extends Boomer {
        {
            image = ItemSpriteSheet.CLAYMORE;
        }

        @Override
        protected void activate(int cell) {
            super.activate(cell);
            blast(cell);
        }

        @Override
        public void cast(final Hero user, final int dst) {
            int cell = throwPos( user, dst );
            activate(cell);
        }

        private void blast(int cell) {
            int openUpMulti = 1;
            if ((Dungeon.level.map[curUser.pos] == Terrain.DOOR || Dungeon.level.map[curUser.pos] == Terrain.OPEN_DOOR) && hero.hasTalent(Talent.MIYAKO_T3_2)) {
                Dungeon.level.destroy(curUser.pos);
                GameScene.updateMap( curUser.pos );
                openUpMulti += hero.pointsInTalent(Talent.MIYAKO_T3_2);
            }
            Ballistica aim = new Ballistica(hero.pos, cell, Ballistica.WONT_STOP);

            int maxDist = 4*openUpMulti;
            int dist = Math.min(aim.dist, maxDist);

            ConeAOE cone = new ConeAOE(aim,
                    dist,
                    30*openUpMulti,
                    Ballistica.STOP_SOLID | Ballistica.STOP_TARGET);

            hero.sprite.zap(cell);

            ArrayList<Char> affected = new ArrayList<>();
            for (int c : cone.cells){
                CellEmitter.get(c).burst(SmokeParticle.FACTORY, 2);
                CellEmitter.heroCenter(hero.pos).burst(BulletParticle.factory(DungeonTilemap.tileCenterToWorld(c)), 6);
                Char ch = Actor.findChar(c);
                if (ch != null && ch.alignment != hero.alignment){
                    affected.add(ch);
                }
            }

            for (Char ch : affected) {
                ch.damage(Hero.heroDamageIntRange(explodeMinDmg(buffedLvl()), explodeMaxDmg(buffedLvl()))*openUpMulti, this);
                ch.sprite.flash();
                Sample.INSTANCE.play(Assets.Sounds.HIT);
                if (Random.Float() < 0.4f + 0.1f*buffedLvl()) {
                    Buff.affect(ch, Cripple.class, 5f);
                }
            }

            hero.spendAndNext(1f);
            updateQuickslot();
            Sample.INSTANCE.play( Assets.Sounds.BLAST, 1, 1f - 0.1f*openUpMulti );
            Sample.INSTANCE.play( Assets.Sounds.HIT_CRUSH, 1, Random.Float(0.33f, 0.66f) );
        }
    }
}
