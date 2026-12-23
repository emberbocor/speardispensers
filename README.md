# Spear Dispensers

Turn vanilla dispensers into spear traps: a dispenser holding a spear jabs the mob in front of it instead of throwing the spear.

With Spear Dispensers, a spear in a dispenser stays in the dispenser. Every redstone pulse thrusts it out of the front face, hits the nearest creature within two blocks with the same jab a player makes, and pulls it back in. Enchantments, durability, Looting drops and experience all work as if a player held the spear.

Available for NeoForge, Forge and Fabric.

## Features

- **A jab, not a throw.** The spear never leaves the dispenser; one pulse is one jab.
- **Vanilla jab damage.** Each spear tier deals the damage of a vanilla jab, without a charge.
- **Enchantments apply.** Sharpness, Smite, Bane of Arthropods, Fire Aspect, Knockback and Looting work as in a player's hand.
- **Counts as a player kill.** Mobs killed by a jab drop their player-only loot and experience.
- **Durability.** Each jab that hits costs durability, Unbreaking applies, and a worn-out spear breaks with the vanilla break sound.
- **Mending.** Experience orbs near the dispenser repair the damaged Mending spears inside it.
- **Seen and heard by vanilla clients.** The spear visibly pokes out of the dispenser and back, with the vanilla spear sounds.

There is no config file.

## How it works

Put a spear in a **vanilla dispenser** and give it a redstone pulse. All six facing directions work, including up and down. As in vanilla, the dispenser picks one non-empty slot at random: if that slot holds a spear, the dispenser jabs; any other item does what it does in a vanilla dispenser. One spear is enough. The jab rate follows the redstone circuit, with no attack cooldown on top.

- **Spears.** Every item in the `#minecraft:spears` item tag: the seven vanilla spears, and spears from other mods that add them to the tag.
- **Reach.** The jab hits the first creature in the space directly in front of the dispenser, otherwise the first one in the space behind it. A block with a collision shape in the first space stops the spear from reaching the second.
- **One target.** Each jab hits one creature, the one closest to the dispenser.
- **Targets.** All living creatures, players included. Armor stands and spectators are never hit. Players are hit only where the server allows PvP (the `pvp` game rule).
- **Knockback.** As in vanilla, knockback pushes horizontally away from the dispenser. A dispenser facing up or down hits without pushing the target sideways.
- **Nothing in front.** The dispenser still jabs, with the animation and the sound, and the spear stays inside without losing durability.
- **Mending.** Every experience orb whose block is within two blocks of the dispenser in every direction (a 5x5x5 cube centered on it) repairs the damaged Mending spears in that dispenser, at the vanilla Mending rate. The dispenser checks each orb about once a second. Experience that is not needed stays an orb, orbs are left alone when no Mending spear needs repair, and players nearby still collect orbs normally.

The jab is made by a fake player named **Spear Dispenser**, which never joins the world:

- Death messages name it, for example "Steve was speared by Spear Dispenser".
- It earns no advancements, statistics or scoreboard kill points.
- Mobs that are hit cannot target it, and iron golems do not turn hostile when a villager is hit.
- The sparkle particles of an enchanted hit are not shown; damage particles and sounds are.

What stays vanilla:

- **Droppers** drop spears as usual.
- **Other items** in a dispenser keep their vanilla behavior.
- **Spears with their own dispenser behavior** from another mod, a data pack or a command keep that behavior.

## Requirements

| | NeoForge | Forge | Fabric |
|---|---|---|---|
| Minecraft | 26.4–26.4.1 | 26.4–26.4.1 | 26.4–26.4.1 |
| Java | 25 | 25 | 25 |
| Loader | NeoForge 26.4.0.0-beta or newer for your Minecraft version | Forge 67.0.0 (26.4) or 68.0.0 (26.4.1) or newer for that Minecraft version | Fabric Loader 0.19.3 or newer |
| Jar | `speardispensers-neoforge-26.4-26.4.1-<version>.jar` | `speardispensers-forge-26.4-26.4.1-<version>.jar` | `speardispensers-fabric-26.4-26.4.1-<version>.jar` |

On Minecraft 26.4–26.4.1, NeoForge and Forge are separate loaders that do not run each other's mods, so each has its own jar. Pick the jar that matches your game's loader.

The Fabric version does not need Fabric API.

### Client and server

Install the matching jar on the **server**. It adds no items, blocks, entities, sounds, network messages or registries; the spear animation uses the vanilla item display entity. Clients can join without Spear Dispensers:

- **NeoForge:** vanilla clients and NeoForge clients without the mod can join.
- **Forge:** vanilla clients and Forge clients without the mod can join. The mod is marked as server-only, so a Forge client without it still shows the server as compatible in the server list.
- **Fabric:** vanilla clients and Fabric clients without the mod can join.

In singleplayer, install it in your own game; the built-in server runs it.

## Compatibility

- Targets Minecraft 26.4–26.4.1. Use one matching loader jar at a time.
- **Placing Dispensers, Cauldron Dispenser and Ranching Dispensers:** a spear is not a block, a bucket, a bottle or animal food, so each mod handles only its own items and all of them work side by side. The mods do not depend on each other.
- Mods, data packs and commands that change the `dispense_behavior` of a spear: the jab only replaces the vanilla `minecraft:default` behavior, so any other behavior takes over completely.

## Building from source

Use JDK 25 and the included Gradle wrapper:

```
./gradlew build
```

Release jars are written to `neoforge/build/libs/`, `forge/build/libs/` and `fabric/build/libs/`. Use Fabric's ordinary jar from `fabric/build/libs/`; development jars are not release artifacts.

Development profiles use `runs/26.4/neoforge` for both NeoForge sides, and separate `runs/26.4/forge-client`, `forge-server`, `fabric-client` and `fabric-server` directories. These directories are ignored by Git.

## License

All Rights Reserved, copyright emberbocor. See [LICENSE](LICENSE).

The original NeoForged template notice is retained in [TEMPLATE_LICENSE.txt](TEMPLATE_LICENSE.txt).
