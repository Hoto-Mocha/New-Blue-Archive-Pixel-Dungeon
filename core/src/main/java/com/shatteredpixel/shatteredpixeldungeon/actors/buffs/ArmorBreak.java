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

package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

public class ArmorBreak extends Buff {
    {
        type = buffType.NEGATIVE;
        announced = true;
    }

    int drDown = 0;
    float time = 6f;
    public static final float DURATION = 6f;

    @Override
    public boolean act() {
        time -= TICK;

        if (time <= 0) {
            detach();
        }

        return true;
    }

    public void set(int dr) {
        drDown = dr;
    }

    public int getDrDown() {
        return drDown;
    }

    private static final String DR_DOWN = "drDown";
    private static final String TIME = "time";

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(DR_DOWN, drDown);
        bundle.put(TIME, time);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        drDown = bundle.getInt(DR_DOWN);
        time = bundle.getFloat(TIME);
    }

    @Override
    public int icon() {
        return BuffIndicator.VULNERABLE;
    }

    @Override
    public void tintIcon(Image icon) {
        icon.hardlight(0x007EFF);
    }

    @Override
    public float iconFadePercent() {
        return (DURATION - time) / DURATION;
    }

    @Override
    public String desc() {
        return Messages.get(this, "desc", drDown, Messages.format("#.##", time));
    }

}
