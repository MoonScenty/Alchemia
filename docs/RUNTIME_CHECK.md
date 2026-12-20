# 게임 안에서 확인할 것

게임 테스트(616개)는 전용 서버 하나에서 규칙과 수치만 본다. 화면, 렌더, 소리, 조작, 세계의 모양, 여럿이 할 때의 동기화는 게임을 띄워야만 보인다. 그런 것을 여기 모았다. 기준은 TC4(1.7.10-4.2.3.5)다.

확인한 줄은 체크한다. TC4와 어긋나면 그 줄 밑에 적는다. 일부러 다르게 둔 것은 맨 아래 "버그가 아닌 것"에 모았다.

2026-12-15에 TC4 기준으로 다시 썼다. TC5 시절 목록에 있던 것 가운데 지운 기능(포탑, Autocaster, Aura Totem, Dioptra, Pattern Crafter, TC5 골렘과 봉인, Grappler 등)은 뺐다.

먼저 볼 것은 1장이다. 최근 TC4대로 고쳤는데 아직 화면으로 못 본 것이다.

## 0. 켜기 전후

- [ ] TC4 jar만 두고 켜도 `MissingJarsScreen`이 뜨지 않는다. TC4 jar를 빼면 뜬다.
- [ ] 로그의 "Imported … files" 줄과 "Not in the jars" 목록이 `LegacyAssets.withoutFour`와 같다.
- [ ] 로그에 빠진 텍스처·모델·소리 경고가 없다. 염소 뿔 소리와 셰이더 `Sampler2` 경고는 바닐라 개발 환경에서 나므로 빼고 본다.
- [ ] 로그에 레시피·태그·전리품 표·연구 데이터를 읽다 난 오류가 없다.
- [ ] 싱글 월드에 들어가도, 새 청크를 만들며 멀리 돌아다녀도 튕기지 않는다.
- [ ] 전용 서버를 띄우고 클라이언트로 접속해도 튕기지 않는다.
- [ ] 예전 월드를 열어도 깨지지 않는다. 채운 단지는 이제 하나씩만 쌓이므로, 여럿 쌓여 있던 칸은 불러올 때 사라질 수 있다.

## 1. 최근 바꿨는데 아직 화면으로 못 본 것 (2026-12-13~15)

### 블록 모양 (TC4 렌더러대로 다시 지음)

- [ ] 면 그림 방향: 아무 블록이나 아랫면과 북·동면을 본다. 그림이 TC4와 같은 방향으로 놓인다(1.7.10 `RenderBlocks` 규칙).
- [ ] Crucible
  - 안쪽 벽과 바닥에 그늘이 없다.
  - 물 높이와 색, 거품이 보인다.
- [ ] Item Grate: 안쪽 살이 `metalbase` 그림이다. 아이템 그림은 판과 덮개가 조금 내려가 있다.
- [ ] Jar·Void Jar 몸체, 관, 화로, 양초의 녹은 자국, Eldritch Lock, Fibrous Taint 천장 면이 바르게 보인다.
- [ ] Glyphed Stone과 Glowing Crusted Stone
  - 이웃이 단단하지 않은 쪽은 2px 들어가 있다.
  - 그늘이 없다.
- [ ] 주입 돌의 겉 그림은 그늘이 없다. Loot Urn·Crate는 AO가 있다.
- [ ] 부술 때 가루
  - Eldritch Altar·Obelisk·Cap: `obsidiantile`
  - Eldritch Lock: `deco_2`
  - Hungry Chest: `woodplain`
- [ ] Warded 블록(Focus of Warding)
  - 든 블록의 모양을 그대로 보인다.
  - Warded Glass의 이음도 이어진다.
- [ ] 양초 색이 TC4 색 표와 같다. 밝은 회색은 `0xA0A0A0`이다.
- [ ] Arcane Lamp는 늘 켜져 있다(빛 15). Lamp of Growth·Lamp of Fertility는 충전이 없으면 `_off` 그림에 빛 8이다.
- [ ] Taint Soil·Fibrous Taint의 풀 색과 Greatwood 잎 색은 바이옴 경계에서 둘레 3×3을 섞은 색이다.
- [ ] Alchemical Construct 두 가지 사이로 빛이 지나간다.
- [ ] 아이템 그림
  - Alchemical Furnace: 위아래에 윗면 그림, 옆에 앞면 그림
  - Amber Block: 모든 면이 윗면 그림
  - Arcane Pressure Plate: 1.3배 크기, 0.6 위
  - Levitator: 띠 두 개(초록, 옅은 보라)
  - Essentia Reservoir: 안 상자와 틀
  - 주입 돌
  - Loot Urn·Crate: 납작한 윗면 그림
  - Wooden Table·Deconstruction Table: 90° 돌아감
  - Recharge Pedestal·양초는 블록처럼 쥔다.
- [ ] Ancient Doorway·Runed Stone 아이템은 손과 창에 아무것도 그리지 않는다. TC4도 같으므로 이것이 맞다.

### TC4가 코드로 그리던 것

