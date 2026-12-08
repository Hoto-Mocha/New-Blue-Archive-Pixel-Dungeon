/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * Blue Archive Pixel Dungeon
 * Copyright (C) 2023-2026 Hoto-Mocha
 * Created By Claude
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

import com.watabou.noosa.Game;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Random;

/**
 * 10층 포탑의 미사일 발사대에서 로켓이 하늘로 쏘아져 올라가는 이펙트.
 * RocketStrikeParticle(떨어지는 로켓)을 거꾸로 한 모양으로, 처음엔 느리다가 점점 빨라지며 화면 위로 사라진다.
 */
public class RocketLaunchParticle extends PixelParticle {

    //delay초 뒤에 발사한다 (여러 발을 차례로 쏠 때 사용)
    public static Emitter.Factory factory(final float delay) {
        return new Emitter.Factory() {
            @Override
            public void emit(Emitter emitter, int index, float x, float y) {
                //0번은 로켓 본체, 나머지는 뒤따라오는 불꽃과 연기 꼬리
                ((RocketLaunchParticle)emitter.recycle( RocketLaunchParticle.class )).reset( x, y, index, delay );
            }

            @Override
            public boolean lightMode() {
                return true;
            }
        };
    }

    //상승 시간 (초)
    private static final float RISE_TIME = 0.45f;
    //올라가는 높이 (px)
    private static final float RISE_HEIGHT = 140f;

    public static final int TRAIL = 6;
    private static final float TRAIL_GAP = 0.025f;

    int index;
    float delay;

    public RocketLaunchParticle() {
        super();
        color(0xFFF0A0);
    }

    public void reset(float x, float y, int index, float delay) {
        revive();

        this.index = index;
        this.delay = delay + index * TRAIL_GAP;
        this.x = x;
        this.y = y;

        left = lifespan = RISE_TIME;

        //정지 상태에서 출발해 등가속도로 RISE_HEIGHT만큼 오른다. 바람에 조금 옆으로 흐른다
        float drift = Random.Float(-6f, 10f);
        speed.set( 0, 0 );
        acc.set( 2*drift/(RISE_TIME*RISE_TIME), -2*RISE_HEIGHT/(RISE_TIME*RISE_TIME) );
    }

    @Override
    public void update() {
        //꼬리 입자는 본체보다 조금 늦게 같은 자리에서 출발한다
        if (delay > 0){
            delay -= Game.elapsed;
            am = 0;
            return;
        }
        super.update();
        float progress = 1 - left/lifespan;
        if (index == 0) {
            //발사 순간 밝게 번쩍이고, 올라가며 작아지다 사라진다
            am = progress < 0.8f ? 1 : (1 - progress) * 5;
            size(5 - 3*progress);
            color(progress < 0.25f ? 0xFFF0A0 : 0xFF8A20);
        } else {
            float fade = 1f - index/(float)(TRAIL+1);
            am = fade * Math.max(0, 1f - progress*1.2f) * 1.4f;
            size((4 - 2*progress) * fade + 1);
            color(index <= 2 ? 0xFF6010 : 0xB0B0B0);
        }
    }
}
