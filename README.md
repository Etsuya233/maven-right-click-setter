# Maven Right-Click Setter

An IntelliJ IDEA plugin that lets you right-click on an XML file and set it as the Maven User Settings File.

## Features

- Right-click any XML file in the Project view or Editor and select **"Set as Maven User Settings File"**
- Instantly updates the Maven User Settings path under `Settings > Build, Execution, Deployment > Build Tools > Maven`
- Works from both the Project view popup menu and the Editor popup menu

## Installation

### From JetBrains Marketplace

*(Coming soon)*

### Manual Installation

1. Download the latest `.jar` from the [Releases](https://github.com/etsuya/maven-right-click-setter/releases) page
2. In IntelliJ IDEA, go to `Settings > Plugins > ⚙️ > Install Plugin from Disk...`
3. Select the downloaded `.jar` file
4. Restart the IDE

## Usage

1. Right-click on any `.xml` file (e.g., `settings.xml`) in the Project view
2. Select **"Set as Maven User Settings File"**
3. A notification will confirm the path has been set

## Compatibility

- IntelliJ IDEA 2023.1+
- Requires the Maven plugin (bundled with IntelliJ IDEA)

## Building from Source

```bash
./gradlew buildPlugin
```

The plugin jar will be in `build/libs/`.

## License

MIT
