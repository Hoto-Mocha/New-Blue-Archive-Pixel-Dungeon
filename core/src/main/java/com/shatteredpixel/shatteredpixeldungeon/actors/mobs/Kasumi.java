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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.levels.HotSpringBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.KasumiSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * 15층 보스: 게헨나 온천개발부 부장 카스미.
 *
 * 1페이즈: 위쪽 지휘 바위 턱(공격 불가)에서 지휘만 한다.
 *          발파 지시(3턴마다 3x3 두 곳, 메구가 폭약을 던져 3턴 뒤 폭발), 연쇄 발파(6턴마다 가로/세로 한 줄이 가까운 칸부터 차례로).
 * 2페이즈: 바위 턱에서 내려와 직접 싸운다.
 *          땅굴 이동(영웅이 2칸 안에 오면 땅속으로 사라졌다가 2턴 뒤 다른 곳에서 튀어나옴, 3x3 충격),
 *          굴착 계획도(꺾인 선 하나를 2턴 뒤 발파, 메구가 있는 곳은 피해서 그린다).
 * 3페이즈(메구가 먼저 쓰러짐): 최후의 발파 계획. 동굴을 3칸 폭 띠로 나눠 번갈아 낙석, 땅굴 이동을 4턴마다 쓴다.
 */
public class Kasumi extends Mob {

	{
		//임시 스프라이트
		spriteClass = KasumiSprite.class;

		HP = HT = Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 200 : 150;
		EXP = 15;
		defenseSkill = 14;

		properties.add(Property.BOSS);

