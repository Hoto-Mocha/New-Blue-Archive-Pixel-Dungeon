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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.SR;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.miyu.AntiMaterialRifle;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.shiroko.PenetrationShot;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.Gun;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

public class SR_SP extends SR {
    public Gun originalGun;

    {
        image = ItemSpriteSheet.SR_SPECIAL;

        tier = 6;
        bones = false;
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        actions.remove(AC_THROW);
        return actions;
    }

    @Override
    public int STRReq(int lvl) {
        return super.STRReq(lvl)-2;
    }

    @Override
    public void reload() {
        Dungeon.hero.spend(-timeToEquip(Dungeon.hero)); //재장전으로 해제 시 턴을 소모하지 않음
        doUnequip(Dungeon.hero, false, false);
        Dungeon.hero.belongings.weapon = originalGun;
    }

    @Override
    public void useRound() {
        super.useRound();
        if (round == 0) {
            changeWeapon(Dungeon.hero, true);
            Dungeon.hero.belongings.weapon = originalGun;
        }
    }

    @Override
    public void doDrop(Hero hero) {
        if (cursed
                && hero.buff(MagicImmune.class) == null
                && (!hero.belongings.lostInventory() || keptThroughLostInventory())) {
            GLog.w(Messages.get(EquipableItem.class, "unequip_cursed"));
            return;
        }
        hero.spendAndNext( timeToEquip( hero ) );
        changeWeapon(hero, true);
        Dungeon.level.drop(originalGun, hero.pos).sprite.drop();
    }

    @Override
    public boolean doUnequip(Hero hero, boolean collect, boolean single) {
        changeWeapon(hero, true);
        if (cursed
                && hero.buff(MagicImmune.class) == null
                && (!hero.belongings.lostInventory() || keptThroughLostInventory())) {
            GLog.w(Messages.get(EquipableItem.class, "unequip_cursed"));
            Dungeon.hero.belongings.weapon = originalGun;
            return false;
        }

        if (single) {
            hero.spendAndNext( timeToEquip( hero ) );
        } else {
            hero.spend( timeToEquip( hero ) );
        }

        if (collect) {
            if (!originalGun.collect(hero.belongings.backpack)) {
                Dungeon.level.drop(originalGun, hero.pos).sprite.drop();
            }
        };
        return true;
    }

    @Override
    protected void onThrow(int cell) {
        super.onThrow(cell);
    }

    public void changeWeapon(Hero hero, boolean changeQuickslot) {
        hero.yellI("switching_original");
        originalGun.keptThoughLostInvent = this.keptThoughLostInvent;
        hero.belongings.weapon = null;
        if (Dungeon.hero.buff(AntiMaterialRifle.GotRifleTracker.class) != null) Dungeon.hero.buff(AntiMaterialRifle.GotRifleTracker.class).detach();
        int slot = Dungeon.quickslot.getSlot(this);
        if (changeQuickslot) {
            if (slot != -1
                    && originalGun.defaultAction() != null){
                Dungeon.quickslot.setSlot(slot, originalGun);
            }
        } else {
            if (slot != -1
                    && originalGun.defaultAction() != null){
                Dungeon.quickslot.clearSlot(slot);
            }
        }

        updateQuickslot();
    }

    public void set(Gun gun) {
        this.originalGun = gun;
    }

    @Override
    public boolean isUpgradable() {
        return false;
    }

    @Override
    public int value() {
        return -1;
    }

    private static final String ORIGINAL_GUN = "originalGun";

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(ORIGINAL_GUN, originalGun);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        originalGun = (Gun) bundle.get(ORIGINAL_GUN);
    }

    @Override
    public Bullet knockBullet() {
        return new SR_SP_Bullet();
    }

    public class SR_SP_Bullet extends Bullet {
        {
            image = ItemSpriteSheet.SNIPER_BULLET;
        }

        boolean wallPenetration = false;

        @Override
        public int throwPos(Hero user, int dst) {
            return PenetrationShot.finalPos(new Ballistica(user.pos, dst, Ballistica.WALL_PENETRATION), 1);
        }

        @Override
        public int proc(Char attacker, Char defender, int damage) {
            if (!wallPenetration) {
                Ballistica trajectory = new Ballistica(attacker.pos, defender.pos, Ballistica.STOP_TARGET);
                trajectory = new Ballistica(trajectory.collisionPos, trajectory.path.get(trajectory.path.size() - 1), Ballistica.PROJECTILE);
                int power = 4 + 2 * Dungeon.hero.pointsInTalent(Talent.MIYU_ARMOR3_1);
                WandOfBlastWave.throwChar(defender, trajectory, power, false, true, this);
            }
            if (Dungeon.hero.hasTalent(Talent.MIYU_ARMOR3_2)) {
                Buff.affect(defender, Vulnerable.class, 5f*Dungeon.hero.pointsInTalent(Talent.MIYU_ARMOR3_2));
            }
            return super.proc(attacker, defender, damage);
        }

        @Override
        protected void onThrow(int cell) {
            Ballistica path = new Ballistica(curUser.pos, cell, Ballistica.WALL_PENETRATION);
            for (int c : path.path) {
                if (c == path.collisionPos) break;
                if (Dungeon.level.solid[c]) {
                    wallPenetration = Dungeon.level.breakWall(c);
                }
            }
            if (wallPenetration) {
                Sample.INSTANCE.play(Assets.Sounds.ROCKS);
            }
            super.onThrow(cell);
        }
    }
}
