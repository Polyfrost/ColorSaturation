# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Changed

- Updated to OneConfig 1.12.1
- The sliders are grayed out while ColorSaturation is off

### Fixed

- Fixed resource packs that change the saturation shader not applying until the window was resized on 1.8.9 and 1.21.1
- Fixed lag and growing video memory use when a resource pack breaks the saturation shader on 1.8.9 and 1.21.1
- Fixed the effect staying off until a restart after a resource pack had an incomplete saturation shader on 1.8.9 and 1.21.1

## [1.3.7] - 2026-12-24

### Changed

- Improved performance on Minecraft 1.8.9

## [1.3.6] - 2026-12-09

### Added

- Added support for Minecraft 26.4

### Changed

- Updated to OneConfig 1.11.2

### Removed

- Dropped support for Minecraft 1.21.4–1.21.10

## [1.3.5] - 2026-12-05

### Fixed

- Fixed a black screen on some Intel GPUs on 1.21.8+

## [1.3.4] - 2026-11-22

### Fixed

- Fixed broken rendering on 1.21.4 and 1.21.5 when using non-default settings

## [1.3.3] - 2026-11-17

### Fixed

- Fixed mod name being displayed as `@MOD_NAME@`
- Fixed config being reset
- Fixed shaders not working

## [1.3.2] - 2026-11-17

### Changed

- Updated to OneConfig 1.8.0

## [1.3.1] - 2026-10-22

### Changed

- Optimized the saturation pipeline

## [1.3.0] - 2026-09-15

### Added

- Added support for Minecraft 26.3
- Ported to Minecraft 1.8.9

## [1.2.0] - 2026-08-06

### Added

- Added contrast, brightness, and hue sliders

### Fixed

- Fixed a black or frozen screen on drivers that mishandle texture-to-texture copies (Intel Windows)
- Freed the mod's render target when it is switched off, fixing a leak

## [1.1.1] - 2026-07-31

### Changed

- Optimized the shader

## [1.1.0] - 2026-07-16

### Added

- Initial release for 1.21.1–26.2

## [1.0.0] - 2024-06-24

### Added

- Initial release
