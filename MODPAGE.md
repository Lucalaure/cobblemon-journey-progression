# Cobblemon Journey Progression

**Turn Cobblemon into a Pokémon journey.** Pick the region your journey starts in, find gyms in villages, beat their leaders, and unlock that region's Pokémon tier by tier: what spawns, how strong it is, and how far your team can level all grow with your badges.

For **Cobblemon 1.8** on **Minecraft 1.21.1 (Fabric)**. *Formerly Ultimate Cobblemon Progression.*

![A gym at the centre of a village](https://raw.githubusercontent.com/Lucalaure/cobblemon-journey-progression/main/docs/images/village-gym.webp)

## Why play it?

Cobblemon is a great sandbox, but out of the box there's no journey: from your first night you can run into anything, and nothing stops a level-60 Pokémon from ending your first gym battle before it starts. CJP brings back the pacing of the main-series games without taking the sandbox away.

- **Every badge means something.** Each leader you beat opens the next part of the region's Pokémon, makes wild Pokémon stronger and raises your level cap. The next leader is always a fair fight.
- **The Pokémon you can catch fit the leader you're about to face.** Pokémon unlock by strength, so you're never stuck with nothing that stands a chance, and never steamroll a gym with something you shouldn't have yet.
- **It's still Minecraft.** No routes, no story to follow: explore wherever you like, build, and find gyms in villages.
- **Three full leagues.** Kanto, Sinnoh and Galar, each with eight gyms, the Elite Four (or Galar's Champion Cup) and the Champion, with the original games' teams. After becoming Champion you pick where your journey goes next, and the regions you've finished keep spawning.
- **As hard as you want it.** Normal leaders play like the original games; Hard leaders bring bigger, fully trained teams. Optional challenges ask you to catch every Pokémon before the next gym, or to bring no more Pokémon than the leader.
- **Made for servers and modpacks.** Every player has their own journey, region and level cap, and everything is configurable and datapack-driven.

## Features

- **Village gyms.** Some new villages get a gym at their centre. Its Gym Challenge block summons your next leader into the arena; sneak-use it to rematch any leader you've beaten.
- **Trainer Card.** Every player gets one: your region, tier, level cap and next challenge, every leader on the road ahead, the wild trainers you've beaten, every region's progress, and every Pokémon you can meet right now.
- **Pokémon Journey advancements.** Every badge, Elite Four win and Champion title, each with the leader's signature item as its icon.
- **Leader rewards.** Each leader gives their TM from the games and a reward bundle the first time you beat them; Champions give a Master Ball.
- **Two leagues at once.** Make your second region another league and work through both side by side.
- **Wild trainers by region.** FireRed's, Brilliant Diamond/Shining Pearl's and Sword & Shield's trainers spawn once their region is open, with their real teams.
- **Regional forms belong to their own region.** Alolan Rattata needs Alola; Galarian Ponyta needs Galar.
- **Starters from your region**, at level 5.
- **Every other region**, Johto to Paldea, can be opened as an extra region that grows with your badges.

![The Trainer Card's Road tab](https://raw.githubusercontent.com/Lucalaure/cobblemon-journey-progression/main/docs/images/trainer-card-road.png)

## Requirements

Required:

- Cobblemon 1.8
- Fabric API
- Fabric Language Kotlin
- Cardinal Components API
- Radical Cobblemon Trainers, which runs the trainers and their battles, with RCT API, Architectury API and Forge Config API Port

Recommended:

- CobbleFurnies (with Athena), for the furniture inside the gym buildings. Village gyms only generate when it's installed.
- RCT Trainer Textures Plus (resource pack), so gym leaders look like themselves.

Optional:

- Cobblemon: Mega Showdown, for Dynamax and Gigantamax: Galar's leaders Dynamax their ace, and every Gym Challenge block is a Power Spot.
- PokeBadges: every badge you earn is also a badge item for your Badge Box.
- Mod Menu, for the in-game settings screen.

Don't install Radical Gyms & Structures alongside CJP: CJP already ships its gym buildings.

## Documentation

- [How CJP Works](https://github.com/Lucalaure/cobblemon-journey-progression/blob/main/docs/how-it-works.md): regions, gyms, the Trainer Card, tiers, rarity, spawning, wild levels, the level cap, configuration, datapacks and commands.
- [Changelog](https://github.com/Lucalaure/cobblemon-journey-progression/blob/main/CHANGELOG.md)
- [Source code](https://github.com/Lucalaure/cobblemon-journey-progression)

## License and credits

CJP is under the MIT License; feel free to include it in modpacks.

- Based on Ultimate Cobblemon Progression by ppVon (MIT).
- Gym buildings adapted from Radical Gyms & Structures by JayOnline (MIT).
- Trainers and battles by Radical Cobblemon Trainers by HDainester. The built-in leagues adapt some of its trainer, spawn and loot files, which stay under its license (LGPL-3.0).
- Kanto's wild trainer teams come from pret's FireRed decompilation.
