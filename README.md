# 🛡️ Refresh - 실시간 위험 구역 회피 네비게이션 & 정보 플랫폼

![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5.0-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Java](https://img.shields.io/badge/Java-17-007396?style=for-the-badge&logo=java&logoColor=white)
![GraphHopper](https://img.shields.io/badge/GraphHopper-8.0-FF6F00?style=for-the-badge&logo=openstreetmap&logoColor=white)
![Python](https://img.shields.io/badge/Python-3.10+-3776AB?style=for-the-badge&logo=python&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.0+-4479A1?style=for-the-badge&logo=mysql&logoColor=white)

> **Refresh**는 실시간 사건·사고 뉴스 데이터 크롤링 및 AI 분석을 통해 위험 구역을 감지하고, **GraphHopper 공간 엔진**을 활용하여 보행자 및 운전자에게 **안전한 회피 경로**와 **실시간 위험 경보(WebSocket)**를 제공하는 스마트 네비게이션 서비스입니다.

---

## 🌟 주요 기능 (Key Features)

### 🗺️ 1. 위험 구역 회피 길찾기 (Smart Navigation)
- **보행자 / 자동차 프로필 지원**: 일반 최단 경로(`fastest`)와 위험 구역 회피 경로(`avoid`) 동시 제공.
- **공간 데이터 분석(GIS)**: LocationTech JTS 및 GeoJSON을 활용하여 경로와 위험 지점간 Bounding Box 및 Polygon 교차 검증.
- **경로 비교 및 추천**: 기본 경로 대비 이동 거리, 소요 시간, 위험도 레벨(`LOW`, `MEDIUM`, `HIGH`) 비교 지표 제공.

### 🤖 2. 뉴스 크롤링 & AI 위험 키워드 자동 추출 (AI Pipeline)
- **자동 크롤링**: 파이썬 스크립트 기반 네이버 뉴스 실시간 수집.
- **AI 키워드/위험도 분류**: 자연어 처리(NLP)를 통해 장소, 발생 시간, 범죄 키워드(강도, 성폭행, 폭행, 절도, 살인) 및 위험도 등급 자동 분류.
- **스케줄러 연동**: Spring `@Scheduled`를 통한 5분 주기 크롤링-AI 자동 분석-DB 저장 파이프라인 구축.

### 🔔 3. 실시간 위험 알림 (WebSocket Alerting)
- **STOMP WebSocket**: 새로운 위험 구역 감지 시 구독 중인 클라이언트에게 실시간 알림 메시지 브로드캐스팅 (`/topic/danger-alerts`).

### 💬 4. 커뮤니티 & 리포트 (Community & Reports)
- **경로 추천 게시판**: 추천 경로 공유, 댓글, 좋아요, 카테고리별/지역별 검색 기능.
- **장소 리뷰 및 신고 시스템**: 위험 장소 후기 작성 및 사용자 신고 처리 시스템.

---

## 🛠️ 기술 스택 (Tech Stack)

### Backend Framework & Libraries
- **Core**: Java 17, Spring Boot 3.5.0
- **Database & ORM**: Spring Data JPA, MySQL 8.0+
- **Security**: Spring Security (BCrypt Password Encoding)
- **Real-Time Communication**: Spring WebSocket (STOMP, SockJS)
- **API Documentation**: Springdoc OpenAPI v2.5.0 (Swagger UI)
- **Build Tool**: Gradle

### GIS & Navigation Engine
- **Routing Engine**: GraphHopper Core 8.0
- **Spatial Data & Math**: LocationTech JTS 1.19.0, GeoJSON-Jackson

### AI & Data Pipeline
- **Script**: Python 3.10+
- **NLP / AI**: Hugging Face Transformers, PyTorch, BeautifulSoup4

---

## 📁 프로젝트 구조 (Project Structure)

```text
Refresh/
├── src/main/java/com/refresh/refresh/
│   ├── config/              # Security, CORS, WebSocket 설정
│   ├── controller/          # REST API Controllers (Auth, Board, Navigation 등)
│   │   ├── navigation/      # 위험구역 고려 네비게이션 API
│   │   └── TestController/  # 크롤링/AI/웹소켓 테스트용 API
│   ├── dto/                 # Data Transfer Objects
│   ├── entity/              # JPA Domain Entities
│   ├── repository/          # Spring Data JPA Repositories
│   └── service/             # Business Logic & Service Layers
│       ├── navigate/        # GraphHopper 엔진 및 지도 데이터 서비스
│       ├── route_judge/     # Bounding Box / Polygon 교차 검증 유틸리티
│       └── ExecutePythonService.java # 파이썬 스크립트 실행 및 JSON 연동 서비스
│
├── scripts_py/              # 파이썬 수집 및 AI 분석 스크립트
│   ├── AI_script/           # AI 키워드 추출 (ai_keyword.py)
│   ├── crawling_script/     # 뉴스 크롤링 (crawling_txt.py)
│   └── DEV_UTIL/            # GIS 데이터 변환 유틸리티
│
├── data/                    # OSM 지도 데이터 및 GeoJSON 회피 구역 데이터
├── py_init.bat              # 파이썬 가상환경 자동 구축 스크립트
└── build.gradle             # 프로젝트 의존성 설정
```

---

## 🚀 시작하기 (Getting Started)

### 1. 사전 요구사항 (Prerequisites)

#### 1) Java & System Environment
- Java 17 이상 설치
- MySQL 8.0 이상 실행 환경

#### 2) Visual C++ Build Tools (Python AI 라이브러리 빌드용)
몇몇 파이썬 C-extension 라이브러리 사용을 위해 **Visual C++ Build Tools** 설치가 필요합니다.
- [Visual C++ Build Tools 다운로드](https://visualstudio.microsoft.com/visual-cpp-build-tools/)
- **필수 선택 항목**:
  - `Desktop development with C++` (C++를 사용한 데스크톱 개발)
  - `Windows 10 SDK` 또는 `Windows 11 SDK`
  - `MSVC v143` 이상 최신 컴파일러

---

### 2. 설치 및 실행 (Installation & Run)

#### Step 1: 파이썬 가상환경 초기화
프로젝트 루트 폴더에서 `py_init.bat` 파일을 실행하여 필수 파이썬 패키지를 설치하고 가상환경을 구축합니다.

```cmd
py_init.bat
```

#### Step 2: 애플리케이션 빌드 및 실행
```bash
# Windows (cmd / powershell)
.\gradlew.bat bootRun

# Linux / macOS
./gradlew bootRun
```

---

## 📚 API 명세서 (API Documentation)

애플리케이션 실행 후 아래 주소로 접속하면 **Swagger UI**를 통해 대화형 REST API 명세서를 확인할 수 있습니다:

- **Swagger UI**: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

---

## 📄 라이선스 (License)

This project is licensed under the MIT License - see the LICENSE file for details.
