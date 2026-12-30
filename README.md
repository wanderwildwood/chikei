<img src="screenshots/icon-512.png" width="96" alt="">

# Topo

Topographic maps for the trail, in black and white, with areas you can save for when there is no signal. For the [Mudita Kompakt](https://mudita.com/products/kompakt/) and other E Ink devices with Android 7 or later.

| | |
|---|---|
| ![USGS topo of Yosemite Valley](screenshots/1-usgs.png) | ![Save this area](screenshots/2-save-area.png) |

## Features

- **Maps with no setup:** USGS topo in the United States, OpenTopoMap elsewhere, contour lines anywhere.
- **Offline:** save the area on screen before you lose signal.
- **Tracks and paths:** record where you go, follow a section, and use GPX files.
- **Whose land:** hold the map for steepness and position, and for ownership where region packs record it.
- **Finding your way:** navigate to a marked place with distance, bearing and elevation.
- **Extra layers:** fruit and nut trees, streets you have walked, and geocaches.
- **Region packs:** public land, lot lines and forest roads from a server of your own, if you run one.

Everything it does, in detail: [the guide](docs/GUIDE.md).

## Good to know

- It does not route, and it does not replace a paper map and a compass.
- It never shows mushrooms or says what is safe to eat. Check before you pick: some spots are on private land or gone.
- On a Kompakt, switch Topo on in DuraSpeed, or a track recorded with the screen off can stop partway.

## Install

Download [chikei.apk](https://github.com/wanderwildwood/chikei/releases/latest/download/chikei.apk) and open it on the phone. For updates, use [InkWell](https://github.com/kongeskog/inkwell) or [Obtainium](https://github.com/ImranR98/Obtainium).

## Privacy

No account, no analytics and no crash reporting. Your location, tracks and marks stay on the phone; map services see the area you look at. The full list is in the [privacy policy](PRIVACY.md).

## Building

```
./gradlew assembleRelease
```

Without a signing key of your own in `signing/`, the APK comes out unsigned. For your own region packs, see [the guide](docs/GUIDE.md#building-regions).

## Credits and license

Built from [Trail Sense](https://github.com/kylecorry31/Trail-Sense) by Kyle Corry ([MIT](LICENSES/MIT-Trail-Sense.txt)). Geocaches follow [c:geo](https://github.com/cgeo/cgeo) (Apache-2.0). Maps and data, set out in full in [the guide's credits](docs/GUIDE.md#credit): USGS The National Map, PAD-US and 3DEP; [OpenTopoMap](https://opentopomap.org) (CC-BY-SA); © OpenStreetMap contributors (ODbL); SRTM; Terrain Tiles by Mapzen, with data from USGS, NOAA, Copernicus, ArcticDEM, Australia, Canada, Mexico, New Zealand, Norway, the United Kingdom and Austria; Natural Earth; Overpass API and Private.coffee; [Falling Fruit](https://fallingfruit.org); USDA Forest Service; US Census Bureau; state and county parcels; Protected Planet (UNEP-WCMC and IUCN); Copernicus DEM (DLR and Airbus).

[GPL-3.0-only](LICENSE). Trail Sense's own code keeps its MIT license. Questions and ideas: [Discord](https://discord.gg/UMW8yJg7dQ).
