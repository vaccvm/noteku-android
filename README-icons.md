# Noteku launcher icon assets

The launcher now uses a density-specific PNG fallback on Android 4.4–7.1 and an adaptive icon on Android 8.0+.

- `app/src/main/res/mipmap-mdpi/ic_launcher.png` and `ic_launcher_round.png`: 48 px.
- `mipmap-hdpi`: 72 px.
- `mipmap-xhdpi`: 96 px.
- `mipmap-xxhdpi`: 144 px.
- `mipmap-xxxhdpi`: 192 px.
- `mipmap-anydpi-v26/ic_launcher.xml`: adaptive launcher icon.
- `drawable/ic_noteku.xml`: full VectorDrawable, native from API 21.
- `drawable/ic_launcher_foreground.xml`: adaptive icon foreground.
- `values/ic_launcher_colors.xml`: adaptive background color.
- `design/noteku-icon.svg`: editable master artwork.

The manifest continues to reference `@mipmap/ic_launcher` and `@mipmap/ic_launcher_round`.
