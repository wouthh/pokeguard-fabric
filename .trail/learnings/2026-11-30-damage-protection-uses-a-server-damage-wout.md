---
title: "Damage protection uses a server damage event with optional tags, not invulnerable flags or Cobblemon settings"
author: Wout
date: 2026-11-30
branch: docs/design-learning
id: l-700f0f89
scope: repo
status: active
src: agent
touches:
  - build.gradle
  - src/main/java/io/github/wouthh/pokeguard/PokeGuard.java
  - src/gametest/java/io/github/wouthh/pokeguard/test/PokeGuardGameTest.java
---

## Decided
- Protection is one Fabric `ServerLivingEntityEvents.ALLOW_DAMAGE` listener in `PokeGuard.onInitialize`. It fires on the server inside the living-entity damage method, after the vanilla invulnerability/client/dead checks and before cooldown or health changes, for every damage source. So a cancelled hit sets no hurt cooldown and syncs no health.
- Which entities count lives only in the two `pokeguard:protected` tags (entity types, villager professions), every foreign entry `"required": false`, so the jar depends on no Pokémon mod and servers can extend it with a data pack.
- `#minecraft:bypasses_invulnerability` (/kill, void) always goes through so stuck entities can be removed.
- `PokeGuard.isProtected` limits profession protection to real `Villager` entities: zombie villagers keep their profession data and must stay killable.

## Tried and ruled out
- Cobblemon's `playerDamagePokemon=false`: covers only player hits on Pokémon, not trainers, NPCs, mobs or environmental damage.
- Radical Cobblemon Trainers server config: has no invulnerability option.
- A data pack that keeps `Invulnerable:1b` set each tick: rewriting a Cobblemon Pokémon entity's NBT reloads the whole Pokémon (risky for sent-out party Pokémon) and costs a scan every tick.
- Cobblemon's own NPC `isInvulnerable` class flag: only covers `cobblemon:npc`, which most packs barely use; trainers and shopkeepers come from other mods.

## Watch out
- Battles still work because Cobblemon (1.8.x) faints Pokémon with setHealth/discard and raid dens manage their bosses with setHealth/discard/setInvulnerable, none of which is damage. Re-check that after a major Cobblemon version before claiming battles are unaffected.
- CobbleDollars' merchant implements the villager-data interface but is not a Villager, so it needs its entity-type tag entry; the profession entry only covers villagers given that job.
- Lightning still converts a protected villager into a witch: conversion is not damage.
- On 1.21.1, Loom's `fabricApi.configureTests` in `build.gradle` needs `enableClientGameTests = false` (the client game-test API starts at 1.21.4).

In the code: `src/main/java/io/github/wouthh/pokeguard/PokeGuard.java`, `src/main/resources/data/pokeguard/tags/`, `src/gametest/java/io/github/wouthh/pokeguard/test/PokeGuardGameTest.java`, `build.gradle`. Entity and profession IDs were read from the mods' jars (Cobblemon 1.8.4, RCT 0.19.2-beta, CobbleDollars 2.0.0 Beta 5.1, TM Craft 1.4.19, LumyMon 0.6.6). Game tests use `minecraft:pig` and `minecraft:cleric` as stand-ins via test-only tag files.
