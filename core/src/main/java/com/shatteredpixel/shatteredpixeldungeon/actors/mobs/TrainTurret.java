/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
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
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.watabou.noosa.Camera;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corruption;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Drowsy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.TengusMask;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.LloydsBeacon;
import com.shatteredpixel.shatteredpixeldungeon.levels.TrainBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.TrainTurretSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;

/**
 * 10층 마지막 페이즈 보스: 히카리와 노조미가 올라탄 열차 포탑.
 * 지붕 맨 윗줄의 레일 위에 있으며, 직접 공격하지 않고 4가지 패턴을 번갈아 쓴다.
 *
 * 1. 기관총 난사: 매 턴 영웅이 있는 칸을 표시하고 1턴 뒤 사격 (4턴)
 * 2. 로켓 폭격: 영웅 위치와 주변에 3x3 로켓, 2턴 뒤 폭발 (3턴)
 * 3. 횡이동 사격: 레일 한쪽 끝에서 1타일씩 이동하며 매 턴 세로줄 2개(1·3번째, 2·4번째...)를 1턴 전에 표시하고 사격.
 *    두 줄 사이 1칸은 안전하고, 사격이 지나간 뒤쪽에 있으면 2턴마다 로켓이 떨어진다
 * 4. 피날레: 포탑이 레일 위에서 춤추듯 흔들리며 기관총과 로켓을 박자에 맞춰 퍼붓고, 히카리와 노조미가 매 턴 영웅을 놀린다 (8턴).
 *    마지막 턴에는 안전지대 몇 칸만 남기고 지붕 전체를 폭격한다. 체력 절반 이하부터 기관총 난사 대신 사용
 *
 * 패턴 사이에는 2턴 동안 쉰다.
 */
public class TrainTurret extends Mob {

	{
		spriteClass = TrainTurretSprite.class;

		HP = HT = Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 300 : 240;
		EXP = 20;
		defenseSkill = 8;

		HUNTING = new Hunting();
		state = HUNTING;

		properties.add(Property.BOSS);
		properties.add(Property.IMMOVABLE);
		properties.add(Property.INORGANIC);

		viewDistance = 12;

		immunities.add( Paralysis.class );
		immunities.add( Frost.class );
		immunities.add( Sleep.class );
		immunities.add( MagicalSleep.class );
		immunities.add( Drowsy.class );
		immunities.add( Terror.class );
		immunities.add( Dread.class );
		immunities.add( Amok.class );
		immunities.add( Charm.class );
		immunities.add( Vertigo.class );
		immunities.add( Roots.class );
		immunities.add( Blindness.class );
		immunities.add( Corruption.class );
		immunities.add( AllyBuff.class );
		immunities.add( Slow.class );
		immunities.add( Cripple.class );
	}

	public static final int MACHINE_GUN = 1;
	public static final int ROCKETS     = 2;
	public static final int STRAFE      = 3;
	public static final int FINALE      = 4;

	//패턴 사이 휴식. 앞 패턴의 예고 공격이 모두 떨어진 뒤부터 센다
	private static final int REST_TURNS = 3;
	//Badder Bosses 챌린지에서는 패턴 사이 휴식이 2턴으로 줄어든다
	private static final int REST_TURNS_STRONGER = 2;

	private static int restTurns(){
		return Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? REST_TURNS_STRONGER : REST_TURNS;
	}

	private int pattern = 0;
	private int patternTurn = 0;
	private int rest = restTurns();
	private int rotation = 0;
	//열차가 붙거나 떨어진 마지막 패턴 순환 (rotation 값)
	private int lastCycle = 0;
	//순환을 마친 뒤 열차가 붙거나 떨어지기를 기다리는 중이면 0 이상 (패턴 공격이 모두 끝난 뒤 지난 턴 수)
	private int cycleDelay = -1;
	private static final String CYCLE_DELAY = "cycle_delay";
	private boolean finaleQueued = false;

	//레일 돌진: 영웅이 레일 위에 올라오면 1턴 뒤 그쪽 끝까지 돌진한다
	private boolean chargePending = false;
	private int chargeDir = 0;

