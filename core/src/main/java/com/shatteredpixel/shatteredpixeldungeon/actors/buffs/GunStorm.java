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

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.AirSupportParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BulletParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Elastic;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.AR.AR;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.GL.GL;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.Gun;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.HG.HG;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.MG.MG;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.SG.SG;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.SMG.SMG;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.SR.SR;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.special.FlashShield;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ConeAOE;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.Visual;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.tweeners.Tweener;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.List;

public class GunStorm extends Buff implements ActionIndicator.Action {

    public enum AbilityType {
        DUEL_AR,
        DUEL_GL,
        DUEL_HG,
        DUEL_MG,
        DUEL_SG,
        DUEL_SMG,
        DUEL_SR,
        NONE,
        SINGLE_GUN,
        DOUBLE_GUN,
        GUN_N_SHIELD
    }

    private AbilityType abilityType = AbilityType.NONE;
    private boolean isTargeting = false;
    private Image crossM;

    public AbilityType checkWeapon(Hero hero) {
        if (hero == null || hero.belongings == null) {
            abilityType = AbilityType.NONE;
            return abilityType;
        }

        KindOfWeapon w1 = hero.belongings.weapon;
        KindOfWeapon w2 = hero.belongings.secondWep;

        boolean w1IsGun = w1 instanceof Gun;
        boolean w2IsGun = w2 instanceof Gun;
        boolean w1IsShield = w1 instanceof FlashShield;
        boolean w2IsShield = w2 instanceof FlashShield;

        if (w1 instanceof AR && w2 instanceof AR) {
            abilityType = AbilityType.DUEL_AR;
        } else if (w1 instanceof GL && w2 instanceof GL) {
            abilityType = AbilityType.DUEL_GL;
        } else if (w1 instanceof HG && w2 instanceof HG) {
            abilityType = AbilityType.DUEL_HG;
        } else if (w1 instanceof MG && w2 instanceof MG) {
            abilityType = AbilityType.DUEL_MG;
        } else if (w1 instanceof SG && w2 instanceof SG) {
            abilityType = AbilityType.DUEL_SG;
        } else if (w1 instanceof SMG && w2 instanceof SMG) {
            abilityType = AbilityType.DUEL_SMG;
        } else if (w1 instanceof SR && w2 instanceof SR) {
            abilityType = AbilityType.DUEL_SR;
        } else if (w1IsGun && w2IsGun) {
            abilityType = AbilityType.DOUBLE_GUN;
        } else if ((w1IsGun && w2IsShield) || (w1IsShield && w2IsGun)) {
            abilityType = AbilityType.GUN_N_SHIELD;
        } else if (w1IsGun || w2IsGun) {
            abilityType = AbilityType.SINGLE_GUN;
        } else {
            abilityType = AbilityType.NONE;
        }

        ActionIndicator.refresh();

        if (abilityType == AbilityType.NONE) detach();

        return abilityType;
    }

