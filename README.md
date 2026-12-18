<p align="center"><img src="docs/images/banner.png" alt="Blockbuster for NeoForge" width="720"></p>

# Blockbuster for NeoForge 1.21.1

An unofficial port of [Blockbuster](https://github.com/mchorse/blockbuster) to **NeoForge 1.21.1**. Record actors, direct scenes, morph into any model, plan camera paths and capture video, all inside Minecraft.

The port is based on the Fabric 1.20.4 version ([blockbuster-1204](https://github.com/mchorse/blockbuster-1204)). McLib, Metamorph, Aperture and Chameleon are built into the one jar, so there is nothing else to install. The original mod and all of its tools were made by McHorse; this repository only moves the code to a new loader and Minecraft version. See `ATTRIBUTION.md` for the full list of bundled code and licenses.

## What you can do

<img src="docs/images/features.png" alt="Features: actors, recording, scenes, model blocks, custom models, morphs, camera paths, green screen, video capture" width="640">

## From idea to finished shot

<img src="docs/images/workflow.png" alt="Build, record, direct, shoot" width="720">

## What is in the jar

<img src="docs/images/one-jar.png" alt="Blockbuster, McLib, Metamorph, Aperture and Chameleon in one jar, with requirements" width="640">

## Requirements

- Minecraft 1.21.1
- NeoForge 21.1.x
- Java 21

Iris and Sodium are optional.

## Installing

Build the jar (see below) or take it from the releases, and drop `blockbuster-2.7.3-1.21.1.jar` into your `mods` folder. The `vecmath` library is bundled inside it.

Open the McLib dashboard with the `0` key to reach scenes, model blocks, the model editor, recordings, textures and particles.

## Shaders

Blockbuster detects Iris on its own (it is not a hard dependency). Video capture records after the shader pass, shadow passes are left alone, animated GIF/VOX textures become PBR maps, and Aperture camera curves can drive shader options, uniforms and `sunPathRotation`. The shader integration is seven mixins in `blockbuster.iris.mixins.json` that only apply when every expected Iris class is present.

Built and tested against Iris 1.8.12 with Sodium 0.6.13 and Iris 1.8.14-beta.1 with Sodium 0.8.13. With other Iris versions only the shader-curve part switches itself off.

## Building

```
gradlew build
```

The jar ends up in `blockbuster/build/libs`. Gradle downloads a JDK 21 if you do not have one.

Useful development commands:

```
gradlew :blockbuster:runClient                        # dev client
gradlew :blockbuster:runClient -PwithIris             # with Iris and Sodium
gradlew :blockbuster:runClient -PquickWorld=<name>    # jump straight into a world
gradlew :blockbuster:runClient -PwindowSize=1600x900
gradlew :blockbuster:runClient -PmixinAudit           # loads every mixin target, prints failures
```

## Status

Tested on a single-player dev client and inside the Modrinth app:

- start to main menu, all mixin configs apply, creating and entering a world
- actors, director blocks and model blocks, saving and replaying recordings
- gun shots, the Metamorph morph menu, third-person view with a morph
- all eight dashboard panels
- the commands `/record`, `/modelblock`, `/morph`, `/on_head`, `/damage` and `/spectate`
- video capture with F4 (PNG sequence, also with a shader pack active)
- Iris and Sodium with a shader pack on both version pairs above

Not tested yet: dedicated servers, multiplayer, mp4 output through ffmpeg (ffmpeg was not installed), Aperture shader curves in detail.

One known difference from the Fabric version: the hitbox override while sleeping is gone, because vanilla 1.21 fixes that itself.

## Companion mod

[Blockbuster MCP](https://github.com/fabianfortnite12353-png/blockbuster-mcp) is a separate optional mod that lets an AI assistant control the game. It is not needed for Blockbuster.

## License

GPL-3.0, the same as the original. See `LICENSE` and `ATTRIBUTION.md`.
