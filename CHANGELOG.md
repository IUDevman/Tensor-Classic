# Tensor Classic - Changelog

> Beta 1.7.3 Port of Tensor With Babric

---

## Tensor r1.1.0

**First Open Source Version**  
Released on November 22nd, 2026.

### New Features
1. **New Hack - Spammer** — Set what to spam from a file list (`Tensor Classic/Spammer/`), the delay, and harass the whole server.
2. **New Hack - Epstein ESP** — Complete gimmick hack that redacts players from your view.
3. **New Hack - FriendlyFire** — Prevents you from attacking whitelisted entities. These entities will also not block you from attacking other entities or placing/breaking blocks.
4. **New Hack - SPChat** — Can now use commands in singleplayer if enabled.
5. **New Hack - AutoArmor** — Automatically puts on your best armor (highest health) for maximum protection.
6. **New Hack - CombatLog** — Logs out if health is too low or if the player is attacked.
7. **New Hack - SlimeChunks** — Renders an ESP in the world for chunks that can spawn slimes.
8. **New Hack - Translate** — Translates sent messages with DeepL (requires API key).
9. **New Hack - AntiFireball** — Automatically deflects incoming fireballs.
10. Added buttons to copy/paste/clear text in the string setting panel.
11. Added descriptions for all categories, hacks, and settings (shift hover in ClickGUI or HUDEditor to view).

### Fixes
1. EntityESP will not render ESP for items if the NoItemRender hack is enabled.
2. Made AutoSword/Auto9 not swap for falling sand or gravel.
3. Fixed minor chat bugs.

### Misc
1. Code cleanup, refactoring, and minor misspelling changes.
2. Added ability to set setting colors to rainbow via command.
3. Added backend for custom string rendering, but it is unused.
4. Redid how the client logs debug/warn/error messages, event logging, and added crash reports.

---

## Tensor r1.2.0

Released on December 15th, 2026.

### New Features
1. **New Hack - WorldTime** — Set the desired time for your sky to render as. Can also make it rotate between day/night or stay at night.
2. **New Hack - CustomSky** — Set the sky color for the overworld or nether, and control if celestial objects are rendered.
3. **New Hack - Viewmodel** — Change the positioning and scale of held item rendering, and toggle hand rendering.
4. Added daylight mode to Xray — The sky can be forced to render as day when Xray is enabled.

### Misc
1. Added more options for Suffix.

---

## Tensor r1.3.0

To be released.

### New Features
1. **New Hack - Aimbot** — Select entities to target; the hack automatically points at the best position to shoot, and optionally shoots the bow for you.
2. **New Hack - EncryptedChat** — Select and share your encryption profile, or use the default. Encrypts outgoing messages into the chat and decrypts incoming encrypted messages.
3. **New Hack - AutoTunnel** — Automatically walks, places blocks at your feet, and breaks blocks ahead to make several kinds of tunnels. Can lock your yaw too. Very customizable and good for walking to the world border.
4. **New Hack - NoThrowNine** — Prevents you from dropping tools in the slot 9 position with the drop key.
5. **New Hack - AntiJitter** — Prevents the render jitter when far away from spawn.
6. **New Hack - ChatHelper** — Adds buttons to the chat to copy/paste/paste with a (dot) instead of "." to the chat, and added a chat history (arrow up/down to go through history). All toggleable.
7. **New Hack - DropItems** — Select what blocks and items to drop, and the hack drops them. Useful for dropping signs while AFK mining to the world border.
8. **New Hack - LongHotbar** — Allows you to scroll to slot 9 with your mouse.
9. **New Hack - AutoJump** — Automatically jumps when you are moving at a specified time interval (BunnyHop).
10. **New Hack - Strafe** — Adjusts your movement speed to where you are facing.
11. **New Hack - Reach** — Allows you to reach farther to break or place blocks, and to attack/interact with entities.
12. **New Command - WorldTime** — Tells the current world time, even when in the nether, in chat.
13. **New Hack - SlowFall** — Allows you to fall slowly for a defined period of time.
14. Reworked Translate — Added option to translate outbound messages or incoming ones. Uses DeepL for translations and Lingua for translation detection. Added transliteration so characters that are not supported by MC chat are swapped with their respective Latin characters or phonemics. Can now translate Bulgarian, Indonesian, Greek, Russian, Ukrainian, and Vietnamese.
15. New Flat (2D) Tracers — For Tracers and Search hack, draws tracers in 2D instead of 3D. This has the added benefit of looking cool (no tracer cutting behind you) and allows for view bobbing with tracers.
16. Added save position mode to HephFreecam — This sets the position of your freecam to what it was before toggle.
17. Added option for BreakProgress hack to not render breaking particles.
18. Added option to set the brightness for Fullbright.
19. Reworked Scaffold hack for better performance.

### Fixes
1. Fixed KillAura targeting duplication.
2. Made swapping for AutoSword and AutoNine not trigger if attacking certain entities (paintings, fireballs, etc.).
3. Added checks to the levitate option for Scaffold/Platform, which fixes the rare rebound glitch when pillaring.
4. Pretty much rewrote AutoReconnect to actually work for all types of kicks, added a max tries setting, and integrated CombatLog so it will not try to reconnect if that is triggered.
5. Made the "stop in screens" setting for a variety of hacks only trigger in inventory screens.
6. Made the panels for block or item lists able to handle a more robust arrangement of lists.
7. Fixed a ton of Spammer crashes/bugs.
8. Fixed a bug with CombatLog where the health disconnect would trigger at half the set health.
9. Made the Capes hack automatically render a cape for your player without having to add it to the config.
10. Made BreakProgress only render for the player's breaking.
11. Fixed hostile entity-targeting hacks (KillAura, Tracers, EntityESP, etc) not being able to target the event human mob (2beta2t exclusive).
12. Added death check for Sneak hack.

### Misc
1. Added default values to hack setting descriptions.
2. Added a visual cue when clicking action buttons in the GUI.
3. Code cleanup, minor description changes, and refactoring.
4. Changed the default values of some settings.
5. Increased speed of building the client, added GitHub Actions to upload each commit's built jar to the releases as a pre-release (https://github.com/IUDevman/Tensor-Classic/releases).
6. Added a WIKI.md file to the repository (lists descriptions) and pictures/important links to the README.md.