- [ ] 밸브
  - 막대에 `pipe_valve` 그림이 두께 있게 붙는다.
  - 돌릴 때 한 바퀴에 0.12씩 내려간다.
- [ ] 완드·지팡이·셉터
  - 막대, 마개, 포커스 상자가 TC4 `ModelWand` 모양이다.
  - 지팡이는 막대가 두 배이고 마개가 셋이다.
  - 셉터는 큰 마개와 둘레를 도는 룬 열 개가 있다.
  - Blaze 막대는 빛난다.
- [ ] 포커스
  - 색을 입힌 상자에 장식 그림(Hellbat, Trade, Warding)이 붙는다.
  - 속 그림(Pech, Portable Hole, Primal, Warding)도 함께 그려진다.
- [ ] 완드를 쓰는 동안
  - 손잡이 쪽을 축으로 60° 들어 올린다.
  - 노드에서 뽑거나 흔드는 포커스면 크게 흔든다.
  - Excavation·Fire·Shock이면 잘게 떤다.
- [ ] 완드를 바닥에 떨어뜨리거나 액자에 걸어도 가운데에 놓인다.
- [ ] 낱개 Wand Rod·Wand Cap 아이템이 TC4 `items/` 아이콘이다.
- [ ] 모델 UV가 맞다: Bellows 주머니, Arcane Bore 몸통·노즐, Eldritch Golem 앞 천.

### 시트 배치 (TC5와 달랐던 것)

- [ ] Research Table 화면
  - 섞기 단추: 두 접시가 차면 보이고, 구슬이 돌며, 누르면 0.2초 눌린 그림이 된다.
  - 쪽 넘김이 있고, 베끼기 값이 (184,224) 띠에 나온다.
  - 잉크가 없다는 알림이 제자리에 뜬다.
  - 룬 방향과 투명도, 빈 칸의 hex 판, 고정 칸의 색이 흐르는 구슬이 TC4와 같다.
  - 모르는 상은 검은 그림이다.
  - 상을 끌어서 놓는다.
  - 툴팁은 이름과 설명 두 줄이다.
- [ ] 연구 목록 배경이 짝수 픽셀에 붙어 흐리지 않다.
- [ ] HUD
  - 뒤틀림 막대 높이가 TC4와 같다.
  - 완드 다이얼은 vis가 조금만 바뀌어도 화살표가 뜬다.
- [ ] Runic Matrix(Infusion Matrix)
  - 켜질 때 조금씩 돌아가며 기운다.
  - 제작 중에는 흔들림이 커지고 후광 빛줄기가 보인다.
  - 아이템 그림의 여덟 돌이 저마다 돌아가 있다.
  - 블록 빛은 10이다.

### 그림이 빠졌던 것

- [ ] Thaumostatic Harness
  - 날 때 번개 고리 두 개가 `lightningring` 그림으로 돈다.
  - 떠 있는 동안 둘레 블록으로 번개가 튄다.
- [ ] Brain in a Jar 아이템: 뇌가 90° 돌아간 채 단지 안에 있다.
- [ ] Thaumometer 아이템 아이콘

### TC4와 다른 규칙 14가지를 고친 것

- [ ] 채운 Jar·Void Jar 아이템
  - 손과 창에서 내용물 높이가 보인다.
  - 라벨이 보이는 쪽을 향한다.
  - 툴팁은 "상 x 양"이고, 모르는 상은 가려진다.
  - 라벨은 보라색 줄로 쓰인다.
  - 하나씩만 쌓인다.
- [ ] Shock focus
  - 누르고 있는 동안 0.25초마다 쏜다(Chain Lightning은 0.5초).
  - Earth Shock은 한 번 클릭이다.
  - 쏘는 느낌이 어색하지 않다.
- [ ] Excavation
  - 돌을 8틱에 부순다.
  - 금 가는 그림이 첫 틱부터 자연스럽게 쌓인다.
- [ ] Tainted Grass·Tainted Plant·Spore Stalk 아이템
  - 창작 목록에서 Fibrous Taint 바로 뒤에 있다.
  - 이름과 그림이 따로이고, 색은 `0x6D4189`이다.
- [ ] 웅크리고 완드로 Crucible을 치면 물과 상이 쏟아진다. 끓어오르는 거품과 소리가 난다.
- [ ] 달리면서 던져도 포커스 투사체·Alumentum·Bottle of Taint가 더 멀리 날아가지 않는다. Fire focus 불씨는 완드 바로 앞에서 나온다.
- [ ] 새 플레이어로 처음 들어가면 원초 상마다 15~19점이 있다. Research Table 상 목록에서 본다.

### 2차 대조에서 고친 11가지 (2026-12-16)

- [ ] Goggles of Revealing
  - Crucible, Recharge Pedestal(완드·부적의 vis, 0도 보인다), 다 자란 Mana Pod, Energized Node, Filter(아이콘만) 위에 상이 뜬다.
  - Alchemical Furnace, Arcane Bore Base, 램프, Flux Scrubber 위에는 뜨지 않는다.
  - 모르는 상은 물음표 그림이다.
  - 눈을 돌리면 서서히 작아진다.
  - Note Block 음은 한 번만 그려진다.
