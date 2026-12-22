# Food Basket

Food Basket is an Android app for sharing surplus food and useful items with people nearby. A person posting an item adds a photo, description, and pickup details; others can browse and claim it.

- **Landing page:** [mirraonaq.com/FoodBasket.github.io](https://www.mirraonaq.com/FoodBasket.github.io/)
- **Android source:** [MirRaonaq/AndroidBots](https://github.com/MirRaonaq/AndroidBots)
- **Project status:** The modernized Android app and photo-based AI draft feature are in [PR #166](https://github.com/MirRaonaq/AndroidBots/pull/166). The changes are not merged into the default branch and no updated APK has been released. [Older releases](https://github.com/MirRaonaq/AndroidBots/releases) are historical and do not contain these changes.

## What the app does

Posters can photograph surplus food or useful items, add a description and pickup location, and share the listing. Other users can view and claim nearby listings. Follow safe-sharing practices: do not post partially eaten food, leave items in a clean and accessible place, and provide accurate pickup details.

The optional AI feature sends a selected photo to OpenAI through a local-only bridge and suggests a title, category, and short description. The person posting reviews and can edit those suggestions before sharing; nothing is posted automatically. Pickup information, allergens, expiration, and food-safety details remain user-entered. When AI drafting is unavailable, the normal manual form remains available.

## Run Food Basket

### Requirements

- Android Studio with JDK 17
- Android SDK Platform 35 and Build Tools 35.0.0
- An API 35 Google Play emulator or a compatible Android device (minimum API 23)
- Python 3.8 or later for the optional AI draft bridge
- Android Platform Tools (`adb`)

### Build the debug app

Open the `FoodBasket` directory in Android Studio and let it configure the SDK, or set `JAVA_HOME` to JDK 17 and configure the ignored `FoodBasket\local.properties` file to point to your Android SDK. From PowerShell:

```powershell
cd FoodBasket
.\gradlew.bat :app:assembleDebug
```

The debug APK is written to `FoodBasket\app\build\outputs\apk\debug\app-debug.apk`.

### Try AI listing drafts locally (optional)

The draft service binds to `127.0.0.1:8765`; the API key stays in the local environment, not in the Android app or repository. Open PowerShell in `FoodBasket`, set `OPENAI_API_KEY` using your local secret manager, then run:

```powershell
python .\local_drafts\server.py
```

Python's standard library is sufficient; no packages need to be installed. The default model is `gpt-4.1-mini`; optionally set `OPENAI_VISION_MODEL` to a vision-capable model that supports structured outputs.

With the debug app running on your device or emulator, open a second terminal and run:

```powershell
adb reverse tcp:8765 tcp:8765
```

Sign in, open **Share**, take or choose a photo, then tap **Generate draft**. Review and edit the title, category, and description, enter pickup and food-safety details yourself, and tap **Share** only when ready. If AI generation fails, complete the form manually. Stop the server with Ctrl+C and remove the device port forwarding when finished:

```powershell
adb reverse --remove tcp:8765
```

### Firebase test project

The local draft server does not need Firebase credentials and cannot publish a listing. To test sign-in and posting, create a Firebase project you control, register package `com.example.fatin.foodbasket`, enable Email/Password authentication, and configure Realtime Database and Cloud Storage. Put that project's `google-services.json` in `FoodBasket\app\src\debug`; this local configuration is ignored by Git.

### Run tests

From `FoodBasket`, run the local bridge tests with:

```powershell
python .\local_drafts\test_server.py
```

Run Android unit tests with `.\gradlew.bat :app:testDebugUnitTest`. With a device or emulator connected, run instrumentation tests using `.\gradlew.bat :app:connectedDebugAndroidTest`.

## Project history

These videos document earlier prototypes and releases; they are not current downloads:

- [Prototype](https://www.youtube.com/watch?v=X_XTFI-sr04)
- [Alpha](https://www.youtube.com/watch?v=XYYHNZdhbGs&t=2s)
- [Beta](https://www.youtube.com/watch?v=iSJF_6s901c&t=2s)
- [Original release](https://www.youtube.com/watch?v=P9wT18X_buQ)
