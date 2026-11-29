# Codilog - Backend

날씨 기반 AI 코디 추천 및 패션 공유 서비스 **코디로그(Codilog)** 의 백엔드 프로젝트입니다.

Spring Boot 기반 REST API를 통해 사용자 인증, 날씨 정보 조회, AI 코디 추천 및 게시글 관리 기능을 제공합니다.

## 🔗 서비스 및 프로젝트 링크

- **Frontend:** [https://codilog-front.pages.dev/](https://codilog-front.pages.dev/)
- **Backend Server:** [https://codilog-back.onrender.com](https://codilog-back.onrender.com)
- **Frontend Repository:** [https://github.com/eovlf1234/codilog-front](https://github.com/eovlf1234/codilog-front)
- **Backend Repository:** [https://github.com/eovlf1234/codilog-back](https://github.com/eovlf1234/codilog-back)

## 🛠️ 기술 스택

**Backend**
- Java 17
- Spring Boot 4.0.3
- Spring Data JPA
- Spring Security
- JWT
- Maven

**Database**
- TiDB Cloud (MySQL)

**External Services**
- Gemini API
- Cloudinary

**Deployment**
- Render

## ✨ 주요 기능

| 기능 | 설명 |
|---|---|
| 회원 관리 | 회원가입, 로그인, 회원정보 조회 및 수정 |
| 사용자 인증 | Spring Security와 JWT 기반 인증 |
| 토큰 관리 | Access Token 및 Refresh Token을 활용한 인증 유지 |
| 날씨 정보 | 사용자 위치 기반 날씨 정보 조회 |
| AI 코디 추천 | Gemini API를 활용한 날씨 기반 코디 추천 |
| 게시글 관리 | 코디 게시글 등록, 조회, 수정 및 삭제 |
| 좋아요 | 게시글 좋아요 등록 및 취소 |
| 댓글 | 댓글 등록, 조회 및 관리 |
| 이미지 업로드 | Cloudinary를 활용한 이미지 저장 |

## 📡 API 명세

**User & Auth**

| Method | URL | 설명 |
|---|---|---|
| POST | `/users` | 회원가입 |
| POST | `/users/login` | 로그인 |
| POST | `/users/refresh` | Access Token 재발급 |
| POST | `/users/logout` | 로그아웃 |
| GET | `/users/health` | 서버 상태 확인 |
| GET | `/users/nickname-exists` | 닉네임 중복 확인 |
| GET | `/users/me` | 내 정보 조회 |
| GET | `/users/me/nickname-exists` | 내 닉네임 중복 확인 |
| PATCH | `/users/me` | 회원정보 수정 |
| PATCH | `/users/me/password` | 비밀번호 변경 |
| DELETE | `/users/me` | 회원 탈퇴 |

**Weather**

| Method | URL | 설명 |
|---|---|---|
| POST | `/weather` | 날씨 및 AI 코디 추천 조회 |

**Coordi**

| Method | URL | 설명 |
|---|---|---|
| POST | `/coordi` | 게시글 작성 |
| GET | `/coordi` | 게시글 목록 조회 |
| GET | `/coordi/my` | 내가 작성한 게시글 조회 |
| GET | `/coordi/my/like` | 좋아요한 게시글 조회 |
| GET | `/coordi/{coordiId}` | 수정할 게시글 조회 |
| POST | `/coordi/{coordiId}/like` | 좋아요 등록 및 취소 |
| PATCH | `/coordi/{coordiId}` | 게시글 수정 |
| DELETE | `/coordi/{coordiId}` | 게시글 삭제 |

**Comment**

| Method | URL | 설명 |
|---|---|---|
| GET | `/coordi/{coordiId}/comment` | 댓글 목록 조회 |
| POST | `/coordi/{coordiId}/comment` | 댓글 작성 |

## 🔐 인증 처리

Spring Security와 JWT를 활용하여 사용자 인증을 구현했습니다.

- Access Token 및 Refresh Token을 이용한 인증 관리
- HttpOnly 쿠키를 활용한 토큰 관리
- Access Token 만료 시 Refresh Token을 통한 재발급
- 로그아웃 시 인증 쿠키 제거

## 🗄️ 데이터베이스

TiDB Cloud를 데이터베이스로 사용하며 Spring Data JPA를 통해 데이터 접근 및 엔티티 관계를 관리합니다.

## 💻 실행 방법

**1. 프로젝트 클론**

```bash
git clone https://github.com/eovlf1234/codilog-back.git
cd codilog-back
```

**2. 환경 설정**

`src/main/resources/application-secret.properties` 파일을 생성하고 데이터베이스 접속 정보 및 외부 API 인증 정보를 설정합니다.

실제 필요한 설정 항목은 `application.properties`와 서비스별 설정을 확인해 주세요.

**3. 서버 실행**

```bash
mvn spring-boot:run
```

**4. 빌드**

```bash
mvn clean package
```

## 🚀 배포 환경

- Backend Hosting: Render
- Database: TiDB Cloud
- Image Storage: Cloudinary
- AI Service: Gemini API

※ 데이터베이스 비밀번호, JWT Secret, 외부 API Key 등 민감한 정보는 별도의 환경 설정으로 관리합니다.