		state = HUNTING;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 6, 12 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 18;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 4);
	}

	public boolean enraged = false;

	private int turn = 0;
	private int burrowCd = 2;
	private int burrowTurns = -1;
	private int planCd = 3;
	private int rockCd = 2;
	private int rockParity = 0;
	private int bickerTurns = 0;

	private HotSpringBossLevel level(){
		return Dungeon.level instanceof HotSpringBossLevel ? (HotSpringBossLevel) Dungeon.level : null;
	}

	private int phase(){
		HotSpringBossLevel l = level();
		return l == null ? HotSpringBossLevel.PHASE_NONE : l.phase;
	}

	private boolean onLedge(){
		return phase() == HotSpringBossLevel.PHASE_1;
	}

	@Override
	protected boolean canAttack(Char enemy) {
		return !onLedge() && burrowTurns < 0 && super.canAttack(enemy);
	}

	@Override
	protected boolean act() {
		HotSpringBossLevel level = level();
		if (level == null) return super.act();

		//땅굴 속: 2턴 뒤 튀어나온다
		if (burrowTurns >= 0){
			burrowTurns--;
			if (burrowTurns < 0) emerge();
			spend(TICK);
			return true;
		}

		if (paralysed > 0 && !onLedge()){
			return super.act();
		}

		if (bickerTurns > 0){
			bickerTurns--;
			sprite.showStatus(CharSprite.WARNING, Messages.get(this, "bicker"));
			spend(TICK);
			return true;
		}

		Char hero = Dungeon.hero;
		if (hero == null || !hero.isAlive()){
			spend(TICK);
			return true;
		}

		if (onLedge()){
			ledgeTurn(level, hero);
			spend(TICK);
			return true;
		}

		if (burrowCd > 0) burrowCd--;
		if (planCd > 0) planCd--;
		if (rockCd > 0) rockCd--;

		state = HUNTING;
		enemy = hero;
		int dist = Dungeon.level.distance(pos, hero.pos);

		//땅굴 이동
		if (burrowCd == 0 && (dist <= 2 || enraged)){
			if (burrow(level, hero)){
				burrowCd = enraged ? 4 : 6;
				spend(TICK);
				return true;
			}
		}

		//최후의 발파 계획: 띠 모양 낙석
		if (enraged && rockCd == 0){
			rockfall(level);
			rockCd = 5;
			spend(TICK);
			return true;
		}

		//굴착 계획도
		if (planCd == 0 && hero.invisible <= 0){
			digPlan(level, hero.pos);
			planCd = Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 6 : 7;
			spend(TICK);
			return true;
		}

		return super.act();
	}

	//1페이즈: 바위 턱 위에서 지휘만 한다
	private void ledgeTurn(HotSpringBossLevel level, Char hero){
		turn++;
		if (sprite != null) sprite.turnTo(pos, hero.pos);
		if (hero.invisible > 0) return;

		Megu megu = level.megu();

		//발파 지시: 3턴마다 영웅 위치와 그 근처 한 곳에 3x3. 메구가 폭약을 던지고 3턴 뒤 폭발
		if (turn % 3 == 0){
			int second = hero.pos;
			ArrayList<Integer> candidates = new ArrayList<>();
			for (int c = 0; c < Dungeon.level.length(); c++){
				int d = Dungeon.level.distance(c, hero.pos);
				if (d >= 2 && d <= 3 && level.insideArena(c) && !Dungeon.level.solid[c]) candidates.add(c);
			}
			if (!candidates.isEmpty()) second = Random.element(candidates);
			int[] targets = Dungeon.isChallenged(Challenges.STRONGER_BOSSES) && !candidates.isEmpty()
					? new int[]{hero.pos, second, Random.element(candidates)}
					: new int[]{hero.pos, second};
			for (int t : targets){
				level.addBlast(t, 3, HotSpringBossLevel.OWNER_KASUMI);
				if (megu != null) megu.throwFor(t);
			}
			HotSpringBossLevel.yellAs("kasumi", "order_" + Random.IntRange(1, 3));
			Sample.INSTANCE.play(Assets.Sounds.CHARGEUP, 0.6f, 1.2f);
		}

		//연쇄 발파: 6턴마다 영웅이 있는 가로 또는 세로 한 줄. 바위 턱 쪽(위, 가까운 쪽)부터 2칸씩 차례로 터진다
		if (turn % 6 == 4){
			chainBlast(level, hero.pos);
			HotSpringBossLevel.yellAs("kasumi", "chain");
		}
	}

	private void chainBlast(HotSpringBossLevel level, int target){
		int w = Dungeon.level.width();
		int hx = target % w, hy = target / w;
		ArrayList<Integer> line = new ArrayList<>();
		if (Random.Int(2) == 0){
			//세로줄: 위에서 아래로
			for (int y = HotSpringBossLevel.ARENA_TOP; y <= HotSpringBossLevel.ARENA_BOTTOM; y++){
				line.add(hx + y*w);
			}
		} else {
			//가로줄: 카스미가 있는 쪽 끝에서부터
			int kx = pos % w;
			if (kx <= hx){
				for (int x = HotSpringBossLevel.ARENA_LEFT; x <= HotSpringBossLevel.ARENA_RIGHT; x++) line.add(x + hy*w);
			} else {
				for (int x = HotSpringBossLevel.ARENA_RIGHT; x >= HotSpringBossLevel.ARENA_LEFT; x--) line.add(x + hy*w);
			}
		}
		int i = 0;
		for (int c : line){
			if (!level.insideArena(c) || Dungeon.level.map[c] == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.WALL) continue;
			level.addStrike(c, 2 + i/2, HotSpringBossLevel.DIG, HotSpringBossLevel.OWNER_KASUMI);
			i++;
		}
	}

	//2페이즈 시작: 바위 턱에서 뛰어내린다
	public void descend(){
		HotSpringBossLevel level = level();
		if (level == null) return;
		int center = level.cell(HotSpringBossLevel.CENTER_X, HotSpringBossLevel.CENTER_Y - 4);
		int dest = -1;
		for (int r = 0; r < 6 && dest == -1; r++){
			ArrayList<Integer> options = new ArrayList<>();
			for (int c = 0; c < Dungeon.level.length(); c++){
				if (Dungeon.level.distance(c, center) == r && level.insideArena(c) && Dungeon.level.passable[c]
						&& !Dungeon.level.solid[c] && Actor.findChar(c) == null) options.add(c);
			}
			if (!options.isEmpty()) dest = Random.element(options);
		}
		if (dest == -1) return;
		final int from = pos;
		final int to = dest;
		pos = to;
		Dungeon.level.occupyCell(this);
		if (sprite != null){
			sprite.jump(from, to, new Callback() {
				@Override
				public void call() {
					PixelScene.shake(2, 0.4f);
					CellEmitter.get(to).burst(Speck.factory(Speck.DUST), 6);
				}
			});
		}
		state = HUNTING;
		burrowCd = 3;
		planCd = 2;
		HotSpringBossLevel.yellAs("kasumi", "phase2_kasumi");
		HotSpringBossLevel.yellAs("kasumi", "prefect_hint");
	}

	private boolean burrow(HotSpringBossLevel level, Char hero){
		ArrayList<Integer> options = new ArrayList<>();
		for (int c = 0; c < Dungeon.level.length(); c++){
			if (!level.insideArena(c) || !Dungeon.level.passable[c] || Dungeon.level.solid[c] || Actor.findChar(c) != null) continue;
			int d = Dungeon.level.distance(c, hero.pos);
			if (d >= 3 && d <= 6) options.add(c);
		}
		if (options.isEmpty()) return false;
		int dest = Random.element(options);

		if (Dungeon.level.heroFOV[pos]) CellEmitter.get(pos).burst(Speck.factory(Speck.ROCK), 6);
		Sample.INSTANCE.play(Assets.Sounds.ROCKS);

		//튀어나올 자리를 표시한다
		for (int n : PathFinder.NEIGHBOURS9){
			level.addStrike(dest + n, 2, HotSpringBossLevel.DIG, HotSpringBossLevel.OWNER_KASUMI);
		}

		pos = dest;
		Dungeon.level.occupyCell(this);
		invisible++;
		if (sprite != null){
			sprite.place(dest);
			sprite.visible = false;
			sprite.alpha(0f);
		}
		burrowTurns = 1;
		if (Random.Int(2) == 0) HotSpringBossLevel.yellAs("kasumi", "burrow");
		return true;
	}

	private void emerge(){
		invisible = Math.max(0, invisible-1);
		if (sprite != null){
			sprite.alpha(1f);
			sprite.visible = Dungeon.level.heroFOV[pos];
			sprite.place(pos);
			if (Dungeon.level.heroFOV[pos]) CellEmitter.get(pos).burst(Speck.factory(Speck.ROCK), 8);
		}
		PixelScene.shake(2, 0.3f);
	}

	private void digPlan(HotSpringBossLevel level, int target){
		int w = Dungeon.level.width();
		int hx = target % w, hy = target / w;
		Megu megu = level.megu();

		ArrayList<Integer> path = new ArrayList<>();
		//가로 선
		int left = hx - Random.IntRange(2, 4), right = hx + Random.IntRange(2, 4);
		for (int x = left; x <= right; x++) path.add(x + hy*w);
		//한쪽 끝에서 세로로 꺾인다
		int bendX = Random.Int(2) == 0 ? left : right;
		int dir = Random.Int(2) == 0 ? -1 : 1;
		int len = Random.IntRange(3, 5);
		for (int k = 1; k <= len; k++) path.add(bendX + (hy + dir*k)*w);

		for (int c : path){
			if (!level.insideArena(c)) continue;
			//메구가 있는 곳은 피해서 그린다
			if (megu != null && Dungeon.level.distance(c, megu.pos) <= 1) continue;
			level.addStrike(c, 2, HotSpringBossLevel.DIG, HotSpringBossLevel.OWNER_KASUMI);
		}
		HotSpringBossLevel.yellAs("kasumi", "plan");
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP, 0.6f, 1.2f);
	}

	private void rockfall(HotSpringBossLevel level){
		int w = Dungeon.level.width();
		for (int c = 0; c < Dungeon.level.length(); c++){
			if (!level.insideArena(c) || Dungeon.level.solid[c]) continue;
			int band = ((c % w) - HotSpringBossLevel.ARENA_LEFT) / 3;
			if (band % 2 == rockParity) level.addStrike(c, 2, HotSpringBossLevel.ROCK, HotSpringBossLevel.OWNER_KASUMI);
		}
		rockParity = 1 - rockParity;
		HotSpringBossLevel.yellAs("kasumi", "rockfall");
		Sample.INSTANCE.play(Assets.Sounds.ROCKS, 0.6f, 0.8f);
	}

	public void bicker(){
		if (burrowTurns >= 0) return;
		bickerTurns = 1;
	}

	public void enrage(){
		enraged = true;
		burrowCd = Math.min(burrowCd, 2);
		rockCd = 1;
		HotSpringBossLevel.yellAs("kasumi", "enrage_kasumi");
		HotSpringBossLevel.yellAs("kasumi", "prefect_hint_2");
	}

	@Override
	public boolean isInvulnerable(Class effect) {
		return onLedge() || burrowTurns >= 0 || super.isInvulnerable(effect);
	}

	@Override
	public void damage(int dmg, Object src) {
		if (onLedge()){
			if (sprite != null) sprite.showStatus(CharSprite.NEUTRAL, Messages.get(this, "out_of_reach"));
			return;
		}
		if (BossHealthBar.isAssigned()) BossHealthBar.assignBoss(this);

		int preHP = HP;
		super.damage(dmg, src);
		int dmgTaken = preHP - HP;
		if (dmgTaken > 0) {
			LockedFloor lock = Dungeon.hero.buff(LockedFloor.class);
			if (lock != null && !isImmune(src.getClass()) && !isInvulnerable(src.getClass())){
				if (Dungeon.isChallenged(Challenges.STRONGER_BOSSES))   lock.addTime(dmgTaken/2f);
				else                                                    lock.addTime(dmgTaken);
			}
		}
	}

	@Override
	protected boolean getCloser(int target) {
		if (onLedge() || burrowTurns >= 0) return false;
		return super.getCloser(target);
	}

	@Override
	protected boolean getFurther(int target) {
		if (onLedge() || burrowTurns >= 0) return false;
		return super.getFurther(target);
	}

	@Override
	public void beckon(int cell) {
		if (onLedge()) return;
		super.beckon(cell);
	}

	@Override
	public void die( Object cause ) {
		super.die( cause );
		HotSpringBossLevel.yellAs("kasumi", "defeated_kasumi");
		HotSpringBossLevel level = level();
		if (level != null) level.bossDown(this);
	}

	@Override
	public String description() {
		String desc = super.description();
		if (onLedge()) desc += "\n\n" + Messages.get(this, "desc_ledge");
		return desc;
	}

	@Override
	public CharSprite sprite() {
		CharSprite s = super.sprite();
		if (burrowTurns >= 0){
			s.visible = false;
			s.alpha(0f);
		}
		return s;
	}

	{
		immunities.add(Sleep.class);

		resistances.add(Terror.class);
		resistances.add(Charm.class);
		resistances.add(Vertigo.class);
	}

	private static final String ENRAGED = "enraged";
	private static final String TURN = "turn";
	private static final String BURROW_CD = "burrow_cd";
	private static final String BURROW_TURNS = "burrow_turns";
	private static final String PLAN_CD = "plan_cd";
	private static final String ROCK_CD = "rock_cd";
	private static final String ROCK_PARITY = "rock_parity";
	private static final String BICKER = "bicker";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(ENRAGED, enraged);
		bundle.put(TURN, turn);
		bundle.put(BURROW_CD, burrowCd);
		bundle.put(BURROW_TURNS, burrowTurns);
		bundle.put(PLAN_CD, planCd);
		bundle.put(ROCK_CD, rockCd);
		bundle.put(ROCK_PARITY, rockParity);
		bundle.put(BICKER, bickerTurns);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		enraged = bundle.getBoolean(ENRAGED);
		turn = bundle.getInt(TURN);
		burrowCd = bundle.getInt(BURROW_CD);
		burrowTurns = bundle.getInt(BURROW_TURNS);
		planCd = bundle.getInt(PLAN_CD);
		rockCd = bundle.getInt(ROCK_CD);
		rockParity = bundle.getInt(ROCK_PARITY);
		bickerTurns = bundle.getInt(BICKER);
	}
}
