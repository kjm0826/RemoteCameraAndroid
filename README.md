# RemoteCameraAndroid

서버 없이 동작하는 Android 원격 촬영 보조 앱 프로젝트입니다.

## 동작 흐름
1. 촬영 대상(B) 휴대폰에 앱을 설치하고 앱에서 필요한 권한을 허용합니다.
2. 등록된 발신번호의 전화 수신 이벤트를 감지하면 촬영 요청 알림을 표시합니다.
3. 사용자가 알림을 눌러 카메라 화면을 열고 직접 촬영합니다.
4. 촬영한 사진은 대상 휴대폰의 사진 보관함(MediaStore)에 저장됩니다.

## Android 제한 및 개인정보 보호
- 앱은 백그라운드에서 몰래 카메라를 실행하거나 자동 촬영하지 않습니다. 사용자가 알림을 열고 카메라 화면에서 직접 촬영해야 합니다.
- Android 버전, 제조사, 통신사에 따라 전화 발신번호가 앱에 전달되지 않을 수 있습니다. 이 경우 촬영 요청은 처리되지 않습니다.
- 앱을 강제 종료하면 Android가 전화 상태 브로드캐스트 전달을 중단할 수 있습니다.
- 실제 기기에서 권한 및 배터리 최적화 설정을 확인해야 합니다.

## 빌드
GitHub Actions가 `main` 또는 `master` 브랜치에 push되거나 Actions의 `workflow_dispatch`로 실행되면 Debug APK를 빌드합니다.

빌드 결과는 Actions 실행 화면의 Artifacts에서 `RemoteCameraAndroid-debug-apk`를 내려받을 수 있습니다.

로컬 빌드 환경:
- JDK 17
- Gradle 8.9
- Android Gradle Plugin 8.7.3
- Kotlin 2.0.21
- Android SDK 35
- minSdk 29

## 자동 빌드
소스가 `main` 브랜치에 반영되면 GitHub Actions가 Debug APK 빌드를 시작합니다. 실행 상태는 저장소의 Actions 탭에서 확인할 수 있습니다.

## 권한
- `READ_PHONE_STATE`: 전화 상태 감지
- `POST_NOTIFICATIONS`: 촬영 요청 알림
- `CAMERA`: 사용자가 카메라 화면에서 촬영할 때 사용

서버, 계정, 인터넷 권한, 원격 업로드 기능은 포함하지 않습니다.