- [ ] 오염 바닥(Tainted Crust·Taint Soil·Flesh Block·Fibrous Taint)을 맨손으로 캐도 드롭이 나오고, 캐는 속도도 보통이다. 피스톤으로 밀면 부서진다.
- [ ] Infusion이 Essentia Reservoir에서도 상을 빨아간다.
- [ ] Arcane Bore
  - 굴이 TC4처럼 넓게 도는 나선으로 파인다.
  - 굴의 빛은 블록 빛이 15보다 낮은 곳마다 놓인다.
- [ ] Thaumometer를 1인칭으로 들면 화면에 대상 이름, 상, 노드 종류가 뜬다. 글자가 뒤집히거나 사라지지 않는지 본다.
- [ ] Thaumostatic Harness를 차면 화면 왼쪽에 연료 계기와 하네스 아이콘이 뜬다. 날 때 아이콘이 움직인다.
- [ ] Excavation 빔
  - 완드 끝에서 초록 빔 세 가닥이 돌며 나간다.
  - 블록에 닿으면 끝이 넓어지고 불꽃이 튄다.
  - 다른 플레이어의 빔은 몸 가운데에서 나온다.
- [ ] Infusion 효과
  - 작업 중 가운데 받침에서 보라 룬이 피어오른다.
  - 받침의 아이템 조각과 보라 불꽃이 Matrix로 날아든다.
  - 경험치를 낼 때는 플레이어에게서 초록 불꽃이 날아든다.
- [ ] Focal Manipulator
  - 값이 100으로 나눈 소수로 보인다.
  - 진행 막대가 상 색으로 칠해지며 줄어든다.
  - 준비 아이콘은 늘 보이고, 빈 막대는 시작할 수 있을 때만 보인다.
  - 반짝이가 다음 칸 위와 막대에서 나온다.
- [ ] Arcane Worktable
  - 연구하지 않은 레시피는 값 원이 뜨지 않는다.
  - vis가 모자라면 결과 칸에 흐린 결과물과 경고 글이 보인다.
- [ ] Golem은 모든 나무 문과 울타리 문을 열고 지나간다.
- [ ] Inhabited Zombie는 아기나 닭 기수로 나오지 않고, Crimson 갑옷만 입는다.
- [ ] Tainted Land 땅 위에 Fibrous Taint가 흔히 깔려 있다.
- [ ] Shock focus 같은 대상 고르기가 움직이는 몹에도 잘 맞는다.

### 연구 페이지 (2026-12-16)

- [ ] Infusion Enchantment 연구의 마법부여 페이지
  - 인챈트 이름과 단계가 1초마다 바뀐다.
  - 필요한 레벨과 상 양이 단계에 맞춰 바뀐다.
  - 둘레 재료가 원으로 놓인다.
- [ ] 재료 건너뛰기
  - 다른 연구가 만드는 재료에 마우스를 올리면 툴팁 끝에 "눌러서 만드는 법 보기"가 붙는다.
  - 누르면 그 연구의 그 페이지로 간다.
  - 아래 가운데 돌아가기 표시를 누르면 앞 페이지로 돌아온다.
  - 책을 닫으면 돌아가기 기록이 지워진다.
- [ ] 페이지 넘김 화살표와 돌아가기 표시가 천천히 커졌다 작아진다.

### 1차 대조 남은 메모 (2026-12-16)

- [ ] Runed Stone과 Crab Spawner를 섬세한 손길 곡괭이로 캐도 경험치 구슬이 나온다.
- [ ] 창작 탭에 Charged Obsidian Totem이 있다. 놓으면 노드가 든 토템이 되고, 부수면 터지면서 Obsidian Tile이 나온다.
- [ ] Thaumometer로 Research Table을 살피면 Table의 상에 Mind가 더해져 보인다.
- [ ] Research Notes가 1개씩만 쌓인다. 다 푼 노트를 복사하면 탁자의 원본은 그대로 있고, 복사본이 내 가방으로 온다.
- [ ] Hilltop Stones 밑 메움이 모래 땅에서는 모래, 돌산에서는 Grass Block이다.
- [ ] 새 마을의 Wizard Tower에서 Wizard가 탑 밖 문 옆에 서 있다.
- [ ] 설정의 `regenKey`를 바꾸고 `regenCinnabarOre`를 켠 뒤 예전 세계를 열면 이미 만든 청크에 Cinnabar Ore가 더 생긴다. 로그에 다시 만든 청크 수가 찍힌다. 토템은 새로 생기지 않는다.

### 확인 못 한 항목 대조 (2026-12-16)

