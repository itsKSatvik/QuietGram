# QuietGram 0.2

Android 8+ companion for official Instagram and YouTube. To update the original test build from a Mac, run `adb install -r ~/Downloads/QuietGram-0.2.apk`. Reopen QuietGram and check the Active indicator. If needed, re-enable QuietGram in Android Accessibility settings. The new service subscribes to Instagram and YouTube events. Disable it to revoke access.

## User Manual
1. Open QuietGram.
2. Select Study mode.
3. Tap Accessibility settings.
4. Find QuietGram under Downloaded apps or Installed services.
5. Enable it if you're comfortable granting Accessibility access.
6. Return to QuietGram and check whether it says Active.

If it is not working then using adb devices download
adb devices
adb install -r ~/Downloads/QuietGram-0.2.apk
Turn off USB Debugging in your phone.

## Controls

On means block. Social and Study initially block Instagram Home, Explore, Reels including shared Reels, and YouTube Shorts. Exam also blocks Stories and Instants in Instagram. Customise each separately. A break suspends both apps. An optional daily schedule temporarily selects Study, including overnight. Scheduled changes apply on the next screen check. The Home cover position setting is shared by all modes.

## Test on your device

1. In Study open Instagram, check the Stories row and bottom tabs, then try a DM and a shared Reel. If needed adjust the Home cover in Settings. Check the cover disappears in another app.
2. Open YouTube search and play a normal video. Try Shorts via the tab and a shared link. The player should close. Thumbnails may remain. If regular videos close, turn off Shorts in Controls for that mode.
3. Check Activity after opening both apps. Try a timed break and resume it early. Set a schedule around the current time and check the return to manual mode.

## Limits and privacy

Heuristics depend on interface IDs. Unknown screens stay open. Playback can start before detection. Back can leave an app. The cover may miss or overlap content. Standalone Instants, browsers and unofficial clients are outside scope. Accessibility can inspect windows and navigate back. This build checks screen IDs, selection and geometry, with no internet permission, message collection or screenshots. Settings and dated counts stay on the phone. Rapid repeats are grouped. Older dates are pruned when recording. Clear counts on Activity.

## Build

Java, JDK 17, Android SDK 35, Gradle 8.9 and Android Gradle Plugin 8.7.3. Use a local Gradle installation and run gradle assembleDebug. No signing key or wrapper included. Your locally signed APK needs a clean install if the existing signature differs. Distributed test build compiled with ECJ, D8 and SDK build tools 35.

Run JVM checks from this folder.

    javac -d out app/src/main/java/in/quietgram/Rules.java tests/RulesTest.java
    java -cp out in.quietgram.RulesTest