    public static boolean checkAvailableGuns(Hero hero, AbilityType type) {
        KindOfWeapon w1 = hero.belongings.weapon;
        KindOfWeapon w2 = hero.belongings.secondWep;

        boolean w1Available = w1 instanceof Gun && ((Gun) w1).round() > 0;
        boolean w2Available = w2 instanceof Gun && ((Gun) w2).round() > 0;

        if (type == AbilityType.NONE || type == AbilityType.SINGLE_GUN || type == AbilityType.DOUBLE_GUN || type == AbilityType.GUN_N_SHIELD) {
            return w1Available || w2Available;
        }
        return w1Available && w2Available;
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

    public AbilityType abilityType() {
        return abilityType;
    }

    @Override
    public boolean act() {
        if (!(target instanceof Hero)) detach();
        if (checkWeapon((Hero)target) == AbilityType.NONE) detach();
        return super.act();
    }

    @Override
    public int icon() {
        return BuffIndicator.GUN_STORM;
    }

    @Override
    public String name() {
        return Messages.get(this, "action_name_"+abilityType().name());
    }

    @Override
    public String desc() {
        Hero hero = (Hero)target;

        if (abilityType() == AbilityType.GUN_N_SHIELD) {
            float delay;
            if (hero.belongings.weapon() instanceof Gun) {
                delay = 2*((Gun)hero.belongings.weapon()).knockBullet().delayFactor(hero);
            } else {
                delay = 2*((Gun)hero.belongings.secondWep()).knockBullet().delayFactor(hero);
            }
            return Messages.get(this, "desc_"+abilityType().name(), Messages.decimalFormat("#.##", delay));
        }

        if (abilityType == AbilityType.DUEL_AR
                || abilityType == AbilityType.DUEL_GL
                || abilityType == AbilityType.DUEL_HG
                || abilityType == AbilityType.DUEL_MG
                || abilityType == AbilityType.DUEL_SG
                || abilityType == AbilityType.DUEL_SMG
                || abilityType == AbilityType.DUEL_SR
                || abilityType == AbilityType.DOUBLE_GUN) {
            Gun gun1 = (Gun)hero.belongings.weapon;
            Gun gun2 = (Gun)hero.belongings.secondWep;
            float delay;
            if (gun1 != null && gun2 != null) {
                delay = Math.max(gun1.knockBullet().delayFactor(hero), gun2.knockBullet().delayFactor(hero));
            } else if (gun1 != null) {
                delay = gun1.knockBullet().delayFactor(hero);
            } else if (gun2 != null) {
                delay = gun2.knockBullet().delayFactor(hero);
            } else {
                delay = 0;
            }
            if (abilityType() == AbilityType.DUEL_HG) {
                return Messages.get(this, "desc_"+abilityType().name(), Messages.decimalFormat("#.##", 0.5f*delay));
            }
            return Messages.get(this, "desc_"+abilityType().name(), Messages.decimalFormat("#.##", delay));
        }
        if (abilityType() == AbilityType.SINGLE_GUN) {
            float delay = 0f;
            if (hero.belongings.weapon instanceof Gun) {
                delay = ((Gun)hero.belongings.weapon).knockBullet().delayFactor(hero);
            } else if (hero.belongings.secondWep instanceof Gun) {
                delay = ((Gun)hero.belongings.secondWep).knockBullet().delayFactor(hero);
            }
            return Messages.get(this, "desc_"+abilityType().name(), Messages.decimalFormat("#.##", delay));
        }

        return Messages.get(this, "desc_"+abilityType().name());
    }

    @Override
    public String actionName() {
        return Messages.get(this, "action_name_"+abilityType().name());
    }

    @Override
    public Visual primaryVisual() {
        Hero hero = (Hero)target;
        Image icon;
        switch (abilityType()) {
            case DUEL_AR:
                icon = new ItemSprite(ItemSpriteSheet.AR_PLACEHOLDER);
                icon.color(0xFF0000);
                return icon;
            case DUEL_GL:
                icon = new ItemSprite(ItemSpriteSheet.GL_PLACEHOLDER);
                icon.color(0xFF8000);
                return icon;
            case DUEL_HG:
                icon = new ItemSprite(ItemSpriteSheet.HG_PLACEHOLDER);
                icon.color(0xFFFF00);
                return icon;
            case DUEL_MG:
                icon = new ItemSprite(ItemSpriteSheet.MG_PLACEHOLDER);
                icon.color(0x00FF00);
                return icon;
            case DUEL_SG:
                icon = new ItemSprite(ItemSpriteSheet.SG_PLACEHOLDER);
                icon.color(0x0080FF);
                return icon;
            case DUEL_SMG:
                icon = new ItemSprite(ItemSpriteSheet.SMG_PLACEHOLDER);
                icon.color(0x0000FF);
                return icon;
            case DUEL_SR:
                icon = new ItemSprite(ItemSpriteSheet.SR_PLACEHOLDER);
                icon.color(0xFF00FF);
                return icon;
            case DOUBLE_GUN:
                return new ItemSprite(hero.belongings.weapon);
            case GUN_N_SHIELD:
                return new ItemSprite(new FlashShield());
            case SINGLE_GUN:
                if (hero.belongings.weapon instanceof Gun) return new ItemSprite(hero.belongings.weapon);
                else if (hero.belongings.secondWep instanceof Gun) return new ItemSprite(hero.belongings.secondWep);
                else return new HeroIcon(this);
            case NONE: default:
                return new HeroIcon(this);
        }
    }

    @Override
    public Visual secondaryVisual() {
        Image ico;
        Hero hero = (Hero)target;
        if (hero.belongings.weapon == null || hero.belongings.secondWep == null) return null;
        switch (abilityType()) {
            case DUEL_AR:
            case DUEL_GL:
            case DUEL_HG:
            case DUEL_MG:
            case DUEL_SG:
            case DUEL_SMG:
            case DUEL_SR:
                return null;
            case DOUBLE_GUN:
                ico = new ItemSprite(hero.belongings.secondWep);
                break;
            case GUN_N_SHIELD:
                if (hero.belongings.weapon instanceof Gun) ico = new ItemSprite(hero.belongings.weapon);
                else ico = new ItemSprite(hero.belongings.secondWep);
                break;
            case SINGLE_GUN:
            case NONE: default:
                ico = null;
        }
        if (ico == null) return null;
        ico.scale.set(PixelScene.align(0.65f));
        ico.brightness(1f);
        return ico;
    }

    @Override
    public int indicatorColor() {
        switch (abilityType()) {
            case DUEL_AR:
            case DUEL_GL:
            case DUEL_HG:
            case DUEL_MG:
            case DUEL_SG:
            case DUEL_SMG:
            case DUEL_SR:
                return 0x161616;
            default: return 0xE6E68A;
        }
    }

    @Override
    public void doAction() {
        if (abilityType() == AbilityType.NONE) return;
        if (!checkAvailableGuns((Hero)target, abilityType())) { //쏠 수 있는 총이 하나라도 없으면
            reloadAllGuns((Hero)target, ((Hero) target).belongings.weapon, ((Hero) target).belongings.secondWep);
            return;
        }

        if (abilityType() == AbilityType.DUEL_HG){
            KindOfWeapon w1 = hero.belongings.weapon;
            KindOfWeapon w2 = hero.belongings.secondWep;
            showTime(hero, (Gun)w1, (Gun)w2);
            return;
        }

        Char lastTarget = QuickSlotButton.lastTarget;

        boolean hasValidTarget = lastTarget != null &&
                lastTarget.isAlive() &&
                lastTarget.alignment != Char.Alignment.ALLY &&
                Dungeon.level.heroFOV[lastTarget.pos];

        if (isTargeting && hasValidTarget) {
            int cell = QuickSlotButton.autoAim(lastTarget);
            if (cell == -1) cell = lastTarget.pos;

            clearTargeting();
            performAction(cell);
        } else if (hasValidTarget) {
            isTargeting = true;
            showTargetCrosshair(lastTarget);
            ActionIndicator.refresh();
            GameScene.selectCell(shooter);
        } else {
            clearTargeting();
            GameScene.selectCell(shooter);
        }
    }

    private  void showTargetCrosshair(Char targetChar) {
        if (targetChar != null && targetChar.sprite != null && targetChar.sprite.parent != null) {
            if (crossM == null) {
                crossM = Icons.TARGET.get();
            }
            targetChar.sprite.parent.addToFront(crossM);
            crossM.point(targetChar.sprite.center(crossM));
        }
    }

    public void clearTargeting() {
        if (crossM != null) {
            crossM.remove();
            crossM = null;
        }
        if (isTargeting) {
            isTargeting = false;
        }
    }

    private static void performAction(Integer cell) {
        Hero hero = Dungeon.hero;
        if (cell == null) {
            hero.buff(GunStorm.class).clearTargeting();
            return;
        }

        KindOfWeapon w1 = hero.belongings.weapon;
        KindOfWeapon w2 = hero.belongings.secondWep;
        AbilityType abilityType = hero.buff(GunStorm.class).abilityType();

        if (cell == hero.pos) {
            reloadAllGuns(hero, w1, w2);
            return;
        }

        switch (abilityType) {
            case SINGLE_GUN:
                if (w1 instanceof Gun) {
                    shoot(hero, (Gun)w1, cell);
                } else {
                    shoot(hero, (Gun)w2, cell);
                }
                break;
            case DOUBLE_GUN:
                shootDifferentGuns(hero, (Gun)w1, (Gun)w2, cell);
                break;
            case GUN_N_SHIELD:
                if (w1 instanceof Gun) coverFire(hero, (Gun)w1, cell);
                else if (w2 instanceof Gun) coverFire(hero, (Gun)w2, cell);
                break;
            case DUEL_AR:
                onePointShot(hero, (Gun)w1, (Gun)w2, cell);
                break;
            case DUEL_GL:
                saturationBombing(hero, (Gun)w1, (Gun)w2, cell);
                break;
            case DUEL_HG:
                //doAction()에서 구현함
                break;
            case DUEL_SG:
                spreadShot(hero, (Gun)w1, (Gun)w2, cell);
                break;
            case DUEL_MG:
                serialShot(hero, (Gun)w1, (Gun)w2, cell);
                break;
            case DUEL_SMG:
                focusShot(hero, (Gun)w1, (Gun)w2, cell);
                break;
            case DUEL_SR:
                serialSniping(hero, (Gun)w1, (Gun)w2, cell);
                break;
        }

        hero.buff(GunStorm.class).clearTargeting();
    }

    private CellSelector.Listener shooter = new CellSelector.Listener() {
        @Override
        public void onSelect( Integer cell ) {
            performAction(cell);
        }

        @Override
        public String prompt() {
            return Messages.get(GunStorm.class, "prompt");
        }
    };

    private static final String ABILITY_TYPE = "ability_type";

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(ABILITY_TYPE, abilityType);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        abilityType = bundle.getEnum(ABILITY_TYPE, AbilityType.class);
        ActionIndicator.setAction(this);
    }

