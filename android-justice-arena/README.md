# Justice Arena Lab (Android)

Standalone offline training mini-arena with a Justice-inspired dark UI.

## Modules
- Auto Aim: draws a tracking line to the practice target.
- Auto Dodge: moves the practice player away from incoming practice projectiles.
- Auto Fire: increments the practice score automatically.
- DNS latency check: measures a normal hostname lookup on the device. It does not change Android's DNS settings.

This app does **not** read or overlay Brawl Stars, inject input, modify the game, or automate a real match. All automatic behavior exists only inside this separate toy simulation.

## Build
Run `gradle assembleDebug` from this directory with Android SDK installed. The APK is produced at `app/build/outputs/apk/debug/app-debug.apk`.
