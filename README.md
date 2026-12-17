# 부처님 말씀 위젯 · Buddha's Words Widget

[한국어](#한국어) · [English](#english)

---

## 한국어

매일 자정에 새 말씀으로 바뀌는 **1×4 안드로이드 홈 화면 위젯**과 작은 앱이에요. 인터넷 없이 돌아가요. 쓰는 권한은 알림과, 휴대폰을 다시 켠 뒤 알림 시간을 다시 맞추는 권한 두 가지뿐이에요.

- 말씀 **620개**: 부처님 말씀 406개(법구경, 숫타니파타, 이티웃따카, 우다나, 니까야, 금강경, 유교경, 화엄경 등)와 불교 문구 214개(선사·고승·보살·장로·장로니의 말과 게송)
- 모든 말씀에 출처가 있고, 불교 문구에는 누구의 말인지 적었어요. 부처님 말씀으로 잘못 알려진 문구는 넣지 않았어요.
- 620개를 다 보기 전에는 같은 말씀이 다시 나오지 않아요. 위젯의 ↻를 누르면 다른 말씀, 글을 누르면 앱이 열려요.
- 앱: 오늘의 말씀, 주제·검색으로 모아보기, 간직한 말씀, 위젯에 걸기, 나누기

### 소개 페이지
저장소 맨 위의 `index.html`이 앱 소개·내려받기 페이지예요. GitHub Pages를 켜면 https://min90dev.github.io/buddha-words-widget/ 에서 열려요. 오늘의 말씀도 한 줄 보여 줘요.

### 내려받기
- 한국어판: [apk/buddha-widget-ko.apk](apk/buddha-widget-ko.apk)
- 영문판: [apk/buddha-widget-en.apk](apk/buddha-widget-en.apk) (패키지가 달라 두 앱을 함께 설치할 수 있어요)

### 매일 말씀 알림 (버전 1.2부터)
매일 정한 시간에 오늘의 말씀을 알림으로 보내 드려요. 위젯에 뜬 말씀과 같은 말씀이고, 알림을 누르면 앱이 열려요.
- **처음 설정:** 매일 오전 8시에 켜져 있어요. 안드로이드 13 이상에서는 앱을 처음 열 때 알림을 허용할지 물어봐요.
- **시간 바꾸기·끄기:** 앱의 '오늘' 화면 아래 '매일 말씀 알림'에서 켜고 끄거나 시간을 고를 수 있어요. 알림이 허용되지 않았으면 같은 곳에 '알림 허용하기'가 보여요.
- 정확한 알람 권한을 쓰지 않아서, 휴대폰 절전 상태에 따라 몇 분 늦게 올 수 있어요. 잠금화면 위젯을 지원하지 않는 휴대폰에서도 알림으로 말씀을 받을 수 있어요.

### 잠금화면 위젯 (버전 1.1부터)
위젯을 잠금화면에도 놓을 수 있어요. 잠금화면에 놓으면 글씨가 커져서 한눈에 읽혀요.
- **되는 휴대폰:** 잠금화면 위젯을 지원하는 기기만 보여요. 픽셀은 안드로이드 16 QPR2(2025년 12월 업데이트) 이후, 픽셀 태블릿은 2024년부터 지원해요. 삼성 갤럭시는 One UI 8 이후 일부 기기에서 다른 앱의 잠금화면 위젯을 지원한다고 알려져 있는데, 직접 확인하지는 못했어요. 지원하지 않는 휴대폰에서는 홈 화면 위젯만 그대로 쓸 수 있어요.
- **놓는 법(픽셀):** 설정 > 디스플레이 및 터치 > 잠금 화면에서 '잠금 화면의 위젯'을 켜고, 잠금화면을 왼쪽으로 밀어 위젯 화면을 연 뒤 위젯을 길게 눌러 편집 모드에서 '오늘의 부처님 말씀'을 추가해요. 메뉴 이름은 기기마다 조금 다를 수 있어요.
- 잠금화면에서 말씀을 누르면 앱이 열리기 전에 잠금 해제를 먼저 요청해요.

### 설치와 위젯 놓기
1. 휴대폰에서 APK를 열어 설치해요. '출처를 알 수 없는 앱' 안내가 뜨면 허용해 주세요. (안드로이드 7 이상)
2. 홈 화면 빈 곳을 길게 누르고 **위젯**을 열어요.
3. '부처님 말씀'의 **오늘의 부처님 말씀**을 홈 화면에 끌어다 놓아요.

### 말씀과 번역에 대해
고대 원문(빨리어·한문)은 공공 영역이에요. 한국어와 영어 문장은 원문과 SuttaCentral의 Bhikkhu Sujato 영역(CC0, 퍼블릭 도메인)을 바탕으로 새로 옮긴 것이라 널리 알려진 번역과 표현이 다를 수 있어요. 전문가 검토는 받지 않았어요. 말씀 데이터는 [data/quotes.tsv](data/quotes.tsv)(한국어)와 [data/quotes_en.tsv](data/quotes_en.tsv)(영어)에 있어요.

### 직접 빌드하기
안드로이드 SDK나 Gradle 없이 JDK 17+, Python 3, Maven Central의 jar 세 개로 빌드해요.
```
mkdir -p ~/tools && cd ~/tools
curl -L -o android.jar https://repo1.maven.org/maven2/com/google/android/android/4.1.1.4/android-4.1.1.4.jar
curl -L -o dx.jar https://repo1.maven.org/maven2/com/jakewharton/android/repackaged/dalvik-dx/16.0.1/dalvik-dx-16.0.1.jar
curl -L -o apksig.jar https://repo1.maven.org/maven2/com/android/tools/build/apksig/2.3.0/apksig-2.3.0.jar
cd -  # 이 저장소로 돌아와서
cd app && TOOLS=~/tools bash build.sh ko   # 또는 en  → dist/buddha-widget-ko.apk
```
서명 키는 저장소에 없어요. 처음 빌드할 때 `app/keys/`에 새 키가 만들어지며, 이 키로 서명한 APK는 위의 배포 APK를 업데이트할 수 없어요.

---

## English

A **1×4 Android home-screen widget** (plus a small app) that shows a new Buddhist saying every midnight. Fully offline. The only permissions are notifications and restarting the daily reminder after the phone reboots.

- **620 sayings**: 406 words of the Buddha (Dhammapada, Sutta Nipata, Itivuttaka, Udana, the Nikayas, Diamond Sutra, the Bequeathed Teaching Sutra, Avatamsaka and more) and 214 sayings of Buddhist teachers (Zen masters, monks, nuns, bodhisattvas).
- Every saying carries its source, and teachers' sayings name the speaker. Popular quotes misattributed to the Buddha are left out.
- No saying repeats until all 620 have been shown. Tap ↻ on the widget for another; tap the text to open the app.
- App: today's saying, browse by theme or search, saved sayings, put any saying on the widget, share.

### Web page
`index.html` at the top of the repository is a page that introduces the app and links the downloads. Once GitHub Pages is turned on, it opens at https://min90dev.github.io/buddha-words-widget/ and shows a saying of the day.

### Download
- English: [apk/buddha-widget-en.apk](apk/buddha-widget-en.apk)
- Korean: [apk/buddha-widget-ko.apk](apk/buddha-widget-ko.apk) (different package, so both can be installed)

### Daily reminder (from version 1.2)
Every day at the time you choose, you get today's saying as a notification. It's the same saying the widget shows, and tapping it opens the app.
- **Default:** on, every day at 8:00 AM. On Android 13 and newer, the app asks for notification permission the first time you open it.
- **Change the time or turn it off:** in the app, at the bottom of the Today screen, under "Daily reminder". If notifications aren't allowed, an "Allow notifications" button appears there.
- The app doesn't use the exact-alarm permission, so the reminder can arrive a few minutes late depending on battery saving. Phones without lock screen widgets still get the saying this way.

### Lock screen widget (from version 1.1)
The widget can also sit on the lock screen, where the saying is shown in larger type.
- **Which phones:** only phones that support lock screen widgets show it. Pixel phones support them from Android 16 QPR2 (December 2025 update), the Pixel Tablet since 2024. Some Samsung Galaxy phones on One UI 8 or later are reported to allow third-party lock screen widgets; this was not checked. On other phones the home-screen widget works as before.
- **Adding it (Pixel):** turn on "Widgets on lock screen" in Settings > Display & touch > Lock screen, swipe left on the lock screen to open the widget page, press and hold a widget to edit, then add "Daily Buddha Words". Menu names can differ by device.
- Tapping the saying on the lock screen asks you to unlock before the app opens.

### Install and add the widget
1. Open the APK on your phone and install it (allow installs from this source if asked). Android 7 or newer.
2. Long-press an empty spot on the home screen and open **Widgets**.
3. Drag **Daily Buddha Words** from "Buddha's Words" onto the home screen.

### About the texts
The ancient originals (Pali and classical Chinese) are in the public domain. The English and Korean lines are fresh renderings based on those originals and on Bhikkhu Sujato's translations at SuttaCentral (CC0 public-domain dedication), so wording may differ from translations you know. They have not been reviewed by a scholar. Data: [data/quotes_en.tsv](data/quotes_en.tsv) and [data/quotes.tsv](data/quotes.tsv).

### Build from source
No Android SDK or Gradle needed: JDK 17+, Python 3 and three jars from Maven Central (see the commands in the Korean section above), then `cd app && TOOLS=~/tools bash build.sh en` (or `ko`). The signing key is not in this repository; the first build creates a new one in `app/keys/`, and APKs signed with it cannot update the released APKs.

Untested on real devices so far; issues welcome.
