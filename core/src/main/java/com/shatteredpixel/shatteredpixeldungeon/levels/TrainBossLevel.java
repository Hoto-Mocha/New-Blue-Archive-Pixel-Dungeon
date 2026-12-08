/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * Blue Archive Pixel Dungeon
 * Copyright (C) 2023-2026 Hoto-Mocha
 * Created By Claude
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

package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Bones;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.TrainTurret;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.TrainLuggage;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.watabou.noosa.tweeners.Tweener;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.RocketStrikeParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.HeavyBoomerang;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.RegionTilemaps;
import com.watabou.noosa.Tilemap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.noosa.particles.Emitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlowParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.WindParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.TrainWindParticle;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;

/**
 * 10층 보스전: 하이랜더 철도학원의 히카리 & 노조미 (Trip-Trap-Train 참고)
 *
 * 1~3페이즈: 열차 객실을 왼쪽 끝에서 오른쪽 끝 문까지 가로질러야 한다. 객실마다 공격 패턴이 다르다.
 *   - 1호차: 노조미의 기관총 사격 (세로줄 단위로 예고 후 사격)
 *   - 2호차: 미사일 폭격 (3x3 범위 예고 후 폭발)
 *   - 3호차: 부스터 화염(가로 구간) + 급가속(손잡이 기둥 옆에 있지 않으면 뒤로 밀려남)
 * 4페이즈: 열차 지붕 위에서 히카리, 노조미와 직접 전투.
 *
 * 층에 들어오면 승강장에서 시작하고, 승강장 발판에 올라서면 1호차로 넘어간다.
 * 포탑을 쓰러뜨리면 승강장 반대편(하차 위치)으로 맵이 바뀌고, 그곳에 다음 층 계단이 있다.
 *
 * 맵은 페이즈마다 통째로 다시 그린다 (PrisonBossLevel의 맵 변경 방식과 같음).
 */
public class TrainBossLevel extends Level {

	{
		color1 = 0x6a723d;
		color2 = 0x88924c;

		//객실 전체와 지붕 전체를 볼 수 있어야 한다
		viewDistance = 12;
	}

	public enum State {
		START,
		CAR_1,
		CAR_2,
		CAR_3,
		ROOF,
		WON
	}

	private State state;

	public State state(){
		return state;
	}

	@Override
	public void playLevelMusic() {
		if (state == State.START){
			Music.INSTANCE.end();
		} else if (state == State.WON) {
			Music.INSTANCE.playTracks(PrisonLevel.PRISON_TRACK_LIST, PrisonLevel.PRISON_TRACK_CHANCES, false);
		} else {
			Music.INSTANCE.play(Assets.Music.PRISON_BOSS, true);
		}
	}

	@Override
	public String tilesTex() {
		switch (state){
			case START: case WON: default:
				//승강장은 감옥 타일셋을 그대로 쓰고, 선로만 TrackVisual로 덮는다
				return Assets.Environment.TILES_PRISON;
			case CAR_1: case CAR_2:
				return Assets.Environment.TILES_TRAIN_CAR;
			case CAR_3:
				return Assets.Environment.TILES_TRAIN_CAR3;
			case ROOF:
				return Assets.Environment.TILES_TRAIN_ROOF;
		}
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_PRISON;
	}

	//*****************
	// 맵 구조
	//*****************

	private static final int WIDTH = 40;
	//승강장 다리 밑 낭떠러지를 위아래로 늘린 만큼 맵이 높다
	private static final int CHASM_EXT = 4;
	//낭떠러지 바깥쪽 끝 줄은 전장의 안개로 사라진다
	private static final int CHASM_FOG = 2;
	private static final int HEIGHT = 15 + 2*CHASM_EXT;

	//객실 내부 (양 끝 포함)
	private static final int CAR_LEFT   = 2;
	private static final int CAR_RIGHT  = 33;
	private static final int CAR_TOP    = 5;
	private static final int CAR_BOTTOM = 9;
	private static final int MID_Y      = 7;

	//지붕 내부 (양 끝 포함).
	//포탑 스프라이트가 3x3 타일이라, 레일 위 한 줄과 레일 양 끝 한 칸은 올라설 수 없는 레일 받침이다
	public static final int ROOF_LEFT   = 7;
	public static final int ROOF_RIGHT  = 27;
	//지붕 맨 위 구조물(STATUE) 1줄. 키가 큰 포탑 스프라이트가 벽에 겹치지 않게 하는 공간이다
	public static final int ROOF_STATUE_TOP = 1;
	public static final int ROOF_STATUE_ROWS = 2;
	public static final int ROOF_TOP    = ROOF_STATUE_TOP+ROOF_STATUE_ROWS;
	public static final int ROOF_BOTTOM = 12;
	public static final int RAIL_Y      = ROOF_TOP;
	//레일 구역 아래 난간(RAIL_Y+2) 밑의 낭떠러지 두 줄
	public static final int ROOF_GAP_TOP  = RAIL_Y+3;
	public static final int ROOF_GAP_ROWS = 2;
	//지붕 오른쪽 끝에 그리는 열차 앞머리 너비. 이 칸들은 들어갈 수 없다
	public static final int NOSE_W = 6;
	//포탑이 움직일 수 있는 레일 범위 (양 끝 포함)
	public static final int RAIL_LEFT   = ROOF_LEFT+1;
	//지붕 왼쪽 낭떠러지 한 칸 너머의 뒤쪽 객차 (양 끝 포함). 올라설 수 없고, 맨 끝은 전장의 안개로 덮인다
	public static final int REAR_CAR_RIGHT = ROOF_LEFT-2;
	public static final int REAR_CAR_LEFT  = REAR_CAR_RIGHT-4;
	public static final int REAR_CAR_FOG   = 2;
	public static final int RAIL_RIGHT  = ROOF_RIGHT-1;

	//객실 시작 지점, 객실 반대편 문
	private static final int START_X = 3;
	private static final int DOOR_X  = CAR_RIGHT+1;
	//객차 사이 연결 통로 (1·2호차 뒤). 공격이 없고 자연 회복이 돌아오는 쉼터
	private static final int CORRIDOR_LEN   = 1;
	private static final int CORRIDOR_LEFT  = DOOR_X+1;
	private static final int CORRIDOR_RIGHT = DOOR_X+CORRIDOR_LEN;
	private static final int CORRIDOR_DOOR_X = CORRIDOR_RIGHT+1;

	//승강장 (양 끝 포함)
	//  윗줄 2칸: 왼쪽 위 입구 구역 (입구 계단)
	//  셋째 줄: 왼쪽에 승강장 발판 3칸, 오른쪽에 구조물
	//  가운데 2줄: 선로
	//  여섯째 줄: 왼쪽에 구조물, 오른쪽에 승강장 발판 3칸
	//  아래 2줄: 오른쪽 아래 출구 구역 (출구 계단)
	private static final int PLAT_LEFT   = 7;
	private static final int PLAT_RIGHT  = 28;
	private static final int PLAT_TOP    = 3 + CHASM_EXT;
	private static final int PLAT_UPPER_EDGE = PLAT_TOP+2;  //윗쪽 발판/구조물 줄
	private static final int PLAT_TRACK  = PLAT_TOP+3;      //선로 첫 줄 (두 줄)
	private static final int PLAT_LOWER_EDGE = PLAT_TOP+5;  //아래쪽 구조물/발판 줄
	private static final int PLAT_BOTTOM = PLAT_TOP+7;
	private static final int PLAT_AREA_W = 3;
	//승강장 가운데 다리 (양쪽에 철제 울타리, 그 너머는 낭떠러지)
	private static final int BRIDGE_LEFT  = PLAT_LEFT+PLAT_AREA_W+1;
	private static final int BRIDGE_RIGHT = PLAT_RIGHT-PLAT_AREA_W-1;
	//선로는 양쪽 벽을 뚫고 이만큼 더 이어지고, 바깥쪽은 전장의 안개로 사라진다
	private static final int TRACK_EXT = 3;
	private static final int TRACK_FOG = 2;
	//윗선로에 서 있는 열차 (오른쪽 끝이 앞머리, 왼쪽은 안개 속으로 이어진다)
	private static final int TRAIN_LEFT  = PLAT_LEFT-2;
	private static final int TRAIN_RIGHT = BRIDGE_LEFT+2;
	//다리 오른쪽 끝 벽부터 맵 오른쪽 끝까지는 다음 계층 타일셋으로 그린다
	private static final int NEXT_REGION_LEFT = BRIDGE_RIGHT+1;

	private static final int[] SEATS_X   = new int[]{5, 6, 10, 11, 15, 16, 20, 21, 25, 26, 30, 31};
	//2호차 좌석: 첫 좌석 x, 좌석 사이 간격(좌석 1칸 + 빈칸 2칸)
	private static final int CAR2_SEAT_FIRST_X = 5;
	private static final int CAR2_SEAT_STEP    = 3;
	private static final int[] POLES_X   = new int[]{6, 11, 16, 21, 26, 31};

	private int cell(int x, int y){
		return x + y*width();
	}

	private int startCell(){
		return cell(START_X, MID_Y);
	}

	//입구·출구 계단은 계단 구역 맨 끝 줄 3칸 전체다. 가운데 칸이 도착 위치
	private int platformEntranceCell(){
		return cell(PLAT_LEFT+1, PLAT_TOP);
	}

	private int platformExitCell(){
		return cell(PLAT_RIGHT-1, PLAT_BOTTOM);
	}

	private LevelTransition platformTransition(boolean exit){
		LevelTransition t = new LevelTransition(this, exit ? platformExitCell() : platformEntranceCell(),
				exit ? LevelTransition.Type.REGULAR_EXIT : LevelTransition.Type.REGULAR_ENTRANCE);
		int y = exit ? PLAT_BOTTOM : PLAT_TOP;
		int left = exit ? PLAT_RIGHT-PLAT_AREA_W+1 : PLAT_LEFT;
		t.set(left, y, left+PLAT_AREA_W-1, y);
		return t;
	}

	//열차에서 내리는 위치: 오른쪽 아래 발판 가운데
	private int platformAlightCell(){
		return cell(PLAT_RIGHT-1, PLAT_LOWER_EDGE);
	}

	//다음 칸으로 넘어가는 칸: 통로가 있으면 통로 끝의 문, 없으면 객실 문
	private int goalCell(){
		return cell(hasCorridor() ? CORRIDOR_DOOR_X : DOOR_X, MID_Y);
	}

	private boolean inCar(){
		return state == State.CAR_1 || state == State.CAR_2 || state == State.CAR_3;
	}

	private boolean hasCorridor(){
		return state == State.CAR_1 || state == State.CAR_2;
	}

	public boolean inCorridor(int pos){
		if (!hasCorridor()) return false;
		int x = pos % width();
		int y = pos / width();
		return y == MID_Y && x >= CORRIDOR_LEFT && x <= CORRIDOR_RIGHT;
	}

	@Override
	protected boolean build() {
		setSize(WIDTH, HEIGHT);

		state = State.START;
		setMapPlatform(false);

		transitions.add(platformTransition(false));
		//다른 층과의 일관성을 위해 출구는 미리 만들어 두지만, 전투가 끝날 때까지는 벽 속에 있다
		transitions.add(new LevelTransition(this, cell(WIDTH-1, HEIGHT-1), LevelTransition.Type.REGULAR_EXIT));

		updateRailVisual();
		return true;
	}

	private void paintCarShell(){
		Painter.fill(this, 0, 0, WIDTH, HEIGHT, Terrain.WALL);
		Painter.fill(this, CAR_LEFT, CAR_TOP, CAR_RIGHT-CAR_LEFT+1, CAR_BOTTOM-CAR_TOP+1, Terrain.EMPTY);

		//객실 조명
		for (int x = CAR_LEFT+1; x < CAR_RIGHT; x += 5){
			Painter.set(this, x, CAR_TOP-1, Terrain.WALL_DECO);
			Painter.set(this, x+2, CAR_BOTTOM+1, Terrain.WALL_DECO);
		}

		//다음 칸으로 넘어가는 문
		Painter.set(this, DOOR_X, MID_Y, Terrain.DOOR);
	}

	//객실 문 뒤에 짧은 연결 통로와 다음 객차로 가는 문을 붙인다
	private void paintCorridor(){
		Painter.fill(this, CORRIDOR_LEFT, MID_Y, CORRIDOR_LEN, 1, Terrain.EMPTY);
		Painter.set(this, CORRIDOR_DOOR_X, MID_Y, Terrain.DOOR);
	}

	private void setMapCar(int car){
		paintCarShell();
		if (car == 1 || car == 2) paintCorridor();
		//맨 끝 문 너머의 빈 칸. 전장의 안개로 덮이고 들어갈 수 없다
		Painter.set(this, (car == 1 || car == 2 ? CORRIDOR_DOOR_X : DOOR_X)+1, MID_Y, Terrain.EMPTY);

		switch (car){
			case 1: default:
				//좌석
				for (int x : SEATS_X){
					Painter.set(this, x, CAR_TOP, Terrain.STATUE);
					Painter.set(this, x, CAR_BOTTOM, Terrain.STATUE);
				}
				break;
			case 2:
				//좌석: 2칸 간격으로 위아래에 세로 2칸짜리 좌석을 놓는다. 가운데 줄은 항상 비어 있다
				for (int x = CAR2_SEAT_FIRST_X; x <= CAR_RIGHT-1; x += CAR2_SEAT_STEP){
					Painter.set(this, x, CAR_TOP,      Terrain.STATUE);
					Painter.set(this, x, CAR_TOP+1,    Terrain.STATUE);
					Painter.set(this, x, CAR_BOTTOM-1, Terrain.STATUE);
					Painter.set(this, x, CAR_BOTTOM,   Terrain.STATUE);
				}
				break;
			case 3:
				//손잡이 기둥
				for (int x : POLES_X){
					Painter.set(this, x, MID_Y, Terrain.STATUE);
				}
				break;
		}
	}

