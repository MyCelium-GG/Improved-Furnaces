# Improved Furnaces

**Improved Furnaces** is a Minecraft mod that lets you manage all your furnaces from any one of them. Open a furnace, blast furnace or smoker and two panels appear beside it: on the left you see what every furnace around you is doing, on the right you collect everything that is done or refuel them all with one click. No more walking down a wall of furnaces and opening each one.

![A furnace screen with the Furnace Info panel on the left and the Improved Furnaces panel on the right: 173 furnaces, 10k items to smelt, 105 ready, 25.2 XP, 10:40 left, 172 need fuel](https://raw.githubusercontent.com/MyCelium-GG/Improved-Furnaces/main/docs/img/shots/panels.png)

## The info panel

On the left of the furnace screen: everything about the furnaces in range at a glance.

- **Furnaces:** how many furnaces, blast furnaces and smokers are in range, how many are smelting and how many have a full output slot
- **To smelt:** how many items still wait in the input slots
- **Ready:** how many finished items wait in the output slots
- **XP:** how much experience you get when you collect them
- **Time left:** until the last furnace is done (they all smelt at the same time)
- **Need fuel:** how many furnaces will run out of fuel before their items are done
- **Smelting:** the items being smelted right now, with their counts

Hover any line for a short explanation. Big numbers are shortened, so 12,345 shows as 12k.

## The collect panel

On the right of the furnace screen:

- **Collect All** takes the finished items out of every furnace in range and puts them in your inventory, and gives you the XP, just like taking them out by hand
- **Refill Fuel** gives every furnace that would run out enough fuel from your inventory to finish its items. It uses the fuel already in that furnace, or your longest-burning fuel. It never uses lava buckets or the items being smelted
- **The range slider** sets how far away furnaces count, from 1 to 16 blocks in every direction, including above and below you. "In range" updates while you drag it
- A flame and arrow show how far along everything is, like in the furnace itself

![After Collect All: the panel says Collected: 114, and iron, gold, bricks, glass and charcoal are in the inventory](https://raw.githubusercontent.com/MyCelium-GG/Improved-Furnaces/main/docs/img/shots/collected.png)

![With the range set to 3 blocks, only the 4 nearest furnaces count](https://raw.githubusercontent.com/MyCelium-GG/Improved-Furnaces/main/docs/img/shots/range.png)

## Settings

| Setting | Default | What it does |
|---|---|---|
| `showInfo` | `true` | Show the Furnace Info panel |
| `showControls` | `true` | Show the panel with Collect All, Refill Fuel and the range |
| `radius` | `8` | Your range in blocks; the slider changes it too |
| `maxRadius` | `16` | Server: the largest range players may use (up to 32) |
| `allowCollect` | `true` | Server: allow Collect All |
| `allowRefuel` | `true` | Server: allow Refill Fuel |

Edit `config/improvedfurnaces.json` and reload live with `/mycel reload improvedfurnaces`.

## Good to know

- Works on furnaces, blast furnaces and smokers, and on every furnace in range at once, whatever type
- Only counts furnaces in loaded chunks
- Collect All and Refill Fuel skip furnaces you could not open by hand, such as furnaces inside spawn protection
- If both panels don't fit next to an open recipe book, they hide until you close it
- Install it on the server and on every client that wants the panels. In singleplayer it always works. On a server without it, the panels say so and the buttons stay off
- Minecraft 26.1 to 26.4 on Fabric and NeoForge, and 26.1 to 26.3 on Forge (26.4 follows once Forge supports it), Java 25. On Fabric you also need Fabric API
- Requires [Mycel](https://www.curseforge.com/minecraft/mc-mods/mycel). Without it the game still starts, and Improved Furnaces tells you in chat that Mycel is missing

Also from MyCelium: [Brewing+](https://www.curseforge.com/minecraft/mc-mods/brewing-plus) · [InstantXP](https://www.curseforge.com/minecraft/mc-mods/instant-xp-pickup) · [AutoBlockRefiller](https://www.curseforge.com/minecraft/mc-mods/auto-block-refiller)
