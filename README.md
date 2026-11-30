# PokeGuard

A small server-side Fabric mod for Minecraft 1.21.1 that makes Pokémon, trainers and Pokémon NPCs immune to
damage. Players can't kill them with a sword, mobs can't hurt them, and fire, lava, berry bushes, falls and
explosions do nothing to them.

It was made for the COBBLEVERSE modpack but works with any Cobblemon setup. It doesn't depend on Cobblemon or any
other Pokémon mod: the protected entities are listed in data-pack tags, and every entry is optional.

## What it protects

Entity types (tag `pokeguard:protected`, registry `entity_type`):

| Entity type | Mod | What it is |
|---|---|---|
| `cobblemon:pokemon` | Cobblemon | Every Pokémon: wild, sent out, pastured, raid bosses |
| `cobblemon:npc` | Cobblemon | Cobblemon NPCs |
| `rctmod:trainer` | Radical Cobblemon Trainers | Trainers, including gym leaders in packs that use them |
| `rctmod:trainer_association` | Radical Cobblemon Trainers | Trainer association NPCs |
| `cobbledollars:cobble_merchant` | CobbleDollars | Shopkeepers |

Villagers whose profession is in tag `pokeguard:protected` (registry `villager_profession`):

| Profession | Mod |
|---|---|
| `cobblemon:nurse` | Cobblemon |
| `cobbledollars:cobble_merchant` | CobbleDollars |
| `tmcraft:movetutor`, `tmcraft:pokemonbreeder` | TM Craft |
| `lumymon:kanto_cartographer`, `lumymon:johto_cartographer`, `lumymon:hoenn_cartographer`, `lumymon:sinnoh_cartographer` | LumyMon |

Mods that aren't installed are skipped. Villagers with vanilla professions, zombie villagers, wandering traders
and players are not protected.

Two kinds of damage still apply to protected entities, so a stuck one can always be removed: `/kill` and falling
out of the world (the vanilla `#minecraft:bypasses_invulnerability` damage type tag).

## Installing

PokeGuard needs Minecraft 1.21.1, Fabric Loader and [Fabric API](https://modrinth.com/mod/fabric-api).

Download `pokeguard-<version>.jar` from the [releases page](https://github.com/wouthh/pokeguard-fabric/releases), or
build it yourself (see below). Put it in the `mods` folder:

- **Dedicated server:** on the server only. Players can join with or without it.
- **Singleplayer:** in your client's `mods` folder (singleplayer runs its own server).

There is nothing to configure and no commands. Removing the jar removes the protection; it saves nothing into
the world.

## Changing what is protected

Both lists are ordinary tags, so a data pack can add to them. For example, to also protect `examplemod:guide`
and villagers with the `examplemod:ranger` profession:

```text
my-pack/
├── pack.mcmeta
└── data/pokeguard/tags/
    ├── entity_type/protected.json          {"values": [{"id": "examplemod:guide", "required": false}]}
    └── villager_profession/protected.json  {"values": [{"id": "examplemod:ranger", "required": false}]}
```

Use `"replace": true` in a tag file to replace the built-in list instead of adding to it. For a 1.21.1 data pack,
`pack.mcmeta` needs `"pack_format": 48`. `/reload` applies the change.

## What to expect in game

These follow from how the mods work; check them on your own pack.

- **Not affected:**
  - Catching: a Poké Ball hit isn't damage.
  - Battles: a Pokémon that faints in battle has its health set directly; it doesn't take damage.
  - Cobblemon raid dens set and remove their bosses themselves.
- **Trainers can't be killed,** so killing a Radical Cobblemon Trainers trainer no longer ends a battle.
- **Ridden Pokémon take no fall or suffocation damage.** The rider still does.
- **Protected entities drop nothing,** because they can't die, not even for players in creative mode.
- **Mobs that attack a Pokémon or NPC do nothing to it.** Mods where Pokémon fight hostile mobs will find the
  Pokémon unkillable.
- **Some things still happen:**
  - Fire still shows on a burning Pokémon, but does no damage.
  - Explosions still push protected entities.
  - Lightning still turns a protected villager into a witch, because that conversion isn't damage.

## Building from source

You need a JDK, version 21 or newer, such as [Eclipse Temurin](https://adoptium.net/) or the one from your
package manager. Gradle comes with the repository through the wrapper.

```bash
git clone https://github.com/wouthh/pokeguard-fabric.git
cd pokeguard-fabric
./gradlew build
```

On Windows, use `gradlew.bat build`.

- The mod jar ends up in `build/libs/pokeguard-<version>.jar`.
- The first build downloads Gradle, Minecraft and Fabric, which takes a few minutes. Later builds take under half
  a minute.
- `build` also runs the game tests: it starts a headless Minecraft server and checks the damage rules there.

Other useful tasks:

| Command | What it does |
|---|---|
| `./gradlew runGameTest` | Only the game tests |
| `./gradlew runServer` | A development server with the mod (files in `run/`) |
| `./gradlew runClient` | A development client with the mod |

Versions of Minecraft, Fabric Loader, Loom and Fabric API are in `gradle.properties`. The source uses Mojang's
official names for Minecraft classes.

### Tests

The game tests in `src/gametest` add `minecraft:pig` and the `minecraft:cleric` profession to the tags, so they
run without any Pokémon mod. They check that:

- a protected entity takes no damage from players (survival and creative), mobs, fire, lava, berry bushes,
  cactus, falling, drowning, suffocation, explosions or magic
- `/kill` and void damage still apply
- other entities, and villagers with other professions, still take damage

Loading the test server also proves that the shipped tags load when none of the Pokémon mods are installed.

### Porting to another Minecraft version

Change the versions in `gradle.properties`. Two Minecraft API changes are known after 1.21.1:

- 1.21.2 renamed `LivingEntity.hurt` to `hurtServer`. The tests use it.
- 1.21.5 made a villager's profession a registry holder. `PokeGuard.isProtected` uses it.

## License

[MIT](LICENSE). PokeGuard is a fan project. It is not affiliated with Nintendo, The Pokémon Company, Game Freak,
Mojang, Microsoft or the Cobblemon team.
