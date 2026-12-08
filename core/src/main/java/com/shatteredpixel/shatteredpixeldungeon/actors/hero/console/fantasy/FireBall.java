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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ShadowCaster;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.Point;

public class FireBall extends FantasyConsoleContent {
    public static final FireBall INSTANCE = new FireBall();

    @Override
    public int icon() {
        return HeroIcon.FANTASY_FIREBALL;
    }

    @Override
    public boolean execute(Hero hero, int cell) {
        if (cell == hero.pos) {
            GLog.i( Messages.get(Wand.class, "self_target") );
            return false;
        }
        hero.busy();
        hero.sprite.zap(cell);
        Ballistica bolt = new Ballistica(hero.pos, cell, Ballistica.MAGIC_BOLT);

        if (Actor.findChar( bolt.collisionPos ) == hero){
            GLog.i( Messages.get(Wand.class, "self_target") );
            return false;
        }
        
        Point c = Dungeon.level.cellToPoint(bolt.collisionPos);
        boolean[] fieldOfView = new boolean[Dungeon.level.length()];
        ShadowCaster.castShadow(c.x, c.y, Dungeon.level.width(), fieldOfView, Dungeon.level.solid, isEnhanced(hero) ? 3 : 1);

        MagicMissile.boltFromChar( hero.sprite.parent,
                MagicMissile.FIRE,
                hero.sprite,
                bolt.collisionPos,
                new Callback() {
                    @Override
                    public void call() {
                        for (int i = 0; i < Dungeon.level.length(); i++){
                            if (fieldOfView[i] && !Dungeon.level.solid[i]){
                                //does not directly harm allies
                                if (Actor.findChar(i) != null && Actor.findChar(i).alignment == Char.Alignment.ALLY){
                                    continue;
                                }

                                CellEmitter.get(i).burst(FlameParticle.FACTORY, 10);
                                if (Actor.findChar(i) != null){
                                    Char ch = Actor.findChar(i);
                                    Burning burning = Buff.affect(ch, Burning.class);
                                    burning.reignite(ch);
                                    int dmg = damageRoll(hero);
                                    ch.damage(dmg, burning);
                                }
                                if (Dungeon.level.flamable[i]){
                                    GameScene.add(Blob.seed(i, 4, Fire.class));
                                }

                            }
                        }
                        WandOfBlastWave.BlastWave.blast(bolt.collisionPos, isEnhanced(hero) ? 6 : 3);
                        Sample.INSTANCE.play(Assets.Sounds.BLAST);
                        Sample.INSTANCE.play(Assets.Sounds.BURNING);
                        hero.spendAndNext(1f);
                    }
                } );
        Sample.INSTANCE.play( Assets.Sounds.ZAP );

        return true;
    }

}