- [ ] Portable Hole로 두께 3인 벽을 뚫으면 끝 층까지 3×3으로 뚫린다. 물을 겨눠도 쓸 수 있다.
- [ ] Warding도 물을 겨눌 수 있다. Equal Trade는 물을 지나쳐 그 뒤 블록을 바꾼다.
- [ ] Pech 포커스 구슬이 몹 가까이 지나기만 해도 터진다.
- [ ] Shock 포커스가 남긴 전기 땅은 아주 오래 캐면 부서진다.
- [ ] Excavation으로 진흙과 눈을 팔 때는 돌보다 느리다.
- [ ] 던전 상자를 여러 개 열면 Thaumcraft 물건이 상자마다 두세 개쯤 들어 있다. 요새 서재에는 Knowledge Fragment가, 마을 대장간에는 Thaumium Ingot이 자주 나온다.
- [ ] 상자에서 나온 Vis Stone에 비스가 조금 들어 있다(원초마다 0~4).
- [ ] Runic Matrix 둘레에 블록이 하나라도 있으면 완드로 쳐도 Infusion Altar가 되지 않는다.
- [ ] Goggles of Revealing의 상이 Aer·Bestia·Lucrum·Metallum·Pannus·Sensus다. 상이 일곱 개 이상인 아이템은 여섯 개만 보인다.
- [ ] Research Table
  - 같은 연구로 노트를 여러 번 만들면 시작 상의 자리가 매번 같다.
  - 다 푼 노트는 깔때기로 탁자에 넣을 수 없다.
  - 이미 배운 연구의 노트나 Crimson Rites를 쓰면 아무 일도 없다(메시지 없음).
  - 노트를 만들 때 갑옷 칸이나 왼손에 든 Scribing Tools와 종이는 쓰지 않는다.
  - 오버월드 y 129 이상에서 탁자가 공기 보너스를 받는다(y 169, 193 이상이면 더 자주).
- [ ] Thaumonomicon의 Sceptre 페이지가 철+나무, 금+Greatwood, Thaumium+Silverwood를 1초마다 번갈아 보이고, 비용도 따라 바뀐다.
- [ ] Runic Augmentation 페이지가 Thaumaturge's Robes 강화 0~4단계를 번갈아 보인다. 둘레의 Salis Mundus 수, 에센시아, 불안정도가 함께 바뀐다.

### 주석·은·납 (2026-12-16)

- [ ] 다른 모드 없이 켜면 창작 탭과 JEI에 주석·은·납 조각, 군집, Silver Cap이 없다. Thaumonomicon에도 그 연구가 없다.
- [ ] 은 주괴를 넣는 모드(`c:ingots/silver`)와 함께 켜면
  - Thaumaturgy에 Silver Caps 연구가 보인다(Gold Caps와 Infusion 다음).
  - 은 조각 다섯으로 Inert Silver Cap을 만들고 주입으로 Silver Cap을 얻는다. Silver Cap 완드는 공기·흙·불·물을 조금 덜 쓴다.
  - 은 주괴 하나가 은 조각 아홉이 되고, 아홉은 다시 그 모드의 은 주괴가 된다.
- [ ] 주석·은·납 광석이 있는 모드와 함께 켜면 Alchemy에 정제·변환 연구가 보인다. 도가니에서 광석이 군집으로, 조각 하나가 셋이 된다.
- [ ] 그 군집을 구우면 그 모드의 주괴 둘이 나온다. Infernal Furnace에서는 조각이 보너스로 나온다.
- [ ] Pickaxe of the Core로 그 광석을 캐면 군집이 나온다. Pech가 그 군집을 판다.
- [ ] 강철·청동·우라늄·루비 같은 재료를 넣는 모드와 함께 켜면, 그 재료를 스캔했을 때 상이 나온다(예: 강철 주괴 Metallum 3·Ordo 1).

### 8장 마무리 (2026-12-16)

- [ ] Magic Mirror가 내보내는 아이템이 거울 한가운데 높이에서 나온다.
- [ ] Boots of the Traveller는 모루에서 가죽으로 고쳐지지 않는다.
- [ ] 설정에서 나무 생성을 끄면 Cinderpearl도 생기지 않는다.

### 그림과 화면 맞추기 (2026-12-16)

- [ ] Arcane Bore가 캘 때 그 블록 조각(가끔 초록 반짝이)이 굴착기 앞으로 날아온다. 바닐라 부서짐 입자는 없다.
- [ ] Arcane Bore 화면의 부러진 곡괭이 표시가 곡괭이 아이템 아래에 깔린다.
- [ ] Paving Stone of Travel을 밟으면 초록 반짝이가 나고, 신속·점프 강화 효과의 입자와 아이콘이 보인다.
- [ ] 인벤토리 상 표시
  - 마우스 오른쪽 위에 한 줄로 뜬다.
  - 아이콘 뒤 원이 조금 크고 색이 입혀지지 않았다.
  - 숫자는 그림자 대신 검은 테두리다.
- [ ] Arcane Worktable
  - 상 원의 숫자가 작은 흰 숫자에 검은 테두리다(모자라도 빨갛지 않다).
  - 상 원이나 결과 칸에 마우스를 올려도 툴팁이 없다.
