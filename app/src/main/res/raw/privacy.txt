# Privacy

Last updated 29 December 2026.

Topo keeps your location, tracks and marks on the phone. There is no account, no analytics and
no crash reporting, and nothing you record is sent anywhere unless you share it yourself (a GPX
file through Android's share sheet, for instance).

## When it uses the network

Only for maps and the Forage and Streets layers, and only while you are using them:

- **Map tiles and elevation, while the map is open.** The map fetches the tiles for what is on
  the screen: USGS topo from The National Map (`basemap.nationalmap.gov`) in the US,
  OpenTopoMap (`tile.opentopomap.org`) elsewhere, and elevation tiles from the Terrain Tiles on
  AWS (`s3.amazonaws.com/elevation-tiles-prod`) for contour lines and the elevation readout.
  Nothing is fetched for places you are not looking at, and the home-screen widget never
  fetches anything.
- **When you save an area.** "Save this area" downloads the USGS tiles (US only) and the
  elevation for what is on the screen, once, after showing you the size.
- **Fruit and nut trees, while the Forage layer is on.** The layer is off until you add it.
  While it is on, Topo asks for the fruit and nut trees and shrubs in the part of the map on
  the screen, once the map has been still for a moment: from OpenStreetMap through the
  Overpass API (`overpass-api.de`, or, only when that server is busy or does not answer, the
  public Overpass server run by Private.coffee, `overpass.private.coffee`, which is sent the
  same rounded map area), and, in builds with a Falling Fruit key, from Falling Fruit
  (`fallingfruit.org`). All either is told is the corners of the map squares on the screen,
  rounded to about 100 m, plus, when you open a Falling Fruit spot, that spot's number.
  What comes back is kept on the phone for a month, so the same place is not asked for again.
- **Streets, while the Streets layer is on.** The layer is off until you add it. While it is on,
  Topo asks for the streets and paths in the part of the map on the screen, once the map has been
  still for a moment, from OpenStreetMap through the same Overpass servers as Forage (the
  main one, or the Private.coffee one when it is busy), and keeps them on the phone, asking for
  a place again only after six months. All the server is told is the corners of the map squares
  on the screen, rounded to about 100 m. Which streets you have walked is worked out on the phone
  from your recorded and imported tracks; no track, position or count is ever sent. With no
  signal the kept streets are drawn.
- **Geocaches, while the Geocaches layer is on.** The layer is off until you add it. Caches
  from a GPX file you open stay on the phone. In this build, while the layer is on, Topo also
  asks the Opencaching sites for the caches in the part of the map on the screen, once the map
  has been still for a moment: only the sites this build has a key for (in the release from this
  repository, `www.opencaching.us`; a build may also have keys for `www.opencaching.de`,
  `opencaching.pl`, `www.opencaching.nl`, `www.opencaching.ro` and `opencache.uk`), and only those
  whose region is on the screen. All a site is told is the corners of the map squares
  on the screen (squares about 10 km across), the phone's language, so a cache's text can come
  in it, and this build's key for that site, which is the same in every copy of the app. Which
  caches you found or did not find, and your notes, are never sent: field notes leave the phone
  only as a file you export. What comes back is kept for a week before the same place is asked
  for again. Opening a cache's web page goes to the browser.
- **When you download region packs** from a server you set yourself, and only when you ask.

Each request says it comes from Topo, with a link to this repository, as the map services ask.
Like any web request it reaches the server with your IP address and the tile asked for, which
shows roughly what area you are looking at. None of these services is sent your GPS position,
tracks or marks.

Choose **My region packs only** under Settings > Map > Map and Topo does not use the network for
maps at all.

## Permissions, and what each is for

Android asks you for Location, Camera and Physical activity before they are used, and on
Android 13 and later for Notifications too; the rest it grants on install.

- **Location** (precise and approximate): to put you on the map, record tracks and navigate.
  It stays on the phone.
- **Background location**: Topo does not use it and does not ask for it. Location is read
  only while the app is open or while a track is recording and its notice is showing.
- **Camera**: only while you use it, for the sighting compass (a bearing taken through the
  camera, on the Navigation tab and when entering a bearing), for reading a beacon from a QR
  code, and for photographing a paper map or trailhead board under Offline Maps > + > Camera.
  That photo is kept on the phone as the map, until you delete the map; no other picture is
  saved, and none is sent.
- **Physical activity**: to count steps, for pace on the Navigation tab when you choose it.
- **Notifications**: for the notice Android requires while a track is recording or steps are
  being counted.
- **Internet**: for maps, elevation, the Forage layer and region packs, as above.
- **Foreground service** (location and health): to keep recording a track, or counting steps,
  with the screen off.
- **Start at boot**: to carry on recording a track after the phone restarts.
- **Vibrate**: a short buzz when a QR code is read or a dial clicks round.
- **Keep awake**: for Android's background-work library, so its tidy-ups of old map data
  finish; and, with a home-screen widget placed, for up to a minute while the widget is
  brought up to date.

## What stays on the phone

Topo does not allow Android's backup: nothing it keeps goes to a cloud backup or is copied to a
new phone by Android's transfer. To move your data, use Settings > Backup, which writes a file
you choose where to keep. Saved areas, elevation and the layers' streets and trees are not in
that file: on a new phone, save the areas again and load the elevation again.

- Tiles you have looked at, in a cache of up to 100 MB that the phone may clear, kept as long
  as each server says.
- Saved areas, until you delete them under Settings > Map > Saved areas.
- Elevation fetched while looking at the map, up to about 150 tiles; the oldest go first.
- Streets the Streets layer fetched, until six months pass and there is signal to fetch them
  again, and thrown out after a year unseen; those kept with a saved area stay.
- Fruit and nut trees the Forage layer fetched, for a month before they are asked for again, and
  thrown out after four months unseen; those kept with a saved area stay.
- Geocaches: those from files you opened, until you remove them from the map menu; which caches
  you found or did not find, and your notes, which stay when those are removed; those the
  Opencaching sites sent, for a week before they are asked for
  again, and thrown out after four months unseen; those kept with a saved area stay.

<!-- shared-about privacy section -->
## Who we are

Topo is made by wander wildwood, an independent developer: one person, not a company. wander wildwood is the data controller for anything the app itself handles, and that is very little. What you put in Topo stays on your phone. The only things that go out are the requests described above: requests for the map tiles and elevation of the part of the map on the screen, to The National Map (USGS), OpenTopoMap and Terrain Tiles on AWS; while the Forage layer is on, a request for the fruit and nut trees in the rounded map area on the screen, to OpenStreetMap's Overpass API (or Private.coffee) and Falling Fruit, plus the number of a Falling Fruit spot you open; while the Streets layer is on, a request for the streets and paths in that rounded area, to the same Overpass servers; while the Geocaches layer is on, a request for the caches in the map squares on the screen, to the Opencaching sites for that region; and region pack downloads from a server you set yourself, when you ask. None of them carries your GPS position, tracks or marks. The developer receives nothing, so holds no data about you.

## How to contact us

Write to email@wanderthe.dev about your data, this policy or anything else. The same address is in the app, under About.

## Your rights

If you are in the EU, the EEA or the UK, the GDPR gives you the right to:

- see the personal data held about you (access)
- have it corrected (rectification) or deleted (erasure)
- limit how it is used (restriction)
- object to its use (objection)
- get a copy to take elsewhere (portability)
- withdraw your consent at any time, where something rests on it
- complain to a data protection supervisory authority, for example the one where you live

Similar laws elsewhere, such as the CCPA in California, give you the right to know, delete and correct, and to opt out of the sale or sharing of your data. Nothing from Topo is sold or shared.

Since Topo keeps what it stores only on your phone, you can exercise most of these rights yourself: delete saved areas under Settings > Map > Saved areas, save a copy with Settings > Backup, clear the app's data in Android's settings, or uninstall the app, which deletes all of it. For anything you cannot do yourself, write to the address above.

Topo connects to The National Map (USGS), OpenTopoMap, Terrain Tiles on AWS, OpenStreetMap's Overpass API, Private.coffee, Falling Fruit and the Opencaching sites. They are separate from this app and from its developer, and what they receive is covered by their own privacy policies; ask them about what they hold.
If you point Topo at a server of your own, what that server keeps is yours to manage.
<!-- /shared-about privacy section -->

<!-- shared-about legal section -->
## Legal basis (EU / EEA and UK)

The app gives the developer no personal data, so the developer needs no legal basis for it under the GDPR. What the app does on this phone, it does for you and for your own use. When it contacts a service or a server, it does so to provide a feature you use (Article 6(1)(b) GDPR).

## How long data is kept

What the app keeps on this phone stays until you delete it, clear the app's data in Android's settings or uninstall the app. Anything saved, shared or synced outside the app stays there until it is removed there. How long a service or a server keeps a request is set by whoever runs it.

## Dark mode

When Home, the author's launcher, is on the phone, the app follows its dark mode switch. It asks Home only whether dark mode is on, and the answer stays on the phone.
<!-- /shared-about legal section -->
