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
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.levels.HotSpringBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ConeAOE;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MeguSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;

/**
 * 15층 보스: 게헨나 온천개발부 부원 메구.
 *
 * 1페이즈: 체력이 구간에 닿을 때마다 카스미가 굴착기를 가동하고, 가동 중에는 "굴착 열중" 상태라 피해를 받지 않는다 (DM-300의 과충전 자리).
 *          가동 중인 굴착기가 부서지면 잠시 지쳐 느려진다. 마지막 굴착기가 부서지면 2페이즈.
 * 화염방사: 가까이 있는 영웅 쪽으로 부채꼴 3칸, 1턴 예고. 굴착기와 카스미에게도 맞는다.
 * 2페이즈부터: 화염 돌진 (일직선 4칸, 1턴 예고), 영웅 위치에 직접 폭약 (3x3, 2턴 예고).
 * 3페이즈(카스미가 먼저 쓰러짐): 안전지대 4칸만 남기고 동굴 전체에 폭약 (3턴 예고), 이후 패턴 주기가 짧아진다.
 */
public class Megu extends Mob {

	{
		//임시 스프라이트
		spriteClass = MeguSprite.class;

		HP = HT = Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 260 : 200;
		EXP = 15;
		defenseSkill = 12;

		properties.add(Property.BOSS);