	//end가 false면 입장할 때의 승강장, true면 하차한 뒤의 승강장 (출구 계단 있음)
	private void setMapPlatform(boolean end){
		Painter.fill(this, 0, 0, WIDTH, HEIGHT, Terrain.WALL);

		//왼쪽 위 입구 구역과 승강장 발판
		Painter.fill(this, PLAT_LEFT, PLAT_TOP, PLAT_AREA_W, 2, Terrain.EMPTY);
		Painter.fill(this, PLAT_LEFT, PLAT_UPPER_EDGE, PLAT_AREA_W, 1, Terrain.EMPTY_SP);
		//다리 위쪽 울타리
		Painter.fill(this, BRIDGE_LEFT, PLAT_UPPER_EDGE, BRIDGE_RIGHT-BRIDGE_LEFT+1, 1, Terrain.STATUE);

		//선로. 양쪽 벽 너머까지 이어진다
		Painter.fill(this, PLAT_LEFT-TRACK_EXT, PLAT_TRACK, PLAT_RIGHT-PLAT_LEFT+1+2*TRACK_EXT, 2, Terrain.EMPTY_DECO);

		//다리 아래쪽 울타리
		Painter.fill(this, BRIDGE_LEFT, PLAT_LOWER_EDGE, BRIDGE_RIGHT-BRIDGE_LEFT+1, 1, Terrain.STATUE);
		//오른쪽 아래 승강장 발판과 출구 구역
		Painter.fill(this, PLAT_RIGHT-PLAT_AREA_W+1, PLAT_LOWER_EDGE, PLAT_AREA_W, 1, Terrain.EMPTY_SP);
		Painter.fill(this, PLAT_RIGHT-PLAT_AREA_W+1, PLAT_LOWER_EDGE+1, PLAT_AREA_W, 2, Terrain.EMPTY);

		//다리 양쪽은 낭떠러지. 다리 밖의 오른쪽 위, 왼쪽 아래는 벽으로 남는다
		Painter.fill(this, BRIDGE_LEFT, PLAT_TOP-CHASM_EXT, BRIDGE_RIGHT-BRIDGE_LEFT+1, 2+CHASM_EXT, Terrain.CHASM);
		Painter.fill(this, BRIDGE_LEFT, PLAT_LOWER_EDGE+1, BRIDGE_RIGHT-BRIDGE_LEFT+1, 2+CHASM_EXT, Terrain.CHASM);

		Painter.fill(this, PLAT_LEFT, PLAT_TOP, PLAT_AREA_W, 1, Terrain.ENTRANCE);
		if (end){
			Painter.fill(this, PLAT_RIGHT-PLAT_AREA_W+1, PLAT_BOTTOM, PLAT_AREA_W, 1, Terrain.EXIT);
		}
	}

	public boolean onPlatform(){
		return state == State.START || state == State.WON;
	}

	private void setMapRoof(){
		coupled = false;
		separatePending = false;
		//지붕 바깥은 모두 낭떠러지다. 떨어지면 보상 없이 보스전이 끝난다
		Painter.fill(this, 0, 0, WIDTH, HEIGHT, Terrain.CHASM);
		fillCarRoof(ROOF_LEFT, ROOF_RIGHT, true);
		//뒤쪽 객차는 위아래 모두 레일 없는 평평한 지붕이다 (칸은 buildFlagMaps에서 막는다)
		fillCarRoof(REAR_CAR_LEFT, REAR_CAR_RIGHT, false);
	}

	private void fillCarRoof(int left, int right, boolean rail){
		if (!rail){
			Painter.fill(this, left, ROOF_STATUE_TOP, right-left+1, ROOF_BOTTOM-ROOF_STATUE_TOP+1, Terrain.EMPTY);
			Painter.fill(this, left, ROOF_GAP_TOP, right-left+1, ROOF_GAP_ROWS, Terrain.CHASM);
			return;
		}
		Painter.fill(this, left, ROOF_TOP, right-left+1, ROOF_BOTTOM-ROOF_TOP+1, Terrain.EMPTY);
		//맨 위 구조물 1줄
		Painter.fill(this, left, ROOF_STATUE_TOP, right-left+1, 1, Terrain.STATUE);
		//그 아래부터 레일 바로 아래 줄까지는 특수 바닥(EMPTY_SP).
		//레일 위 받침 줄과 레일 양 끝은 올라설 수 없고, 레일 줄과 레일 아래 줄은 걸을 수 있다
		Painter.fill(this, left, ROOF_STATUE_TOP+1, right-left+1, RAIL_Y-ROOF_STATUE_TOP+1, Terrain.EMPTY_SP);

		//레일 구역 아래 난간 바로 밑 두 줄은 지붕이 뚫린 낭떠러지
		Painter.fill(this, left, ROOF_GAP_TOP, right-left+1, ROOF_GAP_ROWS, Terrain.CHASM);
	}

	private int roofHeroStart(){
		return cell((ROOF_LEFT+ROOF_RIGHT)/2, ROOF_BOTTOM-1);
	}

	//전투 중에는 계단이 쓸모 없으므로, 전환 지점을 벽 속으로 옮긴다
	private void hideTransitions(){
		transitions.clear();
		transitions.add(new LevelTransition(this, 0, LevelTransition.Type.REGULAR_ENTRANCE));
		transitions.add(new LevelTransition(this, length()-1, LevelTransition.Type.REGULAR_EXIT));
	}

	private void setMapEnd(){
		setMapPlatform(true);

		transitions.clear();
		transitions.add(platformTransition(false));
		transitions.add(platformTransition(true));
	}

	public boolean insideCar(int pos){
		int x = pos % width();
		int y = pos / width();
		return x >= CAR_LEFT && x <= CAR_RIGHT && y >= CAR_TOP && y <= CAR_BOTTOM;
	}

	//포탑 스프라이트가 차지하는 레일 받침 칸 (지붕 페이즈에서만)
	private boolean isRailEdge(int pos){
		if (state != State.ROOF || map[pos] != Terrain.EMPTY_SP) return false;
		int x = pos % width();
		int y = pos / width();
		if (x < ROOF_LEFT || x > ROOF_RIGHT) return false;
		return (y > ROOF_STATUE_TOP && y < RAIL_Y) || (y == RAIL_Y && (x < RAIL_LEFT || x > RAIL_RIGHT));
	}

	@Override
	public void buildFlagMaps() {
		super.buildFlagMaps();
		//포탑 주변 3x3은 포탑 몸체라 들어갈 수 없다
		if (state == State.ROOF && mobs != null){
			TrainTurret t = turret();
			if (t != null){
				for (int i : PathFinder.NEIGHBOURS8){
					i += t.pos;
					if (i >= 0 && i < length()){
						passable[i] = false;
						avoid[i] = false;
					}
				}
			}
		}
		//지붕 오른쪽의 열차 앞머리와 왼쪽의 뒤쪽 객차는 들어갈 수도, 떨어질 수도 없다
		if (state == State.ROOF){
			for (int y = ROOF_STATUE_TOP-1; y <= ROOF_BOTTOM+4; y++){
				for (int x = 0; x <= ROOF_RIGHT+NOSE_W; x++){
					if (x > REAR_CAR_RIGHT && x <= ROOF_RIGHT) continue;
					int c = x + y*width();
					passable[c] = false;
					avoid[c] = false;
					pit[c] = false;
				}
			}
		}
		for (int i = 0; i < length(); i++){
			if (isRailEdge(i)){
				passable[i] = false;
				avoid[i] = false;
			}
		}
		if (inCar()){
			passable[goalCell()+1] = false;
			avoid[goalCell()+1] = false;
		}
		//벽 너머로 이어지는 선로는 보이기만 하고 걸어 들어갈 수는 없다. 서 있는 열차도 지나갈 수 없다
		if (onPlatform()){
			for (int x = TRAIN_LEFT; x <= TRAIN_RIGHT && state == State.START; x++){
				passable[x + PLAT_TRACK*width()] = false;
				avoid[x + PLAT_TRACK*width()] = false;
			}
			for (int y = PLAT_TRACK; y < PLAT_TRACK+2; y++){
				for (int x = PLAT_LEFT-TRACK_EXT; x <= PLAT_RIGHT+TRACK_EXT; x++){
					if (x < PLAT_LEFT || x > PLAT_RIGHT){
						passable[x + y*width()] = false;
						avoid[x + y*width()] = false;
					}
				}
			}
		}
	}

	//discoverable은 cleanWalls에서 다시 계산되므로 여기서 안개를 덮는다
	@Override
	public void cleanWalls() {
		super.cleanWalls();
		//맨 끝 문 너머 빈칸과 그 위·오른쪽 위·오른쪽·오른쪽 아래·아래 칸은 전장의 안개로 덮는다
		if (inCar()){
			int c = goalCell()+1;
			int w = width();
			for (int i : new int[]{c, c-w, c-w+1, c+1, c+w+1, c+w}){
				discoverable[i] = false;
			}
		}
		//뒤쪽 객차의 왼쪽 끝과 그 너머는 전장의 안개로 사라진다
		if (state == State.ROOF){
			for (int y = 0; y < height(); y++){
				for (int x = 0; x < REAR_CAR_LEFT+REAR_CAR_FOG; x++){
					discoverable[x + y*width()] = false;
				}
			}
		}
		//승강장 양쪽 벽 너머로 이어지는 선로의 바깥쪽과 다리 위아래 낭떠러지의 끝은 전장의 안개로 사라진다
		if (onPlatform()){
			for (int y = 0; y < height(); y++){
				for (int x = 0; x < width(); x++){
					if (x <= PLAT_LEFT-TRACK_EXT+TRACK_FOG-1 || x >= PLAT_RIGHT+TRACK_EXT-TRACK_FOG+1
							|| y <= PLAT_TOP-CHASM_EXT+CHASM_FOG-1 || y >= PLAT_LOWER_EDGE+2+CHASM_EXT-CHASM_FOG+1){
						discoverable[x + y*width()] = false;
					}
				}
			}
		}
	}

	//지붕 바닥의 장식 타일(환기구) 간격
	private static final int ROOF_VENT_STEP = 4;

	//지붕 바닥 타일의 무작위 변형을 정해진 값으로 바꾼다. -1이면 원래 무작위 값을 쓴다.
	//각 지붕의 맨 윗줄과 맨 아랫줄에, 차량마다 왼쪽 끝에서 세 번째 칸부터 4칸마다 환기구가 놓이고 나머지는 무늬 없는 바닥이다
	public int fixedTileVariance(int pos){
		if (state != State.ROOF || map[pos] != Terrain.EMPTY) return -1;
		int x = pos % width();
		int y = pos / width();
		boolean main = x >= ROOF_LEFT && x <= ROOF_RIGHT;
		boolean rear = x >= REAR_CAR_LEFT && x <= REAR_CAR_RIGHT;
		if (!main && !rear) return -1;
		int lowerTop = lowerTrainTop();
		boolean lowerRoof = y >= lowerTop && y <= lowerTop + (ROOF_BOTTOM-(ROOF_GAP_TOP+ROOF_GAP_ROWS));
		//뒤쪽 객차의 위쪽 지붕 (레일 없는 평평한 지붕)
		boolean upperRearRoof = rear && y >= ROOF_STATUE_TOP && y <= RAIL_Y+2;
		boolean edgeRow;
		if (lowerRoof){
			edgeRow = y == lowerTop || y == lowerTop + (ROOF_BOTTOM-(ROOF_GAP_TOP+ROOF_GAP_ROWS));
		} else if (upperRearRoof){
			edgeRow = y == ROOF_STATUE_TOP || y == RAIL_Y+2;
		} else {
			return -1;
		}
		boolean vent = edgeRow && Math.floorMod(x - ((rear ? REAR_CAR_LEFT : ROOF_LEFT)+2), ROOF_VENT_STEP) == 0;
		//0이면 가장 드문 변형(환기구), 99면 변형 없음
		return vent ? 0 : 99;
	}

	public boolean insideRoof(int pos){
		int x = pos % width();
		int y = pos / width();
		return x >= ROOF_LEFT && x <= ROOF_RIGHT && y >= ROOF_TOP && y <= ROOF_BOTTOM;
	}

	//*****************
	// 페이즈 진행
	//*****************

	//페이즈 전환 사이에 보관한 아이템. 전투가 끝나면 지붕에 다시 떨어뜨린다
	private ArrayList<Item> storedItems = new ArrayList<>();

	private boolean progressPending = false;

	//현재 행동(이동, 공격 등)이 끝난 뒤에 진행한다
	public void queueProgress(){
		if (progressPending) return;
		progressPending = true;
		Actor.add(new Actor() {
			{
				actPriority = VFX_PRIO;
			}

			@Override
			protected boolean act() {
				Actor.remove(this);
				progressPending = false;
				if (Dungeon.level == TrainBossLevel.this) {
					progress();
				}
				return true;
			}
		});
	}

	public void progress(){
		switch (state){
			case START:
				seal();
				Statistics.qualifiedForBossChallengeBadge = true;
				state = State.CAR_1;

				//승강장에서 열차에 올라탄다. 내려올 때 쓴 계단은 더 이상 쓸 수 없다
				changeCar(1);

				yellAs("hikari", "car1_hikari");
				yellAs("nozomi", "car1_nozomi");

				Game.runOnRenderThread(new Callback() {
					@Override
					public void call() {
						Music.INSTANCE.play(Assets.Music.PRISON_BOSS, true);
					}
				});
				break;

			case CAR_1:
				changeCar(2);
				state = State.CAR_2;
				yellAs("nozomi", "car2_nozomi");
				break;

			case CAR_2:
				changeCar(3);
				state = State.CAR_3;
				yellAs("nozomi", "car3_nozomi");
				break;

			case CAR_3:
				moveToRoof();
				state = State.ROOF;
				//레일 받침 칸은 지붕 상태에서만 막히므로 상태를 바꾼 뒤 다시 계산한다
				buildFlagMaps();
				break;

			case ROOF:
				finishFight();
				state = State.WON;
				//레일 받침 막힘을 풀어 준다
				buildFlagMaps();
				break;
		}

		//타일셋, 조명, 선로·지붕 레일, 승강장 안개와 막힌 선로는 상태에 따라 정해지므로, 상태가 바뀐 뒤에 다시 만든다
		buildFlagMaps();
		cleanWalls();
		addVisuals();
		updateRailVisual();
		GameScene.resetMap();
	}

