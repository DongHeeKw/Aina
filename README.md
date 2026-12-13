# Aina

**Your personal fashion companion.** — 거울을 넘어, 내 옷장과 쇼핑을 연결하는 개인 AI 코디네이터.

상태: 설계 및 기술 검증 준비. 아직 앱 빌드나 AR 성능 검증은 완료되지 않았다.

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

초기 Android scaffold는 다음 구현 단계에서 생성한다. Gradle wrapper 및 실제 테스트가 추가되기 전에는 빌드 가능하다고 간주하지 않는다.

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
- [Synthetic catalog fixture](contracts/fixtures/catalog-demo.json) and [experiment log](experiments/README.md).

Visual inspiration: [@shopbrynor original video](https://www.tiktok.com/@shopbrynor/video/7644064664845946120), [indexed reference](https://shorti.kr/v/tiktok_7644064664845946120). Creator's AI status is unverified; reference only, no affiliation. No previous image binaries were recovered. No Android build or model experiment has run yet.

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

All diagrams are editable Mermaid in Markdown and render on GitHub. Canonical phase IDs P0–P7 supersede earlier informal phase labels; existing tasks retained. Current state: design and fixture only; G0–G7 are TODO, no build or inference measured.
