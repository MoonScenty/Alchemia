# TC4 전체 대조 (2026-12-14)

TC4(1.7.10-4.2.3.5) 원본 코드와 우리 코드를 일곱 갈래로 나눠 항목마다 맞춰 본 결과다. 앞으로 TC4 맞추기 작업은 이 목록에서 고르고, 고친 항목은 줄을 긋고 날짜를 적는다. 새로 찾은 차이도 여기에 더한다.

- 근거: 각 항목에 양쪽 코드 위치(파일:줄)를 적었다. 코드로 대조했고 게임에서 본 것은 아니다.
- "1.21 적응"(심층암 광석, Raw Cinnabar, Node Placer 등)은 일부러 둔 것이라 고칠 것이 아니다.
- 원본 문장은 옮기지 않았다.

## 갈래별 개수

| 갈래 | 대조 | 같음 | 차이 |
|---|---|---|---|
| 1. 월드 블록 | 79 | 13 | 65 (확인 못 함 1) |
| 2. 장치 블록 | 74 | 26 | 48 |
| 3. 아이템 | 99 | 57 | 42 |
| 4. 엔티티 | 70 | 13 | 57 |
| 5. 월드 생성·차원 | 58 | 26 | 32 |
| 6. 레시피·연구 | 연구 201, 레시피 315 | 연구 154, 레시피 약 274 | 41 (없는 연구 47 가운데 38은 골렘학) |
| 7. 상·체계 | 63 | 34 | 29 |

차이 수에는 "1.21 적응"과 "TC4에 없음(우리만 있음)"도 들어 있다.

## 직접 다시 확인한 것

대조 결과 가운데 값이 크게 다른 것은 원본 코드를 다시 열어 확인했다.

- 비스 단위: TC4는 완드 안의 비스를 센티비스로 센다(`getMaxVis` = 막대 용량 × 100, 셉터 × 150). 그래서 Greatwood 막대는 50비스인데 우리는 250이다(`ModWandParts.java`). 단위 착오가 아니라 실제 차이다.
- 구조물 깨우기: TC4 `WandManager.createInfusionAltar`는 원시 상마다 25비스(`consumeAllVisCrafting`이 ×100)다. 우리는 75.
- 포커스 값: TC4 Fire 포커스는 `FIRE 10`(센티비스, 0.1비스). 우리는 `FIRE 2`(`ModItems.java` 포커스 종류).
- Apprentice's Ring: TC4 `ItemBaubleBlanks.getVisDiscount`는 1(%). 우리는 5.
- 엔티티 갈래는 Champion 체력 +30/+100, Taint Tendril 체력 8/5, Mind Spider 그림, Wisp 불 면역을 직접 다시 확인했다.

## 기존 문서에서 틀린 것

대조하다 `PORTING_PLAN.md`가 TC5 값을 원본 값처럼 적은 곳이 나왔다. 해당 작업을 할 때 함께 고친다.

- 보스·교단 체력과 드롭(엔티티 갈래 참고).
- Magical Forest 가중치 3(TC4 5), ~~미로 크기 15~29와 방 확률(TC4 11~21)~~(2026-12-14 고침), ~~Eerie 잎 색 0x404840(TC4 0x405340)~~(2026-12-15 고침), End에도 광석·노드를 놓는다고 한 것(TC4는 놓지 않음).
- 셉터 조립값 ×10을 "원본대로"라고 한 것(TC4 ×1.5).
- Levitator를 "TC4 그림 없음"이라 한 것(jar에 `liftertop`·`lifterside`가 있다).
- Flux Flu를 "TC5 이름"이라 한 것(TC4 4.2.3.5도 Flux Flu·Flux Phage·Deadly Gaze를 쓴다).
- Mound를 "TC5 jar에서 읽는다"고 한 것은 맞지만, 그 때문에 TC4 jar만 있으면 생성되지 않는다.

## 작업 묶음 (추천 순서)

갈래를 가로질러 함께 고치는 것이 나은 것끼리 묶었다. 자세한 내용은 아래 갈래별 목록에 있다.

1. ~~**보이지 않거나 깨진 것**~~ (2026-12-14 끝, 남은 부분은 각 항목에 적음): Essentia Tube 모델(`tube.obj`가 TC4 jar에 없음), Jar 유리 몸체가 그려지지 않음, 포커스 발사체 다섯이 보이지 않음, Fibrous Taint 모델 없음, Mound가 생성되지 않음, 보스 알림 lang 키 없음, 데이터 맵에 값이 있으면 레시피 유도를 하지 않아 Sandstone 등에 상이 없음.
~~2. **비스 값 체계**: 막대 용량과 자연 충전, 포커스 비용(센티비스), 완드 조립값(마개 × 막대)과 셉터 ×1.5, 지팡이 할인 −0.1, Apprentice's Ring 1%, 구조물 깨우는 값(주입 제단 25, Thaumatorium, Oculus), Infernal Furnace 비스 소모, 뒤틀림 감소의 장비 규칙.~~ (2026-12-14 끝)
~~3. **몹 값**: 보스·교단 체력과 드롭, Champion, Taint 계열 수치, Wisp·Pech 동작.~~ (2026-12-14 끝, 남은 부분은 각 항목에 적음)
~~4. **오염 체계**: Taint Spore·Spore Swarmer, Tainted Crawler·Thaumic Slime의 TC4 구현, Crusted Taint·Tainted Soil 값, Fibrous Taint의 TC4 형태(Tainted Grass·Plant·Spore Stalk), Tainted Land 자연 생성.~~ (2026-12-14 끝, 남은 부분은 각 항목에 적음)
~~5. **월드 구조물과 블록**: Obsidian Tile·Totem·Charged Totem, Eldritch Ring 바닥, Hilltop Stones, Totem 생성, Mana Pod·Mana Bean, 마을 Wizard Tower·Banker Home과 두 주민.~~ (2026-12-14 끝, 남은 부분은 각 항목에 적음)
6. ~~**Outer Lands**: Eldritch Nothing·Impassable 등 블록, 빈 공기 지형과 미로 크기, TC4 방 배치, Runed Stone 함정, Eldritch Stone 정리.~~ (2026-12-14 끝, 남은 부분은 각 항목에 적음)
7. ~~**레시피와 연구 페이지**: TC5 레시피(Infusion Matrix, Arcane Pedestal, Alchemical Construct, Primal Charm), 연구 페이지 구성과 순서.~~ (2026-12-14 끝, 남은 부분은 각 항목에 적음)
~~8. **장치 동작과 모양**: Essentia Tube 흡입 체계, Research Table 두 칸 구조, Levitator, 2단계 블록 모양.~~ (2026-12-14 끝, 남은 부분은 각 항목에 적음)
9. ~~**블록·아이템 값**: 경도·빛·드롭·이름 차이, Thaumium 도구 값, 수리 재료, Sinister Lodestone, Traveling Trunk.~~ (2026-12-14 끝, 남은 부분은 각 항목에 적음. Traveling Trunk는 Golemancy로 미룸)
~~10. **Golemancy**: 따로 큰 작업. 셋으로 나눈다.~~ (2026-12-15 끝)
    - ~~10A. 골렘 몸체: 엔티티, 재질 여덟, 렌더, Golem Placer, 코어·업그레이드·장신구 끼우기, Golemancer's Bell(집·표시), Golem Fetter, 화면.~~ (2026-12-15 끝)
    - 10B. 코어 AI 열둘(Fill·Empty·Gather·Harvest·Guard·Liquid·Essentia·Lumber·Use·Butcher·Sorting·Fish), 찌, 다트, 든 액체·정수·낚싯대 그림. 코어 열둘과 다트·찌·낚싯대·양동이·단지 그림 모두 2026-12-15에 끝.
    - ~~10C. Traveling Trunk, 골렘학 연구 38개와 레시피, Golem 엔티티 상, WARPS_WHEN_MADE placer meta 4, golem 설정(golemLinkQuality 등), 코어 쪽 그림, Fetter 레시피.~~ 2026-12-15에 모두 끝.
~~11. **뒤틀림 문구와 알림**: TC4 사건 대응, PlayerNotifications, 연구 알림 팝업.~~ (2026-12-15 끝)

1~9번에서 남은 것(2026-12-15에 다시 묶음):

~~12. **연금 장치**: Alchemical Furnace를 TC4대로(이름·id, 녹이기 100%, Alembic 간격·5칸, 네 옆면 그림·불꽃), Crucible(Nitor 열원, Bellows 가속, TC4에 없는 손 넣기·양동이·비 걷기, 상 없는 것 튕겨 내기), Arcane Alembic(안내 말·두드림, 막힌 면·지팡이 돌리기, 라벨 드롭), Essentia Mirror(내주기만, 불안정 없음, Reservoir·Mirror도 찾기), Warded Jar 액체 높이·라벨, Essentia Tube `pipe_*` 그림, Infernal Furnace Nozzle, Liquid Death 유한 유체.~~ (2026-12-15 끝)
~~13. **주입·마법 장치**: Runic Matrix·Infusion Pillar(값 25, 모서리 돌, 남는 기둥과 짝 부수기, 주입 중 폭발, 뒤틀림 사고 1~5, candles 태그), Ethereal Bloom TC4 동작, Node in a Jar 애니메이션·몸체, Lamp of Growth 대상 처리·입자, Brain in a Jar 경험치 쏟기, Arcane Bore Base 여섯 면, Arcane Spa 아랫면, Research Table 리본 색, Arcane Worktable 소리, 완드 조립 때 마개·막대 연구 확인.~~ (2026-12-15 끝)
~~14. **아이템·엔티티 동작**: Wand 툴팁, Research Notes 툴팁, Phial·Ethereal Essence·Crystallized Essence 이름·툴팁, Eldritch Eye, Boots of the Traveller, Excavation Enlarge 비용, Primal 구슬 흔들림, Frost Shard, Orb of Primal Energy, Following Item 벽 뚫기, Magic Item·PermanentItem, Runic Shielding 충전·HUD, Runed Stone 아이템·상, Thaumonomicon Cheat Sheet, Eldritch Obelisk Placer, Thaumometer 끊기·`cameraticks`. 우리만 있는 `scan`·`poof` 소리와 ScanHintOverlay는 걷어낼지 먼저 묻는다.~~ (2026-12-15 끝)
~~15. **월드 생성**: Mound, Eldritch Ring과 미로 연동, Key Room 수호자, Big Magic Tree 잎, Silverwood 묘목 나무·둘레 Vishroom, End 노드, Eldritch 바이옴 사전 갈래, Hilltop Stones·Totem·Wizard Tower·Banker Home 배치 제약, 월드 생성 설정. 우리만 있는 Passage Room은 걷어낼지 먼저 묻는다.~~ (2026-12-15 끝, 남은 부분은 각 항목에 적음)
~~16. **체계·설정**: 상 값(Charged Creeper, 플레이어 스캔, 재료 유도의 보너스), 제작 뒤틀림(Primal Staff 막대 태그, Thaumatorium), 명령어 구조, Config 옵션.~~ (2026-12-15 끝)
~~17. **그림과 효과**: Focal Manipulator 작업 입자, Paving Stone of Warding 룬 입자, Empty Space 터널 면, Eldritch Obelisk Outer Lands 그림, Ancient Locking Mechanism 반짝이, Eldritch Nothing 16겹 렌더, Alumentum·Ember·Explosive Fireball·Pech Blast·Primal Arrow 그림, Tainted Crust 착지 효과·수명, Magical Forest 꽃·풀·Eerie 잎 색, 효과 색 여섯·셰이더 둘, 연구 글 속 그림(`<IMG>`), Nitor 아이템 그림.~~ (2026-12-15 끝)

---


## 1. 월드·장식 블록 (타일 엔티티 장치가 아닌 것) 대조

참고: 경도·저항은 1.21 값으로 환산했다(1.7.10 `setResistance(r)`는 폭발 계산에서 0.6r, `setHardness(h)`는 저항을 최소 h로 올림, `getExplosionResistance` 재정의 값은 그대로). TC4 파일은 `tc4/src/thaumcraft/common/blocks/` 기준, 우리 파일은 `src/main/java/me/moonscenty/thaumicrekindled/` 기준. 문서 줄 번호는 `docs/PORTING_PLAN.md`.

### 1. 한 줄 요약

대조 79개(TC4 블록·메타 74 + 우리만 있는 것 3 + 1.21 적응 2) 가운데 같은 것 13, 차이 65, 확인 못 함 1. 차이 상태별: 없음 11, 동작 다름 45, 그림 다름 2, TC5 대체물 3, TC4에 없음(우리만 있음) 2, 1.21 적응 2.

### 2. 같은 것

Air/Fire/Water/Earth/Order/Entropy Infused Stone, Crystal Cluster(6색), Mixed Crystal Cluster, Strange Crystals, Warded Glass, Warded Stone Block(blockWarded), Eldritch Obelisk(blockEldritch 2, 몸통), Warding Aura(blockAiry 4), Nitor(blockAiry 1), Flux Gas, Ancient Stone(blockCosmeticSolid 11), Ancient Stone Stairs, Ancient Stone Slab.

### 3. 차이 목록

#### blockCosmeticSolid

- ~~**Obsidian Totem / Charged Obsidian Totem**(blockCosmeticSolid 0·8)~~ — 고침(2026-12-14): 두 블록 추가. 경도 30·저항 999(1.21 값 599.4), 곡괭이, 신호기 받침. 옆면은 블록 상태 `form`으로 위가 토템이면 `obsidiantotembaseshaded`, 아래가 토템이면 좌표로 고른 `obsidiantotem1~4`, 아니면 `obsidiantotembase`. Charged는 노드를 품고, 부수면 `burst`·`craftfail`과 Ethereal Essence, 드롭은 Obsidian Tile. ~~남은 것: TC4는 창작 탭에 8번 아이템도 두는데 우리는 Silverwood Knot처럼 블록만 있다.~~ 고침(2026-12-16): TC4 `getSubBlocks`대로 아이템을 두고 창작 탭에 넣는다. 그림은 Obsidian Totem과 같은 타일이다. 옛 설명: 없음 — TC4는 경도 30·저항 999, 쌓이면 옆면이 `obsidiantotem1~4`/`totembase`/`totembaseshaded`로 바뀌고(`BlockCosmeticSolid.java:110-121`), 8번은 TileNode를 품는다(부수면 Ethereal Essence, 드롭은 1번). 우리는 블록이 없고, 이를 쓰는 TC4 세계 생성(`ThaumcraftWorldGenerator.generateTotem` 112-180, `WorldGenHilltopStones`)도 우리 `worldgen/`에 없다 — 크기 큼 — 문서 기록 없음.
- ~~**Obsidian Tile**(blockCosmeticSolid 1)~~ — 고침(2026-12-14): 블록 추가(경도 30·저항 999, `obsidiantile`), 흑요석 2×2 → 4. Eldritch Ring 바닥과 Hilltop Stones에 쓴다. 옛 설명: 없음 — 경도 30·저항 999, 그림 `obsidiantile`. TC4 Eldritch Ring 바닥과 Hilltop Stones에 쓰인다. 우리 `worldgen/EldritchRingFeature.java:44,53`은 Obsidian과 Eldritch Stone을 섞어 대신한다 — 크기 중간 — 문서 기록 있음(1559).
- ~~**Paving Stone of Travel**(blockCosmeticSolid 2)~~ — 고침(2026-12-14): 경도 2·저항 6, 빛 9, 꽉 찬 블록(옆면도 `paving_stone_travel`), 몹 스폰 불가, 곡괭이 필요, 신호기 기반. 옛 설명: 동작 다름 — TC4 빛 9, 경도 2·저항 6, 꽉 찬 상자, 몹 스폰 불가, 곡괭이 필요, 신호기 기반(`BlockCosmeticSolid.java:154,188-196,349`). 우리 `ModBlocks.java:255`는 2.5/2.5, 빛 0, 높이 15/16(`TravelStoneBlock.java:18`), 스폰 가능, 맨손 드롭, 신호기 태그 없음. 효과(신속 II·점프 I 40틱)는 같다 — 크기 작음 — 문서 기록 없음.
- ~~**Paving Stone of Warding**(blockCosmeticSolid 3)~~ — 고침(2026-12-14): 이름 Paving Stone of Warding, 경도 2·저항 6, 꽉 찬 블록(옆면도 `paving_stone_warding`), 몹 스폰 불가, 곡괭이 필요, 신호기 기반. 옛 설명: 동작 다름 — 이름이 "Barrier Stone"(TC4 lang 136). 경도 2.5(TC4 2/6), 높이 15/16(`BarrierStoneBlock.java:35`), 스폰 가능, 맨손 드롭, 신호기 기반 아님. 밀어내기·Warding Aura 세우기는 `TileWardingStone`과 같다 — 크기 작음 — 문서 기록 없음.
- ~~**Thaumium Block**(blockCosmeticSolid 4)~~ — 고침(2026-12-14): 경도 4·저항 20, 돌 소리, 이름 Thaumium Block. 옛 설명: 동작 다름 — TC4 경도 4·저항 20, 돌 소리(`BlockCosmeticSolid.java:183,209`, 생성자 41). 우리 `ModBlocks.java:411`은 4/6, 철 블록 복사라 금속 소리. 이름 "Block of Thaumium" — 크기 작음 — 문서 기록 없음.
- ~~**Tallow Block**(blockCosmeticSolid 5)~~ — 고침(2026-12-14): 블록 추가(`tallow_block`): 경도 2·저항 6(TC4 setResistance 10), 돌 소리, 곡괭이, 신호기 기반, 그림 `tallowblock`·`tallowblock_top`. 옛 설명: 없음 — 옆 `tallowblock`, 위아래 `tallowblock_top`, Tallow 9 ↔ 블록(`ConfigRecipes.java:3904,3907`). Tallow 아이템은 있다(`ModItems.java:348`) — 크기 작음 — 문서 기록 없음.
- ~~**Arcane Stone Block**(blockCosmeticSolid 6)~~ — 고침(2026-12-14): 경도 4·저항 20(Arcane Stone Bricks 블록도 같고 계단·반 블록은 2/6), 아무 곡괭이, 이름 Arcane Stone Block. 옛 설명: 동작 다름 — TC4 경도 4·저항 20(`BlockCosmeticSolid.java:183,209`). 우리 `ModBlocks.java:528`은 `stone()` 2/6, 돌 곡괭이 이상 필요(TC4는 아무 곡괭이). 이름 "Arcane Stone". 그림 `pedestal_top`은 같다 — 크기 작음 — 문서 기록 없음(1194는 TC5 값 "저항 6").
- ~~**Arcane Stone Bricks**(blockCosmeticSolid 7)~~ — 고침(2026-12-14): 블록은 4/20, 계단·반 블록은 2/6. 옛 설명: 동작 다름 — 위와 같이 4/20 대신 2/6(`ModBlocks.java:530`). 그림 `arcane_stone` 같음 — 크기 작음 — 문서 기록 없음.
- ~~**Golem Fetter / Active Golem Fetter**(blockCosmeticSolid 9·10)~~ — 고침(2026-12-15): 블록 하나에 POWERED 상태로 넣었다(레시피는 10C). 옛 설명: 없음 — 레드스톤에 따라 9↔10, 윗면 `golem_stone_top(_active)`, 옆 `golem_stone_side`, 아래 `arcane_stone`(`BlockCosmeticSolid.java:94-97,353-363`) — 크기 중간 — 문서 기록 없음(골렘 2단계만 1422).
- ~~**Ancient Rock**(blockCosmeticSolid 12)~~ — 고침(2026-12-14): 경도 2·저항 6, 스폰 허용. 옛 설명: 동작 다름 — TC4 경도 2·저항 6, 스폰 허용. 우리 `ModBlocks.java:536`은 6/20, 스폰 불가. 그림(2×2 `er_1~4`)은 같다 — 크기 작음 — 문서 기록 없음.
- ~~**Ancient Stone (스폰 불가판)**(blockCosmeticSolid 13)~~ — 고침(2026-12-14): 블록 추가(`ancient_stone_no_spawn`, 이름 "Ancient Stone", 그림은 Ancient Stone과 같음, 스폰 불가, 자기 드롭). 미로의 형 19가 이것을 놓는다. 크리에이티브 목록에서도 뺐다(2026-12-14). 옛 설명: 없음 — TC4 미로가 이 메타를 쓴다(`dim/GenCommon.java` 바이트코드 30e `bipush 13`), 스폰 불가(`BlockCosmeticSolid.java:154`). 우리 미로는 스폰 가능한 Ancient Stone 하나로 깐다(`outer/MazeBuilder.java:133`) — 크기 작음 — 문서 기록 없음.
- ~~**Crusted Stone**(blockCosmeticSolid 14)~~ — 고침(2026-12-14): 경도 2·저항 6, 빛 4. 옛 설명: 동작 다름 — TC4 경도 2·저항 6, 빛 4(`BlockCosmeticSolid.java:196`). 우리 `ModBlocks.java:545`는 1/5, 빛 0 — 크기 작음 — 문서 기록 없음.
- ~~**Ancient Stone Pedestal**(blockCosmeticSolid 15)~~ — 고침(2026-12-14): 스폰 허용. 옛 설명: 동작 다름 — TC4는 스폰 허용, 우리 `ModBlocks.java:538`은 스폰 불가. 그림·경도 같음 — 크기 작음 — 문서 기록 없음.
- ~~**신호기 기반 태그**(blockCosmeticSolid 전체; 여러 블록에 걸친 공통 사항이라 개수에 넣지 않음)~~ — 고침(2026-12-14): BlockCosmeticSolid 메타만 넣었다(두 Paving Stone 포함, Amber·Construct·Eldritch 블록 뺌). 옛 설명: 동작 다름 — TC4는 blockCosmeticSolid 모든 메타만 신호기 기반(`BlockCosmeticSolid.java:349`). 우리는 Amber Block/Bricks, Alchemical Construct 둘, Eldritch Stone, Glyphed/Glowing Crusted Stone, Ancient Doorway, Ancient Bedrock까지 넣고 두 Paving Stone은 뺐다(`datagen/ModBlockTagsProvider.java:35,117-118`) — 크기 작음 — 문서 기록 없음(87은 TC5 기준 "호박 신호기 기반").

#### blockCosmeticOpaque

- ~~**Amber Block**(blockCosmeticOpaque 0)~~ — 고침(2026-12-14): 경도 1.5·저항 3, 곡괭이로만 드롭, 빛 투과 3(`ModBlocks` AmberBlock), 신호기 기반에서 뺌, 이름 Amber Block. 옛 설명: 동작 다름 — TC4 경도 1.5·저항 3, 재질 rock이라 곡괭이로만 드롭, 빛 투과 3(`BlockCosmeticOpaque.java:39-40,152-154`). 우리 `ModBlocks.java:647,671`은 0.5/1.2, 맨손 드롭, 신호기 기반. 이름 "Block of Amber" — 크기 작음 — 문서 기록 없음(87·1194는 TC5 값).
- ~~**Amber Bricks**(blockCosmeticOpaque 1)~~ — 고침(2026-12-14): Amber Block과 같은 값. 옛 설명: 동작 다름 — Amber Block과 같은 수치 차이(`ModBlocks.java:648`) — 크기 작음 — 문서 기록 없음.

#### blockCustomOre

- ~~**Cinnabar Ore**(blockCustomOre 0)~~ — 고침(2026-12-14): 경도 1.5·저항 3. Raw Cinnabar 드롭은 1.21 적응으로 둔다. 옛 설명: 동작 다름 — TC4 경도 1.5·저항 3, 광석 블록 자체를 떨군다(`BlockCustomOre.java:35-36,108-109`). 우리 `ModBlocks.java:74`는 2.0/3.0이고 Raw Cinnabar를 떨군다(1.21 적응, 문서 1432). 철 곡괭이 필요는 같다 — 크기 작음 — 문서 기록 있음(Raw Cinnabar만).
- ~~**Amber Bearing Stone**(blockCustomOre 7)~~ — 고침(2026-12-14): 이름 Amber Bearing Stone, 경도 1.5, 철 곡괭이, Amber 1+rand(행운+1)개. 옛 설명: 동작 다름 — 이름 "Amber Ore"(TC4 lang 129). TC4 경도 1.5, 철 곡괭이(`ConfigBlocks.java:228`), Amber 1+rand(행운+1)개(`BlockCustomOre.java:110-111`). 우리 `ModBlocks.java:68`은 1.25, 돌 곡괭이, 1~2개에 광석 행운 배수(`datagen/ModBlockLootProvider.java:220-224`). 경험치 1~4는 같다 — 크기 작음 — 문서 기록 없음.

#### blockMagicalLog / blockMagicalLeaves / 판자·계단·반 블록

- ~~**Greatwood Log**(blockMagicalLog 0)~~ — 고침(2026-12-14): 경도 2.5·저항 2.5. 옛 설명: 동작 다름 — TC4 경도 2.5·저항 2.5(`BlockMagicalLog.java:39`). 우리 `ModBlocks.java:699`는 2.0/3.0 — 크기 작음 — 문서 기록 없음.
- ~~**Silverwood Log**(blockMagicalLog 1)~~ — 고침(2026-12-14): 빛 0, 경도 2.5·저항 2.5. 옛 설명: 동작 다름 — TC4 빛은 `(meta&2)==2`인 옹이만 7이라 원목은 0(`BlockMagicalLog.java:131-135`). 우리는 빛 6(`ModBlocks.java:484`), 경도 2/3 — 크기 작음 — 문서 기록 있음(76, TC5 값 "밝기 6"으로).
- ~~**Silverwood Knot**(blockMagicalLog 2)~~ — 고침(2026-12-14): 빛 7. 옛 설명: 동작 다름 — TC4 빛 7, 우리는 원목을 복사해 6(`ModBlocks.java:486-488`) — 크기 작음 — 문서 기록 없음.
- ~~**Greatwood Leaves**(blockMagicalLeaves 0)~~ — 고침(2026-12-14): 손으로 부수면 아무것도 없고, 가위는 잎을 준다. 썩어 사라질 때(거리 7, 손으로 놓지 않은 잎)만 1/200로 묘목. 옛 설명: 동작 다름 — TC4는 썩는 표시가 있을 때만 1/200로 묘목, 손으로 부수면 아무것도 없다(`BlockMagicalLeaves.java:225-249`). 우리는 부술 때마다 1/44(행운 1/28)(`datagen/ModBlockLootProvider.java:73-74,237-241`) — 크기 작음 — 문서 기록 있음(77, TC5 값으로).
- ~~**Silverwood Leaves**(blockMagicalLeaves 1)~~ — 고침(2026-12-14): 빛 7, 1/500 반짝이(`block/MagicalLeavesBlock.java`), 썩어 사라질 때만 1/250 묘목, Quicksilver 드롭을 걷어냈다. 옛 설명: 동작 다름 — TC4 빛 7(`:100-101`), 1/500 반짝이(`:207-218`), 썩을 때만 1/250 묘목. 우리는 빛 0(`ModBlocks.java:701` 어두운 참나무 잎 복사), 반짝이 없음, 1/200 묘목 + Quicksilver 1/300(TC5)(`ModBlockLootProvider.java:227-234`) — 크기 중간 — 문서 기록 있음(77, TC5 값으로).
- ~~**Greatwood Planks / Silverwood Planks**(blockWoodenDevice 6·7)~~ — 고침(2026-12-14): 판자 경도 2.5·저항 6, 계단은 판자를 따르고 반 블록은 2/3. 계단·반 블록은 불에 타지 않는다. 옛 설명: 동작 다름 — TC4 경도 2.5·저항 6(`BlockWoodenDevice.java:53-54`). 우리 `ModBlocks.java:696`은 참나무 판자 복사 2/3. 불 5/20은 같다 — 크기 작음 — 문서 기록 없음.
- ~~**Greatwood Stairs / Silverwood Stairs**~~ — 고침(2026-12-14): 계단은 판자 값 2.5/6을 받고 불에 타지 않는다. 옛 설명: 동작 다름 — TC4 계단은 원 블록 값을 받아 2.5/6이고 불에 타지 않는다(TC4에 `setFireInfo` 없음). 우리는 2/3, 불 5/20(`ThaumicRekindled.java:86`) — 크기 작음 — 문서 기록 없음.
- ~~**Greatwood Slab / Silverwood Slab**~~ — 고침(2026-12-14): 불에 타지 않는다. 옛 설명: 동작 다름 — 수치(2/3)·그림은 같고, 우리만 불에 탄다(`ThaumicRekindled.java:87`) — 크기 작음 — 문서 기록 없음.
- ~~**Arcane Stone Stairs / Arcane Stone Slab**~~ — 고침(2026-12-14): 이름 Arcane Stone Stairs/Slab, 아무 곡괭이. 옛 설명: 동작 다름 — TC4 이름 "Arcane Stone Stairs/Slab"(lang 295,301), 우리 "Arcane Stone Bricks Stairs/Slab". 수치·그림은 같다. 돌 곡괭이 이상 필요(TC4는 아무 곡괭이) — 크기 작음 — 문서 기록 없음.

#### blockCustomPlant

- ~~**Greatwood Sapling**(blockCustomPlant 0)~~ — 고침(2026-12-14): 빛 9 이상에서 무작위 틱마다 1/25로 바로 자란다(`block/MagicalSaplingBlock.java`), 뼛가루를 받지 않는다, 불 100/60. Hoe of Growth는 전처럼 바로 키운다. 옛 설명: 동작 다름 — TC4는 빛 9 이상에서 무작위 틱마다 1/25로 바로 자란다(`BlockCustomPlant.java:101-110`), 불 100/60(`:186-192`). 우리는 바닐라 묘목 2단계(1/7씩), 불에 안 탐, 뼛가루 받음(`ModBlocks.java:702-708`) — 크기 작음 — 문서 기록 있음(1445, 뼛가루만).
- ~~**Silverwood Sapling**(blockCustomPlant 1)~~ — 고침(2026-12-14): 1/50, 빛 8, 나머지는 위와 같다. 옛 설명: 동작 다름 — 위와 같고 TC4는 1/50, 빛 8(`:137-142`). 우리 빛 0 — 크기 작음 — 문서 기록 있음(1445, 뼛가루만).
- ~~**Shimmerleaf**(blockCustomPlant 2)~~ — 고침(2026-12-14): 빛 8, 불 100/60, 상자 0.1~0.9×높이 0.8. 옛 설명: 동작 다름 — TC4 빛 8, 불 100/60, 상자 0.1~0.9×높이 0.8. 우리 빛 6(`ModBlocks.java:683`), 불에 안 탐, 상자 3~13×13(`ShimmerleafBlock.java:18`). 파티클은 같다 — 크기 작음 — 문서 기록 없음.
- ~~**Cinderpearl**(blockCustomPlant 3)~~ — 고침(2026-12-14): 빛 8, 불 100/60. 옛 설명: 동작 다름 — TC4 빛 8, 우리 7(`ModBlocks.java:684`), 불 100/60 없음. 놓는 땅·파티클은 같다 — 크기 작음 — 문서 기록 없음.
- ~~**Ethereal Bloom**(blockCustomPlant 4)~~ — 고침(2026-12-14): 빛 15, 불 100/60. 옛 설명: 동작 다름 — TC4 빛 15, 우리 12(`ModBlocks.java:687-688`), 불 100/60 없음 — 크기 작음 — 문서 기록 없음.
- ~~**Vishroom**(blockCustomPlant 5)~~ — 고침(2026-12-14): 빛 8, 닿는 틱마다 멀미 200틱, 풀·흙·농지 위에만 남는다. 옛 설명: 동작 다름 — TC4 빛 8, 닿는 틱마다 멀미 200틱(`:146-152`). 우리 빛 6, 1/5 확률(`VishroomBlock.java:47`). TC4는 블록 유지 조건이 `getPlantType` 5=Plains라 풀·흙·농지 위에만 남는데(`:88-95`, BlockBush.canBlockStay), 우리는 어느 단단한 윗면에나 남는다 — 크기 작음 — 문서 기록 없음.

#### blockManaPod

- ~~**Mana Pod**(blockManaPod)~~ — 고침(2026-12-14): 블록 추가. 마법 바이옴의 바닐라 원목·Greatwood·Silverwood 원목 밑에만 붙고, 아니면 떨어진다. 성장 0~7(1/30), 빛 = 단계, 경도 0.5/(8−단계), 3단계에 이웃 꼬투리 상과 그 조합(두 배)에서 고름, 상이 없으면 1/8 Plant·아니면 원초. 2단계부터 Mana Bean 1개(7단계는 0.67로 2개). 줄기는 `manapod_stem_0~2` 교차 모양, 꼬투리는 TC4 `ModelManaPod`·`manapod_0/2`로 그린다. 옛 설명: 없음 — 마법 바이옴의 원목 아래에 매달려 자라고 Mana Bean을 떨군다(`BlockManaPod.java:110-170`). Mana Bean도 없다 — 크기 중간 — 문서 기록 있음(1551).

#### blockTaint / blockTaintFibres / Flux

- ~~**Crusted Taint**(blockTaint 0)~~ — 고침(2026-12-14): 경도 1.75·저항 6, `gore` 소리, 밟을 때 플레이어 1/100 80틱·몹 1/20 160틱(언데드 빼고), 아래로 떨어지는 보라 방울, 오염 땅에서 1/200로 Taint Spore Swarmer가 되고 위·옆 넷이 오염 땅이면 Flux Goo가 된다. 드롭은 아래 TC4 실제 동작 참고. 옛 설명: 동작 다름 — TC4 경도 1.75·저항 6, `gore` 소리, 드롭 없음(섬세한 손길은 블록), 밟으면 플레이어 1/100 80틱·몹 1/20 160틱 Taint Poison(`BlockTaint.java:222-229,289-300`), 아래가 비면 물방울 파티클, 오염 땅에서 1/200로 Taint Spore Swarmer가 되고, 위·옆 넷이 껍질이면 Flux Goo가 된다(`:165-195`, 물방울 `:310-320`). 우리 `ModBlocks.java:753-758`은 10/60, 슬라임 소리, 모두에게 1/750 200틱(`TaintGroundBlock.java:57`), 스포어 스웜어·Goo 변환·물방울 없음 — 크기 중간 — 문서 기록 없음(1194는 TC5 값 "저항 60").
- ~~**Tainted Soil**(blockTaint 1)~~ — 고침(2026-12-14): 경도 1.5·저항 6, `gore` 소리, 바이옴 풀 색을 곱하고, 땅 밖에서는 1/10로 흙이 된다. 루트 테이블은 TC4 코드 의도대로 흙(섬세한 손길이면 블록)이지만, TC4 재질이 도구를 요구하는데 맞는 도구가 없어 실제로는 아무것도 떨구지 않으므로 우리도 맞는 도구를 두지 않았다. 옛 설명: 동작 다름 — TC4 경도 1.5, 섬세한 손길이 아니면 흙을 떨구고(`BlockTaint.java:202-203`), 바이옴 풀 색을 3×3 평균으로 곱한다(`:98-117`). 우리는 10/60, 섬세한 손길 아니면 드롭 없음(`TaintGroundBlock.java:99`), 색을 곱하지 않는다 — 크기 중간 — 문서 기록 없음.
- ~~**Block of Flesh**(blockTaint 2)~~ — 고침(2026-12-14): 경도 0.2·저항 6, `gore` 소리, 테이블은 Rotten Flesh 9개(섬세한 손길이면 블록), 밟아도 독 없음. 맞는 도구가 없는 것은 위와 같다. 옛 설명: 동작 다름 — TC4 경도 0.2·저항 6, Rotten Flesh 9개(섬세한 손길이면 블록)(`BlockTaint.java:203,218-219`). 우리 `ModBlocks.java:612`는 0.25/1.2, 블록 자체를 떨군다(`ModBlockLootProvider.java:147`) — 크기 작음 — 문서 기록 없음.
- ~~**Fibrous Taint**(blockTaintFibres 0)~~ — 고침(2026-12-14): TC4 성장 단계(섬유·풀 둘·식물·포자 줄기·성숙 줄기)로 바꾸고 LUMP·HANGING을 없앰. 빛 8/10, 경도 1·저항 3, `gore` 소리, 드롭 없음, 불에 타지 않음, 닿으면 플레이어 1/1000 80틱·몹 1/500 160틱, 오염 땅 밖에서는 놓을 수 없고 사라진다. 옛 설명: TC5 대체물 — TC4는 붙은 면 하나에 1/16 두께 판, 드롭 없음, `gore` 소리, 바이옴 풀 색, 플레이어 1/1000 80틱·몹 1/500 160틱(`BlockTaintFibres.java:245-256,93-110,301-345`). 우리 `block/taint/TaintFibreBlock.java`는 여섯 면 다면 블록 + TC5식 성장 단계(1·2·LUMP·HANGING, 빛 6/12), Taint Tendril·Tainted Goo를 떨구고(`ModBlockLootProvider.java` taintFibreDrops), 1/750 200틱. 모델 `block/taint_fibre`·`taint_growth_1~4`가 `withoutFour`라(`client/legacy/LegacyAssets.java:793`) 게임에서 빠진 모델로 보인다 — 크기 큼 — 문서 기록 있음(1563 "오염 성장" 그림 없음만).
  - **그림은 고침(2026-12-14)**: `client/TaintFibreModel.java`가 TC4 `BlockTaintFibreRenderer`처럼 붙은 면에서 0.005 떨어진 면, 맨 섬유의 반짝이(`taint_over_1~3`, 95%는 빈칸), 풀 둘(흔들림 포함)과 포자 줄기를 교차 사각형으로 그리고 바이옴 풀 색을 입힌다. 성장 규칙(HANGING은 TC4에 없음)·빛·드롭·확률은 묶음 4에 남았다.
- ~~**Tainted Grass / Tainted Plant / Spore Stalk·Mature Spore Stalk**(blockTaintFibres 1~4)~~ — 고침(2026-12-14): `spreadFibres`의 1/10 성장(9/10 풀1, 그 밖 10/12 풀2, 나머지 줄기), 줄기는 1/10로 성숙하며 위에 Taint Spore를 내고 포자가 없으면 되돌아간다. 옛 설명: 없음 — 섬유가 번질 때 바닥이면 1/10로 생기는 풀(`taintgrass1·2`), 빛 8인 식물, 1/10로 Taint Spore를 내보내는 줄기(성숙 빛 10)(`BlockTaintFibres.java:175-192,156-170`). 우리는 위 TC5 성장 단계로 대신하고 Taint Spore 엔티티도 없다 — 크기 중간 — 문서 기록 없음.
- ~~**Flux Goo**(blockFluxGoo)~~ — 고침(2026-12-14): 빛 (깊이+1)×7/8(Forge 빛 식은 원본을 볼 수 없어 깊이에 비례로 두었다), `gore` 소리, 깊이에 비례한 옅은 거품, 흐름 틱 30. 옛 설명: 동작 다름 — 무작위 틱 동작은 같다. TC4는 깊이만큼 빛(최대 7), `gore` 소리, 깊이에 비례한 FXBubble(`BlockFluxGoo.java:75-85`), 흐름 틱 30(점도 6000/200). 우리 `ModBlocks.java:368`은 빛 0, 슬라임 소리, 파티클 없음, 5틱마다(`FluxGooBlock.java:24`) — 크기 작음 — 문서 기록 있음(1480, 틱 동작만).

#### 유체

- ~~**Purifying Fluid**(blockFluidPure)~~ — 고침(2026-12-14): `fluidpure.png` 그림(색 곱 없음), 빛 10, 매 표시 틱 흰 거품(알파 0.25), 1/25 용암 소리. 옛 설명: 그림 다름 — TC4는 `fluidpure.png`(jar에 있음), 빛 10, 매 표시 틱 흰 FXBubble, 1/25 용암 소리(`BlockFluidPure.java:60-75`). 우리는 바닐라 물 그림에 색을 곱하고(`client/PurifyingFluidLook.java:10-11`, TC5 값 주석), 빛 5(`ModBlocks.java:282`), 1/10 `bubble_pop`, 1/50 소리 — 크기 작음 — 문서 기록 없음.
- ~~**Liquid Death**(blockFluidDeath)~~ — 고침(2026-12-14): 피해 4−흐름(근원 4), 빛 8×(4−흐름)/4, 매 표시 틱 보라 FXSlimyBubble. 유한 유체도 고침(2026-12-15): `LiquidDeathFluid`가 넷 퀀타를 아래로 먼저, 옆으로 고르게 나누며 퍼지고 스스로 늘지 않는다. 피해는 퀀타, 빛은 2×퀀타. 옛 설명: 동작 다름 — TC4는 유한 유체(quanta 4)로 퍼지면 얇아지고, 피해는 메타+1(최대 4), 빛 최대 8, 매 표시 틱 보라 FXSlimyBubble(`BlockFluidDeath.java:23-50`). 우리는 근원이 남는 흐르는 유체(`registry/ModFluids.java` death()), 근원에서 피해 5(`LiquidDeathBlock.java:35`), 빛 4(`ModBlocks.java:604`), 1/20 파티클 — 크기 중간 — 문서 기록 없음.

#### blockAiry (노드 아닌 것)

- ~~**Glimmer of Light**(blockAiry 2·3)~~ — 고침(2026-12-14): 이름 Glimmer of Light. 옛 설명: 동작 다름 — 이름만 다르다("Lamp Light", `ModBlocks.java:228`). 빛 15·공기 취급은 같다 — 크기 작음 — 문서 기록 없음.
- ~~**Static Field**(blockAiry 10)~~ — 고침(2026-12-14): 이름 Static Field, 닿으면 수평 속도 ×0.8, 청록 FXSpark(`CrystalSparks.spark`), 빛 8. 옛 설명: 동작 다름 — 이름 "Shock". TC4는 닿으면 수평 속도 ×0.8, 청록 FXSpark(`BlockAiry.java:281-300,377-383`), 빛 8. 우리는 구속 효과 20틱, 바닐라 `electric_spark`, 빛 7(`ShockBlock.java:50-70`) — 크기 작음 — 문서 기록 없음.
- ~~**Sapping Field**(blockAiry 11)~~ — 고침(2026-12-14): 이름 Sapping Field, 엘드리치 몹 제외, 1/100 위더 피해 1, 수평 ×0.66, 허기 0.05, Weakness II 100틱, 보라 FXSpark, 1/50 `jacobs` 소리, 빛 8. 옛 설명: 동작 다름 — TC4는 엘드리치 몹이 아니면 1/100 위더 피해 1, 수평 ×0.66, 허기 0.05, Weakness II 100틱, 보라 FXSpark와 `jacobs` 소리, 빛 8(`BlockAiry.java:384-399`). 우리 `eldritch/SappingBlock.java:51`은 Wither·Slowness II·Hunger II 40틱, 파티클·소리 없음, 빛 7, 이름 "Sapping" — 크기 중간 — 문서 기록 없음.
- ~~**Impassable**(blockAiry 12)~~ — 고침(2026-12-14): 블록 추가(`impassable`): 보이지 않고 겨눌 수 없으며 꽉 찬 충돌 상자, 부서지지 않음, 아이템 없음. 보스 방 문(형 17)에 쓰고 자물쇠가 둘레 ±2를 걷어낸다. 옛 설명: 없음 — 보이지 않는 부서지지 않는 꽉 찬 충돌 블록으로 TC4 미로가 쓴다(`dim/GenCommon.java` 바이트코드 14c-151 `blockAiry`, `bipush 12`; `BlockAiry.java:89-107,148-162`) — 크기 작음 — 문서 기록 없음.

#### blockCandle

- ~~**Tallow Candle**(blockCandle 0~15)~~ — 고침(2026-12-14): 몸통·심지와 위치 난수 촛농 1~5개를 그리고, 색은 불꽃놀이 색, 놓기는 윗면이 단단할 때. 옛 설명: 그림 다름 — TC4 렌더러는 몸통 6~10×0.5 + 심지 `candlestub` + 위치 난수로 1~5개 촛농을 그린다(`client/renderers/block/BlockCandleRenderer.java`). 우리 모델 `block/candle`은 `withoutFour`(`LegacyAssets.java:790`)라 빠진 모델로 보인다. 색도 TC4 `Utils.colors`(=바닐라 불꽃놀이 색)가 아니라 `DyeColor.getMapColor()`(`client/ThaumicRekindledClientSetup.java:162-163,229-230`)라 블록·아이템 색이 다르다. 놓기 조건은 TC4 "윗면이 단단함", 우리 `canSupportCenter` — 크기 중간 — 문서 기록 있음(1561, 모양만; 색은 없음).

#### blockEldritch (타일 아닌 것)

- ~~**Glowing Crusted Stone**(blockEldritch 4)~~ — 고침(2026-12-14): 경도 2·저항 30, 빛 12. 옛 설명: 동작 다름 — TC4 경도 2·저항 30, 빛 12(`BlockEldritch.java:111-122,214-235`). 우리 `ModBlocks.java:547`은 1/5, 빛 9 — 크기 작음 — 문서 기록 없음.
- ~~**Glyphed Stone**(blockEldritch 5)~~ — 고침(2026-12-14): Knowledge Fragment와 경험치 1~4, 경도 2·저항 30, 빛 12, 크리에이티브 목록에서 뺐다. 옛 설명: 동작 다름 — TC4는 Knowledge Fragment(itemResource 9)와 경험치 1~4를 떨구고(`BlockEldritch.java:170-192`), 경도 2·저항 30, 빛 12, 크리에이티브 목록에 없다. 우리 `ModBlocks.java:540`은 자기 자신을 떨구고(`ModBlockLootProvider.java:160`), 2/6, 빛 0, 아이템이 있다 — 크기 작음 — 문서 기록 없음.
- ~~**Ancient Doorway**(blockEldritch 7)~~ — 고침(2026-12-14): 경도 −1·저항 3600000, 빛 12, 크리에이티브 목록에서 뺐다. 옛 설명: 동작 다름 — TC4는 경도 −1에 저항 Float.MAX, 빛 12. 우리 `ModBlocks.java:542`는 저항 6이라 폭발에 부서지고 빛 0, 아이템이 있다 — 크기 작음 — 문서 기록 없음.

#### 그 밖

- ~~**Empty Space**(blockHole)~~ — 고침(2026-12-14): 빛 10, 이름 Empty Space. 옛 설명: 동작 다름 — TC4 빛 0.7×15=10(`BlockHole.java:32`). 우리 `ModBlocks.java:398`은 빛 없음, 이름 "Hole" — 크기 작음 — 문서 기록 없음.
- ~~**blockEldritchNothing**(Outer Lands 경계)~~ — 고침(2026-12-14): 블록 추가(`eldritch_nothing`), 자세한 것은 아래 Eldritch Nothing 항목. 옛 설명: TC5 대체물 — TC4는 부서지지 않는 블록, 빛 3, 안쪽 1/8 들인 충돌 상자, 20틱 넘게 산 엔티티(크리에이티브 제외)에 outOfWorld 8(`BlockEldritchNothing.java:26-32,82-98`). 우리는 퍼져 나가는 공기 블록 Vacuum("Deadly Void")이 대신하고 피해 10/1(`eldritch/VacuumBlock.java:138`, `ModBlocks.java:578`) — 크기 중간 — 문서 기록 있음(1430, "Outer Lands 미로는 TC5식"으로만).
- ~~**Old Urn**(blockLootUrn)~~ — 고침(2026-12-14): 이름 Old Urn, 섬세한 손길로도 전리품만, 밟기·부수기 모두 `urnbreak` 음높이 0.7. 옛 설명: 동작 다름 — 이름 "Ancient Urn". TC4는 섬세한 손길로도 전리품만 떨군다(renderAsNormalBlock false라 silk 불가). 우리 `LootBlock.java` getDrops는 섬세한 손길이면 항아리 자체. TC4 소리는 밟기·부수기 모두 `urnbreak` 음높이 0.7, 우리는 부수기만 1.0(`ModBlocks.java:549-556`) — 크기 작음 — 문서 기록 없음.
- ~~**Abandoned Crate**(blockLootCrate)~~ — 고침(2026-12-14): 이름 Abandoned Crate, 섬세한 손길로도 전리품만. 옛 설명: 동작 다름 — 이름 "Old Crate", 섬세한 손길 차이는 위와 같다(`ModBlocks.java:557`) — 크기 작음 — 문서 기록 없음.
- ~~**blockEldritch 6**(`deco_1`, 이름 없음, 경도 4·저항 100·빛 5) — 확인 못 함 — TC4 세계 생성에서 이 메타를 놓는 곳을 찾지 못했다. 우리에게는 대응 블록이 없다.~~ 확인(2026-12-16): TC4에서도 쓰이지 않는다. `GenCommon`의 6은 Eldritch 계단의 방향 값이고, 이 메타를 놓는 코드는 없다. 창작 탭에도 없다(`getSubBlocks`는 4번만). 상 값만 등록되어 있다. 그래서 두지 않는다.

#### 우리만 있는 것

- ~~**Eldritch Stone**(`eldritch_stone`)~~ — 고침(2026-12-14): `eldritch_stone`을 걷어내고 TC4 Runed Stone(`runed_stone`)으로 바꿨다. 자세한 것은 아래 Runed Stone 항목. 옛 설명: TC5 대체물 — TC4 Runed Stone(blockEldritch 10, `es_5~8`)은 TileEldritchTrap이 든 함정이고 드롭 없음·경도 15·저항 30·크리에이티브에 없다. 우리는 그 그림을 쓰는 평범한 장식 블록 15/1000, 자기 드롭, 아이템 있음(`ModBlocks.java:532`, `ModBlockLootProvider.java:78`), Eldritch Ring 바닥에 쓴다 — 크기 작음 — 문서 기록 있음(1547 함정 없음, 1559 고리 바닥).
- ~~**Ancient Bedrock**(`ancient_bedrock`)~~ — 고침(2026-12-14): 걷어냄. 미로는 TC4처럼 바닐라 Bedrock을 쓴다. 옛 설명: TC4에 없음 — TC4 미로는 바닐라 Bedrock을 쓴다(`dim/GenCommon.java` 바이트코드 13c `Blocks.bedrock`). 우리는 부수면 Vacuum으로 바뀌는 블록(`eldritch/AncientBedrockBlock.java:35`, `ModBlocks.java:574`), 아이템 있음 — 크기 작음 — 문서 기록 있음(1430, 간접).
- ~~**Void Door**(`eldritch_door`)~~ — 고침(2026-12-14): 걷어냄. 보스 방 문은 TC4처럼 Impassable이다. 옛 설명: TC4에 없음 — 보이지 않는 부서지지 않는 문 블록(`ModBlocks.java:584`, `outer/MazeBuilder.java:183`, `outer/BossRooms.java:84`). TC4 미로 문은 Ancient Doorway(7)·Ancient Locking Mechanism(8)이다 — 크기 작음 — 문서 기록 있음(1430, 간접).
- **Deepslate Amber Ore / Deepslate Cinnabar Ore** — 1.21 적응 — 심층암 판(`ModBlocks.java:71,77`). Raw Cinnabar 드롭도 같은 적응 — 크기 작음 — 문서 기록 있음(1432).

## 2. 장치 블록(TileEntity가 있는 TC4 블록) 대조

### 1. 한 줄 요약

TC4에서 TileEntity를 가진 블록·메타 74개를 대조했다. 같은 것은 26개, 차이가 있는 것은 48개다(차이 목록 48항목). 우리 `ModBlockEntities`의 블록 엔티티 56종은 모두 TC4 TileEntity에 대응한다. 따라서 "TC4에 없음(우리만 있음)"인 블록 엔티티는 없다. 다만 TC5 동작을 그대로 지닌 대체물이 7개 있다.

### 2. 같은 것

Advanced Alchemical Furnace(+nozzle), Alchemical Centrifuge, Essentia Reservoir, Deconstruction Table, Energized Aura Node, Node Stabilizer, Advanced Node Stabilizer, Node Transducer, Vis Relay, Vis Charge Relay, Compound Recharge Focus, Flux Scrubber, Magic Mirror, Arcane Bore, Arcane Pressure Plate, Arcane Door(TileOwned), Warded block(TileWarded), Warding Aura(Airy 4), Item Grate, Hungry Chest, Magic Box(TC4에서도 얻을 수 없다. `getSubBlocks`가 비어 있고 레시피·lang이 없다. 우리에게 없는 것이 맞다), Nitor, Crystal Cluster, Strange Crystals, Eldritch Portal, Crusted Opening(TileEldritchCrabSpawner).

### 3. 차이 목록

#### 에센시아·연금

~~**Crucible**(TileCrucible, blockMetalDevice 0)~~ — 고침(2026-12-15): Nitor를 열원으로 보고, 옆의 Bellows 하나마다 가열이 2씩 빨라진다(방향 무관). 손 넣기·빈 양동이 비우기·비로 채우기를 뺐고, 상이 없는 물건은 `random.pop`과 함께 튕겨 낸다. 옛 설명: 동작 다름
- 열원 태그에 Nitor가 없다. TC4는 용암·불·`blockAiry` 1을 열원으로 본다(TileCrucible.java:84). 우리 태그는 fire·soul_fire·lava·magma·campfire뿐이다(ModBlockTagsProvider.java:96).
- Bellows가 가열을 빠르게 하지 않는다. TC4는 `heat += 1 + bellows*2`(:86)이고 우리는 늘 +1이다(CrucibleBlockEntity.java:139-149).
- TC4에 없는 동작이 남아 있다: 손으로 넣기, 빈 양동이로 비우기, 비로 채우기(CrucibleBlock.java:135-153, 170-176). 상이 없는 물건을 `random.pop`과 함께 튕겨 내는 TC4 동작은 없다.
- 크기 중간 — 문서 기록 없음(손 넣기·비는 7A에 TC5 시절 기능으로만 적혀 있다).

~~**Crucible 외형**(blockMetalDevice 0)~~ — 고침(2026-12-14): `crucible1~6`으로 몸체, 안쪽 벽 넷, 4/16 높이 바닥을 그린다. 아이템은 윗면이 `crucible4`다. 옛 설명: 그림 다름
- 모델 `block/crucible`이 `withoutFour`에 있어(LegacyAssets.java:790) 몸체가 빠진 모델로 보인다. TC4는 BlockMetalDeviceRenderer가 `crucible1~6`으로 그린다. 물 높이는 TC4대로 그린다.
- 크기 큼 — 문서 기록 있음(2단계 TC5 JSON 목록).

~~**Arcane Alembic**(TileAlembic, blockMetalDevice 1)~~ — 고침(2026-12-15): 맨손으로 누르면 다섯 단계 말을 채팅에 내고 `alembicknock` 0.2를 낸다. 놓을 때 향한 면이 늘 막히고 라벨도 그 면에 붙으며, 지팡이로 친 옆면으로 돌린다. 부수면 라벨이 나온다. 비우는 소리도 `alembicknock`. 옛 설명: 동작 다름
- 맨손으로 누르면 우리는 상 이름과 정확한 양을 액션바에 보인다(AlembicBlock.java:179). TC4는 다섯 단계의 막연한 말을 채팅에 내고 `alembicknock` 소리를 낸다(BlockMetalDevice.java:561-565).
- TC4는 막힌 면이 기본 북쪽이고(TileAlembic.java:26) 지팡이로 돌린다. 우리는 라벨이 없으면 네 옆면이 다 열리고, 지팡이로 돌릴 수 없다.
- 부술 때 라벨 아이템이 나오지 않는다(TC4 `breakBlock`은 떨군다). 비우는 소리도 다르다(우리 jar 0.4, TC4 alembicknock 0.2).
- 크기 작음 — 문서 기록 없음.

~~**Alchemical Furnace**(TileAlchemyFurnace, blockStoneDevice 0)~~ — 고침(2026-12-15): id·클래스를 `alchemical_furnace`로 바꾸고 TC5 Tier를 뺐다. 녹인 상을 모두 남기고, 40틱(Alumentum 20틱)마다 위로 다섯 칸의 Alembic에 TC4 두 단계로 붓는다. Bellows는 여섯 면, 경도 3/15, 돌 소리, 빛 12, 바닥 칸에서 양동이만 꺼낸다. 옛 설명: TC5 대체물
- 이름과 id가 TC5의 Essentia Smelter(`essentia_smelter`)다. TC4 이름은 Alchemical Furnace다.
- 녹일 때 우리는 80%만 남기고, Taint는 그 값의 0.66배만 남긴다(EssentiaSmelterBlockEntity.java:51, 202). TC4 `smeltItem`은 모두 더한다. 쓰지 않는 TC5 Tier THAUMIUM/VOID도 남아 있다.
- Alembic으로 올리는 간격은 TC4가 40틱, Alumentum이면 20틱이다(TileAlchemyFurnace.java:213). 우리는 Alumentum이면 32틱이다(:143). TC4는 위로 5칸까지 보고, 한 번에 그 상을 담은 Alembic마다 1씩 넣는다(:218, 238). 우리는 한 번에 1점이고 높이 제한이 없다(AlembicBlockEntity.java:157).
- 크기 중간 — 문서 기록 없음(10D에 TC5 값을 원본 값으로 적었다).

~~**Alchemical Furnace 외형**(blockStoneDevice 0)~~ — 고침(2026-12-15): 방향이 없고 네 옆면이 `al_furnace_front_off/on`, 윗면은 담긴 것이 있으면 `top_filled`, 아랫면은 `al_furnace_side`다. 불꽃·연기는 네 면에서 나오고 crackle 소리를 뺐다. 옛 설명: 그림 다름
- 우리는 앞면이 하나인 orientable JSON이다. 아랫면은 바닐라 `furnace_top`이고 `top_filled`가 없다. TC4는 방향이 없다. 네 옆면 모두 `al_furnace_front_off/on`, 윗면은 vis가 있으면 `top_filled`, 아랫면은 `al_furnace_side`다(BlockStoneDevice.java:153-176).
- 불꽃·연기가 TC4는 네 면, 우리는 앞면에서만 나온다. TC4에 없는 crackle 소리가 있다(EssentiaSmelterBlock.java:133-150).
- 크기 작음 — 문서 기록 없음.

~~**Essentia Tube 계열 동작**(TileTube·TileTubeValve·TileTubeFilter·TileTubeBuffer·TileTubeRestrict·TileTubeOneway, blockTube 0/1/3/4/5/6)~~ — 고침(2026-12-14): TC4 흡입 체계대로 옮겼다(`EssentiaTransport`). 관은 1점을 쥐고 2틱마다 이웃 흡입 −1(Restricted ÷2)을 받으며, 5틱마다 한 칸 옮긴다. 다른 상의 흡입이 부딪치면 fizz 소리와 상 색 vent 입자를 내고 40틱 쉰다. Jar 32·라벨 64, Void Jar 32·라벨 48, Buffer 1·Bellows마다 32·조임, Centrifuge·Crystallizer·Thaumatorium 128/64, Reservoir 24, 램프·Arcane Bore Base 128 등 장치 값도 TC4대로다. Essentia Resonator도 TC4처럼 담긴 양과 흡입 세기·상을 알려 준다. 옛 설명: 동작 다름
- TC4의 흡입 수치 모델이 없다. TC4 관은 1점을 쥐고 2틱마다 흡입을 계산한다(이웃 −1, Restricted ÷2). 5틱마다 한 칸 옮기고, 흡입이 부딪치면 fizz 소리와 vent 입자가 난다.
- 우리는 받는 쪽이 10틱마다 96칸을 훑어 1점을 바로 끌어온다(TubeBlockEntity.java:7-8). 그래서 라벨 단지 64 대 32 우선순위, venting, Buffer·Bellows 값, Restricted 동작이 TC4와 다르다.
- 크기 큼 — 문서 기록 있음(PORTING_PLAN 326, 338, 1173, 1216).

~~**Essentia Tube 계열 외형**(blockTube 0~6)~~ — 고침(2026-12-15): 묶음 8에서 `pipe_*` 상자로 그리게 됐다. 옛 설명: 그림 다름
- ~~관이 보이지 않는다. `LegacyTubeModel`이 쓰는 `models/legacy/tube.obj`는 TC4 jar에 없는 TC5 파일이다. 그림 `block/legacy/tube`와 아이템 아이콘 여섯도 `withoutFour`에 있다(LegacyAssets.java:783-787).~~ 고침(2026-12-14): TC4 `BlockTubeRenderer`대로 축마다 2/16 상자와 가운데 상자(`pipe_1~3`·`pipe_filter`·`_core`·`pipe_buffer`·`pipe_restrict`)로 그리고, Jar·Alembic·Arcane Bore 쪽은 6/16 더 뻗는다. 아이템도 `renderInventoryBlock` 모양이다. Oneway·Buffer 표시기 차이는 묶음 8에 남았다.
- TC4는 BlockTubeRenderer가 jar에 있는 `pipe_*` 그림 아홉 장으로 상자를 그린다(BlockTube.java:67-75).
- 크기 큼 — 문서 기록 있음(2단계 "관 메시").

~~**Directional Essentia Tube**(TileTubeOneway, blockTube 6)~~ — 고침(2026-12-14): 가운데를 지팡이로 치면 다음 연결 면으로 돌고, 놓을 때는 댄 블록 쪽으로 흐른다(BlockTubeItem). Valve도 가운데를 치면 손잡이가 빈 면으로 옮겨 가고, 놓을 때 누른 면이 손잡이 쪽이다. 옛 설명: 동작 다름
- 방향은 놓을 때만 정해진다. TC4는 가운데를 지팡이로 누르면 다음 연결 면으로 돈다. 우리는 가운데를 눌러도 아무 일도 없다(TubeBlock.java:161-163).
- 크기 작음 — 문서 기록 없음.

~~**Filtered Essentia Tube**(TileTubeFilter, blockTube 3)~~ — 고침(2026-12-14): 상이 적힌 Jar Label만 받고(라벨은 쓰인다), 웅크려 쓰면 빈 라벨로 돌려준다. 옛 기록의 "Phial만 받는다"는 틀렸다. TC4는 `itemResource` 13(라벨)을 받는다(BlockTube.java:295-338). 옛 설명: 동작 다름
- 우리는 Phial 말고 원시 Shard로도 필터를 건다(FilterTubeBlock.java:56, 94). TC4는 Phial만 받는다.
- 크기 작음 — 문서 기록 있음(PORTING_PLAN 335).

~~**Essentia Buffer**(TileTubeBuffer, blockTube 4)~~ — 고침(2026-12-14): 조인 면마다 띠를 그린다(조임 파랑, 잠금 빨강). Directional Tube 띠 셋도 TC4 렌더러 값으로 맞췄다. 옛 설명: 그림 다름
- 조인 면 표시(TC4 TileTubeBufferRenderer)가 없다. 동작 차이는 관 계열 항목에 넣었다.
- 크기 작음 — 문서 기록 있음(PORTING_PLAN 1173).

~~**Warded Jar / Void Jar**(TileJarFillable·TileJarFillableVoid, blockJar 0/3)~~ — 고침(2026-12-15): 액체를 `JarRenderer`가 양/64×0.625 높이로 연속해서 그리고(빛 12 이상), 라벨은 `models/label.png` 위에 상 아이콘을 ±2° 기울여 그린다. 블록 상태 FILL·LABELLED를 뺐다. 옛 설명: 그림 다름
- ~~유리 몸체가 그려지지 않는다.~~ 고침(2026-12-14): 몸체(3~13, 높이 12)와 뚜껑(5~11, 12~14)을 `jar_side/top/bottom`으로, Void Jar는 `_void`로 그린다. 옛 설명: `models/block/jar/jar.json`은 `elements`가 비어 있어 액체와 라벨만 그린다. TC5 몸체 덧씌우기는 438c677에서 빠졌고 `withoutFour`에도 적혀 있지 않다. 아이템, Node in a Jar, Brain in a Jar도 같은 모델을 쓴다(ModBlockStateProvider.java:426-427). TC4는 BlockJarRenderer가 `jar_side/top/bottom`(void는 `_void`)로 몸체와 뚜껑을 그린다.
- 액체 높이는 우리가 4단계 블록 상태다. TC4는 양/64×0.625로 연속이다(TileJarRenderer.java:110). 라벨도 우리는 아이템 그림을 칠하고, TC4는 `models/label.png` 위에 상 아이콘을 그린다(:65-82).
- 크기 큼 — 문서 기록 없음.

~~**Thaumatorium**(TileThaumatorium/Top, blockMetalDevice 10/11)~~ — 고침(2026-12-14): 내보낼 때 흰 FXVent(`VentParticle`)를 쓰고, 부서짐 입자는 TC4 아이콘 `alchemyblock`이다. 옛 설명: 그림 다름
- 완성품을 내보낼 때 바닐라 CLOUD를 쓴다(ThaumatoriumBlockEntity.java:134). TC4는 FXVent이고, 우리에게 `VentParticle`이 있는데 쓰지 않는다.
- 부술 때 입자 그림이 TC5 놋쇠 `block/brass_block`이다. `withoutFour`에 있어 빠진 그림으로 나온다. 동작과 GUI는 같다.
- 크기 작음 — 문서 기록 없음.

~~**Essentia Crystallizer**(TileEssentiaCrystalizer, blockTube 7)~~ — 고침(2026-12-14): 내보낼 때 흰 FXVent(`VentParticle`)를 쓴다. 옛 설명: 그림 다름
- 내보낼 때 입자가 CLOUD다(CrystallizerBlockEntity.java:103). TC4는 FXVent다(TileEssentiaCrystalizer.java:294). 동작은 같다.
- 크기 작음 — 문서 기록 없음.

~~**Essentia Mirror**(TileMirrorEssentia, blockMirror 6~11)~~ — 고침(2026-12-15): 내주기만 하고(받기 없음), 불안정이 쌓이지 않는다. 건너편에서 단지와 Essentia Reservoir를 찾는다(TC4 `ignoreMirror`라 다른 거울은 보지 않는다). 옛 설명: 동작 다름
- TC4는 내주기만 한다(`doesContainerAccept` false). 우리는 건너편 단지에 넣기도 한다(MirrorBlockEntity.java:286-300).
- 우리는 한 점마다 불안정을 쌓고 Order 비스로 가라앉힌다(:139-148, 279, 296). TC4 TileMirrorEssentia에는 불안정이 없다. 이것은 TC5 동작이다.
- 우리는 건너편에서 단지만 찾는다(:251). TC4 `EssentiaHandler`는 단지, Essentia Reservoir, 다른 Essentia Mirror를 모두 찾는다.
- 크기 중간 — 문서 기록 없음(1207, 727은 TC5 동작을 원본으로 적었다).

#### 비전·비스·주입·탁자

~~**Arcane Worktable**(TileArcaneWorkbench, blockTable 15)~~ — 고침(2026-12-15): 열 때 내던 양털 소리를 지웠다. 옛 설명: 동작 다름(그림은 고침)
- ~~몸체가 보이지 않는다.~~ 고침(2026-12-14): `ModelArcaneWorkbench`에 `worktable.png`를 입혀 그리고, 아이템은 90° 돌린다. 옛 설명: TC4는 `ModelArcaneWorkbench`에 `worktable.png`를 입혀 그린다(TileArcaneWorkbenchRenderer:23). 우리 `block/arcane_workbench`는 `withoutFour`에 있다(LegacyAssets.java:789). `worktable.png`는 매핑조차 없고, 렌더러는 완드만 그린다.
- ~~완드 위치가 다르다: TC4 (0.65, 1.0625, 0.25), 우리 (0.55, 1.0625, 0.2)(ArcaneWorkbenchRenderer.java:18-20).~~ 고침(2026-12-14): TC4 값으로 바꿨다.
- 우리는 열 때 바닐라 양털 소리를 낸다(ArcaneWorkbenchBlock.java:48). TC4는 소리가 없다.
- ~~TC4는 지팡이로도 Table을 작업대로 바꾼다(BlockTable.java:282-287). 우리는 지팡이면 바꾸지 않는다(WoodenTableBlock.java:29).~~ 고침(2026-12-14): 지팡이로도 바뀌고, 지팡이만 작업대에 들어가지 않는다.
- 크기 중간 — 문서 기록 있음(몸체만, 2단계). 완드 위치·소리·지팡이는 기록 없음.

~~**Research Table**(TileResearchTable, blockTable 2~13)~~ — 고침(2026-12-14): Table 둘을 붙여 놓고 Scribing Tools로 쳐야 두 칸 탁자가 된다. 연구 탁자 아이템은 없고 부수면 Table이 나오며, 짝이 사라지면 Table로 돌아간다. 어느 칸이든 늘 화면을 연다. 몸체는 `ModelResearchTable`, 깃펜·잉크병·양피지 여섯 장을 TC4 렌더러대로 그린다. 고침(2026-12-15): 리본은 노트 연구의 가장 많은 상 색이고, 노트가 없거나 연구를 못 찾을 때만 회색이다. ~~남은 것: 아이템이 없어져 데이터 맵의 Research Table 상(Mind 4)이 쓰이지 않는다.~~ 고침(2026-12-16): 데이터 맵에는 Research Table 항목이 없었다. 살펴보면 TC4 `blockTable 2`대로 Table의 상에 Mind 4를 더해 읽는다(`research/ScanTarget.OfBlock`). 옛 설명: 동작 다름(+그림 다름)
- TC4는 Table 두 개를 붙여 놓고 Scribing Tools로 쳐야 두 칸짜리 탁자가 된다(ItemInkwell.java:44-59). 우리는 Table 하나로 한 칸짜리가 된다(WoodenTableBlock.java:35-39).
- TC4는 부수면 Table이 나오고, 연구 탁자 아이템이 따로 없다(BlockTable.java:100-107). 우리에게는 `research_table` 아이템이 있고 부수면 그것이 나온다.
- 우리는 우클릭으로 도구·노트를 바로 꽂고 `BOOK_PUT`·`BOOK_PAGE_TURN` 소리를 낸다(ResearchTableBlock.java:114, 129). TC4는 늘 화면을 연다. 몸체(`restable.png`, ModelResearchTable)도 그리지 않는다.
- 크기 큼 — 문서 기록: 몸체 두 칸 문제만 2단계에 있다. 만들기·드롭·소리는 기록 없음.

~~**Table**(TileTable, blockTable 0/1)~~ — 고침(2026-12-14): `ModelTable`·`table.png`로 그리고, X축으로 놓으면 90° 돈다. 경도 2.5. 아이템도 같은 모델이다. 옛 설명: 그림 다름
- TC4는 `table.png` 모델을 렌더러로 그리고, 놓는 방향에 따라 메타 0/1로 90° 돌린다(TileTableRenderer:23-27, BlockTable.java:75-81). 우리 `block/table_wood`는 `withoutFour`에 있어 빠진 모델이고, 방향이 없으며, `table.png` 매핑도 없다.
- 경도가 우리 2.0, TC4 2.5다.
- 크기 중간 — 문서 기록 있음(모양만). 방향·경도는 기록 없음.

~~**Runic Matrix + Infusion Pillar**(TileInfusionMatrix, TileInfusionPillar, blockStoneDevice 2, 3/4)~~ — 고침(2026-12-15): 값은 원초 상마다 25, 모서리는 아래 Bricks·위 Arcane Stone만 받는다. 기둥은 제단이 잠들어도 남고, 기둥이 서 있으면 지팡이로 값 없이 다시 깨운다. 한 칸을 부수면 짝 칸도 부서져 Bricks/Block을 떨군다. 주입 중 행렬을 부수면 2.0 폭발이 난다. 일시 뒤틀림 사고는 1~5, 안정화 태그에서 `#minecraft:candles`를 뺐다. 옛 설명: 동작 다름
- 제단을 세우는 값이 우리는 원초 상마다 75다(InfusionMatrixBlockEntity.java:256). TC4는 25다(WandManager.java:139-145).
- TC4 모서리 돌은 위 칸이 Arcane Stone Block, 아래 칸이 Arcane Stone Bricks여야 한다(WandManager.java:162-168). 우리는 여덟 칸 모두 `arcane_stone`을 받는다.
- TC4 기둥은 무너지지 않고 남으며, 하나를 부수면 짝 칸도 부서지고 Bricks/Block을 떨군다(BlockStoneDevice.java:229, 314-322). 우리는 제단이 잠들면 기둥이 돌로 돌아간다. TC4는 주입 중에 행렬을 부수면 2.0 폭발이 나는데(:291) 우리는 실패 처리만 한다(InfusionMatrixBlock.java:142).
- 일시 뒤틀림 사고가 TC4는 1~5(TileInfusionMatrix.java:658), 우리는 2~5다(InfusionMishaps.java:140). 안정화 태그에 TC4에 없는 바닐라 `#minecraft:candles`가 들어 있다.
- 크기 중간 — 문서 기록 없음(387행은 2~5를 원본 값으로 적었다).

~~**Arcane Pedestal**(TilePedestal, blockStoneDevice 1)~~ — 고침(2026-12-14): 상자 셋 모델, 1°/틱 회전·sin(t/16)×0.05 흔들림·블록 2배, 위에 블록이 놓이면 떨구기, 꺼낼 때 플레이어 자리에 떨구기. 옛 설명: 그림 다름(+동작 다름)
- 모델 `block/pedestal`이 `withoutFour`에 있다. 그림 `pedestal_side/top`은 매핑돼 있다.
- TC4 렌더러는 1°/틱으로 돌고, sin(t/16)×0.05로 흔들리며, 블록 아이템을 2배로 그린다(TilePedestalRenderer:22-27). 우리는 4°/틱, 64틱 주기이고 2배 확대가 없다(ArcanePedestalRenderer.java:15-18).
- TC4는 위에 블록이 놓이면 든 것을 떨구고(BlockStoneDevice.java:306-309), 손에 무엇을 들었든 먼저 빼 준다. 우리는 둘 다 하지 않는다.
- 크기 중간 — 문서 기록 있음(모델만). 렌더러·동작은 기록 없음.

~~**Wand Recharge Pedestal**(TileWandPedestal, blockStoneDevice 5)~~ — 고침(2026-12-14): `wandpedestal_side/top`과 `pedestal_top`으로 상자 셋을 그린다. 옛 설명: 그림 다름
- 블록 모델 `block/legacy/recharge_pedestal`이 `withoutFour`에 있다(ModBlockStateProvider.java:350). TC4 jar에는 `wandpedestal_side/top`이 있고 상자 셋으로 그린다(BlockStoneDevice.java:69-70, BlockStoneDeviceRenderer:279-288). 이 그림은 매핑되지 않았다. 동작은 같다.
- 크기 작음 — 문서 기록 틀림. 2단계는 "TC4 그림이 없는 것: Recharge Pedestal"이라고 적었다.

~~**Charged Obsidian Totem**(TileNode, blockCosmeticSolid 8)~~ — 고침(2026-12-14): 블록 추가(노드를 품음, `burst`·`craftfail`, Ethereal Essence, 드롭 Obsidian Tile), Obsidian Totem 생성에서 Dark 노드와 함께 생긴다. 아래는 옛 설명.
- 우리에게 블록이 없다. Obsidian Totem 기둥 속에 노드를 품고 생기는 월드젠도 없다(ThaumcraftWorldGenerator.java:153-176). TC4는 부술 때 `burst` 효과와 `craftfail` 소리를 내고 Ethereal Essence를 떨군다(BlockCosmeticSolid.java:255-275).
- 크기 중간 — 문서 기록 없음.

**Aura Node**(TileNode, blockAiry 0) — 1.21 적응
- 다시 불러올 때 밀린 재생을 TC4의 75 ms 대신 게임 시간으로 센다. 나머지 동작·그림은 TC4대로다.
- 크기 작음 — 문서 기록 있음.

~~**Node in a Jar**(TileJarNode, blockJar 2)~~ — 고침(2026-12-14): 빛 11. 고침(2026-12-15): 몸체는 12번 묶음에서 Warded Jar와 같은 `jar` 모델로 맞췄다. 애니메이션은 TC4 렌더러가 크기만 바꾸고 그 안에서 아무것도 그리지 않아 보이지 않으므로, 쓰이지 않던 `animate` 필드를 지웠다. 옛 설명: 동작 다름
- 빛이 우리 8(ModBlocks.java:148), TC4 11이다(BlockJar.java:324). 병이 줄어드는 애니메이션이 없고, 몸체도 Warded Jar처럼 그려지지 않는다.
- 크기 작음 — 문서 기록 일부(애니메이션만 있음).

~~**Brain in a Jar**(TileJarBrain, blockJar 1)~~ — 고침(2026-12-15): 부수면 모은 경험치를 구슬로 다 쏟고 빈 Brain in a Jar를 떨군다. `STORED_XP` 컴포넌트와 툴팁을 걷어냈다. 옛 설명: 동작 다름
- TC4는 부수면 모은 경험치를 구슬로 다 쏟고 빈 병을 떨군다(BlockJar.java:166-180). 우리는 경험치를 아이템 컴포넌트 `STORED_XP`에 담아 들고 나온다(BrainJarBlockEntity.java:121-130). 2000·6칸 흡입·비교기·마법 부여 +2는 같다.
- 크기 작음 — 문서 기록 없음.

~~**Mnemonic Matrix**(TileBrainbox, blockMetalDevice 12)~~ — 고침(2026-12-14): `brain_box` 상자(3~13)에 받친 쪽 4×4 막대를 붙인다. 아이템은 상자만. 옛 설명: 그림 다름
- `block/mnemonic_matrix`가 `withoutFour`에 있어 빠진 모델로 보인다. TC4는 `brainbox` 상자(3~13)에 바라보는 쪽 막대를 붙여 그린다(BlockMetalDeviceRenderer:162-190). 그림 `brain_box`는 매핑돼 있다.
- 크기 작음 — 문서 기록 있음.

~~**Focal Manipulator**(TileFocalManipulator, blockStoneDevice 13)~~ — 고침(2026-12-15): 작업 중이면 클라이언트가 매 틱 +1.25 높이에 112번 칸 9프레임 입자를 낸다(`client/DeviceEffects.java`). 옛 설명: 그림 다름(일부 고침)
- 고침(2026-12-14): `ModelArcaneWorkbench`에 `wandtable.png`를 입혀 그리고, 위에서 포커스가 돈다. ~~남은 것: 작업 중 입자.~~ 고침(2026-12-15): 위 줄의 `client/DeviceEffects`가 낸다. 옛 설명: 블록 엔티티 렌더러가 없고(ThaumicRekindledClientSetup에 등록 없음), `block/focal_manipulator`는 `withoutFour`에 있다. TC4는 `ModelArcaneWorkbench`에 `wandtable.png`(매핑 없음)를 입혀 그리고, 위에서 포커스가 돈다(TileFocalManipulatorRenderer:26-44). 작업 중 +1.25 높이의 입자도 우리에게 없다.
- 화면(192×233, 칸 88,60)과 동작(5틱마다 최대 100, 레벨 = 단계×8)은 같다.
- 크기 중간 — 문서 기록 일부(모양만 있음).

#### 기계·잡다

~~**Infernal Furnace**(TileArcaneFurnace) — 동작 다름~~ 고침(2026-12-14).
- ~~TC4는 굽는 동안 매 틱 speedyTime을 1씩 줄이고, 0이 되면 Ignis 5센티비스를 다시 끈다(TileArcaneFurnace.java:126-131). 5센티비스로 5틱 동안 빨라진다.~~
- ~~우리는 한 번 구울 때마다 1씩 줄인다(InfernalFurnaceBlockEntity.java:80-92). 그래서 5센티비스로 다섯 번을 빠르게 굽고, 비스가 수십 배 적게 든다.~~ 고침(2026-12-14): 굽는 틱마다 줄이고 0이면 다시 끈다.
- 크기 중간 — 문서 기록 없음(1478의 "한 점이 한 번 빠르게"는 우리 식을 적은 것이다).

~~**Infernal Furnace Nozzle**(TileArcaneFurnaceNozzle, blockArcaneFurnace 2·4·5·6·8)~~ — 고침(2026-12-15): 껍데기 칸 2·4·5·6·8이 `FurnaceNozzleBlockEntity`를 갖고, 심장에 닿은 칸이 관으로 Ignis를 5틱마다 1씩 받아 speedyTime +600(60 미만일 때, 흡입 128은 40 미만일 때). 옛 설명: 없음
- TC4는 껍데기의 변 가운데 칸과 바닥 가운데 칸이 노즐이 된다(BlockArcaneFurnace.java:361-367). 관으로 Ignis 에센시아 1을 받을 때마다 speedyTime +600이다(TileArcaneFurnaceNozzle.java:19-37). 우리 FurnaceShellBlock에는 블록 엔티티도 에센시아 입구도 없다.
- 크기 중간 — 문서 기록 없음.

~~**Infernal Furnace 모양**~~ — 고침(2026-12-14): 27칸이 TC4 메타 번호(1 + x + 3z, 철창 10)를 들고 `furnace0~26`을 TC4 규칙대로 이어 붙인다. 철창 칸은 남아 입구 면 둘과 불꽃을 그리고, 심장 쪽 절반만 막는다. 심장은 용암 상자(높이 4/16). 경도 10, 저항 500, 빛 3(심장·철창 13). 노즐은 아래 항목에 남았다. 옛 설명: TC5 대체물
- TC4는 27칸을 모두 blockArcaneFurnace 메타 0~10으로 바꾸고, `furnace0~26` 이어 붙는 그림으로 그린다(BlockArcaneFurnace.java:44-48, WandManager.java:466-485). 심장과 철창 칸은 빛 13이다.
- 우리는 껍데기를 보이지 않게 하고(FurnaceShellBlock.java:34) 심장 칸의 TC5 JSON `block/infernal_furnace` 하나로 그린다. 이 JSON은 `withoutFour`에 있어 빠진 모델로 보인다.
- 크기 중간 — 문서 기록 있음(2단계, 1561).

~~**Arcane Lamp·Lamp of Growth·Lamp of Fertility 모양**(blockMetalDevice 7/8/13)~~ — 고침(2026-12-14): 돌리지 않는 4~12×2~14 상자에 TC4 램프 그림(꺼지면 `_off`)을 입히고, 받친 쪽에 `Bore.png` 노즐을 그린다(받침이 Arcane Bore Base면 하나 더). 옛 설명: TC5 대체물
- TC4는 W4~W12×W2~W14 상자 하나로 그린다(BlockMetalDeviceRenderer.java:154-157). 그림은 `lamp_side/top`, `lamp_grow_*(_off)`, `lamp_fert_*(_off)`이다(BlockMetalDevice.java:81-92). jar에 있지만 매핑되지 않았다.
- 우리는 TC5 `legacy/lamp`·`lamp_stand` JSON과 TC5 그림을 쓴다. 모두 `withoutFour`에 있다. ~~TC4 렌더러가 받침에 붙을 때 `Bore.png`로 무엇을 그리는지는 바이트코드만 남아 있어 확인 못 함.~~ 위 제목 줄대로 2026-12-14에 노즐을 그렸다.
- 크기 중간 — 문서 기록 있음(1561).

~~**Arcane Lamp**(TileArcaneLamp, blockMetalDevice 7)~~ — 고침(2026-12-14): 매 틱, 하늘빛까지 친 빛이 9 미만인 곳에 놓고, 시야 검사와 레드스톤 끄기를 걷어냈다. 옛 설명: 동작 다름
- TC4는 매 틱 ±15 안의 공기 칸에 빛(Airy 3)을 놓는다. 조건은 전체 빛 9 미만이고, 레드스톤과 상관없이 늘 켜져 있다(TileArcaneLamp.java:15-35, BlockMetalDevice.java:813-818).
- 우리는 5틱마다, 블록 빛 11 미만일 때 놓고 시야 검사를 더한다(ArcaneLampBlockEntity.java:18, 20, 41). 레드스톤이 들어오면 꺼지고 놓은 빛을 거둔다(LampBlock.java:74, 96). 이것은 TC5 동작이다.
- 크기 중간 — 문서 기록 없음(10B는 레드스톤 끄기를 원본 동작으로 적었다).

~~**Lamp of Growth**(TileArcaneLampGrowth, blockMetalDevice 8)~~ — 고침(2026-12-14): 레드스톤 끄기를 걷어냈고 빛은 8/15다. 고침(2026-12-15): 매번 내던 HAPPY_VILLAGER를 걷어내고, 마지막으로 돌본 식물이 바뀌면 초록 반짝이(0x40FF40)를 낸다. 1.7.10 `scheduleBlockUpdate`가 부르던 성장 틱은 지금의 `randomTick`이라 그대로 둔다. 옛 설명: 동작 다름
- TC4에는 레드스톤 끄기가 없다. 빛은 charges가 있으면 15, 없으면 8이다(BlockMetalDevice.java:821-829). 대상에 `scheduleBlockUpdate`를 주고, 대상이 바뀔 때 초록 `blockSparkle`(0x40FF40)을 낸다(TileArcaneLampGrowth.java:90).
- 우리는 신호가 있으면 꺼지고, 빛이 0/15다(GrowthLampBlockEntity.java:46). 대상에 `randomTick`을 주고, 매번 HAPPY_VILLAGER 입자를 낸다(:73).
- 크기 작음 — 문서 기록 없음.

~~**Lamp of Fertility**(TileArcaneLampFertility, blockMetalDevice 13)~~ — 고침(2026-12-14): 레드스톤 끄기를 걷어냈고 빛은 8/15다. 옛 설명: 동작 다름
- TC4에는 레드스톤 끄기가 없고 빛이 8/15다. 우리는 신호가 있으면 멈추고 빛이 0/15다(FertilityLampBlockEntity.java:39). Victus 4칸·300틱·7칸·7마리 상한·2 소모는 같다.
- 크기 작음 — 문서 기록 없음.

~~**Arcane Ear**(TileSensor, blockWoodenDevice 1)~~ — 고침(2026-12-14): 바닥에 서는 꽉 찬 블록으로 바꿨다. 받침·기둥·종 여덟을 `arcaneear*`로 그리고, 소리는 아래 블록으로 정하며 위가 비어야 울린다. 옛 설명: TC5 대체물
- TC4 귀는 바닥에 서는 한 방향뿐이다. 소리 종류는 아래 블록 재질로 정하고, 위가 공기여야 울린다(TileSensor updateTone/triggerNote). `arcaneear*` 그림 일곱으로 받침·기둥·종을 그린다(BlockWoodenDeviceRenderer.java:189-230).
- 우리는 여섯 방향 FACING이고(ArcaneEarBlock.java:37, 64), 모델은 `withoutFour`에 있는 TC5 `arcane_ear_on/off` JSON이다. 64칸·10틱 신호·음 25단은 같다. 소리 종류를 블록 `instrument()`로 읽는 것은 1.21 적응이다.
- 크기 중간 — 문서 기록 있음(모양만, 1561). 방향 차이는 기록 없음.

~~**Arcane Levitator**(TileLifter, blockLifter)~~ — 고침(2026-12-14): TileLifter대로 위로만 민다. 범위 10, 아래에 쌓인 신호 없는 Levitator마다 +10, 100틱마다 다시 재고, 자신이나 위 칸에 신호가 있으면 멈춘다. 웅크리면 천천히 내려온다. 블록은 `liftertop`·`lifterside`·`arcaneearbottom` 상자에 `animatedglow`를 안쪽에 덧그리고(위 초록, 옆 보라), 위에 반짝이를 낸다. 경도 2.5. 옛 설명: TC5 대체물
- TC4는 위로만 민다. 범위는 기본 10이고, 아래에 신호 없는 Levitator가 하나 쌓일 때마다 +10이다. 100틱마다 다시 재고, 자신이나 위 칸에 신호가 있으면 멈춘다(TileLifter.java:22-40). 블록은 `liftertop`·`lifterside`·`arcaneearbottom`에 `animatedglow`를 덧그린 꽉 찬 상자다(BlockLifter.java:36-39).
- 우리는 여섯 방향이다. 클릭으로 범위 4/8/16/32를 고르고, 옆으로 밀 때 띄워 주며, 공기 반짝이를 낸다(LevitatorBlockEntity.java:25, 125). 모델은 `withoutFour`에 있는 TC5 `levitator_on/off` JSON이다.
- 크기 큼 — 문서 기록 틀림. 1563은 "TC4 그림이 없는 것: Levitator"라고 적었지만, jar에 `liftertop`·`lifterside`가 있다.

~~**Paving Stone of Warding**(TileWardingStone, blockCosmeticSolid 3; 우리 `barrier_stone`)~~ — 고침(2026-12-15): 입자를 `blockRunes`로 바꿨다. 힘을 받으면 파랑 둘, 위가 막히면 빨강 셋, 위에 선 생물(플레이어 제외)이 있으면 보라 하나다. 옛 설명: 그림 다름
- TC4는 여섯 면 모두 `paving_stone_warding`인 꽉 찬 블록이고(BlockCosmeticSolid.java:57, 145), 입자는 FX `blockRunes`다(:285-330). 모양은 고침(2026-12-14). ~~남은 것: 입자.~~ 고침: `BarrierStoneBlock`이 이미 룬 입자를 낸다.
- ~~우리는 높이 15/16의 farmland 모양에 옆면이 `arcane_stone_bricks`이다.~~ 입자는 아직 바닐라 Dust다(`BarrierStoneBlock`). 밀어내기 5틱·0.2·3칸과 100틱마다 Warding Aura를 세우는 것은 같다.
- 크기 작음 — 문서 기록 없음.

~~**Arcane Spa**(TileSpa, blockStoneDevice 12)~~ — 고침(2026-12-15): 아랫면을 `pedestal_top`으로 바꿨다. 옛 설명: 그림 다름
- 아랫면이 TC4는 `pedestal_top`이다(BlockStoneDevice.java:136-139). 우리는 `minecraft:block/furnace_top`이다(models/block/spa.json). 동작과 GUI(칸 65,31, 탱크 5000, 40틱, ±2)는 같다.
- 크기 작음 — 문서 기록 틀림(PORTING_PLAN 23은 스파 면을 "맞음"으로 적었다).

~~**Arcane Bore Base**(TileArcaneBoreBase, blockWoodenDevice 4)~~ — 고침(2026-12-15): 확인해 보니 이미 같다. 여섯 면 모두 이어지고, 주둥이 면만 흡입 0, 나머지는 128이다. 옛 설명: 동작 다름
- TC4 받침은 여섯 면 모두 관이 붙는다. 주둥이 면만 흡입 0이고, 나머지 면은 128이다(TileArcaneBoreBase.java:100). 우리는 수평 네 면 가운데 주둥이를 뺀 쪽만 닿는다(ArcaneBoreBaseBlockEntity.java:59-61).
- 크기 작음 — 문서 기록 없음.

**Arcane Bellows**(TileBellows, blockWoodenDevice 0) — 1.21 적응
- TC4는 놓을 때 앞에 바닐라 화로가 있어야만 `onVanillaFurnace`가 켜진다(BlockWoodenDeviceItem.java:49-52). 우리는 앞에 있는 아무 `AbstractFurnaceBlockEntity`나 민다. 훈연기와 용광로도, 나중에 놓은 화로도 포함된다(BellowsBlockEntity.java:37).
- 크기 작음 — 문서 기록 일부(놓는 방향 차이만 645에 있음).

~~**Ethereal Bloom**(TileEtherealBloom, blockCustomPlant 4)~~ — 고침(2026-12-15): 20틱마다 반지름 9 안의 무작위 한 기둥을 본다. 그 땅이 Tainted Land·Eerie·Magical Forest일 때만 생성 바이옴으로 되돌리고, 생성 바이옴이 오염 땅이면 Plains로 바꾼다. 오염 블록을 직접 죽이지 않고 잠들지도 않는다. 연구 글도 고쳤다. 옛 설명: TC5 대체물
- TC4는 20틱마다 9칸 안의 무작위 한 점을 본다. 그 점이 Taint·Eerie·Magical Forest 바이옴일 때만 생성 바이옴으로 되돌리고, 오염 땅은 Plains로 바꾼다(TileEtherealBloom.java:17-45). 오염 블록은 직접 죽이지 않고, 잠들지도 않는다.
- 우리는 TC5식으로 돌며 기우는 선 양쪽 7칸을 훑는다. 어떤 바이옴이든 되돌리고, 오염 블록을 죽이며, 300번 못 찾으면 잔다(EtherealBloomBlockEntity.java:20, 110, 114).
- 크기 중간 — 문서 기록 없음(1124는 이것을 원본 동작으로 적었다).

~~**Mana Bean pod**(TileManaPod, blockManaPod)~~ — 고침(2026-12-14): 블록·블록 엔티티·렌더러·Mana Bean·Magical Forest 생성 추가. 아래는 옛 설명.
- TC4는 Magical Forest 나무에 매달려 자라는 꼬투리와 Mana Bean이 있다(WorldGenManaPods, TileManaPodRenderer, `manapod_*` 그림). 우리에게는 블록·아이템·월드 생성이 모두 없다.
- 크기 중간 — 문서 기록 일부(1551 "Mana Pod가 없어").

~~**Empty Space**(TileHole, blockHole)~~ — 고침(2026-12-15): `HoleRenderer`가 불투명한 이웃 면 안쪽에 터널 면을 그리고(512 거리² 밖은 `particlefield32` 한 장), 열린 면과 막힌 면이 만나는 모서리에 반짝이(2번 색)를 내며, 닫힐 때 `blockSparkle` 0x400040 하나를 보낸다. 옛 설명: 그림 다름
- 동작(3×3, 앞으로 뚫기, 시간 뒤 되돌리기)은 같다. TC4는 막힌 이웃 면에 `tunnel.png`·`particlefield.png`로 엔드포털 같은 면을 그린다(TileHoleRenderer.java:20-60). 가장자리 반짝이(TileHole.java:41, 112)를 내고 닫힐 때 `blockSparkle`을 낸다. 우리는 공기 모델이고 렌더러도 입자도 없다(blockstates/hole.json).
- 크기 중간 — 문서 기록 없음.

~~**Crimson Cult Banner 아이템**(TileBanner, blockWoodenDevice 8)~~ — 고침(2026-12-14): 아이템도 `ModelBanner`로 그린다. 천 색은 TC4 `Utils.colors`(불꽃놀이 색)다. 옛 설명: 그림 다름
- 블록 동작은 같다. TC4 아이템은 `ItemBannerRenderer`로 `ModelBanner`를 그린다. 우리 아이템 그림 `item/banner*`는 `withoutFour`에 있어 빠진 그림으로 보인다.
- 크기 작음 — 문서 기록 있음(1563 "깃발 아이템").

#### 엘드리치

~~**Eldritch Altar**(TileEldritchAltar, blockEldritch 0)~~ — 정리(2026-12-15): 아래 차이는 2026-12-14에 모두 고쳤다. 옛 설명: 동작 다름
- ~~TC4는 제단 바로 위의 노드가 DARK(Sinister)일 때만 Oculus가 열린다(WandManager.java:528-536). 값은 원초마다 100 비스다(`consumeAllVisCrafting` ×100, :538-547).~~
- ~~우리는 위 노드를 보지 않고 무엇이 있든 차원문으로 바꾼다(Oculus.java:24-38). 값은 원초마다 500 비스다(Oculus.java:18, 29).~~ 고침(2026-12-14): 위 노드가 Sinister가 아니면 열리지 않고, 값은 100이다.
- 눈 끼우기·소환(80틱 뒤 40틱마다, 사제 넷→기사, 수호자)·NBT는 TC4 그대로다(EldritchAltarBlockEntity.java:68-153). 미로를 동기로 만드는 것(`ensureMaze`)은 1.21 적응이다.
- 크기 중간 — 문서 기록 없음(935는 500을 원본 값처럼 적었다. TC5 `WandTriggers.createOculus` 값이다).

~~**Eldritch Obelisk / Eldritch Capstone**(TileEldritchObelisk·TileEldritchCap, blockEldritch 1/3)~~ — 고침(2026-12-15): Outer Lands에서는 `obelisk_side_2`·`obelisk_cap_2`로 그린다. 제단 위 Capstone은 TC4처럼 `obelisk_cap_altar`다(ClientProxy:480; 우리는 늘 `obelisk_cap`이었다). 옛 설명: 그림 다름
- TC4 렌더러는 Outer Lands 차원에서 `obelisk_side_2`·`obelisk_cap_2`로 바꿔 그린다(TileEldritchObeliskRenderer.java:69-72, TileEldritchCapRenderer.java:44-46). 우리는 이 그림을 가져오기만 하고(LegacyAssets.java:395) 렌더러는 늘 `obelisk_side`·`obelisk_cap`을 쓴다(EldritchObeliskRenderer.java:23, EldritchCapRenderer.java:25). 바깥 땅 보스 방의 Capstone이 여기에 해당한다.
- 오벨리스크 동작(매 틱 6칸, 힘·재생 40틱, wispFX4)은 같다.
- 크기 작음 — 문서 기록 없음.

~~**Ancient Locking Mechanism**(TileEldritchLock, blockEldritch 8)~~ — 고침(2026-12-15): 문을 지울 때 `PacketFXBlockSparkle`(0x400040)을 보낸다. 옛 설명: 동작 다름
- ~~보스 알림 문구가 나오지 않는다.~~ 고침(2026-12-14): 네 키와, 같이 빠져 있던 `entity.thaumicrekindled.boss.enraged`에 우리 문구를 넣었다. 옛 설명: 우리는 `boss.thaumicrekindled.golem/warden/crimson/taint` 키를 보낸다(BossRooms.java:80). 이 키는 lang(`en_us.json`)에 없어 키 문자열이 그대로 뜬다. TC4는 `tc.boss.*` 문구를 300 거리² 안의 플레이어에게 보낸다(TileEldritchLock.java:218-222).
- 문을 지울 때 TC4는 `PacketFXBlockSparkle`(0x400040)이다(:110-124). 우리는 바닐라 보라 Dust다(BossRooms.java:83-89). 서판 끼우기·5틱 pump·100틱 뒤 ice와 보스 고르기는 같다.
- 크기 작음 — 문서 기록 없음.

~~**Runed Stone**(TileEldritchTrap, blockEldritch 10)~~ — 고침(2026-12-14): 블록 추가(`runed_stone`, 아이템 없음): 경도 15·저항 30, 빛 0, 스폰 불가, 드롭 없음, 경험치 1~4. 블록 엔티티가 20틱 뒤부터 10~34틱마다 3칸 안 가장 가까운 플레이어(관전자 제외)에게 마법 피해 2, 반반으로 일시 뒤틀림 1~2, 블록에서 눈까지 번개(Node Zap 패킷을 두 점 사이로 넓힘). 둘레 빈칸에 TC4 `particles.png` 6행 룬 입자를 면에 붙여 띄운다. 그림 `es_5~8`을 면마다 고른다. 미로 장식의 1/24과 함정 통로(11)의 벽 1/3에 놓인다. 고침(2026-12-15): 아이템을 붙이고(크리에이티브 목록에서는 숨김) 상 공허 8·엘드리치 8·감각 4를 준다. ~~남은 것: 섬세한 손길로 캐면 1.21 규칙대로 경험치가 없다.~~ 고침(2026-12-16): TC4는 타일 엔티티가 있는 블록을 섬세한 손길로 떼어 낼 수 없어서 경험치가 그대로 나온다. 그래서 Runed Stone(1~4)과 Crab Spawner(6~10)는 플레이어가 섬세한 손길로 캐도 경험치를 준다(`block/eldritch/TrappedStoneExperience`). 전에는 Runed Stone 경험치를 `spawnAfterBreak`에서 냈는데, NeoForge가 그 경험치 인자를 늘 false로 넘겨 아예 나오지 않았다. 이제 `getExpDrop`으로 낸다. 옛 설명(아래 줄까지): 없음
- TC4는 20틱 뒤부터 10~34틱마다 3칸 안 가장 가까운 플레이어에게 마법 피해 2를 준다. 반반 확률로 일시 뒤틀림 1~2를 더하고, `PacketFXBlockZap`을 낸다(TileEldritchTrap.java:15-49). 블록 둘레에 `blockRunes` 입자를 낸다(BlockEldritch.java:301-318).
- 우리에게는 블록이 없고, 미로 장식 칸은 벽으로 둔다.
- 크기 중간 — 문서 기록 있음(1547).

~~**Eldritch Nothing**(TileEldritchNothing, blockEldritchNothing)~~ — 고침(2026-12-14): 블록 추가(`eldritch_nothing`, 아이템 없음): 부서지지 않음(저항 3600000), 빛 3, 양털 소리, 겨눌 수 없음, 1/8 들인 충돌 상자, 20틱 넘게 산 엔티티(크리에이티브 제외)에 outOfWorld 8, 스폰 불가, 드롭·픽블록 없음. 옆면이 하나라도 불투명하지 않으면 `exposed`가 되어 그때만 블록 엔티티를 두고, 렌더러가 열린 면에 `tunnel`·`particlefield`를 끝 차원문 셰이더로 그린다. Ancient Bedrock·Deadly Void는 걷어냈다. 16겹은 바닐라 끝 차원문 셰이더가 같은 방식(터널 한 겹 + 입자장 열다섯 겹)으로 그린다. 512 거리² 밖에서 `particlefield32` 한 장만 그리는 것도 고침(2026-12-15). TC4는 생성 때 드러난 면을 차원문 방 귀퉁이에만 알렸는데(나머지는 이웃이 바뀔 때까지 보이지 않음), 우리는 생성이 끝날 때 그 청크 안의 드러난 것을 모두 연다. 옛 설명(아래 줄까지): TC5 대체물
- TC4 미로 경계는 blockEldritchNothing이다(GenCommon). 부서지지 않고 빛 0.2다. 충돌 상자는 1/8 들여 있고, 20틱 넘게 산 엔티티(크리에이티브 제외)에 outOfWorld 피해 8을 준다. 드롭·픽블록이 없다. 드러나면 메타 1이 되어 TileEldritchNothingRenderer가 `tunnel`·`particlefield` 우주 면을 그린다(BlockEldritchNothing.java 전체).
- 우리는 TC5 `BlockStoneTC`·`BlockVacuum`을 옮긴 Ancient Bedrock + Deadly Void(`vacuum`)를 쓴다. 드러나면 보이지 않는 공기 같은 공허가 12칸까지 번지고, 엔티티를 빨아들이며, 피해 10/1을 준다(AncientBedrockBlock.java:20-38, VacuumBlock.java:24-183). 둘 다 TC4 lang에 없는 이름이다.
- 크기 중간 — 문서 기록 없음(953은 `BlockVacuum`·`BlockStoneTC`를 원본 출처로 적었다).

## 3. 아이템 대조 (TC4 `ConfigItems` 전 아이템·메타)

경로 줄임: TC4 = `C:\Users\im\Desktop\thaumref\tc4\src\thaumcraft\`, 우리 = `src/main/java/me/moonscenty/thaumicrekindled/`.
같은 메타 묶음(예: 파편 여섯, 고기 너깃 넷, 갑옷 한 벌)은 한 항목으로 셌다.

### 1. 한 줄 요약

대조한 항목은 99개다. 이 가운데 57개는 같고 42개는 다르다. 상태별로 나누면 동작 다름 29, 없음 6, TC4에 없음(우리만 있음) 2, TC5 대체물 1, 1.21 적응 4이다. 그림만 다른 항목은 따로 없다(Nitor에 겹쳐 적음).

### 2. 같은 것

Alumentum, Thaumium Ingot, Quicksilver, Magic Tallow, Amber, Enchanted Fabric, Vis Filter, Mirrored Glass, Tainted Goo, Taint Tendril(4321분의 스택 수 확률 중독 포함), Jar Label, Salis Mundus, Void metal Ingot, Void Seed, Gold Coin, Copper Nugget, Quicksilver Drop, Thaumium Nugget, Void metal Nugget, Native Iron/Copper/Gold/Cinnabar Cluster(넷), Air~Entropy Shard(색은 `BlockCustomOreItem.colors`), Balanced Shard, Chicken/Beef/Pork/Fish Nugget(1·0.3, 10틱), Triple Meat Treat(6·0.8, 재생 5초 0.66), Zombie Brain(4·0.2, 허기 30초 0.8, 뒤틀림 10% 고정 1 / 일시 1~3), Iron/Gold/Thaumium/Void Wand Cap과 Thaumium·Void inert(할인 1.1/1.0/0.9/0.8, 만드는 값 1/3/6/9), Copper Wand Cap, Wand Rod 아이템(원시 지팡이 핵 제외), Thaumonomicon, Scribing Tools(1개, 내구 100), Magic Hand Mirror, Essentia Resonator, Sanity Checker, Iron/Gold Arcane Key, Arcane Door, Purifying Bath Salts(수명 200), Sanitizing Soap(200틱, 0.33+0.25+0.25), Bottled Taint(8개), Runed Tablet, Goggles of Revealing(350, 5%, 금 수리), Thaumium 갑옷, Void 갑옷(뒤틀림 1, 20틱 자가 수리), Robe 셋(2/2/1%), Fortress 갑옷(이벤트로 맞춘 근사), Cultist Robe, Cultist Plate, Cultist Boots(1%, 뒤틀림 1), Thaumostatic Harness, Bone Bow(512, 마법부여 3), Primal Arrow 여섯, Mundane Amulet/Ring/Belt, Runic Amulet/Ring/Girdle 변종 여덟(보호막 8·7·1·5·4·4·10·9), Vis Stone/Vis Amulet(2500/25000 센티비스), Thaumostatic Girdle(낙하 −0.33).

### 3. 차이 목록

#### 완드·지팡이·셉터

~~**Wand / Staff (막대 용량)** (`ItemWandCasting`, `WandRod`) — 동작 다름 — TC4 용량은 나무 25, Greatwood 50, 원소 막대 75, Silverwood 100 비스이다. 지팡이는 125·175·250, Primal은 250이다(`common/config/ConfigItems.java:291-309`, `getMaxVis` = 용량×100 센티비스, `ItemWandCasting.java:82`). 우리는 나무 100, Greatwood 250, 원소 375, Silverwood 500이고, 지팡이는 375·500·750, Primal 750이다(`registry/ModWandParts.java:23-59`). 막대마다 3~5배 크다. — 크기 큼 — 문서 기록 없음.~~ 고침(2026-12-14).

~~**원소 막대·Primal Staff 자연 충전** (`WandRodPrimalOnUpdate`) — 동작 다름 — TC4 원소 막대는 200틱마다 1비스를 채우고, 그 상이 최대의 1/10 아래일 때만 채운다. Primal Staff는 50틱마다 1/10 아래인 상 하나를 채운다(`common/items/wands/WandRodPrimalOnUpdate.java:25,30`). 우리는 모든 원소 막대와 Primal이 5틱마다 1비스씩, 최대의 50%까지 채운다(`item/WandItem.java:47,53,240`). 원소 막대는 40배, Primal은 10배 빠르고, 차는 한도도 5배 높다. — 크기 중간 — 문서 기록 없음("막대의 느린 충전은 남음"만 있음).~~ 고침(2026-12-14).

~~**Staff 비스 할인** (`ItemWandCasting.getConsumptionModifier`) — TC4에 없음(우리만 있음) — TC4는 셉터에만 −0.1이 있고 지팡이 할인은 없다(`ItemWandCasting.java:254-274`). 우리는 포커스를 쓸 때 지팡이에 −0.1을 더 빼 준다(`item/WandItem.java:154`). TC5에서 남은 것으로 보인다. — 크기 작음 — 문서 기록 없음.~~ 고침(2026-12-14).

~~**Arcane Workbench 완드 조립 값** (`ArcaneWandRecipe`) — 동작 다름 — TC4는 원시 상마다 마개 값×막대 값을 받는다(예: Gold+Greatwood 9, Thaumium+Silverwood 54, Void+Primal 288; `common/lib/crafting/ArcaneWandRecipe.java:55,98`). 첫 완드는 일반 작업대에서 만든다(`ConfigRecipes.java:3857` WandBasic). 우리 `ArcaneWandRecipe`는 `cost()`가 EMPTY이고 `cost(input)`을 덮어쓰지 않아 공짜다(`crafting/ArcaneWandRecipe.java:58-60`, 주석에 "free on purpose"). — 크기 큼 — 문서 기록 없음.~~ 고침(2026-12-14).
- ~~남은 것: TC4는 완드·셉터를 조립할 때 그 마개와 막대의 연구도 마쳤는지 본다(`ArcaneWandRecipe.java:137,144`, `ArcaneSceptreRecipe.java:164,171`). 우리는 레시피 하나의 연구만 본다 — 크기 중간.~~ 고침(2026-12-15): `cap_*`·`rod_*` 연구를 본다. Iron 마개와 나무 막대는 TC4처럼 처음부터 안다.

~~**Sceptre 조립 값** (`ArcaneSceptreRecipe`) — 동작 다름 — TC4는 마개×막대×1.5이다(`common/lib/crafting/ArcaneSceptreRecipe.java:63`). 우리는 ×10이다(`crafting/ArcaneSceptreRecipe.java:33,53`). 용량 1.5배와 −10%는 같다. — 크기 중간 — 문서 기록 없음.~~ 고침(2026-12-14).

~~**Wand 툴팁**~~ — 고침(2026-12-15): 금색 Capacity 줄과 평균 비스 값(%), 상별 양 `a | b | …`(원시 색), Shift면 상마다 값·비율·포커스 1회 값, 굵은 기울임 초록 포커스 이름과 Shift 때 강화 목록(`client/ItemTooltips.java` `wand`). 옛 설명: 동작 다름 — TC4는 금색 "Capacity: N" 줄을 둔다. 그 아래에 상별 양을 `a | b | …`로 잇고 평균 소모율(%)을 붙이며, Shift를 누르면 상마다 소모율과 포커스 1회 값을 보인다. 포커스 이름은 굵은 초록이다(`ItemWandCasting.java:134-205`). 우리는 "상 have/room" 줄과 마개 할인 줄만 보이고 Shift 정보가 없다(`item/WandItem.java` `appendHoverText`). — 크기 작음 — 문서 기록 없음.

~~**Primal Staff Core** (`itemWandRod` 메타 100, `STAFF_ROD_PRIMAL`) — 동작 다름 — TC4의 만드는 값은 32이고 희귀도는 일반이다(`ConfigItems.java:309`). 우리는 만드는 값이 28이고(`registry/ModWandParts.java:59-60`) 아이템 희귀도가 UNCOMMON이다(`registry/ModItems.java:359`). 만드는 값은 완드 상 값(`aspect/AspectBonuses.java:126`)과 셉터 값에 들어간다. — 크기 작음 — 문서 기록 없음(문서 1509줄은 "원초 32"로 적어 코드와 어긋남).~~ 고침(2026-12-14).

**Silver Wand Cap / Silver Cap (inert)** (`itemWandCap` 메타 4·5, `WAND_CAP_SILVER` 1.0·원소 4종 0.95·만드는 값 4) — 없음 — TC4 `ConfigItems.java:320`에 있다. 우리에게는 마개·아이템·연구 `cap_silver`가 없다. — 크기 작음 — 문서 기록 있음(1430·1463줄).

#### 포커스

~~**포커스 비스 값 전부** (`ItemFocusFire/Frost/Shock/Excavation/Hellbat/Pech/PortableHole/Primal/Trade/Warding`) — 동작 다름 — TC4 값은 센티비스이다. Fire 0.1, Frost 0.05/0.02/0.02, Shock 0.25, Excavation 0.15(부순 블록마다), Hellbat 2/1/1, Pech 0.1×3, Portable Hole 엔트로피·공기 0.1(흙 없음), Primal 상마다 0.5~2.5, Trade 0.05×3, Warding 0.25/0.25/0.1이다(각 `foci/ItemFocus*.java` `cost` 필드). 우리는 정수 비스로 Fire 2, Frost 2/1/2, Shock 8, Excavation 1, Hellbat 10/5/5, Pech 2×3, Hole 엔트로피·공기·흙 25씩, Primal 10~18, Trade 1×3, Warding 1×3이다(`registry/ModItems.java:367-391`, `item/FocusItem.java` `primalCost`). 업그레이드 변종 값도 같은 비율로 크다(`wand/FocusUpgrades.java` fire/frost/shock/hellbat). 대개 10~200배 비싸고, Hole은 TC4에 없는 흙 값이 붙는다. 쿨다운과 업그레이드 표는 TC4와 같다. — 크기 큼 — 문서 기록 있음(Warding만, 1529줄). 나머지는 없음.~~ 고침(2026-12-14).

~~**Wand Focus: Excavation의 Enlarge 추가 값**~~ — 고침(2026-12-15): 다시 보니 이미 TC4와 같다: 값에 Enlarge를 얹지 않고, Enlarge 단계만큼 이웃을 더 부수며 부술 때마다 기본값을 받는다(`wand/spell/Excavation.java`). 옛 설명: TC4에 없음(우리만 있음) — TC4 `getVisCost`에는 Enlarge가 없다. 대신 Enlarge 단계만큼 이웃 블록을 더 부수며, 부술 때마다 기본값을 다시 받는다(`ItemFocusExcavation.java:70-98,196-204`). 우리는 기본값에 Enlarge 단계만큼 흙을 얹는다(`wand/FocusUpgrades.java:259`). — 크기 작음 — 문서 기록 없음.

~~**Wand Focus: Primal 구슬 궤적** (`EntityPrimalOrb`)~~ — 고침(2026-12-15): 속도 0.5, 중력 0.001, 20틱 뒤 보통 구슬은 흔들리고 Seeker는 16칸 안 가장 가까운 생물로 ±0.2씩 꺾인다(`wand/spell/PrimalOrb.java`). 옛 설명: 동작 다름 — TC4 보통 구슬은 20틱 뒤부터 무작위로 흔들리며 난다(`common/entities/projectile/EntityPrimalOrb.java:90-94`). 우리는 곧게 날고, Seeker만 꺾인다(`wand/spell/PrimalOrb.java:63` 주석). — 크기 작음 — 문서 기록 없음.

~~**Focus Pouch** (`ItemFocusPouchBauble`)~~ — 고침(2026-12-14): RARE, 툴팁 없음. 옛 설명: 동작 다름 — TC4 희귀도는 RARE이고 툴팁이 없다(`ItemFocusPouch.java:40-41`). 우리는 UNCOMMON이고 "holding n/18" 툴팁을 붙인다(`item/FocusPouchItem.java:27`). 18칸과 허리띠 칸은 같다. — 크기 작음 — 문서 기록 없음.

#### 연구·유물

~~**Thaumometer** (`ItemThaumometer`)~~ — 고침(2026-12-14): 25틱 중 남은 5틱, 곧 20틱에 스캔하고 UNCOMMON. 옛 설명: 동작 다름 — TC4는 사용 시간 25틱이고 남은 틱이 5 이하가 되면 스캔한다. 곧 20틱이 걸린다(`relics/ItemThaumometer.java:56,178`). 희귀도는 UNCOMMON이다. 우리는 30틱이 걸리고(`item/ThaumometerItem.java:18`) 희귀도가 없다(`registry/ModItems.java` THAUMOMETER). 모양은 TC4처럼 `scanner.obj`이다. — 크기 작음 — 문서 기록 없음.

~~**Research Notes** (`ItemResearchNotes`)~~ — 고침(2026-12-14): 노트 RARE, 다 푼 노트 EPIC. 고침(2026-12-15): 툴팁은 금색 연구 이름, 기울임 글, 뒤틀림이 있으면 굵은 보라 경고. 그림은 노트·발견 두 겹에 가장 많은 상 색을 칠한다. ~~남은 것: 1개씩 쌓이기는 1.21 아이템 코덱이 최대보다 큰 묶음을 거부해 TC4식 복사(묶음 +1)가 깨지므로 64로 둔다.~~ 고침(2026-12-16): TC4대로 1개씩 쌓인다. TC4는 복사한 노트를 탁자 칸 묶음에 +1로 쌓는데, 1.21에서는 최대를 넘는 묶음이 저장되지 않는다. 그래서 복사본은 복사한 사람의 가방으로 가고, 가방이 차 있으면 발밑에 떨어진다. 옛 설명: 동작 다름 — TC4는 1개씩 쌓이고, 희귀도는 노트 RARE, 발견(메타 64 이상) EPIC이다. 툴팁에는 연구 이름(금색), 연구 글(기울임), 뒤틀림 경고 "tc.forbidden"을 보인다(`ItemResearchNotes.java:40,104-125`). 우리는 64개까지 쌓이고(`registry/ModItems.java:62`) 희귀도가 없다. 툴팁도 "풀었음/안 풀었음"만 보인다(`item/ResearchNoteItem.java` `appendHoverText`). — 크기 작음 — 문서 기록 없음.

~~**Thaumonomicon Cheat Sheet** (`ItemThaumonomicon` 메타 42, EPIC, 모든 연구 열기)~~ — 고침(2026-12-15): `thaumonomicon_cheat` 아이템(EPIC, `thaumonomiconcheat` 그림). 설정 `allowCheatSheet`(기본 꺼짐)일 때만 크리에이티브 목록에 나오고, 읽으면 모든 연구와 못 찾은 상(각 50점)을 준다. 꺼져 있으면 보통 책처럼 형제 연구만 거둔다. 옛 설명: 없음 — 우리는 그 그림을 연구 탭 아이콘으로만 쓴다(`client/legacy/LegacyAssets.java:216`). — 크기 작음(크리에이티브 전용) — 문서 기록 없음.

#### 엘드리치 물건 (`ItemEldritchObject`)

~~**Primordial Pearl** (메타 3)~~ — 고침(2026-12-14): 1개씩, EPIC, 우리 말로 쓴 툴팁 두 줄, 불에 타지 않는 성질을 뺐다. 옛 설명: 동작 다름 — TC4는 1개씩 쌓이고 EPIC이다. 툴팁 두 줄("The very fabric of magic…")이 있고 불에 타지 않는 성질은 없다(`ItemEldritchObject.java:32,49-53,73-76`). 우리는 64개, 희귀도 없음, 툴팁 없음, `fireResistant`이다(`registry/ModItems.java:215`). 노드에 쓰는 동작은 같다. — 크기 작음 — 문서 기록 없음.

~~**Eldritch Eye** (메타 0)~~ — 고침(2026-12-15): 1개씩 쌓이고 UNCOMMON, 어두운 보라 툴팁 한 줄. 옛 설명: 동작 다름 — TC4는 1개씩 쌓이고 UNCOMMON이며 툴팁 "It seems to be watching you."가 있다. 우리는 64개까지 쌓이고 툴팁이 없다(`registry/ModItems.java:292`, 일반 `Item`). — 크기 작음 — 문서 기록 없음.

~~**Crimson Rites** (메타 1)~~ — 고침(2026-12-14): UNCOMMON. 옛 설명: 동작 다름 — TC4 희귀도는 기본 UNCOMMON이다(`ItemEldritchObject.java:51`). 우리는 RARE이다(`registry/ModItems.java:195-197`). 우클릭으로 CRIMSON을 여는 것과 툴팁 두 줄은 같다. — 크기 작음 — 문서 기록 없음.

~~**Eldritch Obelisk Placer** (메타 4, 크리에이티브 전용, 오벨리스크 6칸 세움)~~ — 고침(2026-12-15): `obelisk_placer` 아이템(UNCOMMON, `ob_placer` 그림, 크리에이티브 목록). 윗면에 쓰면 위 6칸이 비었을 때 제단과 오벨리스크를 세운다(`item/ObeliskPlacerItem.java`). 옛 설명: 없음 — 우리 ModItems에 없다. — 크기 작음 — 문서 기록 없음.

#### 자원 그 밖

~~**Primal Charm** (`ItemResource` 메타 15)~~ — 고침(2026-12-14): 일반 희귀도, 200 중 25로 문구 다섯 중 하나. 옛 설명: 동작 다름 — TC4 희귀도는 일반이고, 툴팁에 25/200 확률로 금색 수수께끼 문구 `tc.primalcharm.0~4`가 뜬다(`ItemResource.java:239-245`). 우리는 UNCOMMON이고 문구가 없다(`registry/ModItems.java:122`, `item/PrimalCharmItem.java`). 상 구슬과 FOCUSPRIMAL 단서는 같다. — 크기 작음 — 문서 기록 없음.

~~**Knowledge Fragment** (`ItemResource` 메타 9)~~ — 고침(2026-12-14): 도움말 줄을 걷어냈다. 옛 설명: 동작 다름 — TC4는 툴팁이 없다. 우리는 금색 도움말 줄을 붙인다(`item/KnowledgeFragmentItem.java` `appendHoverText`). 원시마다 1~2점을 주는 것은 같다. — 크기 작음 — 문서 기록 없음.

~~**Common/Uncommon/Rare Treasure** (`ItemLootBag`)~~ — 고침(2026-12-14): 우리 말로 쓴 툴팁 줄은 전부터 있었다(`item.thaumicrekindled.loot_bag.use`). 옛 설명: 동작 다름 — TC4 툴팁 `tc.lootbag`이 우리에게 없다. 내용 표, 8~12개, 2.5%×희귀도 장비, 소리는 같다(`common/config/Config.java:526-581` 대 `item/LootBagItem.java`). — 크기 작음 — 문서 기록 없음.

~~**Bucket of Liquid Death / Bucket of Purifying Fluid**~~ — 고침(2026-12-14): 둘 다 일반. 옛 설명: 동작 다름 — TC4 희귀도는 일반이다. 우리는 둘 다 RARE이다(`registry/ModItems.java:229,322`). — 크기 작음 — 문서 기록 없음.

~~**Glass Phial / Ethereal Essence / Crystallized Essence**~~ — 고침(2026-12-15): 이름은 그대로, 툴팁은 `상 x 8`/`상 x2`/`상 x1`, 상이 없으면 0.5초마다 색이 돌고, 결정 정수는 상이 없으면 무작위 상을 받는다. Phial은 단지와 Alembic에만 쓴다. 옛 설명: 동작 다름 — TC4는 이름이 그대로이고, 툴팁에 "상 x 8 / x2 / x1"을 보인다. 상이 없으면 색이 0.5초마다 돈다. 결정 정수는 상이 없으면 무작위 상을 받는다(`ItemEssence`·`ItemWispEssence`·`ItemCrystalEssence`). 우리는 이름에 상을 넣고("… of X") 툴팁을 "holding" 문장으로 바꿨다(`item/PhialItem.java`, `item/WispyEssenceItem.java`, `item/CrystallizedEssenceItem.java`). Phial은 TC4에서 Alembic과 보통·공허 단지에만 쓰이고, 우리는 모든 `EssentiaHolder`에 쓰인다. — 크기 작음 — 문서 기록 없음.

~~**Sinister Lodestone** (`ItemCompassStone`)~~ — 고침(2026-12-14): 클라이언트가 최근 10초 안에 들은 Sinister 노드를 가리킨다. 노드는 50틱마다 제 위치를 알린다(`aura/node/NodeBehaviour.java`), 시야 0.66·256칸. 차원문 쪽 연결은 걷어냈고 연구 글도 고쳤다. 옛 설명: 동작 다름 — TC4는 클라이언트가 최근 10초 안에 본 **Sinister(DARK) 노드**를 가리키고, 그 노드는 50틱마다 제 위치를 알린다(`common/tiles/TileNode.java:126`, `ItemCompassStone.java:21-44`, 시야 0.66·256칸). 우리는 **엘드리치 차원문**을 가리킨다(`item/SinisterStoneItem.java`, `block/eldritch/EldritchPortalBlockEntity.java:26`). — 크기 중간 — 문서 기록 없음.

~~**Mana Bean** (`ItemManaBean`)~~ — 고침(2026-12-14): 아이템 추가. 음식 1·포만 0.5, 늘 먹을 수 있음, 10틱. 먹으면 무작위 효과(즉시 효과는 세기 2, 아니면 160~239틱)와 1/4로 그 상 1점. 상 하나를 품고(색도 그 상, 없으면 0.5초마다 돈다), 상이 없으면 가방에서 무작위 상을 받는다. 마법 바이옴 원목 아랫면에 쓰면 Mana Pod를 단다. Pech 드롭·값 1·세 거래 목록에도 들어감. 옛 설명: 없음 — Mana Pod 블록과 함께 없다. — 크기 중간 — 문서 기록 있음(1551줄, Pech 거래).

**Tin/Silver/Lead Nugget·Native Cluster, Iron Nugget** (`ItemNugget` 0·2~4·18~20) — 1.21 적응 — TC4는 광석 사전에 그 금속이 있을 때만 보이고, Iron Nugget(메타 0)도 따로 있다. 우리는 Iron Nugget을 바닐라 것으로 쓰고, 주석·은·납은 바닐라에 없어 넣지 않았다. — 크기 작음 — 문서 기록 있음(722·1137줄).

~~**Nitor** (`ItemResource` 메타 1)~~ — 고침(2026-12-15): 아이템 모델은 TC4 `items/nitor.png` 그대로 한 겹이다. 블록 아이템인 것은 1.21 적응으로 남는다. 옛 설명: 1.21 적응 / 그림 다름 — TC4는 아이템이고, 쓰면 `blockAiry` 1을 놓는다. 우리는 블록 아이템이다(`block/NitorBlock`). 아이템 모델이 `layer1 block/nitor_core`를 쓰는데, 이 그림은 `withoutFour`에 있어 빠진 그림으로 보인다(`datagen/ModBlockStateProvider.java:92-95`, `client/legacy/LegacyAssets.java:783`). — 크기 작음 — 문서 기록 있음(`withoutFour` 일괄 기록).

~~**Spawn Egg** (`ItemSpawnerEgg`)~~ — 고침(2026-12-15): 색을 TC4 `addMapping` 값으로 맞추고, 없던 알(Eldritch Warden, Eldritch Golem, Cultist Leader, Cultist Portal, Taintacle Tiny/Giant)을 넣었다. 몹마다 알을 나눈 것은 1.21 적응이다. 옛 설명: 1.21 적응 — 몹마다 알을 나눈 것은 적응이다. 다만 색이 TC4 `addMapping`과 다르다. 예: Firebat 두 번째 색은 TC4 0xC00000, 우리 0xF00000. 오염 몹·Thaumic Slime의 첫 색은 TC4 0xFFC0FF, 우리 0xA206A2. Mind Spider는 TC4 0xAAAAAA/0x404040, 우리 0x4C3E30/0x444444. Eldritch Guardian은 TC4 0x222222/0x404040, 우리 0x808080/0x000000. Cultist는 TC4 첫 색 0xFF5555, 우리 0x900608. 또 엔티티는 있는데 알이 없는 것이 있다: Eldritch Warden, Eldritch Golem, Cultist Leader, Cultist Portal, Taintacle Tiny/Giant(`registry/ModItems.java:131-185`, `registry/ModEntities.java`). — 크기 작음 — 문서 기록 없음.

#### 도구

~~**Thaumium 도구 다섯** (`toolMatThaumium`)~~ — 고침(2026-12-14): 내구 400, 피해 2.0, UNCOMMON, 괭이 마법부여도 5. 옛 설명: 동작 다름 — TC4는 내구 400, 피해 보너스 2.0, 희귀도 UNCOMMON이고, 괭이 마법부여도는 5이다(`api/ThaumcraftApi.java:34`, `ItemThaumiumHoe.java:33`). 우리는 내구 500, 피해 2.5이고(`item/ModTiers.java:11-13`), 희귀도가 없으며 괭이도 22를 쓴다. 주석은 "original's numbers"라고 적혀 있다. — 크기 중간 — 문서 기록 없음.

~~**Elemental 도구 다섯** (`toolMatElemental`)~~ — 고침(2026-12-14): 채굴 속도 10.0(괭이 5는 전부터 같았다). 옛 설명: 동작 다름 — TC4 채굴 속도는 10.0이고 괭이 마법부여도는 5이다(`ThaumcraftApi.java:36`, `ItemElementalHoe.java:39`). 우리는 속도 9.0이고 괭이도 18이다(`item/ModTiers.java:19-21`). 고유 동작은 문서대로 옮겨져 있다. — 크기 작음 — 문서 기록 없음.

~~**Void 도구 다섯** (`ItemVoid*`)~~ — 고침(2026-12-14): Primal Charm으로 고치고 UNCOMMON, 괭이 마법부여도 5. 검 툴팁은 전부터 있었다. 옛 설명: 동작 다름 — TC4 수리 재료는 `itemResource` 15, 곧 **Primal Charm**이다(Void 갑옷은 16이 Void Ingot; `ItemVoidSword.java:49`). TC4 희귀도는 UNCOMMON이고, 검 툴팁 `enchantment.special.sapless`가 있으며 괭이 마법부여도는 5이다. 우리는 Void Ingot으로 고치고(`item/ModTiers.java` VOID), 희귀도·툴팁이 없으며 바닐라 클래스이다. 자가 수리·약화·뒤틀림 1은 같다. — 크기 작음 — 문서 기록 없음.

~~**Crimson Blade** (`ItemCrimsonSword`)~~ — 고침(2026-12-14): RARE, Primal Charm으로 고친다. 옛 설명: 동작 다름 — TC4 희귀도는 RARE이고 수리 재료는 Primal Charm이다(`ItemCrimsonSword.java:46-51`). 우리는 EPIC이고(`registry/ModItems.java:191-194`) Void Ingot으로 고친다(`item/ModTiers.java` CRIMSON). — 크기 작음 — 문서 기록 없음.

~~**Primal Crusher** (`ItemPrimalCrusher`)~~ — 고침(2026-12-14): Primal Charm으로 고친다. 옛 설명: 동작 다름 — TC4 수리 재료는 Primal Charm이다(`ItemPrimalCrusher.java:115`). 우리는 Void Ingot이다(`item/ModTiers.java` PRIMAL). EPIC, 뒤틀림 2, 자가 수리, 3×3은 같다. — 크기 작음 — 문서 기록 없음.

#### 갑옷·장신구

~~**Cultist Leader 갑옷 셋**(우리 이름 crimson_praetor, `ItemCultistLeaderArmor`)~~ — 고침(2026-12-14): 3/7/6/3, 마법부여도 25, 내구 계수 40. 옛 설명: 동작 다름 — TC4 재질은 `armorMatThaumiumFortress`로, 내구 계수 40, 3/7/6/3, 마법부여도 25이다(`ConfigItems.java` ItemHelmetCultistLeaderPlate, `ThaumcraftApi.java:39`). 우리는 3/8/6/3, 마법부여도 20, 내구 계수 45이다(`registry/ModArmorMaterials.java:71-73`, PRAETOR_LASTS). — 크기 중간 — 문서 기록 없음.

~~**Void Robe 셋** (`ItemVoidRobeArmor`)~~ — 고침(2026-12-14): EPIC. 옛 설명: 동작 다름 — TC4 희귀도는 EPIC이다(`ItemVoidRobeArmor.java:66-67`). 우리 `RobeItem`은 모든 로브를 UNCOMMON으로 묶는다(`item/RobeItem.java:23`). 할인 5%, 뒤틀림 2, 자가 수리, 마법 피해 /35, 투구의 꿰뚫어 보기는 같다. — 크기 작음 — 문서 기록 없음.

~~**Apprentice's Ring 여섯** (`ItemBaubleBlanks` 3~8) — TC5 대체물 — TC4는 그 원시에 1% 할인이고 희귀도는 일반이다(`ItemBaubleBlanks.java` `getVisDiscount` = 1, 툴팁 "…: 1%"). 우리는 5%이고 UNCOMMON이다(`item/bauble/ApprenticeRingItem.java:13`, `registry/ModItems.java` `registerApprenticeRings`). — 크기 중간 — 문서 기록 있음(986줄에 "5% 할인"이 TC5 값으로 적혀 있음).~~ 고침(2026-12-14).

~~**Runic Shielding(룬 보호막 전체)** (`EventHandlerRunic`)~~ — 고침(2026-12-15): 흡수 체력 대신 제 충전값을 두고 `network/RunicCharge`로 보낸다. 핫바 위 HUD 막대(`client/RunicShieldBar.java`, particles.png 칸 그대로). 익사·시듦·공허·굶주림은 막지 않고, 0이 되면 Kinetic·Healing·Emergency가 터지며 깨진 뒤 80틱 기다린다. 몹(Warded 챔피언·엘드리치)은 그대로 흡수 체력이다. 옛 설명: 동작 다름 — TC4는 제 충전 수치(`runicCharge`)를 따로 두고 HUD 막대로 보인다(`PacketRunicCharge`, `EventHandlerRunic.java:208-266`). 우리는 바닐라 흡수 체력(노란 하트)으로 구현했다(`item/bauble/RunicShield.java:99`). 값, 쿨다운 400/400/1200틱, 공기·흙 각 0.5는 같다. — 크기 중간 — 문서 기록 있음(987·995줄).

~~**Boots of the Traveller** (`ItemBootsTraveller`)~~ — 고침(2026-12-15): 앞으로 걷고 웅크리지 않을 때만 일시 STEP_HEIGHT +0.4(`thaumicrekindled:traveller_stride`), 웅크리거나 벗으면 뺀다. 공중 조작은 하네스로 떠 있으면 0.03, 아니면 0.05. 옛 설명: 동작 다름 — TC4는 앞으로 걷고 웅크리지 않을 때만 발걸음을 1.0으로 올린다. 공중 조작은 하네스로 떠 있으면 0.03, 아니면 0.05이다(`ItemBootsTraveller.java:50-71`). 우리는 신고 있으면 늘 +0.4(곧 1.0)이고 공중은 늘 0.05이다(`item/TravellerBootsItem.java:16`, `item/TravellerBootsEvents.java`). — 크기 작음 — 문서 기록 없음.

#### 없는 체계

~~**Golem 아이템 전부**~~ — 고침(2026-12-15): 다섯 갈래를 모두 넣었다. 메타는 아이템 여럿과 Data Component(`golem_build`·`golem_markers`·`golem_link`)로 나눴다. 옛 설명: 없음 — Golem Placer, Golem Core, Golem Upgrade, Golemancer's Bell, Golem Decoration이 없다(`itemGolemPlacer`·`itemGolemCore`·`itemGolemUpgrade`·`itemGolemBell`·`itemGolemDecoration`, `ConfigItems.java`). 우리에게는 하나도 없다(TC5 골렘은 지웠음). — 크기 큼 — 문서 기록 있음(1422줄 "2단계에서 새로 짓는다").

**Traveling Trunk** (`ItemTrunkSpawner`, `ItemTrunkSpawnerRenderer`) — 고침(2026-12-15): 아이템·엔티티·화면을 넣었다(레시피·연구는 10C). 옛 설명: 없음 — 아이템과 엔티티가 모두 없다. 업그레이드(ItemGolemUpgrade)와 Golemancy 연구에 기대므로 Golemancy 묶음으로 미뤘다(2026-12-14). — 크기 중간 — 문서 기록 없음(골렘학 "나머지"에 묶였을 수 있으나 이름은 없음).

#### 우리만 있는 것

**Raw Cinnabar** — 1.21 적응 — TC4에 없다(`registry/ModItems.java` RAW_CINNABAR). — 크기 작음 — 문서 기록 있음(1432줄).

그 밖에 ModItems에 TC5에서만 오는 아이템은 남아 있지 않다. TC5 흔적은 위의 값들(지팡이 할인, 막대 용량, Apprentice 5%, Excavation 추가 값)에만 남아 있다. (이 값들은 2026-12-14에 모두 TC4대로 고쳤다.)

### 참고 (확인 못 함)

- ~~`ItemJarFilled`·`ItemJarNode`(단지 아이템)는 블록 감사 범위로 보고 깊이 대조하지 않았다.~~ 대조하고 고침(2026-12-15): 쌓이지 않음, 툴팁, 손에서 내용물·라벨 그리기, 노드 ID 보존.
- ~~Eldritch Eye·Primordial Pearl 그림의 `.mcmeta` 애니메이션을 가져오는지는 확인 못 함.~~ 확인(2026-12-16): TC4에서 움직이는 것은 Runed Tablet(`eldritch_object_2`)과 Primordial Pearl(`eldritch_object_3`)이고, Eldritch Eye는 멈춘 그림이다. `LegacyAssetImporter`는 그림마다 `.mcmeta`를 함께 복사하므로 그대로 움직인다.
- ~~포커스별 피해·사거리 수치는 우리 코드 주석상 원본 값이다. 하나씩 TC4 엔티티와 맞춰 보지는 않았다(확인 못 함).~~ 대조(2026-12-16): 열 가지 포커스와 그 엔티티의 피해·사거리·속도·지속·비용·재사용 대기·강화를 맞춰 봤다. 대부분 같고, 다른 것은 아래처럼 고쳤다.
  - Portable Hole: TC4는 구멍 길이를 "두께 + 1"로 넘겨서 벽의 마지막 층까지 3×3으로 뚫는다. 우리는 마지막 층이 가운데 한 칸만 뚫렸다. 고침. 두께를 셀 때 타일 엔티티가 있는 블록과 바꿀 수 있는 블록(물·풀)도 TC4처럼 세고 값을 받는다. 구멍은 그 블록에서 멈춘다. 뚫을 수 없는 벽에도 기본 값은 낸다(TC4 `merge`).
  - Portable Hole·Warding: TC4는 완드의 기본 광선이 액체에 맞는다. 우리도 이 둘만 액체를 겨눈다(`Focus.wet`). Equal Trade는 TC4도 자체 광선이라 액체를 무시한다. 사거리는 1.7.10 서버 기본값 5.0으로 같다.
  - Pech: 터지는 범위는 블라스트 자신의 상자(0.25)를 2씩 키운 것이다. 전에는 한 점에서 2였다. 고침.
  - Primal 추적: TC4는 반폭 16인 상자 안에서 가장 가까운 것을 쫓는다. 전에는 반지름 16인 구 안에서만 찾았다. 고침.
  - Shock의 전기 땅: 경도 100, 폭발 저항 50이다. 전에는 부술 수 없고 저항이 999였다. 고침.
  - Excavation: 빨리 파이는 재질은 TC4의 rock·grass·ground·sand다. 진흙과 눈은 빼야 해서 뺐다.
  - 그대로 둔 것: 악마 박쥐 체력 15(아래 "버그가 아닌 것"). Excavation의 섬세한 손길과 Dowsing 값을 TC4가 한 static 칸에 함께 담아 먼저 계산된 쪽 값을 둘이 같이 쓰는 버그는 옮기지 않았다. Fire·Shock 구슬을 쳐서 되돌리는 TC4 코드는 구슬이 `canBeCollidedWith`를 열지 않아 거의 닿지 않으므로 넣지 않았다.

## 4. 엔티티 대조 (TC4 1.7.10-4.2.3.5 ↔ Thaumic Rekindled)

**한 줄 요약**: 70가지를 대조했다. 같은 것은 13가지, 차이가 있는 것은 57가지다. 상태별로는 동작 다름 31, 그림 다름 10, 없음 5, TC5 대체물 5, TC4에 없음(우리만 있음) 2, 1.21 적응 4이다. Golemancy는 한 항목으로 묶었다.

**같은 것**: Aspect Orb, Eldritch Orb, Watcher(TC4는 클래스만 있고 등록하지 않음, 우리도 없음), 뒤틀림 소환(Eldritch Guardian·Mind Spider), Outer Lands·Eerie 몬스터 목록, Crusted Opening의 Eldritch Crab 생성, Eldritch Altar의 교단·수호자 생성, 일반 좀비의 Zombie Brain 드롭, 주민의 Gold Coin 드롭, Firebat 네더 스폰(10·1~2), Wisp 스폰 목록(네더 5·Magical Forest 10·Eerie 3), Furious Zombie 스폰(Eerie 8), Pech 스폰 규칙. (Firebat·Pech·Angry Zombie의 능력치·AI·그림, Pech 거래 값 계산, Taintacle과 오염 짐승의 모형·가죽·능력치도 TC4와 같다. 이것들은 아래에 다른 점만 따로 적었다.)

**우리만 있는 것(ModEntities 훑음)**: 등록된 엔티티는 모두 TC4 짝이 있다. `fire_orb`는 Explosive Fireball, `cultist_portal`은 Crimson Portal이다(2026-12-14에 `greater_cultist_portal`에서 바꿈). TC5 잔재는 등록되지 않은 `entity/cult/CultistPortal.java`(Lesser Portal), `Wisp.fromFlux`, `OwnedDeaths`, 그리고 Crab·Husk에 붙은 `EldritchMob`이다. 아래 해당 항목에 적었다.

### 차이 목록

#### A. 오염 갈래

~~**Tainted Crawler**(EntityTaintSpider)~~ — 고침(2026-12-14): 바닐라 거미를 이어받음(벽 타기·뛰어들기), 체력 5·공격 2·경험치 2, 12칸 안 플레이어를 노림, 피치 0.7, 1/6로 점액·덩굴손. 섬유 깔기·독 물기·Flux에서 나오기 없앰. 그림은 거미 모형 ×0.4(세로 ×1.25)와 눈 층. 옛 설명: 상태 TC5 대체물 — TC4는 바닐라 거미(`EntitySpider`)를 이어받는다: 거미 AI(벽 타기, 2~6칸에서 뛰어들기, 밝으면 덜 공격적), 거미 소리 피치 0.7, 체력 5, 경험치 2, 1/6로 점액·덩굴손(EntityTaintSpider.java:14-56). 우리 것은 TC5 `EntityTaintCrawler`를 옮긴 것이라 체력 8·속도 0.275·경험치 3, 좀벌레 소리, 지나간 칸에 섬유를 깔고, 물 때 오염 독을 걸며, 1/8로 떨군다(TaintCrawler.java:37-45, 81-121, 130-147). TC4에 없는 동작이 셋이고 거미 동작은 없다.
  그림: TC4는 거미 모형 ×0.4(세로 ×1.25)에 `taint_spider.png`와 눈 층 `taint_spider_eyes.png`(RenderTaintSpider.java:18-60). 우리는 좀벌레 모형 ×0.7에 거미 가죽을 입힌다(TaintCrawlerRenderer, LegacyAssets.java:515). UV가 안 맞고 눈 층은 가져오지도 않는다. 출처도 다르다: TC4는 Taint Spore가 터질 때와 Infested 챔피언에서만 나오지만, 우리는 오염 독으로 죽은 동물·절지동물에서 나온다(아래 변환 항목) — 크기 큼 — 문서 기록 없음(11C는 TC5 클래스를 옮겼다고만 적었다)

~~**Taint Swarm**(EntityTaintSwarm)~~ — 고침(2026-12-14): 쫓는 거리 12, 떠도는 높이 상한 +8, 평소 소리 없앰. 출처(Spore Swarmer)는 묶음 4에 남음. 옛 설명: 상태 동작 다름 — 우리 게임에는 자연히 생기는 곳이 없다. TC4는 Taint Spore Swarmer가 500틱마다 하나씩 낸다(EntityTaintSporeSwarmer.java:52-90). 우리는 TC5 간헐천을 지우면서 출처가 사라져 알로만 나온다.
  값 차이: 쫓기 시작하는 거리 TC4 12, 우리 8(EntityTaintSwarm.java:223 / TaintSwarm.java:38). 떠도는 높이 상한 TC4 지면 +8, 우리 +2(EntityTaintSwarm.java:122 / TaintSwarm.java:131). TC4는 평소 소리가 없는데(`getLivingSound` ""), 우리는 `swarm`을 낸다(EntityTaintSwarm.java:58 / TaintSwarm.java:212). `damBonus`를 저장하지 않는다. 그 밖(체력 30, 공격 2, 나약함 100틱, 10~14틱 간격, 2×2, 떨굼 1/2 점액, 그림 없음·FXSwarm)은 같다 — 크기 중간 — 문서 기록 없음

~~**Taint Spore**(EntityTaintSpore)~~ — 고침(2026-12-14): 엔티티 추가. 크기 2에서 1200틱마다 커짐(최대 10), 성숙 줄기 위에서만 버팀, 아래로만 움직임, 땅 밖에서 굶음, 닿거나 줄기를 잃으면 크기/3+rand(크기/2+1)마리 Tainted Crawler로 터짐. TC4 `ModelTaintSpore`와 `taint_spore.png`로 그린다. 옛 설명: 상태 없음 — 우리에게 엔티티가 없다. TC4에서는 오염 바이옴의 성장 섬유(메타 3)가 1/10로 줄기(메타 4)가 되면서 그 위에 생긴다(BlockTaintFibres.java:157-170). 1200틱마다 커지고(최대 10), 플레이어가 닿거나 줄기가 사라지면 크기/3+rand(크기/2+1)마리의 Tainted Crawler로 터진다. 오염 바이옴 밖에서는 굶는다(EntityTaintSpore.java:107-176). 모형은 `ModelTaintSpore`, 그림은 `taint_spore.png`. 우리 `TaintFibreBlock.GROWTH`에는 포자 줄기 단계가 없다 — 크기 중간 — 문서 기록 없음

~~**Taint Spore Swarmer**(EntityTaintSporeSwarmer)~~ — 고침(2026-12-14): 엔티티 추가. 체력 75, 1×1, 16칸 안에 플레이어가 있으면 500틱마다와 죽을 때 Taint Swarm을 냄, 떨굼 두 번. Crusted Taint에서 생기고 TC4 `ModelTaintSporeSwarmer`로 그린다. 옛 설명: 상태 없음 — 우리에게 엔티티가 없다. TC4에서는 오염 바이옴의 Taint Crust(메타 0)가 1/200로, 둘레 16칸 안에 다른 것이 없으면 이것으로 바뀐다(BlockTaint.java:163-177). 체력 75, 1×1, 16칸 안에 플레이어가 있으면 500틱마다, 그리고 죽을 때 Taint Swarm을 낸다. 점액·덩굴손 둘을 떨군다(EntityTaintSporeSwarmer.java:35-160). 모형은 `ModelTaintSporeSwarmer`. 이것이 없어서 Taint Swarm에 출처가 없다 — 크기 중간 — 문서 기록 없음

~~**Taintacle**(EntityTaintacle)~~ — 고침(2026-12-14): TC4대로 다시 씀: 오염되지 않은 산 것 모두를 노림, 덩굴손 조건과 40~60틱 쿨, 16칸 밖에서 맞으면 덩굴손, Outer Lands 바이옴 칠, 바이옴 기준 시듦, 생성 조건(어둠·24×8 밀집·섬유/흙), 0.66×3, `tentacle` 피해원. 옛 설명: 상태 동작 다름 — 노리는 것: TC4는 오염되지 않은 산 것 모두(높이×6 안에서 가장 가까운 것, 동물·주민·몹 포함)를 노린다(EntityTaintacle.java:72-96). 우리는 플레이어만 노린다(Taintacle.java:67-68).
  덩굴손: TC4는 대상이 키(3칸)보다 멀고 땅에 있으면 공격 쿨마다 올리고(40~60틱), 16칸 밖에서 맞아도 올린다(EntityTaintacle.java:152-164, 240-249). 우리는 4~16칸에서 40틱마다, 시선이 닿을 때만 올리고, 멀리서 맞을 때는 올리지 않는다(Taintacle.java:114-117). Outer Lands에서 섬유를 깔 때 TC4는 바이옴도 오염으로 칠하는데 우리는 칠하지 않는다.
  시듦·생성: TC4는 오염 바이옴 밖에서 시든다(:116-121). 우리는 발밑이 오염 블록이 아니면 시든다(:110). TC4 생성은 어두워야 하고, 24×8 안에 다른 촉수가 없어야 하며, 섬유(메타 0)나 오염 흙 위여야 한다(:34-51). 우리는 밝기·밀집을 보지 않는다(:71-79). 크기 TC4 0.66×3, 우리 0.8×3(ModEntities.java). 피해원은 TC4 `tentacle`, 우리는 일반 몹 공격이다 — 크기 중간 — 문서 기록 없음

~~**Taint Tendril**(EntityTaintacleSmall)~~ — 고침(2026-12-14): 체력 8, 노리는 대상은 Taintacle과 같음. 옛 설명: 상태 동작 다름 — 체력 TC4 8, 우리 5(EntityTaintacleSmall.java:21 / TaintacleTiny.java:175). 노리는 대상이 플레이어뿐인 점은 Taintacle과 같다. 수명 200틱, 떨굼 없음, 0.22×1, 6마디 모형은 같다 — 크기 작음 — 문서 기록 없음

~~**Giant Taintacle**(EntityTaintacleGiant)~~ — 고침(2026-12-14): 체력 125, 진주 하나. 옛 설명: 상태 동작 다름 — 체력 TC4 125, 우리 175(EntityTaintacleGiant.java:31 / TaintacleGiant.java:43). 떨굼: TC4는 48칸 안에 다른 거대 촉수가 없으면 Primordial Pearl 하나(`entityDropSpecialItem`). 우리는 `dropPearls`로 1~2개(TaintacleGiant.java:116, ThaumcraftBoss.java:297-299). 노리는 대상은 위 Taintacle과 같은 차이다.
  같은 것: 분노, 30틱마다 회복, 35 상한, 물속 숨쉬기, 1.1×6, ×1.33 그림, 자물쇠 방에서 나는 방식 — 크기 작음 — 문서 기록 없음

~~**Tainted Chicken**(EntityTaintChicken)~~ — 고침(2026-12-14): 오염 독 물기 없앰, 사라지지 않음. 옛 설명: 상태 동작 다름 — 우리 `TaintedBeast`는 물 때 오염 독을 건다(TaintedBeast.java:69-73). TC4 오염 짐승에는 이런 게 없다(`attackEntityAsMob` 재정의 없음). TC4는 사라지지 않는데(`canDespawn` false, :56), 우리는 멀어지면 사라진다. 값·뛰어들기·느린 낙하·떨굼(1/4 점액, 아니면 덩굴손)·그림은 같다 — 크기 작음 — 문서 기록 없음

~~**Tainted Cow**(EntityTaintCow)~~ — 고침(2026-12-14): 오염 독 물기 없앰. 옛 설명: 상태 동작 다름 — 물 때 오염 독을 건다(TaintedBeast.java:69). TC4에는 없다. 사라짐(둘 다 사라짐)·값·소리·떨굼(반반)·그림은 같다 — 크기 작음 — 문서 기록 없음

~~**Tainted Pig**(EntityTaintPig)~~ — 고침(2026-12-14): 오염 독 물기 없앰, 사라지지 않음. 옛 설명: 상태 동작 다름 — 물 때 오염 독(TaintedBeast.java:69). TC4는 사라지지 않는데(EntityTaintPig.java:57) 우리는 사라진다. 값·방어 2·떨굼(1/3)·그림은 같다 — 크기 작음 — 문서 기록 없음

~~**Tainted Sheep**(EntityTaintSheep)~~ — 고침(2026-12-14): 털이 다시 자라지 않음, 뜯은 자리 바이옴 칠, 털을 물들이지 않음, 독 없앰, 사라지지 않음. 고침(2026-12-15): 풀 뜯기가 2, 싸움과 노리기가 3으로 TC4 순서다. 옛 설명: 상태 동작 다름 — 풀을 뜯으면 우리는 털이 다시 자란다(TaintedSheep.java:127-128, 235). TC4 `AIConvertGrass`는 `eatGrassBonus`를 부르는데 EntityMob에서는 빈 메서드라 털이 자라지 않는다. TC4는 뜯은 자리의 바이옴을 오염으로 칠하는데(AIConvertGrass.java `Utils.setBiomeAt`) 우리는 칠하지 않는다. 그래서 오염 땅 밖의 섬유는 시든다.
  그 밖: 물 때 오염 독. 사라지지 않음(TC4 :59) / 우리는 사라짐. 털 그림에 우리는 보라를 한 번 더 곱한다(TaintedAnimalRenderers.java:189). TC4는 `sheep_fur.png`를 물들이지 않는다(RenderTaintSheep.java:24-29). 노리기 우선순위는 TC4 3, 우리 2 — 크기 작음 — 문서 기록 없음(11D는 "털이 다시 자란다", "원본처럼 보라로 물들인다"고 적었다)

~~**Tainted Creeper**(EntityTaintCreeper)~~ — 고침(2026-12-14): 뽑힌 칸 바이옴 칠, 사라지지 않음. 옛 설명: 상태 동작 다름 — 터질 때 TC4는 뽑힌 칸의 바이옴을 오염으로 칠하고, 그 칸에만 섬유를 놓는다(EntityTaintCreeper.java:160-170). 우리는 바이옴을 칠하지 않는다(TaintedCreeper.java:137-156). TC4는 사라지지 않는데(:64) 우리는 사라진다. 퓨즈 30, 힘 1.5, 블록 안 부숨, 6칸 독 100틱, 떨굼은 같다. 고양이 피하기는 1.21 적응 — 크기 작음 — 문서 기록 없음

~~**Tainted Villager**(EntityTaintVillager)~~ — 고침(2026-12-14): 떨굼 1/2로 점액·덩굴손 반반, 금화 (1+행운)/13, 독 없앰, 사라지지 않음. 옛 설명: 상태 동작 다름 — 떨굼: TC4는 1/2 확률로 점액·덩굴손을 반반, Gold Coin은 (1+행운)/13(EntityTaintVillager.java:128-139). 우리는 늘 하나(점액 1/3, 아니면 덩굴손), 금화는 (1+행운)/8(TaintedVillager.java:58-60). 물 때 오염 독. 사라지지 않음(TC4 :120) / 우리는 사라짐. 마을 체계가 없는 것은 문서에 있다 — 크기 작음 — 문서 기록 없음(떨굼·독 차이)

~~**Thaumic Slime**(EntityThaumicSlime)~~ — 고침(2026-12-14): 바닐라 `Slime` 대신 TC4 크기 체계: 체력·공격=크기, 상자 0.25√크기+0.25(클라이언트 0.6√크기), 경험치 √크기, 죽으면 √크기개, 크기 3 초과에서 침 뱉기, 플레이어가 없으면 16칸 안 동족과 합침(최대 100), 크기 3 미만일 때만 1/3로 점액, 그림은 √크기 비율. 옛 설명: 상태 TC5 대체물 — 우리 것은 바닐라 `Slime` 위에 지었다(ThaumicSlime.java:22). 그래서 크기 체계가 TC4와 다르다. TC4는 크기가 질량(최대 100)이다: 체력=크기, 공격=크기, 상자 0.25√크기+0.25, 경험치 √크기, 죽으면 √크기개로 나뉜다(EntityThaumicSlime.java:82-89, 258-272). 우리는 바닐라 크기로 셈한다: 체력 크기², 공격 크기+1, 상자 0.52×크기, 경험치 크기+2, 크기만큼 나뉜다(:115, :145).
  TC4에만 있는 것: 플레이어가 없으면 16칸 안의 슬라임에 다가가 합쳐진다(:161-200). 우리에게는 없다.
  침 뱉기는 TC4 크기 3 초과, 우리 2 초과(:186 / :101). 떨굼: TC4는 크기 3 미만일 때만 1/3로 점액 하나(:298-305). 우리는 크기 1 초과일 때 0~2개+행운(:160-169). 그림은 바닐라 `SlimeRenderer`라 TC4 `scaleSlime`(√크기)과 크기가 다르게 보인다. 오염 독 변환은 1+min(체력/10,6)으로 같은 숫자를 쓰지만 우리 쪽은 훨씬 큰 슬라임이 된다 — 크기 큼 — 문서 기록 없음(11D는 TC5식 동작을 원본처럼 적었다)

~~**오염 독 사망 변환**(EventHandlerEntity.livingTick, 엔티티 출처)~~ — 고침(2026-12-14): 여섯 종 말고는 골렘도 모두 Thaumic Slime이 되고 Crawler로 터지지 않음. 몸은 떨굼이 나온 뒤 사라지고 경험치는 없다. 플레이어는 슬라임을 남기고 보통처럼 죽는다(1.21에서 `setDead`는 쓸 수 없음). 옛 설명: 상태 TC5 대체물 — TC4는 크리퍼·양·소·돼지·닭·주민 말고는 모두 Thaumic Slime이 된다(EventHandlerEntity.java:541-565). 우리는 그 밖의 동물과 절지동물이 √(체력+2)마리의 Tainted Crawler로 터진다(TaintConversion.java:37-46, TC5 동작). 골렘(AbstractGolem)은 TC4와 달리 제외한다(:31). 우리 플레이어는 슬라임을 남기고 보통처럼 죽는다(TC4는 `setDead`) — 크기 중간 — 문서 기록 없음(11D가 TC5 동작을 적어 둠)

~~**Tainted Crust**(EntityFallingTaint)~~ — 고침(2026-12-15): 떠날 때와 닿을 때 `taintLandFX`(검보라 점액 조각 10개)를 보낸다. 600틱 수명은 바닐라 `FallingBlockEntity`도 600틱이고 `dropItem`이 꺼져 있어 TC4처럼 그냥 사라진다. 옛 설명: 상태 1.21 적응 — (2026-12-14: 깊이 4 이상 Flux Goo에서 멈춤과 통나무 곁에서 버티기는 고침, 이웃 조건 없이 떨어짐. 착지 입자·600틱 수명은 남음) 우리는 바닐라 `FallingBlockEntity`로 떨어뜨린다(TaintGroundBlock.java:114-123). TC4 전용 엔티티와 다른 점: 깊이 4 이상인 Flux Goo 위에서 멈추는 처리, 착지 `taintLandFX` 입자, 600틱 수명(EntityFallingTaint.java:77-118). 착지 `gore` 소리는 같다 — 크기 작음 — 문서 기록 없음

~~**Bottled Taint**(EntityBottleTaint)~~ — 고침(2026-12-14): ±5 폭, 칠한 칸에 Taint Fibres. 고침(2026-12-15): 깨질 때 `taintsplosionFX`(점액 조각 100개)를 낸다. 옛 설명: 상태 동작 다름 — 깨질 때 TC4는 칠한 칸에 Taint Fibres(메타 0)를 놓는다(EntityBottleTaint.java:63-72). 우리는 Flux Goo를 놓고(TC5식), 퍼지는 폭도 ±5가 아니라 ±4다(ThrownTaintBottle.java:68-90). 효과도 TC4 `taintsplosionFX`·`bottleTaintBreak`가 아니라 아이템 조각이다. 독 5칸 100틱, 중력 0.05, 속도 0.5·−20°, 바이옴 칠, 그림(던진 아이템)은 같다 — 크기 작음 — 문서 기록 없음

#### B. 엘드리치·교단

~~**Eldritch Guardian**(EntityEldritchGuardian)~~ — 고침(2026-12-14): Eldritch Eye는 `dropRareDrop`, 대상 위치+속도 조준, Outer Lands에서 불투명. 고침(2026-12-15): 비명은 TC4 `FXSonic`처럼 눈앞에 `hemis` 반구를 `ripple` 그림으로 그린다. Eldritch Warden의 비명도 같다. 옛 설명: 상태 [동작 다름] — 귀한 드롭 Eldritch Eye: TC4는 1.7.10 `dropRareDrop`(최근 피격 시 약 5/200+약탈/200, EntityEldritchGuardian.java:185), 우리는 10분의 1(Outer Lands는 20분의 1)·최근 피격 조건 없음(entity/EldritchGuardian.java:259, TC5 값). 구체 조준이 TC4는 대상 위치+속도로 겨누는데(:284) 우리는 제 시선 방향(:222). 렌더: TC4는 Outer Lands에서 불투명(base 1.0, RenderEldritchGuardian.java:54), 우리는 어디서나 6할·거리 흐림(client/EldritchGuardianRenderer.java:28). 비명 FX는 바닐라 소닉 붐 — 크기 [작음] — 문서 기록 [있음(소닉 붐만, 13B "원본과 다른 점") / 드롭 확률·조준·투명도는 없음]

~~**Eldritch Crab**(EntityEldritchCrab)~~ — 고침(2026-12-14): `craboverlay.png` 빛 덧그림, `EldritchMob` 뗌. 속도는 TC4에서도 `applyEntityAttributes`가 투구를 알기 전에 돌아 사실상 늘 0.3이라 그대로 둠. 옛 설명: 상태 [그림 다름] — TC4 렌더러는 두 번째 패스로 `craboverlay.png`를 빛(lightmap 200)으로 덧그리는데(RenderEldritchCrab.java:17,33-50) 우리 렌더러는 `crab.png`만 그리고 덧그림을 가져오지도 않음(client/EldritchCrabRenderer.java, LegacyAssets에 craboverlay 없음). 속도: TC4는 투구가 있으면 0.275(:55), 우리는 늘 0.3(entity/EldritchCrab.java:63). 우리 게는 `EldritchMob`을 달아(:43) 수호자·보스의 한편·흡수 방패 소리 대상이 되지만 TC4 게는 IEldritchMob이 아님. 올라탄 뒤 1/5로 내리는 것은 의도대로 고침 — 크기 [작음] — 문서 기록 [있음(내리기 고침만) / 나머지 없음]

~~**Shambling Husk**(EntityInhabitedZombie)~~ — 고침(2026-12-14): `EldritchMob` 뗌. 옛 설명: 상태 [동작 다름] — 우리만 `EldritchMob`을 단다(entity/InhabitedZombie.java:33). TC4 껍데기 좀비는 IEldritchMob이 아니어서 수호자·감시자·보스와 한편이 아니고 바깥 땅 방패 처리 대상도 아님. 체력 30·공격 5·투구/흉갑/각반 확률·죽을 때 투구 쓴 게·32칸 하나 규칙은 같음 — 크기 [작음] — 문서 기록 [없음]

~~**Eldritch Warden**(EntityEldritchWarden)~~ — 고침(2026-12-14): 체력 200, 방패 132. 옛 설명: 상태 [동작 다름] — 체력 TC4 200(EntityEldritchWarden.java:104) ↔ 우리 400(entity/boss/EldritchWarden.java:67). 방패가 기본 체력×0.66이라 TC4 132 ↔ 우리 264(MAX_ABSORPTION 264, :71). 그 밖(방어 +4, 속도 0.33, 공격 10, 구체 80%·비명, 흡취 고리, 광란 무적)은 같음 — 크기 [중간] — 문서 기록 [없음(13D에 400·264가 원본 값처럼 적혀 있음)]

~~**Eldritch Construct**(EntityEldritchGolem)~~ — 고침(2026-12-14): 체력 250. 옛 설명: 상태 [동작 다름] — 체력 TC4 250(EntityEldritchGolem.java:108) ↔ 우리 400(entity/boss/EldritchGolem.java:66). 방어 +6·공격 10·속도 0.3·머리 날림·빔 충전·무른 블록 부수기는 같음 — 크기 [중간] — 문서 기록 [없음(13D에 400이 원본처럼 적힘)]

~~**보스 공통**(EntityThaumcraftBoss)~~ — 고침(2026-12-14): 진주 하나, 분노 힘·속도 모두 피해/40. 옛 설명: 상태 [동작 다름] — 드롭 Primordial Pearl: TC4는 늘 1개(EntityThaumcraftBoss.java:214), 우리는 1~2개(entity/boss/ThaumcraftBoss.java:299, Crimson Portal도 이것을 씀). 35 넘는 일격의 분노에서 힘·속도 단계: TC4 둘 다 피해/40(:238-239), 우리 힘은 피해/10(:244 `enrage(amount, 10.0F)`). 대상 바꾸기·인원수 보정은 TC4가 버그로 거의 안 돌던 것을 의도대로 고쳐 돌림 — 크기 [중간] — 문서 기록 [있음(대상 바꾸기 고침만, 13D) / 진주 1~2는 원본처럼 적힘, 분노 단계 없음]

~~**Crimson Knight**(EntityCultistKnight)~~ — 고침(2026-12-14): 체력 36. 옛 설명: 상태 [동작 다름] — 체력 TC4 36(EntityCultistKnight.java:41) ↔ 우리 30(entity/cult/CultistKnight.java:35). TC4의 EntityAIRestrictOpenDoor는 없음(1.21에 해당 목표 없음). 장비·특수 무기 확률·마법부여는 같음 — 크기 [작음] — 문서 기록 [없음(13B에 30이 원본처럼 적힘)]

~~**Crimson Cleric**(EntityCultistCleric)~~ — 고침(2026-12-14): 체력 30, 불려 나올 때 1/3로 의식을 깨고 공격자를 노림(rage 없앰). 옛 설명: 상태 [동작 다름] — 체력 TC4 30(EntityCultistCleric.java:51) ↔ 우리 24(entity/cult/CultistCleric.java:50). 의식 중 불려 나올 때 TC4는 3분의 1로 깨는 것뿐(AICultistHurtByTarget.java:48-51)인데, 우리는 `rage`를 세어 5번이면 의식을 끊고 성난 입자를 띄움(:94, :108-112, TC5식). 주문(구체 1/3·화염구 셋)·제단 집중은 같음 — 크기 [작음] — 문서 기록 [없음]

~~**교단원 공통**(EntityCultist, AICultistHurtByTarget)~~ — 고침(2026-12-14): 드롭 TC4대로(0 조각, 1 Void Seed, 2~3+약탈 금화), Crimson Rites는 `dropRareDrop`, 부르는 범위 ±32. 옛 설명: 상태 [동작 다름] — 드롭: TC4는 10 중 0이면 Knowledge Fragment, 1이면 Void Seed, 2~(3+약탈)이면 Gold Coin(EntityCultist.java:47-57), 우리는 0~1이 Void Seed(20%)이고 지식의 조각은 따로 최근 피격 2.5%+약탈 1%(entity/cult/Cultist.java:92-98). Crimson Rites: TC4는 1.7.10 귀한 드롭(최근 피격 약 2.5%+, :60), 우리는 연구 여부·소지에 따라 1/4·1/50·1/100(:101-103, TC5식). 맞을 때 부르는 범위 TC4 ±32(추적 거리, :43) ↔ 우리 ±64(:34) — 크기 [중간] — 문서 기록 [없음(13B에 TC5 값이 원본처럼 적힘)]

~~**Praetor**(EntityCultistLeader)~~ — 고침(2026-12-14): 체력 125. 옛 설명: 상태 [동작 다름] — 체력 TC4 125(EntityCultistLeader.java:73) ↔ 우리 150(entity/boss/CultistLeader.java:51). 장비·마법부여·8칸 재생·붉은 구체·귀한 주머니만은 같음. 분노 단계 차이는 보스 공통 항목 — 크기 [작음] — 문서 기록 [없음(13D에 150이 원본처럼 적힘)]

~~**Crimson Portal**(EntityCultistPortal)~~ — 고침(2026-12-14): 하나의 `entity/boss/CultistPortal`로 합치고 id를 `cultist_portal`로, Lesser Portal 클래스 지움, 진주 하나, 그림 반폭 1.3·반높이 1.5. 옛 설명: 상태 [TC5 대체물] — 동작(체력 500, 깃발 넷·상자, 48칸, 물결 13번째 Praetor, 닿으면 8)은 TC4와 같지만, 등록 id가 TC5 이름 `greater_cultist_portal`(registry/ModEntities.java:125)이고 TC5 Lesser Portal 클래스 `entity/cult/CultistPortal.java`(체력 100, 닿으면 4, 32칸 깨어남)가 미등록 부모로 남아 있음. 진주 1~2(TC4 1, EntityCultistPortal.java:288). 그림 크기: TC4 반폭 1.3·반높이 1.5(RenderCultistPortal.java:36,50) ↔ 우리 1.25·1.4(client/CultistPortalRenderer.java:35,47) — 크기 [작음] — 문서 기록 [있음(Lesser Portal을 지웠다는 기록만) / id·크기는 없음]

~~**Mind Spider**(EntityMindSpider)~~ — 고침(2026-12-14): 0.3×0.3, `taint_spider.png`와 눈 층을 0.3배로, `EldritchMob` 뗌. 옛 설명: 상태 [그림 다름] — 크기 TC4 0.3×0.3(EntityMindSpider.java:18) ↔ 우리 0.7×0.5(registry/ModEntities.java:342). 렌더: TC4는 `taint_spider.png`와 `taint_spider_eyes.png`를 0.3배로(RenderMindSpider.java:19,80,102), 우리는 바닐라 `spider.png`·바닐라 눈을 0.6배로(client/MindSpiderRenderer.java:20-21). 체력 1·공격 1·환영·1분 수명은 같음 — 크기 [작음] — 문서 기록 [없음(13B에 0.7×0.5가 적힘)]

~~**Energy Orb**(EntityGolemOrb)~~ — 고침(2026-12-14): 부딪히면 `burst`. 옛 설명: 상태 [그림 다름] — 부딪힐 때 TC4는 `proxy.burst` 터짐 FX를 그리는데(EntityGolemOrb.java:76) 우리는 소리만 내고 사라짐(entity/cult/GolemOrb.java:86-91). 추적·수명 240/160·피해 1.0/0.6·치면 튕김·렌더(particles 칸 0.75/0.875)는 같음 — 크기 [작음] — 문서 기록 [없음]

~~**챔피언 수식어**(ChampionModifier·EntityUtils.makeChampion·EventHandlerEntity)~~ — 고침(2026-12-14): 체력 +30, Mighty 3.0. 옛 설명: 상태 [동작 다름] — 챔피언 체력 TC4 +30(EntityUtils.java:34) ↔ 우리 +100(entity/Champions.java:168). Mighty: TC4 3.0 곱(공격 ×4, :41) ↔ 우리 2.0(×3, :145,:174). 굴림 식·후보 가중(Husk 2, Taintacle 1)·열세 수식어 효과·전리품 주머니·경험치 5~7은 같음(후보 목록의 1.21 몹 추가는 적응) — 크기 [중간] — 문서 기록 [없음(11A에 +100이 원본처럼 적힘)]

#### C. 그 밖의 몹과 자연 스폰


~~**Wisp**(EntityWisp)~~ — 고침(2026-12-14): ±16칸 웨이포인트 비행(쫓지 않음), Eerie 상 고르기, 불 면역 뗌. 옛 설명: 동작 다름 — 움직임이 TC5식 박쥐 비행이다. TC4는 ±16칸 웨이포인트로 2~6틱마다 0.1씩 밀고 웨이포인트 아래 11칸 안에 땅이 없으면 다시 고르며 대상을 쫓지 않는다(`EntityWisp.java:155-178,232-259`). 우리는 ±7칸 목표로 `signum` 조향, y속도 ×0.6, 대상이 11칸 넘게 멀면 쫓아간다(`entity/Wisp.java:149-151,168-214`). 또 TC4는 Eerie 바이옴에서 상을 Tenebrae·Exanimis·Perditio·Alienis·Venenum·Mortuus 중 하나로 고르는데(`EntityWisp.java:119-139`) 우리는 없다(`Wisp.java:159-162`). 우리만 불 면역이다(`ModEntities.java:178`, TC4엔 `isImmuneToFire` 없음). — 크기 중간 — 문서 기록 없음

~~**Wisp 번개**(PacketFXWispZap)~~ — 고침(2026-12-14): `WispZap` 패킷으로 `LightningBolt.entityBolt`(정밀 4)를 그림. 옛 설명: 그림 다름 — TC4는 공격 때 `FXLightningBolt`(정밀 4, type 0)를 대상까지 그린다(`PacketFXWispZap:43`, `ClientProxy.bolt:763-768`). 우리는 바닐라 `ELECTRIC_SPARK` 입자 줄(`Wisp.java:246-254`). 우리에게 `client/particle/LightningBolt`가 이미 있다. — 크기 작음 — 문서 기록 없음

~~**Wisp.fromFlux**(없음)~~ — 고침(2026-12-14): 지움. 옛 설명: TC4에 없음(우리만 있음) — 플럭스에서 Wisp(1/3 Taint 상)를 내는 TC5 잔재(`Wisp.java:315-325`). 게임 코드에서는 쓰지 않고 `gametest/WispAndPechTests.java:66`만 부른다. TC4에서 Wisp를 만드는 곳은 스폰 목록뿐. — 크기 작음 — 문서 기록 없음

~~**Pech 죽을 때 드롭**(EntityPech.dropFewItems)~~ — 고침(2026-12-14): 짐 칸마다 88%, 금화 (1+약탈)/10, 조각은 `dropRareDrop`. Mana Bean은 묶음 5에서 고침((1+약탈)번 반반, 원초 상 하나). 옛 설명: TC5 대체물 — TC4: 짐 칸마다 88%로 그 물건, Mana Bean(원초 상 하나)을 (1+약탈)번 반반, Gold Coin 하나를 (1+약탈)/10, Knowledge Fragment는 `dropRareDrop`(최근 맞음 + 2.5%)(`EntityPech.java:324-350`). 우리: 짐 칸마다 33%로 물건, 아니면 67%로 칸마다 Gold Coin(빈 칸도), Mana Bean 대신 Wispy Essence, Knowledge Fragment는 (1+약탈)/50로 늘(`entity/Pech.java:536-555`). Mana Bean이 없어서 Pech가 값 1로 쳐 주는 Mana Bean(`EntityPech.java:744`)도 빠졌다. — 크기 중간 — 문서 기록 없음(거래 쪽 Mana Bean만 `PORTING_PLAN.md:1551`에)

**Firebat 악마 체력**(EntityFireBat) — 동작 다름 — TC4는 `applyEntityAttributes`가 악마인지 알기 전에 돌아 악마도 체력 5(`EntityFireBat.java:75`). 우리는 15로 둔다(`entity/FireBat.java:48-49,161-165`). — 크기 작음 — 문서 기록 있음(`PORTING_PLAN.md:602`, 의도된 차이)

~~**Furious Zombie 드롭**(EntityGiantBrainyZombie)~~ — 고침(2026-12-14): 뇌 (5+약탈)/10, 드문 드롭 Thaumium Ingot·당근·감자·Amber. 옛 설명: 동작 다름 — TC4는 썩은 살점(2개×반반×12) 외에 Zombie Brain을 (5+약탈)/10로 떨구고(`EntityGiantBrainyZombie.java:70-72`), 드문 드롭이 Thaumium Ingot·당근·감자·Amber 각 1/4다(`:75-89`). 우리 전리품 표는 뇌가 없고 드문 드롭이 바닐라 좀비의 철·당근·감자다(`datagen/ModEntityLootProvider.java:40`, `loot_table/entities/furious_zombie.json`). — 크기 작음 — 문서 기록 있음(`PORTING_PLAN.md:736` "뇌는 없다"로 TC4와 다르게 적힘)

~~**Furious Zombie 몸집**(EntityGiantBrainyZombie)~~ — 고침(2026-12-14): 몸은 (1.2+분노)배, 그림은 분노배. 옛 설명: 동작 다름 — TC4 히트박스는 (1.2+분노)배(0.6×1.8 기준, 처음 1.32×3.96)이고 그림만 분노배(`EntityGiantBrainyZombie.java:16,24`, `RenderBrainyZombie.java:26-28`). 우리는 `SCALE` 속성으로 둘 다 분노배(`entity/FuriousZombie.java:106-108`). — 크기 작음 — 문서 기록 있음(`PORTING_PLAN.md:744`, 의도된 차이)

**Angry Zombie / Furious Zombie**(EntityBrainyZombie) — 1.21 적응 — TC4는 1.7.10 좀비라 5%로 주민 좀비가 되어 `bzombievil.png`를 입는다(`RenderBrainyZombie.java:17,23`). 우리는 주민 형태가 없다(`client/AngryZombieRenderer.java:17-19`). 크기 0.6×1.95(1.7.10은 0.6×1.8), 드문 드롭의 약탈 보정 0.01/단계(1.7.10은 0.005), 물에서 드라운드 변환을 막은 것도 1.21 쪽 일이다. — 크기 작음 — 문서 기록 있음(드라운드만, `PORTING_PLAN.md:745`)

~~**Angry Zombie 스폰 바이옴**(ConfigEntities.initEntitySpawns)~~ — 고침(2026-12-14): 숲·평원·타이가·정글(언덕은 1.21에 없음). 옛 설명: 동작 다름 — TC4는 `WorldChunkManager.allowedBiomes`(Forge 1.7.10 기본: forest·plains·taiga·taigaHills·forestHills·jungle·jungleHills, TC4가 `addSpawnBiome`을 부르지 않으므로 Magical Forest 없음)에 무게 10·1마리(`ConfigEntities.java:158-166`). 우리 `has_angry_zombies`는 숲·타이가·언덕 전부·사바나·평원·해바라기 평원·늪·사막·눈 평원·Ice Spikes·Magical Forest이고 정글이 없다(`datagen/ModBiomeTagsProvider.java:53-59`). Halloween Firebat도 같은 태그를 쓴다(`spawn_halloween_firebats.json`). — 크기 중간 — 문서 기록 있음(`PORTING_PLAN.md:741,1275`, TC4 목록과 다르게 적힘)

~~**Pech Magical Forest 무리 크기**(BiomeGenMagicalForest)~~ — 고침(2026-12-14): 1~2. 옛 설명: 동작 다름 — TC4 Magical Forest 자체 목록의 Pech는 무게 10·1~2마리(`BiomeGenMagicalForest.java:44`). 우리는 1~1(`worldgen/ModBiomes.java:93`). 마법 바이옴 공통 10·1~1 줄(`ConfigEntities.java:171`)은 맞다. — 크기 작음 — 문서 기록 있음(`PORTING_PLAN.md:1275`, "한 마리"로 TC4와 다르게 적힘)

**Eerie 생물 박쥐**(BiomeGenEerie) — 1.21 적응 — TC4는 생물 목록을 비우고 박쥐(3·1~1)를 넣었다(`BiomeGenEerie.java:19-20`). 우리는 1.21에서 박쥐가 AMBIENT라 생물 목록을 비우고 동굴 박쥐(10·8~8)만 둔다(`worldgen/ModBiomes.java:105-106`). — 크기 작음 — 문서 기록 있음(`PORTING_PLAN.md:1275`는 "생물로 박쥐(3)"가 있다고 적어 코드와 어긋남)

~~**Wisp 스폰 자리**(SpawnerAnimals)~~ — 고침(2026-12-14): `ON_GROUND`. 옛 설명: 동작 다름 — TC4에서 몬스터 종류 스폰은 발밑에 단단한 윗면이 있어야 한다(1.7.10 `canCreatureTypeSpawnAtLocation`). 우리 Wisp는 `NO_RESTRICTIONS`라 공중에서도 난다(`registry/ModEntities.java:411`). — 크기 작음 — 문서 기록 없음

~~**OwnedDeaths**(없음)~~ — 고침(2026-12-14): 지움. 옛 설명: TC4에 없음(우리만 있음) — 주인 있는 구조물의 죽음을 알리는 TC5 골렘 잔재(`entity/OwnedDeaths.java`). 지금 부르는 곳이 없다. — 크기 작음 — 문서 기록 없음

#### D. 발사체·특수 아이템 엔티티

참고(전체 공통): **그림은 고침(2026-12-14)** — `client/FocusBoltRenderers.java`가 TC4 렌더러 다섯을 따른다(Ember 수명과 Frost Shard 피해는 클라이언트로 보낸다). 아래 각 항목의 "그림" 외 차이는 남았다. 옛 설명: 우리 포커스 발사체(Ember·Explosive Fireball·Frost Shard·Shocking Orb·Orb of Primal Energy)는 모두 `NoopRenderer`로 그림이 없고(ThaumicRekindledClientSetup.java:409-413) 바닐라 파티클 자취만 남긴다. TC4는 각자 렌더러가 있다(ClientProxy.java:419-431). 문서 541줄에 "넷 다 그릴 것이 없다"로 적혀 있으나 TC5 대조 때의 기록이다. 또 우리 `Bolt`는 던진 이를 끝까지 맞히지 않는데(Bolt.java:65), TC4 `EntityThrowable`은 처음 5틱만 던진 이를 비켜 간다.

~~**Alumentum**(EntityAlumentum)~~ — 고침(2026-12-15): 자취를 `wispFX2` 두 줄과 sparkle로 바꿨다(`client/ProjectileEffects.java`). 옛 설명: 상태 [그림 다름] — 속도 0.75, 폭발 1.66, mobGriefing에 따른 블록 파괴, 디스펜서 모두 같다. TC4는 `wispFX2` 두 줄과 `sparkle`을 자취로 남기는데(EntityAlumentum.java:31-55), 우리는 바닐라 SMOKE·END_ROD를 쓴다(ThrownAlumentum.java:40-48). 렌더러는 양쪽 다 그리지 않는다. — 크기 [작음] — 문서 기록 [없음]

**Golemancy 엔티티 전부**(golems/EntityGolemBase·EntityTravelingTrunk·EntityGolemBobber, projectile/EntityDart) — 일부 고침(2026-12-15): Golem과 `RenderGolemBase`를 넣었다. Trunk도 넣었다(원본 ModelTrunk·trunk.png를 그대로 읽음). Dart(바닐라 화살 그림을 작고 회청색으로)와 Bobber(바닐라 찌 그림, 골렘 손까지 검은 줄)는 넣었다. 옛 설명: 상태 [없음] — Golem·Traveling Trunk·Golem Fishing Bobber·Golem Dart가 하나도 없다. TC5 Golem 체계를 지울 때 함께 빠졌고 ModEntities에도 없다(TC4 ConfigEntities.java:84,93-94,154). 렌더러(`RenderGolemBase`·`RenderTravelingTrunk`·`RenderGolemBobber`·`RenderDart`)도 없다. 코어·업그레이드와 함께 따로 새로 짓는다 — 크기 [큼] — 문서 기록 [있음](PORTING_PLAN "TC5에만 있는 기능 걷어내기"의 Golem 체계 줄: "2단계에서 새로 짓는다")

~~**Ember**(EntityEmber, lang 이름 없음)~~ — 고침(2026-12-15): 자취와 닿을 때 LARGE_SMOKE를 뺐다(TC4는 렌더러만 그린다). lang 이름은 TC4에도 없다. 옛 설명: 상태 [그림 다름] — 피해 2+효력(빔이면 (+0.5)×1.5), 30틱, 감속 0.95/0.975/0.66, 불 붙이기는 TC4와 같다(ItemFocusFire.java:102-110 ↔ Thrown.java:58-69). TC4 `RenderEmber`는 `particles.png` 7~15칸을 수명에 맞춰 커지며 그린다. 우리는 그림이 없고(`NoopRenderer`) 바닐라 FLAME 자취를 남기며, 닿을 때 TC4에 없는 LARGE_SMOKE를 낸다(Ember.java:57,92). 우리 엔티티 lang 이름도 없다. — 크기 [작음] — 문서 기록 [있음](541줄, TC5 대조 때)

~~**Explosive Fireball**(EntityExplosiveOrb)~~ — 고침(2026-12-15): lang 이름 Explosive Fireball, 크기 0.25, 자취는 FLAME 대신 151번 연기다. 레지스트리 이름 `fire_orb`는 그대로다. 옛 설명: 상태 [그림 다름] — 우리 `fire_orb`(wand/spell/FireOrb)가 이것이다. 세기 1+효력×0.4, 직격 ×1.5, 블록을 부수지 않는 폭발, Alchemist's Fire면 불, 중력 0.01, 500틱은 같다. 다른 점은 셋이다. 첫째, 이름: 레지스트리 이름은 `fire_orb`이고 lang 이름이 없다(TC4 "ExplosiveOrb" = Explosive Fireball). 둘째, 크기: 우리 0.5(ModEntities.java:88), TC4는 `EntityThrowable` 기본값 0.25. 셋째, 그림: TC4 `RenderExplosiveOrb`는 `particles2.png` 4프레임 빌보드에 `drawGenericParticles` 151번 연기를 쓰고, 우리는 그림 없이 FLAME만 낸다. 맞으면 튕겨 나는 TC4 `attackEntityFrom`(EntityExplosiveOrb.java:83)은 `canBeCollidedWith`가 false라 사실상 죽은 코드다. — 크기 [작음] — 문서 기록 [있음](541줄 그림 없음; 이름·크기는 없음)

~~**Frost Shard**(EntityFrostShard)~~ — 고침(2026-12-15): 몸에 맞으면 ×0.66, 수명 제한 없음(튕김으로만 사라짐), 히트박스 0.15+피해×0.15, 산탄 조각은 맞힌 뒤 무적 시간 0. 그림·파티클·lang 이름도 고침(2026-12-15): 자취 sparkle(6번 색, 서리 단계마다), 맞을 때 피해만큼·마지막에 8×피해만큼 `frostshard` 조각, 이름 Frost Shard. 옛 설명: 상태 [동작 다름] — 다른 점은 넷이다.
- 몸에 맞고 튀는 속도: TC4 ×0.66 뒤 ×bounce(EntityFrostShard.java:70-72), 우리 ×0.15(FrostShard.java:34).
- 수명: 우리만 100틱에 사라진다(FrostShard.java:29). TC4는 튕김 횟수로만 사라진다.
- 히트박스: TC4는 피해에 따라 `0.15+피해×0.15`로 자란다(242줄). 우리는 0.25로 고정이다.
- 산탄 조각의 무적 시간: TC4는 맞힌 뒤 늘 0으로 만든다(141줄). 우리는 맞히기 전에 확률로만 지운다(FrostShard.java:130).

그림: TC4 `RenderFrostShard`는 `models/orb.obj`에 `blocks/frostshard.png`를 피해 크기로 그린다. 우리는 그림이 없고, 파티클도 TC4 `blockcrack`·sparkle 대신 바닐라 SNOWFLAKE와 얼음 조각을 쓴다. lang 이름도 없다. — 크기 [중간] — 문서 기록 [있음](541줄 그림 없음만; 동작 차이는 없음)

~~**Shocking Orb**(EntityShockOrb)~~ — 고침(2026-12-14): 맞으면 `burst(3.0)`, 보이는 엔티티 모두 때림, 크기 0.25. 그림과 lang 이름도 고침(2026-12-15): TC4에 없는 ELECTRIC_SPARK 자취를 뺐고 이름은 Shocking Orb다. 옛 설명: 상태 [그림 다름] — 범위 4+확대×2, 피해 5+효력×1.33(정수), 중력 0.05, 500틱, 둘레 20번 전격 블록 깔기, `shock` 소리는 같다. TC4 `RenderElectricOrb`는 `particles.png` 맨 아래 줄 6프레임에 크기 맥동이 있고 맞으면 `burst(3.0)`을 낸다. 우리는 그림 없이 ELECTRIC_SPARK만 쓴다(ShockOrb.java:49,66). 더 작은 차이: TC4는 모든 엔티티(아이템 등)를 때리지만 우리는 LivingEntity만 때린다(ShockOrb.java:60 ↔ EntityShockOrb.java:33). 크기는 우리 0.5, TC4 0.25. lang 이름이 없다. — 크기 [작음] — 문서 기록 [있음](541줄, TC5 대조 때)

~~**Orb of Primal Energy**(EntityPrimalOrb)~~ — 고침(2026-12-15): 이동(위 Primal 구슬 궤적)과 잘못될 때(반반으로 최대 10기둥 오염 폭발 또는 무작위 노드)는 TC4대로. 크기·lang 이름·파티클도 고침(2026-12-15): 크기 0.25, 이름 Orb of Primal Energy, 매 틱 `wispFX2` 하나, 터질 때 `wispFX3` 36개. TC4 `wispFX4` 6개는 좌표를 원점 근처로 주는 원본 버그라 보이지 않으므로 옮기지 않았다. 옛 설명: 상태 [동작 다름] — 이동, 잘못될 때, 그림이 모두 다르다.
- 이동: TC4는 속도 0.5에 중력 0.001이다(EntityPrimalOrb.java:47-51). 20틱 뒤 보통 구슬은 무작위로 흔들리고(92-94줄), Seeker는 ±0.2로 속도를 잘라 조향한다(123-125줄). 우리는 속도 1.5, 중력 0이다(Thrown.java:17, PrimalOrb.java:59). 보통 구슬은 곧게 날고, Seeker는 0틱부터 자르지 않고 조향한다(PrimalOrb.java:71).
- 잘못될 때: TC4는 반반으로 오염 폭발(최대 10기둥의 바이옴을 오염 땅으로 바꾸고 표면에 섬유, 184-197줄) 또는 무작위 노드 생성(174줄)이다. 우리는 ±6 안에 섬유만 15번 깐다(PrimalOrb.java:100-113). 바이옴 변경과 노드 생성이 없다.
- 그림: TC4 `RenderPrimalOrb`는 상 색 광선 12줄과 `particles.png` 빌보드, `wispFX4` 6개다. 우리는 그림 없이 WITCH 파티클만 낸다. 크기는 우리 0.5, TC4 0.25. lang 이름이 없다. — 크기 [중간] — 문서 기록 [있음](PrimalOrb.java:66 주석과 541줄; 노드·바이옴 갈래 누락은 없음)

~~**Pech Blast**(EntityPechBlast, lang 이름 없음)~~ — 고침(2026-12-15): 자취는 `wispFX2`·sparkle, 터질 때 `wispFX3` 27개다. 옛 설명: 상태 [그림 다름] — 피해 2+세기, 100+40×연장 틱, 셋 중 하나/Nightshade면 셋, 범위 2, 중력 0.025, 속도 1.5, 500틱은 같다. TC4는 `wispFX2`·sparkle 자취와 터질 때 `wispFX3` 27개를 내고 소리가 없다. 우리는 바닐라 WITCH 파티클을 낸다(TC4에 없던 소리는 2026-12-15에 뺐다). 렌더러는 양쪽 다 그리지 않는다. — 크기 [작음] — 문서 기록 [있음](535줄 "파티클 자취만")

~~**Primal Arrow**(EntityPrimalArrow)~~ — 고침(2026-12-15): `PrimalArrowRenderer`가 가산 합성 화살대와 조각 색 `wisp.png` 빛(엔트로피는 덮어 그림)을 그리고, 땅에서 100틱에 걸쳐 흐려진다. 상 색 파티클은 뺐다. 옛 설명: 상태 [그림 다름] — 피해 2.1(흙 ×1.5, 질서·엔트로피 ×0.8), 갈래별 효과(물 굼뜸 4, 질서 나약 4, 엔트로피 시듦, 불 +5초), 흙 넉백 +1, 땅에서 100틱, 크기 0.5는 같다.
- 빛 색: TC4 `RenderPrimalArrow`는 `BlockCustomOreItem.colors`(조각 색)로 `wisp.png` 빛을 화살에 붙여 그린다. 우리는 상 색을 2틱짜리 파티클로 뿌린다(PrimalArrow.java:69-72, EldritchEffects.java:153). 불·물·흙·질서·엔트로피는 색이 다르다.
- 화살대: TC4는 가산 합성이고, 땅에 박힌 동안 100틱에 걸쳐 흐려진다. 우리는 바닐라 `ArrowRenderer`다(PrimalArrowRenderer.java).
- 발사(1.21 적응): TC4는 `ArrowLooseEvent`로 인벤토리 어디든 원시 화살이 있으면 어느 활이든 그것을 먼저 쏜다(EventHandlerEntity.java:604-640). 우리는 바닐라 화살 아이템 규칙을 따른다. — 크기 [작음] — 문서 기록 [없음]

~~**Following Item**(EntityFollowingItem)~~ — 고침(2026-12-15): 다시 보니 같다: 1.7.10 EntityItem은 매 틱 noClip을 다시 계산하므로 TC4도 벽에 걸린다. 이제 `SpecialItem`을 이어받아 빛줄기를 그린다. 옛 설명: 상태 [동작 다름] — 끌려오는 식(age 20에서 줄어듦, 0.5 도착, 중력 0.04 상쇄, 폭발 면역)과 꼬리(sparkle/거품)는 같다. TC4는 쫓는 동안 `noClip = true`라 블록을 뚫고 온다(EntityFollowingItem.java:36). 우리 `FollowingItem`은 `noPhysics`를 켜지 않아 벽에 걸릴 수 있다. 렌더러는 양쪽 다 보통 아이템이다. — 크기 [작음] — 문서 기록 [없음]

~~**Magic Item**(EntitySpecialItem)~~ — 고침(2026-12-15): `entity/SpecialItem.java`(위로 들려 뜨고 폭발 면역)와 `client/SpecialItemRenderer.java`(빛줄기 10/5줄). Crucible 결과물, Thaumonomicon 만들기, 원시 진주(1개)에 쓴다. 옛 설명: 상태 [없음] — 우리는 이 엔티티 대신 바닐라 `ItemEntity`를 쓴다. TC4 SpecialItem은 위로 들려 중력을 상쇄해 떠 있고, 폭발에 다치지 않으며, `RenderSpecialItem`이 둘레에 빛줄기를 그린다. 쓰이는 곳마다 차이가 있다.
- Crucible 결과물(TileCrucible.java:267): 우리는 떨어진다(CrucibleBlockEntity.java:256).
- Thaumonomicon 만들기(WandManager.java:507): 우리는 떨어진다(WandItem.java:423).
- 보스·Crimson Portal·Giant Taintacle의 Primordial Pearl(EntityUtils.java:260): 우리는 `setNoGravity`로 띄우지만 폭발에는 다치고 빛줄기가 없다. 수도 TC4는 1개인데 우리는 1~2개다(ThaumcraftBoss.java:297-305). — 크기 [중간] — 문서 기록 [있음](972줄 "원시 진주 1~2(떠 있는)"; TC5 값으로 적힘)

~~**PermanentItem**(EntityPermanentItem)~~ — 고침(2026-12-15): `entity/PermanentItem.java`(SpecialItem + 사라지지 않음). 열쇠 방 받침의 Runed Tablet에 쓴다. 옛 설명: 상태 [없음] — TC4는 열쇠 방 받침 위 Eldritch Object(메타 2)를 사라지지 않고 떠 있으며 폭발에 면역인 엔티티로 둔다(GenKeyRoom.java:96). 우리는 `ItemEntity.setUnlimitedLifetime()`만 쓴다(MazeBuilder.java:817-821). 그래서 중력이 있어 받침으로 떨어지고, 폭발에 사라질 수 있으며, 빛줄기가 없다. — 크기 [작음] — 문서 기록 [없음]

**SpecialItemGrate**(EntityItemGrate) — 상태 [1.21 적응] — TC4는 Grate가 내놓는 아이템을 이 엔티티로 띄워, 격자 안에서 밀려 나오지 않게 했다(EntityItemGrate.java, TileGrate.java:29). 우리는 엔티티 없이 같은 결과를 낸다. Grate 충돌 모양이 `ItemEntity`에게 비어 있고(ItemGrateBlock.java:58), 보통 `ItemEntity`를 −0.1로 떨군다(ItemGrateBlock.java:105). — 크기 [작음] — 문서 기록 [있음](1525줄 Item Grate)

우리 `wand/spell/*`(Bolt·Excavation·Hellbat·Hole·Shock·Swapping·Thrown·Wards)는 모두 TC4 포커스(Excavation·Hellbat·PortableHole·Shock·Trade·Warding…)에 대응한다. 엔티티로 TC4에 없는 것은 없다. TC5 Vis Shard·Grapple 발사체는 이미 지웠다.

## 5. 월드 생성·차원 대조 (TC4 1.7.10-4.2.3.5 ↔ Thaumic Rekindled)

약어: TC4 = `C:\Users\im\Desktop\thaumref\tc4\src\thaumcraft\common\lib\world\...`(따로 적지 않으면 `world/` 아래), 우리 = `src/main/java/me/moonscenty/thaumicrekindled/...`. TWG = `ThaumcraftWorldGenerator.java`, MW = `worldgen/ModWorldgen.java`, BTP = `datagen/ModBiomeTagsProvider.java`.

### 1. 한 줄 요약

58개 항목을 대조했다. 같은 것 26개, 차이 있는 것 32개다. 차이 32개의 내역은 없음 7, 동작 다름 12, 그림 다름 4, TC5 대체물 3, TC4에 없음(우리만 있음) 2, 1.21 적응 4다.

### 2. 같은 것

Cinnabar ore(청크당 18, Y 0~50, 한 블록씩, 맨 돌), Amber ore(청크당 20, 지표에서 0~24칸 아래), Infused Stone 광맥(청크당 8, 크기 6, Y 0~지표−5, 1/3은 바이옴 성향), Greatwood 모양(`WorldGenGreatwoodTrees`, 11~21, 두 번 자라는 수관, 잎 4겹), Greatwood 거미 둥지(월드 생성분의 1/8, Cave Spider 스포너와 던전 상자, 거미줄 50번), Silverwood 월드 생성 모양(7~10칸이고 Magical Forest에서는 8~12칸, 十자 줄기, 뿌리, 옹이마다 순수 노드), Silverwood 둘레 Shimmerleaf(18번, ±8), Cinderpearl(모래 지표에 기온 > 1인 바이옴에서 1/30, 18번), Magical Forest의 나무 곁 Vishroom(8번), Magical Forest 나무 고르기(2그루에 1/10로 1그루 더, Silverwood 1/14, Greatwood 1/10, 나머지는 Big Magic Tree), Magical Forest 이끼 바위 0~2와 거대 버섯 16×1/40, Magical Forest 색·기후, Tainted Land 색·기후·몹, Eldritch 바이옴(하늘 0, 비 없음, Inhabited Zombie·Eldritch Guardian), `createRandomNodeAt`(종류·수식·바이옴 오라·상 분배), 들판 노드(1/36, `getFirstUncoveredY`), 신전 노드(`MapGenScatteredFeature` 셋 위 +3), Eldritch Ring의 제단·Obelisk·Capstone·소환 종류(rand 10)·Dark 노드, `WorldProviderOuter`(안개 0xA080A0×0.15, 하늘 없음, 정오 고정, 높이 128, 리스폰 불가), `MazeGenerator`의 미로 파기(2×2 방, 구멍, 45/45/10 고르기, 차원문 추가 출구, 큰 방 잇기), `MapBossData` 보스 순환(1/4로 하나 건너뜀, 4종), 오염 통로(13), 거미줄 통로(14, Mind Spider 스포너), 딱지 통로(12), 네더의 Fire Bat(10, 1~2)·Wisp(5, 1), Pech 스폰 규칙(Tainted Land 제외).

### 3. 차이 목록

~~**Mana Pods**(`WorldGenManaPods`, `BiomeGenMagicalForest.decorate`)~~ — 고침(2026-12-14): `worldgen/ManaPodFeature`. Magical Forest 청크마다 10번, Y 64부터 min(128, 높이)까지 올라가며 막히면 옆으로 ±3 옮기고, 아래위가 빈 칸에서 달 수 있으면 성장 2~6에 한 번 더 키워 단다. 옛 설명: 없음 — TC4는 Magical Forest 청크마다 10번, Y 64부터 위로 올라가며 빈 칸을 찾고, 위가 원목(바닐라 원목 또는 magical log)인 마법 바이옴 칸에 Mana Pod(성장 2~6)를 단다(`biomes/BiomeGenMagicalForest.java:114`, `WorldGenManaPods.java:10`). 우리는 블록도 생성도 없다(`ManaPod`/`mana_pod` 검색 결과 0). — 크기 중간 — 문서 기록 없음.

~~**Hilltop Stones**(`WorldGenHilltopStones`)~~ — 고침(2026-12-14): `worldgen/HilltopStonesFeature`. 높이 85 이상, 다섯 점의 땅 조건, 7×7 판(타일·흑요석 반반), 밑 네 칸 메우기, 가운데 타일·던전 상자 두 번 채움·Wisp 스포너, 테두리 토템 기둥(2칸부터 1/2로 멈춤)과 덩굴(눈 바이옴 제외), +5칸 Dark 노드. 고침(2026-12-15): `worldgen/SurfaceFeature`가 TC4 `generateSurface`처럼 노드 → Mound 1/150 → 아니면 Ring 1/66 → 아니면 Hilltop 1/40 → 아무것도 안 났으면 Totem을 한 줄로 고른다. ~~남은 것: 밑을 메우는 블록은 TC4가 바이옴 겉흙, 우리는 가운데 밑 땅 블록.~~ 고침(2026-12-16): 1.21 바이옴에는 겉흙 값이 없다. 그래서 가운데 밑이 흙 종류·모래·테라코타이면 그것을 쓰고, 아니면(돌·눈 등 1.7.10 바이옴 겉흙에 없던 것) Grass Block을 쓴다. 옛 설명: 없음 — TC4는 오버월드 청크에서 Mound(1/150)와 Ring(1/66)이 둘 다 안 나왔을 때 1/40로 놓는다. 생김새는 Obsidian Tile·흑요석으로 깐 7×7 판(귀퉁이 넷 제외), 테두리의 Obsidian Totem 기둥과 덩굴, 가운데의 던전 상자(두 번 채움), 그 밑의 Wisp 스포너이고, +5칸에 Dark 노드를 둔다(`ThaumcraftWorldGenerator.java:477`, `WorldGenHilltopStones.java:60-125`). 우리에게는 Feature도 블록(Obsidian Totem·Obsidian Tile)도 없다. — 크기 중간 — 문서 기록 없음.

~~**Obsidian Totem 생성**(`TWG.generateTotem`)~~ — 고침(2026-12-14): `worldgen/ObsidianTotemFeature`. 오버월드 1/360, 잎을 지나 풀까지 내려가고 눈·풀 한 칸 무시, 풀·모래·흙·돌·네더랙 위 두 칸이 비어야 함, 타일 받침 위 토템 최대 4칸, 2칸부터 1/4로 Charged와 Dark 노드, 없으면 +5칸이 Charged. 고침(2026-12-15): 위 한 줄 고르기에서 노드·구조물이 난 청크는 뺀다. 옛 설명: 없음 — TC4는 앞의 구조물과 노드가 하나도 나지 않은 오버월드 청크에서 1/(nodeRarity×10)=1/360로 놓는다. Obsidian Tile 받침 위에 Obsidian Totem을 최대 4칸 세우고, 높이 2부터는 1/4로 Charged Obsidian Totem을 넣는다. 그 안에 Dark 노드가 있다(`ThaumcraftWorldGenerator.java:111-170`, `:487`). 우리에게는 없다. — 크기 작음 — 문서 기록 없음.

~~**Wizard Tower**(`ComponentWizardTower`, `VillageWizardManager`)~~ — 고침(2026-12-14): TC4 조각을 그대로 옮긴 구조물 틀(`data/thaumicrekindled/structure/village/<마을>/wizard_tower.nbt`, datagen `ModVillageHouseProvider`)을 다섯 마을 집 풀에 무게 3으로 넣는다(`village/VillageHouses`). 사막은 TC4처럼 조약돌·원목 → 사암, 판자 → 깎은 사암, 돌 계단 → 사암 계단. 상자는 `towerChestContents`(4~9번 뽑기), Wizard 직업(일터 없음)과 15가지 거래, `wizard.png` 겉모습. ~~남은 것: TC4 주민은 탑 밖 (7,1,1)에 나오지만 우리는 1층 안에 둔다(조각 경계 밖 엔티티는 놓이지 않음).~~ 고침(2026-12-16): 틀을 동쪽으로 빈 두 칸 넓혀(8×12×6) TC4처럼 (7,1,1), 탑 밖에 둔다. 빈 칸은 블록을 놓지 않으므로 땅을 바꾸지 않고, 다른 집과 겹치지 않게만 막는다. 1.21 적응(2026-12-15 확인): 마을마다 0~1개 제한은 jigsaw 풀에 개수 제한이 없어 무게로만 맞추고, 밑기둥 채우기(`fillColumnDown`)는 마을의 `beard_thin` 지형 받침이 대신한다. 옛 설명: 없음 — TC4는 마을 조각으로 무게 15, 마을마다 0~1개를 짓고 Wizard 주민과 그 거래를 둔다(`VillageWizardManager.java:47`, `Thaumcraft.java:138,160`). 우리에게는 마을 구조물(jigsaw·template pool)도 직업도 없다. — 크기 중간 — 문서 기록 없음.

~~**Banker Home**(`ComponentBankerHome`, `VillageBankerManager`)~~ — 고침(2026-12-14): TC4 조각(높은·낮은 지붕 × 탁자 없음·1·2 여섯 가지)을 각 무게 1로 다섯 마을에 넣는다. Banker 직업과 동전 12가지 거래, `moneychanger.png` 겉모습. ~~남은 것: Wizard Tower와 같다.~~ 확인(2026-12-16): TC4 `spawnVillagers(1, 1, 2)`는 집 안이고, 우리도 같은 칸이라 다르지 않다. 옛 설명: 없음 — TC4는 마을에 Banker 집과 동전 거래 주민을 둔다(`Thaumcraft.java:139,161`). 우리에게는 없다. 주민이 죽을 때 동전을 떨구는 것만 있다(`entity/VillagerCoins.java`). — 크기 중간 — 문서 기록 없음.

~~**Tainted Land 자연 생성과 장식**(`TWG.initialize`, `BiomeGenTaint`)~~ — 고침(2026-12-14): TerraBlender 지역(무게 설정 `taintedLandWeight`, 기본 1)에서 들판 자리에 생성. 장식은 나무 2(1/8 Big Magic Tree, 나머지 1/10 큰 참나무), 풀 2, Crusted Taint 덩이 0~2, 섬유 10+8번. 둘레 칸 칠하기는 하지 않는다. 옛 설명: 없음 — TC4는 Tainted Land를 무게 2로 WARM·COOL 양쪽에 넣어 지형으로 생성한다(`ThaumcraftWorldGenerator.java:68-69`). 장식은 나무 2(1/8은 Big Magic Tree), 풀 2, 꽃·갈대 없음, Crusted Taint 덩이 0~2, Fibrous Taint 10+8번이고, 둘레 칸을 Tainted Land로 칠한다(`biomes/BiomeGenTaint.java:24-84`). 우리 Tainted Land는 노드·오염이 칠할 때만 생기고, 생성 설정은 공통 지하 장식뿐이다(`worldgen/ModBiomes.java:25,120-127`). — 크기 큼 — 문서 기록 없음(ModBiomes 주석에 "칠해서만 생긴다"고만 있다).

~~**Mound**(`WorldGenMound`)~~ — 고침(2026-12-15): 다시 보니 이미 TC4 jar의 `thaumcraft/common/lib/world/WorldGenMound`를 1.7.10 `setBlock` 꼴로 읽는다(`worldgen/MoundLayout.java`, 로그 2441블록). 이제 아래 한 줄 고르기에서 1/150로 놓인다. 옛 설명: 동작 다름 — 놓는 규칙·전리품·스포너·노드(+9,+8,+9의 Dark)는 TC4와 같다(`WorldGenMound.java:2508-2544` ↔ `worldgen/MoundFeature.java:56-95`). 그러나 배치를 TC5 jar의 `thaumcraft/common/lib/world/objects/WorldGenMound`에서 `setBlockState` 바이트코드로 읽는다(`worldgen/MoundLayout.java:38,42,127`). TC4 jar의 클래스는 `thaumcraft/common/lib/world/WorldGenMound`이고 호출 형태도 1.7.10의 `setBlock`이라, TC4 jar만 있으면 Mound가 생성되지 않는다. — 크기 큼 — 문서 기록 없음(문서 948행은 아직 "TC5 jar에서 읽는다").
  - **고침(2026-12-14)**: TC4 jar의 `func_76484_a`·`generate2`에서 `setBlock` 두 꼴을 읽는다(블록 2441개).

~~**Eldritch Ring 바닥**(`WorldGenEldritchRing.generate`)~~ — 고침(2026-12-14): 7×7(귀퉁이 넷 제외) 다섯 겹, 흑요석 1/4·Obsidian Tile 3/4, 위 네 겹 비움, 가운데 타일. 옛 설명: 그림 다름 — TC4는 7×7 판(귀퉁이 넷 제외)을 j−4~j의 다섯 겹으로 채운다. 재료는 흑요석 1/4, Obsidian Tile 3/4이고, 그 위 네 겹을 비운다(`WorldGenEldritchRing.java:67-83`). 우리는 반지름 √15의 반구 그릇(dy −3~0)을 Eldritch Stone 1/3, 흑요석 2/3으로 채우고, 귀퉁이를 포함한 7×7을 비운다(`worldgen/EldritchRingFeature.java:38-52`). — 크기 작음 — 문서 기록 있음(재료만, 1559행. 모양 차이는 기록 없음).

**Eldritch Ring 깃발 방향** — 동작 다름(의도적 수정) — TC4는 북(0,−3)=8, 남(0,+3)=0, 동(+3,0)=12, 서(−3,0)=4이다(`WorldGenEldritchRing.java:96-117`). 우리는 0·8·4·12로 모두 제단을 향한다(`worldgen/EldritchRingFeature.java:60-63`). — 크기 작음 — 문서 기록 있음(13B. 다만 문서에는 "동·서만"이라고 적혀 있다).

~~**Eldritch Ring과 미로의 연동**(`TWG.generateSurface`, `MazeThread`)~~ — 고침(2026-12-15): 고리를 놓을 때 폭·높이(11~21 홀수)를 먼저 뽑고, 그 안에 미로가 있으면 고리를 놓지 않으며, 놓으면 바로 그 청크를 가운데로 미로를 만든다(`Labyrinth.startMaze`). Eye 끼우기와 Oculus는 더 이상 미로를 만들지 않는다. 미로 없는 제단(크리에이티브 Placer 등)으로 들어가면 그때 만드는 것은 남겨 뒀다(`outer/OuterLands.java`). 옛 설명: 동작 다름 — TC4는 고리를 놓는 순간 그 청크를 가운데로 미로를 따로 스레드에서 짓는다. 반경 안에 미로가 이미 있으면 고리 자체를 놓지 않는다(`ThaumcraftWorldGenerator.java:465-475`, `WorldGenEldritchRing.java:66`). 우리는 고리를 놓을 때 미로를 검사하지 않고, Eye를 끼울 때나 Oculus로 열 때 미로를 만든다(`outer/Labyrinth.java:71`, `block/eldritch/EldritchStoneworkBlock.java:87`, `block/eldritch/Oculus.java:33`). — 크기 중간 — 문서 기록 있음(13B·13D). 다만 "원본처럼 짓지 않는다", "Y를 X로 착각"은 TC5 기준이다. TC4는 고리와 함께 짓고 청크 좌표도 맞다.

~~**미로 크기**~~ — 고침(2026-12-14): 11+rand(6)×2(11~21칸)로 맞춤. 옛 설명: 동작 다름 — TC4는 가로·세로 각각 11+rand(6)×2, 즉 11~21칸이다(`ThaumcraftWorldGenerator.java:465-466`). 우리는 15+rand(8)×2, 즉 15~29칸이다(`outer/Labyrinth.java:72-73`). — 크기 중간 — 문서 기록 없음(13D는 15~29를 원본 값으로 적었다).

~~**미로 방 배정**(`MazeGenerator.generate` 끝부분)~~ — 고침(2026-12-14): TC4대로: 막다른 곳 하나가 Key Room, 남은 막다른 곳의 절반이 7+rand(3)(Nest·Library·빈 통로), 다른 통로는 1/25만 Library 1/8·빈 통로 1/8·Runed Stone 함정 2/8·딱지 2/8·오염 1/8·거미줄 1/8. Passage Room은 걷어냈다. 옛 설명: TC5 대체물 — TC4에서는 막다른 곳 하나가 Key Room이 되고, 나머지 막다른 곳의 1/2이 Nest·Library·빈 통로(7+rand 3)가 된다. 그 밖의 통로는 1/25만 바뀌는데, 비율은 Library 1/8, 빈 통로 1/8, Runed Stone 함정 통로 2/8, 딱지 2/8, 오염 1/8, 거미줄 1/8이다(`dim/MazeGenerator.java:327-361`). 우리는 막다른 곳의 3/4을 Nest 1/5, Library 1/5, Passage Room 3/5로 채우고, 통로는 절반을 Library·Punctured·Overgrown·Tainted·Webbed·Passage Room으로 바꾼다(`outer/MazeGenerator.java:232-262`). — 크기 큼 — 문서 기록 없음(13D는 이것을 원본 주사위 순서라고 적었다).

~~**Passage Room**(TC5 `GenPassageRoom`)~~ — 고침(2026-12-15): 다시 보니 이미 코드에서 빠져 있다(묶음 6에서 TC4 방 배정으로 바꿀 때). 옛 설명: TC4에 없음(우리만 있음) — 방 A·B, 수호자와 귀한 항아리, Obelisk, 3×3 웅덩이(용암·Liquid Death·Purifying Fluid·물)로 된 방이다(`outer/MazeBuilder.java:741-772`). TC4 `dim/`에는 이 클래스가 없고, `MazeHandler.generateEldritch`는 기능 9~14를 모두 보통 통로로 짓는다(`dim/MazeHandler.java:156-170`). — 크기 중간 — 문서 기록 없음(13D에 원본으로 적혀 있다).

~~**Punctured 통로 / Runed Stone 함정 통로**~~ — 고침(2026-12-14): Punctured를 걷어내고 기능 11이 통로 바닥·천장·막힌 벽 칸의 1/3을 Runed Stone(형 20)으로 놓는다. 옛 설명: TC5 대체물 — TC4의 기능 11은 통로 바닥·천장 칸의 1/3을 Runed Stone 함정(`blockEldritch` 10, placeBlock 20)으로 놓는다(`dim/GenPassage.java:29-30,61`, `dim/GenCommon.java:20-33`). 우리 `PUNCTURED`는 그 자리를 구멍(공기)으로 뚫어 뒤의 기반암과 Vacuum을 드러낸다(`outer/MazeBuilder.java:188-192,738`). — 크기 작음 — 문서 기록 없음.

~~**Outer Lands 땅 채우기**(`ChunkProviderOuter`, `GenCommon` 형 8·99)~~ — 고침(2026-12-14): 모든 청크를 빈 공기로 두고, 방은 TC4 `GenCommon` 블록 코드대로 짓는다(형 1은 빈칸일 때만 바닐라 Bedrock, 형 8은 Eldritch Nothing, 형 17은 Impassable, 형 18·19·20·21은 Nothing 자리를 덮지 않음). 장식은 둘레 3×3×3에 엘드리치 블록이 없을 때만 놓는다(우리는 거꾸로 돌에 붙어야 놓았다). 방 모양을 `GenPassage`·`GenKeyRoom`·`GenLibraryRoom`·`GenNestRoom`·`GenPortal`·`Gen2x2`·`GenBossRoom` 그대로 옮겼고, 차원문 방 바닥은 스폰 불가 Ancient Stone, 열쇠 방 수호자는 넷일 때만 챔피언, 오염 통로는 섬유를 놓을 수 있는 자리만 Tainted Land로 칠한다. 남은 것: 미로를 고리와 함께 짓지 않는 것은 위 연동 항목에 있다. 1.21 적응(2026-12-16 확인): 1.21 지형 생성은 청크마다 따로, 여러 스레드에서 돌아서 TC4처럼 한 난수를 차례로 나눠 쓸 수 없다. 그래서 청크마다 따로 씨앗을 쓰고, 뽑는 규칙과 확률만 TC4와 같다. 옛 설명: TC5 대체물 — TC4는 모든 청크를 공기로 만들고(`dim/ChunkProviderOuter.java:36-48`), 미로 칸에만 방을 짓는다. 방 둘레는 Eldritch Nothing(`blockEldritchNothing`, 부서지지 않고 닿으면 outOfWorld 8)과 바닐라 기반암이다(`dim/GenCommon.java:146-150`, `blocks/BlockEldritchNothing.java:82-84`). 우리는 모든 칸을 Ancient Bedrock으로 채운다(`outer/OuterLandsChunkGenerator.java:117`). 형 8을 바위로 쓰고, 공기에 닿은 기반암에서 Vacuum이 번진다. Eldritch Nothing 블록은 없다. — 크기 중간 — 문서 기록 없음(13D가 TC5 모습을 원본으로 적었다).

~~**Key Room 수호자**(`GenKeyRoom`)~~ — 고침(2026-12-15): 다시 보니 이미 같다: 2+난이도 마리, y+2, 넷일 때만 첫째가 챔피언(`outer/MazeBuilder.java`). 옛 설명: 동작 다름 — TC4는 2+난이도(2~4)마리를 y+2에 놓고, 4마리일 때만 첫째를 챔피언으로 만든다(`dim/GenKeyRoom.java:103-114`). 우리는 y+3에 놓고 첫째와 넷째를 늘 챔피언으로 만든다(`outer/MazeBuilder.java:793-824`). — 크기 작음 — 문서 기록 있음(13D "0·3번째는 챔피언", TC4와 다르다는 표시는 없음).

**Outer Lands 오가기**(`TeleporterThaumcraft`) — 동작 다름(의도적) — TC4는 같은 X·Z에서 사방 128칸을 뒤져 가장 가까운 Eldritch Portal 옆(±1)으로 보낸다(`dim/TeleporterThaumcraft.java:40-95`). 우리는 미로마다 연 차원문을 기억해 그리로 보낸다(`outer/OuterLands.java:84-117`). — 크기 작음 — 문서 기록 있음(13D).

~~**Big Magic Tree 잎**(`WorldGenBigMagicTree`)~~ — 고침(2026-12-15): 잎 깊이 3과 `FancyFoliagePlacer(2, 2, 2)`로 2·3·2 세 겹. 옛 설명: 그림 다름 — 높이(11~22)·줄기·가지 값은 같다. 다만 TC4의 `leafDistanceLimit`는 3이라 잎 덩이가 2·3·2의 세 겹이다(`WorldGenBigMagicTree.java:26,155`). 우리는 잎 깊이 5에 `FancyFoliagePlacer(2,4,4)`로 다섯 겹이다(`worldgen/ModWorldgen.java:128-134`). 결과는 바닐라 큰 참나무에 가깝다. — 크기 작음 — 문서 기록 없음.

~~**Silverwood 묘목**(`BlockCustomPlant.growSilverTree`)~~ — 고침(2026-12-15): 묘목은 `sapling_silverwood_tree`(7~11칸, 꽃 없음, 노드는 있음)를 키운다. 옛 설명: 동작 다름 — TC4 묘목은 `(true, 7, 5)`라 7~11칸이고, 꽃은 월드 생성(`worldgen` 플래그)일 때만 심는다(`blocks/BlockCustomPlant.java:129`, `WorldGenSilverwoodTrees.java:155`). 우리 묘목은 월드 생성과 같은 `silverwood_tree`라 7~10칸이고, Shimmerleaf와 Vishroom도 함께 심는다(`registry/ModBlocks.java:484`, `worldgen/ModWorldgen.java:124,193-197`). — 크기 작음 — 문서 기록 없음.

~~**Silverwood 둘레 Vishroom**~~ — 고침(2026-12-15): 지웠다. Silverwood는 Shimmerleaf만 심는다. 옛 설명: TC4에 없음(우리만 있음) — TC4 Silverwood는 Shimmerleaf(메타 2)만 심는다(`WorldGenSilverwoodTrees.java:155-157`). 우리는 Vishroom도 10번(반경 6) 심는다(`worldgen/ModWorldgen.java:196`). — 크기 작음 — 문서 기록 있음(81행에 "원본은 Magical Forest에 심었다"는 메모가 있으나 아직 남아 있음).

~~**Tainted Land의 Silverwood**~~ — 고침(2026-12-14): `has_silverwood`에서 Tainted Land를 뺌. 옛 설명: 동작 다름 — TC4는 Magical Forest와 Tainted Land를 빼고 MAGICAL 바이옴과 숲 언덕에만 놓는다(`ThaumcraftWorldGenerator.java:609-614`). 우리 `has_silverwood`는 `c:is_magical`에서 Magical Forest만 빼므로 Tainted Land에도 난다(`datagen/ModBiomeTagsProvider.java:33-36`). — 크기 작음 — 문서 기록 없음.

~~**Magical Forest 꽃·풀·수련·버섯**(`BiomeGenMagicalForest` 생성자)~~ — 고침(2026-12-15): 꽃 9종 무게 같게 10번, 풀 12번(1/4 고사리), 수련 6번, 작은 버섯 6번이다. 1.7 꾸미기의 무작위 높이는 `around_height` 배치로 흉내 낸다. 옛 설명: 그림 다름 — TC4는 꽃 목록을 비우고 `red_flower` 9종을 무게 10으로 넣는다. 꽃 10, 풀 12(1/4은 고사리), 수련 6, 작은 버섯 6이다(`biomes/BiomeGenMagicalForest.java:50-64,72-74`). 우리는 바닐라 숲 꽃과 기본 꽃(민들레·은방울꽃·라일락 등), 숲 풀, 늪 수련, 기본 버섯을 쓴다(`worldgen/ModBiomes.java:67-79`). — 크기 작음 — 문서 기록 없음.

~~**Magical Forest Pech 무리 크기**~~ — 고침(2026-12-14): 1~2. 옛 설명: 동작 다름 — TC4 바이옴 목록의 Pech는 (10, 1~2)이다(`biomes/BiomeGenMagicalForest.java:44`). 우리는 (10, 1~1)이다(`worldgen/ModBiomes.java:94`). 전역 추가분(10, 1)은 둘 다 같다. — 크기 작음 — 문서 기록 있음(1275행. 단 무리 크기는 언급이 없다).

~~**Eerie 잎 색**(`BiomeGenEerie.getBiomeFoliageColor`)~~ — 고침(2026-12-15): 잎 색 0x405340. 옛 설명: 그림 다름 — TC4 잎 색은 4215616 = 0x405340이다(`biomes/BiomeGenEerie.java:51`). 우리는 풀 색과 같은 0x404840을 쓴다(`worldgen/ModBiomes.java:117`). — 크기 작음 — 문서 기록 없음(888행에 "풀과 잎 0x404840"으로 잘못 적혀 있다).

~~**End의 광석·노드**~~ — 고침(2026-12-15): `has_ores`·`has_nodes`에서 End를 뺐다. 옛 설명: 동작 다름 — TC4 `worldGeneration`은 dim −1이면 네더, dim 1이면 아무것도 하지 않는다(`ThaumcraftWorldGenerator.java:98-101`). 우리 `has_ores`·`has_nodes`에는 `#minecraft:is_end`가 들어 있어 End에 들판 노드가 생긴다. 광석은 돌이 없어 사실상 생기지 않는다(`datagen/ModBiomeTagsProvider.java:38-44`). — 크기 작음 — 문서 기록 없음(1271행이 "오버월드·엔드"를 원본으로 적었다).

~~**Angry Zombie가 나는 바이옴**(`ConfigEntities.initEntitySpawns`)~~ — 고침(2026-12-14): 숲·평원·타이가·정글. 옛 설명: 동작 다름 — TC4는 `WorldChunkManager.allowedBiomes`에 넣는다. Forge 1.7.10 기본값은 forest·plains·taiga·taigaHills·forestHills·jungle·jungleHills다(`config/ConfigEntities.java:158-165`). 우리 `has_angry_zombies`는 숲·타이가·언덕·사바나 태그, 평원·늪·사막·눈 평원·Ice Spikes·Magical Forest이고 정글이 없다(`datagen/ModBiomeTagsProvider.java:53-58`). Halloween Fire Bat도 같은 목록을 따른다. — 크기 작음 — 문서 기록 없음(1275행 "Magical Forest에도"는 TC5 기준). Forge 목록은 확인 못 함(소스 밖).

~~**Eldritch 바이옴 사전 갈래**~~ — 고침(2026-12-15): `eldritch`를 `c:is_magical`·`c:is_spooky`·`minecraft:is_end`에 넣어 오라 86, 상 SOUL·VOID. Silverwood 태그에서는 뺐다. 옛 설명: 동작 다름 — TC4는 Eldritch Lands에 MAGICAL·SPOOKY·END를 붙인다. 그래서 바이옴 오라는 (100+80+80)/3=86이고 상은 SOUL·VOID다(`config/Config.java:835`). 우리 `eldritch`는 어느 태그에도 없어 `BiomeLeanings`가 100과 상 없음을 돌려준다(`datagen/ModBiomeTagsProvider.java:62-67`). — 크기 작음 — 문서 기록 없음.

~~**월드 생성 설정**(`Config` World_Generation·World_Regeneration, `addDimBlacklist`·`addBiomeBlacklist`)~~ — 고침(2026-12-15): 켜기·끄기 여섯(`generateAuraNodes`·`generateStructures`·`generateCinnabarOre`·`generateAmberOre`·`generateInfusedStone`·`generateTrees`, 배치 필터 `worldgen/WorldgenSwitch.java`). 차원·바이옴 블랙리스트는 1.21에서 바이옴 태그(`thaumicrekindled:has_nodes`·`has_ores` 등)를 데이터팩으로 바꾸는 것으로 대신한다. ~~남은 것: 이미 만든 청크를 다시 생성하는 regen*·regenKey는 없다.~~ 고침(2026-12-16): `regenKey`와 여섯 가지 `regen*` 설정을 두었다(모두 꺼짐). 청크를 저장할 때 키를 적어 두고, 키 없이 저장된 청크를 불러오면 줄에 넣는다. 그 뒤 차원마다 한 틱에 열 개씩, 켜진 종류만 다시 놓는다(`worldgen/Regeneration`). TC4처럼 토템은 새 땅에만 나온다. 옛 설명: 없음 — TC4에는 genAura·genStructure·genCinnibar·genAmber·genInfusedStone·genTrees 켜기·끄기, regen*·regenKey 재생성, 차원·바이옴 블랙리스트 API가 있다(`config/Config.java:105-119`, `ThaumcraftWorldGenerator.java:72-86`). 우리 설정은 `magicalForestWeight`뿐이다(`ThaumicRekindledConfig.java:20`). — 크기 작음 — 문서 기록 없음.

**Magical Forest 배치**(`TWG.initialize`, `BiomeGenMagicalForest.setHeight`) — 1.21 적응 — TC4는 자체 바이옴으로 WARM·COOL에 무게 5씩 넣고, 높이는 0.2/0.2다(`ThaumcraftWorldGenerator.java:66-67`, `config/Config.java:87`). 우리는 TerraBlender 지역에서 바닐라 Forest 자리만 바꾸고 지역 무게 기본값은 2다(`worldgen/MagicalForestRegion.java:25`, `ThaumicRekindledConfig.java:20`). — 크기 중간 — 문서 기록 있음(893행. 다만 "원본 무게 3"은 TC5 값이고 TC4는 5).

**Deepslate Amber·Cinnabar ore** — 1.21 적응 — TC4에 없는 심층암 변형으로 같은 배치를 쓴다(`worldgen/ModWorldgen.java:112-119`). — 크기 작음 — 문서 기록 있음(1432행).

**Greatwood·Silverwood 바이옴 대응**(`BiomeHandler.getBiomeSupportsGreatwood`, `generateSilverwood`) — 1.21 적응 — TC4의 Forge 갈래 값(FOREST·MAGICAL 1, LUSH 0.5, CONIFEROUS·SAVANNA·PLAINS·SWAMP 0.2)과 숲 언덕을 1.21 바이옴 목록과 세 확률 태그로 옮겼다(`datagen/ModBiomeTagsProvider.java:22-36`, `worldgen/ModWorldgen.java:236-243`). — 크기 작음 — 문서 기록 있음(1272·1283행).

**Eerie 박쥐** — 1.21 적응 — TC4는 creature 목록을 Bat(3, 1)로 바꾼다(`biomes/BiomeGenEerie.java:20-21`). 우리는 Bat이 주변 생물이라 ambient(10, 8)에 둔다(`worldgen/ModBiomes.java:103`). — 크기 작음 — 문서 기록 있음(888행).

## 6. 레시피·연구 대조 (TC4 4.2.3.5 ↔ Thaumic Rekindled)

기준 파일
- TC4: `thaumcraft/common/config/ConfigRecipes.java`(이하 CRc), `ConfigResearch.java`(CRs), `Config.java`, `items/wands/WandManager.java`(WM), `lib/crafting/ArcaneWandRecipe.java`·`ArcaneSceptreRecipe.java`
- 우리: `datagen/ModRecipeProvider.java`(MRP), `datagen/ModResearchProvider.java`(MRsP), 생성물 `src/generated/resources/data/thaumicrekindled/recipe/*.json`(315개), `.../thaumicrekindled/research/*.json`(154개)

### 1. 한 줄 요약

연구는 TC4 201개를 대조했다. 154개는 분류·위치·부모·숨은 부모·형제·플래그·트리거가 같고, 47개는 없다(골렘학 38, 가상 2, Silver Cap 1, 순수·변환 금속 6). 레시피는 우리 315개를 대조했다. 약 274개가 TC4와 같고 약 25개가 다르며, 16개는 TC4에 없는 것이다. 차이 항목은 모두 41개다.
- 상태별: 값 다름 17, 페이지 다름 8, 없음 6, TC5 대체물 3, TC4에 없음 4, 1.21 적응 3.
- 상·복잡도·뒤틀림은 2026-12-13에 이미 대조했으므로 다시 보지 않았다.

### 2. 같은 것

**연구 구조가 같은 것(154).** 기초·마법학·공예·연금술·엘드리치의 모든 우리 연구와 골렘학의 `hungry_chest`가 여기에 든다. 위치·부모·숨은 부모·형제·플래그(round/special/secondary/concealed/hidden/lost/autoUnlock)를 스크립트로 비교했고 차이가 0이었다. 트리거(아이템·엔티티·상)도 같다. `JARBRAIN`만 예외로 아래 3절에 있다.

**비전 레시피(같음).**
- 깃발, 열쇠, 결계 유리·문·압력판, Flux Scrubber.
- 노드: Node Stabilizer, Node Transducer, Vis Relay, Charge Relay.
- Focal Manipulator, Arcane Stone, 포장석, 등(Arcane Lamp), Arcane Spa, Arcane Ear, Mirrored Glass, Bone Bow, Primal Arrow.
- 병: Warded Jar, Void Jar.
- 완드 부품: 캡 전부(제작값 철 1·금 3·구리 2·타우미움 6·공허 9), 막대·지팡이 막대, 포커스 전부, Focus Pouch.
- Deconstruction Table, Arcane Bore 받침, Enchanted Fabric, 로브, Goggles of Revealing.
- 연금 장치: Filter, Essentia Smelter, Alembic, Bellows, 관 계열, Essentia Buffer, Advanced Alchemical Construct(넷), Centrifuge, Crystallizer, Mnemonic Matrix.

**주입 레시피(같음).**
- 주입 마법부여 24가지는 CRc 2340–2607과 상·양·재료·복잡도가 같다.
- 룬 장신구와 룬 강화 증가식, 물약 룬 넷(Strength II, Swiftness II, 긴 Regeneration, 투척 Harming II).
- 요새·공허 갑옷, 투구 장식(fits), 비스 망 장치, Vis Amulet(Primal Charm 둘 + Mixed Crystal Cluster 넷).
- 그 밖의 주입 레시피 전부. 차이는 3절에 따로 적은 원소 도구·원초 지팡이·가면뿐이다.

**도가니(같음).** Sane Soap을 뺀 전부. Void Seed는 `void_metal`이 연다.

**제작대(같음).**
- 나무: Greatwood·Silverwood 판자·계단·반 블록.
- 금속: Thaumium·Void 조각·주괴·블록, Quicksilver 방울, Copper 조각·주괴.
- 꽃·광물: Cinderpearl, Shimmerleaf, 군집.
- 장치·도구: Item Grate, Table, Scribing Tools 셋, Thaumometer, Thaumium·Void 도구와 갑옷.
- 양초: Tallow Candle, 염색, 표백.
- Jar Label 넷, Knowledge Fragment, 기본 완드, Iron Wand Cap, 평범한 장신구 셋.
- Block of Flesh(CRc 3895).
- Triple Meat Treat. 고기 조각 네 종류 중 서로 다른 셋을 쓰므로 TC4의 무형 레시피 넷과 같다.

**화로(같음).**
- 광석: 진사 광석 → Quicksilver, 호박 광석 → Amber.
- 군집: 철·금·진사·구리 군집 → 둘.
- 기타: 균형 조각 → Salis Mundus, Gold Coin → 금 조각(경험치 0).
- Greatwood·Silverwood 통나무 → 숯은 `minecraft:logs_that_burn` 태그로 바닐라 숯 레시피를 탄다.

**복합 구조물 비용(같음).** Infernal Furnace(Ignis·Terra 50), Node in a Jar(원초 70), Advanced Alchemical Furnace(Ignis·Aqua·Ordo 50).

**보너스·군집(같음).**
- Infernal Furnace 보너스: 철 → 철 조각, 금 → 금 조각, 진사 → Quicksilver 방울, 날고기 넷 → 고기 조각.
- 자연 군집 기본 확률 0.2 + 행운×0.075. 원소 곡괭이, Primal Crusher, Arcane Bore 모두 같은 식을 쓴다.

### 3. 차이 목록

#### 공통(연구 시스템)

- ~~**연구 페이지 전반**~~ — 고침(2026-12-14): TC4 `setPages` 순서를 연구마다 옮겼다(글 여러 장, `gate`가 걸린 글, 사이사이 레시피, 여러 레시피를 1초마다 바꿔 보이는 페이지). 글 51개 연구 141장을 우리 말로 다시 썼고, 한 장을 넘던 긴 글 넷은 줄였다. TC4 글 속 그림(`<IMG>`)도 고침(2026-12-15): 같은 쪽 같은 자리에 같은 그림을 그리고, 넘치는 글은 줄였다. Golemancy 코어 쪽 8장은 Golemancy와 함께 한다. Runic Augmentation과 Sceptre는 TC4가 여러 레시피를 돌려 보였지만 우리는 레시피가 하나라 한 장이다. 옛 설명: 페이지 다름 — 우리 `pages()`는 늘 글 1장 → 조립 도면 → 레시피 순서로만 만들고 `gate`를 내보내지 않는다(MRsP `pages()`, ~L640). TC4의 여러 장짜리 글은 한 장으로 줄었다. 예: RESEARCH 12장, PLANTS 6장, VISPOWER 5장, WARDEDARCANA 4장, ASPECTS·NODES·WARP 3장, PECH·ENCHANT·ELDRITCHMAJOR·PRIMPEARL 2장 등(CRs 전반). — 크기 큼 — 문서 기록 없음
- **stub 플래그** — 1.21 적응 — `ResearchEntry.Flags`에 stub이 없다. 대신 요구 상이 비면 노트를 받지 않게 했다(`research/NoteRequests.java:46`). TC4의 setStub 26개는 모두 상이 빈 연구라 동작은 같다(TC4 `ResearchManager.java:161`). — 크기 작음 — 문서 기록 없음

#### 기초 (BASICS)

- **CAP_iron, ROD_wood** — 없음 — TC4는 가상(virtual)·자동 연구로 두어 목록에 그리지 않는다(CRs 기초 블록, `ResearchCategories.java:42`). 우리는 항목이 없고 철 캡·나무 막대가 처음부터 열려 있다. 보이는 차이는 없다. — 크기 작음 — 문서 기록 없음
- ~~**RESTABLE 조립 도면**~~ — 고침(2026-12-14): [빈칸, Scribing Tools, Table, Table] 1×2×2로 맞췄다. 옛 설명: 페이지 다름 — TC4는 1×2×2 [빈칸, 잉크병, 탁자, 탁자]로 두 칸 탁자다(CRs 782 근처). 우리는 1×2×1 [Scribing Tools, 탁자]다(MRsP:672). — 크기 작음 — 문서 기록 있음(PORTING_PLAN 2단계 "Research Table 몸체 두 칸짜리")

#### 마법학 (THAUMATURGY)

- ~~**SCEPTRE 아이콘**~~ — 고침(2026-12-14): Thaumium 마개·Silverwood 막대 셉터로 바꿨다(연구 아이콘이 아이템 구성 요소를 담는다). 옛 설명: 값 다름 — TC4 아이콘은 `sceptre3`(타우미움 캡·은빛나무 셉터)다(CRs:466). 우리는 Primal Charm이다(MRsP 마법학 블록 SCEPTRE 줄). — 크기 작음 — 문서 기록 없음
- ~~**완드 조립 비스 값** — 값 다름 — TC4는 원초 상마다 cc×cr를 받는다(`ArcaneWandRecipe.java:97`). 우리는 0이다(`crafting/ArcaneWandRecipe.java` `cost()` = EMPTY). — 크기 중간 — 문서 기록 있음(PORTING_PLAN:1235)~~ 고침(2026-12-14).
- ~~**셉터 조립 비스 값** — 값 다름 — TC4는 원초 상마다 (cc×cr)×1.5다(`ArcaneSceptreRecipe.java:63,114`). 우리는 ×10이라(`crafting/ArcaneSceptreRecipe.java:33,53`) 약 6.7배 비싸다. — 크기 중간 — 문서 기록 있음(PORTING_PLAN:1238). 다만 문서는 TC5 값인 ×10을 "원본대로"라고 적었다.~~ 고침(2026-12-14).
- **CAP_silver (Silver Wand Cap)** — 없음 — TC4는 은 주괴가 광석 사전에 있을 때만 넣는다. 1.21 바닐라에는 은이 없다. — 크기 작음 — 문서 기록 있음(PORTING_PLAN:1430, 1522)
- ~~**WandRodPrimalStaff 주입 고리 순서**~~ — 고침(2026-12-14): TC4 순서(원시 부적, 흑요석, 얼음, 석영, 원시 부적, 갈대, 블레이즈, 뼈)로 맞췄다. 옛 설명: 값 다름(표시만) — 고리 재료 순서가 CRc:2785와 다르다(MRP:765). 재료와 상은 같다. — 크기 작음 — 문서 기록 없음

#### 공예 (ARTIFICE)

- ~~**ARCANESTONE 페이지**~~ — 고침(2026-12-14): 계단·반 블록 레시피 페이지를 더했다. 옛 설명: 페이지 다름 — TC4의 ArcaneStone3(계단)·ArcaneStone4(반 블록) 레시피 페이지가 없다(CRc:1068,1076). — 크기 작음 — 문서 기록 없음
- ~~**ARCANELAMP 페이지**~~ — 고침(2026-12-14): Arcane Bore를 알아야 보이는 셋째 장을 더했다. 옛 설명: 페이지 다름 — ARCANEBORE를 끝내야 보이는 셋째 장이 없다(CRs:1208 근처). — 크기 작음 — 문서 기록 없음
- ~~**INFUSION 페이지**~~ — 고침(2026-12-14): T, R, R, T, C, T, T, T로 맞췄다. 옛 설명: 페이지 다름 — TC4 순서는 T, R(행렬), R(받침대), T, C(제단), T, T, T다(CRs:929 근처). 우리는 T, C, R, R이다. — 크기 작음 — 문서 기록 없음
- ~~**InfusionMatrix 레시피**~~ — 고침(2026-12-14): Arcane Stone 모서리, 가운데 Ender Pearl로 맞췄다. 옛 설명: TC5 대체물 — TC4는 S = Arcane Stone(cosmeticSolid 6), 가운데 Ender Pearl이다(CRc:1253). 우리는 S = arcane_stone_bricks, 가운데 Nitor다(MRP:699). — 크기 중간 — 문서 기록 없음
- ~~**ArcanePedestal 레시피**~~ — 고침(2026-12-14): `SSS / S / SSS` Arcane Stone, 결과 ×2로 맞췄다. 옛 설명: TC5 대체물 — TC4는 `SSS / S / SSS`(가운데 줄은 가운데 한 칸), 모두 Arcane Stone, 결과 ×2다(CRc:1271). 우리는 반 블록·돌 모양에 결과 ×1이다(MRP:721). — 크기 중간 — 문서 기록 없음
- ~~**주입 제단 만드는 비용** — 값 다름 — TC4는 원초마다 25다(WM:135). 우리는 75다(`InfusionMatrixBlockEntity.java` `formingCost()` ~L255). — 크기 중간 — 문서 기록 없음~~ 고침(2026-12-14).
- ~~**주입 제단 배치**~~ — 고침(2026-12-14): 모서리 기둥 아래층은 Arcane Stone Bricks, 위층은 Arcane Stone으로 본다. 기둥이 서면 각 층이 따로 기억되어 부수거나 무너질 때 TC4처럼 Bricks와 Stone을 따로 돌려준다. 조립 도면도 바꿨다. 옛 설명: 값 다름 — TC4 `fitInfusionAltar`는 모서리 기둥 두 층에 cosmeticSolid 6(Arcane Stone)과 7(Arcane Stone Bricks)을 따로 본다(WM:161–163). 우리는 두 층 모두 ARCANE_STONE이다(`InfusionMatrixBlockEntity.java:126`). — 크기 중간 — 문서 기록 없음
- ~~**PrimalCharm 레시피**~~ — 고침(2026-12-14): 유형 `123 / ISI / 456`, 금 주괴 둘로 맞췄다. 옛 설명: 값 다름 — TC4는 유형 `123 / ISI / 456`에 금 주괴 둘이다(CRc:775). 우리는 무형에 금 주괴 하나다(MRP:364). — 크기 중간 — 문서 기록 없음
- ~~**Levitator 레시피**~~ — 고침(2026-12-14): Greatwood Planks 전용으로 맞췄다. 옛 설명: 값 다름 — TC4는 Greatwood Planks 전용이다(CRc:1159). 우리는 `#planks` 아무것이다(MRP:428). — 크기 작음 — 문서 기록 없음
- ~~**Elemental 도구 다섯**~~ — 고침(2026-12-14): 고리 마지막 재료를 Greatwood Log로 맞췄다. 옛 설명: 값 다름 — TC4 주입 고리 마지막 재료는 Greatwood Log다(CRc:3229, 3246 등). 우리는 greatwood_planks다(MRP:902–910). — 크기 작음 — 문서 기록 없음
- ~~**가면 셋 (MaskGrinningDevil/AngryGhost/SippingFiend)**~~ — 고침(2026-12-14): TC4 고리 순서(염료, 철, 가죽, 재료 둘, 철)로 맞췄다. 옛 설명: 값 다름(표시만) — 고리 순서가 다르다(CRc:3638–3676). 재료와 상은 같다. — 크기 작음 — 문서 기록 없음
- ~~**JARBRAIN 아이템 트리거**~~ — 고침(2026-12-14): TC4대로 Quicksilver로 바꿨다. 옛 설명: 값 다름 — TC4는 itemResource:3(Quicksilver)이다(CRs:1399 근처, TC4 쪽 실수일 가능성). 우리는 Zombie Brain이다. — 크기 작음 — 문서 기록 없음

#### 연금술 (ALCHEMY)

- ~~**CRUCIBLE 페이지**~~ — 고침(2026-12-14): 화로 페이지(균형 조각 → Salis Mundus)를 더했다. 옛 설명: 페이지 다름 — 마지막 장인 화로 페이지(균형 조각 → Salis Mundus)가 없다(CRs:1550 근처). — 크기 작음 — 문서 기록 없음
- ~~**JARLABEL 페이지**~~ — 고침(2026-12-14): TC4 순서로 Warded Jar, Jar Label, 상마다 라벨 쓰기(1초마다 상을 바꿔 보인다), 라벨 지우기 페이지를 놓았다. 라벨 특수 레시피를 TC4처럼 쓰기와 지우기 둘로 나눴다. 옛 설명: 페이지 다름 — TC4에는 JarLabel 제작대 페이지, 상마다 라벨을 쓰는 페이지(JarLabel0..n), JarLabelNull 페이지가 있다(CRc:3836–3855). 우리 페이지는 Warded Jar 레시피 하나뿐이다(MRsP:369). 레시피 자체는 `jar_label` 특수 레시피로 있다. — 크기 작음 — 문서 기록 없음
- ~~**AlchemicalConstruct 레시피**~~ — 고침(2026-12-14): `VTF / TWT / FTV`(밸브·관·필터·Greatwood Planks)로 맞췄다. 옛 설명: TC5 대체물 — TC4는 `VTF / TWT / FTV`(밸브·관·필터·Greatwood Planks)다(CRc:2240). 우리는 `IVI / TWT / IVI`에 철 주괴를 쓴다(MRP:585). — 크기 중간 — 문서 기록 없음
- ~~**Thaumatorium 만드는 비용** — 값 다름 — TC4는 Ignis 15·Ordo 30·Aqua 30이다(WM:280). 우리는 50·100·100이다(`block/ThaumatoriumBlock.java` COSTS). — 크기 중간 — 문서 기록 없음~~ 고침(2026-12-14).
- ~~**SaneSoap 촉매**~~ — 고침(2026-12-14): Tallow Block으로 맞췄다. 옛 설명: 값 다름 — TC4 촉매는 Tallow Block(cosmeticSolid 5)이다(CRc:742). 우리는 Block of Flesh다(MRP:1215). — 크기 작음 — 문서 기록 없음
- ~~**Tallow Block 레시피 둘**~~ — 고침(2026-12-14): 블록을 더하고 수지 9 ↔ 블록 레시피를 넣었다. 옛 설명: 없음 — 수지 9 → 블록, 블록 → 수지 9가 없다(CRc:3904, 3907). 블록 자체가 레지스트리에 없다. — 크기 작음 — 문서 기록 없음
- ~~**Infernal Furnace 구리 보너스**~~ — 고침(2026-12-14): 구리 광석과 구리 군집에 구리 조각 보너스를 넣었다. 옛 설명: 없음 — TC4는 oreCopper와 구리 군집에 구리 조각을 보너스로 준다(CRc:4068, 4075). 우리 `bonus()`에는 구리 줄이 없다(`InfernalFurnaceBlockEntity.java:183`). — 크기 작음 — 문서 기록 없음
- ~~**자연 군집 광석별 배수**~~ — 고침(2026-12-14): 금·진사 0.9, 철·구리 1.0을 확률에 곱한다(원소 곡괭이, Primal Crusher, Arcane Bore, 굴착 포커스가 함께 쓴다). 옛 설명: 값 다름 — TC4는 확률에 광석별 배수를 곱한다. 철·구리 1.0, 금·진사 0.9다(`Config.java:658,876–878`, `Utils.findSpecialMiningResult:159`). 우리는 모두 1.0이다(`item/Clusters.java`, `item/tool/NativeClusters.java:21`). — 크기 작음 — 문서 기록 없음
- **PURE/TRANS 주석·은·납 (6)** — 1.21 적응 — TC4도 광석 사전에 있을 때만 넣는다(`Config.java:650–780`). 바닐라 1.21에는 그 금속이 없다. — 크기 작음 — 문서 기록 있음(PORTING_PLAN:1522)
- **Phial·Nitor·Thaumium 재료 태그** — 1.21 적응 — Phial은 일반 유리 대신 `#c:glass_blocks`, Nitor는 dustGlowstone 대신 glowstone_dust 아이템, Thaumium은 철 주괴 아이템 대신 `#c:ingots/iron`을 쓴다(CRc:3961, 도가니 블록). — 크기 작음 — 문서 기록 없음

#### 골렘학 (GOLEMANCY)

- ~~**골렘학 연구 38개와 그 레시피**~~ — 고침(2026-12-15): 연구 38개와 비전·도가니·주입 레시피를 모두 넣었다. 코어 쪽의 강화 쪽(그림 포함)은 그 강화를 알면 나타난다. 옛 설명: 없음 — HUNGRYCHEST만 있다(CRs:2055–2610). 골렘 몸체·코어·강화·Golem Bell·Travel Trunk 등의 비전·도가니·주입 레시피도 모두 없다. — 크기 큼 — 문서 기록 있음(PORTING_PLAN:1522)
- ~~**HungryChest 레시피**~~ — 고침(2026-12-14): 아무 판자로 맞췄다. 옛 설명: 값 다름 — TC4는 아무 판자다(CRc:1798). 우리는 greatwood_planks다(MRP:383). — 크기 작음 — 문서 기록 없음

#### 엘드리치 (ELDRITCH)

- ~~**ADVALCHEMYFURNACE 페이지**~~ — 고침(2026-12-14): T, R, T, C로 맞췄다. 옛 설명: 페이지 다름 — TC4는 T, R, T, C다(CRs:2923 근처). 우리는 T, C, R이다. — 크기 작음 — 문서 기록 없음
- ~~**Oculus(Outer Lands 열쇠 구조) 비용** — 값 다름 — TC4는 원초마다 100이다(WM:539). 우리는 500이다(`block/eldritch/Oculus.java` `EACH`). — 크기 중간 — 문서 기록 없음~~ 고침(2026-12-14).

#### 제작대·장식 (분류 밖)

- ~~**Amber 레시피**~~ — 고침(2026-12-14): TC4 넷(2×2 → 블록, 블록 → 4, 벽돌 → 4, 블록 2×2 → 벽돌 4)으로 맞췄다. 옛 설명: 값 다름 — TC4는 다음과 같다(CRc:3938–3950):
  - Amber 2×2 → 블록 1
  - 블록 → Amber 4
  - 벽돌 → Amber 4
  - 블록 2×2 → 벽돌 4

  우리는 3×3 → 블록, 블록 → 9, 벽돌 2×2 → 블록 4다(MRP:151–153). — 크기 작음 — 문서 기록 있음(PORTING_PLAN:87, "서로 2×2"라고만 적혀 있음)
- ~~**Obsidian Tile**~~ — 고침(2026-12-14): 흑요석 2×2 → 4. 옛 설명: 없음 — 흑요석 2×2 → 4가 없다(CRc:3948). 블록도 없다. — 크기 작음 — 문서 기록 있음(PORTING_PLAN 작은 TC4 맞춤 끝 줄)
- ~~**rotten_flesh_from_block, gold_ingot_from_coins**~~ — 고침(2026-12-14): 둘 다 걷어냈다. 옛 설명: TC4에 없음(우리만 있음) — TC4에는 Block of Flesh와 Gold Coin의 되돌리기 레시피가 없다(CRc:3895). 우리만 있다(MRP:79, 1214). — 크기 작음 — 문서 기록 없음
- ~~**석재 절단기 5개(arcane_stone_bricks·계단·반 블록, ancient_stone 계단·반 블록)**~~ — 고침(2026-12-14): 걷어냈다. Ancient Stone 계단·반 블록의 제작대 레시피도 TC4에 없어 걷어냈다. 옛 설명: TC4에 없음(우리만 있음) — TC4는 blockStairsEldritch를 등록하지만 레시피가 없다(`ConfigBlocks.java:285`). 석재 절단기는 1.21 기능이다. — 크기 작음 — 문서 기록 없음
- ~~**용광로 8개(군집·광석·Salis Mundus 등)**~~ — 고침(2026-12-14): 걷어냈다. 옛 설명: TC4에 없음(우리만 있음) — 1.21 바닐라 관례를 따른다. 결과는 화로와 같다. — 크기 작음 — 문서 기록 없음
- **quicksilver_from_raw_cinnabar_*** — TC4에 없음(우리만 있음) — 원석 아이템이 1.21에 맞춰 새로 생긴 것이라 그 제련·되돌리기도 우리에게만 있다. — 크기 작음 — 문서 기록 없음

#### 묶음 7에서 글을 쓰며 찾은 것 (TC4 글 기준, TC4 코드로는 아직 확인 못 함)

TC4 연구 글에는 있는데 우리 코드에는 없는 동작이다. 글에는 우리 코드대로 적었다. 고치기 전에 TC4 코드에서 확인해야 한다.
- ~~Research: 처음 시작할 때 원초 연구 점수를 조금 받는다. 섞어서 아무것도 안 되는 조합도 두 상을 쓴다(우리는 받지 않고 점수도 안 든다).~~ 고침(2026-12-15): 첫 접속에 원초마다 15~19점(`ResearchManager`), 실패한 섞기도 두 점을 쓴다(`PacketAspectCombinationToServer`).
- ~~Essentia Mirror: 불안정이 쌓이면 아이템이 늦게 나온다(우리는 불안정을 세기만 하고 쓰지 않는다).~~ 고침(2026-12-15): Magic Mirror의 일이다. 불안정 50마다 `(불안정/50)²` 틱 간격으로 내보낸다(`TileMirror`).
- ~~Infernal Furnace: Ignis 에센시아로도 빨라진다(우리는 비스 중계기의 불 비스만).~~ 틀린 기록: 묶음 12에서 Nozzle로 이미 넣었다.
- ~~Pickaxe of the Core: 웅크리면 힘이 꺼진다.~~ 다시 확인(2026-12-15): 이미 같다.
- ~~Crucible: 웅크리고 완드로 치면 비운다.~~ 고침(2026-12-15): `spillRemnants`대로 물·상을 쏟고 두 점마다 플럭스를 흘린다.
- ~~Advanced Alchemical Furnace: 원시 진주가 조립 뒤에도 남는다. 알렘빅은 다섯까지 쌓는다.~~ 다시 확인(2026-12-15): 이미 같다.
- ~~Bellows: Infernal Furnace의 플럭스를 줄인다.~~ 다시 확인(2026-12-15): 이미 같다.
- ~~관의 흡입·막힘·밸브 완드 돌리기와 Research Table 두 칸은 8번 묶음에서 다룬다. 고친 뒤 그 연구 글도 바꿔야 한다.~~ 고침(2026-12-14): 묶음 8에서 고치고 관·Buffer·Filter·Research Table·Table·Levitator 글을 새로 썼다.

### 확인 못 함

- 순서만 다르다고 적은 원초 지팡이와 가면의 주입 고리: 확인함(2026-12-15). 놓는 자리에는 영향이 없지만, TC4는 레시피 순서대로 받침대에서 가져가고 빠진 것의 추가 에센시아 확률이 `1/(1+순서)`라 순서가 결과에 영향을 준다. 우리도 이제 레시피 순서대로 가져가며, 두 고리 순서는 이미 TC4대로 맞춰 두었다.
- ~~TC4 `fitInfusionAltar`에서 6과 7이 어느 층에 오는지는 이전 대조 결과를 그대로 옮겼다(WM:161–175).~~ 확인(2026-12-16): 아래가 7(Arcane Stone Bricks), 위가 6(Arcane Stone Block)으로 같다. 다른 것이 하나 있었다. TC4는 Runic Matrix 둘레 여덟 칸도 비어 있어야 만든다. 고침(`InfusionMatrixBlockEntity.clear`).

## 7. 상(Aspect)과 게임 체계 감사 — TC4 4.2.3.5 대 Thaumic Rekindled

경로 약칭: TC4 = `thaumref/tc4/src/thaumcraft/`, 우리 = `src/main/java/me/moonscenty/thaumicrekindled/`, 계획 = `docs/PORTING_PLAN.md`.

### 한 줄 요약

63개를 비교했다. 34개는 같고 29개는 다르다. 다른 것의 상태별 수는 다음과 같다.

| 상태 | 수 |
|---|---|
| 없음 | 9 |
| 동작 다름 | 8 |
| 값 다름 | 5 |
| TC4에 없음(우리만 있음) | 3 |
| 1.21 적응 | 4 |
| TC5 대체물 | 0 |

가장 큰 차이는 두 가지다.
- ConfigAspects의 complex tag(레시피에서 얻은 값 + 적어 둔 값)를 우리는 적어 둔 값만으로 처리한다.
- ~~Wizard·Banker 주민과 그 거래가 통째로 없다.~~ (2026-12-14 묶음 5에서 고침)

### 같은 것

- **48개 aspect**: 이름, 색, 구성 요소, blend, 등록 순서가 모두 `api/aspects/Aspect.java`와 같다(우리 `registry/ModAspects.java`). 영어 설명 48개도 TC4 lang의 `tc.aspect.*`와 같다.
- **registerObjectTag(OT) 항목**: 하나씩 대조했고 모두 같다. 광석, 주괴, 너깃, 식물, 음식, 음반, 머리, 사슬 갑옷, 양동이, 결정 덩이, 파편, Infused Stone, 오염 블록, 원목, 묘목, eldritch 블록, cultist 갑옷, Eldritch Object, loot bag, Gold Coin 등이다.
- **레시피 유도 규칙**(`aspect/Aspects.java`, ThaumcraftCraftingManager 대조)
  - 순서: 도가니(촉매 + floor(√양/개수)) → arcane(마지막 일치) → infusion → 일반 조합(가장 작은 것).
  - 손실 ×0.75, 상한 64.
- **getBonusTags**(`aspect/AspectBonuses.java`): 갑옷, 검(재질 피해 + 1), 활, 곡괭이, 도구, 괭이·가위, 마법부여, 물약, 지팡이 모두 같다.
- **Entity aspects**: TC4 `registerEntityAspects`의 81줄과 같다. Pech 종류별 own aspect(`entity/Pech.java:221`)와 Wisp(`entity/Wisp.java:114`)도 같다.
- **스캔 규칙**
  - 한 번만 스캔된다.
  - 부모 aspect를 모르면 실패한다.
  - 새 aspect는 +2를 준다.
  - pool이 100 이상이면 √, 125 이상이면 1을 준다.
- **Research note 생성**(`research/NoteGeneration.java`, ResearchManager.createNote 대조)
  - 반지름 1 + min(3, complexity).
  - 지우는 칸은 complexity×2이고, complexity가 1 이하면 지우지 않는다.
- **Knowledge Fragment 사용**: 원시 aspect마다 pool +1~2(`item/KnowledgeFragmentItem.java:32`, ItemResource meta 9 대조).
- **효과 이름**: Taint Poison, Flux Flu, Flux Phage, Unnatural Hunger, Warp Ward, Deadly Gaze, Blurred Vision, Sun Scorned, Thaumarhia. 모두 TC4 lang의 `potion.*` 문자열과 같다.
  - 계획은 "Vis Exhaustion은 지금 TC5 이름인 Flux Flu로 둔다"라고 적었다. 그런데 TC4 4.2.3.5 lang도 `potion.visexhaust=Flux Flu`라서 TC5 대체물이 아니다. 계획 문구만 틀렸다.
- **효과 동작**
  - Flux Taint: 색 0x663377, 주기 40>>amp.
  - Vis Exhaust: 0x664477.
  - Infectious Vis Exhaust: 0x665577, 40틱마다 반경 4로 옮긴다.
  - Unnatural Hunger, Sun Scorned의 효과.
  - Thaumarhia: 20틱마다 1/15 확률로 Flux Goo.
- **Deadly Gaze, Blurred Vision 셰이더**: TC4 desaturatetc, blurtc와 같다.
- **Warp**
  - 사건 사다리의 문턱과 지속 시간, 장비 warp를 total에 더하는 방식, mask 완화 2 + r(4).
  - 소환 배치와 상한(guardian 8, spider 50), Deadly Gaze, 먹으면 hunger 치료.
  - epiphany 10/25/50, grantResearch.
  - Purifying Fluid의 Warp Ward `min(32000, 200000/√perm)`, Sanity Soap 확률.
- **Haste, Repair**: weight 3/2, 최대 레벨 3/2, 비용, Unbreaking과 배타, 적용 대상, IRepairable 목록, 40틱 주기, 비용 √(primal×2)×level.
  - TC4에는 Frugal, Potency, WandFortune 클래스가 있지만 등록하지 않으므로 우리에게도 없는 것이 맞다.
- **Vis 할인 수치**(`item/VisDiscount.java`)
  - Goggles 5, Harness 5(Air)/2, robe 2/2/1, Void Robe 5, Cultist Robe 1, Cultist Boots 1, Cultist Plate 0.
  - exhaustion은 레벨마다 −10, 바닥값 0.1, sceptre −0.1, frugal /10.
- **Wand dial HUD**(`client/WandDial.java`): renderCastingWandHud와 같다. `wand_dial_bottom` 설정도 있다.
- **Loot bag**(`item/LootBagItem.java`, ItemLootBag, Utils.generateLoot, Config 526–581 대조)
  - 열면 8~12개가 나오고 coins 소리가 난다.
  - 장비 확률은 0.025×rarity이고, genGear 품질 사다리가 같다.
  - 품목 가중치(coin 2500/2250/2000 등)와 물약 가중치(보통 1, 강화 2, 연장 3)가 같다.
  - 책 마법부여 공식이 같다.
- **상자 전리품 목록**(`item/ChestLoot.java`, Config 586–646)
  - 품목: common(bag 0, Thaumium Ingot, Amber), uncommon(bag 1, mundane 셋, Knowledge Fragment), rare(bag 2, Thaumonomicon, Thaumium 도구, Runic Ring 0, Apprentice Ring 6개, Vis Stone).
  - 요새 서재는 Fragment 3–6, 마을 대장간은 Thaumium Ingot 1–3.
- **몹 드롭**(EventHandlerEntity.livingDrops)
  - champion: XP 5–7 + loot bag, rarity min(2,(r9+looting)/5)(`entity/Champions.java:306`).
  - Zombie Brain: Brainy Zombie 제외, 10% + looting(`entity/ZombieBrains.java`).
  - 주민이 죽으면 coin(`entity/VillagerCoins.java`).
  - dissolve로 죽으면 crystal(`block/eldritch/LiquidDeathBlock.java:41`).
- **소리 64개**: 양쪽 이름이 같다.
- **키**: H, G는 같다.

### 차이 목록

1. ~~**ConfigAspects complex tag(CT)의 레시피 유도분** — 값 다름~~ 고침(2026-12-14): 새 데이터 맵 `thaumicrekindled:aspect_rules`(`aspect/AspectRule.java`)가 "레시피 유도 + 더할 값"과 "다른 항목 값에서 더하고 빼기"(`new AspectList(new ItemStack(x))`)를 담는다. Redstone Torch와 Stone Pressure Plate는 순서 특이점대로 적은 값 없이 유도값만 쓴다. 아래 표의 유도값은 우리 레시피 유도 규칙을 따른다.
   - TC4: `registerComplexObjectTag`는 레시피에서 얻은 값에 적어 둔 값을 더한다.
   - 우리: 데이터 맵에 값이 있으면(빈 `{}`도) 유도를 아예 하지 않는다(`aspect/Aspects.java:82-85`). 그래서 TC4가 CT로 적은 모든 항목에 적어 둔 값만 남는다(`datagen/ModDataMapProvider.java:125-127, 216-218, 250, 254` 등).
   - TC4의 순서 의존 특이점도 빠졌다. CT 줄 이전에 재료로 쓰여 유도값이 먼저 등록된 항목은 유도값만 남는다(redstone torch, stone pressure plate).
   - 아래 표를 보라. "계산값"은 TC4 레시피로 손으로 계산한 값이다.
   - 크기: 큼. 문서 기록: 없음.

   | 항목 | TC4 | 우리 |
   |---|---|---|
   | Sandstone | Earth 3, Entropy 3 | 없음(빈 항목) |
   | Chiseled Sandstone | Earth 2, Entropy 3, Magic 1 | Magic 1 |
   | Cut Sandstone | Earth 2, Entropy 3, Order 1 | Order 1 |
   | Melon Block | Crop 2, Hunger 6 | Crop 2 |
   | Book / Enchanted Book | Mind 5, Cloth 1 | Mind 3 |
   | Bookshelf | Mind 12, Tree 4, Cloth 2 | Mind 8 |
   | Thaumonomicon | Mind 12, Tree 4, Cloth 2, Magic 2 | Mind 8, Magic 2 |
   | Crafting Table | Tree 3, Tool 1 | Tool 1 |
   | Arcane Workbench | Tree 3, Tool 1, Craft 4 | 적은 값만 |
   | Research Table | Tree 3, Tool 1, Mind 4 | 적은 값만 |
   | Redstone Torch | Energy 1만(순서 특이점) | Mech 2 |
   | Stone Pressure Plate | Earth 3만(순서 특이점) | Mech 1, Senses 1 |
   | Eye of Ender (계산값) | Senses 4, Eldritch 3, Travel 3, Magic 1 | 적은 값만 |
   | Chest (계산값) | Void 4, Tree 6 | Void 4 |
   | Golden Apple (계산값) | Magic 2, Heal 4, Metal 18, Greed 12, Crop 1 | 적은 값만 |
   | Ench. Golden Apple (계산값) | Metal 64, Greed 64, Crop 1, Magic 4, Heal 8 | 적은 값만 |
   | Mushroom Stew (계산값) | Hunger 4, Plant 1, Darkness 1 | 적은 값만 |
   | Minecart / Iron Door (계산값) | + Metal 15 / + Metal 18 | 적은 값만 |
   | Wooden Door / Boat / Fence Gate (계산값) | + Tree 4 / + Tree 3 / + Tree 4 | 적은 값만 |
   | Flint and Steel / Fishing Rod (계산값) | + Metal 3 / + Tree 2, Beast 1, Cloth 1 | 적은 값만 |
   | Brewing Stand (계산값) | + Fire 3, Magic 1, Earth 2, Entropy 2 | 적은 값만 |
   | Rail / Detector / Powered / Activator (계산값) | Metal 2, Travel 1 / + Metal 3 / Mech 1, Energy 1, Metal 2, Greed 1 / Mech 2, Metal 3 | 적은 값만 |
   | Light / Heavy Weighted Plate (계산값) | + Metal 4, Greed 3 / + Metal 6 | 적은 값만 |
   | Piston (계산값) | + Tree 2, Earth 3, Entropy 3, Metal 3, Energy 1 | 적은 값만 |
   | Sticky Piston (계산값) | Mech 3, Motion 7, Tree 1, Earth 2, Entropy 2, Metal 2, Slime 1 | 적은 값만 |
   | Jukebox / Note Block (계산값) | + Tree 6, Crystal 3, Greed 3 / + Tree 6, Energy 1 | 적은 값만 |
   | Trapdoor / Furnace (계산값) | + Tree 2 / + Earth 6, Entropy 6 | 적은 값만 |
   | Enchanting Table (계산값) | + Mind 1, Crystal 6, Greed 6, Earth 6, Fire 6, Darkness 3 | 적은 값만 |
   | Clock (계산값) | + Metal 9, Greed 6, Energy 1 | 적은 값만 |
   | Beacon (계산값) | Aura 2, Magic 8, Exchange 2, Crystal 3, Eldritch 6, Order 6, Light 6, Earth 4, Fire 4, Darkness 2 | 적은 값만 |
   | Carrot on a Stick / Flower Pot / Golden Carrot (계산값) | + Tree 1 / + Earth 2, Fire 2 / + Metal 6 | 적은 값만 |
   | Ender Chest (계산값) | Exchange 2, Travel 4, Void 4, Earth 12, Fire 12, Darkness 6, Eldritch 2 | 적은 값만 |
   | Hopper (계산값) | Mech 1, Exchange 1, Void 4, Metal 15, Tree 4 | 적은 값만 |
   | Dropper / Dispenser (계산값) | + Earth 5, Entropy 5, Energy 1 / + Earth 5, Entropy 5, Tree 1, Beast 1, Cloth 1, Energy 1 | 적은 값만 |
   | Daylight Detector (계산값) | + Crystal 4, Energy 2, Tree 2 | 적은 값만 |
   | Stone Button / Wooden Pressure Plate (계산값) | + Earth 1 / + Tree 1 | 적은 값만 |
   | Triple Meat Treat, Primal Arrow, Goggles, Arcane Ear | CT(유도분 있음) | 확인(2026-12-16): 손 계산과 같다 |

   - Paper, Arrow, Glass Bottle, Bowl, Lever, Wooden Button은 유도분이 0이라 같다.
   - 1.7.10에만 있는 것(켜진 redstone ore, 철·금 가루, 불·물·용암·포털 블록, 켜진 화로)은 1.21 적응으로 보고 뺐다.
   - ~~`blockCosmeticSolid` meta 0(Earth 4, Darkness 2, Eldritch 2)과 Taint Fibres meta 1–4: 확인 못 함.~~ 확인(2026-12-16): 같다(`ModDataMapProvider`, `TaintFibreBlock.grownAspects`).
   - 고침(2026-12-16): 위 네 아이템을 TC4 식으로 손 계산하다가 상 줄이기 규칙이 다른 것을 찾았다. TC4는 상을 여섯 개로 줄이는 `cullTags`를 `getBonusTags`, 곧 마지막 표시 단계에서만 쓴다. 재료 값은 줄이지 않은 채로 다음 레시피에 넘긴다. 우리는 재료 값과 도가니·아케인·주입 유도 결과마다 줄였고, 가중치도 TC5 식(1.1^깊이)이었다. 이제 마지막에만 줄인다. 가중치는 TC4 식이다: 원초 ×0.9, 원초가 아닌 구성 상마다 ×1.1, 그 아래 원초가 아닌 상마다 ×1.05. 64 상한은 TC4 `capAspects`처럼 레시피로 유도한 값에만 둔다. 그 결과 Goggles of Revealing은 Tutamen 대신 Bestia 3을 갖는다. 같은 대조에서 Wand가 특수 레시피 `arcane_wand`의 값(원초마다 3)을 받던 것도 고쳤다. TC4 `ArcaneWandRecipe`·`ArcaneSceptreRecipe`는 결과가 null이라 유도에 쓰이지 않는다.

2. ~~**Charged Creeper의 entity aspect** — 없음~~ 고침(2026-12-15): 충전된 creeper는 Herba 3, Ignis 3, Potentia 3을 따로 갖는다(`aspect/Aspects.java`).
   - TC4: NBT `powered` 조건으로 Plant 3, Fire 3, Potentia 3을 준다.
   - 우리: 스캔 키에서만 구분하고(`research/Scanning.java:92`) aspect는 일반 creeper와 같다.
   - 크기: 작음. 문서 기록: 없음.
3. ~~**Player 스캔** — 없음~~ 고침(2026-12-15): `Aspects.ofPlayer`가 Humanus 4에 "player_이름"의 hashCode를 씨드로 고른 상 셋을 4씩 더한다. azanor·direwolf20·pahimar의 몫도 TC4대로다.
   - TC4 ScanManager: Man 4에 플레이어 이름을 씨드로 고른 aspect 셋을 각 4씩 더한다.
   - 우리: 데이터 맵에 player가 없어 `Aspects.of`가 빈 목록을 돌려주고(`aspect/Aspects.java:71-79`), "nothing" 메시지가 나온다.
   - 크기: 작음. 문서 기록: 없음.
4. ~~**Golem entity tag**~~ — 고침(2026-12-15): 공기 2·땅 2·마법 2. 옛 설명: 없음. Golem 엔티티가 없다. 크기: 중간. 문서 기록: 있음(golemancy 미해결).
5. ~~**TaintSpore, TaintSwarmer entity tag** — 없음~~ 고침(2026-12-15): 이미 있다(Taint 2·Air 2, `ModDataMapProvider`). 옛 설명: 엔티티가 없다(TC4 ConfigEntities 133–135). 크기: 작음. 문서 기록: 확인 못 함.
6. ~~**재료 유도 시 bonus 포함** — 동작 다름~~ 고침(2026-12-15): 유도용 값(`RAW`)과 보너스를 더한 값(`CACHE`)을 나눠, 레시피에는 보너스 없는 값만 넘긴다. splash 물약의 Entropy 2는 효과가 있을 때만 준다.
   - TC4: 재료의 getObjectTags만 쓴다.
   - 우리: 캐시에 bonus를 적용한 값을 넣고 그것을 재료값으로 다시 쓴다(`aspect/Aspects.java:66`).
   - 또 splash 물약은 늘 Entropy 2를 받는다(TC4와 사소한 차이).
   - 크기: 작음. 문서 기록: 없음.
7. ~~**효과 색 6개** — 값 다름~~ 고침(2026-12-15): 여섯 다 TC4 값이다. 옛 설명: TC4 Config 282–348 대 우리 `player/effect/ModEffects.java`. 크기: 작음. 문서 기록: 없음.

   | 효과 | TC4 | 우리 |
   |---|---|---|
   | Unnatural Hunger | 0x446633 | 0x6A3A1A |
   | Warp Ward | 0xE0F2F7 | 0xFFD700 |
   | Deadly Gaze | 0x664433 | 0x901020 |
   | Blurred Vision | 0x808080 | 0x505060 |
   | Sun Scorned | 0xF8D86A | 0xE0A020 |
   | Thaumarhia | 0x664477 | 0x7030A0 |

8. ~~**Taint Poison 피해원** — 동작 다름~~ 고침(2026-12-14): 피해 종류 `thaumicrekindled:taint`(방어 무시, 마녀 저항)와 우리 사망 문구.
   - TC4: `DamageSourceThaumcraft.taint`(방어 무시, 마법). 사망 문구는 "was corrupted by Taint"이다.
   - 우리: vanilla magic 피해를 쓴다(`player/effect/TaintPoisonEffect.java`). 그래서 사망 문구가 다르다.
   - 크기: 작음. 문서 기록: 없음.
9. ~~**Unnatural Hunger, Sun Scorned 셰이더** — 동작 다름~~ 고침(2026-12-15): Unnatural Hunger는 알파를 지키는 자체 패스, Sun Scorned는 HSL 색 패스와 bloom 패스 둘이다. 셰이더는 TC4 계산을 따라 GLSL 150으로 새로 썼다.
   - TC4: Unnatural Hunger는 자체 `color_convolve2`를 쓰고, Sun Scorned는 `bloomColor`와 `bloom2` 두 패스를 쓴다.
   - 우리: Unnatural Hunger는 vanilla `color_convolve`를 쓰고, Sun Scorned는 자체 패스 하나다(`assets/thaumicrekindled/shaders/post`).
   - 크기: 작음. 문서 기록: 없음.
10. ~~**Warp counter 감소에서 장비를 뺌** — 동작 다름~~ 고침(2026-12-14).
    - TC4 WarpEvents.java:48: 감소량은 `max(5, √counter·2)`이고 장비를 쓰지 않는다.
    - 우리 `player/WarpHandler.java:204-206`: `max(5, √counter·2 − gear·2)`이므로 장비가 있으면 사건이 더 자주 난다.
    - 크기: 중간. 문서 기록: 없음.
11. ~~**Warp 사건 문구** — 값 다름~~ 고침(2026-12-15): 문구를 TC4 `warp.text` 번호 1–15에 맞추고 뜻을 우리 말로 새로 썼다. 사건마다 TC4와 같은 번호를 낸다(안개 6, 거미 7, 두통 8, 비밀 3). 옛 설명:
    - 우리 `warp.thaumicrekindled.text.0-15`는 새로 지은 영어 문장이다. TC4 `warp.text.1-15`를 쓰지 않고, 사건과 문구의 대응도 다르다.
    - TC4 대응: 1–4→3, 9–12→11, 13–16→1, 17–20→15, 21–24→2, 25–28→12, mist→6, 37–40→5, 41–44→9, 45–48→1, 49–52→10, 53–56→4, spiders→7, 61–64→13, 76→14, 77–80→2, 81–84→3.
    - 크기: 중간. 문서 기록: 없음.
12. ~~**Warp 증감 알림 경로** — 동작 다름~~ 고침(2026-12-15): 화면 알림으로 보낸다. 얻으면 세 종류 모두, 잃으면 sticky만 알린다. 영구·sticky를 얻을 때 `whispers` 소리. 옛 설명:
    - TC4: PlayerNotifications(화면 알림)로 보낸다. (옛 기록의 "영구 warp 획득 문구는 보내지 않는다"는 틀렸다. `PacketWarpMessage` type 0은 얻을 때 알린다. 알리지 않는 것은 영구·일시 warp를 잃을 때다.)
    - 우리: 채팅으로 보내고 영구 warp 획득도 보낸다.
    - 크기: 작음. 문서 기록: 있음(계획 1031).
13. ~~**PlayerNotifications 체계와 GuiResearchPopup** — 없음~~ 고침(2026-12-15): `client/Notifications.java`(오른쪽 아래 줄, 맨 오래된 줄부터 사라짐, 새 줄의 반짝임, aspect 아이콘, 책으로 날아가는 aspect)와 `client/ResearchPopup.java`(왼쪽 위에서 3초 내려오는 배너, 화면 위에도 그림, 책이 그 연구 자리에서 열림). 연구 점수(스캔·조합·Deconstruction Table·Mana Bean·Knowledge Fragment·뒤틀림), aspect 발견(`random.orb`), 단서(`learn`), 스캔 실패 문구가 이리로 간다. Research Table 화면에도 알림을 그린다. Thaumometer는 이미 읽은 것을 아예 스캔하지 않는다. 옛 설명:
    - TC4: aspect 아이콘이 붙은 화면 알림, `random.orb` 소리, 연구 완료 팝업.
    - 우리: 채팅(`research/Scanning.java`의 `say`)과 vanilla advancement 틀의 toast(`client/ResearchToast.java`)를 쓴다.
    - 크기: 중간. 문서 기록: 일부(toast만, 계획 1346).
14. ~~**WARPS_WHEN_MADE 태그** — 값 다름~~ 고침(2026-12-15): Primal Staff 막대를 넣었다. Golem placer meta 4(살덩이 골렘)도 넣었다.
    - Primal Staff rod(TC4 itemWandRod meta 100, warp 1)가 빠졌다(`datagen/ModItemTagsProvider.java:41`).
    - Golem placer meta 4는 golemancy 대기 중이다.
    - 크기: 작음. 문서 기록: 없음(golem 쪽만 있음).
15. ~~**Thaumatorium 제작 warp** — 동작 다름~~ 고침(2026-12-15): TC4 recipePlayer처럼 레시피를 고른 사람을 기억해 두고(`choosers`), 만들 때 그 사람에게 CraftWarp를 부른다.
    - TC4: Thaumatorium도 crafting 이벤트를 발생시켜 sticky warp를 준다.
    - 우리: `ThaumatoriumBlockEntity`가 CraftWarp를 부르지 않는다.
    - 크기: 작음. 문서 기록: 없음.
16. ~~**Apprentice Ring 할인** — 값 다름~~ 고침(2026-12-14).
    - TC4 ItemBaubleBlanks: 1%.
    - 우리 `item/bauble/ApprenticeRingItem.java:13`: `OFF = 5`, 곧 5%.
    - 크기: 중간. 문서 기록: 없음.
17. ~~**설정 `wand_dial_bottom`** — 없음~~ 고침(2026-12-15): client `wandDialBottom`. 다이얼을 화면 아래로 내리고 막대 각도의 90도를 뺀다. 옛 설명: dial을 아래에 두는 옵션이다. 크기: 작음. 문서 기록: 없음.
18. ~~**Config 옵션 대부분** — 없음~~ 고침(2026-12-15): TC4에 있고 우리에게 그 기능이 있는 것을 넣었다.
    - common: nodeRarity, specialNodeRarity, biomeTaintSpread(정수, 0이면 땅이 안 번진다), biomeTaintFromFlux, spawn 토글 6개(자연 스폰만 막는다), blueMagicalForest(biome modifier `blue_forest`).
    - server(접속하면 받는다): researchDifficulty, aspectTotalCap, hardModeNodes, wussMode, runicRechargeSpeed·Delay·Cost.
    - client: wandDialBottom, colorBlind, shaders, crooked, glowingTaint.
    - 옛 `taintSpreads`는 fibre 번짐까지 막았지만 TC4에는 그런 옵션이 없어 지웠다.
    - startup(시작할 때 한 번 읽는다): allowMirrors, allowWardedStone. 끄면 해당 연구·레시피가 `thaumicrekindled:config` 조건으로 빠진다. allowWardedStone을 끄면 Arcane Door 15, Arcane Pressure Plate 2, Warded Glass 5 경도로 부서지고 제 아이템을 떨구며, 누구의 완드로도 거둘 수 있다. 서버 값은 접속할 때 보낸다(TC4 `PacketConfig`). 고침(2026-12-15).
    - common: portableHoleBlacklist(기본 iron_door). TC4 API 목록은 블록 태그 `thaumicrekindled:portable_hole_blacklist`다(침대, 문, 피스톤, 엘드리치 블록, Flux Goo·Gas, Infernal Furnace). 고침(2026-12-15).
    - client: notificationDelay(5000), notificationMax(15). 고침(2026-12-15).
    - server: golemDelay(5), golemIgnoreDelay(10000ms), golemChestInteract. client: golemLinkQuality(16, 4 미만이면 선을 그리지 않음). 고침(2026-12-15).
    - 옛 설명:
    - TC4에는 옵션이 약 60개 있다. 우리 `ThaumicRekindledConfig.java`에는 4개뿐이다.
    - 빠진 예: wuss_mode, color_blind, shaders, hard_mode_nodes, node_rarity, special_node_rarity, research_difficulty, aspect_total_cap, 생성·스폰 토글, allow_mirrors, allow_cheat_sheet, allow_warded_stone, glowing_taint, runic 설정, notification delay/max, taint biome weight, blue_magical_forest, biome_taint_from_flux.
    - 이 가운데 상당수는 1.21과 무관하다.
    - 크기: 중간. 문서 기록: 일부(soilToDirt만).
19. ~~**명령어 구조** — 동작 다름~~ 고침(2026-12-15): `/thaumcraft`·`/thaum`·`/tc` 아래에 TC4의 `help`, `research <list|player> <all|reset|연구>`(부모·숨은 부모·형제까지), `aspect <player> <aspect|all> <양>`, `warp <player> <add|set> <양> [PERM|TEMP]`를 두었다. 우리만 있던 하위 명령은 지웠다.
    - TC4: `thaum`/`tc` 아래에 `help`, `research list`, `research <player> <all|reset|key>`, `aspect <player> <aspect|all> <amt>`, `warp <player> <add|set> <amt> [PERM|TEMP]`.
    - 우리 `player/ThaumcraftCommand.java`: 자기 자신만 대상으로 하고 `aspects list/discover/points/forget`, `research list/grant/forget`, `warp get/check/<kind>`를 둔다. 별칭은 `thaumcraft`/`tc`이다.
    - 크기: 작음. 문서 기록: 확인 못 함.
20. ~~**소리 `golemironshoot`, `upgrade`**~~ — 고침(2026-12-15): 둘 다 넣었다. 옛 설명: 없음. golem 소리다. 크기: 작음. 문서 기록: 있음(golemancy 미해결).
21. ~~**소리 `scan`**~~ — 고침(2026-12-15): 지웠다. Thaumometer는 TC4처럼 2틱마다 `cameraticks`를 낸다. 옛 설명: TC4에 없음(우리만 있음)
    - 에셋 없이 Thaumometer 사용을 시작할 때 재생한다(`item/ThaumometerItem.java:38`).
    - TC4는 2틱마다 `cameraticks`를 낸다.
    - 크기: 작음. 문서 기록: 없음.
22. ~~**소리 `poof`**~~ — 고침(2026-12-15): 지웠다. TC4가 fizz를 내는 곳(주입 폭발 플럭스 기체 등)은 바닐라 소리를 바로 쓰고, TC4에 소리가 없는 곳(책장, Runic Matrix 깨우기·끝, Thaumatorium 만들기, Equal Trade, Pech Blast)은 소리를 뺐다. 옛 설명: TC4에 없음(우리만 있음). vanilla fizz를 재생한다. 크기: 작음. 문서 기록: 있음.
23. ~~**ScanHintOverlay**~~ — 고침(2026-12-15): 지웠다. 대신 Thaumometer를 쓰는 동안 읽을 것이 남은 대상에 rune 입자를 띄운다(`client/ThaumometerRunes.java`). 옛 설명: TC4에 없음(우리만 있음)
    - 우리 `client/ScanHintOverlay.java`는 조준한 대상 아래에 "읽을 것 있음/없음" 문구와 진행 막대를 그린다.
    - TC4: 유효한 대상에 rune 입자만 띄운다.
    - 크기: 작음. 문서 기록: 없음.
24. ~~**Thaumometer 시간과 소리** — 동작 다름~~ 고침(2026-12-14): 20틱에 스캔한다. 고침(2026-12-15): 시작할 때의 대상에서 눈을 떼면 그 사용은 끝나지 않고, 2틱마다 `cameraticks`를 낸다.
    - TC4: 사용 25, count ≤ 5에서 완료(약 20틱), 대상이 바뀌면 끊긴다.
    - 우리: `SCAN_TICKS = 30`(`item/ThaumometerItem.java:18`), 성공하면 `learn` 소리.
    - 크기: 작음. 문서 기록: 없음.
25. ~~**Wizard·Banker 주민, 거래, Wizard Tower·Banker Home 구조물** — 없음~~ 고침(2026-12-14): 두 직업(`village/ModProfessions`, 일터 없음, 제자리에서 다시 채움), 거래(`village/VillageTrades`, 레벨마다 목록 전체, 7회), 두 구조물. TC4는 새 거래를 목록 전체에서 하나씩 뽑으므로 레벨마다 같은 목록을 둔다. 번식·알로 난 주민이 무작위로 이 직업이 되는 TC4 동작(`VillagerRegistry.applyRandomTrade`)은 1.21 일터 체계와 맞지 않아 없다. 아래는 옛 설명.
    - TC4 VillageWizardManager: 동전 20–22 → 에메랄드, Knowledge Fragment, Thaumium, Amber, 너깃, 파편, Mana Bean, Bath Salts, Runic Ring, Vis Stone, Apprentice Ring 등.
    - TC4 VillageBankerManager: 동전 ↔ 화살, 양털, 종이, 책, 경험치 병, 발광석, 석탄, 다이아몬드, 철, Thaumium, 안장.
    - TC4 등록: Thaumcraft.java:138–159.
    - 우리 코드에는 주민 직업, POI, 거래가 전혀 없다. 그래서 Gold Coin은 쓸 곳이 Pech뿐이다.
    - 크기: 큼. 문서 기록: 없음.
26. **키 F → V** — 1.21 적응
    - TC4 F는 1.21의 왼손 키와 겹친다(`client/WandKeys.java:24-31`).
    - ~~TC4의 sneak+F focus 해제와 radial menu는 확인 못 함.~~ 고침(2026-12-16, 커밋 `ddd63e55`): 웅크리고 누르면 포커스를 빼고, 그냥 누르면 원형 메뉴를 연다.
    - 크기: 작음. 문서 기록: 없음.
27. ~~**연구 완료 toast** — 1.21 적응~~ 고침(2026-12-15): toast를 걷어내고 TC4 GuiResearchPopup 동작으로 바꿨다. 배경은 1.21 vanilla `toast/advancement` 스프라이트다(TC4가 쓰던 vanilla 업적 배경의 1.21판). 옛 설명: vanilla advancement 틀을 쓴다. 크기: 작음. 문서 기록: 있음(계획 1346).
28. **Advancement 108개** — 1.21 적응. 레시피 해금용이다. TC4에는 achievement가 없다. 크기: 작음. 문서 기록: 확인 못 함.
29. **상자 전리품 가중치** — 1.21 적응
    - TC4 ChestGenHooks: 바닐라 품목과 섞인 가중치.
    - ~~우리: 별도 pool에 NOTHING 90을 넣어 등장 빈도를 흉내 낸다(`item/ChestLoot.java`). 실제 확률이 같은지는 확인 못 함.~~ 고침(2026-12-16): 같지 않았다. 던전 상자에서 TC4 품목이 TC4는 평균 약 2.5개, 우리는 0.35개였다.
    - TC4는 상자마다 정해진 횟수만큼 바닐라와 TC4가 섞인 한 목록에서 뽑는다.
    - 이제 우리 pool도 그 횟수만큼 뽑는다(던전 8, 피라미드 2~6, 폐광 3~6, 요새 복도 2~3, 교차로·서재 1~4, 대장간 3~8). 빈 항목의 무게는 그 상자에 있던 1.7.10 바닐라 가중치의 합이다(Forge 마법 책 포함, 던전 108 등). 그래서 상자당 기대 개수가 TC4와 같다.
    - 서재의 Knowledge Fragment(20, 3~6)와 대장간의 Thaumium Ingot(10, 1~3)도 같은 목록에 넣었다. 1.21의 대장간 상자 셋(무기·도구·갑옷)에 모두 넣는다.
    - 희귀 품목의 Vis Stone은 TC4처럼 시작할 때 한 번 정한, 원초마다 0~4비스가 든 것이다.
    - 1.7.10 바닐라 가중치는 참고 자료에 1.7.10 바닐라 소스가 없어서 알려진 값을 옮겼다. 게임에서 확인할 항목으로 남긴다.
    - 크기: 작음. 문서 기록: 없음.

### 확인 못 함 (요약)

- ~~CT 항목 중 Triple Meat Treat, Primal Arrow, Goggles, Arcane Ear의 유도값.~~ 확인(2026-12-16).
- ~~`blockCosmeticSolid` meta 0과 Taint Fibres meta 1–4.~~ 확인(2026-12-16).
- ~~Aspect 툴팁과 Goggles 표시의 세부 규칙, Sanity Checker HUD의 픽셀 위치.~~ 확인(2026-12-16): 상 툴팁은 TC4처럼 Shift(설정으로 반대)와 스캔한 아이템일 때만, 마우스 +9·−34에 뜬다. Sanity Checker HUD는 띠 위치·색·넘침 표시까지 같다. Goggles 표시는 줄 나눔·크기 변화·방향이 같고, 아이콘 밝기만 TC4의 220으로 맞췄다. TC4의 `blockTags` 갈래는 채우는 곳이 없는 죽은 코드다.
- ~~Research table 퍼즐의 세부 규칙(계획은 끝냈다고 적음), Thaumonomicon 페이지 내용.~~ 대조(2026-12-16):
  - 퍼즐: 판 크기, 찢는 칸 수, 놓기·지우기 값과 잉크, 잇는 규칙, 완료 판정, 섞기, 탁자 보너스 확률은 같았다. 다른 것은 고쳤다.
    - 시작 상의 자리: TC4 `distributeRingRandomly`는 시작점을 뽑기만 하고 쓰지 않아서 늘 고리의 0번부터 놓는다. 우리는 시작점을 돌렸다. 이제 TC4처럼 자리가 늘 같다.
    - 어느 상이 어느 자리에 오는지: TC4는 연구에 적은 순서다. 우리는 이름순이었다. 연구 JSON의 `requirements`를 순서가 남는 목록으로 바꿨다(JSON을 쓸 때 객체 키가 정렬되어 순서가 사라졌다).
    - 칸 찢기: TC4는 정한 수만큼 다 찢고, 풀 수 있는지 보지 않는다. 우리는 시도 횟수에 한도를 두고, 풀 수 없으면 여덟 번까지 다시 만든 뒤 찢지 않은 판을 줬다. 이제 TC4처럼 다 찢는다. 더 찢을 칸이 없을 때만 멈춘다.
    - 완료한 노트: TC4는 사슬에 쓰이지 않은 칸을 노트에서 지운다. 우리는 빈칸으로 남겼다. 고침.
    - 공기 보너스 높이: TC4는 y 0부터 256(하늘이 없는 차원은 128)을 기준으로 0.5·0.66·0.75를 넘는지 본다. 우리는 1.21 세계 높이(−64~320)로 늘려 잡았다. TC4 값으로 고침.
    - 다 푼 노트는 깔때기 등으로 탁자에 넣을 수 없다(TC4 `isItemValidForSlot`). 고침.
    - 이미 배운 연구의 노트와 Crimson Rites: TC4는 아무 일도 하지 않는다. 우리는 "이미 알고 있다" 메시지를 띄웠다. 메시지와 그 번역을 지웠다.
    - 노트를 만들 때 Scribing Tools·종이·같은 노트를 찾는 곳: TC4는 가방 36칸만 본다. 우리는 갑옷 칸과 왼손도 봤다. 고침.
    - 테스트의 풀이기가 고정된 자리에서 몇몇 노트를 못 풀었다. 손으로는 풀린다(예: Alchemical Duplication). 그래서 풀이기가 시작 상을 바꿔 가며 가장 가까운 상부터 잇도록 고쳤다.
  - Thaumonomicon: 양쪽에 다 있는 연구 192개의 페이지 구성(글 쪽 수, 레시피 쪽과 그 순서, 연구로 잠긴 쪽, 구조물 쪽)을 맞춰 봤다. 190개가 같았다. 다른 둘은 고쳤다.
    - Sceptre: TC4 페이지는 철+나무, 금+Greatwood, Thaumium+Silverwood 세 가지를 비용과 함께 번갈아 보인다. 우리는 철+나무만 보였다.
    - Runic Augmentation: TC4 페이지는 Thaumaturge's Robes의 강화 0~4단계를 번갈아 보인다. 단계마다 Salis Mundus 수, 에센시아(32×2^단계), 불안정도가 달라진다. 우리는 태그 하나와 기본값만 보였다.
    - TC4에만 있는 것: CAP_iron·ROD_wood(페이지 없는 자동 연구)와, 광석 사전에 그 금속이 있을 때만 생기는 CAP_silver·PURETIN 등 주석·은·납 연구. 앞의 둘은 우리도 알아서 열리므로 그대로 둔다.
    - 넣음(2026-12-16): 주석·은·납 연구 일곱 개와 그 곁의 것들.
      - 조건: TC4처럼 다른 모드가 그 금속 주괴(`c:ingots/tin` 등)를 넣었을 때만 생긴다. 정제 연구는 광석(`c:ores/…`)도 있어야 한다.
      - 아이템: 주석·은·납 조각과 천연 군집, Silver Cap과 Inert Silver Cap. 그림은 모두 TC4 것이다. 금속이 없으면 창작 탭과 JEI에 보이지 않는다(TC4 `getSubItems`).
      - Silver Cap: 값 4, 공기·흙·불·물은 0.95, 질서·엔트로피는 1.0. 아케인 작업대에서 은 조각 다섯으로 Inert Silver Cap(질서·불·공기 4)을 만들고, 주입(Salis Mundus 둘, Potentia 8·Auram 4, 불안정 4)으로 깨운다.
      - 레시피: 주괴 하나 → 조각 아홉, TC4 조각 아홉 → 주괴, 군집 굽기 → 주괴 둘. 결과 주괴는 TC4처럼 그 태그의 첫 아이템이다(`ForeignIngotRecipes`). 도가니 정제(Metallum·Ordo 1)와 변환(Metallum 2와 결정·탐욕·질서 1, 조각 셋).
      - 장치·몹: Pickaxe of the Core가 그 광석을 군집으로 바꾸고, Infernal Furnace가 광석·군집에서 그 조각을 보너스로 준다. 금속이 있으면 Pech가 군집을 판다.
      - 상: 주괴 Metallum 3+고유 1, 가루·광석(1.21의 원석 포함) Metallum 2~3·Perditio 1·고유 1, 조각 Metallum 1, 군집 Ordo 1·Metallum 5·Terra 1·고유 2. 고유 상은 주석 Vitreus, 은 Lucrum, 납 Ordo다.
      - 같은 TC4 `initModCompatibility`의 나머지 상 값도 넣었다(2026-12-16). 다른 모드가 1.21 공통 태그로 넣은 재료에 붙는다.
        - 우라늄(`c:ores/uranium`, `c:raw_materials/uranium`, `c:ingots/uranium`): Metallum 2·Venenum 2·Potentia 2.
        - 황동·청동 주괴: Metallum 3·Instrumentum 1. 가루: Metallum 2·Perditio 1·Instrumentum 1.
        - 루비·녹색 사파이어·사파이어(`c:gems/…`): Vitreus 2·Lucrum 2. 강철 주괴: Metallum 3·Ordo 1.
        - 고무나무(`c:logs/rubber`): Arbor 3·Instrumentum 1. 고무(`c:rubbers`): Motus 2·Instrumentum 2. 이 둘은 1.21에 정해진 공통 태그 이름이 없어서 우리가 골랐다.
        - TC4 `crystalQuartz`는 1.21에 대응하는 공통 태그가 분명하지 않아서 넣지 않았다.
        - `woodLog`(Axe of the Stream이 알아보는 통나무)는 이미 1.21 통나무 태그(`BlockTags.LOGS`)로 다른 모드 통나무까지 알아본다.
      - 1.21 적응: 연구는 태그보다 먼저 불러와져서 태그 조건을 걸 수 없다(NeoForge가 막는다). 그래서 연구는 늘 등록해 두고, 필요한 태그(`needs`)가 비어 있으면 책에 보이지 않고 배울 수도 없게 했다. 레시피는 불러올 때 태그 조건으로 빠진다.
- ~~단서(clue) 소리와 `tc.addclue` 알림.~~ 확인(2026-12-15): 초록 화면 알림과 `learn` 소리(0.2, 1.0–1.1)를 본인만 듣는다.

## 8. 2차 전체 대조 (2026-12-15)

12-14 대조 뒤 고친 것까지 들어간 코드를 TC4와 다시 맞춰 봤다. 갈래는 블록, 장치, 아이템·완드, 엔티티·골렘, 연구·레시피, 월드 생성·이벤트, 화면·렌더·효과의 일곱이다. 위에 이미 적힌 것(고침·의도·1.21 적응)은 뺐고, 양쪽 코드를 읽어 확인한 것만 적었다. [중]·[소]는 크기다.

### 블록
- ~~[중] 오염 바닥(Tainted Crust·Taint Soil·Flesh Block·Fibrous Taint): TC4 `MaterialTaint`는 `setRequiresTool`을 막아 맨손으로도 드롭이 나오고 캐는 속도도 보통이다. 우리는 맞는 도구를 요구해 드롭이 없고 3배쯤 느리다. 묶음 4의 "맞는 도구 없음 → 드롭 없음"은 틀린 해석이다. — `config/MaterialTaint.java:11-37` vs `registry/ModBlocks.java:829-838`~~ (2026-12-16 고침)
- ~~[중] Crusted Opening(blockEldritch 9): TC4 경도 15·저항 30·빛 4·경험치 6~10, 우리 25/1200·빛 8·경험치 없음. — `blocks/BlockEldritch.java:111-123,182,223` vs `ModBlocks.java:641`~~ (2026-12-16 고침)
- ~~[소] Eldritch Altar·Capstone(메타 0·3)을 부수면 TC4는 둘레를 지우고 터진다. 우리는 Obelisk만. — `BlockEldritch.java:196-211` vs `block/eldritch/EldritchStoneworkBlock.java:94`~~ (2026-12-16 고침)
- ~~[소] Eldritch Portal: TC4 빛 15, 위나 아래가 엘드리치 블록이 아니면 사라짐. 우리 빛 8, 검사 없음. — `BlockEldritchPortal.java:46,105` vs `EldritchPortalBlock`~~ (2026-12-16 고침)
- ~~[소] Ancient Locking Mechanism 빛 TC4 5, 우리 8.~~ (2026-12-16 고침)
- ~~[소] Amber Block·Amber Bricks: TC4는 몹이 생기고 레드스톤이 통하고 폭발엔 드롭이 없다. 우리는 반대. — `BlockCosmeticOpaque.java:172-216`~~ (2026-12-16 고침)
- ~~[소] Liquid Death는 TC4 물 재질(헤엄·익사·불 끔). 우리는 용암처럼 둠. — `BlockFluidDeath.java:24` vs `registry/ModFluids.java:44`~~ (2026-12-16 고침)
- ~~[소] Flux Goo: 2단 이상은 다른 블록으로 못 바꾼다. 늦추기는 운동량을 곱할 뿐 낙하 거리를 지우지 않는다. — `BlockFluxGoo.java:51-125` vs `block/taint/FluxGooBlock.java:114`~~ (2026-12-16 고침)
- ~~[소] Paving Stone of Travel: TC4 효과는 입자·아이콘이 보이고 초록 반짝이를 낸다. — `BlockCosmeticSolid.java:222-234` vs `block/TravelStoneBlock.java:34`~~ (2026-12-16 고침)
- ~~[소] Greatwood·Silverwood 잎은 원목에서 4칸까지 본다(우리 바닐라 7칸). — `BlockMagicalLeaves.java:124-152`~~ (2026-12-16 고침)
- ~~[소] 오염 바닥과 Flux Goo는 피스톤에 밀리면 부서진다. — `MaterialTaint.java:35`~~ (2026-12-16 고침)
- ~~[소] Portable Hole 금지 목록에 Crusted Opening이 빠졌다(TC4는 blockEldritch 전부). — `ConfigBlocks.java:230`~~ (2026-12-16 고침)
- ~~[소] Fibrous Taint는 TC4에서 붙은 면이 없어져도 사라지지 않는다. — `block/taint/TaintFibreBlock.java:145`~~ (2026-12-16 고침)
- ~~[소] Cinderpearl·Vishroom 충돌 상자: TC4 0.1~0.9, 높이 0.8. — `BlockCustomPlant.java:39`~~ (2026-12-16 고침)

### 장치
- ~~[중] Infusion은 TC4에서 Essentia Reservoir를 포함한 모든 상 출처에서 빨아간다. 우리는 Jar·Mirror만. — `lib/events/EssentiaHandler.java:140-150` vs `essentia/EssentiaReach.java:33`~~ (2026-12-16 고침)
- ~~[중] Arcane Bore 나선이 TC5식이다(spiral +5…, 바퀴마다 반경 ±1, 깊이 기억). TC4는 spiral +2, 반경이 걸음마다 (maxRadius+area)/360씩. — `tiles/TileArcaneBore.java:664-678` vs `block/entity/ArcaneBoreBlockEntity.java:334-382`~~ (2026-12-16 고침)
- ~~[소] Arcane Bore 굴 조명: TC4는 블록 빛 15 미만, blockAiry 모두 건너뜀(우리 11 미만, 램프 빛만). — `TileArcaneBore.java:428`~~ (2026-12-16 고침)
- ~~[소] 에센시아가 모자라 Infusion이 쉬는 시간 TC4 5초, 우리 10초(TC5 값). PORTING_PLAN의 "10초는 같다"도 틀림. — `EssentiaHandler.java:19` vs `InfusionMatrixBlockEntity.java:49`~~ (2026-12-16 고침)
- ~~[소] Magic Mirror 불안정은 TC4에서 20틱마다 1씩 준다(우리 100틱, TC5 값). — `tiles/TileMirror.java:309`~~ (2026-12-16 고침)
- ~~[소] Focal Manipulator는 연구가 없으면 열리지 않는다. — `blocks/BlockStoneDevice.java:446` vs `block/FocalManipulatorBlock.java:55`~~ (2026-12-16 고침)
- ~~[소] Arcane Pedestal·Recharge Pedestal 비교기 출력이 없다. — `BlockStoneDevice.java:260-282`~~ (2026-12-16 고침)
- ~~[소] 맨손으로 Jar를 치면 우리만 액션바에 상과 양을 띄운다(TC4에 없음). — `block/JarBlock.java:144`~~ (2026-12-16 고침)
- ~~[소, 확인 못 함] Magic Mirror가 내보내는 높이 TC4 +0.5, 우리 +0.25로 보임.~~ (2026-12-16 고침)

### 아이템·완드
- ~~[소~중] 대상 고르기(Shock·Hellbat·Equal Trade): TC4는 상자를 max(0.8, 테두리)만큼 넓힌다. 우리는 0.3이라 움직이는 몹이 잘 안 맞는다. — `lib/utils/EntityUtils.java:87,133` vs `wand/Casting.java:107`~~ (2026-12-16 고침)
- ~~[소] Equal Trade는 클릭마다 기본 값을 한 번 더 받는다. TC4는 바꾼 블록마다만. — `ServerTickEventsFML.java:110,141` vs `wand/spell/Swapping.java:89`~~ (2026-12-16 고침)
- ~~[소] 쿨다운: TC4는 시전 전에 플레이어별로 건다(실패해도). 우리는 성공할 때만, 아이템 쿨다운으로. — `ItemWandCasting.java:551,602` vs `wand/Casting.java:63`~~ (2026-12-16 고침)
- ~~[소] Primal 구슬 폭발은 TC4에서 시전자도 다친다(원인 null). — `EntityPrimalOrb.java:169` vs `wand/spell/PrimalOrb.java:141`~~ (2026-12-16 고침)
- ~~[소] 완드에 내구도 막대가 보인다. TC4는 없음. — `ItemWandCasting.java:58-65` vs `item/WandItem.java:472`~~ (2026-12-16 고침)
- ~~[소] Thaumometer 툴팁의 키 줄과 그 키 처리(서버가 받지 않아 아무 일도 안 함)는 TC4에 없다. — `client/ItemTooltips.java:80`, `client/WandKeys.java:55`~~ (2026-12-16 고침)
- ~~[소] Equal Trade로 블록을 고를 때 액션바 문구는 TC4에 없다. — `wand/spell/Swapping.java:188`~~ (2026-12-16 고침)
- ~~[소] Excavation 드롭은 TC4에서 도구와 상관없다(우리 다이아 곡괭이 기준). — `ItemFocusExcavation.java:256` vs `wand/spell/Excavation.java:118`~~ (2026-12-16 고침)
- ~~[소, 확인 못 함] Boots of the Traveller를 가죽으로 고칠 수 있다(TC4는 수리 재료가 없어 보임).~~ (2026-12-16 고침)

### 엔티티·골렘
- ~~[중] Golem은 참나무 문만 연다. TC4는 나무문(1.7.10엔 하나)과 울타리 문. 다른 나무문 앞에서 멈춘다. — `ai/misc/AIDoorInteract.java:84` vs `entity/golem/GolemDoorGoal.java:52`~~ (2026-12-16 고침)
- ~~[중] Inhabited Zombie가 바닐라 좀비 스폰 처리를 받는다(아기·닭 기수·장비·마법부여·줍기). TC4는 갑옷만. — `EntityInhabitedZombie.java:36-47` vs `entity/InhabitedZombie.java:68`~~ (2026-12-16 고침)
- ~~[소] Fish 코어 다시 던지기, Harvest·Lumber 포기 시간이 두 배다. 1.21은 `canContinueToUse`를 2틱마다 부른다. — `AIFish.java:113`, `AIHarvestCrops.java:80` vs `GolemFishGoal.java:134`, `GolemReapGoals.java:138`~~ (2026-12-16 고침)
- ~~[소] Lumber 뒤 잎: TC4는 둘레 7³에 블록 업데이트를 걸어 빨리 떨군다. — `lib/utils/BlockUtils.java:216`~~ (2026-12-16 고침)
- 그대로 둠(2026-12-16 결정): Harvest가 다 익은 Sweet Berry Bush·Cave Vines를 부순다. TC4 규칙(뼛가루를 더 못 쓰는 작물)을 그대로 옮긴 결과다.

### 연구·레시피
- ~~[소] Thaumatorium 연구 구조물 페이지 값이 50/100/100(블록은 이미 15/30/30). — `datagen/ModResearchProvider.java:841`~~ (2026-12-16 고침)
- ~~[소] `distil_essentia` 아이콘은 TC4 Alembic(우리 Alchemical Furnace). — `ConfigResearch.java:1913`~~ (2026-12-16 고침)
- ~~[소] `node_stabilizer_adv` 아이콘은 TC4 Node Stabilizer. — `ConfigResearch.java:661`~~ (2026-12-16 고침)
- ~~[소] Alchemical Furnace 아이템 상 고정값은 TC4에서 Advanced Alchemical Furnace 것이다. Alchemical Furnace는 레시피에서 끌어낸다. — `ConfigAspects.java:670` vs `ModDataMapProvider.java:335`~~ (2026-12-16 고침)
- 1.21 적응으로 적어 둠: Jar·Mirrored Glass·관의 유리 재료는 `c:` 태그다.

### 월드 생성·이벤트
- ~~[소~중] Tainted Land 바닥 섬유를 한 칸 높게 고른다. 그래서 거의 생기지 않는다. — `biomes/BiomeGenTaint.java:77` vs `worldgen/TaintedLandFloorFeature.java:55`~~ (2026-12-16 고침)
- ~~[소] `/thaumcraft warp` 추가 때 TC4는 뒤틀림 알림(문구·소리)을 띄운다. — `CommandThaumcraft.java:171` vs `player/ThaumcraftCommand.java:199`~~ (2026-12-16 고침)
- ~~[소] Cinderpearl은 TC4에서 나무 생성 설정을 따른다. — `worldgen/ModWorldgen.java:275`~~ (2026-12-16 고침)
- ~~[소] 뒤틀림 Flux Phage만 ambient가 아니다. — `WarpEvents.java:133` vs `player/WarpHandler.java:342`~~ (2026-12-16 고침)
- ~~[소] Eldritch Ring 땅: TC4는 돌·모래·얼음·풀·자갈·흙만(우리 태그라 심층암 위에도). — `worldgen/EldritchRingFeature.java:99`~~ (2026-12-16 고침)
- ~~[소, TC5 잔재] 장비 뒤틀림이 WARP 데이터 컴포넌트를 읽는다. — `item/WarpingGear.java:25`~~ (2026-12-16 고침)
- ~~[미미] 음수 영구 뒤틀림을 받는다. 신전 노드 청크에도 TC4는 Totem이 날 수 있다.~~ (2026-12-16 고침)

### 화면·렌더·효과
- ~~[대] Goggles of Revealing 표시: TC4는 Crucible·Recharge Pedestal·Mana Pod·Energized Node·Filter를 보이고, Alchemical Furnace·Arcane Bore Base·램프·Flux Scrubber는 보이지 않는다. 우리는 반대. — `RenderEventHandler.java:196-213` vs `client/GogglesTags.java:40`~~ (2026-12-16 고침)
- ~~[중] 모르는 상은 Goggles에서도 `_unknown`으로 가린다. 상 순서는 넣은 순서, 눈을 돌리면 서서히 작아진다. — `RenderEventHandler.java:159-345`~~ (2026-12-16 고침)
- ~~[중] Thaumometer를 들면 화면에 대상 이름·상·노드 종류가 뜬다. — `renderers/item/ItemThaumometerRenderer.java:141-265` vs `client/LegacyScannerModel.java`~~ (2026-12-16 고침)
- ~~[중] Thaumostatic Harness HUD(연료 계기·아이콘)가 TC4에 있다. "TC4에 없음"으로 지운 것은 틀렸다. — `ClientTickEventsFML.java:296,562-628`~~ (2026-12-16 고침)
- ~~[중] Excavation 빔(`FXBeamWand`)이 없다. — `ItemFocusExcavation.java:160`~~ (2026-12-16 고침)
- ~~[중] Infusion 중 matrix 아래 룬과 받침·경험치가 날아오는 입자(`drawInfusionParticles1-4`)가 없다. — `TileInfusionMatrix.java:875-990`~~ (2026-12-16 고침)
- ~~[중] Arcane Worktable은 연구하지 않은 레시피에 값 원을 보이지 않고, vis가 모자라면 흐린 결과물을 그린다. — `ShapedArcaneRecipe.java:128`, `GuiArcaneWorkbench.java:79` vs `menu/ArcaneWorkbenchMenu.java:105`~~ (2026-12-16 고침)
- ~~[중] Focal Manipulator 값이 100배로 보인다(/100 빠짐). 진행 막대 그림도 다르다. — `GuiFocalManipulator.java:153-200` vs `client/FocalManipulatorScreen.java:109-134`~~ (2026-12-16 고침)
- ~~[중] 주입 마법부여 연구 페이지(인챈트 이름·단계 돌림, 경험치)가 없다. — `GuiResearchRecipe.java:1368-1500`~~ (2026-12-16 고침)
- ~~[중] 연구 페이지에서 재료를 눌러 그 연구로 가기와 되돌아가기가 없다. — `GuiResearchRecipe.java:195-243,1513-1597`~~ (2026-12-16 고침)
- ~~[소] Arcane Bore가 캘 때 블록 조각이 굴착기로 날아오지 않는다. — `ClientProxy.java:883`~~ (2026-12-16 고침)
- ~~[소] 포커스 키: TC4는 누르면 곧장 바퀴가 뜨고 웅크리고 누르면 포커스를 뺀다. 짧게 눌러 다음으로 넘기기는 TC5식. — `lib/events/KeyHandler.java:48-60` vs `client/WandKeys.java:60`~~ (2026-12-16 고침)
- ~~[소] 인벤토리 상 표시 위치(마우스 옆)·배경 없음·숫자 테두리. — `ClientTickEventsFML.java:677-735` vs `client/AspectOverlay.java`~~ (2026-12-16 고침)
- ~~[소] 우리만 있는 툴팁: Alchemical Furnace 유리, Arcane Worktable 상 원·결과 칸, 모자란 값 빨간 숫자.~~ (2026-12-16 고침)
- ~~[소] Thaumatorium 출력 표시: TC4는 고를 수 있는 것을 회색으로 깜빡인다. — `GuiThaumatorium.java:192`~~ (2026-12-16 고침)
- ~~[소] 포커스 바퀴: 툴팁 왼쪽 위 고정, 닫힐 때 줄어듦, 처음 회전. — `REHWandHandler.java:53-285`~~ (2026-12-16 고침)
- ~~[소] 연구 페이지 화살표 꿈틀거림, 비전 페이지 흐린 완드 그림. 화살표·PageUp 키는 우리만. — 화살표 꿈틀거림은 고침(2026-12-16).~~ (2026-12-16 고침)
- ~~[소] Focal Manipulator 준비 아이콘·반짝이·툴팁 자리. — 준비 아이콘·반짝이는 고침(2026-12-16). 툴팁 자리는 남음.~~ (2026-12-16 고침)
- ~~[소] Note Block 음 표시가 두 번 그려진다(Goggles와 NoteSight).~~ (2026-12-16 고침)
- ~~[소] Fortress·Void Robe 가슴을 입으면 망토를 숨긴다. — `RenderEventHandler.java:281`~~ (2026-12-16 고침)
- ~~[소] Arcane Bore 화면의 부러진 곡괭이 표시는 아이템 아래에. — `GuiArcaneBore.java:38`~~ (2026-12-16 고침)

## 9. 3차 전체 대조 (2026-12-16)

2차 대조 뒤 고친 것까지 들어간 코드를 일곱 갈래로 다시 맞춰 봤다. 2차까지 본 값 말고, 가장자리 조건·부차 동작(피스톤·폭발·유체·레드스톤)·틱 간격·저장·연출을 깊게 봤다. 위에 이미 적힌 것은 뺐다. [대]·[중]·[소]는 크기다. "TC4 버그"는 원본이 의도와 다르게 동작하는 곳이라, 따를지 먼저 정한다.

| 갈래 | 대조 | 같음 | 차이 |
|---|---|---|---|
| 월드 블록 | 72 | 55 | 17 |
| 장치 | 46 | 40 | 6 |
| 아이템·완드 | 약 75 | 67 | 8 |
| 엔티티·골렘 | 95 | 70 | 25 |
| 연구·레시피 | 연구 199, 레시피 344 | 연구 183 | 6 |
| 월드 생성·체계 | — | — | 20 |
| 화면·렌더·효과 | 약 408 | 약 358 | 46 (확인 못 함 9) |

직접 다시 확인한 것:
- 골렘이 일할 때 TC4보다 3배 빠르다는 보고는 틀렸다. TC4 `EntityGolemBase.getAIMoveSpeed`와 우리 `Golem.getSpeed`가 둘 다 재질 속도를 돌려주므로, 길 찾기에 넘기는 속도 값은 양쪽 모두 쓰이지 않는다(1.21 `LivingEntity.getFrictionInfluencedSpeed`). 같다.
- 포커스 강화 비용(아래 아이템)과 채운 Glass Phial 그림 층 순서는 원본을 열어 맞다고 확인했다.
- TC4 버그는 고친 채로 둔다(2026-12-16 결정). 포커스 강화 비용, 놓은 골렘 체력 20, Mind Spider 환영 수명, Warden 비명 동기화, Focal Manipulator 포커스 바꿔 끼우기가 해당한다. 아래에 "TC4 버그"로 적힌 항목은 할 일이 아니다.

### 월드 블록
- ~~[중] 물·용암이 Nitor, Glimmer of Light, Warding Aura, Fibrous Taint, Flux Goo, Flux Gas, Empty Space를 덮어쓴다. TC4는 이 재질이 움직임을 막아 유체가 들어오지 못한다. Empty Space는 물이 들어오면 원래 블록이 영영 사라진다(`HoleBlock.onRemove`는 공기일 때만 되돌림). — `config/MaterialAiry.java:27`, `MaterialTaint.java:27`, `blocks/BlockHole.java:28` vs `registry/ModBlocks.java`, `block/HoleBlock.java:49`~~ (2026-12-16 고침)
- ~~[중] Crusted Taint·Tainted Soil 독 판정이 매 틱 돈다. TC4 `onEntityWalking`은 걸음이 쌓일 때만 불린다(웅크림·정지·탄 것 제외). — `blocks/BlockTaint.java:289-302` vs `block/taint/TaintGroundBlock.java:54-61`~~ (2026-12-16 고침)
- ~~[소] Paving Stone of Travel도 같은 차이(서 있어도 효과·반짝이 매 틱). — `BlockCosmeticSolid.java:222-236` vs `block/TravelStoneBlock.java:19-30`~~ (2026-12-16 고침)
- ~~[소] Greatwood·Silverwood Planks: TC4는 피스톤에 부서지고, 레드스톤을 전하지 않고, 낀 몹이 질식하지 않는다. — `BlockWoodenDevice.java:199,675,679` vs `ModBlocks.java:779-781`~~ (2026-12-16 고침)
- ~~[소] Amber Block·Amber Bricks는 TC4에서 피스톤에 밀리지 않는다(BlockContainer). — `BlockCosmeticOpaque.java:32`~~ (2026-12-16 고침)
- ~~[소] Crystal 군집: TC4는 피스톤을 막고 곡괭이가 빠르지 않다. 우리는 피스톤에 부서지고 곡괭이 태그에 있다. — `BlockCrystal.java:30,98` vs `ModBlocks.java:812`, `ModBlockTagsProvider.java:46`~~ (2026-12-16 고침)
- ~~[소] Static Field·Sapping Field(저항 50)와 Empty Space(사실상 무한)는 TC4에서 폭발을 막는다. 우리는 `.air()`라 지나간다. — `BlockAiry.java:100-109`, `BlockHole.java:30`~~ (2026-12-16 고침)
- ~~[소] Glimmer of Light는 TC4에서 나무가 뚫고 자란다. 우리는 묘목을 막는다. — `BlockAiry.java:133-146,333`~~ (2026-12-16 고침)
- ~~[소] Fibrous Taint는 TC4에서 블록을 놓아 덮어쓸 수 없다. — `MaterialTaint.java:19` vs `ModBlocks.java:358`~~ (2026-12-16 고침)
- ~~[소] Cinderpearl을 TC4는 모래·테라코타·흙(굵은 흙·포드졸)에만 심는다. 우리 `#dirt`는 잔디·균사체·이끼·진흙도 받는다. — `BlockCustomPlant.java:88-95` vs `ModBlockTagsProvider.java:156`~~ (2026-12-16 고침)
- ~~[소] Greatwood·Silverwood 잎을 섬세한 손길로 캐면 TC4는 잎이 나온다. 우리는 가위만. — `ModBlockLootProvider.java:227-236`~~ (2026-12-16 고침)
- ~~[소] Silverwood Knot은 TC4에서 불에 탄다(5/5). — `BlockMagicalLog.java:156-162` vs `ThaumicRekindled.java:90-101`~~ (2026-12-16 고침)
- ~~[소] Purifying Fluid·Liquid Death가 용암과 만나도 흑요석·조약돌·돌이 생기지 않는다(TC4 물 재질). 흑요석·조약돌은 넣었고, 용암이 위에서 흘러들 때의 돌은 1.21 물 태그가 있어야 해서 조약돌이 된다. — `BlockFluidPure.java:25`, `BlockFluidDeath.java:24` vs `registry/ModFluids.java`~~ (2026-12-16 고침)
- ~~[소] Old Urn·Abandoned Crate가 폭발로 부서지면 TC4는 칸마다 1/위력 확률로만 떨군다. — `BlockLoot.java` vs `block/LootBlock.java:47-61`~~ (2026-12-16 고침)
- ~~[소, 우리만] Eldritch Nothing·Eldritch Lock·Impassable이 wither_immune·dragon_immune 태그에 있다. — `ModBlockTagsProvider.java:74-77`~~ (2026-12-16 고침)
- ~~[소] Nitor 경도 TC4 0, 우리 0.1. — `ModBlocks.java:398-406`~~ (2026-12-16 고침)

### 장치
- ~~[소] Void Jar 아이템으로 Arcane Alembic을 퍼 담으면 TC4는 가득 차도 다 가져가고 넘치는 것은 버린다. — `BlockMetalDevice.java:~690` vs `item/JarBlockItem.java:41-44`~~ (2026-12-16 고침)
- ~~[소] Advanced Alchemical Furnace Nozzle·Essentia Reservoir가 라벨 없는 곳에 내주는 상: TC4는 먼저 들어온 상, 우리는 가장 많은 상. — `TileAlchemyFurnaceAdvancedNozzle.java:122-129`, `TileEssentiaReservoir.java:156` vs 각 BlockEntity~~ (2026-12-16 고침)
- ~~[소, 우리만] Infusion Matrix가 받침 재료를 먹을 때 마법부여대 소리를 낸다. — `block/entity/InfusionMatrixBlockEntity.java:533`~~ (2026-12-16 고침)
- ~~[소] Arcane Bore 대상이 캐기 직전 공기가 되어도 TC4는 곡괭이 내구도·조명·시간을 그대로 쓴다. — `TileArcaneBore.java:306,398-437` vs `ArcaneBoreBlockEntity.java:241-245`~~ (TC4 버그로 보고 고친 채로 둠, 2026-12-16)
- ~~[소] Arcane Spa 위쪽 면은 TC4에서 채우기도 막는다. — `TileSpa.java:283-289` vs `SpaBlockEntity.java:160,183`~~ (2026-12-16 고침)
- ~~[소, TC4 버그일 수 있음] Focal Manipulator 작업 중 포커스를 바꿔 끼우면 TC4는 칸만 비어 있으면 새 포커스에 강화를 넣는다. 우리는 진행을 버린다. — `TileFocalManipulator.java`, `ItemFocusBasic.java:143` vs `FocalManipulatorBlockEntity.java:78,105,190`~~ (TC4 버그로 보고 고친 채로 둠, 2026-12-16)

### 아이템·완드
- ~~[중] Boots of the Traveller 공중 조종이 듣지 않는다. 1.21 공중 이동은 `getFlyingSpeed`만 쓰고 `setSpeed`는 덮인다. TC4는 0.05(떠 있으면 0.03). — `items/armor/ItemBootsTraveller.java:50-79` vs `item/TravellerBootsEvents.java:74-75`~~ (2026-12-16 고침)
- ~~[중, TC4 버그] 포커스 강화로 바뀐 비용을 TC4는 받지 않는다. 시전 때 `getVisCost`에 완드 스택을 넘기는데 강화는 포커스 스택에 있어서 늘 기본 비용이다(툴팁만 강화 값). Equal Trade만 포커스 스택을 넘겨 강화 비용을 받는다. 우리는 모두 강화 비용을 받는다. — `foci/ItemFocusFire.java:62,85`, `ItemFocusBasic.java:157` 등 vs `wand/FocusUpgrades.java:197-279`~~ (TC4 버그로 보고 고친 채로 둠, 2026-12-16)
- ~~[소] Elemental Shovel: TC4는 웅크림과 상관없이 놓고, 미리보기는 웅크릴 때만, 놓을 때 반짝인다. 우리는 반대이고 반짝임이 없다. — `ItemElementalShovel.java` vs `item/tool/ElementalShovelItem.java:81-113`, `client/ShovelPreview.java:26`~~ (2026-12-16 고침)
- ~~[소, 우리만] Elemental Shovel 방향 바꿀 때 액션바 문구. — `ElementalShovelItem.java:216`~~ (2026-12-16 고침)
- ~~[소] Sword of the Zephyr는 TC4에서 플레이어 말고 모든 엔티티(아이템·발사체 포함)를 민다. — `ItemElementalSword.java:~55-80` vs `item/ElementalSwordItem.java:179-187`~~ (2026-12-16 고침)
- ~~[소] 포커스를 바꾸면 TC4는 뺀 포커스를 Focus Pouch에 먼저 넣고, 문구 없이 소리만 낸다. — `WandManager.java:564-669` vs `wand/Foci.java:165-171`~~ (2026-12-16 고침)
- ~~[소] 셉터 용량을 TC4는 실수로 계산한다(Wood 37.5, 우리 37). — `ItemWandCasting.java:82-84` vs `item/WandItem.java:104-106`~~ (2026-12-16 고침)
- ~~[소] Thaumostatic Harness 툴팁에 TC4는 넣은 Jar의 상을 보인다. — `ItemHoverHarness.java:106-122`~~ (상은 이미 보였고, 이름순·할인 줄 위로 맞춤, 2026-12-16)

### 엔티티·골렘
- ~~[중] Visor 쓴 골렘이 죽인 몹이 플레이어 전용 드롭(Blaze Rod 등)을 내지 않는다. 우리는 `lastHurtByPlayer`를 비워 둔다. — `EntityGolemBase.java:1167` vs `entity/golem/Golem.java:872`~~ (2026-12-16 고침)
- ~~[중] id가 홀수인 Crimson Cleric은 제단 의식에서 빠지지 못한다(2틱마다 도는 goal 안의 `tickCount % 40`). — `ai/misc/AIAltarFocus.java:33-45` vs `entity/cult/CultistCleric.java:198-208`~~ (2026-12-16 고침)
- ~~[소] Praetor가 교단을 부르는 범위 TC4 40, 우리 80. — `EntityCultistLeader.java:64` vs `entity/boss/CultistLeader.java:156`~~ (2026-12-16 고침)
- ~~[소] Cultist 장비 드롭 확률 TC4 0.085, 우리 0.05. — `entity/cult/Cultist.java:39-41`~~ (2026-12-16 고침)
- ~~[소] 보스·Praetor의 Loot Bag이 TC4는 5분 뒤 사라진다. — `entity/boss/ThaumcraftBoss.java:288-295`~~ (2026-12-16 고침)
- ~~[소, TC4 버그일 수 있음] Eldritch Warden 비명이 TC4에서는 플레이어에게 동기화되지 않아 거의 밀지 않는다. — `EntityEldritchWarden.java:362` vs `EldritchWarden.java:253`~~ (TC4 버그로 보고 고친 채로 둠, 2026-12-16)
- ~~[소] Eldritch Warden 집 순간이동: TC4는 ±8에서 20번 시도, 수평 운동 유지. — `EntityEldritchWarden.java:247-306` vs `EldritchWarden.java:203-215`~~ (2026-12-16 고침)
- ~~[소] Eldritch Warden 필드 고리 연출(70% 쪽 반짝이). — `EntityEldritchWarden.java:224-236`~~ (2026-12-16 고침)
- ~~[소] Eldritch Construct는 발밑 블록에서 걸음 입자를 내고 Old Urn·Abandoned Crate를 밟아 부순다. — `EntityEldritchGolem.java:135-167` vs `EldritchGolem.java:163-188`~~ (2026-12-16 고침)
- ~~[소] Inhabited Zombie는 TC4에서 죽음 이벤트가 없다(오염 변환·Aspect Orb 없음). — `EntityInhabitedZombie.java:93` vs `entity/InhabitedZombie.java:87-104`~~ (2026-12-16 고침)
- ~~[소, 1.21 적응일 수 있음] Angry·Furious·Inhabited Zombie 따름 범위 TC4 40, 우리 35.~~ (2026-12-16 고침)
- ~~[소] Mind Spider는 TC4에서 밝기·시야와 상관없이 12칸 안 플레이어를 매 틱 다시 잡는다. 우리는 바닐라 거미 규칙(밝으면 놓음, 16칸). — `EntityMindSpider.java:61-64`~~ (2026-12-16 고침)
- ~~[소, TC4 버그] Mind Spider 환영 수명을 TC4는 저장하지 않는다(다시 불러오면 무한). 우리는 저장한다.~~ (TC4 버그로 보고 고친 채로 둠, 2026-12-16)
- ~~[소] Fire Bat·Wisp가 플레이어를 찾을 때 TC4는 웅크림 ×0.8, 투명 ×0.7. — `EntityFireBat.java:378`, `EntityWisp.java:185`~~ (2026-12-16 고침)
- ~~[소] Fire Bat은 TC4에서 때린 이를 대상으로 삼는다. — `EntityFireBat.java:318-328`~~ (2026-12-16 고침)
- ~~[소] Pech는 TC4에서 문을 열지 않는다. — `EntityPech.java:93,97` vs `entity/Pech.java:~112`~~ (2026-12-16 고침)
- ~~[소] 화난 Pech는 TC4에서 때린 엔티티만 다시 노리고, 수다·돌진 소리는 대상이 없을 때 100틱마다. — `EntityPech.java:430,497-520` vs `Pech.java:139-145,347-366`~~ (TC4 버그로 보고 고친 채로 둠, 2026-12-16)
- ~~[소] Pech 아이템 줍기 훑기 간격 TC4 5틱, 길 다시 찾기 4~7틱. — `AIPechItemEntityGoto.java:27,75-110`~~ (2026-12-16 고침)
- ~~[소, TC4 버그일 수 있음] 놓은 골렘 체력이 TC4는 재질과 상관없이 20. 우리는 최대 체력. — `EntityGolemBase.java:131-140,208` vs `Golem.java:188`~~ (TC4 버그로 보고 고친 채로 둠, 2026-12-16)
- ~~[소] 골렘 Return Home 비켜서기·길 지연 시간이 2틱 goal 때문에 어긋난다. — `AIReturnHome.java:18-60` vs `GolemReturnHomeGoal.java:28-58`~~ (2026-12-16 고침)
- ~~[소] 골렘이 연 문이 열려 있는 시간 TC4 20/100틱, 우리 두 배. — `AIDoorInteract.java:66,75` vs `GolemDoorGoal.java:59-75`~~ (2026-12-16 고침)
- ~~[소] Taintacle·Giant Taintacle에 TC4의 힘·나약함 추가 피해 항이 없다. — `EntityTaintacle.java:166-182`, `EntityTaintacleGiant.java:108` vs `entity/Taintacle.java:234-240`~~ (TC4 버그로 보고 고친 채로 둠, 2026-12-16)
- ~~[소] 오염 독으로 변한 몹도 Aspect Orb를 떨군다(TC4는 else-if). — `EventHandlerEntity.java:541-592` vs `entity/AspectOrb.java:203-215`~~ (2026-12-16 고침)
- ~~[소] 오염 짐승이 주민·동물을 쫓을 때 TC4는 시야가 필요 없다(longMemory). — `EntityTaintChicken.java:38` 등 vs `entity/TaintedBeast.java:128`~~ (2026-12-16 고침)
- ~~[소] Taint Swarm은 TC4에서 12칸 밖이나 플레이어가 아닌 공격자에게도 반격한다. — `EntityTaintSwarm.java:194,223` vs `entity/TaintSwarm.java:99-126`~~ (2026-12-16 고침)
- ~~[소] Tainted Sheep 풀 뜯기 시간이 두 배다. — `AIConvertGrass.java:38,55` vs `entity/TaintedSheep.java:187-244`~~ (2026-12-16 고침)
- ~~[소] Ember·Frost Shard를 저장하지 않는다. — `EntityEmber.java:119`, `EntityFrostShard.java:211`~~ (2026-12-16 고침)
- ~~[소] Shocking Orb 시야 검사: TC4는 대상의 발. — `EntityShockOrb.java:36` vs `wand/spell/ShockOrb.java:71`~~ (2026-12-16 고침)
- ~~[소] Primal Arrow 효과를 TC4는 피해 판정 전에 건다(무적 시간에도). — `EntityPrimalArrow.java:366-398` vs `entity/PrimalArrow.java:104-118`~~ (2026-12-16 고침)

### 연구·레시피
- ~~[중] 노드를 스캔해도 숨은 연구 단서가 나온다. TC4는 노드 스캔에서 단서를 만들지 않는다. — `lib/research/ScanManager.java:435-466` vs `research/Scanning.java:133`~~ (2026-12-16 고침)
- ~~[소] 막대·지팡이 핵 연구 12개의 상 순서: TC4는 Instrumentum, 주 상, 부 상, Praecantatio. 우리는 Instrumentum, Praecantatio가 앞. 노트 배치가 달라진다. — `ConfigResearch.java:289` 등 vs `datagen/ModResearchProvider.java:658-662`~~ (2026-12-16 고침)
- ~~[소] Primal Arrow·Ores·Advanced Golem 연구 아이콘이 TC4는 1초마다 바뀐다. — `GuiResearchBrowser.java:431` vs `ModResearchProvider.java:114,322,535`~~ (2026-12-16 고침)
- ~~[소] Banners 연구 아이콘이 TC4는 보라 깃발(color 10). — `ConfigResearch.java:1046` vs `ModResearchProvider.java:280`~~ (2026-12-16 고침)
- ~~[소] Greatwood·Silverwood 통나무 → 숯 경험치 TC4 0.5, 우리 바닐라 0.15. — `ConfigRecipes.java:4058`~~ (2026-12-16 고침)
- ~~[미미, 효과 없음] Warded Jar 레시피 연구 키 TC4 DISTILESSENTIA, 우리 jar_label(함께 열림).~~ (함께 열려 차이가 없어 그대로 둠, 2026-12-16)

### 월드 생성·노드·뒤틀림·상
- ~~[중] Magical Forest가 오라·노드 기울기에서 숲으로 치지 않는다(`c:is_forest`만 있고 `minecraft:is_forest`를 읽음). TC4 오라 110, 기울기 절반 Terra. — `Config.java:836`, `BiomeHandler.java:19-44` vs `datagen/ModBiomeTagsProvider.java:62`, `aura/BiomeLeanings.java:37`~~ (2026-12-16 고침)
- ~~[중] Mound·Eldritch Ring·Hilltop Stones가 풀·꽃·눈 위에서 한 칸 높게 선다(WORLD_SURFACE_WG, TC4 getHeightValue ≈ MOTION_BLOCKING). — `ThaumcraftWorldGenerator.java:452,464,478` vs `worldgen/SurfaceFeature.java:50`~~ (2026-12-16 고침)
- ~~[중] 노드가 비면 Charged Obsidian Totem이 드롭 없이 사라진다. TC4는 blockAiry만 지우고 토템은 둔다. — `TileNode.java:737-751` vs `aura/node/NodeBehaviour.java:231-237`~~ (2026-12-16 고침)
- ~~[소] 토템 노드가 방전과 Node Stabilizer 잠금에 낀다(TC4는 blockAiry만). — `TileNode.java:580,600,954` vs `NodeBehaviour.java:126,145,413`~~ (2026-12-16 고침)
- ~~[소] 하드 모드 Hungry 노드가 아이템을 먹어도 vis가 없다(`Aspects.of(Entity)`에 아이템 엔티티 처리 없음). — `TileNode.java:540-553` vs `aspect/Aspects.java:83-93`~~ (2026-12-16 고침)
- ~~[소] Hungry 노드가 풀·꽃·횃불을 지나친다(COLLIDER, TC4는 선택 상자). — `ThaumcraftApiHelper.java:336` vs `NodeBehaviour.java:380-397`~~ (2026-12-16 고침)
- ~~[소] Silverwood 둘레 Shimmerleaf가 4배쯤 많고 흙 위에도 놓인다(TC4 18번, 풀·모래). — `WorldGenCustomFlowers.java:19-27` vs `worldgen/UndergrowthDecorator.java:59-82`~~ (2026-12-16 고침)
- ~~[소] Silverwood 잎 한 겹 더(dy −3), 꼭대기는 TC4 2/3 확률. — `WorldGenSilverwoodTrees.java:62-75` vs `SphereFoliagePlacer.java:43-52`~~ (2026-12-16 고침)
- ~~[소] Silverwood Knot 높이 범위·확률 바탕. — `WorldGenSilverwoodTrees.java:81-93` vs `NodeInTreeDecorator.java:36-72`~~ (2026-12-16 고침)
- ~~[소] Eldritch Ring 갓돌 밑을 TC4는 Obsidian Tile로 깐다. 땅 조건도 TC4가 너그럽다. — `WorldGenEldritchRing.java:26-57,138-142` vs `EldritchRingFeature.java:89-111`~~ (2026-12-16 고침)
- ~~[소, 1.21 적응일 수 있음] Hilltop Stones 덩굴 조건(바이옴 눈 여부 vs 높이 보정).~~ (2026-12-16 고침)
- ~~[소] Tainted Land 풀 시도 수(TC4 2×128). 1.7.10 기본 장식(사탕수수·호박·버섯)은 확인 못 함. — `BiomeGenTaint.java:26-40` vs `worldgen/ModBiomes.java:127-142`~~ (풀은 2×128로 고침. 1.7.10 기본 장식은 바닐라 1.7.10 코드가 없어 확인하지 못해 넣지 않음, 2026-12-16)
- ~~[소] Unnatural Hunger가 다시 걸리면 HUD 아이콘이 사라진다. — `EventHandlerEntity.java:689` vs `player/WarpHandler.java:101-105`~~ (2026-12-16 고침)
- ~~[소] Ink Sac·Cocoa Beans·Bone Meal에 Sensus 1이 없다(TC4 염료 사전). — `ConfigAspects.java:16-33,151` vs `ModDataMapProvider.java:66`~~ (2026-12-16 고침)
- ~~[소] 아이템 없는 블록(Eldritch Altar·Obelisk·Capstone·Ancient Locking Mechanism·Crusted Opening·Eldritch Portal·Advanced Alchemical Furnace)을 스캔하면 상이 없다. TC4는 pick block으로 상을 준다. — `ConfigAspects.java:669,726-732` vs `research/ScanTarget.java:51-65`~~ (2026-12-16 고침)
- ~~[소, 1.21 적응에 가까움] Mushroom Stem에 상이 없다.~~ (2026-12-16 고침)
- ~~[소] `c:dusts/copper`에 상이 없다(TC4 dustCopper Metallum 2·Perditio 1·Permutatio 1).~~ (2026-12-16 고침)

### 화면·렌더·효과
- ~~[중] Infusion Pillar가 Runic Matrix가 깨어 있을 때만 보인다(TC4는 기둥마다 늘 그림). — `TileInfusionPillarRenderer.java` vs `block/ArcanePillarBlock.java:42`, `client/InfusionMatrixRenderer.java:62`~~ (2026-12-16 고침)
- ~~[중] 채운 Glass Phial이 빈 것처럼 보인다. TC4는 유리 위에 색 입힌 내용물을 그린다. 우리 모델은 층 순서가 반대다. — `items/ItemEssence.java:45-63` vs `models/item/phial_filled.json`~~ (2026-12-16 고침)
- ~~[중] Champion 입자를 modifier마다 다르게(Fire·Warp·Bold·Infested 등). — `mods/ChampionMod*.java` vs `client/ChampionEffects.java`~~ (2026-12-16 고침)
- ~~[중] 아크 번개(Eldritch Construct·Warden·Crimson Portal): TC4는 `beamh` 리본 호, 끝 반짝이, 엔티티→블록 방향. — `fx/beams/FXArc.java` vs `client/EldritchEffects.java:160-185`~~ (2026-12-16 고침)
- ~~[중] Eldritch Construct 목 불꽃이 10배 작고 그림이 다르다(FXSpark). — `EntityEldritchGolem.java:304` vs `EldritchEffects.java:139`~~ (2026-12-16 고침)
- ~~[중] Eldritch Guardian·Warden 연기(wispFXEG)가 5~10배 작다. — `FXWispEG.java` vs `EldritchEffects.java:20-98`~~ (2026-12-16 고침)
- ~~[중] Warden 등장 FXSmokeSpiral이 없다. — `EntityEldritchWarden.java:164-178`~~ (2026-12-16 고침)
- ~~[중] Sword of the Zephyr 사용 연출(smokeSpiral). — `ItemElementalSword.java:95-121` vs `ElementalSwordItem.java:84`~~ (2026-12-16 고침)
- ~~[중] 반짝이 입자(Infused Stone, Silverwood 잎, Levitator, 발사체, 노드 burst)가 어두운 곳에서 흐리다. TC4는 늘 최대 밝기. — `FXSparkle.java:114`, `FXBurst.java:43` vs `client/CrystalSparks.java`, `NodeEffects.java:91`~~ (2026-12-16 고침)
- ~~[중] 에센시아 줄기: TC4는 15틱 동안 매 틱 하나, 끝 5틱 줄어듦. 우리는 한 번에 셋. — `ClientTickEventsFML.java:218-262` vs `essentia/EssentiaReach.java:67-76`~~ (2026-12-16 고침)
- ~~[중] Equal Trade·Warding·Elemental Shovel 범위 미리보기: TC4는 Warded Glass 이음 그림을 벽 너머로 칠하고 `architect_arrows`를 그린다. — `REHWandHandler.java:287-500` vs `client/TradePreview.java`, `ShovelPreview.java`~~ (2026-12-16 고침)
- ~~[중] 연구 페이지 상 숫자가 TC4는 0.5배·검은 테두리. — `UtilsFX.java:846-863` vs `ResearchPageScreen.java:674`~~ (2026-12-16 고침)
- ~~[중] Aspects 연구 끝 상 쪽: TC4는 발견한 상만 양 숫자와 넷씩, 후광, 스캔한 아이템. — `GuiResearchRecipe.java:100-155,450-560` vs `ResearchPageScreen.java:89-97,471-556`~~ (2026-12-16 고침)
- ~~[소] Following Item에 빛줄기가 없어야 한다(4갈래 D의 고침이 TC4와 어긋남). — `RenderFollowingItem.java:24-37` vs `ThaumicRekindledClientSetup.java:465`~~ (2026-12-16 고침)
- ~~[소, 우리만] Thaumometer 스캔 끝 `learn` 소리. — `item/ThaumometerItem.java:70`~~ (2026-12-16 고침)
- ~~[소] Arcane Alembic 라벨 크기·자리, 노즐 윗면. — `TileAlembicRenderer.java:169-225` vs `client/AlembicRenderer.java:64-80`~~ (2026-12-16 고침)
- ~~[소] Eldritch Orb 빛줄기 끝 색 0xEECCFF, 가운데 밝기. — `RenderEldritchOrb.java:55`~~ (2026-12-16 고침)
- ~~[소, 우리만] Ethereal Bloom 잎 흔들림. — `client/EtherealBloomRenderer.java:71-104`~~ (2026-12-16 고침)
- ~~[소] Mana Pod 밝기(하늘빛 0, 3단계부터 몸통). — `TileManaPodRenderer.java:69-84`~~ (2026-12-16 고침)
- ~~[소] Eldritch Portal 크기 2×2·단계 성장. — `TileEldritchPortalRenderer.java:27-31`~~ (2026-12-16 고침)
- ~~[소] Crimson Cleric 의식 실(두 장, 반폭 0.25, 길이 성장). — `RenderCultist.java:48-177`~~ (2026-12-16 고침)
- ~~[소] Magic Mirror 면 그리는 거리, 불안정 떨림, 틀 옆면. — `TileMirrorRenderer.java:581-639`~~ (2026-12-16 고침)
- ~~[소] Aspect Orb 밝기(주변 빛 + 블록 빛 절반). — `EntityAspectOrb.java:63-81`~~ (2026-12-16 고침)
- ~~[소] Arcane Bore 노즐 소용돌이(`vortex.png`)가 없다. — `TileArcaneBoreRenderer.java:44-66`~~ (2026-12-16 고침)
- ~~[소] Hellbat Focus 장식 층 `focus_hellbat_orn`이 없다. — `ItemFocusHellbat.java:64-77`~~ (2026-12-16 고침)
- ~~[소] Nitor 반짝이(FXSparkle)가 없다. — `BlockAiry.java:242-258`~~ (2026-12-16 고침)
- ~~[소] Tainted Creeper가 생긴 뒤 5틱 sploosh가 없다. — `EntityTaintCreeper.java:184-189`~~ (2026-12-16 고침)
- ~~[소] 입자 설정 All에서 오염 입자 수가 TC4의 절반, Minimal에서 TC4는 0개. — `ClientProxy.java:955-961` vs `particle/ParticleBudget.java`~~ (2026-12-16 고침)
- ~~[소] Crucible 넘침 기준 TC4 `> 100`. — `TileCrucible.java:149` vs `client/CrucibleEffects.java`~~ (2026-12-16 고침)
- ~~[소] 늦게 시작하는 blockSparkle 프레임, 아이템 부스러기 크기 줄임, 입자 거리 컬링. — `FXGeneric.java`, `FXBreaking.java`~~ (2026-12-16 고침)
- ~~[소] Crusted Taint 밑면 물방울(FXDrop 보라, 40틱 매달림). — `BlockTaint.java:311-323` vs `TaintGroundBlock.java:128`~~ (2026-12-16 고침)
- ~~[소] 도가니·주입 쪽 상 순서 TC4는 태그 이름순. 주입 고리 각도는 정수 나눗셈. — `GuiResearchRecipe.java:1009,1205,1263`~~ (2026-12-16 고침)
- ~~[소] Thaumatorium 화면 상 숫자 0.5배 테두리, 넘길 때 스크롤 유지. — `GuiThaumatorium.java:154-247`~~ (2026-12-16 고침)
- ~~[소] 연구 첫 쪽 글 위치(TC4는 쪽 전체 25 내림). — `GuiResearchRecipe.java:269-283`~~ (2026-12-16 고침)
- ~~[소] 상 툴팁 색(첫 줄 하늘색). — `UtilsFX.java:963-969`~~ (2026-12-16 고침)
- ~~[소] 그림 아이콘 연구 27개의 완료 팝업에 아이콘이 없다. — `GuiResearchPopup.java` vs `client/ResearchPopup.java:85`~~ (2026-12-16 고침)
- ~~[소] Thaumonomicon 연결선 굵기(TC4 화면 픽셀 3), 열 수 있는 연구 그림 아이콘 맥동, 난이도 −1 보조 판. — `GuiResearchBrowser.java:345-367,840`~~ (2026-12-16 고침)
- ~~[소] Golem 화면 Fill·Use 글자색 0xFDFDFD, Liquid 코어 필터 툴팁. — `GuiGolem.java:140-182,441-452`~~ (2026-12-16 고침)
- 확인 못 함(화면으로 판단): 기계 부술 때 입자 그림, Deconstruction Table 위 아이템 블렌드, Thaumatorium 출력 높이, Pech 손 아이템 자리, Infernal Furnace 용암 효과·Fire 포커스 FXScorch·FXBeamBore·FXBeamPower·FXBeamWand 수치·FXSonic·FXShieldRunes·FXBubbleAlt·soulTrail·hungryNodeFX.
- ~~죽은 코드: `EldritchEffects.voidDraw`.~~ (TC4에도 없는 효과라 지움, 2026-12-16)
