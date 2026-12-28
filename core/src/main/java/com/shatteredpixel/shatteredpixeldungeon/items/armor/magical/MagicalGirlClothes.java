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

package com.shatteredpixel.shatteredpixeldungeon.items.armor.magical;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class MagicalGirlClothes extends MagicalArmor {

    {
        image = ItemSpriteSheet.MAGICAL_ARIS;
    }

    public MagicalGirlClothes() {
        super(4);
    }

    @Override
    public int image() {
        if (Dungeon.hero == null) {
            return super.image();
        }

        return imageFor(Dungeon.hero.heroClass);
    }

    //학생별 의상 외형
    public static int imageFor(HeroClass heroClass) {
        switch (heroClass) {
            case ARIS: default:
                return ItemSpriteSheet.MAGICAL_ARIS;
            case NONOMI:
                return ItemSpriteSheet.MAGICAL_NONOMI;
            case MIYAKO:
                return ItemSpriteSheet.MAGICAL_MIYAKO;
            case HOSHINO:
                return ItemSpriteSheet.MAGICAL_HOSHINO;
            case SHIROKO:
                return ItemSpriteSheet.MAGICAL_SHIROKO;
            case NOA:
                return ItemSpriteSheet.MAGICAL_NOA;
            case MIYU:
                return ItemSpriteSheet.MAGICAL_MIYU;
            case YUZU:
                return ItemSpriteSheet.MAGICAL_YUZU;
            case IZUNA:
                return ItemSpriteSheet.MAGICAL_IZUNA;
            case MIKA:
                return ItemSpriteSheet.MAGICAL_MIKA;
            case MARI:
                return ItemSpriteSheet.MAGICAL_MARI;
            case KURUMI:
                return ItemSpriteSheet.MAGICAL_KURUMI;
        }
    }
}
