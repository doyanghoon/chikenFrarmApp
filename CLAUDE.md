# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Development Commands

### Build Commands
- `./gradlew build` - Build the entire project
- `./gradlew assembleDebug` - Build debug APK
- `./gradlew assembleRelease` - Build release APK
- `./gradlew clean` - Clean build artifacts

### Test Commands
- `./gradlew test` - Run unit tests
- `./gradlew connectedAndroidTest` - Run instrumented tests on device/emulator

### Install & Run
- `./gradlew installDebug` - Install debug APK on connected device
- `adb install -r app/build/outputs/apk/debug/app-debug.apk` - Manual APK installation

## Architecture Overview

This is an Android application for chicken farm operations with the following key components:

### Core Activities
- **MainActivity** (`app/src/main/java/com/example/chickenfarmapp/MainActivity.java`): Login screen with multi-language support (English, Chinese, Korean)
- **OperationActivity** (`app/src/main/java/com/example/chickenfarmapp/OperationActivity.java`): Main operation interface with ViewPager2 and fragments
- **CustomView** (`app/src/main/java/com/example/chickenfarmapp/CustomView.java`): Custom view for farm visualization

### Key Features
1. **Multi-language Support**: Uses LocaleHelper for runtime language switching
2. **Real-time Communication**: 
   - WebSocket connection via WebSocketUtil
   - MQTT messaging via MQTTUtil
   - EventBus for internal event handling
3. **Map Visualization**: Custom map rendering with PGM format support
4. **REST API Integration**: HTTP client via HttpUtil with authentication tokens
5. **Joystick Control**: Custom JoystickView for device control

### Utility Classes (`app/src/main/java/com/example/chickenfarmapp/util/`)
- **HttpUtil.java**: REST API client with authentication
- **WebSocketUtil.java**: WebSocket connection management
- **MQTTUtil.java**: MQTT messaging
- **LocaleHelper.java**: Language switching support
- **ApiConstants.java**: API endpoint constants
- **IamgeUtil.java**: Image processing utilities
- **ToastUtils.java**: Custom toast notifications

### Fragments
- **RunningStateFragment**: Device status monitoring
- **FeedbackLogFragment**: Operation logs and feedback

### Dependencies
- Android Gradle Plugin 7.4.2
- Target SDK: 34, Min SDK: 23
- Key libraries: OkHttp, Gson, EventBus, Eclipse Paho MQTT, ViewPager2

### Project Structure
- Standard Android project structure with Java source code
- Resources include multi-density images and multi-language strings
- Custom drawable resources for UI styling
- Landscape-oriented activities (farm operation interface)

### Authentication
The app uses token-based authentication stored in SharedPreferences. Login credentials are sent to the server and a JWT token is returned for subsequent API calls.