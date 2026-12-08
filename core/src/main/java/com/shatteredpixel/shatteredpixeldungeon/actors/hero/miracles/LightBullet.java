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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero.miracles;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CrossNecklace;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.Gun;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class LightBullet extends TargetedMariMiracle {

    public static final LightBullet INSTANCE = new LightBullet();

    @Override
    public int icon() {
        return HeroIcon.LIGHT_BULLET;
    }

    @Override
    public float chargeUse(Hero hero) {
        if (hero.subClass == HeroSubClass.DEVOUT_PRAYER
                && hero.buff(LightBulletPrayerCooldown.class) == null){
            return 0;
        } else {
            return 2;
        }
    }

    public String desc(){
        String desc = Messages.get(this, "desc");
        if (Dungeon.hero.subClass == HeroSubClass.DEVOUT_PRAYER){
            desc += "\n\n" + Messages.get(this, "desc_prayer");
        }
        return desc + "\n\n" + Messages.get(this, "charge_cost", (int)chargeUse(Dungeon.hero));
    }

    @Override
    protected void onTargetSelected(CrossNecklace cross, Hero hero, Integer target) {
        if (target == null){
            return;
        }

        Ballistica aim = new Ballistica(hero.pos, target, targetingFlags());

        if (Actor.findChar( aim.collisionPos ) == hero){
            GLog.i( Messages.get(Wand.class, "self_target") );
            return;
        }

        if (Actor.findChar(aim.collisionPos) != null) {
            QuickSlotButton.target(Actor.findChar(aim.collisionPos));
        } else {
            QuickSlotButton.target(Actor.findChar(target));
        }

        hero.busy();
        Sample.INSTANCE.play( Assets.Sounds.ZAP );
        hero.sprite.zap(target);
        LightBulletItem lightBulletItem = new LightBulletItem(cross, hero);
        lightBulletItem.cast(hero, target);
    }

    @Override
    public void onMiracleCast(CrossNecklace cross, Hero hero) {
        super.onMiracleCast(cross, hero);

        Gun gun = getEquippedGun(hero);
        if (gun != null) {
            Buff.affect(hero, LightMagazine.class).stack(getEquippedGun(hero), 1);
            gun.manualReload();
        }
    }

    public class LightBulletItem extends Item {
        {
            image = ItemSpriteSheet.LIGHT_BULLET;
        }

        CrossNecklace cross;
        Hero hero;

        public LightBulletItem(CrossNecklace cross, Hero hero) {
            this.cross = cross;
            this.hero = hero;
        }

        @Override
        protected void onThrow(int cell) {
            Char ch = Actor.findChar( cell );
            if (ch != null) {
                ch.damage(Hero.heroDamageIntRange(2, 8), new LightBullet());
                Sample.INSTANCE.play(Assets.Sounds.HIT_MAGIC, 1, Random.Float(0.87f, 1.15f));
                ch.sprite.burst(0xFFFFFF44, 3);
            } else {
                Dungeon.level.pressCell(cell);
            }

            onMiracleCast(cross, hero);
            Splash.at(cell, 0xFFFFFF44, 3);
            if (hero.subClass == HeroSubClass.DEVOUT_PRAYER && hero.buff(LightBulletPrayerCooldown.class) == null) {
                Buff.prolong(hero, LightBulletPrayerCooldown.class, 50f);
                ActionIndicator.refresh();
            }
        }

        @Override
        public void throwSound() {
            Sample.INSTANCE.play(Assets.Sounds.ZAP);
        }

        @Override
        public Emitter emitter() {
            Emitter emitter = new Emitter();
            emitter.pos( 5, 5, 0, 0);
            emitter.fillTarget = false;
            emitter.pour(MagicMissile.WhiteParticle.YELLOW, 0.01f);
            return emitter;
        }
    }

    public static class LightBulletPrayerCooldown extends FlavourBuff {

        @Override
        public int icon() {
            return BuffIndicator.LIGHT_BULLET;
        }

        @Override
        public void tintIcon(Image icon) {
            icon.brightness(0.5f);
        }

        public float iconFadePercent() { return Math.max(0, visualcooldown() / 50); }

        @Override
        public void detach() {
            super.detach();
            ActionIndicator.refresh();
        }
    }

    public static class LightMagazine extends Buff {

        private Gun gun;
        private int bullets;

        @Override
        public int icon() {
            return BuffIndicator.LIGHT_BULLET;
        }

        @Override
        public String desc() {
            String desc = Messages.get(this, "desc", bullets);
            if (Dungeon.hero.buff(Flash.FlashBuff.class) != null) {
                desc += "\n\n" + Messages.get(Flash.FlashBuff.class, "desc");
            }
            if (Dungeon.hero.buff(BlessOfLight.BlessOfLightBuff.class) != null) {
                desc += "\n\n" + Messages.get(BlessOfLight.BlessOfLightBuff.class, "desc");
            }
            if (Dungeon.hero.buff(PunishmentBullet.PunishmentBulletBuff.class) != null) {
                desc += "\n\n" + Messages.get(PunishmentBullet.PunishmentBulletBuff.class, "desc");
            }
            return desc;
        }

        public void set(Gun gun, int bullets) {
            this.gun = gun;
            if (bullets > this.bullets) {
                this.bullets = bullets;
            }
        }

        public void stack(Gun gun, int bullets) {
            this.gun = gun;
            this.bullets += bullets;
            this.bullets = Math.min(gun.maxRound(), this.bullets);
        }

        @Override
        public boolean act() {
            if (this.gun == null) detach();
            if (Dungeon.hero != null && Dungeon.hero.belongings.weapon != this.gun) {
                detach();
            }
            spend(TICK);
            return super.act();
        }

        @Override
        public void detach() {
            if (target.buff(Flash.FlashBuff.class) != null) {
                target.buff(Flash.FlashBuff.class).detach();
            }
            if (target.buff(BlessOfLight.BlessOfLightBuff.class) != null) {
                target.buff(BlessOfLight.BlessOfLightBuff.class).detach();
            }
            if (target.buff(PunishmentBullet.PunishmentBulletBuff.class) != null) {
                target.buff(PunishmentBullet.PunishmentBulletBuff.class).detach();
            }
            super.detach();
        }

        public void onShoot(Hero hero) {
            bullets--;
            if (bullets <= 0) {
                detach();
            }
        }

        public int bullets() {
            return bullets;
        }

        @Override
        public float iconFadePercent() {
            return Math.max(0, (gun.maxRound()-bullets)/(float)gun.maxRound());
        }

        @Override
        public String iconTextDisplay() {
            return Integer.toString(bullets);
        }

        public int proc(Hero attacker, Char defender, int damage) {
            if (attacker.hasTalent(Talent.MARI_T1_3)) {
                damage += 1+2*attacker.pointsInTalent(Talent.MARI_T1_3);
            }
            if (attacker.buff(Flash.FlashBuff.class) != null) {
                attacker.buff(Flash.FlashBuff.class).proc(attacker, defender);
            }
            if (attacker.buff(BlessOfLight.BlessOfLightBuff.class) != null) {
                attacker.buff(BlessOfLight.BlessOfLightBuff.class).proc(attacker, defender, damage);
            }
            if (attacker.buff(PunishmentBullet.PunishmentBulletBuff.class) != null) {
                attacker.buff(PunishmentBullet.PunishmentBulletBuff.class).proc(attacker, defender);
            }

            return damage;
        }

        private static final String GUN = "gun";
        private static final String BULLETS = "bullets";

        @Override
        public void storeInBundle(Bundle bundle) {
            super.storeInBundle(bundle);
            bundle.put(GUN, gun);
            bundle.put(BULLETS, bullets);
        }

        @Override
        public void restoreFromBundle(Bundle bundle) {
            super.restoreFromBundle(bundle);
            gun = (Gun)bundle.get(GUN);
            bullets = bundle.getInt(BULLETS);

        }
    }
}
