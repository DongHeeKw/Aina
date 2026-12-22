# Aina

**Your personal fashion companion.** — 거울을 넘어, 내 옷장과 쇼핑을 연결하는 개인 AI 코디네이터.

**[Android 1.7 로컬 버전 실행 안내](apps/android/README.md)** · [3D 스튜디오](docs/delivery/preview/studio.png) · [추천 태그](docs/delivery/preview/tags.png) · [내 옷장](docs/delivery/preview/wardrobe.png) · [공유 화면](docs/delivery/preview/review.png)

[Fashion-MNIST](https://github.com/zalandoresearch/fashion-mnist) 상품 이미지와 합성 실루엣으로 학습한 모델이 옷의 윤곽과 내부 특징을 분석한다. 단색 배경에 옷 한 벌이 온전히 보이는 사진에서 종류와 색상을 제안한다. 한글·영문 이름으로 종류를 알 수 있으면 이름을 우선한다. 저장한 상의의 색상을 3D 샘플에 적용할 수 있다. 기기에서만 처리하고, 사용자가 태그를 선택한 후 직접 저장한다.

무신사 상품 링크에서 상품 번호를, 네이버 스마트스토어에서 스토어 ID와 상품 번호를 표시하고, 공유받은 이름을 편집할 수 있다. 옷 사진을 선택한 후 **내 사진에 옷 올려보기**를 누르면 별도의 사진 위에서 옷 이미지를 이동하고 크기를 바꿀 수 있다. 배경이 분리된 옷은 네 모서리를 끌어 원근을 조절할 수 있다. 2D 미리보기를 닫으면 두 번째 사진은 저장하지 않는다.

[무신사 AI 비교와 검증 계획](docs/delivery/musinsa-comparison.md)

내 옷을 사진과 함께 등록하고 보유 여부, 이름, 색상, 링크로 검색할 수 있다. 공유한 HTTPS 링크는 쇼핑몰에 접속하지 않고 직접 입력한 정보와 함께 기기에 저장한다. JSON 내보내기에는 상품 링크가 포함되며 사진은 제외된다.

Android 15 에뮬레이터에서 샘플 두 벌을 3D로 회전하고 교체할 수 있다. 개인 옷은 사진과 정보로 표시한다. 저장한 코디는 비행기 모드에서도 다시 열 수 있다. 실기기 검증과 출시 여부는 [진행 상황](docs/delivery/STATUS.md)을 참고한다.

[에이전트 협업 · 알려진 한계와 다음 작업](docs/delivery/agent-handoff.md)

## Vision

상품은 대량 생산하되, 상품 탐색과 콘텐츠는 개인의 명시적인 취향과 선택에 맞춘다. 사용자가 쇼핑몰에서 공유한 링크를 가져와 진회색 얼굴 없는 3D 마네킹에 옷을 입혀 보고, 소유한 옷과 조합하고, 다음 날의 코디를 계획한다. 개인용 홈쇼핑/숏폼은 선택 가능한 탐색 채널이며 구매는 외부 판매처에서 사용자가 결정한다. 장기적으로 판매자 SDK, 집계 수요 분석, 화장품 색상 미리보기, 선택적 가상 공간/미팅으로 확장한다.

## 개발 원칙

- Android native first, Kotlin/Compose, Filament/glTF, Room, WorkManager. 필요할 때만 C++/NDK.
- 2D VTON은 비동기 미리보기, 3D/AR은 모바일 GPU에서 렌더링. 사진 한 장에서 실측 의류 복원을 보장하지 않는다.
- 기본 옷장·아바타·캐시된 착장은 오프라인. 개인 사진은 필수 아님.
- 사용자 선택 중심; 외모 등급화, 몸 비교, 체형 개선 압박 금지. 광고 표시, 미성년자 프로파일링 기반 광고 금지.
- 판매자 데이터 접근은 권한 및 계약 확인 후. 원본 이미지와 개인 데이터를 공개 repo에 넣지 않는다.
- TDD, 작은 vertical slice, fake 구현은 명확히 표시, 동작 없는 기능 버튼 금지.

## 문서

| 문서 | 역할 |
|---|---|
| [PRD](docs/PRD.md) | 사용자 흐름·요구사항·사업 모델 |
| [Architecture](docs/ARCHITECTURE.md) | Android, renderer, server, SDK |
| [Data & API](docs/DATA_API.md) | Room, 서버, 계약·이벤트 |
| [Implementation & TDD](docs/ROADMAP.md) | 단계별 작업 및 검증 |
| [UX & assets](docs/UX.md) | 화면 설계·원본 이미지 등록 정책 |
| [Decision log](docs/DECISIONS.md) | 대화의 핵심 결정, 리스크 및 참고문헌 |
| [AGENTS.md](AGENTS.md) | 구현 에이전트 작업 지침 |

## First vertical slice

1. Android 앱에서 공유된 HTTPS 상품 URL 수신 (허용된 fixture).
2. 상품 카드 확인 → 내 옷장/관심 목록 저장.
3. 번들 GLB 마네킹과 샘플 의류를 기기에서 렌더링.
4. 손가락 회전 및 의류 교체, 오프라인 재실행.
5. 실제 기기 테스트 결과 기록.

Gradle wrapper와 테스트는 `apps/android`에 있다. 프리뷰 실행에는 JDK 17과 Android SDK 35가 필요하다.

```bash
git clone https://github.com/DongHeeKw/Aina.git
cd Aina
```

## Expanded implementation handoff (2026-12-13)
Read [AGENTS.md](AGENTS.md) first. Detailed context and source links now live here:
- [00 Product context and complete workflows](docs/implementation/00_CONTEXT_AND_PRODUCT.md)
- [01 Creator, video, AI model and engineering references](docs/implementation/01_REFERENCE_CATALOG.md)
- [02 Model and asset experiments, FASHN commands](docs/implementation/02_MODEL_AND_ASSET_LAB.md)
- [03 Android build playbook and contracts](docs/implementation/03_ANDROID_BUILD_PLAYBOOK.md)
- [04 UI design and acceptance matrix](docs/implementation/04_UI_AND_QA.md)
- [05 Agent and commerce integration](docs/implementation/05_AGENT_AND_COMMERCE.md)
- [Synthetic catalog fixture](contracts/fixtures/catalog-demo.json) and [experiment instructions](docs/implementation/02_MODEL_AND_ASSET_LAB.md).

Visual inspiration: [@shopbrynor original video](https://www.tiktok.com/@shopbrynor/video/7644064664845946120), [indexed reference](https://shorti.kr/v/tiktok_7644064664845946120). Creator's AI status is unverified; reference only, no affiliation. No previous image binaries were recovered. The initial handoff predates the local Android preview.

## Canonical phase plan and graphical architecture (v0.2)
- [Phase dependency DAG, P0–P7 and gated task backlog](docs/delivery/PHASE_PLAN.md)
- [Requirements traceability](docs/delivery/TRACEABILITY.md)
- [Live implementation status](docs/delivery/STATUS.md)
- [Architecture diagram index](docs/architecture/00_INDEX.md)
- [System context / containers / deployment](docs/architecture/01_SYSTEM.md)
- [Android dependencies / UDF / runtime sequence / lifecycle](docs/architecture/02_ANDROID.md)
- [AI / garment / mobile GPU pipelines](docs/architecture/03_RENDER_AI.md)
- [Backend / ERD / jobs / recommendation / merchant](docs/architecture/04_BACKEND_DATA.md)
- [Interfaces and quality scenarios](docs/architecture/05_INTERFACES.md)

All diagrams are editable Mermaid in Markdown and render on GitHub. Canonical phase IDs P0–P7 supersede earlier informal phase labels; existing tasks retained. See [live status](docs/delivery/STATUS.md) for build evidence and open gates.