		state = HUNTING;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 10, 16 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 20;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 6);
	}

	public int rigsActivated = 0;
	public boolean charged = false;
	public boolean enraged = false;

	private int flameCd = 3;
	private int dashCd = 4;
	private int bombCd = 2;
	private int grandCd = -1;
	private int bickerTurns = 0;
	private int[] dashCells = null;
	private boolean introDone = false;

	public int totalRigs(){
		return Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 3 : 2;
	}

	private HotSpringBossLevel level(){
		return Dungeon.level instanceof HotSpringBossLevel ? (HotSpringBossLevel) Dungeon.level : null;
	}

	private int phase(){
		HotSpringBossLevel l = level();
		return l == null ? HotSpringBossLevel.PHASE_NONE : l.phase;
	}

	@Override
	protected boolean act() {
		if (!BossHealthBar.isAssigned()){
			BossHealthBar.assignBoss(this);
		}

		if (paralysed > 0){
			return super.act();
		}

		HotSpringBossLevel level = level();
		if (level == null) return super.act();

		if (bickerTurns > 0){
			bickerTurns--;
			sprite.showStatus(CharSprite.WARNING, Messages.get(this, "bicker"));
			spend(TICK);
			return true;
		}

		//예고해 둔 화염 돌진
		if (dashCells != null){
			performDash();
			spend(TICK);
			return true;
		}

		if (flameCd > 0) flameCd--;
		if (dashCd > 0) dashCd--;
		if (bombCd > 0) bombCd--;
		if (grandCd > 0) grandCd--;

		Char hero = Dungeon.hero;
		if (hero == null || !hero.isAlive() || hero.invisible > 0){
			return super.act();
		}

		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()){
			fieldOfView = new boolean[Dungeon.level.length()];
		}
		Dungeon.level.updateFieldOfView( this, fieldOfView );
		boolean sees = fieldOfView[hero.pos];

		state = HUNTING;
		enemy = hero;
		int dist = Dungeon.level.distance(pos, hero.pos);
		int phase = level.phase;

		//폭주: 동굴 전체 폭파
		if (enraged && grandCd == 0){
			grandBlast(level);
			grandCd = 15;
			spend(TICK);
			return true;
		}

		//화염방사
		if (flameCd == 0 && sees && dist <= 3){
			flamethrower(level, hero.pos);
			flameCd = enraged ? 3 : 5;
			spend(TICK);
			return true;
		}

		if (phase >= HotSpringBossLevel.PHASE_2){
			//화염 돌진
			if (dashCd == 0 && sees && dist >= 2 && dist <= 5){
				if (prepareDash(hero.pos)){
					dashCd = enraged ? 4 : 7;
					spend(TICK);
					return true;
				}
			}
			//영웅 위치에 직접 폭약
			if (bombCd == 0 && sees && dist >= 2){
				throwBomb(level, hero.pos);
				level.addBlast(hero.pos, 2, HotSpringBossLevel.OWNER_MEGU);
				bombCd = enraged ? 3 : 4;
				spend(TICK);
				return true;
			}
		}

		return super.act();
	}

	private void flamethrower(HotSpringBossLevel level, int target){
		ConeAOE cone = new ConeAOE(new Ballistica(pos, target, Ballistica.WONT_STOP), 3, 70, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID);
		for (int c : cone.cells){
			if (c != pos) level.addStrike(c, 1, HotSpringBossLevel.FLAME, HotSpringBossLevel.OWNER_MEGU);
		}
		sprite.turnTo(pos, target);
		sprite.emitter().burst(FlameParticle.FACTORY, 6);
		Sample.INSTANCE.play(Assets.Sounds.BURNING, 0.7f, 1.3f);
		if (Random.Int(3) == 0) HotSpringBossLevel.yellAs("megu", "flame_" + Random.IntRange(1, 3));
	}

	private boolean prepareDash(int target){
		Ballistica path = new Ballistica(pos, target, Ballistica.STOP_SOLID);
		int end = Math.min(path.dist, 4);
		if (end < 1) return false;
		ArrayList<Integer> cells = new ArrayList<>(path.subPath(1, end));
		if (cells.isEmpty()) return false;
		dashCells = new int[cells.size()];
		for (int i = 0; i < cells.size(); i++){
			dashCells[i] = cells.get(i);
			GameScene.targetedCell(dashCells[i], HotSpringBossLevel.FLAME_COLOR, 1);
		}
		sprite.turnTo(pos, target);
		sprite.emitter().burst(FlameParticle.FACTORY, 10);
		HotSpringBossLevel.yellAs("megu", "dash");
		return true;
	}

	private void performDash(){
		HotSpringBossLevel level = level();
		int[] cells = dashCells;
		dashCells = null;
		if (level == null) return;

		HashSet<Char> hit = new HashSet<>();
		int dest = pos;
		for (int c : cells){
			if (Dungeon.level.solid[c]) break;
			if (Dungeon.level.heroFOV[c]) CellEmitter.get(c).burst(FlameParticle.FACTORY, 8);
			Char ch = Actor.findChar(c);
			if (ch != null && ch != this){
				level.hitChar(ch, HotSpringBossLevel.FLAME, HotSpringBossLevel.OWNER_MEGU, hit);
			} else if (ch == null && Dungeon.level.passable[c]){
				dest = c;
			}
		}
		Sample.INSTANCE.play(Assets.Sounds.BURNING);
		if (dest != pos){
			int from = pos;
			move(dest, false);
			if (sprite != null) sprite.move(from, dest);
		}
	}

	private void throwBomb(HotSpringBossLevel level, int target){
		if (sprite != null && sprite.parent != null && (sprite.visible || Dungeon.level.heroFOV[target])){
			((MissileSprite) sprite.parent.recycle(MissileSprite.class)).reset(sprite, target, new Bomb(), new Callback() {
				@Override
				public void call() {
				}
			});
		}
	}

	//카스미의 발파 지시에 맞춰 폭약을 던지는 동작
	public void throwFor(int target){
		HotSpringBossLevel level = level();
		if (level != null) throwBomb(level, target);
	}

	private void grandBlast(HotSpringBossLevel level){
		Char hero = Dungeon.hero;
		HashSet<Integer> safe = new HashSet<>();
		ArrayList<Integer> near = new ArrayList<>();
		ArrayList<Integer> all = new ArrayList<>();
		for (int c = 0; c < Dungeon.level.length(); c++){
			if (!level.insideArena(c) || Dungeon.level.solid[c]) continue;
			all.add(c);
			if (Dungeon.level.distance(c, hero.pos) <= 2 && c != pos) near.add(c);
		}
		if (!near.isEmpty()) safe.add(Random.element(near));
		while (safe.size() < 4 && safe.size() < all.size()){
			safe.add(Random.element(all));
		}
		for (int c : all){
			if (!safe.contains(c)) level.addStrike(c, 3, HotSpringBossLevel.BLAST, HotSpringBossLevel.OWNER_MEGU);
		}
		HotSpringBossLevel.yellAs("megu", "grand");
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP, 1f, 0.8f);
	}

	@Override
	public void notice() {
		super.notice();
		if (!introDone) {
			introDone = true;
			BossHealthBar.assignBoss(this);
			HotSpringBossLevel.yellAs("kasumi", "intro_kasumi");
			HotSpringBossLevel.yellAs("megu", "intro_megu");
			for (Char ch : Actor.chars()){
				if (ch instanceof DriedRose.GhostHero){
					((DriedRose.GhostHero) ch).sayBoss();
				}
			}
		}
	}

	public void bicker(){
		bickerTurns = 1;
		dashCells = null;
	}

	public void enrage(){
		enraged = true;
		charged = false;
		grandCd = 1;
		flameCd = Math.min(flameCd, 2);
		HotSpringBossLevel.yellAs("megu", "enrage_megu");
	}

	public void loseCharge(){
		charged = false;
		if (sprite != null) sprite.resetColor();
		Buff.affect(this, Slow.class, 3f);
		if (rigsActivated < totalRigs()){
			HotSpringBossLevel.yellAs("megu", "rig_lost");
		}
	}

	private boolean invulnWarned = false;

	@Override
	public boolean isInvulnerable(Class effect) {
		if (charged && !invulnWarned){
			invulnWarned = true;
			GLog.w(Messages.get(this, "charged_hint"));
		}
		return charged || super.isInvulnerable(effect);
	}

	@Override
	public void damage(int dmg, Object src) {
		if (phase() >= HotSpringBossLevel.PHASE_2 && BossHealthBar.isAssigned()){
			BossHealthBar.assignBoss(this);
		}

		int preHP = HP;
		super.damage(dmg, src);
		if (isInvulnerable(src.getClass())){
			return;
		}

		int dmgTaken = preHP - HP;
		if (dmgTaken > 0) {
			LockedFloor lock = Dungeon.hero.buff(LockedFloor.class);
			if (lock != null && !isImmune(src.getClass())){
				if (Dungeon.isChallenged(Challenges.STRONGER_BOSSES))   lock.addTime(dmgTaken/2f);
				else                                                    lock.addTime(dmgTaken);
			}
		}

		//1페이즈: 체력 구간마다 굴착기 가동 (100% ~ 50% 사이를 균등하게 나눔)
		if (phase() == HotSpringBossLevel.PHASE_1 && rigsActivated < totalRigs()){
			int threshold = HT - (HT/2) * (rigsActivated+1) / totalRigs();
			if (HP <= threshold){
				HP = threshold;
				startCharge();
			}
		}
	}

	private void startCharge(){
		charged = true;
		rigsActivated++;
		HotSpringBossLevel level = level();
		if (level != null) level.activateRig();
		if (sprite != null){
			sprite.showStatus(CharSprite.POSITIVE, Messages.get(this, "invulnerable"));
			sprite.tint(1f, 0.5f, 0.2f, 0.4f);
		}
		HotSpringBossLevel.yellAs("megu", "charged");
		dashCells = null;
	}

	@Override
	public boolean isAlive() {
		//1페이즈에는 굴착기를 모두 가동하기 전까지 쓰러지지 않는다
		return super.isAlive() || (phase() == HotSpringBossLevel.PHASE_1 && rigsActivated < totalRigs());
	}

	@Override
	public void die( Object cause ) {
		super.die( cause );
		HotSpringBossLevel.yellAs("megu", "defeated_megu");
		HotSpringBossLevel level = level();
		if (level != null) level.bossDown(this);
	}

	@Override
	public CharSprite sprite() {
		CharSprite s = super.sprite();
		if (charged) s.tint(1f, 0.5f, 0.2f, 0.4f);
		return s;
	}

	@Override
	public String description() {
		String desc = super.description();
		if (charged) {
			desc += "\n\n" + Messages.get(this, "desc_charged");
		}
		return desc;
	}

	{
		immunities.add(Sleep.class);
		immunities.add(Burning.class);
		immunities.add(Fire.class);

		resistances.add(Terror.class);
		resistances.add(Charm.class);
		resistances.add(Vertigo.class);
	}

	private static final String RIGS_ACTIVATED = "rigs_activated";
	private static final String CHARGED = "charged";
	private static final String ENRAGED = "enraged";
	private static final String FLAME_CD = "flame_cd";
	private static final String DASH_CD = "dash_cd";
	private static final String BOMB_CD = "bomb_cd";
	private static final String GRAND_CD = "grand_cd";
	private static final String BICKER = "bicker";
	private static final String DASH_CELLS = "dash_cells";
	private static final String INTRO = "intro";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(RIGS_ACTIVATED, rigsActivated);
		bundle.put(CHARGED, charged);
		bundle.put(ENRAGED, enraged);
		bundle.put(FLAME_CD, flameCd);
		bundle.put(DASH_CD, dashCd);
		bundle.put(BOMB_CD, bombCd);
		bundle.put(GRAND_CD, grandCd);
		bundle.put(BICKER, bickerTurns);
		if (dashCells != null) bundle.put(DASH_CELLS, dashCells);
		bundle.put(INTRO, introDone);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		rigsActivated = bundle.getInt(RIGS_ACTIVATED);
		charged = bundle.getBoolean(CHARGED);
		enraged = bundle.getBoolean(ENRAGED);
		flameCd = bundle.getInt(FLAME_CD);
		dashCd = bundle.getInt(DASH_CD);
		bombCd = bundle.getInt(BOMB_CD);
		grandCd = bundle.getInt(GRAND_CD);
		bickerTurns = bundle.getInt(BICKER);
		dashCells = bundle.contains(DASH_CELLS) ? bundle.getIntArray(DASH_CELLS) : null;
		introDone = bundle.getBoolean(INTRO);
		if (introDone) BossHealthBar.assignBoss(this);
	}
}
