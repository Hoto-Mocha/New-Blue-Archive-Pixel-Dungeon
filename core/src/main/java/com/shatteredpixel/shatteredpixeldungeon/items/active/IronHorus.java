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

package com.shatteredpixel.shatteredpixeldungeon.items.active;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ArmorBreak;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Daze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.hoshino.SpikeShield;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.Gun;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.HG.HG;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Door;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.HighGrass;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Objects;

public class IronHorus extends Item {

    {
        image = ItemSpriteSheet.IRON_HORUS;
        levelKnown = true;

        defaultAction = AC_USE;
        usesTargeting = false;

        bones = false;
        unique = true;
    }

    private static final String AC_USE = "USE";

    @Override
    public ArrayList<String> actions(Hero hero ) {
        ArrayList<String> actions = super.actions( hero );
        actions.add( AC_USE );
        return actions;
    }

    @Override
    public void execute( Hero hero, String action ) {
        super.execute( hero, action );
        if (action.equals(AC_USE)) {
            if (Dungeon.hero.buff(TacticalShieldCooldown.class) == null) {
                shieldUse(hero);
                curUser.sprite.operate(curUser.pos);
                Sample.INSTANCE.play(Assets.Sounds.UNLOCK);
                curUser.spendAndNext(Actor.TICK);
            } else {
                Dungeon.hero.yellN("shield_cooldown");
            }
        }
    }

    public void shieldUse(Hero hero) {
        if (hero.belongings.weapon() instanceof HG) {
            Buff.affect(hero, LightTacticalShieldBuff.class).set(this, (HG) hero.belongings.weapon());
        } else {
            Buff.affect(hero, TacticalShieldBuff.class).set(this, hero.belongings.weapon());
        }
    }

    @Override
    public int level() {
        return Dungeon.hero == null ? 0 : Dungeon.hero.lvl/5;
    }

    @Override
    public int buffedLvl() {
        //level isn't affected by buffs/debuffs
        return level();
    }

    public int drMin(int lvl) {
        return lvl + 1;
    }

    public int drMin() {
        int drMin = drMin(buffedLvl());

        Hero hero = Dungeon.hero;
        if (hero != null && hero.buff(SpikeShield.SpikeShieldBuff.class) != null) {
            drMin += hero.buff(SpikeShield.SpikeShieldBuff.class).drBonus(hero);
        }

        return drMin;
    }

    public int drMax(int lvl) {
        return 3 * (lvl + 1);
    }

    public int drMax() {
        int drMax = drMax(buffedLvl());

        Hero hero = Dungeon.hero;
        if (hero != null && hero.buff(SpikeShield.SpikeShieldBuff.class) != null) {
            drMax += hero.buff(SpikeShield.SpikeShieldBuff.class).drBonus(hero);
        }

        return drMax;
    }

    @Override
    public boolean isUpgradable() {
        return false;
    }

    @Override
    public boolean isIdentified() {
        return true;
    }

    @Override
    public int value() {
        return -1;
    }

    @Override
    public String desc() {
        return Messages.get(this, "desc", drMin(), drMax());
    }

    public static boolean hasBuff(Hero hero) { //다른 버프를 가지고 있어도 같은 작업을 수행하기 위함
        return hero.buff(TacticalShieldBuff.class) != null || hero.buff(LightTacticalShieldBuff.class) != null;
    }

    public static void detachBuff(Hero hero) { //다른 버프를 가지고 있어도 같은 작업으로 제거하기 위함
        if (hero.buff(TacticalShieldBuff.class) != null) {
            hero.buff(TacticalShieldBuff.class).detach();
        }
        if (hero.buff(LightTacticalShieldBuff.class) != null) {
            hero.buff(LightTacticalShieldBuff.class).detach();
        }
    }

    public static void onReload(Hero hero) { //재장전할 때에는 가벼운 방패 효과만 제거
        if (hero.buff(LightTacticalShieldBuff.class) != null) {
            hero.buff(LightTacticalShieldBuff.class).detach();
        }
    }

    public static int drRoll(Hero hero) {
        if (hasBuff(hero)) {
            if (hero.buff(TacticalShieldBuff.class) != null) {
                return hero.buff(TacticalShieldBuff.class).drRoll();
            } else {
                return hero.buff(LightTacticalShieldBuff.class).drRoll();
            }
        } else {
            return 0;
        }
    }

    public static class TacticalShieldBuff extends Buff {

        {
            type = buffType.NEUTRAL;
            announced = false;
        }

        public IronHorus ironHorus;
        public KindOfWeapon gun;
        public int pos = -1;