	private void changeCar(int car){
		Dungeon.hero.interrupt();

		Mob.holdAllies(this, Dungeon.hero.pos);
		clearEntities();

		corridorNotified = false;
		setMapCar(car);
		hideTransitions();
		cleanMapState();
		resetHazards();

		placeHeroAt(startCell());
		Mob.restoreAllies(this, Dungeon.hero.pos);

		//객실을 하나 지날 때마다 자연 회복 시간을 채워 준다
		LockedFloor lock = Dungeon.hero.buff(LockedFloor.class);
		if (lock != null) lock.addTime(50);

		GameScene.flash(0x80FFFFFF);
		Sample.INSTANCE.play(Assets.Sounds.OPEN);
	}

	private void moveToRoof(){
		Dungeon.hero.interrupt();

		Mob.holdAllies(this, Dungeon.hero.pos);
		clearEntities();

		setMapRoof();
		hideTransitions();
		cleanMapState();
		resetHazards();

		placeHeroAt(roofHeroStart());
		Mob.restoreAllies(this, Dungeon.hero.pos);

		LockedFloor lock = Dungeon.hero.buff(LockedFloor.class);
		if (lock != null) lock.addTime(50);

		//히카리와 노조미가 올라탄 포탑
		TrainTurret turret = new TrainTurret();
		//포탑은 레일 왼쪽 또는 오른쪽 끝에서 시작한다
		turret.pos = cell(Random.Int(2) == 0 ? RAIL_LEFT : RAIL_RIGHT, RAIL_Y);
		turret.state = turret.HUNTING;
		GameScene.add(turret, 1);
		CellEmitter.get(turret.pos).burst(Speck.factory(Speck.WOOL), 6);
		turret.notice();

		GLog.newLine();

		GameScene.flash(0x80FFFFFF);
		Sample.INSTANCE.play(Assets.Sounds.BLAST);
	}

	private void finishFight(){
		unseal();
		resetHazards();

		Dungeon.hero.interrupt();
		Mob.holdAllies(this, Dungeon.hero.pos);
		//포탑이 떨어뜨린 가면 등 지붕 위의 아이템도 함께 옮긴다
		clearEntities();

		setMapEnd();
		cleanMapState();

		placeHeroAt(platformAlightCell());
		Mob.restoreAllies(this, Dungeon.hero.pos);

		for (Item item : storedItems) {
			drop(item, randomAlightCell());
		}
		storedItems.clear();

		GLog.newLine();
		GLog.p(Messages.get(this, "alight"));
		GameScene.flash(0x80FFFFFF);

		fadeOutBossMusic();
	}

	//*****************
	// 지붕: 두 열차가 붙었다 떨어지기
	//*****************

	//패턴 순환이 한 번 끝날 때마다 두 열차가 붙거나(사이의 낭떠러지가 바닥이 된다) 다시 떨어진다
	private boolean coupled = false;
	//떨어지기 1턴 전 경고 상태. 다음 턴에 실제로 떨어진다
	private boolean separatePending = false;

	public boolean trainsCoupled(){
		return coupled;
	}

	//포탑이 패턴 순환을 한 번 마칠 때 부른다
	public void onTurretCycleComplete(){
		if (state != State.ROOF) return;
		if (!coupled){
			coupleTrains();
		} else {
			separateTrains();
		}
	}

