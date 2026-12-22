# Team AndroidBots
## Food Basket

[![Gitter](https://badges.gitter.im/Join%20Chat.svg)](https://gitter.im/AndroidBots/Lobby?utm_source=badge&utm_medium=badge&utm_campaign=pr-badge&utm_content=badge)

![](images/logo.png)

Check out our landing page: http://mirraonaq.me/FoodBasket.github.io/

Archived APK (does not include the current changes): https://drive.google.com/open?id=1ibrk7oB18htScBndD93rBiTLHZGWd8M5

The current source builds for Android 6.0 (API 23) and newer and targets Android 15 (API 35).

### Project Description

Food Basket is for free food and items.

Suppose you are at an event and at the end there are pizza slices left. Instead of it going to waste, you can share the food with the community or people near you. Food Basket allows you to snap a picture of the food, then give a description, such as building, room number, and quantity. Date and time will automaically be implemented when a user shares their food or item. Users nearby will have the chance to claim it. This same process also works with unwanted items such as furniture, books, and more.


- No "half eaten food" meaning no food that someone has taken a bite out of
- Leave food in a sanitary area
- Should be left in an area accessible by other users

### User Story

"I want free food"

"I have fresh food that nobody wants and I don't want to throw it away."

"I have a chair that I don't need it but it could be useful for someone else."

"There's always leftovers food after the event, someone must want it."

### MVP(Minimum Viable Product)

Food Basket is an android app that helps users share and claim foods or items. A user would be able to snap a picture of the food or item. Then, the user will provide a description , along with the building and room number in which the food or item is located in. Date and time will automaically be implemented when a user shares their food or item. Users will be able to view or claim the food or item in the claim page.

### Add-on Features:

1. Ability to moderate fraud/fake activities. Such as users can report other users for fake or absurd content.

2. Users will be limited to the amount of times they can claim an item or food

3. Users can filter the list to food or items

4. Ability to use within a group instead or location. For example to only share location of food or item within a dorm hall or with a group of friends.


**Prototype**:
https://www.youtube.com/watch?v=X_XTFI-sr04

**Alpha Release**:
https://www.youtube.com/watch?v=XYYHNZdhbGs&t=2s

**Beta Release**:
https://www.youtube.com/watch?v=iSJF_6s901c&t=2s

**Official Release**:
https://www.youtube.com/watch?v=P9wT18X_buQ

### Run Food Basket

**Local AI listing drafts (debug build)**

1. Open `FoodBasket` in an Android Studio version that supports AGP 8.9, select JDK 17 for Gradle, and install Android SDK Platform 35, Build Tools 35.0.0, and Platform Tools. Point your ignored `FoodBasket\local.properties` at the SDK (Android Studio can set it), or set `ANDROID_HOME`. Run the debug build on an API 35 Google Play emulator or connected device. To build from PowerShell, set `JAVA_HOME` to your JDK 17 directory and run `.\gradlew.bat :app:assembleDebug` from `FoodBasket`.
2. Set `OPENAI_API_KEY` in your local shell using your secret manager. Keep it out of source, Gradle properties, and the APK. From `FoodBasket`, run `python .\local_drafts\server.py` (Python 3.8+, no packages to install). The server binds to `127.0.0.1:8765`; optionally set `OPENAI_VISION_MODEL` to a vision model supporting structured outputs (default `gpt-4.1-mini`).
3. With the device running, use `adb reverse tcp:8765 tcp:8765` (add `-s SERIAL` after `adb` if multiple devices are connected). In the app, sign in, open **Share**, and take a photo or use **Choose photo** in the menu. Tap **Generate draft** to send only the photo to OpenAI. Enter pickup details and any allergen, expiration, or food-safety notes yourself, then review and edit the proposed title, category, and description before tapping **Share**. If the draft server or API fails, fill in the same form manually.

The local server does not publish listings or need Firebase credentials. For sign-in and test posts, register `com.example.fatin.foodbasket` in a Firebase test project you control, enable Email/Password sign-in, provision Realtime Database and Cloud Storage, and place the downloaded `google-services.json` in `FoodBasket\app\src\debug` (ignored by Git). This overrides the legacy project configuration for debug builds. Stop the draft server with Ctrl+C and remove device forwarding with `adb reverse --remove tcp:8765` when finished.

**Archived APK instructions (not for current builds)**

1. Download the latest APK above

2. Before you can install the APK on your phone you will need to make sure that third-party apps are allowed on your device. Go to Menu > Settings > Security > and check Unknown Sources to allow your phone to install apps from sources other than the Google Play Store.

3. Once you've downloaded the APK file on your computer, connect your device to your computer. At this point, you may be asked if you want to charge your phone or connect it as a 'media device.' Choose Media device.

4. Find your phone's folder on your computer. It will be in 'My Computer' or 'Computer' on Windows (PC). Then, copy the APK file into a folder of your choice in your Android smartphone. You will now be able to search for the file location in the My files folder of your device. Find the APK file, tap it, then hit Install.

Note: If the app crashes after pressing "LOGIN" you need to update google play services in the emulator. In this case launch the "Play Store" app which will prompt you to update play services.


**How to Run Food Basket (Android Device)**

You can also install Food Basket from the browser on your Android smartphone or tablet. 

Open your browser, naviagte to this page, tap the download the APK above. You should then be able to see it downloading on the top bar of your device. Once it's downloaded, open Downloads , tap on the APK file, and tap Yes when prompted. The app will begin installing on your device.

Note: If the app crashes after pressing "LOGIN" you need to update google play services in your phone. In this case launch the "Play Store" app which will prompt you to update play services.
