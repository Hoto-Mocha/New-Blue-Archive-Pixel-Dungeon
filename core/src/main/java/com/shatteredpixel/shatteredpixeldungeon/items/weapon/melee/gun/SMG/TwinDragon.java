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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.SMG;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.Gun;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.SpecialGun;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.tweeners.Tweener;

public class TwinDragon extends SMG implements SpecialGun {
    {
        image = ItemSpriteSheet.TWIN_DRAGON;
        tier = 4;
        shotPerShoot = 6;
        shootingAccuracy = 0.5f;
    }


    @Override
    public int baseBulletMax(int lvl) {
        return 2 * (tier()) +
                Math.round(0.5f * lvl * (tier()-1)); //3티어 성능
    }

    @Override
    public Bullet knockBullet() {
        return new TwinDragonBullet();
    }

    public class TwinDragonBullet extends SMGBullet {
        @Override
        public void throwSound() {
            for (int i = 0; i < 3; i++) {
                Dungeon.hero.sprite.parent.add(new Tweener(Dungeon.hero.sprite.parent, 0.075f*i) {
                    @Override
                    protected void updateValues(float progress) {}

                    @Override
                    protected void onComplete() {
                        Sample.INSTANCE.play( Assets.Sounds.HIT_CRUSH, 0.7f, 0.5f );
                    }
                });
            }
        }
    }

    public static class Recipe extends BaseRecipe {

        @Override
        public Class<? extends Gun> ingredients() {
            return SMG.class;
        }

        @Override
        public Class<? extends Gun> result() {
            return TwinDragon.class;
        }
    }
}