- [ ] Alchemical Furnace 유리에 마우스를 올려도 툴팁이 없다.
- [ ] Thaumatorium: 고를 수 있거나 고른 출력은 회색으로 깜빡이고, 다 찬 뒤 다른 것은 그대로 보인다.
- [ ] Fortress 가슴이나 Void Robe 가슴을 입으면 망토가 안 보인다.
- [ ] Focal Manipulator 업그레이드 툴팁이 마우스가 아니라 화면 오른쪽 위 고정 자리에 뜨고, 설명이 흰 글씨로 줄바꿈된다.
- [ ] 연구 페이지
  - 비전 작업대 페이지의 상 줄 왼쪽에 흐린 완드 그림이 있다.
  - 화살표·PageUp·PageDown 키로는 넘어가지 않는다.

### 포커스 키와 바퀴 (2026-12-16)

- [ ] 완드를 들고 포커스 키(V)를 누르면 바로 바퀴가 뜬다. 짧게 눌러도 다음 포커스로 넘어가지 않는다.
- [ ] 웅크린 채 누르면 끼운 포커스가 빠진다.
- [ ] 바퀴
  - 열릴 때 커지면서 포커스들이 4분의 1 바퀴 돌아 자리 잡는다.
  - 키를 떼면 마우스 아래 포커스를 끼우고 줄어들며 닫힌다.
  - 클릭으로 고르면 키를 뗄 때까지 다시 열리지 않는다.
  - 마우스를 올린 포커스는 천천히 커지고, 떠나면 천천히 작아진다.
  - 툴팁은 화면 왼쪽 위에 뜨고 이름이 하늘색이다.

### 동작 맞추기 (2026-12-16)

- [ ] Liquid Death 안에서 헤엄칠 수 있고, 숨이 줄고, 몸에 붙은 불이 꺼진다.
- [ ] Flux Goo
  - 2단 이상 쌓인 칸에는 블록을 놓을 수 없다.
  - 위에서 떨어지면 낙하 피해를 그대로 받는다.
- [ ] Fibrous Taint는 밑의 블록을 부숴도 남는다(둘레가 모두 오염 블록일 때만 사라진다).
- [ ] Greatwood·Silverwood 잎은 원목에서 다섯 칸 넘게 떨어지면 썩는다.
- [ ] Lumber Golem이나 Elemental Axe로 원목을 베면 둘레 잎이 10초쯤 안에 떨어진다.
- [ ] Eldritch Altar·Capstone을 부숴도 둘레 엘드리치 석조가 지워지고 작게 터진다.
- [ ] 쿨다운이 있는 포커스는 시전이 실패해도(vis 부족 등) 다시 쓰기까지 기다린다.
- [ ] Equal Trade는 바꾼 블록 수만큼만 vis를 쓴다.

### 작은 값 맞추기 (2026-12-16)

- [ ] Crusted Opening은 곡괭이로 빨리 캐지고, 빛 4로 어둡게 빛나며, 캐면 경험치가 나온다.
- [ ] Eldritch Portal은 빛 15로 밝다. 위나 아래 엘드리치 블록을 부수면 사라진다.
- [ ] Ancient Locking Mechanism 빛이 5로 어두워졌다.
- [ ] Amber Block·Amber Bricks
  - 위에 몹이 생긴다.
  - 레드스톤 신호가 통한다.
  - 폭발로 부서지면 아무것도 떨어지지 않는다.
- [ ] Cinderpearl·Vishroom을 가리킬 때 테두리가 Shimmerleaf와 같은 크기다.
- [ ] Focal Manipulator는 Focal Manipulation 연구 없이 누르면 열리지 않고 빨간 글이 뜬다.
- [ ] Arcane Pedestal(아이템이 있으면 15)과 Recharge Pedestal(완드의 vis 양)에서 비교기 신호가 나온다.
- [ ] 완드에 내구도 막대가 없다. Jar를 맨손으로 쳐도, Equal Trade로 블록을 골라도 액션바 글이 뜨지 않는다.
- [ ] Primal 구슬이 가까이서 터지면 쏜 사람도 다친다.
- [ ] `/thaumcraft warp <플레이어> add` 때 받는 사람에게 속삭임 소리와 보라색 알림이 간다.
- [ ] Eldritch Ring은 돌, 모래, 단단한 얼음, 잔디, 자갈, 흙 위에만 생긴다(심층암 위에는 없다).

### 그 앞의 TC4 옮기기 (2026-12-13~14)

- [ ] 노드
  - 상마다 한 겹씩, 종류 겹 하나가 그려진다.
  - Goggles of Revealing을 쓰면 64칸 안에서 벽 너머로 보인다.
  - Thaumometer로 바라보는 동안은 48칸까지 보인다.
  - 완드로 뽑을 때 줄기가 이어진다.
  - 노드끼리 번개가 친다.
  - Hungry 노드로 블록 조각이 빨려 든다.
  - 부술 때 터지는 그림이 나온다.
- [ ] 비스 망
  - 중계기 사이 빔은 평소 흐리고, 고글을 쓰면 진하다.
  - vis가 흐를 때 그 상 색으로 번쩍인다.
  - 끌어쓸 때 노드에서 반짝이가 날아온다.