    public static int abilityDamage(Hero hero, float baseMulti, int damage) {
        return Math.round(damage*baseMulti*(1f+0.05f*hero.pointsInTalent(Talent.KURUMI_EX1_3)));
    }

    public static float abilityAccuracy(Hero hero, float baseMulti) {
        return baseMulti*(1f+0.1f*hero.pointsInTalent(Talent.KURUMI_EX1_3));
    }

    //양손 총기 재장전
    public static void reloadAllGuns(Hero hero, KindOfWeapon w1, KindOfWeapon w2) {
        Gun gun1;
        Gun gun2;
        if (w1 instanceof Gun) {
            gun1 = (Gun)w1;
        } else {
            gun1 = null;
        }
        if (w2 instanceof Gun) {
            gun2 = (Gun)w2;
        } else {
            gun2 = null;
        }
        if (gun1 == null && gun2 == null) {
            return;
        }
        float reloadTurns = 0;

        boolean gun1Full = false;
        boolean gun2Full = false;

        if (gun1 != null) {
            if (gun1.round() < gun1.maxRound()) {
                reloadTurns += gun1.reloadTime();
                gun1.quickReload();
            } else {
                gun1Full = true; //탄창이 가득찬 경우 재장전이 불필요함
            }
        } else {
            gun1Full = true; //총이 아니거나 없을 경우 재장전이 불필요함
        }

        if (gun2 != null) {
            if (gun2.round() < gun2.maxRound()) {
                reloadTurns += gun2.reloadTime();
                gun2.quickReload();
            } else {
                gun2Full = true; //탄창이 가득찬 경우 재장전이 불필요함
            }
        } else {
            gun2Full = true; //총이 아니거나 없을 경우 재장전이 불필요함
        }

        //두 총 모두 없거나 가득 찬 상태라면 재장전을 하지 않음
        if (gun1Full && gun2Full) {
            GLog.w(Messages.get(Gun.class, "already_loaded"));
            return;
        }
        hero.sprite.operate(hero.pos);
        Sample.INSTANCE.play(Assets.Sounds.UNLOCK);
        if (!gun1Full && !gun2Full && hero.hasTalent(Talent.KURUMI_EX1_1)) {
            reloadTurns -= hero.pointsInTalent(Talent.KURUMI_EX1_1);
        }
        reloadTurns = Math.max(0, reloadTurns);
        hero.spendAndNext(reloadTurns);
    }

