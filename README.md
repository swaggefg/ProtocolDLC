# FuntimeVisuals

A cosmetic mod for Minecraft Fabric 1.21.4 that adds visual customization options including hats, wings, capes, particles, and more!

## Features

### 🎩 Cosmetic System
- **Hats**: Top Hat, Crown, Wizard Hat, Cat Ears, Devil Horns, and more!
- **Wings**: Angel Wings, Devil Wings, Butterfly Wings, Dragon Wings, and more!
- **Capes**: Red Cape, Hero Cape, Royal Cape, Mystic Cape
- **Particles**: Flame Aura, Hearts, Notes, Magic, Snow, Ender effects

### 🎨 GUI
- Interactive cosmetic selection screen with player preview
- Tab-based navigation (Hats, Wings, Capes, Particles)
- Real-time preview of cosmetics on your character

### 🛠️ Blocks
- **Cosmetic Station**: Open the cosmetic GUI by interacting with this block
- **Display Case**: Showcase your favorite cosmetic items

### ⌨️ Commands
- `/cosmetic open` - Open the cosmetic GUI
- `/cosmetic set <type> <id>` - Set a specific cosmetic
- `/cosmetic reset [type]` - Reset cosmetics
- `/particle set <effect>` - Set particle effect

### 🎮 Keybindings
- Press `C` (configurable) to quickly open the cosmetic menu

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/) for Minecraft 1.21.4
2. Download and install [Fabric API](https://modrinth.com/mod/fabric-api)
3. Place the FuntimeVisuals mod jar in your `mods` folder

## Building from Source

```bash
./gradlew build
```

The built mod will be in `build/libs/`.

## Development

### Project Structure
```
src/main/java/com/funtime/visuals/
├── FuntimeVisualsMod.java       # Main server initialization
├── FuntimeVisualsClient.java    # Client initialization
├── block/                       # Custom blocks
├── client/render/               # Rendering code
├── command/                     # Commands
├── cosmetic/                    # Cosmetic system
├── gui/                         # GUI screens
├── network/                     # Network packets
├── particle/                    # Custom particles
└── registry/                    # Item/Block registries
```

### Requirements
- Java 21
- Minecraft 1.21.4
- Fabric Loader 0.16+
- Fabric API

## License

This mod is licensed under the MIT License.
