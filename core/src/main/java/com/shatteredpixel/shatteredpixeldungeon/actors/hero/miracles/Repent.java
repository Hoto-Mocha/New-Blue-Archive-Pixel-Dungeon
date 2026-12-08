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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SoulMark;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Viscosity;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CrossNecklace;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfSirensSong;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

public class Repent extends TargetedMariMiracle {
    public static Repent INSTANCE = new Repent();

    @Override
    public int icon() {
        return HeroIcon.REPENT;
    }

    @Override
    public float chargeUse(Hero hero) {
        return 3;
    }

    @Override
    public String desc() {
        String desc;
        int chance = 10 * (Dungeon.hero.pointsInTalent(Talent.MARI_EX2_3)-1);
        if (chance > 0) {
            desc = Messages.get(this, "alt_desc", chance);
        } else {
            desc = Messages.get(this, "desc");
        }
        return desc + "\n\n" + Messages.get(this, "charge_cost", (int)chargeUse(Dungeon.hero));
    }

    @Override
    public boolean canCast(Hero hero) {
        return super.canCast(hero) && hero.hasTalent(Talent.MARI_EX2_3);
    }

    @Override
    protected void onTargetSelected(CrossNecklace cross, Hero hero, Integer target) {
        if (target == null) return;

        if (!Dungeon.level.heroFOV[target]) {
            hero.yellW("fov");
            return;
        }

        Char ch = Actor.findChar(target);
        if (ch == null) {
            hero.yellW("no_target");
            return;
        }

        if (ch.alignment != Char.Alignment.ENEMY || !(ch instanceof Mob)) {
            hero.yellW("not_enemy");
            return;
        }

        if (!Dungeon.level.adjacent(hero.pos, ch.pos)) {
            hero.yellW("not_adjacent");
            return;
        }

        hero.busy();
        hero.sprite.zap(target, new Callback() {
            @Override
            public void call() {
                hero.spendAndNext(Actor.TICK);
                hero.sprite.idle();
            }
        });

        HealingTouch.NeutralDeferedDamage deferred = ch.buff(HealingTouch.NeutralDeferedDamage.class);
        int effectiveHP = ch.HP;
        if (deferred != null) {
            effectiveHP -= deferred.totalIncomingDMG();
        }
        float chance = (ch.HT-effectiveHP)/(float)ch.HT;
        chance += 0.1f * (hero.pointsInTalent(Talent.MARI_EX2_3)-1);

        Mob enemy = (Mob) ch;
        if (Random.Float() < chance && !enemy.isImmune(ScrollOfSirensSong.Enthralled.class)) {
            for (Buff buff : enemy.buffs()) {
                if (buff.type == Buff.buffType.NEGATIVE
                        && !(buff instanceof SoulMark)) {
                    buff.detach();
                }
                if (buff instanceof HealingTouch.NeutralDeferedDamage) {
                    buff.detach();
                }
            }
            AllyBuff.affectAndLoot(enemy, hero, ScrollOfSirensSong.Enthralled.class);
            int toHeal = enemy.HT - enemy.HP;
            enemy.heal(toHeal);
        } else {
            Buff.affect(enemy, Weakness.class, 10f);
        }
        if (Dungeon.level.heroFOV[target]) {
            CellEmitter.get( target ).burst( Speck.factory( Speck.LIGHT ), 4 );
        }
        Sample.INSTANCE.play(Assets.Sounds.LULLABY);

        onMiracleCast(cross, hero);
    }
}
