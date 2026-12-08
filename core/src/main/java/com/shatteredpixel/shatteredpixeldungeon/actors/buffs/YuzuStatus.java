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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class YuzuStatus extends Buff {
    public static final int MAX_LEVEL = 20;

    public static final float CRIT_CHANCE_INCREMENT = 0.02f;
    public static final String CRIT_CHANCE = "critChance";
    private int critChanceCount = 0;

    public static final float CRIT_DMG_INCREMENT = 0.05f;
    public static final String CRIT_DMG = "critDmg";
    private int critDmgCount = 0;

    public static final float CREDIT_MULTI_INCREMENT = 0.1f;
    public static final String CREDIT_MULTI = "creditMulti";
    private int creditMultiCount = 0;

    public static final float DROP_MULTI_INCREMENT = 0.1f;
    public static final String DROP_MULTI = "dropMulti";
    private int dropMultiCount = 0;

    public static final float SEARCH_CHANCE_INCREMENT = 0.02f;
    public static final String SEARCH_CHANCE = "searchChance";
    private int searchChanceCount = 0;

    {
        revivePersists = true;
    }

    //크리티컬 확률 관련
    public float baseChance(Hero hero) {
        if (hero.buff(CertainCritBuff.class) != null) return 1;
        float chance = 0.05f+(0.01f*hero.lvl);
        if (hero.buff(SerialCritBuff.class) != null) chance += 0.1f*hero.pointsInTalent(Talent.YUZU_T2_4);
        return chance;
    }

    public float chance(Hero hero) {
        return baseChance(hero) + CRIT_CHANCE_INCREMENT * critChanceCount;
    }

    public boolean isCritical(Hero hero) {
        return Random.Float() < chance(hero);
    }

    //크리티컬 피해 관련
    public float baseCritDmgMulti(Hero hero) {
        float multi = 1.2f;
        if (hero.buff(PayToWinBuff.class) != null) {
            multi += 0.2f;
        }
        return multi;
    }

    private float critDmgMulti(Hero hero) {
        float multi = baseCritDmgMulti(hero);
        multi += CRIT_DMG_INCREMENT * critDmgCount;
        return multi;
    }

    private int critDmgBonus(Hero hero) {
        int bonus = 0;

        if (hero.hasTalent(Talent.YUZU_T1_3)) bonus += 1+2*hero.pointsInTalent(Talent.YUZU_T1_3);
        return bonus;
    }

    public float criticalDamage(Hero hero, Char enemy, float dmg) {
        if (isCritical(hero)) {
            dmg *= critDmgMulti(hero);
            dmg += critDmgBonus(hero);
            Buff.affect(hero, CriticalTracker.class);
            onCritical(hero, enemy);
        }
        if (hero.buff(SerialCritBuff.class) != null) hero.buff(SerialCritBuff.class).detach();

        return dmg;
    }

    //크리티컬 발동 시
    public void onCritical(Hero hero, Char enemy) {
        if (hero.buff(CertainCritBuff.class) != null) {
            hero.buff(CertainCritBuff.class).countDown(1);
        }
        if (hero.buff(PayToWinBuff.class) != null) {
            hero.buff(PayToWinBuff.class).detach();
        }
        if (hero.hasTalent(Talent.YUZU_T2_4)) {
            Buff.affect(hero, SerialCritBuff.class);
        }
        if (hero.hasTalent(Talent.YUZU_T3_2) && Random.Float() < hero.pointsInTalent(Talent.YUZU_T3_2)/3f) {
            //need to delay this to prevent consuming the buff from self attack with explosion at the attacking turn
            new FlavourBuff() {
                {
                    actPriority = VFX_PRIO;
                }

                public boolean act() {
                    Buff.affect(hero, UZQMode.class).set(1);
                    return super.act();
                }
            }.attachTo(hero);
        }
        if (hero.subClass == HeroSubClass.GAME_START) {
            Item i = new Gold().random();
            Dungeon.level.drop(i.quantity(i.quantity()/2), enemy.pos);
        }
    }

    //크레딧 획득량 관련
    public float creditMulti(Hero hero) {
        return 1f + CREDIT_MULTI_INCREMENT * creditMultiCount;
    }

    //드랍률 증가량 관련
    public float dropMulti(Hero hero) {
        return 1f + DROP_MULTI_INCREMENT * dropMultiCount;
    }

    //탐색 확률 증가량 관련
    public float searchChanceBonus() {
        return SEARCH_CHANCE_INCREMENT * searchChanceCount;
    }

    public int getCritChanceCount() {
        return critChanceCount;
    }

    public int getCritDmgCount() {
        return critDmgCount;
    }

    public int getCreditMultiCount() {
        return creditMultiCount;
    }

    public int getDropMultiCount() {
        return dropMultiCount;
    }

    public int getSearchChanceCount() {
        return searchChanceCount;
    }

    //스테이터스 구매
    public void buyStat(String key) {
        switch (key) {
            case CRIT_CHANCE:
                critChanceCount++;
                return;
            case CRIT_DMG:
                critDmgCount++;
                return;
            case CREDIT_MULTI:
                creditMultiCount++;
                return;
            case DROP_MULTI:
                dropMultiCount++;
                return;
            case SEARCH_CHANCE:
                searchChanceCount++;
                return;
            default:
                return;
        }
    }

    private static final String CRIT_CHANCE_COUNT = "critChanceCount";
    private static final String CRIT_DMG_COUNT = "critDmgCount";
    private static final String CREDIT_MULTI_COUNT = "creditMultiCount";
    private static final String DROP_MULTI_COUNT = "dropMultiCount";
    private static final String SEARCH_CHANCE_COUNT = "searchChanceCount";

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(CRIT_CHANCE_COUNT, critChanceCount);
        bundle.put(CRIT_DMG_COUNT, critDmgCount);
        bundle.put(CREDIT_MULTI_COUNT, creditMultiCount);
        bundle.put(DROP_MULTI_COUNT, dropMultiCount);
        bundle.put(SEARCH_CHANCE_COUNT, searchChanceCount);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        critChanceCount = bundle.getInt(CRIT_CHANCE_COUNT);
        critDmgCount = bundle.getInt(CRIT_DMG_COUNT);
        creditMultiCount = bundle.getInt(CREDIT_MULTI_COUNT);
        dropMultiCount = bundle.getInt(DROP_MULTI_COUNT);
        searchChanceCount = bundle.getInt(SEARCH_CHANCE_COUNT);
    }

    public static class CriticalTracker extends Buff {}

    public static float yuzuBaseCritChance(Hero hero) {
        if (hero.buff(YuzuStatus.class) == null) return 0f;
        else return hero.buff(YuzuStatus.class).baseChance(hero);
    }

    public static float yuzuCritChance(Hero hero) {
        if (hero.buff(YuzuStatus.class) == null) return 0f;
        else return hero.buff(YuzuStatus.class).chance(hero);
    }

    public static float yuzuBaseCritDmgMulti(Hero hero) {
        if (hero.buff(YuzuStatus.class) == null) return 1f;
        else return hero.buff(YuzuStatus.class).baseCritDmgMulti(hero);
    }

    public static float yuzuCritDmgMulti(Hero hero) {
        if (hero.buff(YuzuStatus.class) == null) return 1f;
        else return hero.buff(YuzuStatus.class).critDmgMulti(hero);
    }

    public static float yuzuCreditMulti(Hero hero) {
        if (hero.buff(YuzuStatus.class) == null) return 1f;
        else return hero.buff(YuzuStatus.class).creditMulti(hero);
    }

    public static float yuzuDropMulti(Hero hero) {
        if (hero.buff(YuzuStatus.class) == null) return 1f;
        else return hero.buff(YuzuStatus.class).dropMulti(hero);
    }

    public static float yuzuSearchChanceBonus(Hero hero) {
        if (hero.buff(YuzuStatus.class) == null) return 0f;
        else return hero.buff(YuzuStatus.class).searchChanceBonus();
    }

    public static int yuzuStatusCount(Hero hero, String key) {
        YuzuStatus b = hero.buff(YuzuStatus.class);
        if (b == null) return 0;
        switch (key) {
            case CRIT_CHANCE:
                return b.getCritChanceCount();
            case CRIT_DMG:
                return b.getCritDmgCount();
            case CREDIT_MULTI:
                return b.getCreditMultiCount();
            case DROP_MULTI:
                return b.getDropMultiCount();
            case SEARCH_CHANCE:
                return b.getSearchChanceCount();
            default:
                return 0;
        }
    }

    public static class CertainCritBuff extends CounterBuff {
        private final int MAX_COUNT = 5;

        @Override
        public int icon() {
            return BuffIndicator.WEAPON;
        }

        @Override
        public void tintIcon(Image icon) {
            icon.hardlight(0xE2A865);
        }

        @Override
        public float iconFadePercent() {
            return Math.max(0, (MAX_COUNT - count()) / MAX_COUNT);
        }

        @Override
        public void countDown(float inc) {
            super.countDown(inc);
            if (count() <= 0) {
                detach();
            }
        }

        @Override
        public void countUp(float inc) {
            super.countUp(inc);
            while (count() > MAX_COUNT) {
                countDown(1);
            }
        }

        @Override
        public String desc() {
            return Messages.get(this, "desc", Messages.decimalFormat("#", count()));
        }
    }

    public static class PayToWinBuff extends Buff {}

    public static class SerialCritBuff extends Buff {}

    public static class UZQMode extends CounterBuff {
        float maxCount = 1;

        @Override
        public int icon() {
            return BuffIndicator.HASTE;
        }

        @Override
        public void tintIcon(Image icon) {
            icon.hardlight(0x00AAFF);
        }

        @Override
        public String iconTextDisplay() {
            return Messages.decimalFormat("#", count());
        }

        @Override
        public float iconFadePercent() {
            return Math.max(0, (maxCount - count()) / maxCount);
        }

        @Override
        public void countUp(float inc) {
            super.countUp(inc);
            if (count() > maxCount) maxCount = count();
        }

        @Override
        public void countDown(float inc) {
            super.countDown(inc);
            if (count() <= 0) detach();
        }

        public void set(int amount) {
            float inc = Math.max(0, amount - count());
            countUp(inc);
        }

        @Override
        public String desc() {
            return Messages.get(this, "desc", Messages.decimalFormat("#", count()));
        }

        private static final String MAX_COUNT = "maxCount";

        @Override
        public void storeInBundle(Bundle bundle) {
            super.storeInBundle(bundle);
            bundle.put(MAX_COUNT, maxCount);
        }

        @Override
        public void restoreFromBundle(Bundle bundle) {
            super.restoreFromBundle(bundle);
            maxCount = bundle.getFloat(MAX_COUNT);
        }
    }

}
