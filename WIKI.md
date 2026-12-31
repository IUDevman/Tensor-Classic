# Tensor Classic - Hacks & Commands

> Beta 1.7.3 Port of Tensor With Babric

This document lists all available **hacks** (modules) and **commands** in Tensor Classic, including their descriptions, settings, and setting descriptions.

#### Important Default Binds:
- **GUI Bind**: Right Shift
- **HUDEditor Bind**: Grave
- **Command Prefix**: `-`

---

## Table of Contents

- [Hacks](#hacks)
  - [Combat](#combat)
  - [Movement](#movement)
  - [Player](#player)
  - [Render](#render)
  - [Misc](#misc)
  - [HUD](#hud)
  - [Client](#client)
- [Commands](#commands)

---

## Hacks

### Combat

*Hosts hacks that are related to fighting.*

#### Aimbot

**Description:** Automatically points and shoots arrows at targets.

**Settings:**

- **Auto Fire** *(Boolean)* — Enable to automatically shoot arrows at the target.
- **Target Frustrum** *(Boolean)* — Enable to only target entities in your frustrum view.
- **Players** *(Boolean)* — Enable to target players.
- **Ignore Friends** *(Boolean)* — Enable to not target friends.
- **Animals** *(Enum)* — This defines what animals should be targeted.
  - `All`: All animals are targeted regardless of type.
  - `None`: No animals are to be targeted.
  - `Custom`: Only types of animals defined in the list setting are targeted.
- **Animals List** *(EntityTypeList)* — List of animals to target.
- **Ignore Pets** *(Boolean)* — Enable to not attack tamed mobs of friends/self.
- **Hostiles** *(Enum)* — This defines what hostile mobs should be targeted.
  - `All`: All hostile mobs are targeted regardless of type.
  - `None`: No hostile mobs are to be targeted.
  - `Custom`: Only types of hostile mobs defined in the list setting are targeted.
- **Hostiles List** *(EntityTypeList)* — List of hostile mobs to target.
- **Misc** *(Enum)* — This defines what miscellaneous entities should be targeted.
  - `All`: All miscellaneous entities are targeted regardless of type.
  - `None`: No miscellaneous entities are to be targeted.
  - `Custom`: Only types of miscellaneous entities defined in the list setting are targeted.
- **Misc List** *(EntityTypeList)* — List of miscellaneous entities to target.
- **Check Friendly Fire** *(Boolean)* — FriendlyFire hack integration to make sure you are not targeting whitelisted entities, despite Aimbot settings.
- **Range** *(Double (Blocks))* — How far should the hack search for targets.
- **Tick Delay** *(Integer (Ticks))* — The time between attacking batches of targets.
- **Swap To Bow** *(Boolean)* — Enable to swap to your bow before shooting with AutoFire.
- **Swap Back** *(Boolean)* — Allow the hack to swap your hand back to the previous slot if swapped.
- **Sort By** *(Enum)* — This defines behavior of how targets are prioritized.
  - `Distance`: Attacks the closest entity first.
  - `Health`: Attacks the entity with the least health first.
- **ESP** *(Boolean)* — Enable to draw a box around targeted entities.
- **ESP Mode** *(Enum)* — This is how the render will look.
  - `Outline`: Draws a box around the edges.
  - `Fill`: Draws a shaded box.
  - `Both`: Draws a shaded box with outlined edges.
- **Line Width** *(Integer (None))* — How thick the outline line should be.
- **Fill Alpha** *(Integer (None))* — How transparent the render should be. Lower values = more transparent.
- **ESP Color** *(Color)* — Sets the color of the ESP for target entities.

---

#### AntiFireball

**Description:** Automatically blocks incoming fireballs.

**Settings:**

- **Range** *(Double (Blocks))* — How far should the hack search for fireballs.
- **Rotate** *(Boolean)* — Enable to adjust the players rotation to the direction of the fireball. Managed by the global Rotation hack.
- **Swing** *(Boolean)* — Swings the player's hand when attacking fireballs.

---

#### AntiKnockback

**Description:** Prevents knockback from being attacked and explosions.

*No settings.*

---

#### AutoArmor

**Description:** Automatically sets your armor from the inventory to be the most durable.

**Settings:**

- **Damage % Diff** *(Integer (Percentage))* — The difference in durability required to swap.
- **Tick Delay** *(Integer (Ticks))* — How long the hack should wait between swapping items.

---

#### AutoEat

**Description:** Automatically eats for you to restore health.

**Settings:**

- **Max Health** *(Integer (1/2 Hearts))* — The amount of health to start eating food at.
- **Tick Delay** *(Integer (Ticks))* — The amount of time between eating food. Decreasing this too much causes overeating.
- **Fill From Inventory** *(Boolean)* — Enable to allow the hack to move food from your inventory to the hotbar. Must have an empty slot available.

---

#### AutoGG

**Description:** Automatically sends a funny message whenever you kill a player.

**Settings:**

- **Pause For Spammer** *(Boolean)* — Enable to prevent this hack from sending messages while the spammer is sending.
- **Tick Delay** *(Integer (Ticks))* — The amount of time between sending messages. Too low of a value might get you kicked for spam.
- **Greentext** *(Boolean)* — Enable to add a '>' to the start of hack messages, making them green on most servers.
- **Final Hit Only** *(Boolean)* — Enable to only trigger a message if you were the last to hit a player that died.
- **Message** *(String)* — Message to be sent when AutoGG is triggered.

---

#### AutoSword

**Description:** Sets your current hand to the best sword in your hotbar when attacking. Does not support slot 9.

**Settings:**

- **Swap Back** *(Boolean)* — Enable to swap your hand back to it's previous slot after switching to sword.

---

#### CombatLog

**Description:** Automatically logs out if you take damage or have low health.

**Settings:**

- **Mode** *(Enum)* — This is what triggers the hack to log out.
  - `Player Attack`: Logs out if attacked by a player.
  - `Damage`: Logs out if any damage is taken.
  - `Health`: Logs out if below a defined health.
  - `Health No Food`: Logs out if below a defined health and no food is in the inventory for AutoEat.
- **Min Health** *(Double (1/2 Hearts))* — The maximum health required to log out.
- **Type** *(Enum)* — This is how the player leaves the game.
  - `Disconnect`: Standard disconnect packet. Can sometimes bug relogging.
  - `Kick`: Sends an invalid chat message, causing the server to kick you.

---

#### FastBow

**Description:** Allows you to shoot the bow really fast or with multiple arrows at once.

**Settings:**

- **Arrows Per Click** *(Integer (Arrows))* — Set how many arrows that should be fired per click.

---

#### FriendlyFire

**Description:** Prevents you from attacking designated entities.

**Settings:**

- **Method** *(Enum)* — This defines the way the hack prevents friendly fire.
  - `Raytrace`: Prevents whitelisted entities from being raytraced when attacking.
  - `Packet`: Prevents attack packets with whitelisted entities as the target being sent.
  - `Both`: Recommended. Prevents both attack packets and raytracing. Is better than just raytracing since some hacks send packets and don't raytrace.
- **Packet Hit Only** *(Boolean)* — Enable to only block interact packets if the player is attacking.
- **Players** *(Boolean)* — Enable to block attacks to players.
- **Friends** *(Boolean)* — Enable to block attacks to friends.
- **Ignore Pets** *(Boolean)* — Enable to block attacks to tamed mobs.
- **Animals** *(Enum)* — This defines what animals should be ignored.
  - `All`: All attacks to animals are ignored regardless of type.
  - `None`: No attacks to animals are ignored.
  - `Custom`: Attacks to only types of animals defined in the list setting are ignored.
- **Animals List** *(EntityTypeList)* — List of animals to not attack.
- **Hostiles** *(Enum)* — This defines what hostile mobs should be ignored.
  - `All`: All attacks to hostile mobs are ignored regardless of type.
  - `None`: No attacks to hostile mobs are ignored.
  - `Custom`: Attacks to only types of hostile mobs defined in the list setting are ignored.
- **Hostiles List** *(EntityTypeList)* — List of hostile mobs to not attack
- **Misc** *(Enum)* — This defines what miscellaneous entities should be ignored.
  - `All`: All attacks to miscellaneous entities are ignored regardless of type.
  - `None`: No attacks to miscellaneous entities are ignored.
  - `Custom`: Attacks to only types of miscellaneous entities defined in the list setting are ignored.
- **Misc List** *(EntityTypeList)* — List of miscellaneous entities to not attack

---

#### KillAura

**Description:** Automatically attacks nearby entities.

**Settings:**

- **Players** *(Boolean)* — Enable to attack players.
- **Ignore Friends** *(Boolean)* — Enable to not attack friends.
- **Animals** *(Enum)* — This defines what animals should be attacked.
  - `All`: All animals are targeted regardless of type.
  - `None`: No animals are to be targeted.
  - `Custom`: Only types of animals defined in the list setting are targeted.
- **Animals List** *(EntityTypeList)* — List of animals to attack.
- **Ignore Pets** *(Boolean)* — Enable to not attack tamed mobs of friends/self.
- **Hostiles** *(Enum)* — This defines what hostile mobs should be attacked.
  - `All`: All hostile mobs are targeted regardless of type.
  - `None`: No hostile mobs are to be targeted.
  - `Custom`: Only types of hostile mobs defined in the list setting are targeted.
- **Hostiles List** *(EntityTypeList)* — List of hostile mobs to attack.
- **Misc** *(Enum)* — This defines what miscellaneous entities should be attacked.
  - `All`: All miscellaneous entities are targeted regardless of type.
  - `None`: No miscellaneous entities are to be targeted.
  - `Custom`: Only types of miscellaneous entities defined in the list setting are targeted.
- **Misc List** *(EntityTypeList)* — List of miscellaneous entities to attack.
- **Behind Walls** *(Boolean)* — Prevents attacking entities behind walls, which does not work on NoCheat servers.
- **Check Friendly Fire** *(Boolean)* — FriendlyFire hack integration to make sure you are not targeting whitelisted entities, despite KillAura settings.
- **Freecam** *(Enum)* — This is how the hack defines Freecam logic and player coords.
  - `Player`: Sets player coordinates independent of camera position.
  - `Camera`: Sets coordinates to the player position even if in Freecam.
  - `Stop`: Hack pauses if in Freecam.
- **Range** *(Double (Blocks))* — How far should the hack search for targets.
- **Tick Delay** *(Integer (Ticks))* — The time between attacking batches of targets.
- **Rotate** *(Boolean)* — Enable to adjust the players rotation to where you are attacking. Managed by the global Rotation hack.
- **Swing** *(Boolean)* — Swings the player's hand when attacking entities.
- **Sort By** *(Enum)* — This defines behavior of how targets are prioritized.
  - `Distance`: Attacks the closest entity first.
  - `Health`: Attacks the entity with the least health first.
  - `Multi`: Attacks all available targets.
- **ESP** *(Boolean)* — Enable to draw a box around targeted entities.
- **ESP Mode** *(Enum)* — This is how the render will look.
  - `Outline`: Draws a box around the edges.
  - `Fill`: Draws a shaded box.
  - `Both`: Draws a shaded box with outlined edges.
- **Line Width** *(Integer (None))* — How thick the outline line should be.
- **Fill Alpha** *(Integer (None))* — How transparent the render should be. Lower values = more transparent.
- **ESP Color** *(Color)* — Sets the color of the ESP for attacked entities.

---

#### LogoutSpots

**Description:** Displays a render where nearby players log out.

**Settings:**

- **Clear Logged Players** *(GeneralButton)* — Clear rendered logout spots.
- **Title** *(Boolean)* — Enable to render the players name in the logout spot tag.
- **Show Coords** *(Boolean)* — Shows the coordinates of the logged player.
- **Show Distance** *(Boolean)* — Shows the distance you are to the logout spot.
- **Time** *(Boolean)* — Shows how long the player has been logged out (max 100 seconds).
- **Tag Scale** *(Double (None))* — How big the tag should be.
- **Tag Distance Multiplier** *(Integer (None))* — How big should the tag be from a distance. Larger multiplier = bigger tag far away.
- **Tag Background** *(Boolean)* — Enable to draw a flat background behind the logout spot tag.
- **Text Color** *(ColorNoAlpha)* — Sets the color of the tag text.
- **Background Color** *(Color)* — Sets the color of the tag background if enabled.
- **Render Type** *(Enum)* — This is how the render will look.
  - `Outline`: Draws a box around the edges.
  - `Fill`: Draws a shaded box.
  - `Both`: Draws a shaded box with outlined edges.
  - `None`: No Box rendered.
- **Box Line Width** *(Integer (None))* — How thick the outline line should be.
- **Box Fill Alpha** *(Integer (None))* — How transparent the render should be. Lower values = more transparent.
- **Box Color** *(Color)* — Sets the color of the logout spot render.

---

#### VisualRange

**Description:** Sends a chat message when players enter your visual (render distance) range.

**Settings:**

- **Anti Spam** *(Boolean)* — Enable to ensure that your chat isn't flooded if too many players enter your render distance at once.
- **Anti Spam Ticks** *(Integer (Ticks))* — The amount of time between adding notifications to the chat. Ones in between are skipped.
- **Player Color** *(Enum)* — This is what the player name color will be in the message.
- **Friend Color** *(Enum)* — This is what the friend name color will be in the message.

---

#### Reach

**Description:** Extends the distance you can attack entities and place blocks.

**Settings:**

- **Distance** *(Double (Blocks))* — This is how far you can reach.

---

### Movement

*Hosts hacks that modify how the player moves.*

#### AutoJump

**Description:** Automatically jumps for you while moving.

**Settings:**

- **Tick Delay** *(Integer (Ticks))* — The amount of time between jumps.
- **Sneak** *(Boolean)* — Enable to jump while sneaking.
- **Fluids** *(Boolean)* — Enable to jump while in water/lava.

---

#### AutoWalk

**Description:** Moves the player forward without input.

**Settings:**

- **Toggle On Death** *(Boolean)* — Disables the hack on death.
- **Pause for AutoTunnel** *(Boolean)* — Enable to stop this hack from walking when AutoTunnel is enabled.

---

#### BlatantFly

**Description:** Allows the player to fly. Not for servers with anticheat.

**Settings:**

- **Speed** *(Integer (Blocks Per Second))* — How fast you should fly.

---

#### InventoryMove

**Description:** Allows you to move when in GUI screens such as the inventory.

**Settings:**

- **Jump** *(Boolean)* — Enable to be able to jump in screens when the spacebar is pressed.
- **Sneak** *(Boolean)* — Enable to be able to sneak in screens when left shift is pressed.
- **Bypass for Tensor** *(Boolean)* — Allows for jumping and sneaking in Tensor gui screens despite other settings.

---

#### Jesus

**Description:** Allows you to walk on fluids such as water.

**Settings:**

- **Check Distance** *(Boolean)* — Enable to toggle hack only when near water. This prevents other mobs from being Jesus amd sqids not moving.
- **Denomination** *(Enum)* — Pick your poison...

---

#### SafeWalk

**Description:** Keeps you from falling off ledges.

**Settings:**

- **Fluids** *(Boolean)* — Enable to prevent the player from falling off ledges into water/lava.

---

#### SignWalker

**Description:** Allows for you to climb up and stand on signs.

**Settings:**

- **Check Offset** *(Integer (Blocks))* — Distance to modify sign bounding box. Allows you to walk through signs at your head or jump up pillars of them.
- **Sneak Down** *(Boolean)* — Enable to allow the player to fall through signs only when sneaking.

---

#### SlowFall

**Description:** Slows the rate in which the player falls. Probably will get you kicked lol.

**Settings:**

- **Multiplier** *(Double (None))* — The amount of slowdown you should experience when falling. Lower = slower.
- **Ground Time** *(Integer (Ticks))* — This is the amount of ticks that the hack will wait after jumping before activating slow fall.
- **Max Air Time** *(Integer (Ticks))* — How long slow fall should be applied (20 ticks = 1 second).

---

#### Sneak

**Description:** Causes the player to sneak server-sided.

**Settings:**

- **Limit Speed** *(Boolean)* — Disable to allow for normal walking speed. Does not work on servers with NoCheat.
- **Limit Multiplier** *(Double (None))* — The amount of slowdown you should experience. Lower = slower. Too high of values may cause rubberbanding on NoCheat servers.

---

#### Step

**Description:** Automatically steps up blocks.

**Settings:**

- **Height** *(Double (Blocks))* — How high up should you step. Vanilla = 1.0, block + slab = 1.2, any higher triggers NoCheat.

---

#### Strafe

**Description:** Adjusts your player speed to where you are pointing.

**Settings:**

- **Sneak** *(Boolean)* — Enable to strafe while sneaking.
- **Fluids** *(Boolean)* — Enable to strafe while in water/lava.

---

#### Timer

**Description:** Speeds up the client tick rate.

**Settings:**

- **Ticks Per Sec.** *(Integer (Ticks Per Second))* — How fast should the tick rate be. Vanilla is 20 ticks per second.

---

#### Velocity

**Description:** Prevents you from being pushed by a variety of sources.

**Settings:**

- **Mode** *(Enum)* — This defines how velocity types should be cancelled.
  - `All`: Cancels all types of velocity to the player.
  - `Custom`: Cancels only the defined types of velocity in the boolean settings.
- **Block** *(Boolean)* — Enable to prevent pushing from blocks.
- **Entity** *(Boolean)* — Enable to prevent pushing from other entities.
- **Fluid** *(Boolean)* — Enable to prevent being pushed by water.
- **Soul Sand** *(Boolean)* — Enable to prevent slowdown when walking on soul sand.

---

#### YawLock

**Description:** Sets your rotation to a defined position. Useful in combination with AutoWalk.

**Settings:**

- **Mode** *(Enum)* — This sets the direction your rotation will be locked to.
  - `Input`: The angle defined in Input Value.
  - `Facing`: The angle you are currently looking.
  - `Cardinal 45`: The closest 45 degree angle.
  - `Cardinal 90`: The closest 90 degree angle.
- **Input Value** *(Integer (Degrees))* — The defined degree value to lock your rotation at.
- **Freecam** *(Boolean)* — Enable to apply yaw lock when in freecam.
- **Pause for AutoTunnel** *(Boolean)* — Enable to stop this hack from adjusting yaw when AutoTunnel is enabled.

---

### Player

*Hosts hacks that relate to the player's interaction and inventory.*

#### AutoNine

**Description:** Automatically moves best items and sets your hand to slot 9 in your inventory when mining or attacking. Basically AutoSword and AutoTool combined but with infinite items.

**Settings:**

- **Warning Message** *(Boolean)* — Enable to send a warning message if incompatible hacks are enabled.
- **Double Check** *(Boolean)* — Enable to allow for the hack to check if you have the best tool at all times while you are breaking.
- **Swap Hand Back** *(Boolean)* — Enable to swap your hand back to it's previous slot after switching to slot 9.
- **Swap Items To 9** *(Boolean)* — Enable to allow the hack to move the best items from your inventory to slot 9 while breaking.

---

#### AutoTool

**Description:** Sets your current hand to the best tool when mining.

**Settings:**

- **Swap Back** *(Boolean)* — Enable to swap your hand back to it's previous slot after switching to tool.

---

#### AutoTunnel

**Description:** Automatically mines a tunnel in front of you.

**Settings:**

- **Disable on Disconnect** *(Boolean)* — Enable to disable this hack if you disconnect from the server. Also effects world change.
- **Walk** *(Boolean)* — Enable to automatically walk forward while building tunnel.
- **Safe Walk** *(Boolean)* — Prevents the player from falling off of ledges. Is useful if you run out of blocks.
- **Hover Portals** *(Boolean)* — Enable to hover over portals that are below your feet while tunneling. Fixes a very edge-case.
- **Place Blocks** *(Boolean)* — Enable to place blocks down at your feet.
- **Lock Yaw** *(Boolean)* — Enable to lock your yaw rotation to a defined position.
- **Yaw Mode** *(Enum)* — This sets the direction your rotation will be locked to.
  - `Input`: The angle defined in Input Value.
  - `Cardinal 45`: The closest 45 degree angle.
  - `Cardinal 90`: The closest 90 degree angle.
- **Input Value** *(Integer (Degrees))* — The defined degree value to lock your rotation at.
- **Height** *(Integer (Blocks))* — How tall of an tunnel the hack should mine.
- **Depth** *(Integer (Blocks))* — How deep of an area the hack should find to mine.
- **Width** *(Enum)* — This is how wide the tunnel should be.
  - `Single`: Only mines a tunnel a single block wide.
  - `Triple`: Mines a tunnel 3 blocks wide.
- **Compare Previous** *(Boolean)* — Keep this enabled to prevent double hits. Basically this causes already mined blocks to be ignored for a bit.
- **Previous Clearing Mode** *(Enum)* — This handles how queued break requests are removed. I would not suggest changing this.
  - `Lazy`: Removes attacked blocks after a tick.
  - `Advanced`: Removes attacked blocks after a tick but confirms they are broken.
- **Tick Delay** *(Integer (Ticks))* — How much time between breaking batches of targeted blocks.
- **Vanilla Multiplier** *(Double (None))* — Multiplier to increase speed of mining blocks. Lower values are faster.
- **Blocks Per Tick** *(Enum)* — Defines the number of blocks to break per tick.
  - `Single`: Recommended in NoCheat servers with blocks that take time to break. Only breaks one at a time.
  - `All`: Breaks all targeted blocks at once. Really only useful for instantly broken blocks like flowers and crops.
  - `Custom`: Breaks the number of blocks at once as defined in the Custom BPT setting.
- **Custom BPT** *(Integer (Blocks Per Tick))* — Defined value for how many blocks to break/place at a time.
- **Rotate** *(Boolean)* — Enable to adjust the players rotation to where you are placing. Managed by the global Rotation hack.
- **Swing** *(Boolean)* — Swings the player's arm every time a block is hit.
- **Swap** *(Boolean)* — Enables the hack to swap your held item to the best to mine targeted blocks.
- **Place Swap To** *(Enum)* — This defines how the hack should swap to blocks. The hack will never swap to a block type defined in the Ignore Item List.
  - `First`: Hack swaps to the first available block in the inventory (0 -> 8 slots).
  - `Defined`: Hack swaps to the slot defined in the setting below.
  - `Filter`: Hack swaps to slots containing blocks defined in the Filter Item List.
- **Defined Slot** *(Integer (Slot))* — What defined slot should the hack find blocks to place.
- **Filter Item List** *(BlockList)* — Set types of blocks to place.
- **Ignore Item List** *(BlockList)* — Set types of blocks to NOT place.
- **Swap Back** *(Boolean)* — Allow the hack to swap your hand back to the previous slot if swapped.
- **ESP** *(Boolean)* — Renders boxes around targeted blocks.
- **ESP Mode** *(Enum)* — This is how the render will look.
  - `Outline`: Draws a box around the edges.
  - `Fill`: Draws a shaded box.
  - `Both`: Draws a shaded box with outlined edges.
- **Merge Faces** *(Boolean)* — Merges the faces of nearby targeted block ESP into one.
- **Line Width** *(Integer (None))* — How thick the outline line should be.
- **Fill Alpha** *(Integer (None))* — How transparent the render should be. Lower values = more transparent.
- **Break Color** *(Color)* — Sets the color of the render for targeted blocks to break.
- **Place Color** *(Color)* — Sets the color of the render for targeted areas to place.

---


#### DropItems

**Description:** Automatically drop defined junk items.

**Settings:**

- **Stop In Inv Screens** *(Boolean)* — Enable to prevent the hack from dropping in inventory screens.
- **Mode** *(Enum)* — This defines what slots the hack should check for droppable items.
  - `All`: Hack checks all slots (0-35).
  - `Hotbar`: Hack checks only slots in the hotbar (0-8).
  - `Inventory`: Hack checks only slots in the inventory (9-35).
  - `Custom`: Hack checks from a defined start slot to a defined end slot.
- **Custom Start** *(Integer (Slot))* — This is the slot to start checking drops in Custom Mode.
- **Custom End** *(Integer (Slot))* — This is the slot to stop checking drops in Custom Mode.
- **Drop BlockIDs List** *(BlockList)* — Set blocks to drop out of the inventory.
- **Drop ItemIDs List** *(ItemList)* — Set items to drop out of the inventory.
- **Tick Delay** *(Integer (Ticks))* — The amount of time between dropping items.

---

#### HephFreecam

**Description:** Leave your body and freely move around the map. From Hephaestus by qe7.

**Settings:**

- **Copy Player Model** *(Boolean)* — Spawns a fake player copy of you when the hack is enabled.
- **Update Inventory** *(Boolean)* — Allows for your inventory to be modified when in freecam.
- **Highlight** *(Enum)* — This is the logic uses to block the selection box.
  - `Normal`: No blocking.
  - `None`: Selection box will never show.
  - `Above Ground`: Selection box will show for surface blocks.
- **Break Progress** *(Boolean)* — Render vanilla break progress when in freecam.
- **Speed** *(Integer (Blocks Per Second))* — How fast you should move in Freecam.

---

#### HotbarRefill

**Description:** Automatically replaces items in your hotbar when they run out.

**Settings:**

- **Stop In Screens** *(Boolean)* — Enable to prevent the hack from trying to swap in screens such as the inventory.
- **Refresh Time** *(Integer (Ticks))* — How much time between refilling hotbar slots.

---


#### LiquidInteract

**Description:** Allows for you to place blocks on fluids.

*No settings.*

---

#### NoBreakDelay

**Description:** Negates the 5-tick block delay after breaking a block.

*No settings.*

---

#### NoFall

**Description:** Prevents the player from taking fall damage.

*No settings.*

---

#### NoThrowNine

**Description:** Prevents you from throwing items out of your slot 9.

*No settings.*

---

#### Nuker

**Description:** Automatically breaks nearby blocks. Blocks broken can be customized.

**Settings:**

- **Mode** *(Enum)* — This is how the hack break blocks.
  - `Vanilla`: Emulates vanilla block breaking by sending stages of break packets over the time it would take to break the block manually. Works really good on NoCheat servers.
  - `Instant`: Only sends one break packet. Only recommended for exploits and blocks that can be instantly broken (like flowers).
- **Target** *(Enum)* — Defines what blocks to target.
  - `All`: Targets any breakable blocks within distance.
  - `Click`: Targets one block type defined by left clicking a block.
  - `Instant`: Targets only blocks that can be instantly broken.
  - `Custom`: Targets block types defined in the Custom Targets list setting.
- **Disable Resets Target** *(Boolean)* — Find a new target when you disable the hack versus continuing where you left off.
- **Custom Targets** *(BlockList)* — Set types of blocks to break.
- **Compare Previous** *(Boolean)* — Keep this enabled to prevent double hits. Basically this causes already mined blocks to be ignored for a bit.
- **Previous Clearing Mode** *(Enum)* — This handles how queued break requests are removed. I would not suggest changing this.
  - `Lazy`: Removes attacked blocks after a tick.
  - `Advanced`: Removes attacked blocks after a tick but confirms they are broken.
- **Break Blocks Below** *(Boolean)* — Enable to target blocks below the player's feet.
- **Freecam** *(Enum)* — This is how the hack defines Freecam logic player coords.
  - `Player`: Sets player coordinates independent of camera position.
  - `Camera`: Sets coordinates to the player position even if in Freecam.
  - `Stop`: Hack pauses if in Freecam.
- **Range** *(Double (Blocks))* — How far the hack should find blocks to break.
- **Tick Delay** *(Integer (Ticks))* — How much time between breaking batches of targeted blocks.
- **Vanilla Multiplier** *(Double (None))* — Multiplier to increase speed of mining blocks. Lower values are faster.
- **Blocks Per Tick** *(Enum)* — Defines the number of blocks to break per tick.
  - `Single`: Recommended in NoCheat servers with blocks that take time to break. Only breaks one at a time.
  - `All`: Breaks all targeted blocks at once. Really only useful for instantly broken blocks like flowers and crops.
  - `Custom`: Breaks the number of blocks at once as defined in the Custom BPT setting.
- **Custom BPT** *(Integer (Blocks Per Tick))* — Defined value for how many blocks to break at a time.
- **Rotate** *(Boolean)* — Enable to adjust the players rotation to where you are placing. Managed by the global Rotation hack.
- **Swing** *(Boolean)* — Swings the player's arm every time a block is hit.
- **Swap** *(Boolean)* — Enables the hack to swap your held item to the best to mine targeted blocks.
- **Swap Back** *(Boolean)* — Allow the hack to swap your hand back to the previous slot if swapped.
- **ESP** *(Boolean)* — Renders boxes around targeted blocks.
- **ESP Mode** *(Enum)* — This is how the render will look.
  - `Outline`: Draws a box around the edges.
  - `Fill`: Draws a shaded box.
  - `Both`: Draws a shaded box with outlined edges.
- **Merge Faces** *(Boolean)* — Merges the faces of nearby targeted block ESP into one.
- **Line Width** *(Integer (None))* — How thick the outline line should be.
- **Fill Alpha** *(Integer (None))* — How transparent the render should be. Lower values = more transparent.
- **ESP Color** *(Color)* — Sets the color of the render for targeted blocks.

---

#### Platform

**Description:** Like scaffold, but places a BIG platform underneath your feet.

**Settings:**

- **Mode** *(Enum)* — This is how the hack will place blocks.
  - `Instant`: Places blocks as they are detected with no delay.
  - `Delay`: Places a round of blocks after the defined Tick Delay.
- **Tick Delay** *(Integer (Ticks))* — How much time between placing batches of blocks.
- **Blocks Per Tick** *(Enum)* — This defines how many blocks will be placed at once.
  - `Single`: Places only one block per tick. Slow.
  - `All`: Places all possible blocks at once.
  - `Custom`: Places up to a defined amount (in Custom BPT setting) of blocks per tick.
- **Custom BPT** *(Integer (Blocks Per Tick))* — Defined value for how many blocks to place at once.
- **Range** *(Double (Blocks))* — The distance for the hack to search for areas to place blocks.
- **Depth** *(Integer (Blocks))* — How thick the platform should be.
- **Levitate** *(Boolean)* — Allows the player to float upwards when jumping to make placing blocks easier.
- **Safe Walk** *(Boolean)* — Prevents the player from falling off ledges. Useful for if you run out of blocks.
- **Freecam** *(Enum)* — This is how the hack defines Freecam logic and player coords.
  - `Player`: Sets player coordinates independent of camera position.
  - `Camera`: Sets coordinates to the player position even if in Freecam.
  - `Stop`: Hack pauses if in Freecam.
- **Air Only** *(Boolean)* — Enable to only place blocks in free air and not replaceable/fluids.
- **Rotate** *(Boolean)* — Enable to adjust the players rotation to where you are placing. Managed by the global Rotation hack.
- **Swing** *(Boolean)* — Swings the players arm when placing blocks.
- **Swap To** *(Enum)* — This defines how the hack should swap to blocks. The hack will never swap to a block type defined in the Ignore Item List.
  - `None`: Hack does not swap hand at all.
  - `First`: Hack swaps to the first available block in the inventory (0 -> 8 slots).
  - `Defined`: Hack swaps to the slot defined in the setting below.
  - `Filter`: Hack swaps to slots containing blocks defined in the Filter Item List.
- **Defined Slot** *(Integer (Slot))* — What defined slot should the hack find blocks to place.
- **Filter Item List** *(BlockList)* — Set types of blocks to place.
- **Ignore Item List** *(BlockList)* — Set types of blocks to NOT place.
- **Swap Back** *(Boolean)* — Swaps the player's hand back after swapping to a block.
- **ESP** *(Boolean)* — Render a box around wherever the hack is placing blocks.
- **ESP Mode** *(Enum)* — This is how the render will look.
  - `Outline`: Draws a box around the edges.
  - `Fill`: Draws a shaded box.
  - `Both`: Draws a shaded box with outlined edges.
- **Merge Faces** *(Boolean)* — Enable to merge nearby block ESPs into one big render.
- **Line Width** *(Integer (None))* — How thick the outline line should be.
- **Fill Alpha** *(Integer (None))* — How transparent the render should be. Lower values = more transparent.
- **ESP Color** *(Color)* — Sets the color of the render for place positions.

---

#### PortalInventory

**Description:** Allows you to open your inventory in portals.

*No settings.*

---

#### RoseFastPlace

**Description:** Allows you to place blocks fast. From Rose by FreeCliff.

*No settings.*

---

#### Scaffold

**Description:** Places blocks under the players feet.

**Settings:**

- **Levitate** *(Boolean)* — Allows the player to float up when pressing jump. Makes placing blocks easier.
- **Safe Walk** *(Boolean)* — Prevents the player from falling off of ledges. Is useful if you run out of blocks.
- **Freecam** *(Enum)* — This is how the hack defines Freecam logic and player coords.
  - `Player`: Sets player coordinates independent of camera position.
  - `Camera`: Sets coordinates to the player position even if in Freecam.
  - `Stop`: Hack pauses if in Freecam.
- **Blocks Per Tick** *(Integer (Blocks))* — How many blocks to place each tick.
- **Air Only** *(Boolean)* — Enable to only place blocks where air is (ignore replaceable and fluids).
- **Rotate** *(Boolean)* — Enable to adjust the players rotation to where you are placing. Managed by the global Rotation hack.
- **Swing** *(Boolean)* — Swings the player's arm whenever a block is placed.
- **Swap To** *(Enum)* — This defines how the hack should swap to blocks. The hack will never swap to a block type defined in the Ignore Item List.
  - `None`: Hack does not swap hand at all.
  - `First`: Hack swaps to the first available block in the inventory (0 -> 8 slots).
  - `Defined`: Hack swaps to the slot defined in the setting below.
  - `Filter`: Hack swaps to slots containing blocks defined in the Filter Item List.
- **Defined Slot** *(Integer (Slot))* — Slot that is defined to where the hack can find blocks to place.
- **Filter Item List** *(BlockList)* — Set types of blocks to place.
- **Ignore Item List** *(BlockList)* — Set types of blocks to NOT place.
- **Swap Back** *(Boolean)* — Enable to swap the current slot back to the previous if swapped to another slot.
- **ESP** *(Boolean)* — Enable to draw a box around where the hack is placing.
- **ESP Mode** *(Enum)* — This is how the render will look.
  - `Outline`: Draws a box around the edges.
  - `Fill`: Draws a shaded box.
  - `Both`: Draws a shaded box with outlined edges.
- **Merge Faces** *(Boolean)* — Enable to merge nearby block ESPs into one big render.
- **Line Width** *(Integer (None))* — How thick the outline line should be.
- **Fill Alpha** *(Integer (None))* — How transparent the render should be. Lower values = more transparent.
- **ESP Color** *(Color)* — Sets the color of the render for place positions.

---

#### TimerMine

**Description:** Speeds up the client tick rate, but only when you are mining.

**Settings:**

- **Ticks Per Sec.** *(Integer (Ticks Per Second))* — How fast should the tick rate be. Vanilla is 20 ticks per second.
- **Shutoff Ticks** *(Integer (Ticks))* — Hardcoded time until going back to normal TPS after triggering.

---

#### XCarry

**Description:** Carry items in your crafting inventory.

*No settings.*

---

### Render

*Hosts hacks that add renders to the world.*

#### AntiJitter

**Description:** Prevents rendering jitter when far from spawn.

*No settings.*

---

#### BlockHighlight

**Description:** Custom render for blocks highlighted by your cursor.

**Settings:**

- **Render** *(Enum)* — This is how the render will look.
  - `Outline`: Draws a box around the edges.
  - `Fill`: Draws a shaded box.
  - `Both`: Draws a shaded box with outlined edges.
- **Line Width** *(Integer (None))* — How thick the outline line should be.
- **Fill Alpha** *(Integer (None))* — How transparent the render should be. Lower values = more transparent.
- **Color** *(Color)* — Sets the color of the render.

---

#### BreadCrumbs

**Description:** Draws a line behind you.

**Settings:**

- **Clear Logged Positions** *(GeneralButton)* — Clear rendered bread crumbs.
- **Max Positions** *(Integer (Vectors))* — How many points should be saved before removing old ones.
- **Line Width** *(Integer (None))* — How thick the breadcrumb line should be.
- **Color** *(Color)* — Sets the color of render.

---

#### BreakProgress

**Description:** Renders custom box depicting your break progress.

**Settings:**

- **Particles** *(Boolean)* — Enable to render the particles that are made when you are breaking a block.
- **Render** *(Enum)* — This is how the render will look.
  - `Outline`: Draws a box around the edges.
  - `Fill`: Draws a shaded box.
  - `Both`: Draws a shaded box with outlined edges.
- **Line Width** *(Integer (None))* — How thick the outline line should be.
- **Fill Alpha** *(Integer (None))* — How transparent the render should be. Lower values = more transparent.
- **Percentage Color** *(Boolean)* — Enable to have the color of the render be tied to your break progress.
- **Color** *(Color)* — Sets the color of the render if Percentage Color is disabled.

---

#### CameraClip

**Description:** Customize the third person camera behavior.

**Settings:**

- **Clip Through Walls** *(Boolean)* — Allow the camera to render behind walls.
- **Custom Distance** *(Boolean)* — Enable to be able to det the camera distance in the following setting.
- **Distance Length** *(Double (Blocks))* — How far away the custom camera distance should be.
- **Scroll Distance** *(Boolean)* — Allows you to adjust the distance length by scrolling your mouse wheel. Must have Custom Distance enabled.
- **Scroll Sensitivity** *(Double (None))* — How fast should scrolling change the distance. Higher value = faster.

---

#### Chams

**Description:** Renders entities through blocks.

**Settings:**

- **Players** *(Boolean)* — Enable to render chams for players.
- **Friends** *(Boolean)* — Enable to render chams for friends.
- **Animals** *(Boolean)* — Enable to render chams for animals. Modify what types in the list below.
- **Animals List** *(EntityTypeList)* — List of animals to render chams for.
- **Hostiles** *(Boolean)* — Enable to render chams for hostile mobs. Modify what types in the list below.
- **Hostiles List** *(EntityTypeList)* — List of hostile mobs to render chams for.
- **Items** *(Boolean)* — Enable to render chams for items.
- **Misc** *(Boolean)* — Enable to render chams for miscellaneous entities. Modify what types in the list below.
- **Misc List** *(EntityTypeList)* — List of miscellaneous entities to render chams for.
- **Frustrum Check** *(Boolean)* — Speed boost. Only renders chams for seen entities.

---

#### CustomClouds

**Description:** Modifies cloud rendering and color.

**Settings:**

- **Render Clouds** *(Boolean)* — Disable to not render clouds.
- **Custom Color** *(Boolean)* — Enable to render clouds in a defined color.
- **Color** *(ColorNoAlpha)* — Sets the custom color of clouds.

---

#### CustomFog

**Description:** Modifies fog rendering and color.

**Settings:**

- **Render Sky Fog** *(Boolean)* — Disable to not render terrain fog.
- **Render Fluid Fog** *(Boolean)* — Disable to not render the 'fog' when in fluids.
- **Custom Color (Ugly)** *(Boolean)* — Enable to render fog in a custom shitty color.
- **Color** *(ColorNoAlpha)* — Sets the custom color of fog.

---

#### CustomSky

**Description:** Allows you to customize the sky color and renders.

**Settings:**

- **Render Sun** *(Boolean)* — Enable to render the sun.
- **Render Moon** *(Boolean)* — Enable to render the moon.
- **Render Stars** *(Boolean)* — Enable to render stars.
- **Overworld Color** *(ColorNoAlpha)* — The color for the sky to be rendered as in the overworld.
- **Nether Color** *(ColorNoAlpha)* — The color for the sky to be rendered as in the nether.

---

#### EntityESP

**Description:** Outlines selected entity bounding boxes.

**Settings:**

- **Players** *(Boolean)* — Enable to draw ESP for players.
- **Friends** *(Boolean)* — Enable to draw ESP for friends.
- **Animals** *(Boolean)* — Enable to draw ESP for animals. Modify what types in the list below.
- **Animals List** *(EntityTypeList)* — List of animals to render ESP for.
- **Hostiles** *(Boolean)* — Enable to draw ESP for hostile mobs. Modify what types in the list below.
- **Hostiles List** *(EntityTypeList)* — List of hostile mobs to render ESP for.
- **Items** *(Boolean)* — Enable to draw ESP for items.
- **Misc** *(Boolean)* — Enable to draw ESP for miscellaneous entities. Modify what types in the list below.
- **Misc List** *(EntityTypeList)* — List of miscellaneous entities to render ESP for.
- **Player Color** *(Color)* — Sets the color of renders for players.
- **Friend Color** *(Color)* — Sets the color of renders for friends.
- **Animal Color** *(Color)* — Sets the color of renders for animals.
- **Hostile Color** *(Color)* — Sets the color of renders for hostile mobs.
- **Item Color** *(Color)* — Sets the color of renders for items.
- **Misc Color** *(Color)* — Sets the color of renders for miscellaneous entities.
- **Frustrum Renders** *(Boolean)* — Speed boost. Only render ESP for entities in the player's vision.
- **Render** *(Enum)* — This is how the render will look.
  - `Outline`: Draws a box around the edges.
  - `Fill`: Draws a shaded box.
  - `Both`: Draws a shaded box with outlined edges.
- **Line Width** *(Integer (None))* — How thick the outline line should be.
- **Fill Alpha** *(Integer (None))* — How transparent the render should be. Lower values = more transparent.

---

#### EpsteinESP

**Description:** Joke hack that redacts players from your screen like the Epstein files.

**Settings:**

- **Friends** *(Boolean)* — Enable to redact friends from the Epstein Files.
- **Color** *(ColorNoAlpha)* — Sets the color to redact players with.
- **Friend Color** *(ColorNoAlpha)* — Sets the color to redact friends with.

---

#### FOV

**Description:** Adjusts the client field of view (FOV)

**Settings:**

- **Value** *(Integer (Degrees))* — What your field of view should be. Higher values means you see more around you.

---

#### Fullbright

**Description:** Makes the world bright.

**Settings:**

- **Min Brightness** *(Double (None))* — This sets the minimum brightness for the world.
- **Uganda Mode** *(Boolean)* — Turn your world from Sweden to Africa.

---

#### MiddleClickZoom

**Description:** Zooms your view like Optifine when middle click is engaged.

**Settings:**

- **Smooth Camera** *(Boolean)* — Enable to make camera movements smoother. Honestly I can't tell a difference.
- **Multiplier** *(Double (None))* — How much the camera should zoom in. Lower values = more zoom.
- **Scroll Zoom** *(Boolean)* — Allow for the scroll wheel to adjust the Multiplier setting.
- **Scroll Sensitivity** *(Double (None))* — How much scrolling should change the Multiplier.

---

#### Nametags

**Description:** Displays custom nametags for players displaying useful information.

**Settings:**

- **Friends** *(Boolean)* — Enable to draw nametags for friends.
- **Darken Sneak** *(Boolean)* — Darkens the text color when the tagged player is sneaking.
- **Show Health** *(Boolean)* — Enable to show the health of the tagged player. Note: This does not work on multiplayer!
- **Show Distance** *(Boolean)* — Shows how far away the tagged player is from you.
- **Show Items** *(Boolean)* — Draws the armor and current item of the tagged player.
- **Durability** *(Enum)* — This is how the armor's durability will be displayed.
  - `None`: Durability is hidden.
  - `Vanilla`: Renders the vanilla durability bar.
  - `Percentage`: Renders durability as % remaining.
- **Background** *(Boolean)* — Enable to draw a flat background behind the nametag.
- **Distance Multiplier** *(Integer (None))* — How big the tag should be from a distance. Higher value = larger tag far away.
- **Text Color** *(Color)* — Sets the color of the nametag text.
- **Friend Color** *(Color)* — Sets the color of nametag text if a friend.
- **Background Color** *(Color)* — Sets the color of the tag background if enabled.

---

#### NewChunks

**Description:** Renders a box around chunks that are newly generated.

**Settings:**

- **Clear Logged Chunks** *(GeneralButton)* — Clear rendered new chunks.
- **Render at Y** *(Integer (Y Level))* — How far up should the render be.
- **Y Thickness** *(Double (Blocks))* — How thick should the render be.
- **Check Render Distance** *(Boolean)* — Enable to only render new chunks within a defined distance from the player. Modify this distance in the setting below.
- **Render Distance** *(Integer (Blocks))* — Maximum distance to render new chunks.
- **Delete Far Away** *(Boolean)* — Deletes new chunks that are far away from the player. Modified by the Delete Distance setting.
- **Delete Distance** *(Integer (Blocks))* — The distance new chunks have to be to be deleted.
- **Delete On Disable** *(Boolean)* — Clear saved new chunks when the hack is disabled.
- **Frustrum Renders** *(Boolean)* — Performance boost. Only renders new chunks if they are visible on the screen.
- **Render Mode** *(Enum)* — This is how the render will look.
  - `Outline`: Draws a box around the edges.
  - `Fill`: Draws a shaded box.
  - `Both`: Draws a shaded box with outlined edges.
- **Line Width** *(Integer (None))* — How thick the outline line should be.
- **Fill Alpha** *(Integer (None))* — How transparent the render should be. Lower values = more transparent.
- **Color** *(Color)* — Sets the color of the render.

---

#### NoHurtCam

**Description:** Prevents the camera shake when taking damage.

*No settings.*

---

#### NoItemRender

**Description:** Prevents items from rendering their models or in the ESP

*No settings.*

---

#### NoOverlay

**Description:** Prevents the rendering of certain annoying overlays.

**Settings:**

- **Mode** *(Enum)* — This defines how overlay types should be cancelled.
  - `All`: Cancels all overlays.
  - `Custom`: Cancels only the defined types of overlays in the boolean settings.
- **Blocks** *(Boolean)* — Prevents you from not seeing anything if inside a block.
- **Fire** *(Boolean)* — Prevents fire overlay.
- **Portals** *(Boolean)* — Prevents the image overlay from rendering in a portal.
- **Portal Spin** *(Boolean)* — Literally best setting. Prevents your screen from looping around in a portal.
- **Pumpkin** *(Boolean)* — Prevents overlay when wearing a pumpkin.
- **Vignette** *(Boolean)* — Enable to not render darkness around the edges of the screen.
- **Water** *(Boolean)* — Prevents your screen from turning blue when in water. See CustomFog for lava overlay.

---

#### NoParticles

**Description:** Prevents the rendering of particles.

*No settings.*

---

#### NoViewBob

**Description:** Prevents your hand/held item from bobbing up and down when moving.

*No settings.*

---

#### NoWeather

**Description:** Prevents weather rendering. Still does lightning.

*No settings.*

---

#### Search

**Description:** Draws renders and/or tracers to defined blocks. Basically a better Xray.

**Settings:**

- **Mode** *(Enum)* — This is what types of blocks should be searched for.
  - `Glowstone`: Glowstone blocks only.
  - `Portal`: Nether portal blocks only.
  - `Chest`: Chests only.
  - `Diamond`: Diamond ore and block.
  - `Utility`: Ores and common player-made blocks.
  - `Custom`: Defined by the Custom Block List.
- **Custom Block List** *(BlockList)* — Set types of blocks to search for.
- **Frustrum Renders** *(Boolean)* — Speed boost. Enable to only render blocks if they are seen on the screen.
- **Merge Faces** *(Enum)* — This defines logic for renders to merge together.
  - `None`: Does not merge any renders.
  - `Logical`: Merges faces for blocks like beds and portals.
  - `Custom`: Merges faces for blocks defined in the Custom Merge List.
  - `All`: Merges faces for all types of blocks (if able to).
- **Custom Merge List** *(BlockList)* — Set types of blocks to merge faces. Must be in the Custom Block List to render!
- **Render** *(Enum)* — This is how the render will look.
  - `Outline`: Draws a box around the edges.
  - `Fill`: Draws a shaded box.
  - `Both`: Draws a shaded box with outlined edges.
  - `None`: No box. Useful for tracers.
- **Line Width** *(Integer (None))* — How thick the outline line should be.
- **Fill Alpha** *(Integer (None))* — How transparent the render should be. Lower values = more transparent.
- **Tracers** *(Enum)* — This defines whether tracers should be drawn to specific blocks.
  - `None`: No tracers rendered.
  - `All`: Draws tracers to all blocks currently searching for.
  - `Portal`: Draws tracers to portals.
  - `Custom`: Draws tracers to defined blocks in the Custom Tracers List.
- **Merge Portal Tracers** *(Boolean)* — Enable to merge together tracers going to portals. Must have tracers enabled with search for portals.
- **Custom Tracers List** *(BlockList)* — Set types of blocks to draw tracers to. Must be in the Custom Block List to render!
- **Tracers Width** *(Integer (None))* — How thick the tracer lines should be.
- **Tracers Alpha** *(Integer (None))* — How transparent the tracer lines should be.
- **Search Color** *(Color)* — Sets the default color of block renders.
- **Chest Color** *(Color)* — Sets the color of chests renders.
- **Portal Color** *(Color)* — Sets the color of portal renders.

---

#### SlimeChunks

**Description:** Renders a box around chunks that can spawn slimes.

**Settings:**

- **Clear Logged Chunks** *(GeneralButton)* — Clear rendered slime chunks.
- **Render at Y** *(Integer (Y Level))* — How far up the render should be.
- **Y Thickness** *(Double (Blocks))* — How thick the render should be.
- **Check Render Distance** *(Boolean)* — Enable to only render slime chunks if within a defined distance to the player
- **Render Distance** *(Integer (Blocks))* — The maximum distance for slime chunks to render.
- **Delete Far Away** *(Boolean)* — Enable to automatically remove slime chunks that are far away from the player. Define this distance with the Delete Distance setting.
- **Delete Distance** *(Integer (Blocks))* — The minimum distance slime chunks have to be to be deleted.
- **Delete On Disable** *(Boolean)* — Clears the list of slime chunks when the hack is disabled.
- **Frustrum Renders** *(Boolean)* — Speed boost. Only renders slime chunks if they are seen on screen.
- **Render Mode** *(Enum)* — This is how the render will look.
  - `Outline`: Draws a box around the edges.
  - `Fill`: Draws a shaded box.
  - `Both`: Draws a shaded box with outlined edges.
- **Line Width** *(Integer (None))* — How thick the outline line should be.
- **Fill Alpha** *(Integer (None))* — How transparent the render should be. Lower values = more transparent.
- **Color** *(Color)* — Sets the color of renders.

---

#### Tracers

**Description:** Draws a line to nearby players or other entities.

**Settings:**

- **Players** *(Boolean)* — Enable to draw tracers to players.
- **Friends** *(Boolean)* — Enable to draw tracers to friends.
- **Animals** *(Boolean)* — Enable to draw tracers to animals. Modify what types in the list below.
- **Animals List** *(EntityTypeList)* — List of animals to draw tracers to.
- **Hostiles** *(Boolean)* — Enable to draw tracers to hostile mobs. Modify what types in the list below.
- **Hostiles List** *(EntityTypeList)* — List of hostile mobs to draw tracers to.
- **Items** *(Boolean)* — Enable to draw tracers to items on the ground.
- **Misc** *(Boolean)* — Enable to draw tracers to miscellaneous entities. Modify what types in the list below.
- **Misc List** *(EntityTypeList)* — List of miscellaneous entities to draw tracers to.
- **2D Tracers** *(Boolean)* — Renders tracers as flat 2D renders.
- **Tracers Width** *(Integer (None))* — How thick tracer lines should be.
- **Color By Distance** *(Boolean)* — Enable to color the render by how close the entity is to the player
- **Player Color** *(Color)* — Sets the color of tracers for players.
- **Friend Color** *(Color)* — Sets the color of tracers for friends.
- **Animal Color** *(Color)* — Sets the color of tracers for animals.
- **Hostile Color** *(Color)* — Sets the color of tracers for hostile mobs.
- **Item Color** *(Color)* — Sets the color of tracers for items.
- **Misc Color** *(Color)* — Sets the color of tracers for miscellaneous entities.

---

#### ViewModel

**Description:** Changes how your hand or held item is rendered in first-person.

**Settings:**

- **Render Empty Hand** *(Boolean)* — Enable to render your hand if you are not holding any items.
- **X Offset** *(Double (None))* — How far to offset the item x axis.
- **Y Offset** *(Double (None))* — How far to offset the item y axis.
- **Z Offset** *(Double (None))* — How far to offset the item z axis.
- **Scale** *(Double (None))* — Modifies the scale of the item size.
- **Scale Empty Hand** *(Boolean)* — Enable to apply scaling to your empty hand.

---

#### Waypoints

**Description:** Renders defined markers in your world for pathfinding.

**Settings:**

- **List** *(WaypointList)* — Add, remove, or toggle waypoints.
- **Title** *(Boolean)* — Render the name of the waypoint.
- **Show Coordinates** *(Boolean)* — Render the coordinates of the waypoint.
- **Show Distance** *(Boolean)* — Render the distance the player is to the waypoint.
- **Tag Scale** *(Double (None))* — How big the tag should be.
- **Tag Distance Multiplier** *(Integer (None))* — How big the tag should be far away. Higher values = larger tag far away.
- **Tag Background** *(Boolean)* — Applies a flat background to the waypoint tag render.
- **Text Color** *(ColorNoAlpha)* — Sets the color of the waypoint tag text.
- **Background Color** *(Color)* — Sets the color of the waypoint tag background if enabled.
- **Render Mode** *(Enum)* — This is how waypoint boxes will be displayed.
  - `Prism`: Renders a 1x6 box.
  - `Monolith`: Tall box that extends from the void to high in the air.
  - `None`: No boxes rendered.
- **Only Close Monoliths** *(Boolean)* — Only spawns monolith waypoints if within the player's render distance.
- **Render Type** *(Enum)* — This is how the render will look.
  - `Outline`: Draws a box around the edges.
  - `Fill`: Draws a shaded box.
  - `Both`: Draws a shaded box with outlined edges.
- **Box Line Width** *(Integer (None))* — How thick the outline line should be.
- **Box Fill Alpha** *(Integer (None))* — How transparent the render should be. Lower values = more transparent.
- **Box Color** *(Color)* — Sets the color of the waypoint render.

---

#### WolfOwner

**Description:** Renders a nametag of the player owner over pet wolves.

**Settings:**

- **Scale** *(Double (None))* — How big the tag should be.
- **Distance Multiplier** *(Integer (None))* — How big the tag should be far away. Higher values = larger tag far away.
- **Color** *(ColorNoAlpha)* — Sets the color of text for tags.
- **Friend Color** *(ColorNoAlpha)* — Sets the color of text for tags if the owner is a friend.

---

#### WorldTime

**Description:** Allows you to set a constant world time.

**Settings:**

- **Time** *(Integer (Ticks))* — The time to set constant. 6000 ticks is approximately 12:00pm and 18000 is approximately 12:00am.
- **Rotate Time** *(Boolean)* — Makes the time of day spin at a defined rate
- **Rotate Rate** *(Integer (Ticks Per Second))* — How many ticks the world time will advance per second.
- **Rotate Range** *(Enum)* — This is the range of times rotate will cover..
  - `Full`: Rotates an entire Minecraft day.
  - `Stars`: Rotates only the time when stars are visible.

---

#### Xray

**Description:** Allows you to see defined blocks (such as ores) through the world.

**Settings:**

- **Force Daylight** *(Boolean)* — Sets the time to 12:00pm (daylight).
- **Render Clouds** *(Boolean)* — Render clouds when Xray is enabled.
- **Opacity** *(Boolean)* — Enable to render the world at a lower defined opacity.
- **Opacity Value** *(Integer (None))* — How transparent the world would be. Lower = more transparent.
- **Fluids** *(Boolean)* — Enable to render fluids. Is automatically enabled if rendering the world with opacity.
- **Mode** *(Enum)* — This is where you set the list of blocks to render.
  - `Ores`: List of ore blocks.
  - `Glowstone`: Only glowstone.
  - `Diamond`: Only diamond ore.
  - `Utility`: Common player made blocks and ores.
  - `Custom`: Defined list in the setting below.
  - `None`: Render just a blank world.
- **Custom Block List** *(BlockList)* — Set types of blocks to render.

---

### Misc

*Hosts random hacks that don't fit well into other categories. Has a lot of chat-based hacks.*

#### AutoLogin

**Description:** Automatically answers server login prompts with your set password. Works with AutoLogin or a set password.

**Settings:**

- **Password** *(EncryptedString)* — Set the password for AutoLogin to use.
- **Try All Accounts** *(Boolean)* — Enable to send the login message with your set password for all accounts if a password is not defined in AltAccounts.

---

#### AutoReconnect

**Description:** Automatically logs into the server when you get kicked.

**Settings:**

- **Delay Seconds** *(Integer (Seconds))* — Time between getting disconnected and logging back in.
- **Max Attempts** *(Integer (Attempts))* — The maximum number of connect attempts before stopping.
- **Text Color** *(ColorNoAlpha)* — Sets the color of the message in the disconnect screen.

---

#### AutoRespawn

**Description:** Automatically respawns the player after death

*No settings.*

---

#### AutoSign

**Description:** Automatically fills in sign text when placing.

**Settings:**

- **Line 1** *(String)* — Text to be put on line 1.
- **Line 2** *(String)* — Text to be pup on line 2.
- **Line 3** *(String)* — Text to be put on line 3.
- **Line 4** *(String)* — Text to be put on line 4.

---

#### BackwardsChat

**Description:** Funny hack that reverses any chats that you send.

*No settings.*

---

#### CancelPackets

**Description:** Selectively block packets shared between the client and the server. May break other features of the client, use with caution!

**Settings:**

- **Filter Outbound** *(Boolean)* — Enable to filter sent packets as defined in the list.
- **Outbound List** *(PacketTypeList)* — Add packets to the list to ignore when sent.
- **Filter Inbound** *(Boolean)* — Enable to filter received packets as defined in the list.
- **Inbound List** *(PacketTypeList)* — Add packets to the list to ignore when received.

---

#### ChatTimestamp

**Description:** Applies a client-sided timestamp of the time messages were send/received.

**Settings:**

- **Format** *(Enum)* — This sets the format for the time displayed.
  - `Hour24:Min`: Example '15:45'.
  - `Hour24:Min:Sec`: Example '15:45:11'.
  - `Hour12:Min`: Example '8:12'.
  - `Hour12:Min:Sec`: Example '8:12:36'.
  - `Hour12:Min:XX`: Example '2:58 PM'.
  - `Hour12:Min:Sec:XX`: Example '2:58:16 PM'.
- **Separator** *(Enum)* — This sets what characters encapsulate the timestamp.
  - `Left Arrow`: <D/T>.
  - `Right Arrow`: >D/T<.
  - `Line`: |D/T|.
  - `Brackets`: [D/T].
  - `Curly_Brackets`: {D/T}.
  - `None`: No encapsulation.
- **Spaced** *(Boolean)* — Enable to put a space between timestamp and the message.
- **Date Color** *(Enum)* — This sets the text color for the date/time part.
- **Sep Color** *(Enum)* — This sets the text color for the separator part.

---

#### DeathCoords

**Description:** Posts into chat the last known coordinates of your player on death.

*No settings.*

---

#### EncryptedChat

**Description:** Encrypts sent chat messages and decrypts ones received from your friends.

**Settings:**

- **Use Default Encryption Map** *(GeneralButton)* — Sets the current client encryption map to the default one.
- **Create New Encryption Map** *(GeneralButton)* — Creates and sets a new encryption map.
- **Use E.M. From Clipboard** *(GeneralButton)* — Sets the current encryption map from the clipboard (copied).
- **Save E.M. To Clipboard** *(GeneralButton)* — Copies the set encryption map to the clipboard.
- **Strategy 1** *(Enum)* — This is the first additional encryption strategy to be applied.
  - `None`: Applies no additional encryption strategy.
  - `Inverse Message`: Inverts the encrypted message.
  - `Split Message`: Rearranges the encrypted message.
  - `Inverse Numbers`: Flips the order of numbers (0 -> 9).
  - `Flip Caps`: Flips letter capitalization (a -> A).
  - `One Two Iter`: Flips every two chars.
  - `One Three Iter`: Flips every char with the char two chars away.
- **Strategy 2** *(Enum)* — This is the first additional encryption strategy to be applied.
  - `None`: Applies no additional encryption strategy.
  - `Inverse Message`: Inverts the encrypted message.
  - `Split Message`: Rearranges the encrypted message.
  - `Inverse Numbers`: Flips the order of numbers (0 -> 9).
  - `Flip Caps`: Flips letter capitalization (a -> A).
  - `One Two Iter`: Flips every two chars.
  - `One Three Iter`: Flips every char with the char two chars away.
- **Strategy 3** *(Enum)* — This is the first additional encryption strategy to be applied.
  - `None`: Applies no additional encryption strategy.
  - `Inverse Message`: Inverts the encrypted message.
  - `Split Message`: Rearranges the encrypted message.
  - `Inverse Numbers`: Flips the order of numbers (0 -> 9).
  - `Flip Caps`: Flips letter capitalization (a -> A).
  - `One Two Iter`: Flips every two chars.
  - `One Three Iter`: Flips every char with the char two chars away.
- **Strategy 4** *(Enum)* — This is the first additional encryption strategy to be applied.
  - `None`: Applies no additional encryption strategy.
  - `Inverse Message`: Inverts the encrypted message.
  - `Split Message`: Rearranges the encrypted message.
  - `Inverse Numbers`: Flips the order of numbers (0 -> 9).
  - `Flip Caps`: Flips letter capitalization (a -> A).
  - `One Two Iter`: Flips every two chars.
  - `One Three Iter`: Flips every char with the char two chars away.
- **Strategy 5** *(Enum)* — This is the first additional encryption strategy to be applied.
  - `None`: Applies no additional encryption strategy.
  - `Inverse Message`: Inverts the encrypted message.
  - `Split Message`: Rearranges the encrypted message.
  - `Inverse Numbers`: Flips the order of numbers (0 -> 9).
  - `Flip Caps`: Flips letter capitalization (a -> A).
  - `One Two Iter`: Flips every two chars.
  - `One Three Iter`: Flips every char with the char two chars away.
- **Encrypt Messages** *(Boolean)* — Disable to not send encrypted messages, but you can still read them.
- **Received Color** *(Enum)* — This sets the text color for decrypted messages that were sent by other players.
- **Self Color** *(Enum)* — This sets the text color for decrypted messages that were sent by you.

---

#### FakePlayer

**Description:** Spawns a fake player. Useful for testing NameTags or other renders.

**Settings:**

- **Geared** *(Boolean)* — Enable to spawn the fake player with full diamond gear.
- **Name** *(String)* — The name of the fake player that is spawned.

---

#### GreenText

**Description:** Puts a '>' in front of sent messages, making them appear green colored on many servers.

*No settings.*

---

#### Greeter

**Description:** Sends a cheeky welcome and goodbye message for players on your server.

**Settings:**

- **Pause For Spammer** *(Boolean)* — Prevents greeter messages from being sent if the spammer is sending.
- **Tick Delay** *(Integer (Ticks))* — The amount of time between sending messages. Lower values may get you kicked for spamming.
- **Greentext** *(Boolean)* — Adds a '>' before greeter messages, making them green on most servers.
- **Join** *(Boolean)* — Send a message when players join the server.
- **Join Message** *(String)* — Message sent when a player joins the game.
- **Leave** *(Boolean)* — Send a message when players leave the server.
- **Leave Message** *(String)* — Message sent when a player leaves the game.

---

#### MiddleClickFriend

**Description:** Modifies the friend list when middle clicking players.

**Settings:**

- **Only Add** *(Boolean)* — Enable to only add friends on middle click, not remove them.

---

#### PhysicsSpammer

**Description:** Lets you be a true LUKFLUG and spam random physics stuff into the chat.

**Settings:**

- **GreenText** *(Boolean)* — Enable to add a '>' to the start of spam messages, which makes the text green on most servers.
- **Tick Delay** *(Integer (Ticks))* — How much time between sending spammer messages. Too low of values may get you kicked for spamming.

---

#### Spammer

**Description:** Spams bullshit from a file into chat.

**Settings:**

- **Refresh File List** *(GeneralButton)* — Refresh the loaded files from the '.minecraft/Tensor Classic/Spammer/' folder. Use this if you added/removed files with the game loaded.
- **File List** *(SpammerList)* — List of files in '.minecraft/Tensor Classic/Spammer/' folder. Reload the list after adding files with the 'Refresh File List' button.
- **GreenText** *(Boolean)* — Enable to add a '>' to the start of spammer messages, which makes the text green on most servers.
- **Tick Delay** *(Integer (Ticks))* — The time between sending messages. Too low of a delay may cause you to be kicked for spamming.

---

#### Suffix

**Description:** Puts the cool Tensor suffix at the end of send chat messages.

**Settings:**

- **Separator** *(Enum)* — This is what will encapsulate the suffix text.
  - `Left Arrow`: <<Tensor.
  - `Right Arrow`: >>Tensor.
  - `Line`: ||Tensor||.
  - `Brackets`: [Tensor].
  - `None`: No separator.
- **Client** *(Enum)* — This is what client name will be put on the suffix.

---

#### TCPNoDelay

**Description:** Turns off Nagle's algorithm. Probably retarded.

*No settings.*

---

#### Translate

**Description:** Translate sent chat messages with DeepL.

**Settings:**

- **DeepL API Code** *(EncryptedString)* — Set the API code for Translate to use.
- **Translate Sent** *(Boolean)* — Enable to apply a specified translation to sent messages.
- **Language To Send** *(Enum)* — Select what language you want your messages translated to.
- **Translate Received** *(Boolean)* — Enable to apply a specified translation to received messages. Expect high billed characters.
- **Translate Self** *(Boolean)* — Enable to apply the received translation client-side to sent translated messages.
- **Language To Receive** *(Enum)* — Select what language you want received messages to be translated to.
- **Received Color** *(Enum)* — This sets the text color for received translated messages.

---

### HUD

*Hosts hacks that draw 2D renders on the screen.*

#### Armor

**Description:** Displays your current armor and it's percentages.

**Settings:**

- **X** *(Integer (None))* — Where the HUD object should begin rendering on the screen X axis.
- **Y** *(Integer (None))* — Where the HUD object should begin rendering on the screen Y axis.
- **Scale** *(Double (None))* — How big the HUD object should be.
- **Durability** *(Enum)* — This is how the armor's durability will be displayed.
  - `None`: Durability is hidden.
  - `Vanilla`: Renders the vanilla durability bar.
  - `Percentage`: Renders durability as % remaining.
- **Fill Color** *(Color)* — Sets the color of the HUD object fill.
- **Outline Color** *(Color)* — Sets the color of the HUD object outline.

---

#### Coordinates

**Description:** Displays current coordinates and direction.

**Settings:**

- **X** *(Integer (None))* — Where the HUD object should begin rendering on the screen X axis.
- **Y** *(Integer (None))* — Where the HUD object should begin rendering on the screen Y axis.
- **Scale** *(Double (None))* — How big the HUD object should be.
- **Compass** *(Boolean)* — Enable to draw a compass on the radar.
- **Direction** *(Enum)* — This sets how the text will be rendered.
  - `Left`: Align text to the left.
  - `Right`: Align text to the right.
  - `Center`: Align text in the center of the HUD object.
- **Type** *(Enum)* — This is what dimension coordinates are shown for.
  - `Overworld`: Current coordinates in the overworld
  - `Nether`: Current coordinates in the nether.
  - `Both`: Displays both overworld and nether coordinates.
- **Overworld Color** *(ColorNoAlpha)* — Sets the color of text for overworld coordinates.
- **Nether Color** *(ColorNoAlpha)* — Sets the color of text for nether coordinates.

---

#### FPS

**Description:** Displays the client frames per second (FPS).

**Settings:**

- **X** *(Integer (None))* — Where the HUD object should begin rendering on the screen X axis.
- **Y** *(Integer (None))* — Where the HUD object should begin rendering on the screen Y axis.
- **Scale** *(Double (None))* — How big the HUD object should be.
- **Direction** *(Enum)* — This sets how the text will be rendered.
  - `Left`: Align text to the left.
  - `Right`: Align text to the right.
- **Average FPS** *(Boolean)* — Enable to render the average FPS instead of the current.
- **Collection Ticks** *(Integer (Ticks))* — How long should the FPS be sampled for to get the average.
- **Color** *(Color)* — Sets the color of FPS text.

---

#### GhastWarning

**Description:** Displays a warning whenever a fireball has been shot by a Ghast.

**Settings:**

- **X** *(Integer (None))* — Where the HUD object should begin rendering on the screen X axis.
- **Y** *(Integer (None))* — Where the HUD object should begin rendering on the screen Y axis.
- **Scale** *(Double (None))* — How big the HUD object should be.
- **Color** *(ColorNoAlpha)* — Sets the color of the warning text.

---

#### HackList

**Description:** Displays the currently enabled hacks.

**Settings:**

- **X** *(Integer (None))* — Where the HUD object should begin rendering on the screen X axis.
- **Y** *(Integer (None))* — Where the HUD object should begin rendering on the screen Y axis.
- **Scale** *(Double (None))* — How big the HUD object should be.
- **Direction** *(Enum)* — This sets how the text will be rendered.
  - `Left`: Align text to the left.
  - `Right`: Align text to the right.
- **Add** *(Enum)* — This is how hacks are added to the list.
  - `Up`: Shifts the list up.
  - `Down`: Shifts the list down
- **Color Type** *(Enum)* — This is how hacks are colored on the list.
  - `All`: All hacks are colored to the same defined color from the following setting.
  - `Category`: Hacks are colored by what category they belong to.
- **Text Color** *(ColorNoAlpha)* — Sets the color of hacks if the Color Type is set to 'All'.

---

#### Inventory

**Description:** Displays the items in your inventory.

**Settings:**

- **X** *(Integer (None))* — Where the HUD object should begin rendering on the screen X axis.
- **Y** *(Integer (None))* — Where the HUD object should begin rendering on the screen Y axis.
- **Scale** *(Double (None))* — How big the HUD object should be.
- **Fill Color** *(Color)* — Sets the color of the HUD object fill.
- **Outline Color** *(Color)* — Sets the color of the HUD object outline.

---

#### ModInfo

**Description:** Displays the client name and version.

**Settings:**

- **X** *(Integer (None))* — Where the HUD object should begin rendering on the screen X axis.
- **Y** *(Integer (None))* — Where the HUD object should begin rendering on the screen Y axis.
- **Scale** *(Double (None))* — How big the HUD object should be.
- **Text Color** *(ColorNoAlpha)* — Sets the text color.

---

#### Radar

**Description:** Displays a 2D representation of entities, logout spots, and waypoints relative to your position.

**Settings:**

- **X** *(Integer (None))* — Where the HUD object should begin rendering on the screen X axis.
- **Y** *(Integer (None))* — Where the HUD object should begin rendering on the screen Y axis.
- **Scale** *(Double (None))* — How big the HUD object should be.
- **Freecam** *(Enum)* — This is how the hack defines player coords.
  - `Player`: Sets player coordinates independent of camera position.
  - `Camera`: Sets coordinates to the player position even if in Freecam.
- **Block Radius** *(Integer (Blocks))* — How far should points show up on the Radar.
- **Players** *(Boolean)* — Enable to show players on the radar.
- **Friends** *(Boolean)* — Enable to show friends on the radar.
- **Animals** *(Boolean)* — Enable to show animals on the radar. Modify what types in the list below.
- **Animals List** *(EntityTypeList)* — List of animals that should show up on the radar.
- **Hostiles** *(Boolean)* — Enable to show hostile mobs on the radar. Modify what types in the list below.
- **Hostiles List** *(EntityTypeList)* — List of hostile mobs that should show up on the radar.
- **Items** *(Boolean)* — Enable to show items on the radar.
- **Misc** *(Boolean)* — Enable to show miscellaneous entities on the radar. Modify what types in the list below.
- **Misc List** *(EntityTypeList)* — List of miscellaneous entities that should show up on the radar.
- **Logout Spots** *(Boolean)* — Enable to show Tensor logout spots on the radar.
- **Waypoints** *(Boolean)* — Enable to show Tensor waypoints on the radar.
- **Player Marker** *(Enum)* — This defines what the marker for players looks like.
  - `Point`: Players appear as the same point used for other entities.
  - `Big Point`: Players appear as a point that is larger than other entities.
  - `Plus`: Players appear as a plus symbol.
- **Player Color** *(ColorNoAlpha)* — Sets the color of player markers.
- **Friend Color** *(ColorNoAlpha)* — Sets the color of friend markers.
- **Animal Color** *(ColorNoAlpha)* — Sets the color of animal markers.
- **Hostile Color** *(ColorNoAlpha)* — Sets the color of hostile mob markers.
- **Item Color** *(ColorNoAlpha)* — Sets the color of item markers.
- **Misc Color** *(ColorNoAlpha)* — Sets the color of miscellaneous entity markers.
- **Waypoint Color** *(ColorNoAlpha)* — Sets the color of Tensor waypoint markers.
- **Marker Color** *(ColorNoAlpha)* — Sets the color of the center compass and direction markers.
- **Fill Color** *(Color)* — Sets the color of the HUD object fill.
- **Outline Color** *(Color)* — Sets the color of HUD object outlines.

---

#### Slug

**Description:** Displays the mod author.

**Settings:**

- **X** *(Integer (None))* — Where the HUD object should begin rendering on the screen X axis.
- **Y** *(Integer (None))* — Where the HUD object should begin rendering on the screen Y axis.
- **Scale** *(Double (None))* — How big should funny slug be.
- **Mode** *(Enum)* — This modifies slug behavior.
  - `None`: Slug remains stationary.
  - `Rotate`: Slug spins around.
  - `Circle`: Slug moves around in a circle.
  - `VibeCoded`: Weird thing AI made.
- **Color** *(ColorNoAlpha)* — Sets the color the slug should be shaded to.

---

#### Speedometer

**Description:** Displays the current speed of the player.

**Settings:**

- **X** *(Integer (None))* — Where the HUD object should begin rendering on the screen X axis.
- **Y** *(Integer (None))* — Where the HUD object should begin rendering on the screen Y axis.
- **Scale** *(Double (None))* — How big should the HUD object be.
- **Direction** *(Enum)* — This sets how the text will be rendered.
  - `Left`: Align text to the left.
  - `Right`: Align text to the right.
- **Units** *(Enum)* — This defines what units the speed should be displayed as.
  - `BPS`: Blocks per second (b/s).
  - `MPS`: Meters per second (m/s).
  - `KPH`: Kilometers per hour (km/h).
  - `MPH`: Miles per hour (mph).
- **Average Speed** *(Boolean)* — Enable to render the average speed instead of the current.
- **Collection Ticks** *(Integer (Ticks))* — How long should the player speed be sampled for to get the average.
- **Color** *(ColorNoAlpha)* — Sets the text color.

---

#### TabGUI

**Description:** Displays a miniature GUI to toggle hacks. Use 'left' and 'right' keys to switch pages and 'enter' to toggle.

**Settings:**

- **X** *(Integer (None))* — Where the HUD object should begin rendering on the screen X axis.
- **Y** *(Integer (None))* — Where the HUD object should begin rendering on the screen Y axis.
- **Scale** *(Double (None))* — How big the HUD object should be.
- **Page** *(Integer (None))* — What page of hacks should be shown.
- **Fill Color** *(Color)* — Sets the color of the render fill.
- **Outline Color** *(Color)* — Sets the color of the render outline.

---

#### TextRadar

**Description:** Displays a list of nearby players.

**Settings:**

- **X** *(Integer (None))* — Where the HUD object should begin rendering on the screen X axis.
- **Y** *(Integer (None))* — Where the HUD object should begin rendering on the screen Y axis.
- **Scale** *(Double (None))* — How big the HUD object should be.
- **Direction** *(Enum)* — This sets how the text will be rendered.
  - `Left`: Align text to the left.
  - `Right`: Align text to the right.
- **Add** *(Enum)* — This is how players are added to the radar.
  - `Up`: Shifts the list up.
  - `Down`: Shifts the list down
- **Title** *(Boolean)* — Enable to render the HUD object title.
- **Show Coords** *(Boolean)* — Enable to render coordinates for nearby players.
- **Show Distance** *(Boolean)* — Enable to render the distance to nearby players.
- **Player Color** *(Enum)* — This sets the text color for player usernames.
- **Friend Color** *(Enum)* — This sets the text color for friend usernames.
- **Text Color** *(Enum)* — This sets the text color for other parts of the list.

---

#### Time

**Description:** Displays the current IRL time.

**Settings:**

- **X** *(Integer (None))* — Where the HUD object should begin rendering on the screen X axis.
- **Y** *(Integer (None))* — Where the HUD object should begin rendering on the screen Y axis.
- **Scale** *(Double (None))* — How big the HUD object should be.
- **Direction** *(Enum)* — This sets how the text will be rendered.
  - `Left`: Align text to the left.
  - `Right`: Align text to the right.
- **Format** *(Enum)* — This sets the format for the time displayed.
  - `Hour24:Min`: Example '15:45'.
  - `Hour24:Min:Sec`: Example '15:45:11'.
  - `Hour12:Min`: Example '8:12'.
  - `Hour12:Min:Sec`: Example '8:12:36'.
  - `Hour12:Min:XX`: Example '2:58 PM'.
  - `Hour12:Min:Sec:XX`: Example '2:58:16 PM'.
- **Separator** *(Enum)* — This sets what characters encapsulate the time displayed.
  - `Left Arrow`: <D/T>.
  - `Right Arrow`: >D/T<.
  - `Line`: |D/T|.
  - `Brackets`: [D/T].
  - `Curly_Brackets`: {D/T}.
  - `None`: No encapsulation.
- **Date Color** *(Enum)* — This sets the text color for the date/time part.
- **Sep Color** *(Enum)* — This sets the text color for the separator part.

---

#### Welcomer

**Description:** Welcome to Tensor Classic!

**Settings:**

- **X** *(Integer (None))* — Where the HUD object should begin rendering on the screen X axis.
- **Y** *(Integer (None))* — Where the HUD object should begin rendering on the screen Y axis.
- **Scale** *(Double (None))* — How big the HUD object should be.
- **Text Color** *(ColorNoAlpha)* — Sets the text color.

---

### Client

*Hosts hacks that are global settings or relate to the main client.*

#### AltAccounts

**Description:** Manager for alternate accounts and their server passwords: Add, remove or set accounts.

**Settings:**

- **Accounts List** *(GeneralButton)* — Add, remove, toggle, or set passwords for your alts.

---

#### Capes

**Description:** Gives you and any defined players the custom Tensor cape.

*No settings.*

---


#### ChatHelper

**Description:** Adds useful tools to the chat.

**Settings:**

- **Save History** *(Boolean)* — Enable to cycle through previously sent messages.
- **Buttons** *(Boolean)* — Add buttons to the chat box to copy/paste/(dot) paste.
- **Fill Color** *(Color)* — Sets the color of the buttons.
- **Hovered Fill Color** *(Color)* — Sets the color of the button shading when hovered.
- **Outline Color** *(Color)* — Sets the color of the buttons.
- **Text Color** *(Color)* — Sets the color of the buttons.

---

#### ClickGUI

**Description:** Opens the GUI to adjust client hacks and settings.

**Settings:**

- **Render HUD** *(Boolean)* — Allows for HUD Objects to be rendered while the GUI is open.
- **X** *(Integer (None))* — Where the GUI should start to render on the screen X axis.
- **Y** *(Integer (None))* — Where the GUI should start to render on the screen Y axis.
- **Panel Scroll Speed** *(Integer (None))* — How fast hacks or settings scroll in the GUI.
- **Window Scroll Speed** *(Integer (None))* — How fast elements scroll in custom windows.
- **Setting Style** *(Enum)* — This is how the setting text will render.
  - `New`: Draws text in the center of the panel.
  - `Original`: Draws text on the left like the original Tensor.
- **Show Descriptions** *(Boolean)* — Enable to show hack/setting descriptions while holding shift.
- **No Opacity Descriptions** *(Boolean)* — Renders descriptions without opacity for better readability.
- **Fill Color** *(Color)* — Sets the color of the GUI box shading.
- **Selected Fill Color** *(Color)* — Sets the color of the GUI box shading when a box is selected or hovered.
- **Outline Color** *(Color)* — Sets the color of the GUI outlines.

---

#### ClientMessages

**Description:** Global setting to enable/disable messages sent from the client.

*No settings.*

---

#### CommandPreview

**Description:** Displays useful tooltips when typing client commands in the chat.

**Settings:**

- **Fill Color** *(Color)* — Sets the color of the preview fill shading.
- **Outline Color** *(Color)* — Sets the color of the preview outline.
- **Text Color** *(Color)* — Sets the color of the preview text.

---

#### Commands

**Description:** Allows for client commands to be used in the chat.

**Settings:**

- **Prefix** *(String)* — Start your chat message with this to send a command. (Length > 1)!

---

#### DiscordRPC

**Description:** Support Tensor and let your friends on Discord know about us with the RPC!

**Settings:**

- **Show Username** *(Boolean)* — Show your player username in the RPC.
- **Show Server** *(Boolean)* — Show the server IP you are connected to in the RPC.
- **Refresh MS** *(Integer (Milliseconds))* — How frequent the RPC updates itself. Lower values may not be supported by your bandwith!
- **Icon** *(Enum)* — This is what icon should be shown in the RPC.
  - `Tensor`: Uses the official Tensor logo.
  - `GameSense`: Classic OG GameSense logo from my previous client.
  - `Lukflug`: My prince...

---

#### HUDEditor

**Description:** Opens custom HUD editor to move around client HUD objects with your mouse.

**Settings:**

- **Show Descriptions** *(Boolean)* — Enable to show HUD Object descriptions when shift is held.
- **No Opacity Descriptions** *(Boolean)* — Renders descriptions without opacity for better readability.
- **Render** *(Enum)* — This is how HUD objects will be rendered in the editor.
  - `Outline`: Renders an outline around HUD object boundaries.
  - `Object`: Renders all of the actual HUD objects.
  - `Both`: Renders both the object and outline.
- **Fill Color** *(Color)* — Sets the color of description box fill.
- **Outline Color** *(Color)* — Sets the color of HUD object and description box outlines.

---

#### MainMenu

**Description:** Custom Tensor themed main menu for the game.

**Settings:**

- **Color** *(ColorNoAlpha)* — Sets the color that the main menu should be shaded to.

---

#### Rainbow

**Description:** Global setting to customize how rainbow color works for the client.

**Settings:**

- **Reset Color** *(GeneralButton)* — Set the color back to the beginning.
- **Speed MS** *(Integer (MS))* — How long should it be until the rainbow shifts colors.
- **Increment Step** *(Integer (None))* — How much should the color change per increment. Higher values = faster color changes.

---

#### Rotations

**Description:** Global setting for how rotations are handled by the client.

**Settings:**

- **Mode** *(Enum)* — This defines global rotation type.
  - `Packet`: Recommended. Sends a packet for every rotation change by the client.
  - `Intercept`: Intercepts rotation packets and sets their rotation to where the client is rotating to.
  - `Client`: Manually sets the client rotation including the camera.

---

#### SPChat

**Description:** Allows for commands to be used in singleplayer.

*No settings.*

---

## Commands

Commands are triggered by typing the command prefix (default `-`) followed by the command name.

### Accounts

**Description:** Add, remove, set active, or list AltAccounts.

**Aliases:** `Account`, `SetAccount`, `Alt`, `Alts`, `SetAlt`

---

### Capes

**Description:** Returns the capes list or adds/removes a player from the capes list

**Aliases:** `Cape`, `CapeList`, `CapesList`

---

### ClearChat

**Description:** Clears the chat.

---

### Commands

**Description:** Returns the list of available commands.

**Aliases:** `CommandsList`, `Command`, `CommandList`

---

### Config

**Description:** Saves or reloads the client config.

**Aliases:** `Configuration`, `Profile`

---

### FloodLogger

**Description:** Fills the logger with messages; is useful for debugging.

---

### Friends

**Description:** Returns the list of friends or adds/removes a player from the friends list

**Aliases:** `Friend`, `FriendList`, `FriendsList`

---

### Hacks

**Description:** Returns the list of available hacks (Enabled/Disabled).

**Aliases:** `HackList`, `Hack`, `Module`, `Modules`, `ModuleList`

---

### Help

**Description:** Gives important information about the client.

**Aliases:** `ClientHelp`, `ClientInfo`

---

### Options

**Description:** Sets hack options (enabled/drawn/messages/bind) for specified hack. Use Setting to change hack settings.

**Aliases:** `HackOption`, `HackOptions`, `HacksOption`, `HacksOptions`, `Option`

---

### Ping

**Description:** Determines the speed of your connection to the server.

---

### Prefix

**Description:** Sets the client command prefix to the inputted char.

**Aliases:** `SetPrefix`, `CommandPrefix`

---

### Reset

**Description:** Resets hacks or hack settings for the client. Do not input a setting name to reset the entire hack.

**Aliases:** `ResetHack`, `ResetSetting`

---

### Setting

**Description:** Sets setting values (or gives list) for specified hack. Use Options to change hack options.

**Aliases:** `HackSetting`, `HackSettings`, `HacksSetting`, `HacksSettings`, `HackSet`, `HacksSet`, `Set`

---

### Spammer

**Description:** Modify the spammer file parameters for the Spammer hack.

**Aliases:** `SpammerFile`, `Spam`, `SpamFile`

---

### TellRaw

**Description:** Sends a chat message that will bypass the CommandManager and Hacks.

**Aliases:** `SendRaw`, `SendMessage`, `Raw`

---

### Toggle

**Description:** Toggles the specified hack.

**Aliases:** `SetEnabled`, `Enable`

---

### Waypoints

**Description:** Toggle, add, remove, or list waypoints to render with Waypoints.

**Aliases:** `Waypoint`, `Marker`, `Markers`

---

### WorldTime

**Description:** Gives the current world time.

**Aliases:** `Time`, `WT`, `Clock`

---


*Generated by Grok from the Tensor-Classic source code on December 21st, 2026. Last modified on December 30th, 2026*