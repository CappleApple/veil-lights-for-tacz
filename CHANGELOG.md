# Changelog

## 1.1.4 - 2027-01-01

### Fixed

- First-person flashlights now follow the weapon as you turn and aim up or down with shaders enabled.
- Fixed the flashlight disappearing or drifting off its mount with TaCZ:Accel installed.
- Fixed missing light on walls and floors with Iris installed, including when shader packs are turned off.

## 1.1.3 - 2026-11-25

### Fixed

- Fixed weapon flashlights switching on without lighting up the world in official TaCZ 1.2.0 and its November 15 hotfix.
- Other players can now see the beam and lens flare follow the flashlight attachment in third person on official TaCZ 1.2.0.

### Changed

- Requires Veil Volume Lights 1.0.1 on the client.

## 1.1.2 - 2026-09-26

### Fixed

- Corrected the tan LoPro flashlight pointing sideways instead of forward. Its beam and lens flare retain the attachment's animated position and weapon movement.

## 1.1.1 - 2026-09-25

### Fixed

- Preserved the stencil buffer used by TaCZ scopes such as ACOG and HAMR, fixing oversized blackout masks at hipfire and blocked scope views while aiming.

### Changed

- Changed the license to CC BY-NC-SA 4.0 with an additional permission for Minecraft modpacks and servers, including monetized packs and servers.

## 1.1 - 2026-08-22

### Added

- Multiplayer flashlight toggle synchronization when the addon is installed on the server. Other modded clients now receive each player's on/off state for beams and lens flares.
- Initial flashlight state synchronization when players log in or come into tracking range.

## 1.0.2 - 2026-08-22

### Added

- Flashlight icon in the in-game mod list.

## 1.0.1 - 2026-08-22

### Changed

- Removed the addon's Artificial Beam Source test block. Test point, spot, and area lights remain in the separate Veil Volume Lights library.

## 1.0 - 2026-08-22

### Added

- Veil-powered TaCZ weapon flashlights that follow attachment animations in first and third person, with an L-key toggle and third-person lens flares.
- Per-attachment datapack profiles for beam length, width, color, intensity, shadows, and volumetric strength, with defaults for PEQ-15, PEQ-6, and Nightstick.
- Automatic recognition of flashlight emitter bones on laser attachments and local TOML fallback profiles.
- Server synchronization of datapack attachment profiles.
- Transparent-medium lighting through the separate Veil Volume Lights library, including colored glass and water.
- Artificial Beam Source test block.