        @Override
        public boolean act() {
            if (target instanceof Hero) {
                ironHorus = ((Hero)target).belongings.getItem(IronHorus.class);
                if (gun == null || ((Hero)target).belongings.weapon() == null || !gun.isSimilar(((Hero)target).belongings.weapon())) {
                    detach();
                }
            }
            if (ironHorus == null) {
                detach();
            }
            if (pos != target.pos) {
                detach();
            } else {
                spend(TICK);
            }
            return true;
        }

        public boolean attachTo(Char target ) {
            if (target instanceof Hero && ((Hero)target).subClass == HeroSubClass.SHIELD_BASH) {
                Buff.affect(target, ShieldBashBuff.class);
            }
            if (super.attachTo(target)) {
                pos = target.pos;
                return true;
            } else {
                return false;
            }
        }

        public void set(IronHorus ironHorus, KindOfWeapon gun) {
            this.ironHorus = ironHorus;
            this.gun = gun;
        }

        @Override
        public int icon() {
            return BuffIndicator.IRON_HORUS;
        }

        @Override
        public void detach() {
            super.detach();
            Buff.affect(target, TacticalShieldCooldown.class, TacticalShieldCooldown.DURATION);
        }

        public int drRoll(){
            if (pos == target.pos && target instanceof Hero){
                return Random.NormalIntRange(ironHorus.drMin(), ironHorus.drMax());
            } else {
                detach();
                return 0;
            }
        }

        @Override
        public String desc() {
            return Messages.get(this, "desc", ironHorus.drMin(), ironHorus.drMax());
        }

        private static final String POS = "pos";
        private static final String IRON_HORUS = "ironHorus";
        private static final String GUN = "gun";

        @Override
        public void storeInBundle(Bundle bundle) {
            super.storeInBundle(bundle);
            bundle.put(POS, pos);
            bundle.put(IRON_HORUS, ironHorus);
            bundle.put(GUN, gun);
        }

        @Override
        public void restoreFromBundle(Bundle bundle) {
            super.restoreFromBundle(bundle);
            pos = bundle.getInt(POS);
            ironHorus = (IronHorus)bundle.get(IRON_HORUS);
            gun = (KindOfWeapon) bundle.get(GUN);
        }
    }

    public static class LightTacticalShieldBuff extends Buff {
        {
            type = buffType.NEUTRAL;
            announced = false;
        }

        public Gun gun;
        public IronHorus ironHorus;

        @Override
        public boolean act() {
            if (target instanceof Hero) {
                ironHorus = ((Hero)target).belongings.getItem(IronHorus.class);
                if (((Hero)target).belongings.weapon() == null || gun == null
                        || (((Hero)target).belongings.weapon() != null && !gun.isSimilar(((Hero)target).belongings.weapon()))) {
                    detach();
                }
            }
            if (ironHorus == null) {
                detach();
            } else {
                spend(TICK);
            }
            return true;
        }

        public void set(IronHorus ironHorus, HG hg) {
            this.ironHorus = ironHorus;
            this.gun = hg;
        }

        @Override
        public int icon() {
            return BuffIndicator.LIGHT_IRON_HORUS;
        }

        @Override
        public boolean attachTo(Char target) {
            if (target instanceof Hero && ((Hero)target).subClass == HeroSubClass.SHIELD_BASH) {
                Buff.affect(target, ShieldBashBuff.class);
            }
            return super.attachTo(target);
        }

        @Override
        public void detach() {
            super.detach();
            Buff.affect(target, TacticalShieldCooldown.class, TacticalShieldCooldown.DURATION);
        }

        public int drRoll(){
            if (target instanceof Hero) {
                return Random.NormalIntRange(ironHorus.drMin()/2, ironHorus.drMax()/2);
            } else {
                detach();
                return 0;
            }
        }

        @Override
        public String desc() {
            return Messages.get(this, "desc", ironHorus.drMin()/2, ironHorus.drMax()/2);
        }

        private static final String IRON_HORUS = "ironHorus";
        private static final String GUN = "gun";

        @Override
        public void storeInBundle(Bundle bundle) {
            super.storeInBundle(bundle);
            bundle.put(IRON_HORUS, ironHorus);
            bundle.put(GUN, gun);
        }

        @Override
        public void restoreFromBundle(Bundle bundle) {
            super.restoreFromBundle(bundle);
            ironHorus = (IronHorus)bundle.get(IRON_HORUS);
            gun = (Gun)bundle.get(GUN);
        }
    }

    public static class TacticalShieldCooldown extends FlavourBuff {

        public static final float DURATION = 10;

        {
            type = buffType.NEUTRAL;
            announced = false;
        }

        @Override
        public int icon() {
            return BuffIndicator.TIME;
        }

