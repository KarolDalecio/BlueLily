# Lírio Azul 🌺

An animated night scene of a spider lily field, with a glowing blue lily, a full moon and a palace lit by fire. It is drawn entirely in Java and uses **no image files**: the scene is stored as ASCII art inside the source code and animated live.

![Preview](preview.gif)

## Features

- **No images.** The artwork is embedded in `LirioAzul.java` as 60 × 192 characters, with a color code for each one and a 64-color palette.
- **Three rendering styles,** switched live with a key:
  - **Sand:** about 1.1 million tiny grains whose density follows the brightness of the scene.
  - **Dots:** classic pointillism, with each cell drawn as a few colored dots.
  - **ASCII:** colored characters with a soft glow (bloom).
- **Animation:**
  - Flowers sway in waves of wind.
  - The blue lily pulses and releases rising sparks.
  - Palace windows and fire flicker, and embers drift upward.
  - Petals fall and spin across the screen.
- **Seamless 10-second loop.**
- **Standard library only.** Plain Java (Swing/AWT), no dependencies.

## Requirements

- Java 11 or newer

## Running

```bash
javac LirioAzul.java
java LirioAzul
```

## Controls

| Key   | Action                                    |
|-------|-------------------------------------------|
| `P`   | Switch style: sand → dots → ASCII         |
| `F`   | Toggle fullscreen                         |
| `ESC` | Quit                                      |

## Extra modes

```bash
java LirioAzul --teste    # saves a single frame as teste_ascii.png
java LirioAzul --video | ffmpeg -f rawvideo -pix_fmt rgb24 -s 1920x1080 -r 30 -i - lirio_azul.mp4
```

`--video` writes raw RGB frames to standard output so the animation can be encoded with ffmpeg.

## Tuning

| Constant  | Default     | What it does                                                        |
|-----------|-------------|---------------------------------------------------------------------|
| `GRAINS`  | `1_100_000` | Number of sand grains. Lower it if the sand style runs slowly.      |
| `DOTS`    | `3`         | Dots per cell in the dots style. Use `2` for better performance.    |
| `T`       | `10.0`      | Loop duration in seconds.                                           |

You can also adjust the glow strength through the alpha values (`0.9f`, `0.55f`) in `paintGrid`.

## How it works

1. **`ARTE`, `CORES` and `PALETA`** store the scene as characters, per-character color indices and RGB colors.
2. **Each frame, `update(t)`**:
   - shifts characters in waves to create the wind;
   - brightens and swaps characters for the lily pulse and the flickering lights;
   - adds the particles (sparks, embers and petals).
3. **`paintGrid`** draws the frame in the selected style. It then adds the glow by shrinking the frame several times and scaling it back up behind the sharp layer