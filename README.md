# RUNVERSE 3D

Endless three-lane runner for Android. Native Java and OpenGL ES 2.0, fully offline, Android 7.0 and newer.

**So far:** Max, four worlds (Wonder City, Mystery Jungle, Golden Desert, Frozen Mountain) that change during a run, five power-ups (magnet, shield, rocket, double coins, jump booster), swipe controls, jump, slide, obstacles, coins, difficulty stages, score, sound, saving, and the splash, home, pause and game-over screens.

Open this folder in Android Studio, connect a phone and press Run.

## Where things are

All under `app/src/main/java/com/runverse/endless`.

| Change | File |
| --- | --- |
| Speeds, jump, slide, lane width | `game/GameConfig.java` |
| Difficulty stages | `game/Difficulty.java` |
| Obstacle and coin layout | `game/TrackGenerator.java` |
| Power-up times and chances | `game/PowerUp.java` |
| Power-up models and timers | `render/PowerArt.java`, `ui/PowerBar.java` |
| Order and length of worlds | `game/WorldMap.java` |
| Max, city and shared models | `render/Art.java` |
| Other worlds | `render/JungleArt.java`, `DesertArt.java`, `SnowArt.java` |
| Sky and light colours | `render/Palette.java` |
| Lighting, fog and road curve | `render/Shader.java` |
| Screens | `ui/GameUi.java` |
| Sound effects | `audio/Sounds.java` |
| Music | `audio/Tunes.java` |

## Test

`gradlew testDebugUnitTest` runs the rules, including a bot that must survive hours of simulated play.

In debug builds the game can play itself and log its frame rate (tag `Runverse`):

```
adb shell am start -n com.runverse.endless/.MainActivity --ez autopilot true
```

If Gradle says "Unable to establish loopback connection", set this environment variable first (any short folder that exists):

```powershell
$env:JAVA_TOOL_OPTIONS = '-Djdk.net.unixdomain.tmpdir=D:/gtmp'
```

## Before the Play Store

- Choose the final `applicationId` in `app/build.gradle`. It is permanent after the first upload.
- Create a signing key (Build > Generate Signed App Bundle) and back it up.
- Raise `versionCode` for every upload.