	//열차가 붙거나 떨어지기 한 턴 전: 흔들림과 경고
	public void warnTrainShift(){
		if (state != State.ROOF) return;
		Camera.main.shake(1, 0.5f);
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP, 1f, 0.7f);
		GLog.w(Messages.get(this, coupled ? "trains_separate_warn" : "trains_couple_warn"));
	}

	//예전 저장 파일에서 분리 대기 중이었던 경우를 처리한다
	//포탑 차례가 시작될 때 부른다. 경고한 다음 턴에 열차가 떨어진다
	public void tickCoupling(){
		if (state == State.ROOF && separatePending){
			separateTrains();
		}
	}

	//아래쪽 열차가 두 줄 위로 올라와 위쪽 열차에 붙는다. 지붕 위의 캐릭터와 아이템도 함께 움직인다
	private void coupleTrains(){
		coupled = true;
		shiftLowerTrain(-ROOF_GAP_ROWS);
		Camera.main.shake(2, 0.3f);
		Sample.INSTANCE.play(Assets.Sounds.ROCKS, 1f, 1.2f);
		GLog.p(Messages.get(this, "trains_couple"));
	}

	private void separateTrains(){
		coupled = false;
		separatePending = false;
		shiftLowerTrain(ROOF_GAP_ROWS);
		Camera.main.shake(2, 0.3f);
		Sample.INSTANCE.play(Assets.Sounds.ROCKS, 1f, 0.9f);
		GLog.w(Messages.get(this, "trains_separate"));
		pushOffUpperCar();
	}

	//열차가 떨어질 때 위쪽 열차(포탑이 있는 차량)에 있던 캐릭터는 아래쪽 열차로 밀려난다.
	//같은 줄에서 가장 가까운 빈칸, 아래쪽 지붕 윗줄부터 찾는다
	private void pushOffUpperCar(){
		int w = width();
		for (Char ch : Actor.chars().toArray(new Char[0])){
			if (ch instanceof TrainTurret || !ch.isAlive()) continue;
			int x = ch.pos % w, y = ch.pos / w;
			if (x < ROOF_LEFT || x > ROOF_RIGHT || y < ROOF_STATUE_TOP || y > RAIL_Y+2) continue;

			int target = -1;
			search:
			for (int ty = lowerRoofTop(); ty <= lowerRoofBottom(); ty++){
				for (int d = 0; d <= ROOF_RIGHT - ROOF_LEFT; d++){
					for (int sgn = -1; sgn <= 1; sgn += 2){
						if (d == 0 && sgn == 1) continue;
						int cx = x + d*sgn;
						if (cx < ROOF_LEFT || cx > ROOF_RIGHT) continue;
						int c = cx + ty*w;
						if (solid[c] || pit[c] || !passable[c] || Actor.findChar(c) != null) continue;
						target = c;
						break search;
					}
				}
			}
			if (target == -1) continue;

			int old = ch.pos;
			ch.pos = target;
			if (ch.sprite != null){
				ch.sprite.interruptMotion();
				ch.sprite.move(old, target);
			}
			occupyCell(ch);
			if (ch == Dungeon.hero){
				Dungeon.hero.interrupt();
				GLog.w(Messages.get(this, "trains_separate_push"));
				Dungeon.observe();
				GameScene.updateFog();
			}
		}
	}

	//아래쪽 열차의 맨 윗줄 (붙어 있으면 두 줄 위)
	private int lowerTrainTop(){
		return ROOF_GAP_TOP + (coupled ? 0 : ROOF_GAP_ROWS);
	}

	//dy줄만큼 아래쪽 열차의 지붕을 옮긴다 (음수면 위로)
	private void shiftLowerTrain(int dy){
		int rows = ROOF_BOTTOM - (ROOF_GAP_TOP + ROOF_GAP_ROWS) + 1;
		//옮기기 전의 맨 윗줄
		int from = dy < 0 ? ROOF_GAP_TOP + ROOF_GAP_ROWS : ROOF_GAP_TOP;
		int to = from + dy;
		int w = width();

		int[] saved = new int[rows * (ROOF_RIGHT - REAR_CAR_LEFT + 1)];
		for (int r = 0; r < rows; r++){
			for (int x = REAR_CAR_LEFT; x <= ROOF_RIGHT; x++){
				saved[r*(ROOF_RIGHT-REAR_CAR_LEFT+1) + x-REAR_CAR_LEFT] = map[x + (from+r)*w];
			}
		}
		//예전 자리는 낭떠러지, 새 자리에 지붕을 놓는다
		for (int r = 0; r < rows; r++){
			for (int x = REAR_CAR_LEFT; x <= ROOF_RIGHT; x++){
				set(x + (from+r)*w, Terrain.CHASM);
			}
		}
		for (int r = 0; r < rows; r++){
			for (int x = REAR_CAR_LEFT; x <= ROOF_RIGHT; x++){
				set(x + (to+r)*w, saved[r*(ROOF_RIGHT-REAR_CAR_LEFT+1) + x-REAR_CAR_LEFT]);
			}
		}
		for (int y = Math.min(from, to); y < Math.max(from, to) + rows; y++){
			for (int x = REAR_CAR_LEFT; x <= ROOF_RIGHT; x++){
				GameScene.updateMap(x + y*w);
			}
		}

		//지붕 위의 캐릭터와 아이템도 함께 옮긴다
		for (Char ch : Actor.chars().toArray(new Char[0])){
			int x = ch.pos % w, y = ch.pos / w;
			if (ch instanceof TrainTurret || x < ROOF_LEFT || x > ROOF_RIGHT || y < from || y >= from + rows) continue;
			int old = ch.pos;
			ch.pos = old + dy*w;
			//스프라이트는 바로 미끄러지듯 옮긴다 (행동 순서를 기다리지 않는다)
			if (ch.sprite != null){
				ch.sprite.interruptMotion();
				ch.sprite.move(old, ch.pos);
			}
		}
		for (Heap heap : heaps.valueList()){
			int x = heap.pos % w, y = heap.pos / w;
			if (x < ROOF_LEFT || x > ROOF_RIGHT || y < from || y >= from + rows) continue;
			heaps.remove(heap.pos);
			heap.pos += dy*w;
			heaps.put(heap.pos, heap);
			if (heap.sprite != null) heap.sprite.place(heap.pos);
		}

		buildFlagMaps();
		updateRailVisual();
		for (Char ch : Actor.chars()){
			occupyCell(ch);
		}
		Dungeon.observe();
		GameScene.updateFog();
	}

	//포탑은 그림처럼 3x3 칸(가운데 열 좌우 한 칸, 레일 줄부터 위로 두 줄)을 차지한다
	public static boolean inTurretFootprint(int turretPos, int cell, int w){
		int dx = cell % w - turretPos % w;
		int dy = cell / w - turretPos / w;
		return Math.abs(dx) <= 1 && Math.abs(dy) <= 1;
	}

	//Actor.findChar가 빈칸이라고 할 때 부른다: 그 칸이 포탑 둘레면 포탑을 돌려준다
	public Char bigCharAt(int cell){
		if (state != State.ROOF) return null;
		for (Mob m : mobs){
			if (m instanceof TrainTurret && m.isAlive() && inTurretFootprint(m.pos, cell, width())){
				return m;
			}
		}
		return null;
	}

	public TrainTurret turret(){
		for (Mob m : mobs){
			if (m instanceof TrainTurret) return (TrainTurret) m;
		}
		return null;
	}

	//보스전 도중(객차·지붕)인지
	public boolean fightActive(){
		return state == State.CAR_1 || state == State.CAR_2 || state == State.CAR_3 || state == State.ROOF;
	}

	private boolean fallPending = false;

	//보스전 도중 낭떠러지에 떨어지면, 현재 행동이 끝난 뒤 보상 없이 보스전을 끝내고 승강장 아무 곳에 떨어뜨린다
	public void heroFellOff(){
		if (fallPending) return;
		fallPending = true;
		Dungeon.hero.interrupt();
		//떨어진 즉시 승강장으로 바꾼다 (한 턴 미루면 낭떠러지 위에 한 턴 서 있게 된다)
		try {
			if (fightActive()) fallOff();
		} finally {
			fallPending = false;
		}
	}

	private void fallOff(){
		Statistics.qualifiedForBossChallengeBadge = false;

		unseal();
		resetHazards();

		Dungeon.hero.interrupt();
		Mob.holdAllies(this, Dungeon.hero.pos);
		//포탑도 함께 사라진다. 처치한 것이 아니므로 보상(가면, 배지, 점수)은 없다
		clearEntities();

		setMapEnd();
		state = State.WON;
		cleanMapState();

		placeHeroAt(randomFallCell());
		Mob.restoreAllies(this, Dungeon.hero.pos);

		//가지고 있던 물건 중 바닥에 떨어져 있던 것은 돌려준다
		for (Item item : storedItems) {
			drop(item, randomAlightCell());
		}
		storedItems.clear();

		GLog.newLine();
		GLog.n(Messages.get(this, "fell_off"));
		fadeOutBossMusic();

		buildFlagMaps();
		cleanWalls();
		addVisuals();
		updateRailVisual();
		GameScene.resetMap();

		//낙하 피해 (깃털 낙하 영약 등도 그대로 적용된다)
		Chasm.heroLand();
	}

	//승강장 선로 위의 아무 칸 (계단이나 발판 그림 위로 떨어지지 않도록 선로 두 줄에서만 고른다)
	private int randomFallCell(){
		int pos;
		int tries = 500;
		do {
			pos = cell(Random.IntRange(PLAT_LEFT, PLAT_RIGHT), Random.IntRange(PLAT_TRACK, PLAT_TRACK+1));
			tries--;
		} while (tries > 0 && (!passable[pos] || solid[pos] || pit[pos] || Actor.findChar(pos) != null));
		if (tries <= 0) pos = platformAlightCell();
		return pos;
	}

	private void fadeOutBossMusic(){
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.fadeOut(5f, new Callback() {
					@Override
					public void call() {
						Music.INSTANCE.end();
					}
				});
			}
		});
	}

	private void placeHeroAt(int pos){
		Dungeon.hero.pos = pos;
		Dungeon.hero.sprite.interruptMotion();
		Dungeon.hero.sprite.place(pos);
		Camera.main.snapTo(Dungeon.hero.sprite.center());
		Dungeon.observe();
		GameScene.updateFog();
	}

	//speaker: "hikari" 또는 "nozomi"
	public static void yellAs(String speaker, String key){
		GLog.newLine();
		GLog.n("%s: \"%s\" ", Messages.get(TrainBossLevel.class, "speaker_" + speaker), Messages.get(TrainBossLevel.class, key));
	}

	private void clearEntities(){
		for (Heap heap : heaps.valueList()){
			for (Item item : heap.items){
				if (!(item instanceof Bomb) || ((Bomb)item).fuse == null){
					storedItems.add(item);
				}
			}
			heap.destroy();
		}

		for (HeavyBoomerang.CircleBack b : Dungeon.hero.buffs(HeavyBoomerang.CircleBack.class)){
			if (b.activeDepth() == Dungeon.depth){
				storedItems.add(b.cancel());
			}
		}

		//처치가 아니라 치우는 것이므로 경험치, 처치 수, 도감 기록이 들어가지 않게 적대 상태를 풀고 없앤다
		for (Mob mob : mobs.toArray(new Mob[0])){
			if (mob.alignment == Char.Alignment.ENEMY) mob.alignment = Char.Alignment.NEUTRAL;
			mob.destroy();
			if (mob.sprite != null) mob.sprite.killAndErase();
		}

		for (Plant plant : plants.valueList()){
			plants.remove(plant.pos);
		}
	}

	private void cleanMapState(){
		buildFlagMaps();
		cleanWalls();

		BArray.setFalse(visited);
		BArray.setFalse(mapped);

		for (Blob blob: blobs.values()){
			blob.fullyClear();
		}
		addVisuals(); //this also resets existing visuals
		traps.clear();

		GameScene.resetMap();
		Dungeon.observe();
	}

	@Override
	public void occupyCell(Char ch) {
		super.occupyCell(ch);

		if (ch == Dungeon.hero){
			switch (state){
				case START:
					//승강장 발판에 올라서면 열차에 탄다
					if (map[ch.pos] == Terrain.EMPTY_SP){
						queueProgress();
					}
					break;
				case CAR_1: case CAR_2: case CAR_3:
					if (ch.pos == goalCell()){
						queueProgress();
					} else if (inCorridor(ch.pos) && !corridorNotified){
						corridorNotified = true;
					}
					break;
			}
		}
	}

	//*****************
	// 객실 공격 패턴
	//*****************

	public static final int BULLET  = 0;
	public static final int MISSILE = 1;
	//3호차 낙석 (5x3 영역)
	private static final int ROCK    = 2;
	//3x3 폭격의 중심 칸. 피해는 MISSILE과 같고, 하늘에서 로켓이 떨어지는 이펙트가 여기에 나온다
	private static final int MISSILE_CENTER = 3;
	//포탑에서 일직선으로 쏘는 기관총. 한 턴에 명중하는 칸들은 포탑에 가까운 칸부터 순서대로 사격된다
	public static final int BULLET_LINE = 4;

	//예고된 공격 칸. 각 원소는 {칸, 남은 턴, 종류}
	private ArrayList<int[]> strikes = new ArrayList<>();
	private int hazardTurn = 0;
	private boolean corridorNotified = false;
	private int lurchTimer = 0;
	//Badder Bosses: 1호차 기관총 소사 횟수와, 남은 난사 턴 수
	private int volleyCount = 0;
	private int barrageTurns = 0;
	private static final int VOLLEYS_PER_BARRAGE = 3+2;
	private static final int BARRAGE_TURNS = 3;

	private static boolean badderBosses(){
		return Dungeon.isChallenged(Challenges.STRONGER_BOSSES);
	}

	private void resetHazards(){
		strikes.clear();
		hazardTurn = 0;
		lurchTimer = 0;
		volleyCount = 0;
		barrageTurns = 0;

		//남아 있는 예고 표시를 지운다
		synchronized (TargetedCell.cells){
			for (TargetedCell c : TargetedCell.cells.valueList()){
				c.time = 0;
			}
		}
	}

	//아직 떨어지지 않은 예고 공격이 남아 있는지
	public boolean hasPendingStrikes(){
		return !strikes.isEmpty();
	}

	public void addStrike(int cell, int turns, int type){
		if (cell < 0 || cell >= length()) return;
		//2호차 좌석은 로켓 폭발에 휘말리면 부서진다
		boolean seatTarget = isCar2Seat(cell) && (type == MISSILE || type == MISSILE_CENTER);
		if (solid[cell] && !seatTarget) return;
		for (int[] s : strikes){
			if (s[0] == cell && s[1] == turns && s[2] == type) return;
		}
		strikes.add(new int[]{cell, turns, type});
		GameScene.targetedCell(cell, strikeColor(type), turns);
	}

	//공격 종류별 예고 표시 색
	public static final int GUN_TARGET_COLOR     = 0xFFE020; //기관총: 노란색
	public static final int ROCKET_TARGET_COLOR  = 0xFF7A00; //로켓: 주황색
	public static final int ROCK_TARGET_COLOR    = 0xFF2020; //낙석: 빨간색
	public static final int LUGGAGE_TARGET_COLOR = 0xB060FF; //짐 경로: 보라색
	public static final int CHARGE_TARGET_COLOR  = 0xFF40B0; //포탑 레일 돌진: 분홍색

	private static int strikeColor(int type){
		switch (type){
			case BULLET: case BULLET_LINE:
				return GUN_TARGET_COLOR;
			case MISSILE: case MISSILE_CENTER:
				return ROCKET_TARGET_COLOR;
			case ROCK:
				return ROCK_TARGET_COLOR;
			default:
				return TargetedCell.DEFAULT_COLOR;
		}
	}

	//1호차 기관총 소사 한 번 (영웅 바로 옆 한 줄은 항상 비워 둔다)
	private void car1Volley(int hx){
		if (Random.Int(2) == 0){
			//앞을 막는 사격
			addColumn(hx, 1, BULLET);
			addColumn(hx+1, 1, BULLET);
			addColumn(hx+2, 1, BULLET);
		} else {
			//흩뿌리는 사격
			addColumn(hx-2, 1, BULLET);
			addColumn(hx, 1, BULLET);
			addColumn(hx+2, 1, BULLET);
		}
		//객실 후반부에서는 한 줄 더
		if (hx > (CAR_LEFT+CAR_RIGHT)/2){
			addColumn(hx + (Random.Int(2) == 0 ? -1 : 1)*Random.IntRange(3, 5), 1, BULLET);
		}
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP, 0.6f, 1.5f);
	}

	private void addColumn(int x, int turns, int type){
		if (x < CAR_LEFT || x > CAR_RIGHT) return;
		for (int y = CAR_TOP; y <= CAR_BOTTOM; y++){
			addStrike(cell(x, y), turns, type);
		}
	}

	//지붕 페이즈의 로켓은 아래쪽 열차 지붕에만 떨어진다 (낭떠러지, 포탑이 있는 위쪽 열차 제외)
	public int lowerRoofTop(){
		return lowerTrainTop();
	}

	public int lowerRoofBottom(){
		return lowerTrainTop() + (ROOF_BOTTOM-(ROOF_GAP_TOP+ROOF_GAP_ROWS));
	}

	//위쪽 열차의 맨 아랫줄(레일 구역 아래 난간 줄)도 로켓이 떨어질 수 있는가.
	//두 열차가 붙어 있거나, 떨어져 있어도 영웅이 위쪽 열차에 있으면 그렇다
	public boolean upperBottomTargetable(){
		if (coupled) return true;
		if (Dungeon.hero == null) return false;
		int x = Dungeon.hero.pos % width(), y = Dungeon.hero.pos / width();
		return x >= ROOF_LEFT && x <= ROOF_RIGHT && y >= ROOF_STATUE_TOP && y <= RAIL_Y+2;
	}

	//로켓이 떨어질 수 있는 맨 윗줄
	public int rocketTop(){
		return upperBottomTargetable() ? RAIL_Y+2 : lowerRoofTop();
	}

	//로켓이 떨어질 수 있는 칸: 아래쪽 열차 지붕 (+ 조건에 따라 위쪽 열차 맨 아랫줄)
	public boolean insideLowerRoof(int pos){
		int x = pos % width();
		int y = pos / width();
		if (x < ROOF_LEFT || x > ROOF_RIGHT) return false;
		if (y >= lowerRoofTop() && y <= lowerRoofBottom()) return true;
		return y == RAIL_Y+2 && upperBottomTargetable();
	}

	//지붕 페이즈에서는 폭발 중심을 로켓이 떨어질 수 있는 가장 가까운 줄로 옮긴다
	public int blastCenter(int center){
		if (state != State.ROOF) return center;
		int x = Math.max(ROOF_LEFT, Math.min(ROOF_RIGHT, center % width()));
		int y = center / width();
		int ny = Math.max(lowerRoofTop(), Math.min(lowerRoofBottom(), y));
		if (upperBottomTargetable() && Math.abs(y - (RAIL_Y+2)) < Math.abs(y - ny)){
			ny = RAIL_Y+2;
		}
		return cell(x, ny);
	}

	private boolean blastTarget(int c){
		return state == State.ROOF ? insideLowerRoof(c) : insideCar(c);
	}

	public void addBlast(int center, int turns){
		center = blastCenter(center);
		for (int i : PathFinder.NEIGHBOURS9){
			int c = center + i;
			if (blastTarget(c)) addStrike(c, turns, i == 0 ? MISSILE_CENTER : MISSILE);
		}
	}

	//피날레 마지막 대폭격용: 제외한 칸(안전지대)은 표시하지도, 터뜨리지도 않는다
	public void addBlastExcept(int center, int turns, java.util.Set<Integer> except){
		center = blastCenter(center);
		for (int i : PathFinder.NEIGHBOURS9){
			int c = center + i;
			if (except.contains(c)) continue;
			if (blastTarget(c)) addStrike(c, turns, i == 0 ? MISSILE_CENTER : MISSILE);
		}
	}

	//turns 턴 뒤에 이 칸에 떨어지는 공격이 이미 예고되어 있는지
	public boolean struckAt(int cell, int turns){
		for (int[] s : strikes){
			if (s[0] == cell && s[1] == turns) return true;
		}
		return false;
	}

	private float damageMulti(){
		return Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 1.25f : 1f;
	}

	//레벨이 직접 턴을 진행하기 위한 액터
	public static class HazardActor extends Actor {
		{
			//영웅이 움직인 뒤, 몹보다 먼저
			actPriority = MOB_PRIO+1;
		}

		@Override
		protected boolean act() {
			spend(TICK);
			if (Dungeon.level instanceof TrainBossLevel){
				//로켓이 떨어지는 동안에는 턴 진행을 멈추고, 착탄(피해 처리) 뒤에 다시 진행한다
				final HazardActor self = this;
				boolean waiting = ((TrainBossLevel) Dungeon.level).hazardTick(new Callback() {
					@Override
					public void call() {
						self.next();
					}
				});
				if (waiting) return false;
			}
			return true;
		}
	}

	@Override
	public Actor addRespawner() {
		HazardActor a = new HazardActor();
		Actor.add(a);
		return a;
	}

	//true를 돌려주면 onDone이 나중에 호출될 때까지 턴 진행을 멈춘다
	private boolean hazardTick(Callback onDone){
		//보스가 모두 쓰러졌는데 전투가 끝나지 않았다면 (저장/불러오기 등) 마무리한다
		if (state == State.ROOF){
			boolean bossAlive = false;
			for (Mob m : mobs){
				if (m instanceof TrainTurret && m.isAlive()) bossAlive = true;
			}
			if (!bossAlive) {
				queueProgress();
				return false;
			}
			//포탑이 예고한 공격을 처리한다
			return resolveStrikes(onDone);
		}

		if (state != State.CAR_1 && state != State.CAR_2 && state != State.CAR_3){
			return false;
		}
		if (Dungeon.hero == null || !Dungeon.hero.isAlive()){
			return false;
		}

		hazardTurn++;

		boolean waiting = resolveStrikes(onDone);
		if (lurchTimer > 0){
			lurchTimer--;
			if (lurchTimer == 0) doLurch();
		}

		int hx = Dungeon.hero.pos % width();
		int hy = Dungeon.hero.pos / width();

		//연결 통로에서는 자연 회복이 계속 돌아간다
		if (inCorridor(Dungeon.hero.pos)){
			LockedFloor lock = Dungeon.hero.buff(LockedFloor.class);
			if (lock != null) lock.addTime(2);
		}

		//영웅이 객실 밖(문, 연결 통로)에 있으면 새 공격은 하지 않는다
		if (!insideCar(Dungeon.hero.pos)) return waiting;

		switch (state){
			case CAR_1:
				//기관총 소사: 3턴마다 세로줄 단위 사격, 1턴 뒤 명중
				//Badder Bosses: 소사 5번마다 3턴 동안 매 턴 소사(난사)
				if (barrageTurns > 0){
					barrageTurns--;
					car1Volley(hx);
				} else if (hazardTurn % 3 == 1){
					car1Volley(hx);
					if (badderBosses() && ++volleyCount % VOLLEYS_PER_BARRAGE == 0){
						barrageTurns = BARRAGE_TURNS;
						yellAs("nozomi", "barrage_warn");
					}
				}
				break;

			case CAR_2:
				//미사일: 2턴마다 영웅 위치에 3x3 폭발 + 추가 2발(앞쪽 1발, 뒤쪽 1발). 2턴 뒤 폭발.
				//앞쪽에만 떨어지면 객차 끝에 다다랐을 때 전진할 틈이 사라지므로 뒤쪽에도 떨어뜨린다
				if (hazardTurn % 2 == 1){
					addBlast(Dungeon.hero.pos, 2);
					//Badder Bosses: 매번 로켓이 2발씩 더 떨어진다
					int extra = 2 + (badderBosses() ? 2 : 0);
					for (int i = 0; i < extra; i++){
						addBlast(cell(car2RocketX(hx, i % 2 == 0), Random.IntRange(CAR_TOP, CAR_BOTTOM)), 2);
					}
					Sample.INSTANCE.play(Assets.Sounds.CHARGEUP, 0.6f, 0.8f);
				}
				break;

			case CAR_3:
				//낙석: 영웅 주변 가로 5칸 x 세로 3칸 (앞쪽으로 치우침), 2턴 뒤 명중.
				//떨어진 뒤 3턴을 쉬고 다음 낙석을 예고한다 (6턴 주기)
				if (hazardTurn % 6 == 1){
					for (int y = hy-1; y <= hy+1; y++){
						for (int x = hx-1; x <= hx+3; x++){
							if (insideCar(cell(x, y))) addStrike(cell(x, y), 2, ROCK);
						}
					}
				}
				//급가속: 6턴마다 예고, 2턴 뒤 발동. 낙석 예고 3턴 뒤에 예고해서 두 패턴이 겹치지 않는다
				//(낙석 예고 1 → 낙하 3 → 급가속 예고 4 → 발동 6 → 다음 낙석 예고 7)
				if (hazardTurn % 6 == 4 && lurchTimer == 0){
					lurchTimer = 2;
					//객실 앞쪽에 짐 더미가 쏟아지고, 급가속 때 미끄러질 경로를 표시한다
					spawnSlidingLuggage(hx);
					markLuggagePaths(2);
					yellAs("nozomi", "lurch_warn");
					for (int x : POLES_X){
						CellEmitter.get(cell(x, MID_Y)).burst(Speck.factory(Speck.LIGHT), 4);
					}
					Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
				}
				break;
		}
		return waiting;
	}

	//2호차 추가 로켓의 x좌표: 영웅에게서 2~7칸 떨어진 앞쪽(오른쪽) 또는 뒤쪽(왼쪽). 그쪽에 자리가 없으면 반대쪽
	private int car2RocketX(int hx, boolean front){
		for (int side = 0; side < 2; side++){
			boolean f = front == (side == 0);
			int lo = f ? hx + 2 : Math.max(CAR_LEFT, hx - 7);
			int hi = f ? Math.min(CAR_RIGHT, hx + 7) : hx - 2;
			lo = Math.max(lo, CAR_LEFT);
			hi = Math.min(hi, CAR_RIGHT);
			if (lo <= hi) return Random.IntRange(lo, hi);
		}
		return Math.max(CAR_LEFT, Math.min(CAR_RIGHT, hx));
	}

	//하늘에서 로켓이 떨어지고, 땅에 닿으면 3x3 범위에 폭발 이펙트를 낸다 (피해는 이미 처리됨)
	private void rocketFall(final int center, ArrayList<int[]> firing, final HashSet<Char> hit, final Callback onLanded){
		final HashSet<Integer> blastCells = new HashSet<>();
		for (int[] s : firing){
			if ((s[2] == MISSILE || s[2] == MISSILE_CENTER)
					&& (s[0] == center || adjacent(center, s[0]))){
				blastCells.add(s[0]);
			}
		}
		//로켓은 높은 곳에서 떨어지므로 벽 위의 전장의 안개에 가리지 않게 안개 위에 그린다
		Emitter rocketEmitter = GameScene.emitterOverFog();
		if (rocketEmitter == null) rocketEmitter = CellEmitter.center(center);
		PointF rp = DungeonTilemap.tileToWorld(center);
		rocketEmitter.pos(rp.x + DungeonTilemap.SIZE/2f, rp.y + DungeonTilemap.SIZE/2f);
		rocketEmitter.burst(RocketStrikeParticle.factory(new Callback() {
			@Override
			public void call() {
				if (Dungeon.level == TrainBossLevel.this) {
					for (int c : blastCells){
						if (heroFOV[c]) {
							CellEmitter.center(c).burst(BlastParticle.FACTORY, c == center ? 8 : 4);
							CellEmitter.get(c).burst(SmokeParticle.FACTORY, 2);
						}
					}
					playBlastSound();
					Camera.main.shake(2, 0.3f);
					//폭발과 동시에 피해
					for (int c : blastCells){
						strikeHit(Actor.findChar(c), MISSILE, hit);
						destroySeat(c);
					}
				}
				onLanded.call();
			}
		}), RocketStrikeParticle.TRAIL+1);
	}

	private boolean isCar2Seat(int cell){
		return state == State.CAR_2 && insideCar(cell) && map[cell] == Terrain.STATUE;
	}

	//로켓 폭발에 휘말린 2호차 좌석을 부순다
	private void destroySeat(int cell){
		if (!isCar2Seat(cell)) return;
		Level.set(cell, Terrain.EMPTY_DECO, this);
		GameScene.updateMap(cell);
		if (heroFOV[cell]){
			CellEmitter.get(cell).burst(Speck.factory(Speck.WOOL), 4);
			CellEmitter.get(cell).burst(Speck.factory(Speck.ROCK), 3);
		}
	}

	//예고된 공격에 맞을 때마다 보스 점수 200점 감점 (10층 보스는 bossScores[1]).
	//점수가 한 번이라도 깎이면 보스 도전 뱃지(BOSS_CHALLENGE_2)를 받을 수 없다
	public static final int HIT_SCORE_PENALTY = 200;

	public static void bossScorePenalty(){
		Statistics.qualifiedForBossChallengeBadge = false;
		Statistics.bossScores[1] -= HIT_SCORE_PENALTY;
		Statistics.scoreAlert(-HIT_SCORE_PENALTY, "boss");
	}

	//칸 하나의 공격이 캐릭터에게 명중. 같은 공격 묶음에서는 한 번만 맞는다
	private void strikeHit(Char ch, int type, HashSet<Char> hit){
		if (ch == null || !ch.isAlive() || hit.contains(ch) || ch instanceof TrainTurret) return;
		hit.add(ch);

		int dmg;
		Object src;
		switch (type){
			case BULLET: default:
				dmg = Random.NormalIntRange(5, 10);
				src = new MachineGun();
				break;
			case MISSILE: case MISSILE_CENTER:
				dmg = Random.NormalIntRange(6, 12);
				src = new Missile();
				break;
			case ROCK:
				dmg = Random.NormalIntRange(5, 10);
				src = new FallingRock();
				break;
		}
		dmg = Math.round(dmg * damageMulti());
		dmg -= ch.drRoll();
		if (dmg > 0){
			ch.damage(dmg, src);
		}
		if (ch == Dungeon.hero){
			bossScorePenalty();
			Dungeon.hero.interrupt();
			//지붕에서는 포탑의 히카리와 노조미가 맞은 영웅을 놀린다
			if (state == State.ROOF){
				for (Mob m : mobs){
					if (m instanceof TrainTurret && m.isAlive()) ((TrainTurret) m).onHeroHit();
				}
			}
		}
	}

	//true를 돌려주면 로켓이 모두 떨어진 뒤 onDone을 호출한다
	private boolean resolveStrikes(final Callback onDone){
		ArrayList<int[]> firing = new ArrayList<>();
		for (int[] s : strikes.toArray(new int[0][])){
			s[1]--;
			if (s[1] <= 0){
				strikes.remove(s);
				firing.add(s);
			}
		}
		if (firing.isEmpty()) return false;

		final HashSet<Char> hit = new HashSet<>();
		boolean bullet = false, missile = false, rock = false;

		//중심 칸이 함께 터지는 폭격 칸은 로켓이 땅에 닿을 때 폭발 이펙트를 보여 준다
		HashSet<Integer> centers = new HashSet<>();
		for (int[] s : firing){
			if (s[2] == MISSILE_CENTER) centers.add(s[0]);
		}
		HashSet<Integer> delayedBlast = new HashSet<>();
		for (int[] s : firing){
			if (s[2] != MISSILE && s[2] != MISSILE_CENTER) continue;
			for (int c : centers){
				if (heroFOV[c] && (adjacent(c, s[0]) || c == s[0])) { delayedBlast.add(s[0]); break; }
			}
		}
		final ArrayList<Integer> visibleCenters = new ArrayList<>();
		for (int c : centers){
			if (heroFOV[c]) visibleCenters.add(c);
		}
		boolean anyRocketVisible = !visibleCenters.isEmpty();

		//지붕 페이즈에서는 예고한 사격(일직선, 세로줄 모두)이 나갈 때 포탑이 기관총을 쏘는 동작을 한다
		if (state == State.ROOF){
			for (int[] s : firing){
				if (s[2] == BULLET || s[2] == BULLET_LINE){
					TrainTurret t = turret();
					if (t != null) t.playFire(false);
					break;
				}
			}
		}

		//일직선 기관총: 포탑이 살아 있으면 포탑에서부터 순서대로 사격 이펙트를 내고, 총알이 닿을 때 피해를 준다
		TrainTurret shooter = null;
		for (Mob m : mobs){
			if (m instanceof TrainTurret && m.isAlive() && m.sprite != null) shooter = (TrainTurret) m;
		}
		final ArrayList<Integer> lineCells = new ArrayList<>();
		for (int[] s : firing){
			if (s[2] == BULLET_LINE && !lineCells.contains(s[0])) lineCells.add(s[0]);
		}
		boolean animateLine = shooter != null && !lineCells.isEmpty() && Dungeon.hero.sprite != null;

		//세로줄 사격(1호차, 횡이동)은 모든 줄이 동시에 위에서 아래로 순서대로 터진다
		final java.util.TreeMap<Integer, ArrayList<Integer>> columns = new java.util.TreeMap<>();
		if (Dungeon.hero.sprite != null){
			for (int[] s : firing){
				if (s[2] != BULLET) continue;
				int x = s[0] % width();
				if (!columns.containsKey(x)) columns.put(x, new ArrayList<Integer>());
				if (!columns.get(x).contains(s[0])) columns.get(x).add(s[0]);
			}
			for (ArrayList<Integer> col : columns.values()) java.util.Collections.sort(col);
		}
		boolean animateColumns = !columns.isEmpty();
		if (animateLine){
			final int from = shooter.pos; //정렬 기준
			java.util.Collections.sort(lineCells, new java.util.Comparator<Integer>() {
				@Override
				public int compare(Integer a, Integer b) {
					return Float.compare(trueDistance(from, a), trueDistance(from, b));
				}
			});
		}

		for (int[] s : firing){
			int cell = s[0];
			int type = s[2];

			if (heroFOV[cell]){
				switch (type){
					case BULLET:
						if (!animateLine && !animateColumns) {
							CellEmitter.get(cell).burst(SmokeParticle.FACTORY, 2);
							CellEmitter.center(cell).burst(BlastParticle.FACTORY, 2);
						}
						break;
					case MISSILE: case MISSILE_CENTER:
						if (!delayedBlast.contains(cell)) {
							CellEmitter.center(cell).burst(BlastParticle.FACTORY, 4);
							CellEmitter.get(cell).burst(SmokeParticle.FACTORY, 2);
						}
						break;
					case ROCK:
						CellEmitter.get(cell - width()).start(Speck.factory(Speck.ROCK), 0.07f, 10);
						CellEmitter.get(cell).burst(Speck.factory(Speck.DUST), 3);
						break;
				}
			}
			//순서대로 쏘는 탄환은 닿을 때 피해를 준다
			if (type == BULLET && animateColumns) continue;
			if (type == BULLET_LINE){
				if (!animateLine){
					if (heroFOV[cell]) {
						CellEmitter.get(cell).burst(SmokeParticle.FACTORY, 2);
						CellEmitter.center(cell).burst(BlastParticle.FACTORY, 2);
					}
					bullet = true;
					strikeHit(Actor.findChar(cell), BULLET, hit);
				}
				continue;
			}
			if (type == BULLET) bullet = true;
			if (type == MISSILE || type == MISSILE_CENTER) missile = true;
			if (type == ROCK) rock = true;

			//로켓이 떨어지는 칸은 착탄할 때 피해를 준다
			if (delayedBlast.contains(cell)) continue;
			strikeHit(Actor.findChar(cell), type, hit);
			if (type == MISSILE || type == MISSILE_CENTER) destroySeat(cell);
		}

		if (bullet)  playGunSound(Random.Float(1.3f, 1.6f));
		//로켓이 보이면 폭발음과 화면 흔들림은 로켓이 땅에 닿을 때 낸다
		if (missile && !anyRocketVisible) {
			playBlastSound();
			Camera.main.shake(2, 0.3f);
		}
		if (rock) {
			Sample.INSTANCE.play(Assets.Sounds.ROCKS);
			Camera.main.shake(3, 0.5f);
		}

		if (!anyRocketVisible && !animateLine && !animateColumns) return false;

		//이펙트가 모두 끝나면 턴 진행을 재개한다
		final int[] remaining = new int[]{visibleCenters.size() + (animateLine ? 1 : 0) + columns.size()};
		Callback finished = new Callback() {
			@Override
			public void call() {
				remaining[0]--;
				if (remaining[0] == 0) onDone.call();
			}
		};

		//로켓은 이펙트가 먼저 보이고, 땅에 닿는 순간 폭발과 피해가 함께 들어간다
		for (int c : visibleCenters){
			rocketFall(c, firing, hit, finished);
		}
		if (animateLine){
			serialShot(lineCells, hit, finished);
		}
		for (ArrayList<Integer> col : columns.values()){
			serialShot(col, hit, finished);
		}
		return true;
	}

	//여러 줄의 사격이나 여러 발의 로켓이 한꺼번에 소리를 내면 겹쳐서 너무 커지거나 중간에 끊긴다.
	//같은 효과음은 짧은 간격 안에 한 번만 낸다
	private static final float GUN_SOUND_GAP   = 0.06f;
	private static final float BLAST_SOUND_GAP = 0.15f;
	private static float lastGunSound   = -1f;
	private static float lastBlastSound = -1f;

	private static void playGunSound(float pitch){
		if (Game.timeTotal >= lastGunSound && Game.timeTotal - lastGunSound < GUN_SOUND_GAP) return;
		lastGunSound = Game.timeTotal;
		Sample.INSTANCE.play(Assets.Sounds.HIT_CRUSH, 0.7f, pitch);
	}

	private static void playBlastSound(){
		if (Game.timeTotal >= lastBlastSound && Game.timeTotal - lastBlastSound < BLAST_SOUND_GAP) return;
		lastBlastSound = Game.timeTotal;
		Sample.INSTANCE.play(Assets.Sounds.BLAST);
	}

	//GunStorm.serialShot()과 같은 방식: 주어진 순서대로 0.02초 간격으로 한 칸씩 사격한다.
	//사격된 칸에는 Gun.Bullet처럼 연기와 폭발 입자가 나오고, 그 순간 피해를 준다
	private static final float SERIAL_SHOT_GAP = 0.02f;

	private void serialShot(final ArrayList<Integer> cells, final HashSet<Char> hit, final Callback onDone){
		final Group parent = Dungeon.hero.sprite.parent;
		for (int i = 0; i < cells.size(); i++){
			final int c = cells.get(i);
			final boolean last = i == cells.size()-1;
			parent.add(new Tweener(parent, i * SERIAL_SHOT_GAP) {
				@Override
				protected void updateValues(float progress) {}

				@Override
				protected void onComplete() {
					super.onComplete();
					if (Dungeon.level == TrainBossLevel.this) {
						playGunSound(Random.Float(0.33f, 0.66f));
						if (heroFOV[c]) {
							CellEmitter.get(c).burst(SmokeParticle.FACTORY, 2);
							CellEmitter.center(c).burst(BlastParticle.FACTORY, 2);
						}
						strikeHit(Actor.findChar(c), BULLET, hit);
					}
					if (last) onDone.call();
				}
			});
		}
	}



	private boolean nearPole(int pos){
		for (int i : PathFinder.NEIGHBOURS8){
			int c = pos + i;
			if (c >= 0 && c < length() && map[c] == Terrain.STATUE) return true;
		}
		return false;
	}

	//*****************
	// 3호차: 미끄러지는 짐
	//*****************

	//짐 더미는 공격해서 부술 수 있는 패시브 몹(TrainLuggage)이다
	private static final int LUGGAGE_SLIDE = 6;
	private static final int LUGGAGE_MAX = 6;
	private static final int LUGGAGE_BADDER = 4;
	private static final int LUGGAGE_MAX_BADDER = 8;
	private static final int LUGGAGE_MIN = 2;

	private void spawnSlidingLuggage(int hx){
		int maxX = CAR_RIGHT-1; //문 바로 앞 줄에는 두지 않는다
		//영웅 앞쪽 3칸부터. 앞쪽이 좁으면 영웅 바로 앞 칸까지 당겨서라도 영웅 앞에 쏟아진다
		int minX = Math.max(CAR_LEFT+1, Math.min(hx+3, maxX-1));
		minX = Math.max(minX, hx+1);
		if (minX > maxX) return;
		int count = hx > (CAR_LEFT+CAR_RIGHT)/2 ? 3 : 2;
		//Badder Bosses: 매번 짐 4개가 쏟아지고, 최대 개수도 늘어난다
		if (badderBosses()) count = LUGGAGE_BADDER;
		//객차 안의 짐은 최대 개수까지만 쌓이지만, 최대치에 닿아 있어도 매번 최소 2개는 쏟아진다
		int max = badderBosses() ? LUGGAGE_MAX_BADDER : LUGGAGE_MAX;
		count = Math.max(LUGGAGE_MIN, Math.min(count, max - luggagePiles().size()));
		for (int tries = 0; tries < 200 && count > 0; tries++){
			int c = cell(Random.IntRange(minX, maxX), Random.IntRange(CAR_TOP, CAR_BOTTOM));
			if (map[c] != Terrain.EMPTY || Actor.findChar(c) != null || heaps.get(c) != null) continue;
			TrainLuggage luggage = new TrainLuggage();
			luggage.pos = c;
			GameScene.add(luggage);
			if (heroFOV[c]) CellEmitter.get(c).burst(Speck.factory(Speck.DUST), 4);
			count--;
		}
		Sample.INSTANCE.play(Assets.Sounds.ROCKS, 0.6f, 1.2f);
	}

	private ArrayList<TrainLuggage> luggagePiles(){
		ArrayList<TrainLuggage> piles = new ArrayList<>();
		for (Mob m : mobs){
			if (m instanceof TrainLuggage && m.isAlive() && insideCar(m.pos)) piles.add((TrainLuggage) m);
		}
		//왼쪽(뒤쪽) 짐부터 움직여야 서로 막히지 않는다
		piles.sort((a, b) -> Integer.compare(a.pos % width(), b.pos % width()));
		return piles;
	}

	//짐이 미끄러질 칸들 (캐릭터는 무시하고 지형만 본다)
	private ArrayList<Integer> luggagePath(int pile){
		ArrayList<Integer> path = new ArrayList<>();
		int cur = pile;
		for (int i = 0; i < LUGGAGE_SLIDE; i++){
			int next = cur - 1;
			if (next % width() < CAR_LEFT || solid[next]) break;
			path.add(next);
			cur = next;
		}
		return path;
	}

	private void markLuggagePaths(int turns){
		for (TrainLuggage pile : luggagePiles()){
			for (int c : luggagePath(pile.pos)){
				GameScene.targetedCell(c, LUGGAGE_TARGET_COLOR, turns);
			}
		}
	}

	private void slideLuggage(){
		for (TrainLuggage pile : luggagePiles()){
			int start = pile.pos;
			int cur = start;
			boolean crashed = false;
			for (int i = 0; i < LUGGAGE_SLIDE; i++){
				int next = cur - 1;
				if (next % width() < CAR_LEFT){
					//뒤쪽 벽에 부딪혀 부서진다
					crashed = true;
					break;
				}
				if (solid[next]) break;
				Char ch = Actor.findChar(next);
				if (ch instanceof TrainLuggage) break; //다른 짐에 걸려 멈춘다
				if (ch != null){
					int dmg = Math.round(Random.NormalIntRange(6, 12) * damageMulti()) - ch.drRoll();
					if (dmg > 0) ch.damage(dmg, new LuggageHit());
					if (ch.isAlive()) Buff.prolong(ch, Paralysis.class, 1f);
					if (ch == Dungeon.hero){
						bossScorePenalty();
						Dungeon.hero.interrupt();
					}
					Sample.INSTANCE.play(Assets.Sounds.HIT_CRUSH);
					break;
				}
				if (heroFOV[next]) CellEmitter.get(next).burst(Speck.factory(Speck.DUST), 2);
				cur = next;
			}
			if (cur != start){
				pile.pos = cur;
				if (pile.sprite != null) pile.sprite.move(start, cur);
				occupyCell(pile);
			}
			if (crashed){
				pile.crash();
			}
		}
	}

	private void doLurch(){
		Camera.main.shake(4, 0.7f);
		Sample.INSTANCE.play(Assets.Sounds.ROCKS);
		GLog.w(Messages.get(this, "lurch"));

		//짐이 먼저 뒤로 미끄러진다
		slideLuggage();

		ArrayList<Char> targets = new ArrayList<>();
		for (Char ch : Actor.chars()){
			if (insideCar(ch.pos) && !nearPole(ch.pos) && !(ch instanceof TrainLuggage)){
				targets.add(ch);
			}
		}
		//왼쪽에 있는 캐릭터부터 밀어야 서로 막히지 않는다
		targets.sort((a, b) -> Integer.compare(a.pos % width(), b.pos % width()));

		for (Char ch : targets){
			int x = ch.pos % width();
			int y = ch.pos / width();
			int dest = cell(Math.max(CAR_LEFT, x - 6), y);
			if (dest == ch.pos) continue;
			Ballistica trajectory = new Ballistica(ch.pos, dest, Ballistica.MAGIC_BOLT);
			WandOfBlastWave.throwChar(ch, trajectory, 4, false, false, new Lurch());
			if (ch == Dungeon.hero){
				Dungeon.hero.interrupt();
			}
		}
	}

	//사망 원인
	public static class MachineGun implements Hero.Doom {
		@Override
		public void onDeath() {
			Dungeon.fail(this);
			GLog.n(Messages.get(TrainBossLevel.class, "machinegun_death"));
		}
	}

	public static class Missile implements Hero.Doom {
		@Override
		public void onDeath() {
			Dungeon.fail(this);
			GLog.n(Messages.get(TrainBossLevel.class, "missile_death"));
		}
	}

	public static class FallingRock implements Hero.Doom {
		@Override
		public void onDeath() {
			Dungeon.fail(this);
			GLog.n(Messages.get(TrainBossLevel.class, "rock_death"));
		}
	}

	public static class Lurch {}

	public static class LuggageHit implements Hero.Doom {
		@Override
		public void onDeath() {
			Dungeon.fail(this);
			GLog.n(Messages.get(TrainBossLevel.class, "luggage_death"));
		}
	}

	//*****************
	// 저장/불러오기
	//*****************

	private static final String STATE        = "state";
	private static final String STORED_ITEMS = "storeditems";
	private static final String STRIKES      = "strikes";
	private static final String HAZARD_TURN  = "hazard_turn";
	private static final String VOLLEY_COUNT = "volley_count";
	private static final String BARRAGE_TURNS_KEY = "barrage_turns";
	private static final String LURCH_TIMER  = "lurch_timer";
	private static final String COUPLED      = "coupled";
	private static final String SEPARATE_PENDING = "separate_pending";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put( STATE, state );
		bundle.put( STORED_ITEMS, storedItems );

		int[] flat = new int[strikes.size()*3];
		for (int i = 0; i < strikes.size(); i++){
			System.arraycopy(strikes.get(i), 0, flat, i*3, 3);
		}
		bundle.put( STRIKES, flat );
		bundle.put( HAZARD_TURN, hazardTurn );
		bundle.put( VOLLEY_COUNT, volleyCount );
		bundle.put( BARRAGE_TURNS_KEY, barrageTurns );
		bundle.put( LURCH_TIMER, lurchTimer );
		bundle.put( COUPLED, coupled );
		bundle.put( SEPARATE_PENDING, separatePending );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		state = bundle.getEnum( STATE, State.class );
		coupled = bundle.getBoolean( COUPLED );
		separatePending = bundle.getBoolean( SEPARATE_PENDING );
		//레일 받침 칸과 승강장 안개는 상태에 따라 달라지므로 상태를 읽은 뒤 다시 계산한다
		buildFlagMaps();
		cleanWalls();

		storedItems.clear();
		for (Bundlable item : bundle.getCollection(STORED_ITEMS)){
			storedItems.add( (Item)item );
		}

		strikes.clear();
		if (bundle.contains(STRIKES)) {
			int[] flat = bundle.getIntArray(STRIKES);
			for (int i = 0; i + 2 < flat.length; i += 3) {
				strikes.add(new int[]{flat[i], flat[i + 1], flat[i + 2]});
			}
		}
		hazardTurn = bundle.getInt( HAZARD_TURN );
		volleyCount = bundle.getInt( VOLLEY_COUNT );
		barrageTurns = bundle.getInt( BARRAGE_TURNS_KEY );
		lurchTimer = bundle.getInt( LURCH_TIMER );
	}

	//*****************
	// 기타
	//*****************

	@Override
	protected void createMobs() {
		//보스는 지붕 페이즈에서 등장한다
	}

	@Override
	protected void createItems() {
		Random.pushGenerator(Random.Long());
			ArrayList<Item> bonesItems = Bones.get();
			if (bonesItems != null) {
				int pos;
				do {
					pos = cell(Random.IntRange(PLAT_LEFT, PLAT_LEFT+PLAT_AREA_W-1), Random.IntRange(PLAT_TOP, PLAT_TOP+1));
				} while (pos == entrance() || solid[pos]);
				for (Item i : bonesItems) {
					drop(i, pos).setHauntedIfCursed().type = Heap.Type.REMAINS;
				}
			}
		Random.popGenerator();
	}

	@Override
	public ArrayList<Item> getItemsToPreserveFromSealedResurrect() {
		ArrayList<Item> items = super.getItemsToPreserveFromSealedResurrect();
		items.addAll(storedItems);
		return items;
	}

	//하차 위치 근처 (선로 오른쪽 끝, 발판, 출구 구역)
	private int randomAlightCell(){
		int pos;
		int tries = 100;
		do {
			pos = cell(Random.IntRange(PLAT_RIGHT-PLAT_AREA_W-1, PLAT_RIGHT), Random.IntRange(PLAT_TRACK, PLAT_BOTTOM));
			tries--;
		} while (tries > 0 && (solid[pos] || pit[pos] || map[pos] == Terrain.EXIT || map[pos] == Terrain.ENTRANCE || pos == Dungeon.hero.pos));
		return pos;
	}

	public int randomRoofCell(){
		int pos;
		int tries = 100;
		do {
			pos = cell(Random.IntRange(ROOF_LEFT, ROOF_RIGHT), Random.IntRange(RAIL_Y+1, ROOF_BOTTOM));
			tries--;
		} while (tries > 0 && (solid[pos] || map[pos] == Terrain.EXIT || map[pos] == Terrain.ENTRANCE));
		return pos;
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		int center;
		switch (state){
			case START: center = platformEntranceCell(); break;
			case WON: center = platformAlightCell(); break;
			case ROOF: center = roofHeroStart(); break;
			default: center = startCell(); break;
		}
		ArrayList<Integer> candidates = new ArrayList<>();
		for (int i : PathFinder.NEIGHBOURS8){
			int cell = center + i;
			if (passable[cell]
					&& Actor.findChar(cell) == null
					&& (!Char.hasProp(ch, Char.Property.LARGE) || openSpace[cell])){
				candidates.add(cell);
			}
		}

		if (candidates.isEmpty()){
			return -1;
		} else {
			return Random.element(candidates);
		}
	}

	@Override
	public Group addVisuals() {
		//Level.addVisuals와 같지만, 낭떠러지 바람은 따로 묶어서 지붕 페이즈용으로 바꿔 끼울 수 있게 한다
		if (visuals == null || visuals.parent == null){
			visuals = new Group();
		} else {
			visuals.clear();
			visuals.camera = null;
		}
		windGroup = new Group();
		visuals.add(windGroup);
		for (int i=0; i < length(); i++) {
			if (pit[i] && i >= width() && water[i-width()]) {
				visuals.add( new FlowParticle.Flow( i - width() ) );
			}
		}
		//승강장은 감옥 타일셋이므로 감옥 횃불을 그대로 쓴다
		if (onPlatform()) PrisonLevel.addPrisonVisuals(this, visuals);
		seamSparks = null;
		updateSeamSparks();
		updateRoofWind();
		return visuals;
	}

	//지붕 페이즈에서는 낭떠러지 바람이 열차 반대 방향(왼쪽)으로 빠르게 지나간다.
	//열차가 붙고 떨어지면 낭떠러지 칸이 바뀌므로 다시 만든다
	private Group windGroup;

	private void updateRoofWind(){
		if (windGroup == null) return;
		windGroup.clear();
		for (int i = 0; i < length(); i++){
			if (!pit[i]) continue;
			windGroup.add(state == State.ROOF ? new TrainWindParticle.Wind(i) : new WindParticle.Wind(i));
		}
	}

	//두 열차가 붙어 있으면 맞닿은 이음매(위쪽 열차 맨 아랫줄과 아래쪽 열차 맨 윗줄 사이)에서 불꽃이 계속 튄다
	private Emitter seamSparks;

	//쇠가 긁히는 주황·노란 불꽃
	private static final Emitter.Factory SEAM_SPARK = new Emitter.Factory() {
		@Override
		public void emit(Emitter emitter, int index, float x, float y) {
			SparkParticle p = (SparkParticle) emitter.recycle(SparkParticle.class);
			p.reset(x, y);
			p.color(Random.oneOf(0xFFF0A0, 0xFFC040, 0xFF8A20, 0xFF6A10));
			//기본 불꽃보다 크고 빠르게, 위쪽으로 넓게 흩뿌린다
			p.setMaxSize(Random.Float(5, 8));
			p.speed.polar(-Random.Float(0.15f, 2.99f), Random.Float(40, 110));
			p.acc.set(0, 160);
		}

		//가산 혼합을 쓰면 파란 지붕 위에서 하얗게 바래므로 색을 그대로 그린다
		@Override
		public boolean lightMode() {
			return false;
		}
	};

	private void updateSeamSparks(){
		if (seamSparks != null){
			seamSparks.on = false;
			seamSparks.killAndErase();
			seamSparks = null;
		}
		if (visuals == null || state != State.ROOF || !coupled) return;
		seamSparks = new Emitter();
		//본 차량과 뒤쪽 객차 모두 (연결부 칸 포함)
		int left = REAR_CAR_LEFT, right = ROOF_RIGHT;
		seamSparks.pos(left*DungeonTilemap.SIZE, lowerTrainTop()*DungeonTilemap.SIZE - 1,
				(right-left+1)*DungeonTilemap.SIZE, 2);
		seamSparks.pour(SEAM_SPARK, 0.006f);
		visuals.add(seamSparks);
	}

	//승강장에서는 선로를, 지붕에서는 포탑 레일을 그린다
	private void updateRailVisual(){
		updateSeamSparks();
		updateRoofWind();
		for (CustomTilemap t : customWalls.toArray(new CustomTilemap[0])){
			if (t instanceof TrainVisual){
				((TrainVisual) t).remove();
				customWalls.remove(t);
			} else if (t instanceof NextRegionWalls){
				((NextRegionWalls) t).remove();
				customWalls.remove(t);
			}
		}
		for (CustomTilemap t : customTiles.toArray(new CustomTilemap[0])){
			if (t instanceof RailVisual){
				((RailVisual) t).remove();
				customTiles.remove(t);
			} else if (t instanceof RoofRailingVisual){
				((RoofRailingVisual) t).remove();
				customTiles.remove(t);
			} else if (t instanceof NoseVisual){
				((NoseVisual) t).remove();
				customTiles.remove(t);
			} else if (t instanceof GangwayVisual){
				((GangwayVisual) t).remove();
				customTiles.remove(t);
			} else if (t instanceof RoofSideVisual){
				((RoofSideVisual) t).remove();
				customTiles.remove(t);
			} else if (t instanceof NextRegionFloor){
				((NextRegionFloor) t).remove();
				customTiles.remove(t);
			} else if (t instanceof TrackVisual){
				((TrackVisual) t).remove();
				customTiles.remove(t);
			} else if (t instanceof PlatformVisual){
				((PlatformVisual) t).remove();
				customTiles.remove(t);
			} else if (t instanceof StairsVisual){
				((StairsVisual) t).remove();
				customTiles.remove(t);
			} else if (t instanceof FenceVisual){
				((FenceVisual) t).remove();
				customTiles.remove(t);
			} else if (t instanceof DeckVisual){
				((DeckVisual) t).remove();
				customTiles.remove(t);
			} else if (t instanceof ArchVisual){
				((ArchVisual) t).remove();
				customTiles.remove(t);
			}
		}
		if (onPlatform()){
			//다리 오른쪽(출구 쪽)은 다음 계층 타일셋으로 그린다. 선로·계단·발판 그림은 그 위에 그대로 얹힌다
			NextRegionFloor nextFloor = new NextRegionFloor();
			nextFloor.setRect(NEXT_REGION_LEFT, 0, width()-NEXT_REGION_LEFT, height());
			customTiles.add(nextFloor);
			GameScene.add(nextFloor, false);
			NextRegionWalls nextWalls = new NextRegionWalls();
			nextWalls.setRect(NEXT_REGION_LEFT, 0, width()-NEXT_REGION_LEFT, height());
			customWalls.add(nextWalls);
			GameScene.add(nextWalls, true);

			//다리 나무 바닥 (선로·울타리 밑에 깔리도록 먼저 넣는다)과 낭떠러지 쪽 아치
			DeckVisual deck = new DeckVisual();
			deck.setRect(BRIDGE_LEFT, PLAT_UPPER_EDGE, BRIDGE_RIGHT-BRIDGE_LEFT+1, PLAT_LOWER_EDGE-PLAT_UPPER_EDGE+1);
			customTiles.add(deck);
			GameScene.add(deck, false);
			ArchVisual arch = new ArchVisual();
			arch.setRect(BRIDGE_LEFT, PLAT_LOWER_EDGE+1, BRIDGE_RIGHT-BRIDGE_LEFT+1, 2);
			customTiles.add(arch);
			GameScene.add(arch, false);

			TrackVisual track = new TrackVisual();
			track.setRect(PLAT_LEFT-TRACK_EXT, PLAT_TRACK, PLAT_RIGHT-PLAT_LEFT+1+2*TRACK_EXT, 2);
			customTiles.add(track);
			GameScene.add(track, false);

			//입구 쪽 올라가는 계단, 출구 쪽 내려가는 계단 (각 3x2)
			StairsVisual up = new StairsVisual();
			up.down = false;
			up.pos(PLAT_LEFT, PLAT_TOP);
			customTiles.add(up);
			GameScene.add(up, false);
			StairsVisual down = new StairsVisual();
			down.down = true;
			down.pos(PLAT_RIGHT-PLAT_AREA_W+1, PLAT_BOTTOM-1);
			customTiles.add(down);
			GameScene.add(down, false);

			//다리 양쪽 철제 울타리
			FenceVisual upperFence = new FenceVisual();
			upperFence.setRect(BRIDGE_LEFT, PLAT_UPPER_EDGE, BRIDGE_RIGHT-BRIDGE_LEFT+1, 1);
			customTiles.add(upperFence);
			GameScene.add(upperFence, false);
			FenceVisual lowerFence = new FenceVisual();
			lowerFence.setRect(BRIDGE_LEFT, PLAT_LOWER_EDGE, BRIDGE_RIGHT-BRIDGE_LEFT+1, 1);
			customTiles.add(lowerFence);
			GameScene.add(lowerFence, false);

			//윗선로에 서 있는 열차. 승강장 발판 쪽으로 차체가 솟아 보이므로 캐릭터보다 위 레이어에 그린다
			//4페이즈가 끝난 뒤(하차한 승강장)에는 열차가 떠나고 없다
			if (state == State.START){
				TrainVisual train = new TrainVisual();
				train.setRect(TRAIN_LEFT, PLAT_TRACK-1, TRAIN_RIGHT-TRAIN_LEFT+1, 2);
				customWalls.add(train);
				GameScene.add(train, true);
			}

			//승강장 발판 두 곳 (왼쪽 위, 오른쪽 아래)
			PlatformVisual upper = new PlatformVisual();
			upper.pos(PLAT_LEFT, PLAT_UPPER_EDGE);
			customTiles.add(upper);
			GameScene.add(upper, false);
			PlatformVisual lower = new PlatformVisual();
			lower.pos(PLAT_RIGHT-PLAT_AREA_W+1, PLAT_LOWER_EDGE);
			customTiles.add(lower);
			GameScene.add(lower, false);
		}
		if (state == State.ROOF){
			addCarVisuals(ROOF_LEFT, ROOF_RIGHT, true);
			addCarVisuals(REAR_CAR_LEFT, REAR_CAR_RIGHT, false);
			//두 객차 사이 낭떠러지 한 칸에 걸친 연결 부위 (그림만, 여전히 낭떠러지다)
			GangwayVisual upperGang = new GangwayVisual();
			upperGang.setRect(REAR_CAR_RIGHT+1, ROOF_STATUE_TOP, 1, RAIL_Y+2-ROOF_STATUE_TOP+1 + (coupled ? 0 : ROOF_GAP_ROWS));
			customTiles.add(upperGang);
			GameScene.add(upperGang, false);
			GangwayVisual lowerGang = new GangwayVisual();
			lowerGang.setRect(REAR_CAR_RIGHT+1, lowerTrainTop(), 1, ROOF_BOTTOM-(ROOF_GAP_TOP+ROOF_GAP_ROWS)+1 + 4);
			customTiles.add(lowerGang);
			GameScene.add(lowerGang, false);
			//두 차량 오른쪽 끝의 앞머리 (실제 칸은 들어갈 수 없다)
			NoseVisual upperNose = new NoseVisual();
			upperNose.upper = true;
			//운전실이 한 단 높게 솟아 있어서 그림이 한 줄 위에서 시작한다
			upperNose.setRect(ROOF_RIGHT+1, ROOF_STATUE_TOP-1, NOSE_W, ROOF_GAP_TOP+ROOF_GAP_ROWS-ROOF_STATUE_TOP+1);
			customTiles.add(upperNose);
			GameScene.add(upperNose, false);
			NoseVisual lowerNose = new NoseVisual();
			lowerNose.upper = false;
			lowerNose.setRect(ROOF_RIGHT+1, lowerTrainTop()-1, NOSE_W, ROOF_BOTTOM+4-(ROOF_GAP_TOP+ROOF_GAP_ROWS)+2);
			customTiles.add(lowerNose);
			GameScene.add(lowerNose, false);
		}
	}

	//지붕 한 칸짜리 차량의 레일, 난간, 옆면 그림
	private void addCarVisuals(int left, int right, boolean hasRail){
		if (hasRail){
			RailVisual rail = new RailVisual();
			//레일 줄과 그 위아래 줄까지 3칸 높이로 그린다
			rail.setRect(left, RAIL_Y-1, right-left+1, 3);
			customTiles.add(rail);
			GameScene.add(rail, false);
			//레일 구역 아래 줄에도 맨 위 구조물과 같은 난간 그림을 깐다 (그림만, 걸어 다닐 수 있다)
			RoofRailingVisual railing = new RoofRailingVisual();
			railing.setRect(left, RAIL_Y+2, right-left+1, 1);
			customTiles.add(railing);
			GameScene.add(railing, false);
		}
		//지붕 아래쪽 낭떠러지에 열차 옆면을 그린다. 아래로 갈수록 어두워지며 사라진다
		RoofSideVisual side = new RoofSideVisual();
		side.setRect(left, lowerTrainTop()+(ROOF_BOTTOM-(ROOF_GAP_TOP+ROOF_GAP_ROWS))+1, right-left+1, 4);
		customTiles.add(side);
		GameScene.add(side, false);
		//위쪽 열차(레일 구역)의 옆면은 그 아래 낭떠러지 두 줄에 그린다
		//두 열차가 붙어 있으면 그 사이는 바닥이라 옆면이 보이지 않는다
		if (!coupled){
			RoofSideUpperVisual upperSide = new RoofSideUpperVisual();
			upperSide.setRect(left, ROOF_GAP_TOP, right-left+1, ROOF_GAP_ROWS);
			customTiles.add(upperSide);
			GameScene.add(upperSide, false);
		}
	}

	//객차 사이 연결 부위. 그림 1칸 너비에 줄마다 한 타일 (0~4줄 지붕 높이, 5~8줄 옆면 높이)
	public static class GangwayVisual extends CustomTilemap {

		{
			texture = Assets.Environment.TRAIN_GANGWAY;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			int[] data = new int[tileW*tileH];
			for (int y = 0; y < tileH; y++){
				data[y*tileW] = y;
			}
			v.map(data, tileW);
			return v;
		}

		public void remove(){
			if (vis != null) vis.killAndErase();
			vis = null;
		}

		//그림이 그려지지 않은(완전히 투명한) 줄은 연결부가 아니라 그냥 낭떠러지다
		private boolean hasArt(int tileY){
			com.watabou.gltextures.SmartTexture tx = com.watabou.gltextures.TextureCache.get(texture);
			int top = tileY*SIZE;
			if (top < 0 || top + SIZE > tx.height) return false;
			for (int y = top; y < top + SIZE; y++){
				for (int x = 0; x < Math.min(SIZE, tx.width); x++){
					if ((tx.getPixel(x, y) >>> 24) != 0) return true;
				}
			}
			return false;
		}

		@Override
		public com.watabou.noosa.Image image(int tileX, int tileY) {
			return hasArt(tileY) ? super.image(tileX, tileY) : null;
		}

		@Override
		public String name(int tileX, int tileY) {
			return hasArt(tileY) ? Messages.get(TrainBossLevel.class, "gangway_name") : null;
		}

		@Override
		public String desc(int tileX, int tileY) {
			return hasArt(tileY) ? Messages.get(TrainBossLevel.class, "gangway_desc") : null;
		}
	}

	//승강장 선로 2줄 (모래 위 침목과 레일)
	public static class TrackVisual extends UnderTrainVisual {

		{
			texture = Assets.Environment.TRAIN_TRACK;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map(new int[tileW*tileH], tileW);
			return v;
		}

		public void remove(){
			if (vis != null) vis.killAndErase();
			vis = null;
		}

		@Override
		protected String baseName(int tileX, int tileY) {
			return Messages.get(TrainBossLevel.class, "track_name");
		}

		@Override
		protected String baseDesc(int tileX, int tileY) {
			return Messages.get(TrainBossLevel.class, "track_desc");
		}
	}

	//승강장에 서 있는 열차 (2줄 높이, 아래 줄이 선로 위)
	//다음 계층(동굴) 타일셋으로 다시 그리는 구역의 바닥 (캐릭터 아래)
	public static class NextRegionFloor extends CustomTilemap {

		@Override
		public Tilemap create() {
			if (vis != null && vis.alive) vis.killAndErase();
			vis = RegionTilemaps.terrain(Assets.Environment.TILES_CAVES, tileX, tileY, tileX+tileW-1, tileY+tileH-1, 1, 0);
			return vis;
		}

		public void remove(){
			if (vis != null) vis.killAndErase();
			vis = null;
		}

		//맵 전체 크기 타일맵이라 칸 조사에는 쓰지 않는다
		@Override
		public com.watabou.noosa.Image image(int tileX, int tileY) {
			return null;
		}
	}

	//같은 구역의 벽 윗부분 (캐릭터 위)
	public static class NextRegionWalls extends CustomTilemap {

		@Override
		public Tilemap create() {
			if (vis != null && vis.alive) vis.killAndErase();
			vis = RegionTilemaps.walls(Assets.Environment.TILES_CAVES, tileX, tileY, tileX+tileW-1, tileY+tileH-1);
			return vis;
		}

		public void remove(){
			if (vis != null) vis.killAndErase();
			vis = null;
		}

		@Override
		public com.watabou.noosa.Image image(int tileX, int tileY) {
			return null;
		}
	}

	public static class TrainVisual extends CustomTilemap {

		{
			texture = Assets.Environment.TRAIN_PARKED;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map(mapSimpleImage(0, 0, tileW*SIZE), tileW);
			return v;
		}

		public void remove(){
			if (vis != null) vis.killAndErase();
			vis = null;
		}

		@Override
		public String name(int tileX, int tileY) {
			return Messages.get(TrainBossLevel.class, "parked_train_name");
		}

		@Override
		public String desc(int tileX, int tileY) {
			return Messages.get(TrainBossLevel.class, "parked_train_desc");
		}
	}


	//정차된 열차 그림에 덮인 칸이면 그 열차 비주얼을 돌려준다 (열차는 벽 레이어라 칸 정보 창이 찾지 못한다)
	static TrainVisual parkedTrainAt(CustomTilemap t, int tileX, int tileY){
		if (!(Dungeon.level instanceof TrainBossLevel)) return null;
		int x = t.tileX + tileX, y = t.tileY + tileY;
		for (CustomTilemap w : Dungeon.level.customWalls){
			if (w instanceof TrainVisual && x >= w.tileX && x < w.tileX+w.tileW
					&& y >= w.tileY && y < w.tileY+w.tileH){
				return (TrainVisual) w;
			}
		}
		return null;
	}

	//열차에 덮인 칸은 열차의 이름, 설명, 아이콘을 보여 준다
	public static abstract class UnderTrainVisual extends CustomTilemap {

		protected String baseName(int tileX, int tileY){ return null; }
		protected String baseDesc(int tileX, int tileY){ return null; }

		@Override
		public String name(int tileX, int tileY) {
			TrainVisual t = parkedTrainAt(this, tileX, tileY);
			return t != null ? t.name(0, 0) : baseName(tileX, tileY);
		}

		@Override
		public String desc(int tileX, int tileY) {
			TrainVisual t = parkedTrainAt(this, tileX, tileY);
			return t != null ? t.desc(0, 0) : baseDesc(tileX, tileY);
		}

		@Override
		public com.watabou.noosa.Image image(int tileX, int tileY) {
			TrainVisual t = parkedTrainAt(this, tileX, tileY);
			if (t != null){
				com.watabou.noosa.Image img = t.image(tileX+this.tileX-t.tileX, tileY+this.tileY-t.tileY);
				if (img != null) return img;
			}
			return super.image(tileX, tileY);
		}
	}

	//다리 나무 바닥
	public static class DeckVisual extends CustomTilemap {

		{
			texture = Assets.Environment.TRAIN_DECK;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map(new int[tileW*tileH], tileW);
			return v;
		}

		public void remove(){
			if (vis != null) vis.killAndErase();
			vis = null;
		}
	}

	//다리 옆면의 아치 (2x2 타일 하나가 아치 하나)
	public static class ArchVisual extends CustomTilemap {

		{
			texture = Assets.Environment.TRAIN_ARCH;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			int[] data = new int[tileW*tileH];
			for (int i = 0; i < data.length; i++){
				data[i] = ((i % tileW) % 2) + 2*((i / tileW) % 2);
			}
			v.map(data, tileW);
			return v;
		}

		public void remove(){
			if (vis != null) vis.killAndErase();
			vis = null;
		}

		@Override
		public String name(int tileX, int tileY) {
			return Messages.get(TrainBossLevel.class, "bridge_name");
		}

		@Override
		public String desc(int tileX, int tileY) {
			return Messages.get(TrainBossLevel.class, "bridge_desc");
		}
	}

	//승강장 철조망 (구조물 STATUE 위에 덮는다). 길이는 setRect로 정한다
	public static class FenceVisual extends UnderTrainVisual {

		{
			texture = Assets.Environment.TRAIN_FENCE;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			//기둥은 두 칸마다 하나 (텍스처 0번: 기둥 있음, 1번: 철망만)
			int[] data = new int[tileW*tileH];
			for (int i = 0; i < data.length; i++) data[i] = (i % tileW) % 2;
			v.map(data, tileW);
			return v;
		}

		public void remove(){
			if (vis != null) vis.killAndErase();
			vis = null;
		}

		@Override
		protected String baseName(int tileX, int tileY) {
			return Messages.get(TrainBossLevel.class, "platform_statue_name");
		}

		@Override
		protected String baseDesc(int tileX, int tileY) {
			return Messages.get(TrainBossLevel.class, "platform_statue_desc");
		}
	}

	//승강장 계단 (3x2): 입구 쪽은 위로 올라가는 계단, 출구 쪽은 아래로 내려가는 계단
	public static class StairsVisual extends CustomTilemap {

		public boolean down = false;

		{
			texture = Assets.Environment.TRAIN_STAIRS;
			tileW = PLAT_AREA_W;
			tileH = 2;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			//텍스처: 위 2줄은 올라가는 계단, 아래 2줄은 내려가는 계단
			v.map(mapSimpleImage(0, down ? 2 : 0, 3*SIZE), tileW);
			return v;
		}

		public void remove(){
			if (vis != null) vis.killAndErase();
			vis = null;
		}

		private static final String DOWN = "down";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(DOWN, down);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			down = bundle.getBoolean(DOWN);
		}
	}

	//승강장 발판 (회색 타일에 진한 회색 가로줄 두 개)
	public static class PlatformVisual extends UnderTrainVisual {

		{
			texture = Assets.Environment.TRAIN_PLATFORM;
			tileW = PLAT_AREA_W;
			tileH = 1;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map(new int[tileW*tileH], tileW);
			return v;
		}

		public void remove(){
			if (vis != null) vis.killAndErase();
			vis = null;
		}

		@Override
		protected String baseName(int tileX, int tileY) {
			return Messages.get(TrainBossLevel.class, "platform_edge_name");
		}
	}

	//포탑 레일 (3칸 높이): 왼쪽 끝 멈춤 장치, 가운데 레일, 오른쪽 끝 멈춤 장치
	//지붕 아래로 보이는 열차 옆면 (실제 칸은 낭떠러지)
	public static class RoofSideVisual extends CustomTilemap {

		{
			texture = Assets.Environment.TRAIN_ROOF_SIDE;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map(mapSimpleImage(0, 0, (ROOF_RIGHT-ROOF_LEFT+1)*SIZE), tileW);
			return v;
		}

		public void remove(){
			if (vis != null) vis.killAndErase();
			vis = null;
		}

		@Override
		public String name(int tileX, int tileY) {
			return Messages.get(TrainBossLevel.class, "roof_side_name");
		}

		@Override
		public String desc(int tileX, int tileY) {
			return Messages.get(TrainBossLevel.class, "roof_side_desc");
		}
	}

	//차량 앞쪽 기관차 머리 (운전실, 앞 후드, 앞 계단). upper면 위쪽(레일 구역) 차량, 아니면 아래쪽 차량
	public static class NoseVisual extends CustomTilemap {

		public boolean upper = true;

		@Override
		public Tilemap create() {
			texture = upper ? Assets.Environment.TRAIN_NOSE_UPPER : Assets.Environment.TRAIN_NOSE_LOWER;
			Tilemap v = super.create();
			v.map(mapSimpleImage(0, 0, tileW*SIZE), tileW);
			return v;
		}

		public void remove(){
			if (vis != null) vis.killAndErase();
			vis = null;
		}

		@Override
		public String name(int tileX, int tileY) {
			return Messages.get(TrainBossLevel.class, "nose_name");
		}

		@Override
		public String desc(int tileX, int tileY) {
			return Messages.get(TrainBossLevel.class, "nose_desc");
		}

		private static final String UPPER = "upper";

		@Override
		public void storeInBundle(com.watabou.utils.Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(UPPER, upper);
		}

		@Override
		public void restoreFromBundle(com.watabou.utils.Bundle bundle) {
			super.restoreFromBundle(bundle);
			upper = bundle.getBoolean(UPPER);
		}
	}

	//위쪽 열차의 옆면 (낭떠러지 두 줄 높이)
	public static class RoofSideUpperVisual extends RoofSideVisual {

		{
			texture = Assets.Environment.TRAIN_ROOF_SIDE_UPPER;
		}
	}

	//지붕 맨 위 구조물(STATUE)과 같은 그림
	public static class RoofRailingVisual extends CustomTilemap {

		{
			texture = Assets.Environment.TILES_TRAIN_ROOF;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			int[] data = new int[tileW*tileH];
			java.util.Arrays.fill(data, com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTileSheet.RAISED_STATUE);
			v.map(data, tileW);
			return v;
		}

		public void remove(){
			if (vis != null) vis.killAndErase();
			vis = null;
		}
	}

	public static class RailVisual extends CustomTilemap {

		{
			texture = Assets.Environment.TRAIN_RAIL;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			int[] data = new int[tileW*tileH];
			for (int y = 0; y < tileH; y++){
				for (int x = 0; x < tileW; x++){
					data[x + y*tileW] = y*3 + (x == 0 ? 0 : (x == tileW-1 ? 2 : 1));
				}
			}
			v.map(data, tileW);
			return v;
		}

		public void remove(){
			if (vis != null) vis.killAndErase();
			vis = null;
		}

		@Override
		public String name(int tileX, int tileY) {
			return Messages.get(TrainBossLevel.class, "rail_name");
		}

		@Override
		public String desc(int tileX, int tileY) {
			return Messages.get(TrainBossLevel.class, "rail_desc");
		}
	}

	@Override
	public String tileName( int tile ) {
		switch (tile) {
			case Terrain.WATER:
				return Messages.get(PrisonLevel.class, "water_name");
			case Terrain.STATUE:
				return onPlatform() ? Messages.get(this, "platform_statue_name") : Messages.get(this, "statue_name_" + carIndex());
			case Terrain.EMPTY_SP:
				return onPlatform() ? Messages.get(this, "platform_edge_name") : Messages.get(this, "rail_name");
			case Terrain.EMPTY_DECO:
				if (state == State.ROOF) return Messages.get(this, "rail_edge_name");
				return onPlatform() ? Messages.get(this, "track_name") : super.tileName( tile );
			default:
				return super.tileName( tile );
		}
	}

	@Override
	public String tileDesc(int tile) {
		switch (tile) {
			case Terrain.STATUE:
				return onPlatform() ? Messages.get(this, "platform_statue_desc") : Messages.get(this, "statue_desc_" + carIndex());
			case Terrain.EMPTY_SP:
				if (onPlatform()){
					return Messages.get(this, state == State.START ? "platform_edge_desc" : "platform_edge_desc_end");
				}
				return Messages.get(this, "rail_desc");
			case Terrain.EMPTY_DECO:
				if (state == State.ROOF) return Messages.get(this, "rail_edge_desc");
				return onPlatform() ? Messages.get(this, "track_desc") : super.tileDesc( tile );
			case Terrain.DOOR:
				return state == State.CAR_1 || state == State.CAR_2 || state == State.CAR_3
						? Messages.get(this, "goal_desc") : super.tileDesc(tile);
			default:
				return super.tileDesc( tile );
		}
	}

	private int carIndex(){
		switch (state){
			case START: case CAR_1: default: return 1;
			case CAR_2: return 2;
			case CAR_3: return 3;
			case ROOF: return 4;
		}
	}
}