    public static void shoot(Hero hero, Gun gun, int cell) {
        if (gun.round() <= 0) {
            reloadAllGuns(hero, gun, null);
            return;
        }
        hero.busy();
        gun.shoot(cell);
    }

    //서로 다른 총
    public static void shootDifferentGuns(Hero hero, Gun gun1, Gun gun2, int cell) {
        Gun.HitProc hitProc;
        hitProc = new Gun.HitProc() {
            @Override
            public int proc(Char attacker, Char defender, int damage) {
                return abilityDamage(hero, 1f, damage);
            }
        };
        if (gun1.round() <= 0) {
            gun2.shoot(cell, -1, abilityAccuracy(hero, 1f), false, true, hitProc);
            return;
        } else if (gun2.round() <= 0) {
            gun1.shoot(cell, -1, abilityAccuracy(hero, 1f), false, true, hitProc);
            return;
        }

        hitProc = new Gun.HitProc() {
            @Override
            public int proc(Char attacker, Char defender, int damage) {
                return abilityDamage(hero, 0.67f, damage);
            }
        };
        float delay = Math.max(gun1.delayFactor(hero), gun2.delayFactor(hero));
        gun1.burstShoot(cell, 0, abilityAccuracy(hero, 1f), false, true, hitProc);
        Gun.HitProc finalHitProc = hitProc;
        hero.sprite.parent.add(new Tweener(hero.sprite.parent, 0.1f) {
            @Override
            protected void updateValues(float progress) {}

            @Override
            protected void onComplete() {
                gun2.shoot(cell, delay, abilityAccuracy(hero, 1f), false, true, finalHitProc);
                super.onComplete();
            }
        });
    }

