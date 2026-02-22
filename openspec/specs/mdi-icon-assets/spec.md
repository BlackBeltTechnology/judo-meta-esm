# mdi-icon-assets Specification

## Purpose
CLI command for downloading Material Design Icons from the `@mdi/svg` npm package, pre-rendering PNGs at multiple sizes using Apache Batik, and storing them in the designer bundle for git tracking.

## Requirements

### Requirement: CLI command downloads MDI icons from npm
The system SHALL provide a CLI command `mdi-update` that downloads all Material Design Icons from the `@mdi/svg` npm package and stores the SVG files and metadata locally.

#### Scenario: Download MDI icons for the first time
- **WHEN** the user runs the `mdi-update` CLI command
- **AND** no MDI icons exist locally
- **THEN** the system downloads the latest `@mdi/svg` npm package
- **AND** extracts all SVG icon files
- **AND** stores the `meta.json` metadata file at `designer/icons/mdi/meta.json`
- **AND** saves the downloaded package version to `designer/icons/mdi/version.txt`

#### Scenario: Update MDI icons to newer version
- **WHEN** the user runs the `mdi-update` CLI command
- **AND** MDI icons already exist locally
- **THEN** the system downloads the latest `@mdi/svg` npm package
- **AND** replaces all existing SVG and PNG files with the new versions
- **AND** updates the `meta.json` metadata file
- **AND** updates `designer/icons/mdi/version.txt` with the new version

### Requirement: CLI command tracks installed MDI version
The system SHALL save the downloaded `@mdi/svg` package version in a `version.txt` file so the downloader and converter can determine which version is currently installed.

#### Scenario: Version file is written after download
- **WHEN** the `mdi-update` command successfully downloads and converts icons
- **THEN** the file `designer/icons/mdi/version.txt` SHALL contain the `@mdi/svg` npm package version string (e.g., `7.4.47`)

#### Scenario: Display current installed version
- **WHEN** the user runs the `mdi-update` CLI command
- **AND** `designer/icons/mdi/version.txt` exists
- **THEN** the system SHALL display the currently installed version before proceeding

### Requirement: CLI command pre-renders PNGs at multiple sizes
The system SHALL convert all downloaded MDI SVG icons to PNG format at 16x16, 24x24, and 32x32 pixel sizes.

#### Scenario: Render PNGs from SVGs
- **WHEN** the `mdi-update` CLI command has downloaded SVG icons
- **THEN** the system renders each SVG icon as a PNG at 16x16 pixels and stores it in `designer/icons/mdi/16/<icon-name>.png`
- **AND** renders each SVG icon as a PNG at 24x24 pixels and stores it in `designer/icons/mdi/24/<icon-name>.png`
- **AND** renders each SVG icon as a PNG at 32x32 pixels and stores it in `designer/icons/mdi/32/<icon-name>.png`

#### Scenario: PNG icons are black on transparent background
- **WHEN** an SVG icon is rendered to PNG
- **THEN** the resulting PNG SHALL have a transparent background
- **AND** the icon path SHALL be rendered in black (#000000)

### Requirement: Pre-rendered PNGs are committed to git
The system SHALL store pre-rendered PNG files and metadata in the designer bundle's resource directory so they can be committed to git.

#### Scenario: PNG files stored in designer bundle
- **WHEN** the `mdi-update` command completes
- **THEN** all PNG files SHALL exist under `designer/icons/mdi/{16,24,32}/` directory
- **AND** the `meta.json` file SHALL exist at `designer/icons/mdi/meta.json`
- **AND** these files SHALL be tracked by git (not in .gitignore)

### Requirement: CLI uses Apache Batik for SVG-to-PNG conversion
The system SHALL use Apache Batik Transcoder for converting SVG files to PNG format.

#### Scenario: SVG conversion with Batik
- **WHEN** the system converts an SVG icon to PNG
- **THEN** the system SHALL use Apache Batik's `PNGTranscoder` to perform the conversion
- **AND** the conversion SHALL produce correct output for standard MDI SVG paths (24x24 viewBox)
