# 다이어트 기록 (안드로이드 앱)

식단·운동 기록 웹 화면(`app/src/main/assets/index.html`)을 안드로이드 앱으로 감싼 프로젝트입니다.
Android 10 이상에서 동작합니다.

## APK 받기
휴대폰 브라우저로 아래 주소를 열면 최신 APK가 바로 내려받아집니다.

https://github.com/mirimk/diet/releases/latest/download/diet-app.apk

(저장소가 비공개면 GitHub에 로그인한 상태에서 **Releases** 메뉴로 들어가 받으세요.)
`main` 에 변경을 올릴 때마다 GitHub Actions가 새 APK를 만들어 Releases 에 올립니다.

## APK 직접 만드는 방법

### 방법 1. GitHub로 자동 빌드 (Android Studio 설치 필요 없음)
1. github.com 에서 새 저장소(Private 가능)를 만듭니다.
2. 저장소 화면의 **Add file → Upload files** 로 이 폴더 안의 파일을 전부 끌어다 올리고 Commit 합니다.
   (`.github` 폴더도 꼭 함께 올려야 합니다. 숨김 폴더라 안 보이면 숨김 파일 보기를 켜 주세요.)
3. **Actions** 탭에서 `APK 빌드` 가 끝날 때까지 기다립니다(약 3~5분).
4. 완료된 실행을 눌러 맨 아래 **Artifacts → diet-app-apk** 를 내려받아 압축을 풀면 `app-release.apk` 가 있습니다.

### 방법 2. Android Studio
1. Android Studio 에서 이 폴더를 **Open** 합니다. (처음엔 필요한 파일을 자동으로 내려받습니다.)
2. 메뉴 **Build → Build App Bundle(s) / APK(s) → Build APK(s)**.
3. `app/build/outputs/apk/` 에 APK가 생깁니다.

## 휴대폰에 설치
APK 파일을 휴대폰으로 옮겨 열고, "출처를 알 수 없는 앱 설치"를 허용하면 설치됩니다.
플레이스토어 앱이 아니어서 Play 프로텍트 경고가 뜰 수 있는데, **무시하고 설치**를 누르면 됩니다.

## 식약처 식품영양성분DB 연결
1. 공공데이터포털(data.go.kr)에 로그인 → **식품의약품안전처_식품영양성분DB정보** 검색 → **활용신청** (무료, 자동승인)
2. 마이페이지 → 개발계정 에서 **일반 인증키(Decoding)** 를 복사합니다.
3. 앱 오른쪽 위 설정 버튼 → 인증키 붙여넣기 → **연결 확인** → 저장
4. 이제 음식 이름을 두 글자 이상 입력하면 식약처 DB 검색 결과가 아래에 나오고, 고르면 칼로리가 자동으로 들어갑니다.
   한 번 고른 음식은 저장돼서 다음부터는 인터넷 없이도 바로 나옵니다.

* 인증키는 발급 직후 활성화까지 1시간 정도 걸릴 수 있습니다.
* 칼로리 계산: 결과에 식품중량이 있으면 `에너지(기준량당) × 식품중량 ÷ 기준량` 으로 1인분 칼로리를,
  없으면 기준량(보통 100g)당 칼로리를 보여줍니다.

## 저장되는 곳
* 기록: 앱 안(WebView 저장소). 앱을 삭제하면 기록도 지워집니다.
* 운동 결과 이미지: 갤러리 `Pictures/다이어트기록` 폴더

## 화면 수정
`app/src/main/assets/index.html` 한 파일만 고치면 됩니다. 다시 빌드하면 반영됩니다.
