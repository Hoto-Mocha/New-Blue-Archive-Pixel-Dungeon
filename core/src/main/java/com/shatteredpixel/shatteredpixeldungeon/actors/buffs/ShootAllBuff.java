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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.Gun;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

public class ShootAllBuff extends Buff implements ActionIndicator.Action {
    {
        revivePersists = true;
    }

    private boolean shootAll = false;

    public static String SHOOT_ALL = "shootAll";

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(SHOOT_ALL, shootAll);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        shootAll = bundle.getBoolean(SHOOT_ALL);
    }

    @Override
    public boolean attachTo(Char target) {
        ActionIndicator.setAction(this);
        return super.attachTo(target);
    }

    @Override
    public void detach() { //이것은 일반적으로 작동하지 않음
        ActionIndicator.clearAction();
        super.detach();
    }

    @Override
    public String actionName() {
        if (shootAll) {
            return Messages.get(this, "action_name_off");
        } else {
            return Messages.get(this, "action_name_on");
        }
    }

    @Override
    public int actionIcon() {
        return HeroIcon.SHOOT_ALL_ACTION;
    }

    @Override
    public int indicatorColor() {
        if (shootAll) {
            return 0xCBB994;
        } else {
            return 0x665D4A;
        }
    }

    @Override
    public void doAction() {
        Hero hero = Dungeon.hero;
        hero.busy();
        shootAll = !shootAll;
        hero.sprite.operate(hero.pos, new Callback() {
            @Override
            public void call() {
                hero.next();
            }
        });
        Sample.INSTANCE.play(Assets.Sounds.UNLOCK);
        ActionIndicator.refresh();
    }

    public boolean shootAll() {
        return shootAll;
    }

    public static class OverHeat extends Buff {

        {
            type = buffType.NEGATIVE;
        }

        private int duration = 1;
        private int maxDuration = 0;

        @Override
        public int icon() {
            return BuffIndicator.TIME;
        }

        public void add(int duration) {
            this.duration += duration;
            this.maxDuration += duration;
        }

        public void hit() {
            duration--;
            if (duration <= 0) {
                detach();
            }
        }

        public int duration() {
            return duration;
        }

        @Override
        public boolean act() {
            duration--;
            if (duration <= 0) {
                detach();
            }
            spend(TICK);
            return true;
        }

        public static String DURATION = "duration";
        public static String MAX_DURATION = "max_duration";

        @Override
        public void storeInBundle(Bundle bundle) {
            super.storeInBundle(bundle);
            bundle.put(DURATION, duration);
            bundle.put(MAX_DURATION, maxDuration);
        }

        @Override
        public void restoreFromBundle(Bundle bundle) {
            super.restoreFromBundle(bundle);
            duration = bundle.getInt(DURATION);
            maxDuration = bundle.getInt(MAX_DURATION);
        }

        @Override
        public float iconFadePercent() {
            return Math.max(0, (maxDuration - duration) / (float)maxDuration);
        }

        @Override
        public String iconTextDisplay() {
            return String.valueOf(this.duration);
        }

        @Override
        public String desc() {
            return Messages.get(this, "desc", duration);
        }
    }
}
