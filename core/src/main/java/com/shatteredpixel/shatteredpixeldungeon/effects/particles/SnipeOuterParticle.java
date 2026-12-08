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

import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.PointF;

import java.util.ArrayList;

public class SnipeOuterParticle extends SnipeParticle {
    private static final ArrayList<PointF> POINTS = new ArrayList<>();
    static {
        POINTS.add( new PointF( 0, 0 ) );

        float radius = 11f;
        for (int angleDeg = 0; angleDeg < 360; angleDeg += 3) {
            float angleRad = (float) Math.toRadians(angleDeg); // 도 → 라디안
            float x = radius * (float) Math.cos(angleRad);
            float y = radius * (float) Math.sin(angleRad);
            POINTS.add( new PointF( x, y ) );
        }
    }

    public static Emitter.Factory factory() {
        return new Emitter.Factory() {
            @Override
            public void emit(Emitter emitter, int index, float x, float y) {
                for (PointF p : POINTS) {
                    ((SnipeOuterParticle)emitter.recycle( SnipeOuterParticle.class )).reset( x + p.x, y + p.y );
                }
            }
        };
    }

    public SnipeOuterParticle() {
        super();
        color(0xCCCCCC);
        am = 0;
    }
}
