# Thaumic Rekindled

**Thaumcraft 4를 Minecraft 1.21.1에서 돌아가게 해 주는 애드온입니다.**

Thaumic Rekindled는 홀로 서는 모드가 아닙니다. 플레이어가 가진 **Thaumcraft 4** jar가 있어야 하고, 그것을 Minecraft 1.21.1 / NeoForge에서 구동되도록 이어 줍니다.

- **게임플레이**는 Thaumcraft 4.2.3.5(Minecraft 1.7.10)를 따릅니다. 원본의 기능과 동작을 분석해 1.21.1의 방식(데이터 컴포넌트, 데이터팩, 어태치먼트, 캐퍼빌리티 등)으로 다시 작성했습니다. 원본 코드를 옮겨 적지 않습니다.
- **그림·모델·소리·파티클**은 원본 Thaumcraft 4 jar에서 실행할 때 읽어 옵니다. 이 저장소와 배포본에는 원본 에셋이 들어 있지 않습니다.

바뀐 점은 [CHANGELOG.md](CHANGELOG.md)에 있습니다.

## 실행에 필요한 것

| 항목 | 버전 |
| --- | --- |
| Minecraft | 1.21.1 |
| NeoForge | 21.1.251 이상 |
| [TerraBlender](https://modrinth.com/mod/terrablender) | 1.21.1용 4.1.0.8 이상 (Magical Forest와 Tainted Land 생성) |
| [Curios](https://modrinth.com/mod/curios) | 1.21.1용 9 이상 (장신구 칸) |
| **[Thaumcraft 4](https://www.curseforge.com/minecraft/mc-mods/thaumcraft/files/2227552)** | `Thaumcraft-1.7.10-4.2.3.5.jar` (클라이언트만) |
| JEI | 선택. 있으면 Thaumic Rekindled의 조합법도 보입니다 |

## 설치

1. Minecraft 1.21.1에 NeoForge를 설치합니다.
2. `mods/` 폴더에 Thaumic Rekindled, TerraBlender, Curios를 넣습니다.
3. 같은 `mods/` 폴더에 Thaumcraft 4 jar를 넣습니다. 파일 이름은 상관없습니다.

게임은 Thaumcraft 4 jar를 옛 Forge용이라며 모드로 불러오지 않습니다. 그때 뜨는 경고 화면은 Thaumic Rekindled가 건너뛰고(다른 경고가 섞여 있으면 그대로 보입니다), jar에서는 그림·모델·소리만 읽습니다. **jar가 없으면 타이틀 화면 대신 안내 화면이 뜹니다.** 거기에 내려받는 페이지를 여는 버튼과 `mods` 폴더를 여는 버튼이 있습니다. 원본 라이선스는 작성자만 배포할 수 있게 하므로, 배포본에 포함하지 않고 자동으로 내려받지도 않습니다.

전용 서버에는 Thaumic Rekindled, TerraBlender, Curios만 있으면 됩니다. Thaumcraft 4 jar는 접속하는 클라이언트마다 필요합니다.

## 조작

설정의 조작 메뉴에서 바꿀 수 있습니다.

| 키 | 하는 일 |
| --- | --- |
| V | 완드의 포커스 바꾸기 |
| G | 도구 설정 바꾸기 |
| H | Thaumostatic Harness 켜고 끄기 |

## 버그 신고

[Issues](https://github.com/MoonScenty/ThaumicRekindled/issues)에 적어 주세요. `logs/latest.log`와 함께 쓰는 모드 목록이 있으면 찾기 쉽습니다. Thaumcraft 4와 일부러 다르게 둔 것은 [RUNTIME_CHECK.md](docs/RUNTIME_CHECK.md) 맨 아래 "버그가 아닌 것"에 모아 두었습니다.

## 개발

| 항목 | 버전 |
| --- | --- |
| Java | 21 |
| 매핑 | Mojang official + Parchment 2024.11.17 |

개발 중에는 Thaumcraft 4 jar를 `run/mods/`에 넣습니다.

```bash
./gradlew build              # 빌드 (build/libs)
./gradlew runClient          # 클라이언트 실행
./gradlew runServer          # 서버 실행
./gradlew runData            # 데이터 생성 (src/generated/resources)
./gradlew runGameTestServer  # GameTest 실행
```

```
src/main/java/me/moonscenty/thaumicrekindled/
  ThaumicRekindled.java          모드 진입점
  ThaumicRekindledConfig.java    설정
  client/                클라이언트 전용 코드
  client/legacy/         원본 jar에서 에셋을 읽어 오는 곳
  gametest/              게임 테스트 (배포본에는 들어가지 않음)
  registry/              DeferredRegister 모음 (ModBlocks, ModItems, ...)
docs/PORTING_PLAN.md         기능 목록과 단계별 기록
docs/PORTING_CONVENTIONS.md  포팅 원칙과 코드 규칙
docs/TC4_GAPS.md             Thaumcraft 4와의 대조 기록
docs/RUNTIME_CHECK.md        게임 안에서 확인할 것
```

## 라이선스

코드는 [MIT](LICENSE.md). Thaumcraft와 그 에셋의 권리는 원작자(Azanor)에게 있습니다. 자세한 것은 [CREDITS.md](CREDITS.md)를 보세요.