    //방패와 총
    public static void coverFire(Hero hero, Gun gun, int cell) {
        hero.busy();
        float delay = 2 * gun.knockBullet().delayFactor(hero);
        gun.shoot(cell, delay, abilityAccuracy(hero, 1f), false, true, new Gun.HitProc() {
            @Override
            public int proc(Char attacker, Char defender, int damage) {
                return abilityDamage(hero, 1f, damage);
            }
        });
        Buff.affect(hero, CoverFireBuff.class, delay);
    }

    public static class CoverFireBuff extends FlavourBuff {
        public float damageResistance() {
            return 0.25f;
        }
    }

    //더블 AR
    public static void onePointShot(Hero hero, Gun gun1, Gun gun2, int cell) {
        float delay = Math.max(gun1.knockBullet().delayFactor(hero), gun2.knockBullet().delayFactor(hero));
        gun1.burstShoot(cell, 0, abilityAccuracy(hero, 1f), false, true, new Gun.HitProc() {
            @Override
            public int proc(Char attacker, Char defender, int damage) {
                Buff.affect(defender, Vulnerable.class, delay);
                return abilityDamage(hero, 0.67f, damage);
            }
        });
        hero.sprite.parent.add(new Tweener(hero.sprite.parent, 0.1f) {
            @Override
            protected void updateValues(float progress) {}

            @Override
            protected void onComplete() {
                gun2.shoot(cell, delay, abilityAccuracy(hero, 1f), false, true, new Gun.HitProc() {
                    @Override
                    public int proc(Char attacker, Char defender, int damage) {
                        return abilityDamage(hero, 0.67f, damage);
                    }
                });
                super.onComplete();
            }
        });
    }

