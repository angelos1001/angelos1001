# Credits

## Music
All soundtrack music is released under **CC0 1.0 (public domain)** by its authors and was downloaded
from OpenGameArt.org on 2026-12-16 (the four tracks for lands 5-8 were added later the same day). CC0 does not require credit, but we credit the composers anyway.
Each track was trimmed for looping, loudness-normalised and converted to mono MP3 (64 kbps).
They are stored as `music/<name>.js` (base64) so they also play when the game is opened as a local file.

| In game | Track | Composer | Source | License |
|---|---|---|---|---|
| Title screen | The Adventure Begins | Frenchyboy Studios | https://opengameart.org/content/the-adventure-begins | CC0 |
| Greenwood Meadow | Puppy Playing in The Garden (no woof) | Spring Spring | https://opengameart.org/content/puppy-playing-in-the-garden | CC0 |
| Sunscorch Dunes | Desert Theme - 8bit Chiptune Theme | Wolfgang_ | https://opengameart.org/content/desert-theme-8bit-chiptune-theme | CC0 |
| Moonshade Keep | 8-bit Haunted House Theme | Wolfgang_ | https://opengameart.org/content/8-bit-haunted-house-theme | CC0 |
| Emberpeak Caldera | Fire Level (Danish Mega Pony v.4 OST, Track 02) | Spring Spring | https://opengameart.org/content/fire-level | CC0 |
| Wyvern fights | Great Boss | Spring Spring | https://opengameart.org/content/great-boss | CC0 |
| Golem fights | Boss Battle #1 [8-bit re-upload] (V1) | nene | https://opengameart.org/content/boss-battle-1-8-bit-re-upload | CC0 |
| Frostfang Peaks | Lunar Moth (dual-licensed; used under CC0) | Locomule | https://opengameart.org/content/lunar-moth | CC0 |
| Crystal Caverns | 8-Bit Cave Loop | Wolfgang_ | https://opengameart.org/content/8-bit-cave-loop | CC0 |
| Skyward Isles | Tropical Fantasy | Spring Spring | https://opengameart.org/content/tropical-fantasy | CC0 |
| Shadow Citadel | JRPG - End Dungeon | HydroGene | https://opengameart.org/content/jrpg-end-dungeon | CC0 |
| Princess ending | 8-Bit Victory Loop | Wolfgang_ | https://opengameart.org/content/8-bit-victory-loop | CC0 |

## Mythic orchestral soundtrack (default)
Also CC0, from OpenGameArt.org (downloaded 2026-12-18). Long pieces were trimmed to 2.5 minutes with a fade so they loop.

| In game | Track | Composer | Source | License |
|---|---|---|---|---|
| Title screen | The Ancient Legend | vitalezzz | https://opengameart.org/content/the-ancient-legend | CC0 |
| Greenwood Meadow | Shades of a Forest (loop) | Tsorthan Grove | https://opengameart.org/content/shades-of-a-forest | CC0 |
| Sunscorch Dunes | Mystical Enigmatic Background Music | CleytonKauffman | https://opengameart.org/content/mystical-enigmatic-background-music | CC0 |
| Moonshade Keep | Castle In The Darkness | Pro Sensory | https://opengameart.org/content/castle-in-the-darkness | CC0 |
| Emberpeak Caldera | The Fire Dragon (loop) | Umplix | https://opengameart.org/content/the-fire-dragon | CC0 |
| Frostfang Peaks | Fantasy: Rising Moon | RandomMind | https://opengameart.org/content/fantasy-rising-moon | CC0 |
| Crystal Caverns | Crystal Cave (song18) | cynicmusic (pixelsphere.org / The Cynic Project) | https://opengameart.org/content/crystal-cave-song18 | CC0 |
| Skyward Isles | Isle of Avalon | The Oracle | https://opengameart.org/content/isle-of-avalon | CC0 |
| Shadow Citadel | Dark Castle - Part I | Umplix | https://opengameart.org/content/dark-castle-part-i | CC0 |
| Mid-boss fights | Swordfight | Kistol | https://opengameart.org/content/swordfight | CC0 |
| End-boss fights | Epic Trial | Eldritch Grim | https://opengameart.org/content/epic-trial | CC0 |
| Princess ending | Medieval: Rejoicing (loop) | RandomMind | https://opengameart.org/content/medieval-rejoicing | CC0 |
| Coral Coast | Eyes of the Ocean | Tsorthan Grove | https://opengameart.org/content/eyes-of-the-ocean | CC0 |
| Witchwood Bog | Eerie Forest | Frenchyboy | https://opengameart.org/content/eerie-forest | CC0 |
| Emerald Jungle | Epic at the Jungle | Indieteur | https://opengameart.org/content/epic-at-the-jungle | CC0 |
| Starfall Void | Cosmic Dust | outer123 | https://opengameart.org/content/cosmic-dust | CC0 |

## Play with a friend
Two-phone play uses [PeerJS](https://peerjs.com) 1.5.4 (MIT License, Copyright (c) 2015 Michelle Bu and Eric Zhang),
included as `lib/peerjs.min.js`. The free PeerJS cloud server is only used to introduce the two phones to each other;
the game itself then runs over a direct, encrypted WebRTC connection between the phones.

## Weather
The local temperature on the title screen comes from [Open-Meteo.com](https://open-meteo.com) (weather data CC BY 4.0).
It is only requested after you tap the weather chip; your location or city is sent to Open-Meteo for that.

Press **N** to cycle the music: Mythic orchestral, Retro chiptune (the tracks above), Classic chip. The classic chip soundtrack and all sound effects and ambience
are generated in the browser by the game's own code.