- [ ] 결정
  - Crystal Cluster의 상자 여섯 모양과 일렁이는 빛, 이따금 튀는 불꽃
  - Infused Stone 덧그림은 어두운 곳에서도 밝다. 때리면 반짝인다.
  - Strange Crystals
- [ ] Warded Glass
  - 이웃끼리 연결 그림이 이어진다.
  - 때리면 맞은 면에 파문이 번진다.
- [ ] 돌 그림
  - Ancient Stone 면마다 `es_1~4`가 섞인다.
  - Ancient Rock은 2×2로 깔린다.
  - Eldritch Stone은 `es_5~8`이다.
- [ ] Elemental Pickaxe를 우클릭하면 5초 동안 광석·물·용암이 벽 너머로 보인다.
- [ ] Elemental Axe·Elemental Shovel·Primal Crusher로 더 부순 블록의 드랍이 꼬리를 남기며 날아온다.
- [ ] 연구 목록(TC4 `GuiResearchBrowser`)
  - 끌어 옮기면 부드럽게 따라온다.
  - 선이 흔들리는 곡선이다.
  - 탭은 왼쪽 9개이고, 넘치면 오른쪽에 붙는다.
  - 잠긴 연구 툴팁은 은하 문자로 보인다.
  - 뒤틀림 연구 뒤에는 소용돌이가 돈다.
  - 새로 배운 연구에는 반짝이가 붙는다.
- [ ] 오른쪽 아래 알림
  - 연구 점수, 상 발견, 단서, 뒤틀림 증감, 스캔 실패가 뜬다.
  - 날아가는 상 아이콘이 보인다.
  - 연구를 마치면 완료 배너가 뜬다.
- [ ] Deconstruction Table: 위에 Thaumometer와 돌아가는 물건, 도는 상이 보인다.
- [ ] Outer Lands
  - Eldritch Nothing의 드러난 면에 우주 그림이 보인다.
  - Impassable 벽은 보이지 않는다.
  - Runed Stone 함정이 번개를 치고 룬 입자를 낸다.
- [ ] Obsidian Totem의 옆면이 위아래 토템에 따라 바뀐다. Mana Pod 꼬투리가 자란다.
- [ ] Golem
  - 재질·장신구·코어·업그레이드 아이콘이 보이고, 다치면 상처 그림이 생긴다.
  - Golemancer's Bell·Golem Placer를 들면 표시와 집, 연결선이 보인다.
  - Golem 화면
- [ ] Traveling Trunk: 몸과 아이템 그림, 화면
- [ ] 셰이더: Unnatural Hunger, Sun Scorned. 설정 shaders를 끄면 꺼진다.
- [ ] Eldritch Guardian·Eldritch Warden의 비명 반구
- [ ] Spawn Egg 색

## 2. 화면

각 화면에서 볼 것:
- 판 배치가 TC4 그림과 맞는가
- Shift-클릭과 칸 동기화가 맞는가
- 멀어지면 닫히는가

화면 목록:
- [ ] Thaumonomicon
  - 연구 목록과 연구 페이지
  - 레시피를 1초마다 돌려 보이는 페이지
  - 다른 연구를 알아야 보이는 글
  - Thaumonomicon Cheat Sheet(설정 `allowCheatSheet`)
- [ ] Research Table: 노트 퍼즐, 육각 칸, 사슬 선, Research Duplication 버튼
- [ ] Arcane Worktable: vis 비용 표시, 완드 칸
- [ ] Deconstruction Table
- [ ] Alchemical Furnace
- [ ] Thaumatorium
- [ ] Arcane Bore
- [ ] Arcane Spa
- [ ] Focal Manipulator
- [ ] Focus Pouch
- [ ] 포커스 바퀴
- [ ] Hand Mirror
- [ ] Pech 교환
- [ ] Golem
- [ ] Traveling Trunk
- [ ] Thaumostatic Harness(단지 칸 하나)
- [ ] JEI: 비전 작업대·도가니·주입 세 범주, 상 줄, 작업대로 재료 옮기기

## 3. HUD와 겹쳐 그리는 것

- [ ] Thaumometer
  - 스캔하는 동안 `cameraticks` 소리가 나고 룬 입자가 뜬다.
  - 대상이 바뀌면 끊긴다.
  - 이미 읽은 것은 스캔하지 않는다.
- [ ] 툴팁의 상
  - 아직 발견하지 못한 상은 가려진다.
  - 설정을 켜면 다 보인다.
- [ ] 완드 vis 다이얼(설정 "다이얼 아래"로 자리가 바뀐다)
- [ ] Runic Shielding 막대
- [ ] Sanity Checker 오버레이
- [ ] 뒤틀림 안개와 화면 효과
- [ ] Goggles of Revealing: 노드, 블록 위 표시(단지, Arcane Ear, Recharge Pedestal)
- [ ] 노트 보기
- [ ] Elemental Shovel 미리보기
- [ ] Equal Trade 미리보기
- [ ] 아이템 툴팁: 완드, Research Notes, 정수, 주입 마법부여
- [ ] 클라이언트 설정: color blind, crooked, 빛나는 taint

## 4. 조작

