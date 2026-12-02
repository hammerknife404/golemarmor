# How It Works

## Stats: permanent attribute modifiers

Armor, toughness and bonus health are permanent attribute modifiers with fixed IDs, applied whenever a golem joins the world (spawns or its chunk loads):

| Modifier ID | Attribute | Golem |
|---|---|---|
| `golemarmor:golem_armor` | Armor | Iron |
| `golemarmor:golem_toughness` | Armor toughness | Iron |
| `golemarmor:golem_health` | Max health | Iron |
| `golemarmor:snow_golem_armor` | Armor | Snow |
| `golemarmor:snow_golem_toughness` | Armor toughness | Snow |

Applying one is idempotent. The same value does nothing, a changed value replaces it, and `0` removes it. Base values aren't touched, because those are saved in each golem's data and a changed default would never reach golems that already exist.

## Immunities: live event checks

Immunities are checked as damage and effects come in, and nothing is saved on the golem:

- Damage immunities cancel matching incoming damage (fire tag, magma, cactus, berry bush, freezing, drowning for snow golems).
- Poison immunity blocks the effect from being applied at all.
- Afterburn: each tick a burning golem isn't standing in fire or lava, its fire is put out.
- Powder snow: an iron golem's freeze counter is reset every tick, so it never freezes or shakes.

## Creeper hunting

Vanilla golems are hard-coded to ignore creepers. The mod adds its own target goal at the same priority as the vanilla monster-targeting goal. It re-checks the config and the villager radius every time it evaluates, so golems drop a creeper as soon as a villager comes into range or the option is turned off.

## Upgrading

| From | What happens |
|---|---|
| 1.7.0 or older | The flat config layout is moved into sections automatically on first launch. Custom values are kept. |
| 1.4.0 or older | `noLingeringFire` was replaced by `fire`. The old key is dropped and `fire` starts at `NO_AFTERBURN`. If you had `noLingeringFire = false`, set `fire = "OFF"`. |

## Uninstalling

Immunities stop as soon as the mod is removed, but the saved stat modifiers keep applying. To strip them first:

1. Set iron golem `armor`, `toughness`, `bonusHealth` and snow golem `armor`, `toughness` to `0`.
   - Or set only `playerCreatedOnly = true` to strip village golems and keep player-built ones buffed.
2. Load every area with affected golems once.
3. Remove the jar.

Or, after uninstalling, remove a modifier from one golem at a time with `/attribute` (1.21.1 attribute names):

```mcfunction
/attribute @e[type=iron_golem,limit=1,sort=nearest] minecraft:generic.armor modifier remove golemarmor:golem_armor
```
