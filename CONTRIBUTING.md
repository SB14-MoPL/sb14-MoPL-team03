# 협업 규칙 (MoPL)

## 브랜치 전략

| 브랜치 | 용도 | 병합 대상 | 머지 방식 |
|---|---|---|---|
| `main` | 배포 버전 (직접 커밋 금지) | `dev` → `main` | **Merge commit** (일반 머지) |
| `dev` | 개발 통합 브랜치 (기본 브랜치) | `feature/*`, `fix/*` PR | **Merge commit** (일반 머지) |
| `feature/#이슈번호-기능` | 기능 개발 | → `dev` | Merge commit |
| `fix/#이슈번호-내용` | 버그 수정 | → `dev` | Merge commit |
| `hotfix/#이슈번호-내용` | 배포 후 긴급 수정 | → `dev` 및 `main` | Merge commit |

- `dev`·`main` 보호 규칙: PR 필수, CI `build`(포맷·테스트·ArchUnit) 통과 필수, **CodeRabbit 자동 리뷰 + 팀원 1인 이상 Approve** 필수.

## 작업 흐름

1. 이슈를 자신에게 할당하고 `dev` 최신 커밋에서 브랜치를 생성합니다.
2. TDD(Red → Green → Refactor) 단계마다 커밋을 남깁니다.
3. `dev`로 PR을 열고 본문에 `close #이슈번호`를 적습니다.
4. CI 통과, CodeRabbit 코멘트 확인, 팀원 1인 이상 Approve 후 **Create a merge commit**으로 병합합니다.

## Git Hooks (자동 등록)

`./gradlew compileJava` 또는 `./gradlew build`를 한 번 실행하면 `.githooks`가 자동 등록됩니다.

| hook | 시점 | 동작 |
|---|---|---|
| `pre-commit` | 커밋 전 | Java 파일 변경 시 `spotlessCheck` 검사 (위반 시 `./gradlew spotlessApply`) |
| `commit-msg` | 커밋 시 | `<type>: <요약>` 형식 검사 (`#이슈번호` 누락 시 경고 출력) |
| `pre-push` | push 전 | `spotlessCheck` + 메인/테스트 컴파일 빠른 검사 (전체 테스트·커버리지 리포트는 PR CI에서 실행) |

## 커밋 컨벤션

```text
<type>: <요약> #이슈번호

<본문: 무엇을, 왜>
```

- `type`: `feat` | `fix` | `refactor` | `test` | `docs` | `chore` | `style` | `infra`

## 패키지 구조 & 모듈 경계

```text
com.sprint.mopl
├── {module}/           user · auth · content · review · playlist · watch · follow · dm · notification
│   ├── api/            다른 모듈에 공개하는 계약 (~Management, ~Summary, ~Event)
│   ├── application/    유스케이스 서비스, 트랜잭션, 이벤트 핸들러, 외부 연동 포트
│   ├── domain/         Entity, 값 객체, 도메인 규칙, Repository, ~ErrorCode
│   └── adapter/
│       ├── web/        Controller, ~Request / ~Response DTO
│       └── infra/      QueryDSL 조회 구현, Redis, 외부 API 클라이언트
└── global/             common · config · exception · web (도메인 로직 금지)
```

`ArchitectureTest`가 빌드 시 아래 규칙을 자동 검사합니다.
- 다른 모듈은 `api` 패키지만 참조합니다.
- `domain`은 `application`·`adapter`에 의존하지 않습니다.
- `application`은 `adapter`에 의존하지 않습니다.
- `adapter.web`은 `adapter.infra`에 직접 의존하지 않습니다.
- `global`은 업무 모듈에 의존하지 않습니다.
- 모듈 간 순환 의존 금지.

## 로컬 실행 & 프론트엔드 서빙

```bash
cp .env.example .env
./gradlew bootRun      # Docker Desktop 실행 필요 (MySQL 8.4 + Redis 7 자동 기동)
./gradlew clean build                     # 포맷 + 테스트 + ArchUnit + JaCoCo 리포트
./gradlew clean build -PenforceCoverage   # (선택) 커버리지 80% 이상 강제 검증 포함
```

- 로컬에서 `compose.yaml` 대신 외부 DB·Redis(`.env`)를 쓰려면 `--spring.docker.compose.enabled=false` 옵션으로 실행합니다.
- 프론트엔드(`project-mopl-fe-1.0.5-release.zip`) 정적 리소스는 `src/main/resources/static/`에 배치해 백엔드와 함께 서빙합니다.