	//횡이동 사격 정보
	private int strafeStart;
	private int strafeDir;
	private int strafeSteps;
	//레일 끝에서 몇 칸 진행했는지. 영웅이 이동 방향 앞쪽으로 가로 3칸 이상 떨어져 있으면 한 턴에 3칸씩 나아간다
	private int strafeOffset;
	private static final int STRAFE_FAST_DIST = 3;
	private static final int STRAFE_FAST_STEP = 3;

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 6);
	}

	@Override
	protected boolean canAttack(Char enemy) {
		return false;
	}

	@Override
	public void notice() {
		super.notice();
		if (!BossHealthBar.isAssigned()) {
			BossHealthBar.assignBoss(this);
		}
		TrainBossLevel.yellAs("nozomi", "turret_notice_nozomi");
		TrainBossLevel.yellAs("hikari", "turret_notice_hikari");
		for (Char ch : Actor.chars()){
			if (ch instanceof DriedRose.GhostHero){
				((DriedRose.GhostHero) ch).sayBoss();
				break;
			}
		}
	}

	@Override
	protected boolean act() {
		if (!BossHealthBar.isAssigned()){
			BossHealthBar.assignBoss(this);
			if (HP <= HT/2) BossHealthBar.bleed(true);
		}
		return super.act();
	}

	//3x3 몸체라 칸마다 피해를 주는 범위 공격이 여러 번 맞지 않도록, 같은 순간 같은 출처의 피해는 한 번만 받는다
	private Object lastDmgSrc = null;
	private float lastDmgTime = -1;

	@Override
	public void damage(int dmg, Object src) {
		if (!Dungeon.level.mobs.contains(this)){
			return;
		}
		if (!(src instanceof Char) && src != null){
			if (src == lastDmgSrc && Actor.now() == lastDmgTime) return;
			lastDmgSrc = src;
			lastDmgTime = Actor.now();
		}

		int beforeHitHP = HP;
		super.damage(dmg, src);
		dmg = beforeHitHP - HP;

		LockedFloor lock = Dungeon.hero.buff(LockedFloor.class);
		if (lock != null && !isImmune(src.getClass()) && !isInvulnerable(src.getClass())){
			if (Dungeon.isChallenged(Challenges.STRONGER_BOSSES))   lock.addTime(2*dmg/3f);
			else                                                    lock.addTime(dmg);
		}

		//체력이 절반 아래로 떨어지면 다음 패턴은 피날레
		if (HP > 0 && HP <= HT/2 && beforeHitHP > HT/2){
			finaleQueued = true;
			BossHealthBar.bleed(true);
			TrainBossLevel.yellAs("nozomi", "turret_half");
		}
	}

	@Override
	public void die( Object cause ) {
		if (Dungeon.hero.subClass == HeroSubClass.NONE) {
			Dungeon.level.drop( new TengusMask(), pos ).sprite.drop();
		}

		GameScene.bossSlain();
		super.die( cause );

		TrainBossLevel.yellAs("nozomi", "turret_defeated_nozomi");
		TrainBossLevel.yellAs("hikari", "turret_defeated_hikari");

		Badges.validateBossSlain();
		if (Statistics.qualifiedForBossChallengeBadge){
			Badges.validateBossChallengeCompleted();
		}
		Statistics.scoreAlert(2000, "boss");
		Statistics.bossScores[1] += 2000;

		LloydsBeacon beacon = Dungeon.hero.belongings.getItem(LloydsBeacon.class);
		if (beacon != null) {
			beacon.upgrade();
		}

		if (Dungeon.level instanceof TrainBossLevel){
			((TrainBossLevel) Dungeon.level).queueProgress();
		}
	}

	//*****************
	// 패턴
	//*****************

	private TrainBossLevel level(){
		return (TrainBossLevel) Dungeon.level;
	}

	private int width(){
		return Dungeon.level.width();
	}

	private int nextPattern(){
		if (finaleQueued){
			finaleQueued = false;
			return FINALE;
		}
		//체력이 절반 이하면 기관총 난사 자리를 피날레가 대신한다
		int[] order = enraged()
				? new int[]{FINALE, ROCKETS, STRAFE}
				: new int[]{MACHINE_GUN, ROCKETS, STRAFE};
		return order[rotation++ % order.length];
	}

	//열차가 움직이는 동안 영웅은 한 턴을 날린다
	private void freezeHero(){
		Dungeon.hero.interrupt();
		Dungeon.hero.spend(TICK);
	}

	//패턴 3개(한 순환)를 마칠 때마다 두 열차가 붙거나 떨어진다
	private void onPatternEnded(){
		if (rotation > 0 && rotation % 3 == 0 && rotation != lastCycle){
			lastCycle = rotation;
			//패턴이 완전히 끝난 다음 턴에 열차가 움직인다
			cycleDelay = 0;
		}
	}

	private void announce(int p){
		switch (p){
			case MACHINE_GUN:
				TrainBossLevel.yellAs("nozomi", "turret_mg");
				break;
			case ROCKETS:
				TrainBossLevel.yellAs("hikari", "turret_rockets");
				break;
			case STRAFE:
				TrainBossLevel.yellAs("nozomi", "turret_strafe");
				break;
			case FINALE:
				TrainBossLevel.yellAs("hikari", "turret_finale_hikari");
				TrainBossLevel.yellAs("nozomi", "turret_finale_nozomi");
				break;
		}
		if (sprite != null) sprite.showAlert();
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
	}

	private boolean targetValid(){
		return Dungeon.hero != null && Dungeon.hero.isAlive() && level().insideRoof(Dungeon.hero.pos);
	}

	//기관총: 영웅 칸, 그리고 주변 8칸 중 무작위 한 칸을 노려 포탑에서 각 칸까지 일직선 전체를 1턴 뒤 사격
	private void machineGunShot(){
		if (!targetValid()) return;
		lineShot(Dungeon.hero.pos);

		int extra = -1;
		for (int tries = 0; tries < 20; tries++){
			int c = Dungeon.hero.pos + PathFinder.NEIGHBOURS8[Random.Int(PathFinder.NEIGHBOURS8.length)];
			if (c != pos && level().insideRoof(c) && !Dungeon.level.solid[c]) { extra = c; break; }
		}
		if (extra != -1) lineShot(extra);
	}

	//스프라이트에 기관총/로켓 발사 동작을 재생한다
	public void playFire(boolean rocket){
		if (sprite instanceof TrainTurretSprite){
			if (rocket) ((TrainTurretSprite) sprite).fireRocket();
			else        ((TrainTurretSprite) sprite).fireGun();
		}
	}

	private void lineShot(int target){
		if (target == pos) return;
		Ballistica line = new Ballistica(pos, target, Ballistica.STOP_TARGET);
		for (int c : line.subPath(1, line.dist)){
			if (level().insideRoof(c)) level().addStrike(c, 1, TrainBossLevel.BULLET_LINE);
		}
	}

	//로켓: 영웅 근처 range 이내 무작위 칸에 3x3, 2턴 뒤 폭발
	private void rocket(int minRange, int maxRange){
		if (!targetValid()) return;
		playFire(true);
		int hx = Dungeon.hero.pos % width();
		int hy = Dungeon.hero.pos / width();
		int target = Dungeon.hero.pos;
		for (int tries = 0; tries < 20; tries++){
			int x = hx + Random.IntRange(-maxRange, maxRange);
			int y = hy + Random.IntRange(-maxRange, maxRange);
			int c = x + y*width();
			int d = Math.max(Math.abs(x-hx), Math.abs(y-hy));
			if (d >= minRange && d <= maxRange && level().insideLowerRoof(c)){
				target = c;
				break;
			}
		}
		level().addBlast(target, 2);
	}

	//융단 폭격: 지붕 곳곳의 무작위 위치에 3x3 로켓을 여러 발 떨어뜨린다. 폭발 범위는 겹칠 수 있지만 중심 칸은 모두 다르다.
	//첫 발은 반드시 영웅이 서 있는 칸을 덮고, 영웅에게서 2칸 안에 안전한 칸이 하나 이상 남도록 배치한다.
	//2턴 뒤 폭발하므로 항상 피할 수 있다.
	private static final int CARPET_ROCKETS = 7;
	//체력이 절반 이하일 때 (강화)
	private static final int CARPET_ROCKETS_ENRAGED = 12;

	//체력이 절반 이하면 로켓 폭격과 횡이동 사격이 강화된다
	private boolean enraged(){
		return HP <= HT/2;
	}

	private void carpetBombing(){
		if (!targetValid()) return;
		playFire(true);
		int hx = Dungeon.hero.pos % width();
		int hy = Dungeon.hero.pos / width();

		int left = TrainBossLevel.ROOF_LEFT, right = TrainBossLevel.ROOF_RIGHT;
		//로켓은 아래쪽 열차 지붕에만 떨어진다
		int top = level().rocketTop(), bottom = level().lowerRoofBottom();

		ArrayList<int[]> centers = new ArrayList<>();
		//첫 발: 영웅 위치가 로켓의 중심이나 가장자리에 오도록
		for (int tries = 0; tries < 20; tries++){
			int x = hx + Random.IntRange(-1, 1);
			int y = hy + Random.IntRange(-1, 1);
			if (x < left || x > right || y < top || y > bottom) continue;
			centers.add(snapCenter(x, y));
			break;
		}
		if (centers.isEmpty()) centers.add(new int[]{hx, Math.max(hy, top)});

		int count = enraged() ? CARPET_ROCKETS_ENRAGED : CARPET_ROCKETS;
		for (int tries = 0; tries < 300 && centers.size() < count; tries++){
			int[] snapped = snapCenter(Random.IntRange(left, right), Random.IntRange(top, bottom));
			int x = snapped[0], y = snapped[1];
			//폭발 범위는 겹쳐도 되지만, 중심 칸은 겹치지 않게
			boolean sameCenter = false;
			for (int[] c : centers){
				if (c[0] == x && c[1] == y) { sameCenter = true; break; }
			}
			if (sameCenter) continue;
			centers.add(new int[]{x, y});
			if (!hasEscape(centers, hx, hy)) centers.remove(centers.size()-1);
		}

		for (int[] c : centers){
			level().addBlast(c[0] + c[1]*width(), 2);
		}
	}

	//실제로 폭발이 일어날 중심 (낭떠러지 줄에 고른 중심은 로켓이 떨어지는 가장 가까운 줄로 옮겨진다)
	private int[] snapCenter(int x, int y){
		int c = level().blastCenter(x + y*width());
		return new int[]{c % width(), c / width()};
	}

	private static boolean covered(ArrayList<int[]> centers, int x, int y){
		for (int[] c : centers){
			if (Math.abs(c[0]-x) <= 1 && Math.abs(c[1]-y) <= 1) return true;
		}
		return false;
	}

	//영웅에게서 2칸 안(대각선 포함)에 폭격을 받지 않는 빈 칸이 있는가
	private boolean hasEscape(ArrayList<int[]> centers, int hx, int hy){
		for (int dx = -2; dx <= 2; dx++){
			for (int dy = -2; dy <= 2; dy++){
				int x = hx+dx, y = hy+dy;
				if (y <= TrainBossLevel.RAIL_Y) continue; //포탑이 다니는 레일은 제외
				int cell = x + y*width();
				if (!rocketEscape(cell)) continue;
				if (covered(centers, x, y)) continue;
				return true;
			}
		}
		return false;
	}

	private boolean runPattern(){
		switch (pattern){
			case MACHINE_GUN: default:
				machineGunShot();
				return patternTurn >= 3;

			case ROCKETS:
				//2턴마다 융단 폭격, 총 3번
				if (patternTurn % 2 == 0){
					carpetBombing();
					Sample.INSTANCE.play(Assets.Sounds.CHARGEUP, 0.6f, 0.8f);
				}
				return patternTurn >= 4;

			case STRAFE:
				return runStrafe();

			case FINALE:
				return runFinale();
		}
	}

	//*****************
	// 피날레
	//*****************

	private static final int FINALE_LAST_TURN = 7;
	private static final int TAUNT_LINES = 5;
	private static final int MOCK_LINES = 3;

	//다음 도발 대사를 말할 사람 (짝수: 히카리, 홀수: 노조미)
	private int tauntSpeaker = 0;
	//피날레 도중 영웅이 맞았으면 다음 대사는 조롱 대사
	private boolean heroHitMock = false;

	public void onHeroHit(){
		if (pattern == FINALE) heroHitMock = true;
	}

	//박자: 0~3턴은 기관총과 로켓이 번갈아, 4~6턴은 둘 다 매 턴, 7턴은 지붕 전체 대폭격
	private boolean runFinale(){
		int t = patternTurn;
		finaleDance();
		if (t > 0 && t < FINALE_LAST_TURN) finaleTaunt();

		if (t < 4){
			if (t % 2 == 0) finaleGun(t >= 2 ? 3 : 2);
			else            finaleRockets(t >= 2 ? 4 : 3);
		} else if (t < FINALE_LAST_TURN){
			finaleGun(2);
			finaleRockets(2);
		} else {
			grandFinale();
		}
		return t >= FINALE_LAST_TURN;
	}

	//제자리에서 음표를 날린다 (이동하지 않는다)
	private void finaleDance(){
		if (sprite != null){
			sprite.centerEmitter().burst(Speck.factory(Speck.NOTE), 3);
		}
	}

	private void finaleTaunt(){
		String speaker = (tauntSpeaker++ % 2 == 0) ? "hikari" : "nozomi";
		String key = heroHitMock
				? "turret_mock_" + speaker + "_" + Random.IntRange(1, MOCK_LINES)
				: "turret_taunt_" + speaker + "_" + Random.IntRange(1, TAUNT_LINES);
		heroHitMock = false;
		TrainBossLevel.yellAs(speaker, key);
	}

	//영웅이 실제로 설 수 있는 지붕 칸 (낭떠러지, 레일 받침, 포탑 몸체 제외)
	private boolean standable(int c){
		if (c < 0 || c >= Dungeon.level.length()) return false;
		if (c / width() <= TrainBossLevel.RAIL_Y) return false; //포탑이 다니는 레일은 제외
		return level().insideRoof(c) && Dungeon.level.passable[c] && !Dungeon.level.pit[c] && !Dungeon.level.solid[c];
	}

	//로켓을 피할 칸. 영웅이 로켓이 떨어지는 지붕 위에 있으면, 레일 구역으로 올라가는 것 말고도
	//같은 지붕 위에 표시되지 않은 칸이 남아 있어야 한다
	private boolean rocketEscape(int c){
		if (!standable(c)) return false;
		return !level().insideLowerRoof(Dungeon.hero.pos) || level().insideLowerRoof(c);
	}

	//영웅이 radius 걸음 안에 걸어서 닿을 수 있는 설 수 있는 칸들 (낭떠러지를 건너뛰지 않는다)
	private ArrayList<Integer> reachableCells(int radius){
		boolean[] walk = new boolean[Dungeon.level.length()];
		for (int i = 0; i < walk.length; i++){
			walk[i] = Dungeon.level.passable[i] && !Dungeon.level.pit[i];
		}
		PathFinder.buildDistanceMap(Dungeon.hero.pos, walk, radius);
		ArrayList<Integer> cells = new ArrayList<>();
		for (int i = 0; i < walk.length; i++){
			if (PathFinder.distance[i] <= radius && standable(i)) cells.add(i);
		}
		return cells;
	}

	//영웅이 radius 걸음 안에 걸어서 닿을 수 있는 칸 중, delay 턴 뒤 아무 공격도 떨어지지 않는 칸이 하나 이상 있는가
	private boolean hasSafeCell(HashSet<Integer> planned, int delay, int radius){
		for (int c : reachableCells(radius)){
			if (planned.contains(c) || level().struckAt(c, delay)) continue;
			return true;
		}
		return false;
	}

	private ArrayList<Integer> lineCells(int target){
		ArrayList<Integer> cells = new ArrayList<>();
		if (target == pos) return cells;
		Ballistica line = new Ballistica(pos, target, Ballistica.STOP_TARGET);
		for (int c : line.subPath(1, line.dist)){
			if (level().insideRoof(c)) cells.add(c);
		}
		return cells;
	}

	//기관총 여러 줄: 첫 줄은 영웅, 나머지는 영웅 주변 2칸 안. 1턴 뒤 사격하므로 영웅 옆에 안전한 칸을 남긴다
	private void finaleGun(int lines){
		if (!targetValid()) return;
		HashSet<Integer> planned = new HashSet<>();
		ArrayList<ArrayList<Integer>> chosen = new ArrayList<>();
		for (int tries = 0; tries < 30 && chosen.size() < lines; tries++){
			int target = Dungeon.hero.pos;
			if (!chosen.isEmpty()){
				int hx = Dungeon.hero.pos % width(), hy = Dungeon.hero.pos / width();
				target = (hx + Random.IntRange(-2, 2)) + (hy + Random.IntRange(-2, 2))*width();
				if (!level().insideRoof(target) || Dungeon.level.solid[target]) continue;
			}
			ArrayList<Integer> cells = lineCells(target);
			if (cells.isEmpty()) continue;
			HashSet<Integer> next = new HashSet<>(planned);
			next.addAll(cells);
			//1걸음 안에, 이 사격(1턴 뒤)과 이미 예고된 공격(1·2턴 뒤)을 모두 피할 수 있는 칸이 있어야 한다
			boolean escape = false;
			for (int c : reachableCells(1)){
				if (next.contains(c) || level().struckAt(c, 1) || level().struckAt(c, 2)) continue;
				escape = true;
				break;
			}
			if (!escape) continue;
			planned = next;
			chosen.add(cells);
		}
		for (ArrayList<Integer> cells : chosen){
			for (int c : cells) level().addStrike(c, 1, TrainBossLevel.BULLET_LINE);
		}
		if (!chosen.isEmpty()) Sample.INSTANCE.play(Assets.Sounds.HIT_CRUSH, 0.6f, 1.8f);
	}

	//로켓 여러 발: 첫 발은 영웅 바로 근처, 나머지는 3칸 안. 1턴 뒤 폭발한다. 영웅 칸은 폭발 중심이 되지 않고, 1칸 안에 안전한 칸을 남긴다
	private void finaleRockets(int count){
		if (!targetValid()) return;
		playFire(true);
		int hx = Dungeon.hero.pos % width(), hy = Dungeon.hero.pos / width();
		HashSet<Integer> planned = new HashSet<>();
		ArrayList<Integer> centers = new ArrayList<>();
		for (int tries = 0; tries < 40 && centers.size() < count; tries++){
			int r = centers.isEmpty() ? 1 : 3;
			int x = hx + Random.IntRange(-r, r), y = hy + Random.IntRange(-r, r);
			int center = x + y*width();
			if (center == Dungeon.hero.pos || !level().insideLowerRoof(center) || centers.contains(center)) continue;
			HashSet<Integer> next = new HashSet<>(planned);
			for (int i : PathFinder.NEIGHBOURS9){
				if (level().insideLowerRoof(center + i)) next.add(center + i);
			}
			//1걸음 안에, 이 로켓(1턴 뒤)과 함께 쏘는 기관총(2턴 뒤)을 모두 피할 수 있는 칸이 있어야 한다
			boolean escape = false;
			for (int c : reachableCells(1)){
				if (!rocketEscape(c) || next.contains(c) || level().struckAt(c, 1) || level().struckAt(c, 2)) continue;
				escape = true;
				break;
			}
			if (!escape) continue;
			planned = next;
			centers.add(center);
		}
		for (int c : centers) level().addBlast(c, 1);
		if (!centers.isEmpty()) Sample.INSTANCE.play(Assets.Sounds.CHARGEUP, 0.6f, 0.8f);
	}

	//마지막 턴: 안전지대 몇 칸(하나는 영웅에게서 2칸 안)만 남기고 지붕 전체에 로켓, 2턴 뒤 폭발
	private void grandFinale(){
		playFire(true);
		HashSet<Integer> safe = new HashSet<>();
		int left = TrainBossLevel.ROOF_LEFT, right = TrainBossLevel.ROOF_RIGHT;
		//로켓은 아래쪽 열차 지붕에만 떨어진다
		int top = level().rocketTop(), bottom = level().lowerRoofBottom();

		if (targetValid()){
			//영웅이 2걸음 안에 실제로 걸어갈 수 있는 칸 중 하나는 반드시 안전지대로 남긴다
			ArrayList<Integer> near = new ArrayList<>();
			for (int c : reachableCells(2)){
				if (!rocketEscape(c) || level().struckAt(c, 2)) continue;
				near.add(c);
			}
			if (near.isEmpty()) near = reachableCells(2);
			if (!near.isEmpty()) safe.add(Random.element(near));
		}
		//나머지 안전지대는 지붕 곳곳에
		for (int tries = 0; tries < 50 && safe.size() < 4; tries++){
			int c = Random.IntRange(left, right) + Random.IntRange(top, bottom)*width();
			if (!standable(c) || level().struckAt(c, 2)) continue;
			safe.add(c);
		}

		//3칸 간격 격자로 3x3 로켓을 깔아 아래쪽 열차 지붕 전체를 덮는다
		for (int y = top + 1; y <= bottom + 1; y += 3){
			for (int x = left + 1; ; x += 3){
				int cx = Math.min(x, right);
				int cy = Math.min(y, bottom);
				level().addBlastExcept(cx + cy*width(), 2, safe);
				if (cx >= right - 1) break;
			}
		}

		TrainBossLevel.yellAs("hikari", "turret_grand_hikari");
		TrainBossLevel.yellAs("nozomi", "turret_grand_nozomi");
		Camera.main.shake(2, 0.6f);
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP, 1f, 0.6f);
		if (sprite != null) sprite.centerEmitter().burst(Speck.factory(Speck.NOTE), 8);
	}

	//레일 끝에서 1타일씩 이동하며, 매 턴 두 줄(사이 1칸은 안전)을 1턴 전에 표시하고 사격한다.
	//사격이 지나간 뒤쪽에 있으면 2턴마다 로켓이 떨어진다.
	private boolean runStrafe(){
		int left = TrainBossLevel.ROOF_LEFT;
		int right = TrainBossLevel.ROOF_RIGHT;

		if (patternTurn == 0){
			//가까운 쪽 끝에서 먼 쪽 끝으로 이동한다
			int x = pos % width();
			if (x - left <= right - x){
				strafeStart = left;
				strafeDir = 1;
			} else {
				strafeStart = right;
				strafeDir = -1;
			}
			strafeSteps = (right - left + 1) - 2;
			strafeOffset = 0;
		} else {
			int step = 1;
			//영웅이 이동 방향 앞쪽으로 가로 3칸 이상 떨어져 있으면 3배로 빠르게 나아간다
			if (targetValid() && (Dungeon.hero.pos % width() - pos % width()) * strafeDir >= STRAFE_FAST_DIST){
				step = STRAFE_FAST_STEP;
			}
			strafeOffset = Math.min(strafeOffset + step, strafeSteps - 1);
		}

		int k = strafeOffset;
		int trailing = strafeStart + strafeDir*k;
		int leading = trailing + strafeDir*2;

		slideTo(trailing + strafeDir);
		markColumn(trailing, 1);
		markColumn(leading, 1);
		//강화: 두 줄 바깥쪽으로 한 줄씩 더 사격한다 (가운데 1칸은 그대로 안전)
		if (enraged()){
			markColumn(trailing - strafeDir, 1);
			markColumn(leading + strafeDir, 1);
		}

		//사격이 지나간 뒤쪽에 숨어 있으면 로켓으로 견제
		if (patternTurn > 0 && patternTurn % 2 == 0 && targetValid()){
			int hx = Dungeon.hero.pos % width();
			if ((hx - trailing) * strafeDir < 0){
				rocket(0, 0);
				Sample.INSTANCE.play(Assets.Sounds.CHARGEUP, 0.6f, 0.8f);
			}
		}

		return strafeOffset >= strafeSteps - 1;
	}

	private void markColumn(int x, int turns){
		if (x < TrainBossLevel.ROOF_LEFT || x > TrainBossLevel.ROOF_RIGHT) return;
		for (int y = TrainBossLevel.RAIL_Y; y <= TrainBossLevel.ROOF_BOTTOM; y++){
			level().addStrike(x + y*width(), turns, TrainBossLevel.BULLET);
		}
	}

	//레일을 따라 이동한다. 길을 막는 캐릭터는 치이고 포탑은 그 앞에서 멈춘다
	private void slideTo(int x){
		int y = TrainBossLevel.RAIL_Y;
		int cur = pos % width();
		if (x == cur) return;
		int dir = x > cur ? 1 : -1;

		int dest = pos;
		for (int cx = cur + dir; ; cx += dir){
			int c = cx + y*width();
			//3x3 몸체의 앞쪽 끝이 닿는 칸까지 비어 있어야 한다
			Char ch = null;
			for (int dy = -1; dy <= 1 && ch == null; dy++){
				for (int lx = 0; lx <= 1 && ch == null; lx++){
					int cc = c + lx*dir + dy*width();
					if (cc < 0 || cc >= Dungeon.level.length()) continue;
					Char found = Actor.findChar(cc);
					if (found != this) ch = found;
				}
			}
			if (ch != null){
				int dmg = Random.NormalIntRange(8, 12);
				ch.damage(dmg, new RailRam());
				if (ch == Dungeon.hero){
					Statistics.qualifiedForBossChallengeBadge = false;
					Dungeon.hero.interrupt();
				}
				break;
			}
			dest = c;
			if (cx == x) break;
		}

		if (dest != pos){
			int oldPos = pos;
			pos = dest;
			Dungeon.level.occupyCell(this);
			Dungeon.level.buildFlagMaps();
			if (sprite != null){
				sprite.interruptMotion();
				Actor.add(new Pushing(this, oldPos, dest));
			}
		}
	}

	private boolean heroOnRail(){
		return targetValid() && Dungeon.hero.pos / width() == TrainBossLevel.RAIL_Y;
	}

	//레일 구역: 레일 받침 줄, 레일 줄, 레일 바로 아래 줄 (지붕 양 끝까지)
	private static boolean inChargeZone(int pos){
		int w = Dungeon.level.width();
		int x = pos % w, y = pos / w;
		return x >= TrainBossLevel.ROOF_LEFT && x <= TrainBossLevel.ROOF_RIGHT
				&& y > TrainBossLevel.ROOF_STATUE_TOP && y <= TrainBossLevel.RAIL_Y+1;
	}

	//돌진 경로: 레일 구역 중 포탑 몸체(3x3)보다 돌진 방향 앞쪽에 있는 칸만. 포탑 뒤쪽은 맞지 않는다
	private boolean inChargePath(int c){
		if (!inChargeZone(c)) return false;
		return (c % width() - pos % width()) * chargeDir >= 2;
	}

	private boolean heroInChargeZone(){
		return targetValid() && inChargeZone(Dungeon.hero.pos);
	}

	//돌진 방향 앞쪽의 레일 구역에 경고를 표시한다
	private void warnCharge(){
		int x = pos % width();
		int hx = Dungeon.hero.pos % width();
		if (hx != x){
			chargeDir = hx > x ? 1 : -1;
		} else {
			//바로 아래에 있으면 레일이 더 많이 남은 쪽으로 돌진한다
			chargeDir = (TrainBossLevel.RAIL_RIGHT - x) >= (x - TrainBossLevel.RAIL_LEFT) ? 1 : -1;
		}
		for (int i = 0; i < Dungeon.level.length(); i++){
			if (inChargePath(i)){
				GameScene.targetedCell(i, TrainBossLevel.CHARGE_TARGET_COLOR, 1);
			}
		}
		chargePending = true;
		if (sprite != null) sprite.showAlert();
		TrainBossLevel.yellAs("nozomi", "turret_charge");
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP, 1f, 1.3f);
	}

	//레일 끝까지 돌진한다. 돌진 경로 안의 모든 캐릭터가 피해를 입고 아래쪽 지붕으로 튕겨 나간다
	private void doCharge(){
		chargePending = false;

		//아래 줄부터 밀어내야 위 줄 캐릭터가 밀려날 자리가 생긴다
		java.util.ArrayList<Char> hit = new java.util.ArrayList<>();
		for (Char ch : Actor.chars()){
			if (ch != this && inChargePath(ch.pos)) hit.add(ch);
		}
		java.util.Collections.sort(hit, (a, b) -> b.pos / width() - a.pos / width());
		for (Char ch : hit){
			ramChar(ch);
		}

		int y = TrainBossLevel.RAIL_Y;
		int x = pos % width();
		int end = chargeDir > 0 ? TrainBossLevel.RAIL_RIGHT : TrainBossLevel.RAIL_LEFT;
		int dest = pos;
		for (int cx = x + chargeDir; cx != end + chargeDir; cx += chargeDir){
			int c = cx + y*width();
			//밀려나지 못하고 레일에 남은 캐릭터 앞에서 멈춘다
			Char ch = Actor.findChar(c);
			if (ch != null && ch != this) break;
			dest = c;
		}

		Camera.main.shake(3, 0.4f);
		Sample.INSTANCE.play(Assets.Sounds.ROCKS, 1f, 0.8f);
		if (dest != pos){
			int oldPos = pos;
			pos = dest;
			Dungeon.level.occupyCell(this);
			Dungeon.level.buildFlagMaps();
			if (sprite != null){
				sprite.interruptMotion();
				Actor.add(new Pushing(this, oldPos, dest));
			}
		}
	}

	private void ramChar(Char ch){
		int dmg = Math.round(Random.NormalIntRange(10, 16) * (Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 1.25f : 1f));
		dmg -= ch.drRoll();
		if (dmg > 0) ch.damage(dmg, new RailRam());
		if (ch == Dungeon.hero){
			Statistics.qualifiedForBossChallengeBadge = false;
			TrainBossLevel.bossScorePenalty();
			Dungeon.hero.interrupt();
		}
		if (!ch.isAlive()) return;

		//낭떠러지 너머 아래쪽 지붕으로 튕겨 낸다. 같은 줄에서 가장 가까운 빈칸에 떨어진다
		int target = ch.pos;
		int x = ch.pos % width();
		int landY = TrainBossLevel.ROOF_GAP_TOP + TrainBossLevel.ROOF_GAP_ROWS;
		search:
		for (int y = landY; y <= TrainBossLevel.ROOF_BOTTOM; y++){
			for (int d = 0; d <= TrainBossLevel.ROOF_RIGHT - TrainBossLevel.ROOF_LEFT; d++){
				for (int sgn = -1; sgn <= 1; sgn += 2){
					if (d == 0 && sgn == 1) continue;
					int cx = x + d*sgn;
					if (cx < TrainBossLevel.ROOF_LEFT || cx > TrainBossLevel.ROOF_RIGHT) continue;
					int c = cx + y*width();
					if (Dungeon.level.solid[c] || Dungeon.level.pit[c] || Actor.findChar(c) != null) continue;
					target = c;
					break search;
				}
			}
		}
		if (target != ch.pos){
			int oldPos = ch.pos;
			ch.pos = target;
			Dungeon.level.occupyCell(ch);
			if (ch.sprite != null){
				ch.sprite.interruptMotion();
				Actor.add(new Pushing(ch, oldPos, target));
			}
			if (ch == Dungeon.hero){
				Dungeon.observe();
				GameScene.updateFog();
			}
		}
		Buff.prolong(ch, Paralysis.class, 1f);
	}

	public static class RailRam implements Hero.Doom {
		@Override
		public void onDeath() {
			Dungeon.fail(this);
			GLog.n(Messages.get(TrainTurret.class, "ram_death"));
		}
	}

	protected class Hunting extends Mob.Hunting {
		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			enemySeen = enemyInFOV;

			//경고했던 열차 분리가 이번 턴에 일어난다
			level().tickCoupling();

			//패턴의 공격이 모두 끝나면 경고하고, 영웅이 한 번 행동한 뒤 한 턴 동안 영웅도 포탑도 멈춘 다음 열차가 붙거나 떨어진다
			//(경고 → 영웅 행동 → 정지 → 이동). 경고부터 이동까지 포탑은 공격하지 않는다
			if (cycleDelay >= 0 && !level().hasPendingStrikes()){
				if (cycleDelay == 0){
					cycleDelay = 1;
					level().warnTrainShift();
					spend(TICK);
					return true;
				} else if (cycleDelay == 1){
					cycleDelay = 2;
					freezeHero();
					spend(TICK);
					return true;
				} else {
					cycleDelay = -1;
					level().onTurretCycleComplete();
				}
			}

			//레일 돌진은 다른 패턴보다 우선한다
			if (chargePending){
				doCharge();
				//돌진하면 하던 패턴은 끝내고, 레일 끝에 닿은 같은 턴에 바로 다음 패턴을 시작한다
				if (pattern != 0) onPatternEnded();
				pattern = 0;
				rest = 0;
			} else if (heroInChargeZone()){
				warnCharge();
				if (chargePending){
					spend(TICK);
					return true;
				}
			}

			if (rest > 0){
				//앞 패턴의 공격이 아직 남아 있으면 휴식 시간을 줄이지 않는다
				if (!(Dungeon.level instanceof TrainBossLevel) || !((TrainBossLevel) Dungeon.level).hasPendingStrikes()){
					rest--;
				}
				spend(TICK);
				return true;
			}

			if (pattern == 0){
				pattern = nextPattern();
				patternTurn = 0;
				announce(pattern);
			}

			boolean done = runPattern();
			patternTurn++;
			if (done){
				pattern = 0;
				rest = restTurns();
				onPatternEnded();
			}

			spend(TICK);
			return true;
		}
	}

	private static final String PATTERN       = "pattern";
	private static final String PATTERN_TURN  = "pattern_turn";
	private static final String REST          = "rest";
	private static final String ROTATION      = "rotation";
	private static final String LAST_CYCLE    = "last_cycle";
	private static final String FINALE_QUEUED = "finale_queued";
	private static final String STRAFE_START  = "strafe_start";
	private static final String STRAFE_DIR    = "strafe_dir";
	private static final String STRAFE_STEPS  = "strafe_steps";
	private static final String STRAFE_OFFSET = "strafe_offset";
	private static final String CHARGE_PENDING = "charge_pending";
	private static final String CHARGE_DIR    = "charge_dir";
	private static final String TAUNT_SPEAKER = "taunt_speaker";
	private static final String HERO_HIT_MOCK = "hero_hit_mock";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(PATTERN, pattern);
		bundle.put(PATTERN_TURN, patternTurn);
		bundle.put(REST, rest);
		bundle.put(ROTATION, rotation);
		bundle.put(LAST_CYCLE, lastCycle);
		bundle.put(CYCLE_DELAY, cycleDelay);
		bundle.put(FINALE_QUEUED, finaleQueued);
		bundle.put(STRAFE_START, strafeStart);
		bundle.put(STRAFE_DIR, strafeDir);
		bundle.put(STRAFE_STEPS, strafeSteps);
		bundle.put(STRAFE_OFFSET, strafeOffset);
		bundle.put(CHARGE_PENDING, chargePending);
		bundle.put(CHARGE_DIR, chargeDir);
		bundle.put(TAUNT_SPEAKER, tauntSpeaker);
		bundle.put(HERO_HIT_MOCK, heroHitMock);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		pattern = bundle.getInt(PATTERN);
		patternTurn = bundle.getInt(PATTERN_TURN);
		rest = bundle.getInt(REST);
		rotation = bundle.getInt(ROTATION);
		lastCycle = bundle.getInt(LAST_CYCLE);
		cycleDelay = bundle.contains(CYCLE_DELAY) ? bundle.getInt(CYCLE_DELAY) : -1;
		finaleQueued = bundle.getBoolean(FINALE_QUEUED);
		strafeStart = bundle.getInt(STRAFE_START);
		strafeDir = bundle.getInt(STRAFE_DIR);
		strafeSteps = bundle.getInt(STRAFE_STEPS);
		strafeOffset = bundle.contains(STRAFE_OFFSET) ? bundle.getInt(STRAFE_OFFSET) : patternTurn;
		chargePending = bundle.getBoolean(CHARGE_PENDING);
		chargeDir = bundle.getInt(CHARGE_DIR);
		tauntSpeaker = bundle.getInt(TAUNT_SPEAKER);
		heroHitMock = bundle.getBoolean(HERO_HIT_MOCK);
	}
}
