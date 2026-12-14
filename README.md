![Improved Furnaces](docs/img/page/title.png)

<p align="center">
  <a href="https://www.curseforge.com/minecraft/mc-mods/improved-furnaces"><img src="https://img.shields.io/curseforge/dt/1837072?style=flat-square&logo=curseforge&logoColor=white&label=downloads&color=F16436" alt="CurseForge downloads"></a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/improved-furnaces/files"><img src="https://img.shields.io/badge/Minecraft-26.1%20--%2026.4-62B47A?style=flat-square" alt="Minecraft 26.1 to 26.4"></a>
  <img src="https://img.shields.io/badge/loaders-Fabric%2C%20Forge%2C%20NeoForge-1E88E5?style=flat-square" alt="Fabric, Forge, NeoForge">
  <img src="https://img.shields.io/badge/side-client%20%2B%20server-8E44AD?style=flat-square" alt="Client and server">
  <img src="https://img.shields.io/badge/Java-25-E76F00?style=flat-square&logo=openjdk&logoColor=white" alt="Java 25">
  <a href="https://www.curseforge.com/minecraft/mc-mods/mycel"><img src="https://img.shields.io/badge/requires-Mycel-F16436?style=flat-square&logo=curseforge&logoColor=white" alt="Requires Mycel"></a>
  <a href="https://wiki.mycelium-gg.org/improvedfurnaces/"><img src="https://img.shields.io/badge/docs-wiki-0A7BBB?style=flat-square" alt="Docs on the wiki"></a>
  <a href="https://github.com/MyCelium-GG/Improved-Furnaces/blob/main/LICENSE"><img src="https://img.shields.io/github/license/MyCelium-GG/Improved-Furnaces?style=flat-square&color=F2C14E" alt="License"></a>
</p>

<p align="center">
  <a href="https://wiki.mycelium-gg.org/improvedfurnaces/"><img src="docs/img/page/b-wiki.png" alt="Wiki" height="45"></a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/mycel"><img src="docs/img/page/b-mycel.png" alt="Get Mycel" height="45"></a>
</p>

![A furnace screen with the info panel on the left and the collect panel on the right: 173 furnaces, 10k items to smelt, 105 ready, 25.2 XP](docs/img/page/panels.png)

![What it does](docs/img/page/h-what-it-does.png)

A wall of furnaces smelts fast, but then you walk along it and open every single one. With Improved Furnaces you open one furnace and manage all of them. It works for furnaces, blast furnaces and smokers.

![See everything at once](docs/img/page/h-see-everything-at-once.png)

The panel on the left tells you about all furnaces around you: how many are smelting, how many items still wait, how many are ready, how much XP you'll get, how long it takes and how many need fuel. Hover a line for an explanation.

![Collect and refuel with one click](docs/img/page/h-collect-and-refuel-with-one-click.png)

**Collect All** on the right takes the finished items out of every furnace and puts them in your inventory. You get the XP too, just as if you had done it by hand.

**Refill Fuel** gives each furnace that would run out enough fuel to finish. It takes the fuel from your inventory, and never uses lava buckets or the items you're smelting.

![After Collect All: iron, gold, bricks, glass and charcoal are in the inventory](docs/img/page/collected.png)

![Set your range](docs/img/page/h-set-your-range.png)

A slider sets how far away furnaces count, from 1 to 16 blocks in every direction, also above and below you. That way you can keep two furnace rooms apart.

Furnaces you couldn't open by hand, for example in a protected spawn, are skipped.

![With the range set to 3 blocks, only the 4 nearest furnaces count](docs/img/page/range.png)

![How to install](docs/img/page/h-how-to-install.png)

Put Improved Furnaces and Mycel, the small library all our mods use, into your mods folder. On Fabric you also need Fabric API. On a server, install it there and in the game of everyone who wants the panels. In singleplayer it always works.

- **Minecraft**: 26.1 to 26.4
- **Loaders**: Fabric, Forge and NeoForge
- **Java**: 25
- **Languages**: English, German, Spanish, French, Dutch, Brazilian Portuguese, Russian, Polish, Italian, Japanese, Simplified Chinese

![Settings](docs/img/page/h-settings.png)

The settings are in `config/improvedfurnaces.json`. You can also change them in game: from the mod list, on Fabric with Mod Menu, or with `/mycel set improvedfurnaces`.

| Setting | Default | What it does |
| --- | --- | --- |
| `enabled` | `true` | Whether the mod does anything at all. |
| `showInfo` | `true` | Show the Furnace Info panel. |
| `showControls` | `true` | Show the panel with Collect All, Refill Fuel and the range. |
| `radius` | `8` | Your range in blocks. The slider changes it too. |
| `maxRadius` | `16` | Server: the largest range players may use (up to 32). |
| `allowCollect` | `true` | Server: allow Collect All. |
| `allowRefuel` | `true` | Server: allow Refill Fuel. |
| `debug` | `false` | Log requests and what they did to the game log. |

Every detail is on the wiki.

<p align="center">
  <a href="https://wiki.mycelium-gg.org/improvedfurnaces/"><img src="docs/img/page/b-wiki.png" alt="Wiki" height="45"></a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/mycel"><img src="docs/img/page/b-mycel.png" alt="Get Mycel" height="45"></a>
</p>

![More from MyCelium](docs/img/page/h-more-from-mycelium.png)

<p align="center">
  <a href="https://www.curseforge.com/minecraft/mc-mods/brewing-plus"><img src="docs/img/page/b-brewing.png" alt="Brewing+" height="45"></a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/instant-xp-pickup"><img src="docs/img/page/b-instantxp.png" alt="InstantXP" height="45"></a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/auto-block-refiller"><img src="docs/img/page/b-autoblockrefiller.png" alt="AutoBlockRefiller" height="45"></a>
</p>
