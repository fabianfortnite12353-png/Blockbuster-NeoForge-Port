# Blockbuster for NeoForge 1.21.1

Make machinimas inside Minecraft. Build a scene, put actors in it, record what you play, and shoot it with a camera that moves the way you want.

This is a port of Blockbuster to **NeoForge 1.21.1**. Everything you need ships in one jar: Blockbuster itself plus McLib (the GUI library), Metamorph, Aperture and Chameleon.

## What you can do

- **Actors.** Spawn actors, give them any model or skin, and make them do things.
- **Record and replay.** Play a take yourself, save it, and let an actor repeat it. Movement, swings, item use, block placing and chat lines are all recorded.
- **Scenes and director blocks.** Group several actors into a scene and start or stop the whole thing with one command or a block.
- **Model blocks.** Put any model into the world as a block, with its own pose and animation.
- **Custom models.** Load your own `.json` / `.obj` models and Blockbench-style animations.
- **Morphs.** Turn yourself or an actor into any mob or custom model (Metamorph).
- **Camera work.** Plan camera paths with keyframes, curves and fixtures (Aperture), then play them back during a take.
- **Chroma and green screen tools** for clean cut-outs (Chameleon).
- **Video capture.** Record a take straight to an image sequence or video (ffmpeg needed for video files), with shader packs supported.

## Shaders

Works with Iris and Sodium. Blockbuster notices Iris on its own and captures video after the shader pass, so your recordings look like what you see.

## Requirements

- Minecraft 1.21.1
- NeoForge 21.1.x
- Java 21

Iris and Sodium are optional.

## Good to know

- This is an unofficial port of the Fabric 1.20.4 version. The original mod and its tools were made by McHorse.
- Tested on a single-player client. Dedicated servers and multiplayer have not been tested yet, so treat them as experimental.
- Open the dashboard with the `0` key (the default McLib key) to reach scenes, model blocks, the model editor, recordings, textures and particles.

## Companion mod: Blockbuster MCP (optional)

A small separate mod that opens a local server so an AI assistant can run commands, take screenshots and edit Blockbuster data while you play. It only listens on your own computer and is off the moment you remove the jar.

## License

GPL-3.0, same as the original. Source: see the project page.
