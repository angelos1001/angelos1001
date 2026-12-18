# Data safety form — answers

Play Console → Policy and programs → App content → Data safety.

What the app actually does (so the answers below match the code):
- No account, no sign-in, no ads, no analytics, no crash reporting, no in-app purchases.
- Game progress, scores, badges and settings are stored **only on the phone** (WebView localStorage). They are never uploaded.
- The optional weather chip on the title screen: when the player taps it, the app asks for **approximate (coarse) location**, or the player can type a city name. The coordinates or city name are sent over HTTPS to the free Open-Meteo weather service (api.open-meteo.com / geocoding-api.open-meteo.com) to get the current temperature. After that the saved place is used to refresh the temperature on later launches. Three fixed cities (New York, Moscow, Larnaka) are also fetched; that sends no personal data.
- Play with a friend (optional): when a player hosts or joins a two-phone game, both phones contact the free PeerJS matchmaking server (0.peerjs.com) with a random 4-letter code, then connect directly to each other over encrypted WebRTC (with public STUN servers). Only game data (button presses, hero and monster positions, the chosen hero) is exchanged. IP addresses are visible to the matchmaking server and to the other phone, as with any connection; nothing is stored by the developer. No names or identifiers are sent.
- The share button creates a picture of the run and hands it to the Android share sheet; the player chooses where it goes. The app itself sends nothing.

## Section answers

**Does your app collect or share any of the required user data types?** → **Yes**

**Is all of the user data collected by your app encrypted in transit?** → **Yes** (HTTPS only)

**Do you provide a way for users to request that their data is deleted?** → **No** (nothing is stored by you; mention in the policy that clearing app data or uninstalling deletes everything). You may answer this question as your judgement says; the location is not stored by the developer at all.

### Data types
Tick only **Location → Approximate location**. Leave everything else unticked.

For Approximate location:
| Question | Answer |
|---|---|
| Collected | Yes |
| Shared | No (Open-Meteo is a service provider acting for the app, which Play does not count as sharing) |
| Processed ephemerally? | No (be safe: you don't control Open-Meteo's logs) |
| Required or optional? | Optional — users can choose not to use the weather chip |
| Purpose | App functionality |

Note on play with a friend: no extra data type needs ticking. An IP address used only to make a network connection is not "collected" in Play's sense, and the game data sent between the two phones (button presses, positions) is not personal data. The game does not send names, identifiers or chat.

Note: a city name the player types is turned into coordinates by Open-Meteo, so it is covered by the same Approximate location answer.