    //더블 GL
    public static void saturationBombing(Hero hero, Gun gun1, Gun gun2, int cell) {
        hero.busy();
        hero.sprite.zap(cell);

        float tweenerDelay = 0; //이펙트 딜레이
        final int rounds = gun1.round()+gun2.round(); //초기 탄창 수
        final Gun.Bullet bullet1 = gun1.knockBullet(); //발사음 재생을 위한 인스턴스
        final Gun.Bullet bullet2 = gun2.knockBullet(); //발사음 재생을 위한 인스턴스
        for (int i = 0; i < rounds; i++) {
            hero.sprite.parent.add(new Tweener(hero.sprite.parent, tweenerDelay) {
                @Override
                protected void updateValues(float progress) {
                    hero.busy();
                }

                @Override
                protected void onComplete() {
                    super.onComplete();
                    if (rounds % 2 == 0) {
                        bullet1.throwSound(); //발사음 재생
                    } else {
                        bullet2.throwSound(); //발사음 재생
                    }
                    //탄환 파티클을 위쪽 방향으로 생성. 기본 3개, 발사 개수가 증가하면 발사 수당 3개
                    CellEmitter.heroCenter(hero.pos).burst(BulletParticle.factory(new PointF(DungeonTilemap.tileCenterToWorld(hero.pos).x, DungeonTilemap.tileCenterToWorld(hero.pos).y-40)), 3);
                    //연기 파티클 생성
                    CellEmitter.get(hero.pos).burst(SmokeParticle.FACTORY, 1);
                }
            });
            //장탄수가 얼마나 되든 총 0.2초가 소모됨. 장탄수가 많을수록 발사 속도가 빠르고, 적을수록 발사 속도가 느려짐.
            tweenerDelay += 0.4f/rounds;
        }


        tweenerDelay = 0.6f; //기본 지연 시간 0.6초
        float delay = Math.max(gun1.knockBullet().delayFactor(hero), gun2.knockBullet().delayFactor(hero));
        int blastAmount = gun1.round()+gun2.round();
        boolean isPrimaryGun = gun1.round() >= gun2.round();
        final int[] round = {gun1.round(), gun2.round()};

        while (blastAmount > 0) {
            int finalCell = cell + PathFinder.NEIGHBOURS9[Random.Int(9)];

            blastAmount--;

            final int finalBlastAmount = blastAmount;
            final float finalDelay = tweenerDelay;
            boolean finalIsPrimaryGun = isPrimaryGun;
            Gun.HitProc hitProc = new Gun.HitProc() {
                @Override
                public int proc(Char attacker, Char defender, int damage) {
                    return abilityDamage(hero, 0.67f, damage);
                }
            };
            Dungeon.hero.sprite.parent.add(new Tweener(Dungeon.hero.sprite.parent, finalDelay) {
                @Override
                protected void updateValues(float progress) {}

                @Override
                protected void onComplete() {
                    super.onComplete();
                    CellEmitter.heroCenter(finalCell).burst(AirSupportParticle.factory(new Callback() {
                        @Override
                        public void call() {
                            if (finalIsPrimaryGun) {
                                gun1.shootWithoutBullet(finalCell, abilityAccuracy(hero, 1f), false, true, true, hitProc);
                                gun1.useRound();
                            } else {
                                gun2.shootWithoutBullet(finalCell, abilityAccuracy(hero, 1f), false, true, true, hitProc);
                                gun2.useRound();
                            }
                            CellEmitter.center(finalCell).burst(BlastParticle.FACTORY, 4);

                            if (finalBlastAmount <= 0) {
                                Dungeon.hero.spendAndNext(delay);
                            }
                        }
                    }), 1);
                }
            });
            tweenerDelay += 0.1f;
            if (round[0] > 0 && round[1] > 0) {
                isPrimaryGun = !isPrimaryGun;
            }
            round[!isPrimaryGun ? 0 : 1]--;
        }
    }

    //더블 HG
    public static void showTime(Hero hero, Gun gun1, Gun gun2) {
        hero.busy();
        int index = Random.Int(8);
        int cell = hero.pos+PathFinder.NEIGHBOURS8[index];
        int oppositeCell = hero.pos+PathFinder.NEIGHBOURS8[7-index];
        float delay = Math.max(gun1.knockBullet().delayFactor(hero), gun2.knockBullet().delayFactor(hero));

        hero.sprite.zap(cell);
        int distance = 1;
        int degree = 90;

        Gun.HitProc hitProc = new Gun.HitProc() {
            @Override
            public int proc(Char attacker, Char defender, int damage) {
                return abilityDamage(hero, 0.5f, damage);
            }
        };

        //정면 범위 타격
        Ballistica aim = new Ballistica(hero.pos, cell, Ballistica.WONT_STOP);
        ConeAOE aoe = new ConeAOE(aim, distance, degree, Ballistica.STOP_SOLID | Ballistica.STOP_TARGET);
        for (int c : aoe.cells) {
            CellEmitter.get(c).burst(SmokeParticle.FACTORY, 4);
            gun1.shootWithoutBullet(c, abilityAccuracy(hero, 2f), false, false, false, hitProc);
        }

        //후면 범위 타격
        aim = new Ballistica(hero.pos, oppositeCell, Ballistica.WONT_STOP);
        aoe = new ConeAOE(aim, distance, degree, Ballistica.STOP_SOLID | Ballistica.STOP_TARGET);
        for (int c : aoe.cells) {
            CellEmitter.get(c).burst(SmokeParticle.FACTORY, 4);
            gun2.shootWithoutBullet(c, abilityAccuracy(hero, 2f), false, false, false, hitProc);
        }

        //격발 이펙트
        CellEmitter.heroCenter(hero.pos).burst(BulletParticle.factory(DungeonTilemap.tileCenterToWorld(cell)), 6);
        CellEmitter.heroCenter(hero.pos).burst(BulletParticle.factory(DungeonTilemap.tileCenterToWorld(oppositeCell)), 6);
        //격발 사운드
        gun1.knockBullet().throwSound();
        gun2.knockBullet().throwSound();
        //탄환 소모
        gun1.useRound();
        gun2.useRound();

        hero.spendAndNext(delay/2);
    }

