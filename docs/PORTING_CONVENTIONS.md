# 포팅 규칙

Thaumcraft 4.2.3.5 (MC 1.7.10)의 기능을 Minecraft 1.21.1 / NeoForge 21.1 로 새로 구현하는 모드. 모드 ID `thaumicrekindled`, 기본 패키지 `me.moonscenty.thaumicrekindled`.

## 포팅 원칙

- **TC4에 없는 것은 구현하지 않는다**(2026-12-13). TC4에 짝이 없는 효과·그림·동작을 다른 TC4 것으로 대신 채우지 않는다. 빠진 채로 두고 PORTING_PLAN에 "TC4에 없음"으로 적는다. TC5에만 있는 게임플레이 기능을 통째로 없앨지는 MoonScenty에게 확인한다.
- 원본 코드를 복사하거나 줄 단위로 옮기지 않는다. 디컴파일 소스는 **기능·수치·동작을 확인하는 용도**로만 읽고, 구현은 1.21.1 방식으로 새로 작성한다.
- 원본의 텍스처·모델·사운드·문서 텍스트도 저장소에 넣지 않는다 (Thaumcraft는 All Rights Reserved).
- **원본 에셋은 플레이어의 jar에서 읽어 온다.** 게임의 `mods/` 폴더에 Thaumcraft 4(1.7.10) jar를 두면 `client/legacy/`가 실행 중에 필요한 것만 꺼내 내장 리소스팩으로 내준다. 디스크에 풀어 놓지 않는다. 개발 중에는 `run/mods/`이고 `run/`은 이미 `.gitignore`에 있다. FML은 이 jar를 옛 Forge용이라며 건너뛰고(`ModDiscoverer`의 경고 한 줄) 아무것도 불러오지 않는다. 클라이언트는 그 경고를 시작할 때 화면(`LoadingErrorScreen`)으로도 띄우는데, 오류가 없고 경고가 모두 원본 jar에 대한 것이면 `OriginalJarWarnings`가 그 화면을 건너뛴다(화면의 비공개 필드를 이름으로 읽으므로 NeoForge가 바뀌면 다시 볼 것). 2026-10-21까지는 따로 둔 `legacy/` 폴더였다.
  - 무엇을 어디서 꺼낼지는 `LegacyAssets`에 단계별로 적는다. 우리 파일 경로 하나에 TC4 jar 안의 경로를 적는다. 2026-12-13부터 TC5 jar는 읽지 않는다(그전에는 TC5, TC4 순으로 찾았다).
  - TC4에 같은 것이 없는 우리 파일은 `withoutFour`에 출처 없이 적는다. datagen은 이것도 "있는 파일"로 알고, 게임에서는 빠진 그림·모델로 보이며 가져오기 로그의 "Not in the jars" 목록에 나온다. 이 목록이 TC4로 옮기는 2단계의 할 일이다.
  - **TC4 jar는 실행 필수다**(2026-10-10, 2026-12-13까지는 TC5 jar도). 클라이언트는 시작할 때(`ThaumicRekindledClient` → `LegacyAssetImporter.missingJars()`) jar가 있는지 보고, 없으면 타이틀 화면 대신 `MissingJarsScreen`을 띄운다(2026-10-15부터). 빠진 jar의 CurseForge 다운로드 페이지(바닐라 링크 확인 창을 거친다), `mods` 폴더 열기, 게임 종료 버튼이 있고 Esc로 닫히지 않는다. 원본 라이선스상 배포는 작성자만 할 수 있으므로 자동으로 내려받지 않는다. jar는 이름이 아니라 안의 `mcmod.info` 버전으로 가린다. 데이터 생성(`runData`)과 게임 테스트 서버는 그림을 쓰지 않으므로 검사하지 않는다.
  - **저장소에는 대체 그림·모델을 두지 않는다**(2026-10-10 정리). 원본에 있는 것은 전부 jar에서 오고, 렌더러에도 "jar가 없으면" 갈래가 없다. 저장소에 남는 것은 원본에 없는 것(심층암 광석, Raw Cinnabar)과, 원본 그림을 입히는 간단한 모델(단지 몸체 등), 화면 셰이더뿐이다.
  - 블록·아이템 모델 파일은 원본 그림 경로(`block/legacy/…`, `item/legacy/…`)를 그대로 쓴다. datagen은 jar 없이 돌므로 `DataGenerators.knowImported`가 `LegacyAssets`의 대상 경로를 "있는 파일"로 알려 준다. 새 원본 그림을 모델에서 쓰려면 `LegacyAssets`에 먼저 적는다.
  - 원본이 회색 그림에 코드로 색을 입혔으면(`getColorFromItemStack`, `colorMultiplier`) `.tinted()`로 색을 구워 넣는다. 색은 jar 안의 클래스를 `javap -c`로 열어 확인한다.
  - **코드로 쓰인 모델**(`ModelBase`를 상속해 생성자에서 상자를 쌓는 것)은 `LegacyModelReader`가 생성자 바이트코드를 데이터로 읽어 모양을 꺼낸다. 원본 코드를 실행하지도, 숫자를 옮겨 적지도 않는다. 꺼낸 것은 `LegacyModelBaker`가 `ModelPart`로 굽는다. 무엇을 언제 보이고 숨길지(렌더 메서드의 판단)는 우리가 새로 짠다.
  - 원본 모델 전용 시트는 `.forModel(키)`로 묶는다. 모델을 못 읽었을 때 쓸모없는 시트까지 들고 오지 않도록.
