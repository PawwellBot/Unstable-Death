# Unstable Death

Unstable Death plays a custom sound through Minecraft's **Players** volume slider when you die or when your client learns that another player died. It works in singleplayer and on multiplayer servers with Fabric Loader installed on your client. No server installation or Fabric API is required.

Nearby players are detected through vanilla entity events, even with death messages disabled. Deaths outside your client's tracking range can be heard when the server sends a standard Minecraft death message. Servers can hide or customize these messages.

## Install

| Minecraft Java Edition | Client mod file |
| --- | --- |
| 1.21.11 | `unstable-death-1.21.11-1.0.0.jar` |
| 26.1, 26.2, 26.3, or 26.4 | `unstable-death-26.x-1.0.0.jar` |

Put the matching JAR in your Fabric profile's `mods` folder and launch the game with Fabric Loader 0.19.5 or newer.

## Mod Menu settings

With Mod Menu installed, open **Mods → Unstable Death → Configure**. **Proximity Sound** starts off. Turn it on to hear other players' deaths from their location, with the sound fading over 16 blocks. Your own death always plays at your selected volume. **Death Sound Volume** adjusts playback from 0% to 100% in either mode and works alongside Minecraft's **Players** volume slider.

## Sound and builds

The builds include `Wither_spawn.ogg` as the death sound. To change it, replace `src/main/resources/assets/unstable_death/sounds/death.ogg` with another mono Ogg Vorbis clip and rebuild.

With JDK 25, run `./gradlew build` on macOS or Linux, or `.\gradlew.bat build` on Windows. The two builds are under `legacy/build/libs` and `modern/build/libs`.
