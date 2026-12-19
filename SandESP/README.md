# SandESP — Fabric 1.21.11

Client-side Fabric mod that marks regular sand and red sand in nearby loaded chunks.

## Controls
- H — toggle SandESP.

## Features
- 64-block spherical scan radius.
- Yellow block outlines and orange tracers.
- Refreshes scan every 10 client ticks.
- Up to 700 markers.
- Only checks chunks already loaded by the client.

## Build
Requires JDK 21. Run `gradle build` from this folder. The mod JAR is written to `build/libs/`.

## Install
Install Fabric API for Minecraft 1.21.11 in the same profile, then put the SandESP JAR in the profile's `mods` folder.