- **사 온 에셋은 저장소에 넣지 않는다.** 쓰는 것과 공개 저장소에 원본 파일을 두는 것은 다른 일이고, 파는 쪽 약관은 대개 뒤쪽을 막는다. 지금은 그런 에셋이 없다(로브와 요새 갑옷의 사 온 메시는 원본 모델로 바꾸며 걷어냈다).
- **예외**: 원본이 제3자의 공개 라이선스 에셋을 가져다 쓴 경우에는 그 출처에서 직접 가져와 라이선스대로 표기하고 쓸 수 있다. 지금은 그런 에셋이 없다(상 아이콘도 jar에서 읽는다). 반드시 출처와 라이선스를 확인한 뒤 [CREDITS.md](../CREDITS.md)에 적는다.
- **텍스처가 필요한 작업은 진행 전에 MoonScenty에게 확인받는다.** 필요한 텍스처 목록(파일 경로, 크기, 용도)을 정리해 먼저 보고하고, 임의로 텍스처를 만들거나 가져오지 않는다.
- 1.8.9 관용구를 그대로 가져오지 말고 현재 대응물을 쓴다:
  - 메타데이터/NBT 아이템 변형 → 개별 아이템 + Data Components
  - `IExtendedEntityProperties`, 플레이어 NBT → Data Attachments
  - TileEntity + `ITickable` → BlockEntity + `BlockEntityTicker`
  - 하드코딩된 레시피·상 부여·연구 → 데이터팩 (커스텀 RecipeType, 데이터맵/리로드 리스너) + datagen
  - `SimpleNetworkWrapper` 패킷 → `CustomPacketPayload` + `StreamCodec`
  - OreDictionary → 태그
  - TESR/GL 직접 호출 → BlockEntityRenderer + RenderType/VertexConsumer
  - Baubles 의존 → 자체 슬롯 없이 시작, 필요 시 Curios 선택적 연동
- 포팅 순서와 진행 상황은 [PORTING_PLAN.md](PORTING_PLAN.md)에 기록한다. 단계마다 "원본과 다른 점"과 "남은 것"을 적는다.
- 원본(TC4)과 어긋난 점은 [TC4_GAPS.md](TC4_GAPS.md)에 모은다. 고친 것은 줄을 긋고 날짜를 적는다.

## 참고 자료 (저장소 밖)

