# TinyCreate Legacy (Unofficial 1.12.2 port) — PREVIEW

**TinyCreate** by DFined on **Minecraft 1.12.2** (Forge or Cleanroom): tiny Create-flavoured redstone parts for
**[Tiny Redstone Legacy](https://github.com/crunkazcanbe/TinyRedstone-1.12.2)** panels — including a tiny
**Redstone Link** that talks to the real Create Redstone Links of
**[Create Legacy+](https://github.com/crunkazcanbe/Create-Legacy-Plus)**.

> **PREVIEW / beta.** Please **[report bugs here](../../issues/new?template=bug_report.md)** — not to the original
> author.

![Tiny link sending to a real Create receiver](docs/images/11_tiny_link_tx_to_create_receiver_lamp.png)

## Features
| Cell | What it does |
|---|---|
| Tiny Redstone Link | transmitter / receiver on Create link frequencies; works both ways with full-size Create Redstone Links (256-block range) |
| Tiny Analog Lever | 0–15 output, each click +1 |
| Tiny Eight Segment | hex 0–F display of the input strength |
| Tiny Pulse Extender | stretches a pulse by N ticks (GUI) |
| Tiny Pulse Timer | repeating pulse with interval + duration (GUI); powered = reset / hold |
| Tiny Inductor | ramps its output toward the input, 1 step per N ticks (GUI, invert) |
| Tiny Accumulator | back input counts up, sides count down (GUI, invert) |

- Create schematics keep panels with their cells (the schematicannon charges only the panel block).

## Screenshots
| | |
|---|---|
| ![Create transmitter to tiny link display](docs/images/11b_create_transmitter_to_tiny_link_display.png) | ![Tiny link GUI](docs/images/05_tiny_link_gui.png) |
| ![Tiny pulse timer driving a Create clutch](docs/images/08_tiny_to_create_clutch_flywheel.png) | ![Tiny link to Create receiver](docs/images/11_tiny_link_tx_to_create_receiver_lamp.png) |

## Requirements
- Minecraft **1.12.2** with **Forge 14.23.5.2860+** or **[Cleanroom](https://github.com/CleanroomMC/Cleanroom)**
- **[Tiny Redstone Legacy 0.2.0+](https://github.com/crunkazcanbe/TinyRedstone-1.12.2/releases)** (required)
- **[Create Legacy+](https://github.com/crunkazcanbe/Create-Legacy-Plus)** (required)
- Optional: [JEI](https://www.curseforge.com/minecraft/mc-mods/jei)

## Building
`./gradlew build` (Java 8, ForgeGradle 3). Put dev jars of Tiny Redstone Legacy (`Tiny_Redstone_Legacy-0.2.0-dev.jar`)
and Create Legacy+ (`create-legacy-plus-dev.jar`) into `libs/` first — compile only, not bundled.

## Known issues
- The tiny link's GUI uses buttons ("set frequency from held item", clear, TX/RX) instead of ghost slots.
- Tested in game: tiny link both directions, analog lever, eight segment, pulse timer. Pulse extender, inductor and
  accumulator are ported 1:1 but not yet tested in game.
- Some textures use 1.12 stand-ins (spruce planks for stripped spruce, Create copper block, stone slab top).
- Not tested on a dedicated multiplayer server.

## Please report bugs!
Found something broken? **[Open an issue](../../issues/new?template=bug_report.md)** with your log
(`logs/latest.log`) and mod list. Every report helps.

## Credits & license
- **[TinyCreate](https://github.com/DFined/TinyCreate)** by **DFined** — LGPL-3.0 (Modrinth listing). Its textures,
  item models and language strings are reused (converted to 1.12 formats); the Java code is re-implemented.
- Builds on **Tiny Redstone** by **dannydjdk** (GPL-3.0-or-later) and on **Create** (simibubi & the Creators of
  Create, MIT) through **Create Legacy** (Siepert123 / Melon Studios, MIT). Neither is bundled.
- This port is **LGPL-3.0** — see `LICENSE` (LGPL), `COPYING.LESSER` + `COPYING` and `NOTICE.md`. Not affiliated with or
  endorsed by the original authors.
- Made with AI (Claude Opus 5.5), directed by Josie. Built with Claude Code and Blockbench.