- [ ] 기본 키가 다른 키와 겹치지 않는다.
  - 포커스 바꾸기: V
  - 도구 설정: G
  - 하네스: H
- [ ] 포커스 바꾸기 키(V)
  - 짧게 누르면 다음 포커스로 넘어간다.
  - 누르고 있으면 바퀴가 열리고, 떼면 고른다.
- [ ] Golemancer's Bell을 든 채 V를 누르면 표시가 모두 지워진다.
- [ ] `/thaumcraft`, `/thaum`, `/tc`가 모두 자동완성되고 같은 하위 명령(`help`, `research`, `aspect`, `warp`)을 받는다.
- [ ] 완드로 시전하면 쿨다운 동안 아이템이 회색으로 식는다.
- [ ] Thaumostatic Harness
  - H로 켜고 끈다.
  - 달리면 빨라진다.
  - 단지 에너지가 다 떨어지면 꺼진다.

## 5. 블록과 아이템 렌더

- **장치**
  - [ ] Crucible, Arcane Alembic, Alchemical Furnace, Advanced Alchemical Furnace
  - [ ] Infusion Matrix, Arcane Pedestal, Recharge Pedestal(떠 있는 아이템)
  - [ ] Centrifuge, Crystallizer, Thaumatorium(결과물이 2초마다 바뀐다)
  - [ ] Bellows, Infernal Furnace(이어 붙는 그림)
  - [ ] 관: 밸브 손잡이, Buffer·Directional 띠, 닫힌 면 숨김
  - [ ] Essentia Mirror, Magic Mirror
  - [ ] Essentia Reservoir: 담긴 상 색이 돌아가며 보인다.
  - [ ] Brain in a Jar, Node in a Jar
  - [ ] Node Stabilizer와 Advanced Node Stabilizer의 팔과 붉은 빛, Node Transducer
  - [ ] Vis Relay
  - [ ] Arcane Bore와 그 받침
  - [ ] Hungry Chest: 블록과 아이템
  - [ ] Research Table(두 칸), Wooden Table, Deconstruction Table, Arcane Worktable, Focal Manipulator
  - [ ] Flux Scrubber, 램프 셋
  - [ ] 깃발, Ethereal Bloom, Mana Pod
- **엘드리치**
  - [ ] Eldritch Obelisk, Eldritch Altar와 Capstone
  - [ ] Ancient Locking Mechanism
  - [ ] Eldritch Portal
  - [ ] Eldritch Nothing
  - [ ] Crab Spawner
- [ ] 오라 노드, 들고 있는 노드
- **아이템**
  - [ ] 완드·지팡이·셉터의 막대·마개 조합
  - [ ] Crystal Cluster 아이템
  - [ ] Thaumometer 모델
  - [ ] 장치 아이템 렌더
  - [ ] Primal Arrow
- **입는 것**
  - [ ] 방어구 모델: Fortress, Void Robe, Crimson Cult
  - [ ] 하네스 레이어
  - [ ] Runic Shielding 룬

## 6. 몹

모양, 걷기·공격 동작, 맞을 때 색, 떨굼을 본다.

- [ ] Pech, Wisp, Fire Bat
- [ ] Angry Zombie, Inhabited Zombie
- [ ] Eldritch Guardian, Eldritch Crab, Eldritch Warden, Eldritch Golem, Eldritch Orb
- [ ] Crimson Cultist, Cultist Leader, 진홍 차원문
- [ ] Mind Spider
- [ ] Taint Crawler, Taint Swarm, Taint Spore, Taint Spore Swarmer, Taintacle, 오염된 동물, Thaumic Slime(크기 체계)
- [ ] Golem: 재질·장신구·코어 조합, 들고 있는 것, Dart, 낚시 찌
- [ ] Traveling Trunk
- [ ] 챔피언 표시 효과, 보스 체력 막대와 알림 문구

## 7. 파티클과 효과

- [ ] 효과 묶음별
  - 노드와 비스 망
  - Brain in a Jar
  - 챔피언
  - Crucible(끓어오름, Cauldron을 바꿀 때 반짝임)
  - 주입(튕김, 완성, 제단 세우기)
  - 교단(등장 연기)
  - 엘드리치
  - Fire Bat
  - Golem
  - Magical Forest
  - Nitor
  - Outer Lands
  - Sane Soap
  - 오염(Bottled Taint 터짐, Tainted Crust)
  - Wisp
  - Paving Stone of Warding
  - Focal Manipulator
  - Static·Sapping Field
- [ ] 주문
  - Fire·Frost·Primal 발사체의 자취와 닿을 때
  - Shock의 불꽃과 사슬 번개
  - Excavation
  - Pech Blast·Alumentum의 자취
  - Portable Hole
- [ ] 파티클을 '적게'로 낮추면 우리 파티클도 줄어든다.

## 8. 소리

- [ ] 소리 이벤트가 모두 TC4 jar에서 읽혀 나온다. `/playsound thaumicrekindled:` 자동완성으로 하나씩 들어 본다.
- [ ] 자막이 문구로 나온다(코드 키가 보이지 않는다).
- [ ] 자주 듣는 소리의 음량·음높이가 TC4와 비슷하다.
  - Crucible 거품
  - 완드 시전
  - Shock
  - Golem
  - Pech
  - 주입