- `C:\Users\im\Desktop\thaumref\Thaumcraft-1.8.9-5.2.4.jar` — 원본
- `C:\Users\im\Desktop\thaumref\src\thaumcraft\` — 디컴파일 + MCP 이름 적용본. **여기를 읽는다.**
- `C:\Users\im\Desktop\thaumref\decompiled\` — Vineflower 원출력 (SRG 이름, assets 포함)
- `C:\Users\im\Desktop\thaumref\tools\remap_srg.py` — SRG → MCP 이름 치환 스크립트. 매핑·분석용 도구는 모드 동작에 필요한 코드가 아니므로 저장소가 아닌 이 폴더에 둔다.
- `C:\Users\im\Desktop\thaumref\MCP-919\` — MCP 1.8.9 매핑(`conf/*.csv`)과 바닐라 1.8.9 소스(`src/`)
- `C:\Users\im\Desktop\thaumref\tc4\src\thaumcraft\` — Thaumcraft 1.7.10-4.2.3.5 디컴파일 + 이름 적용본(2026-12-13). `tc4\decompiled\`가 Vineflower 원출력이다.
- `C:\Users\im\Desktop\thaumref\legacymappings\` — LegacyModdingMC/LegacyMappings(1.7.10 Tiny v2 매핑), `tools\remap_tiny.py`가 읽는다.
- 주요 진입점: `api/blocks/BlocksTC`, `api/items/ItemsTC`, `common/config/Config*.java` (블록·아이템·레시피·연구·상 등록)

## 코드 규칙

- 레지스트리는 `registry/Mod*.java`의 `DeferredRegister`에 모은다.
- **그리기 버퍼**: `getBuffer`로 다른 렌더 타입을 받으면 먼저 받은 버퍼는 닫힌다. 버퍼 두 개를 함께 들고 번갈아 그리지 말고, 하나로 다 그린 뒤 다음 것을 받는다. 어기면 `Not building!`으로 튕기고, 서버에서 도는 게임 테스트로는 잡히지 않는다(1.0.1에서 세 곳을 고침).
- **주석**(2026-11-01 중간 점검에서 정함): 주석은 영어로, **게임 규칙을 구현하는 핵심 코드**(오라·오염·도가니·주입·에센시아 이동·연구·완드 주문·몹 AI·골렘·월드젠)에서 코드만 봐서는 알 수 없는 것만 한두 줄로 적는다. 레지스트리·datagen·렌더러·화면·메뉴·네트워크·게임테스트·단순 getter에는 달지 않는다. 코드를 다시 말하거나, 경위("처음엔 …", 날짜)나 원본에 대한 감상을 적지 않는다. 원본에서 온 값은 `// original's value` 같은 짧은 꼬리표만, 버그처럼 보이는 의도적 차이는 한 줄로 적고 자세한 것은 PORTING_PLAN.md와 TC4_GAPS.md에 둔다.
- 같은 일을 하는 코드를 두 번째로 쓰게 되면 공용 헬퍼나 바탕 클래스로 뽑는다(블록 엔티티 동기화, 메뉴의 플레이어 인벤토리 칸, 원본 모델 캐시, 구조물 소유 등은 이미 공용이 있다).
- 클라이언트 전용 코드는 `client/` 패키지 아래에만 둔다.
- `ResourceLocation`은 `ThaumicRekindled.id("path")`로 만든다.
- 모델·블록스테이트·루트테이블·레시피·태그·lang은 가능하면 datagen(`./gradlew runData`)으로 생성한다.
- 번역은 `datagen/ModLanguageProvider`에서 `pick(영어, 한국어)`로 두 언어를 한 줄에 같이 적는다. lang JSON을 직접 만들지 않는다.
- `src/generated/resources`는 커밋한다. 블록·아이템뿐 아니라 datagen이 읽는 코드(레시피·연구·태그·루트·모델·lang)를 바꾸면 **무엇이든** `runData`를 다시 돌리고 생성 파일을 같은 커밋에 넣는다. 빠뜨리면 코드와 생성 파일이 어긋난 채로 남는다(2026-10-25에 비전 기둥 떨굼·계단 태그 등이 그렇게 빠져 있었다).
- 한 묶음을 마치면 `build` → `runData` → `runGameTestServer`가 모두 통과한 뒤 커밋한다. 커밋 제목은 한국어로 한 일을 짧게("… 추가", "… 구현"), 자세한 것은 본문에 줄마다 적는다.
- 텍스처 생성 스크립트와 원본 PNG는 `Desktop/thaumref/tools`, `Desktop/thaumref/textures`에 둔다 (저장소에는 결과 PNG만).

## 명령

- `./gradlew build` / `runClient` / `runServer` / `runData`
- 플레이어 데이터는 `player/` 패키지의 어태치먼트에 넣고, 동기화는 `sync(StreamCodec)`에 맡긴다. 커스텀 패킷을 만들지 않는다.
- GameTest는 `makeMockServerPlayerInLevel()`로 어태치먼트를 건드리면 동기화 패킷이 막혀 크래시한다. 판정 로직을 순수 함수로 분리해서 플레이어 없이 검증한다.
- 상 값은 `datagen/ModDataMapProvider`에 원재료만 적는다. 만들어지는 물건은 `aspect/Aspects`가 레시피에서 계산하므로 적지 않는다.
- `./gradlew runGameTestServer` — `gametest/` 패키지의 GameTest 실행. 월드젠처럼 눈으로 확인하기 어려운 로직은 여기에 검사를 추가한다. 빈 테스트 구조물은 `Desktop/thaumref/tools/make_empty_structure.py`로 만든다.
