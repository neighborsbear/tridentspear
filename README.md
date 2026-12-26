# Trident Spear (26.1)

<img src="src/main/resources/logo.png" alt="Trident Spear 로고" width="128">

창과 삼지창을 합치는 마인크래프트 모드입니다. 모든 창을 삼지창처럼 던질 수 있고, 삼지창으로도 창처럼 찌르고 돌격할 수 있습니다.

*Throw any spear like a trident, and jab and charge with a trident like a spear.*

1.20.1과 1.21.1 버전은 [tridentspear-backport](https://github.com/neighborsbear/tridentspear-backport)에 있습니다.

## 필요한 것

- Minecraft 26.1 ~ 26.1.2 (26.1.2에서 테스트)
- 해당 버전의 NeoForge (26.1.2.130에서 테스트)

## 조작

| 동작 | 방법 |
| --- | --- |
| 찌르기 | 좌클릭 |
| 돌격 | 우클릭을 누른 채 이동 |
| 던지기 | 우클릭을 누른 채 좌클릭을 0.5초 이상 눌렀다 떼기 |

- 삼지창도 우클릭만으로는 던져지지 않습니다. 위의 방법으로 던집니다.
- 내구도가 1 남은 무기는 던질 수 없습니다(크리에이티브 제외).

## 인챈트

- **창**에 충성, 급류, 집전, 찌르기를 붙일 수 있습니다.
- **삼지창**에 날카로움, 강타, 살충, 발화, 밀치기, 약탈과 창의 돌진(Lunge)을 붙일 수 있습니다.
- 급류가 붙은 무기는 던지는 대신 바라보는 방향으로 돌진합니다. 물속이나 비를 맞을 때만 쓸 수 있습니다.

## 설정

처음 실행하면 `config/tridentspear-items.json`이 만들어집니다. `items` 안에 아이템별로 적고 게임을 다시 켜면 적용됩니다. 적지 않은 항목은 원래 값을 씁니다.

```json
{
  "items": {
    "minecraft:trident": {
      "throwDamage": 8.0,
      "chargeStageSeconds": [3.0, 3.5, 3.5]
    }
  }
}
```

| 항목 | 뜻 |
| --- | --- |
| `throwDamage` | 던지기와 급류 돌진의 피해 |
| `throwDamageMultiplier` | 위 피해에 곱하는 배수 |
| `throwSound` | 던지는 소리 |
| `chargeDelaySeconds` | 우클릭 후 돌격이 시작되기까지의 시간(초) |
| `chargeStageSeconds` | 돌격 1·2·3단계(탑승 해제, 밀치기, 피해)의 길이(초) |
| `chargeDamageMultiplier` | 돌격 속도에 곱해 피해에 더하는 배수 |
| `chargeSound` | 돌격을 시작하는 소리 |

멀티플레이에서는 서버와 클라이언트의 설정 파일을 같게 맞추세요.

## 빌드

```
./gradlew build
```

결과물은 `build/libs`에 생깁니다.

## 라이선스

[MIT](LICENSE)
