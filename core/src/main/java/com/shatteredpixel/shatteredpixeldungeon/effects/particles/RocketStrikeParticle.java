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

import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;

/**
 * 10층 포탑의 로켓 폭격이 하늘에서 떨어지는 이펙트. AirSupportParticle을 참고했다.
 * 위쪽 높은 곳에서 거의 수직으로 떨어지며, 떨어질수록 빨라지고 커진다.
 * 땅에 닿으면 callback을 호출한다 (폭발 이펙트는 callback에서 처리).
 */
public class RocketStrikeParticle extends PixelParticle {

    public static Emitter.Factory factory(Callback callback) {
        return new Emitter.Factory() {
            @Override
            public void emit(Emitter emitter, int index, float x, float y) {
                //0번은 로켓 본체, 나머지는 뒤따라오는 불꽃 꼬리
                ((RocketStrikeParticle)emitter.recycle( RocketStrikeParticle.class )).reset( x, y, index == 0 ? callback : null, index );
            }

            @Override
            public boolean lightMode() {
                return true;
            }
        };
    }

    public RocketStrikeParticle() {
        super();
        color(0xFF8A20);
    }

    //낙하 시간 = 1/SPEED_MULTI 초
    protected static final float SPEED_MULTI = 3f;

    //꼬리 입자 수 (본체 포함 burst 개수 = TRAIL+1)
    public static final int TRAIL = 6;
    private static final float TRAIL_GAP = 0.02f;

    boolean landed;
    Callback callback = null;
    int index;
    float delay;

    public void reset(float x, float y, Callback callback, int index) {
        revive();

        this.index = index;
        this.delay = index * TRAIL_GAP;

        PointF endPoint = new PointF(x, y);
        PointF startPoint = new PointF(x-16, y-120);
        PointF delta = new PointF(endPoint.x - startPoint.x, endPoint.y - startPoint.y);
        this.x = startPoint.x;
        this.y = startPoint.y;

        this.landed = false;
        this.callback = callback;

        left = lifespan = 1/SPEED_MULTI;

        //등가속도 운동: 처음 속도 v0, 가속도 a로 lifespan 동안 delta만큼 이동하고
        //끝 속도가 처음 속도의 3배가 되도록 한다 (v0 = delta/(2T), a = delta/T^2)
        speed.set( delta.x/2f*SPEED_MULTI, delta.y/2f*SPEED_MULTI );
        acc.set( delta.x*SPEED_MULTI*SPEED_MULTI, delta.y*SPEED_MULTI*SPEED_MULTI );
    }

    @Override
    public void update() {
        //꼬리 입자는 본체보다 조금 늦게 같은 경로를 따라온다
        if (delay > 0){
            delay -= com.watabou.noosa.Game.elapsed;
            am = 0;
            return;
        }
        super.update();
        float progress = 1 - left/lifespan;
        if (index == 0) {
            am = Math.min(1, progress*5); //처음 1/5 동안 서서히 나타난다
            size(3 + 5*progress); //3에서 8까지 커진다
            //떨어질수록 붉은 주황색에서 밝은 노란색으로
            color(progress < 0.7f ? 0xFF8A20 : 0xFFF0A0);
        } else {
            float fade = 1f - index/(float)(TRAIL+1);
            //꼬리는 땅에 닿기 전에 사라진다
            am = Math.min(1, progress*5) * fade * Math.max(0, 1f - progress*1.1f) * 1.6f;
            size((2 + 4*progress) * fade + 1);
            color(index <= 2 ? 0xFF6010 : 0xB0B0B0);
        }

        if (!landed && left <= 0) {
            landed = true;
            if (callback != null) callback.call();
        }
    }
}
