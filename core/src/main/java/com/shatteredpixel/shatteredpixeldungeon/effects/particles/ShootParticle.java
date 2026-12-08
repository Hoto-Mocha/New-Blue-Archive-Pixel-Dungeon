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

package com.shatteredpixel.shatteredpixeldungeon.effects.particles;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.Gun;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.SR.SR;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Callback;

public class ShootParticle extends SnipeParticle {
    public static Emitter.Factory factory(Char target, int tier, int lvl, Callback callback) {
        return new Emitter.Factory() {
            @Override
            public void emit(Emitter emitter, int index, float x, float y) {
                if (target == null) return; //타겟이 없으면 아무것도 하지 않음
                ((ShootParticle)emitter.recycle( ShootParticle.class )).reset( x, y, target, tier, lvl, callback );
            }
        };
    }

    public static Emitter.Factory factory(Char target, Gun.Bullet bullet, Callback callback) {
        return new Emitter.Factory() {
            @Override
            public void emit(Emitter emitter, int index, float x, float y) {
                ((ShootParticle)emitter.recycle( ShootParticle.class )).reset( x, y, target, bullet, callback );
            }
        };
    }

    public ShootParticle() {
        super();
        color(0x000000);
        am = 0;
    }

    boolean shoot; //총 발사 여부
    Char target = null;
    int tier = -1;
    int lvl = -1;
    Gun.Bullet bullet = null;
    Callback callback;
    //총 발사 후 쉬는 구간 이후 마지막 구간 사이는 아무것도 하지 않음

    public void reset( float x, float y, Char target, int tier, int lvl, Callback callback) {
        reset(x, y);

        size(2f);

        shoot = false;

        this.target = target;
        this.tier = tier;
        this.lvl = lvl;
        this.callback = callback;
    }

    public void reset(float x, float y, Char target, Gun.Bullet bullet, Callback callback) {
        reset(x, y);

        size(2f);

        shoot = false;

        this.target = target;
        this.bullet = bullet;
        this.callback = callback;
    }

    @Override
    public void update() {
        super.update();

        if (!shoot && left <= lifespan- FIRST - MIDDLE_REST) { //left가 총 발사 타이밍과 완벽하게 일치하지 않아서 범위로 지정
            Gun.Bullet attackingBullet;
            if (bullet != null) {
                attackingBullet = bullet;
            } else {
                Gun gun = Gun.getGun(SR.class, this.tier, this.lvl);
                attackingBullet = gun.knockBullet();
                if (Dungeon.hero.hasTalent(Talent.MIYAKO_EX1_2)) {
                    attackingBullet.setAccMulti(1f+(2f*Dungeon.hero.pointsInTalent(Talent.MIYAKO_EX1_2)-1f));
                }
            }

            attackingBullet.throwSound();
            attackingBullet.shoot(this.target.pos, true);
            CellEmitter.center(this.target.pos).burst(BlastParticle.FACTORY, 4);
            shoot = true;
        }

        if (left <= 0) {
            this.callback.call();
        }
    }
}