        @Override
        public void tintIcon(Image icon) {
            icon.hardlight(0xFF9AB0);
        }

        @Override
        public float iconFadePercent() {
            return Math.max(0, (DURATION - visualcooldown()) / DURATION);
        }

        @Override
        public String toString() {
            return Messages.get(this, "name");
        }
    }

    public static class ShieldBashBuff extends Buff implements ActionIndicator.Action {

        @Override
        public String actionName() {
            return Messages.get(this, "action_name");
        }

        @Override
        public int actionIcon() {
            return HeroIcon.SHIELD_BASH_ACTION;
        }

        @Override
        public int indicatorColor() {
            return 0xFFFFFF;
        }

        @Override
        public void doAction() {
            GameScene.selectCell(selector);
        }

        @Override
        public boolean attachTo(Char target) {
            ActionIndicator.setAction(this);
            return super.attachTo(target);
        }

        @Override
        public void detach() {
            ActionIndicator.clearAction();
            super.detach();
        }

        @Override
        public void restoreFromBundle(Bundle bundle) {
            super.restoreFromBundle(bundle);

            ActionIndicator.setAction(this);
        }

        private CellSelector.Listener selector = new CellSelector.Listener() {
            @Override
            public void onSelect( Integer target ) {
                if (Dungeon.hero.buff(TacticalShieldBuff.class) == null && Dungeon.hero.buff(LightTacticalShieldBuff.class) == null) {
                    detach();
                    return;
                }
                if (Dungeon.hero.rooted) {
                    PixelScene.shake( 1, 1f );
                    Dungeon.hero.yellW("rooted");
                    return;
                }
                int distance;
                int dr;
                if (Dungeon.hero.buff(TacticalShieldBuff.class) != null) {
                    distance = 1;
                    dr = Dungeon.hero.buff(TacticalShieldBuff.class).drRoll();
                } else {
                    distance = 3;
                    dr = Dungeon.hero.buff(LightTacticalShieldBuff.class).drRoll();
                }
                if (target != null) {
                    if (Dungeon.level.distance(Dungeon.hero.pos, target) > distance) {
                        Dungeon.hero.yellW("bad_location");
                        return;
                    }

                    if (!Dungeon.level.passable[target]) {
                        Dungeon.hero.yellW("bad_location");
                        return;
                    }

                    Ballistica path = new Ballistica(Dungeon.hero.pos, target, Ballistica.PROJECTILE | Ballistica.IGNORE_SOFT_SOLID);
                    if (!Objects.equals(path.collisionPos, target)) {
                        Dungeon.hero.yellW("bad_location");
                        return;
                    }

                    for (int pathCell : path.subPath(0, path.dist)) {
                        if (Dungeon.level.map[pathCell] == Terrain.DOOR) {
                            Door.enter(pathCell);
                        }
                        if (Dungeon.level.map[pathCell] == Terrain.HIGH_GRASS || Dungeon.level.map[pathCell] == Terrain.FURROWED_GRASS) {
                            HighGrass.trample(Dungeon.level, pathCell);
                        }
                    }

                    Dungeon.hero.busy();
                    Sample.INSTANCE.play(Assets.Sounds.MISS);
                    final int heroFirstPos = Dungeon.hero.pos;
                    Dungeon.hero.sprite.jump(Dungeon.hero.pos, target, 0, 0.05f, new Callback() {
                        @Override
                        public void call() {
                            boolean pushedEnemy = true;
                            Char ch = Actor.findChar(target);
                            if (ch != null) {
                                int prevPos = ch.pos;
                                //호시노의 위치에서 대상의 위치 방향으로 직선 경로를 만든 뒤, 대상의 한칸 뒤 타일 방향으로 경로 생성
                                Ballistica trajectory = new Ballistica(ch.pos, path.path.get(path.dist + 1), Ballistica.MAGIC_BOLT);

                                //대상이 그 방향으로 밀려날 수 있다면 candidates는 비어있음. 그렇지 않다면 대상 주변 8방향 중 비어있는 타일이 밀려날 방향 후보가 됨. 만약 8방향 모두 비어있지 않다면 비어있음.
                                ArrayList<Integer> candidates = pushCandidates(trajectory, prevPos);

                                //대상이 움직이지 못하거나, 또는 대상이 그 방향으로 밀려날 수 없는데 다른 방향으로도 밀려날 공간이 없는 경우
                                if (Char.hasProp(ch, Char.Property.IMMOVABLE) || (isUnableToPushEnemy(trajectory, prevPos) && candidates.isEmpty())) {

                                    //그렇다면 호시노가 원래 위치로 밀려난다.
                                    Actor.add(new Pushing(Dungeon.hero, target, heroFirstPos));

                                    //이후 호시노의 위치를 원래 target이 아닌 호시노가 있던 위치로 설정하기 위해 pushedEnemy를 false로 설정
                                    pushedEnemy = false;

                                //대상을 밀어낼 수 있는 경우
                                } else {

                                    //만약 대상이 그 방향으로 못 밀려나서 다른 8방향 중 한 방향으로 밀려나야 하는 경우
                                    if (!candidates.isEmpty()) {

                                        //후보 타일 중 하나를 랜덤하게 선택하여 그 방향으로 경로를 재설정
                                        trajectory = new Ballistica(ch.pos, Random.element( candidates ), Ballistica.MAGIC_BOLT);
                                    }

                                    //이제 경로대로 적을 밀어낸다.
                                    WandOfBlastWave.throwChar(ch, trajectory, 5-distance, false, true, Dungeon.hero);
                                }

                                int damage = dr;
                                if (Dungeon.hero.hasTalent(Talent.HOSHINO_EX1_2)) {
                                    damage = Math.round(damage*(1+0.5f*Dungeon.hero.pointsInTalent(Talent.HOSHINO_EX1_2)));

                                    int selfDamage = Random.NormalIntRange(4*Dungeon.hero.pointsInTalent(Talent.HOSHINO_EX1_2), 10*Dungeon.hero.pointsInTalent(Talent.HOSHINO_EX1_2));
                                    selfDamage -= Dungeon.hero.drRoll();
                                    Dungeon.hero.damage(selfDamage, IronHorus.class);
                                }
                                ch.damage(damage, Dungeon.hero);

                                if (Dungeon.hero.hasTalent(Talent.HOSHINO_EX1_1)) {
                                    Buff.affect(ch, Daze.class, 2f*Dungeon.hero.pointsInTalent(Talent.HOSHINO_EX1_1));
                                    Buff.affect(ch, ArmorBreak.class).set(Dungeon.hero.pointsInTalent(Talent.HOSHINO_EX1_1));
                                }

                                if (Dungeon.hero.hasTalent(Talent.HOSHINO_EX1_3)) {
                                    Buff.prolong(Dungeon.hero, Talent.InstantFocusingTracker.class, Dungeon.hero.cooldown()+4f);
                                }

                                if (ch.sprite != null) {
                                    ch.sprite.flash();
                                }
                            }

                            if (Dungeon.level.map[Dungeon.hero.pos] == Terrain.OPEN_DOOR) {
                                Door.leave( Dungeon.hero.pos );
                            }
                            if (pushedEnemy) {
                                Dungeon.hero.pos = target;
                            } else {
                                Dungeon.hero.pos = heroFirstPos;
                            }
                            Dungeon.level.occupyCell(Dungeon.hero);
                            Dungeon.hero.spendAndNext(1f);
                            Dungeon.observe();
                            GameScene.updateFog();

                            Sample.INSTANCE.play(Assets.Sounds.BLAST, 0.6f, 1.2f);
                            Sample.INSTANCE.play(Assets.Sounds.ROCKS, 0.1f, 1.8f);
                            WandOfBlastWave.BlastWave.blast(target);
                            CellEmitter.center( target ).burst( Speck.factory( Speck.STAR ), 7 );
                            CellEmitter.get( target ).burst( Speck.factory( Speck.FORGE ), 5 );
                            PixelScene.shake(0.5f, 0.5f);

                            if (Dungeon.hero.buff(TacticalShieldBuff.class) != null) {
                                Dungeon.hero.buff(TacticalShieldBuff.class).detach();
                            } else {
                                Dungeon.hero.buff(LightTacticalShieldBuff.class).detach();
                            }
                            detach();
                        }
                    });
                }
            }
            @Override
            public String prompt() {
                return Messages.get(SpiritBow.class, "prompt");
            }
        };

        private static boolean isUnableToPushEnemy(Ballistica trajectory, int prevPos) {
            return (trajectory.dist == 1 && Actor.findChar(trajectory.collisionPos) != null) || trajectory.collisionPos == prevPos;
        }

        private static ArrayList<Integer> pushCandidates(Ballistica trajectory, int prevPos) {
            ArrayList<Integer> candidates = new ArrayList<>();
            if (isUnableToPushEnemy(trajectory, prevPos)) {
                for (int i : PathFinder.NEIGHBOURS8) {
                    if (BArray.or(Dungeon.level.passable, Dungeon.level.avoid, null)[prevPos +i] && Actor.findChar( prevPos +i ) == null) {
                        candidates.add( prevPos +i );
                    }
                }
            }
            return candidates;
        }
    }
}