    //더블 SG
    public static void spreadShot(Hero hero, Gun gun1, Gun gun2, int cell) {
        hero.busy();
        hero.sprite.zap(cell, new Callback() {
            @Override
            public void call() {
                hero.sprite.idle();
            }
        });
        float delay = Math.max(gun1.knockBullet().delayFactor(hero), gun2.knockBullet().delayFactor(hero));
        int distance = 4;
        float degree = 90;
        Ballistica aim = new Ballistica(hero.pos, cell, Ballistica.WONT_STOP);
        ConeAOE aoe = new ConeAOE(aim, distance, degree, Ballistica.STOP_SOLID | Ballistica.STOP_TARGET);

        gun1.knockBullet().throwSound();
        for (int c : aoe.cells) {
            CellEmitter.heroCenter(hero.pos).burst(BulletParticle.factory(DungeonTilemap.tileCenterToWorld(c)), 3);
            CellEmitter.get(c).burst(SmokeParticle.FACTORY, 4);
            gun1.shootWithoutBullet(c, abilityAccuracy(hero, 1f), false, false, false, new Gun.HitProc() {
                @Override
                public int proc(Char attacker, Char defender, int damage) {
                    return abilityDamage(hero, 0.67f, damage);
                }
            });
        }
        gun1.useRound();

        Dungeon.hero.sprite.parent.add(new Tweener(Dungeon.hero.sprite.parent, 0.2f) {
            @Override
            protected void updateValues(float progress) {}

            @Override
            protected void onComplete() {
                gun2.knockBullet().throwSound();
                for (int c : aoe.cells) {
                    CellEmitter.get(c).burst(SmokeParticle.FACTORY, 4);
                    CellEmitter.heroCenter(hero.pos).burst(BulletParticle.factory(DungeonTilemap.tileCenterToWorld(c)), 3);
                    gun2.shootWithoutBullet(c, abilityAccuracy(hero, 1f), false, false, false, new Gun.HitProc() {
                        @Override
                        public int proc(Char attacker, Char defender, int damage) {
                            Elastic.pushEnemy(attacker, defender, gun2, 3);
                            return abilityDamage(hero, 0.33f, damage);
                        }
                    });
                }
                gun2.useRound();
                hero.spendAndNext(delay);
            }
        });
    }

    //더블 MG
    public static void serialShot(Hero hero, Gun gun1, Gun gun2, int cell) {

        float delay = Math.max(gun1.knockBullet().delayFactor(hero), gun2.knockBullet().delayFactor(hero));
        Ballistica aim = new Ballistica(hero.pos, cell, Ballistica.DASH);
        if (aim.collisionPos == hero.pos) return;

        hero.busy();
        hero.sprite.zap(cell);
        
        int distance = Dungeon.level.distance(hero.pos, aim.collisionPos);
        int count = 0;
        Gun.HitProc hitProc = new Gun.HitProc() {
            @Override
            public int proc(Char attacker, Char defender, int damage) {
                return abilityDamage(hero, 0.5f, damage);
            }
        };
        for (int c : aim.subPath(1, distance)) {
            int finalCount = count;
            Dungeon.hero.sprite.parent.add(new Tweener(Dungeon.hero.sprite.parent, finalCount * 0.05f) {
                @Override
                protected void updateValues(float progress) {}

                @Override
                protected void onComplete() {
                    CellEmitter.heroCenter(hero.pos).burst(BulletParticle.factory(DungeonTilemap.tileCenterToWorld(c)), 3);
                    gun1.knockBullet().throwSound();
                    gun1.shootWithoutBullet(c, abilityAccuracy(hero, 1f), false, false, true, hitProc);
                    gun2.shootWithoutBullet(c, abilityAccuracy(hero, 1f), false, false, true, hitProc);

                    if (finalCount == distance-1) {
                        hero.spendAndNext(delay);
                    }
                }
            });
            count++;
        }
        gun1.useRound();
        gun2.useRound();
    }

