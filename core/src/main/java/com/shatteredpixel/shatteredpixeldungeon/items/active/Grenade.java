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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Grenade extends Item {

    protected static final String AC_LIGHTTHROW = "LIGHTTHROW";
    public float dropChance;

    protected int amount;
    protected int max_amount;
    public static final String TXT_STATUS = "%d/%d";
    public static final String TXT_ADD = "+%d %s";
    public boolean special = false;         //일반적인 수류탄이 아닌 클래스에서 활성화. 습득 시 다른 문장을 출력하도록 만듦

    {
        defaultAction = AC_LIGHTTHROW;
        levelKnown = true;

        unique = true;
        bones = false;
    }

    private static final String AMOUNT = "amount";

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(AMOUNT, amount);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        amount = bundle.getInt(AMOUNT);
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions( hero );
        actions.add ( AC_LIGHTTHROW );
        return actions;
    }

    @Override
    public void execute(Hero hero, String action) {
        super.execute(hero, action);

        if (action.equals(AC_LIGHTTHROW)) {
            if (amount > 0) {
                usesTargeting = true;
                GameScene.selectCell( thrower );
            } else {
                usesTargeting = false;
                GLog.w(Messages.get(this, "no_left"));
            }
        }
    }

    @Override
    public int level() {
        int level = Dungeon.hero == null ? 0 : Dungeon.hero.lvl/5;
        return level;
    }

    @Override
    public int buffedLvl() {
        //level isn't affected by buffs/debuffs
        return level();
    }

    @Override
    public String info() {
        String info = super.info();
        info += "\n\n" + Messages.get(this, "throw_desc", explodeMinDmg(buffedLvl()), explodeMaxDmg(buffedLvl()), amount, maxAmount(), Messages.decimalFormat("#.##", dropChance*100));
        return info;
    }

    public int maxAmount() { //최대 장탄수
        int max = max_amount;

        max += this.buffedLvl();

        if (Dungeon.hero != null && Dungeon.hero.hasTalent(Talent.MIYAKO_T2_2)) max++;

        return max;
    }

    public void reloadByChance() {
        if (Random.Float() < dropChance) {
            reload(1);
        }
    }

    public void reload(int reloadAmount) {
        int oldAmt = amount;
        amount += reloadAmount;
        if (amount > maxAmount()) {
            amount = maxAmount();
        }
        Item.updateQuickslot();
        if (oldAmt != amount) {
            if (!special) {
                Dungeon.hero.sprite.showStatus(CharSprite.BLUE, TXT_ADD, amount-oldAmt, this.name());
            }
        }
    }

    public void setAmount(int amount) {
        this.amount = amount;
        Item.updateQuickslot();
    }

    @Override
    public String status() { //아이템 칸 오른쪽 위에 나타내는 글자
        return Messages.format(TXT_STATUS, amount, maxAmount()); //TXT_STATUS 형식(%d/%d)으로, amount, maxAmount() 변수를 순서대로 %d부분에 출력
    }

    @Override
    public boolean isUpgradable() {
        return false;
    }

    @Override
    public boolean isIdentified() {
        return true;
    }

    public int explodeMinDmg(int lvl){
        return 5 + lvl + Dungeon.scalingDepth();
    }

    public int explodeMaxDmg(int lvl){
        return 10 + 2*lvl + Dungeon.scalingDepth()*2;
    }

    //needs to be overridden
    public void effectsOnChar(Char ch) {} //폭발에 영향을 받고 살아남은 적에게 입히는 효과

    public Boomer knockItem(){
        return new Boomer();
    }

    public class Boomer extends Item {

        @Override
        protected void onThrow(int cell) {
            activate(cell);
        }

        //needs to be overridden
        protected void activate(int cell) {
            Invisibility.dispel();
        }

        @Override
        public int throwPos(Hero user, int dst) {
            return super.throwPos(user, dst);
        }

        @Override
        public void cast(final Hero user, final int dst) {
            super.cast(user, dst);
        }
    }

    private CellSelector.Listener thrower = new CellSelector.Listener() {
        @Override
        public void onSelect( Integer target ) {
            if (target != null) {
                knockItem().cast(curUser, target);
                Grenade.this.amount--;
            }
        }
        @Override
        public String prompt() {
            return Messages.get(Item.class, "prompt");
        }
    };

    public void explode(int cell){
        Sample.INSTANCE.play( Assets.Sounds.BLAST );

        ArrayList<Char> affected = new ArrayList<>();

        if (Dungeon.level.heroFOV[cell]) {
            CellEmitter.center(cell).burst(BlastParticle.FACTORY, 30);
        }

        boolean terrainAffected = false;
        for (int n : PathFinder.NEIGHBOURS9) {
            int c = cell + n;
            if (c >= 0 && c < Dungeon.level.length()) {
                if (Dungeon.level.heroFOV[c]) {
                    CellEmitter.get(c).burst(SmokeParticle.FACTORY, 4);
                }

                if (Dungeon.level.flamable[c]) {
                    Dungeon.level.destroy(c);
                    GameScene.updateMap(c);
                    terrainAffected = true;
                }

                //destroys items / triggers bombs caught in the blast.
                Heap heap = Dungeon.level.heaps.get(c);
                if (heap != null)
                    heap.explode();

                Char ch = Actor.findChar(c);
                if (ch != null) {
                    affected.add(ch);
                }
            }
        }

        for (Char ch : affected){

            //if they have already been killed by another bomb
            if(!ch.isAlive()){
                continue;
            }

            int dmg = Hero.heroDamageIntRange(explodeMinDmg(buffedLvl()), explodeMaxDmg(buffedLvl()));

            //those not at the center of the blast take less damage
            if (ch.pos != cell){
                dmg = Math.round(dmg*0.67f);
            }

            dmg -= ch.drRoll();

            if (dmg > 0) {
                ch.damage(dmg, this);
            }

            if (ch.isAlive()) {
                effectsOnChar(ch);
            }

            if (ch == Dungeon.hero && !ch.isAlive()) {
                GLog.n(Messages.get(this, "ondeath"));
                Dungeon.fail(this);
            }
        }

        if (terrainAffected) {
            Dungeon.observe();
        }
    }
}


