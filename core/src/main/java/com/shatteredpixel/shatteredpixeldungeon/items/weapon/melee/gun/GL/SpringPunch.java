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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.GL;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.Gun;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.SpecialGun;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.PathFinder;

public class SpringPunch extends GL implements SpecialGun {

    {
        image = ItemSpriteSheet.SPRING_PUNCH;
        tier = 3;
        selfHarm = false;
    }

    @Override
    public int baseBulletMax(int lvl) {
        return 4 * (tier()) +
                lvl * (tier());
    }

    @Override
    public Bullet knockBullet(){
        return new SpringPunchBullet();
    }

    public class SpringPunchBullet extends GLBullet {
        @Override
        public int proc(Char attacker, Char defender, int damage) {
            float dmg = damage;
            if (defender.buff(Paralysis.class) != null) {
                dmg *= 1.5f;
            }
            return super.proc(attacker, defender, (int)Math.floor(dmg));
        }

        @Override
        public void shoot(int cell, boolean useRound) {
            super.shoot(cell, useRound);

            WandOfBlastWave.BlastWave.blast(cell);
            boolean throwChar = false;
            for (int i : PathFinder.NEIGHBOURS9) {
                if (Actor.findChar(cell+i) != null) {
                    throwChar = true;
                    break;
                }
            }
            if (curUser.STR() < this.STRReq()) {
                throwChar = false;
            }
            if (throwChar) {
                //타격 지점 중앙에 대한 날려 보내기 코드
                Ballistica bulletPath = new Ballistica(curUser.pos, cell, Ballistica.STOP_TARGET);
                Char ch = Actor.findChar(cell);
                Ballistica trajectory;
                int strength;
                if (ch != null) {
                    if ((ch.isAlive() || ch.flying || !Dungeon.level.pit[ch.pos])
                            && bulletPath.path.size() > bulletPath.dist+1 && ch.pos == bulletPath.collisionPos) {
                        strength = buffedLvl() + 3;
                        trajectory = new Ballistica(ch.pos, bulletPath.path.get(bulletPath.dist + 1), Ballistica.MAGIC_BOLT);
                        WandOfBlastWave.throwChar(ch, trajectory, strength, false, ch.alignment == Char.Alignment.ENEMY, this);
                    }
                }

                //타격 지점 주변에 대한 날려 보내기 코드
                for (int i : PathFinder.NEIGHBOURS8) {
                    int c = cell+i;
                    ch = Actor.findChar(c);
                    if (ch != null) {
                        if ((ch.isAlive() || ch.flying || !Dungeon.level.pit[ch.pos]) && ch.pos == bulletPath.collisionPos + i) {
                            strength = Math.round(1.5f + buffedLvl() / 2f);
                            trajectory = new Ballistica(ch.pos, ch.pos + i, Ballistica.MAGIC_BOLT);
                            WandOfBlastWave.throwChar(ch, trajectory, strength, false, ch.alignment == Char.Alignment.ENEMY, this);
                        }
                    }
                }
            }
        }
    }

    public static class Recipe extends BaseRecipe {

        @Override
        public Class<? extends Gun> ingredients() {
            return GL.class;
        }

        @Override
        public Class<? extends Gun> result() {
            return SpringPunch.class;
        }
    }
}
