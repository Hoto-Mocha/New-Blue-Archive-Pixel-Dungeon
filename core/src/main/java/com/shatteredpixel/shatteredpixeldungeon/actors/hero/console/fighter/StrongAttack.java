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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero.console.fighter;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Elastic;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class StrongAttack extends FighterConsoleContent {
    public static final StrongAttack INSTANCE = new StrongAttack();

    @Override
    public int icon() {
        return HeroIcon.FIGHTER_STROING_ATK;
    }

    @Override
    public boolean execute(Hero hero, int target) {
        if (!super.execute(hero, target)) return false;

        ArrayList<Mob> adjacentMobs = new ArrayList<>();
        for (Char ch : Actor.chars()) {
            if (ch.alignment == Char.Alignment.ENEMY && ch instanceof Mob && Dungeon.level.adjacent(hero.pos, ch.pos)) {
                adjacentMobs.add((Mob) ch);
            }
        }
        if (adjacentMobs.isEmpty()) return false;

        Mob enemy = Random.element(adjacentMobs);
        if (enemy == null || enemy.alignment != Char.Alignment.ENEMY) return false;

        hero.busy();
        int damage = Math.round(damageRoll(hero)*(isEnhanced(hero) ? 1.5f : 1) - enemy.drRoll());
        hero.sprite.attack(enemy.pos, new Callback() {
            @Override
            public void call() {
                enemy.sprite.flash();
                Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
                enemy.damage(damage, hero);
                if (isEnhanced(hero)) {
                    Elastic.pushEnemy(hero, enemy, hero.belongings.weapon(), 3);
                }
                hero.spendAndNext(1f);
            }
        });

        return true;
    }

    @Override
    public boolean isEnhanced(Hero hero) {
        return super.isEnhanced(hero) || ((hero.buff(FighterConsoleBuff.class) != null && hero.buff(FighterConsoleBuff.class).isAttackEnhanced()));
    }
}
