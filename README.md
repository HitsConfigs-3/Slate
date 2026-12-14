# Slate

> Advanced ghost client for Minecraft **1.8.9**, built on **Fabric** with the **Ornithe** toolchain.

Slate is a client-side utility/ghost client for Minecraft 1.8.9. It was originally created by
**Ren**, and this version is a **full rework by Dream Visuals**, sponsored by **HitsConfigs**.

The goal of the project is to provide a high-quality, reliable and refined experience: modules
with solid, well-tuned logic, a lightweight event/mixin core, a clean in-game UI and JSON
profiles, so the client stays consistent and predictable even in high-stakes situations
(e.g. ranked Bed Wars).

---

## Features

Modules are organized into five categories and registered through a small runtime core
(`ModuleList` / `ClientRuntime`).

**Combat**
`AimAssist`, `AutoBlock`, `AutoClicker`, `AutoWeapon`, `Backtrack`, `Criticals`, `HitSelect`,
`Hitboxes`, `KnockbackDelay`, `KnockbackDisplace`, `LagRange`, `Piercing`, `Reach`,
`SprintReset`, `TimerRange`, `Velocity`, `Weapons`.

**Movement**
`FastAccel`, `InstantStop`, `InvWalk`, `KeepSprint`, `NoJumpDelay`, `NoSlow`, `NullMove`,
`SafeWalk`, `Sprint`, `Strafe`.

**Block**
`AutoTool`, `BlockIn`, `BridgeAssist`, `Clutch`, `FastMine`, `FastPlace`, `GhostHand`.

**Visual**
`AntiDebuff`, `BlockEsp`, `Chams`, `ChestEsp`, `FreeLook`, `Indicators`, `ItemEsp`, `ModOverlay`,
`NameTags`, `NoHurtCam`, `Notifications`, `PlayerEsp`, `Pointers`, `Trajectories`.

**Utility**
`AntiBot`, `AutoPot`, `AutoRod`, `AutoSoup`, `Blink`, `Debug`, `FakeLag`, `Friends`,
`InventoryManager`, `ItemUseFix`, `NoHitDelay`, `NoItemRelease`, `NoUseDelay`, `PingFix`,
`Refill`, `Teams`, `Timer`.

### Core highlights

- **Event system** — a dedicated `EventBus` with typed events (`EventTypes`, `Events`),
  used across modules and hooks.
- **Mixin core** — client render/input/game hooks (`slate.mixins.json`) plus an access widener
  (`slate.accesswidener`) for the needed internals.
- **Profiles & JSON config** — keybinds and per-profile configuration stored as JSON.
- **In-game UI** — module UI, overlays and notifications rendered client-side.

---

## Requirements

- Minecraft **1.8.9**
- **Ornithe** / Fabric loader (`fabricloader >= 0.19.0`)
- Java **8**

## Building from source

```bash
./gradlew build
```

The compiled mod will be placed in `build/libs/` as
`slate-<version>+mc1.8.9.jar` (plus a `-sources.jar`).

## Installation

1. Build the mod (or grab the JAR from the Releases page).
2. Drop it into the `mods` folder of your **Ornithe 1.8.9** instance.
3. Launch the game and open the client UI from the bound key.

---

## Credits

- **Original project:** Ren
- **Rework:** **Dream Visuals**
- **Sponsored by:** **HitsConfigs**

## License

All rights reserved (ARR). See the project owner for redistribution terms.
