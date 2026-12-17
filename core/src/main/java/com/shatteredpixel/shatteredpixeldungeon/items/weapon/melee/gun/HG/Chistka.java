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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.HG;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ArmoredStatue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Brute;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Corrupting;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.Gun;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.SpecialGun;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

public class Chistka extends HG implements SpecialGun {

    {
        image = ItemSpriteSheet.CHISTKA;
        tier = 3;
    }

    public float purgeChance(int lvl) {
        return Math.min(1, (2f+lvl)/100f);
    }

    public boolean purge(Hero hero, int cell) {
        Char ch = Actor.findChar(cell);
        if (!Dungeon.level.heroFOV[cell]) return false;
        if (Random.Float() >= purgeChance(buffedLvl())) return false;
        if (ch == null) return false;
        if (ch instanceof NPC) return false;
        if (ch.alignment != Char.Alignment.ENEMY) return false;
        if (Char.hasProp(ch, Char.Property.MINIBOSS) || Char.hasProp(ch, Char.Property.BOSS)) {
            return false;
        }

        hero.sprite.showStatus(CharSprite.WARNING, Messages.get(this, "purge"));
        hero.sprite.zap(cell);
        hero.spendAndNext(knockBullet().delayFactor(hero));

        if (ch instanceof Mob){
            ((Mob) ch).EXP = 0;
            ((Mob) ch).rollToDropLoot();
        }
        dropStatueGear(ch);
        if (Dungeon.level.heroFOV[ch.pos]) {
            CellEmitter.get( ch.pos ).burst( Speck.factory( Speck.WOOL ), 6 );
            Sample.INSTANCE.play( Assets.Sounds.PUFF );
        }
        ch.HP = 0;
        if (ch.isAlive()) {
            if (ch.buff(Brute.BruteRage.class) != null){
                ch.buff(Brute.BruteRage.class).detach();
            }
        }
        ch.destroy();

        ch.sprite.killAndErase();
        Dungeon.level.mobs.remove(ch);

        hero.checkVisibleMobs();
        AttackIndicator.updateState();

        return true;
    }

    //움직이는 석상은 die()를 거치지 않으므로, 일반 처치와 동일하게 장비를 직접 떨어뜨린다
    private static void dropStatueGear(Char ch) {
        if (!(ch instanceof Statue)) return;
        if (ch.buff(Corrupting.CorruptingTracker.class) != null) return;

        if (ch instanceof ArmoredStatue && ((ArmoredStatue) ch).armor != null) {
            Armor armor = ((ArmoredStatue) ch).armor;
            armor.identify(false);
            Dungeon.level.drop(armor, ch.pos).sprite.drop();
        }
        Weapon weapon = ((Statue) ch).weapon;
        if (weapon != null) {
            weapon.identify(false);
            Dungeon.level.drop(weapon, ch.pos).sprite.drop();
        }
    }

    @Override
    public Bullet knockBullet() {
        return new ChistkaBullet();
    }

    public class ChistkaBullet extends Bullet {
        @Override
        public void cast(Hero user, int dst) {
            if (purge(user, dst)) return;
            super.cast(user, dst);
        }
    }

    public static class Recipe extends BaseRecipe {

        @Override
        public Class<? extends Gun> ingredients() {
            return HG.class;
        }

        @Override
        public Class<? extends Gun> result() {
            return Chistka.class;
        }
    }
}
