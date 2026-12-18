# Changelog

## [1.1.4] - 2026-12-18

### Changed
- NeoForge and Forge: also for Minecraft 26.4.1.
- Requires Mycel 1.9.2 or newer.

### Fixed
- Forge 26.4: no more crash at startup on Forge 26.4-67.0.6 and newer, which includes Forge for 26.4.1 (Forge removed the call the mod used to add its settings screen).

## [1.1.3] - 2026-12-17

### Changed
- Fabric: also for Minecraft 26.4.1 (the 26.4 jar runs on it unchanged).
- Requires Mycel 1.9.1 or newer.

## [1.1.2] - 2026-12-11

### Added
- Forge support on Minecraft 26.4.

### Changed
- Requires Mycel 1.8.2 or newer.

## [1.1.1] - 2026-12-09

### Added
- NeoForge support on Minecraft 26.4.

### Changed
- Requires Mycel 1.8.1 or newer.

## [1.1.0] - 2026-12-08

### Added
- Minecraft 26.4 support on Fabric. Forge and NeoForge follow as soon as they support 26.4.

### Changed
- Requires Mycel 1.8.0 or newer.

### Fixed
- Collect All and Refill Fuel skip furnaces the player could not open by hand, such as furnaces inside spawn protection.

## [1.0.0] - 2026-11-29

### Added
- Furnace Info panel on the left of every furnace, blast furnace and smoker screen: how many furnaces are in range, items left to smelt, finished items, the XP waiting, the time left, furnaces that need fuel, and what is being smelted right now.
- Collect All: takes the finished items out of every furnace in range into your inventory, with the XP.
- Refill Fuel: gives every furnace that would run out enough fuel from your inventory to finish. Never uses lava buckets or the items being smelted.
- Range slider from 1 to 16 blocks, with a live count of the furnaces in range.
- Server settings for the largest range and to turn Collect All or Refill Fuel off.
- Installed without Mycel, the game still starts: the mod stays off and tells you in chat that Mycel is missing, with a download link.
- 11 languages.
