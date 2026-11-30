# PokeGuard agent guide

Policy: `implementation-review-loop-v1`.

## Purpose

PokeGuard is a server-side Fabric mod for Minecraft 1.21.1 that makes Pokémon, trainers and Pokémon NPCs immune to
damage. It is published for anyone running a Cobblemon server or singleplayer world. `README.md` is the user
documentation; keep it in step with behaviour changes.

## Repository map

- `src/main/java/io/github/wouthh/pokeguard/PokeGuard.java`: the whole mod. It registers one Fabric API
  `ServerLivingEntityEvents.ALLOW_DAMAGE` listener.
- `src/main/resources/data/pokeguard/tags/`: the shipped lists.
  - `entity_type/protected.json`: protected entity types.
  - `villager_profession/protected.json`: protected villager professions.
- `src/main/resources/fabric.mod.json`: mod metadata. `${version}` comes from `gradle.properties`.
- `src/gametest/`: a separate test mod with Fabric game tests and test-only tag entries (`minecraft:pig`,
  `minecraft:cleric`).
- `build.gradle`, `settings.gradle`, `gradle.properties`: Loom (`fabric-loom-remap`) build with Mojang official
  mappings. Versions live only in `gradle.properties`.
- `gradlew`, `gradlew.bat`, `gradle/wrapper/`: the Gradle wrapper. Its jar matches Gradle's published checksum and
  `distributionSha256Sum` pins the distribution; replace them only with `./gradlew wrapper`, then check both.
- `.prloop.json`: gate and merge method for the PR review loop.
- `.trail/learnings/`: design decisions and ruled-out approaches from past sessions (plain markdown). Read
  them before changing the damage hook or the tags.

Generated and per-clone output (`build/`, `run/`, `.gradle/`, `/graft/`) is ignored; never commit it.

## Architecture and invariants

- Server-side only. The listener runs on the dedicated or integrated server. Clients joining a server don't need
  the mod, and nothing may require them to: no networking, no client classes, no registry additions.
- No compile or runtime dependency on Cobblemon or any other Pokémon mod. Their entities are named only in the tags.
  Every tag entry for another mod uses `"required": false`, so the tags load without that mod.
- Damage types in `#minecraft:bypasses_invulnerability` (`/kill`, out of world) must always go through, so a stuck
  entity can be removed.
- The profession check applies only to `Villager`, never to other `VillagerDataHolder` entities such as zombie
  villagers, which must stay killable.
- No config file, commands or saved data. The tags are the configuration; servers extend them with data packs.

## Protected state

There are no secrets, credentials or user data in this repository. Never commit built jars, `run/` contents or logs.
Preserve uncommitted work in a checkout; never reset, stash or clean to fit a workflow.

## Change boundaries

Ordinary work: tag entries for more Pokémon-mod entities or professions, bug fixes, tests, docs and version bumps.
These need the owner's approval first: a client-side part, a config file or command, a dependency on another mod,
protecting players or vanilla mobs by default, or support for another Minecraft version.

## Validation

```text
Focused check: ./gradlew runGameTest
Full local gate: ./gradlew build --no-daemon
```

The gate compiles the mod, builds the jar and runs the game tests on a headless Minecraft server. It needs JDK 21 or
newer and network access on the first run. Measured on 2026-11-30 with a warm Gradle cache, on 16 E-cores: 22 s
wall, about 4.3 cores average, 2 GB peak memory. The first run downloads Gradle, Minecraft and Fabric (about 5
minutes). The game tests prove the damage rules with vanilla stand-ins. Only a game with the Pokémon mods installed
proves the real entity IDs; check them against the mods' jars when adding tag entries.

`[main/ERROR] Failed to load properties from file: server.properties` in the game-test output is expected: the
test server starts in a fresh `run/` folder.

## Delivery

Work on a feature branch from `main` with normal commits and a ready PR. The review loop uses `prloop` with
`.prloop.json` (light gate, rebase merge). Merge by rebase only; never squash or merge-commit. Commits carry no
co-author or generated-by trailers.

Releases need the owner's go-ahead. Bump `version` in `gradle.properties` through a normal PR. After it merges,
build the jar from that `main` commit and publish it with
`gh release create v<version> build/libs/pokeguard-<version>.jar --target <commit>`, putting the jar's SHA-512 in
the notes. The build is reproducible: building the same commit gives a byte-identical jar.

## Code Review Rules

- Anything that runs on the client or must be installed on clients, or that adds a hard dependency on another mod,
  is a blocking finding.
- A change that lets `/kill` or void damage be cancelled, or that protects entities outside the tags, is a
  blocking finding; protection must stay data-driven.
- Judge commit identity only from the hosting record of the exact PR commit, never from commits created inside the
  review environment.
