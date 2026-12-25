# Doom-Istaan Story Mod — Scene 1 (Hook)

## Requirements
- Minecraft Java 1.20.1
- Forge 47.2.0
- Java 17
- GeckoLib 4.4.9 for Forge 1.20.1

## Build / install
1. Install Java 17 and the Forge 1.20.1-47.2.0 client.
2. Put the matching GeckoLib Forge 1.20.1 jar in your `mods` folder.
3. Open this project in IntelliJ IDEA or run `gradlew genIntellijRuns` / `gradlew build` after adding the Gradle wrapper for Gradle 8.x.
4. Copy `build/libs/doomistan-1.0.0.jar` into `.minecraft/mods`.
5. Start Minecraft with Forge.

## Scene 1
Stand in a flat, open area with at least 20x20 blocks free, then run:
`/doom scene 1`

The current prototype stages a small oak house and puts the player in front of it. `/doom reset` restores the exact blocks in the staging volume. `/doom next` currently replays Scene 1 until later scenes are implemented.

## Important prototype scope
This first compiling-oriented pass establishes the Forge mod, GeckoLib entity foundation, scene command, and reset-safe house staging. The timed roof blast, subtitle scheduler, custom Doom renderer/model/animations, and cinematic camera director are the next implementation slice after you confirm the staging layout. Voice recordings are intentionally not bundled; audio hooks will be added as placeholders.