- [ ] Arcane Ear: 붙은 블록의 악기 소리로 울린다.

## 9. 세계

`/locate biome`, `/locate structure`, `/place feature`로 찾아다닌다.

- **바이옴**
  - [ ] Magical Forest: 풀·잎·물 색, 꽃·풀·수련·버섯, Vishroom, Big Magic Tree, Mana Pod. 설정으로 빈도와 파란 숲이 바뀐다.
  - [ ] Eerie: 하늘·물·잎 색, 나오는 몹
  - [ ] Tainted Land: 자연 생성과 장식
  - [ ] Eldritch
- [ ] 광석: Infused Stone 여섯, Amber, Cinnabar
- [ ] 나무
  - Silverwood: 둥근 잎, 옹이 속 Pure 노드, 반짝이는 잎
  - Greatwood: 2×2 몸통 두 층, 넓은 위층 잎
- **구조물**
  - [ ] Mound
  - [ ] Eldritch Ring과 그 미로
  - [ ] Hilltop Stones(높이 85 이상)
  - [ ] Obsidian Totem
  - [ ] 마을 Wizard Tower와 Banker Home(사막 마을 포함)
  - [ ] 사막·정글 신전과 마녀 오두막 위의 노드
- [ ] 오라 노드 분포. 굴 속에도 생긴다.
- **Outer Lands**
  - [ ] Oculus로 제단을 열고 들어가고 나오기
  - [ ] 미로 방: 둥지, 서재, 통로, 함정, 딱지, 오염, 거미줄, 열쇠 방
  - [ ] 보스 방과 자물쇠
  - [ ] 하늘·안개

## 10. 여럿이 함께

전용 서버에 두 클라이언트로 들어가 본다.

- [ ] 연구, 상 점수, 뒤틀림이 각자에게 맞게 보인다.
- [ ] 같은 화면(Pech, 장치)을 둘이 동시에 열어도 칸이 꼬이지 않는다.
- [ ] 남이 쓴 주문·주입·골렘의 파티클이 다른 사람에게도 보인다.
- [ ] 하네스 비행이 서버 비행 검사에 걸려 쫓겨나지 않는다.
- [ ] 다른 차원끼리 Magic Mirror·Essentia Mirror로 아이템과 에센시아를 보낼 수 있다.
- [ ] 결계 블록·Arcane Door·Arcane Pressure Plate가 주인과 열쇠를 받은 사람에게만 열린다.

## 11. 오래 켜 두기

- [ ] 저장하고 다시 켜도 상태가 남는다.
  - 주입하던 일
  - 골렘과 그 표시
  - 단지 라벨
  - 관 설정
  - 노드, Node in a Jar의 노드 ID
  - Traveling Trunk
- [ ] 오염이 몇 시간 동안 퍼져도 틱이 밀리지 않는다. 설정으로 번짐을 끄면 퍼지지 않는다.
- [ ] 골렘 여럿과 긴 관망을 켜 둬도 메모리가 계속 늘지 않는다.

## 12. 숫자 밸런스 (직접 플레이한 뒤)

- [ ] vis 비용과 노드 재생 속도
- [ ] 뒤틀림이 쌓이는 속도
- [ ] 오염이 퍼지는 속도
- [ ] 골렘 작업 속도
- [ ] 챔피언 빈도

## 버그가 아닌 것 (TC4와 일부러 다르게 둔 것)

게임에서 보고 버그로 적지 않도록 모았다. 자세한 까닭은 PORTING_PLAN과 TC4_GAPS에 있다.

- 포커스 바꾸기 키는 F가 아니라 V다. F는 바닐라 손 바꾸기 키다.
- Fire Bat 악마의 체력은 15다. TC4는 버그로 5가 된다.
- Eldritch Ring의 깃발은 넷 다 제단을 향한다.
- Outer Lands에서 나올 때는 미로마다 연 차원문으로 돌아간다. TC4는 둘레 128칸에서 가장 가까운 차원문을 찾는다.
- Levitator 띠는 블록 빛 11만 쓴다. 1.21은 하늘 빛을 0으로 강제할 수 없다.
- Node in a Jar를 만들 때 단지가 줄어드는 애니메이션이 없다.
- Deconstruction Table 위의 Thaumometer는 바닥에 떨어진 아이템 모양으로 그린다.
- Golem 장신구는 놓자마자 효과가 든다(Top Hat 체력, Mace 피해). 쿠키의 속도 효과는 없다. 멈춘 골렘은 물에서 뜨지 않는다.
- Wisp는 TC4가 의도한 4×4 프레임으로 그린다. TC4는 UV가 깨져 있었다.
- 1.21에 맞춘 것: 심층암 광석, Raw Cinnabar와 제련, 발전과제, 상자 전리품 가중치. 1.21에 은·주석·납이 없어 Silver Wand Cap과 그 금속 변환·순수화가 없다.