    //더블 SMG
    public static void focusShot(Hero hero, Gun gun1, Gun gun2, int cell) {
        int maxDistance = 1+6; //영웅 '앞' 6타일이므로 실질적인 최대 거리는 7타일
        int minDistance = 1+1;
        Ballistica aim = new Ballistica(hero.pos, cell, Ballistica.STOP_SOLID);
        List<Integer> path = aim.subPath(1, maxDistance);
        //최대 사거리와 최소 사거리를 고려하여 최종 위치 선정
        int finalCell;
        if (Dungeon.level.distance(hero.pos, cell) < minDistance) {
            finalCell = path.get(minDistance-1);
        } else if (Dungeon.level.distance(hero.pos, cell) > maxDistance) {
            finalCell = path.get(path.size()-1);
        } else {
            finalCell = cell;
        }

        hero.busy();
        hero.sprite.zap(finalCell);

        int rounds = gun1.round()+gun2.round();
        float delay = Math.max(gun1.knockBullet().delayFactor(hero), gun2.knockBullet().delayFactor(hero));
        boolean isPrimaryGun = gun1.round() >= gun2.round();
        Gun.HitProc hitProc = new Gun.HitProc() {
            @Override
            public int proc(Char attacker, Char defender, int damage) {
                return abilityDamage(hero, 0.5f, damage);
            }
        };
        final int[] round = {gun1.round(), gun2.round()};

        for (int i = 0; i < rounds; i++) {
            int c = finalCell+PathFinder.NEIGHBOURS9[Random.Int(9)];
            int finalI = i;
            boolean finalIsPrimaryGun = isPrimaryGun;
            Dungeon.hero.sprite.parent.add(new Tweener(Dungeon.hero.sprite.parent, finalI * 0.1f) {
                @Override
                protected void updateValues(float progress) {}

                @Override
                protected void onComplete() {
                    CellEmitter.heroCenter(hero.pos).burst(BulletParticle.factory(DungeonTilemap.tileCenterToWorld(c)), 3);
                    if (finalIsPrimaryGun) {
                        gun1.burstShoot(c, 0, 1f, false, true, hitProc);
                    } else {
                        gun2.burstShoot(c, 0, 1f, false, true, hitProc);
                    }

                    if (finalI == rounds-1) {
                        hero.spendAndNext(delay);
                    }
                }
            });

            if (round[0] > 0 && round[1] > 0) {
                isPrimaryGun = !isPrimaryGun;
            }
            round[!isPrimaryGun ? 0 : 1]--;
        }
    }

    public static void serialSniping(Hero hero, Gun gun1, Gun gun2, int cell) {
        hero.busy();
        hero.sprite.zap(cell);
        Gun.HitProc hitProc = new Gun.HitProc() {
            @Override
            public int proc(Char attacker, Char defender, int damage) {
                int distance = Dungeon.level.distance(attacker.pos, defender.pos) - 1;
                float multiplier = Math.min(3f, 1.2f * (float)Math.pow(1.125f, distance));
                return abilityDamage(hero, 0.5f*multiplier, damage);
            }
        };

        float delay = Math.max(gun1.knockBullet().delayFactor(hero), gun2.knockBullet().delayFactor(hero));
        gun1.burstShoot(cell, 0, abilityAccuracy(hero, 0.2f), false, true, hitProc);
        hero.sprite.parent.add(new Tweener(hero.sprite.parent, 0.1f) {
            @Override
            protected void updateValues(float progress) {}

            @Override
            protected void onComplete() {
                gun2.shoot(cell, delay, abilityAccuracy(hero, 0.2f), false, true, hitProc);
                super.onComplete();
            }
        });
    }
}
