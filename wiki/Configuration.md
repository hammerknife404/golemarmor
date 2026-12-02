# Configuration

The config file is `config/golemarmor-common.toml`, created on first launch. In game, open **Mods → Iron Golem Armor → Config**. The screen groups options into the same sections as the file, with mouse-over help on each option. On a dedicated server only the server's copy counts.

## Iron golems — `[ironGolems]`

| Option | Default | Range | Description |
|---|---|---|---|
| `playerCreatedOnly` | `false` | true / false | Only buff player-built golems. Village and villager-summoned golems stay vanilla. |

### `[ironGolems.stats]`

| Option | Default | Range | Description |
|---|---|---|---|
| `armor` | `15.0` | 0 – 30 | Armor points added. 15 = full iron set. |
| `toughness` | `8.0` | 0 – 20 | Armor toughness added. 8 = full diamond, 12 = full netherite. |
| `bonusHealth` | `0.0` | 0 – 924 | Extra max health on top of vanilla's 100. Vanilla caps max health at 1024. |

### `[ironGolems.immunities]`

| Option | Default | Values | Description |
|---|---|---|---|
| `fire` | `NO_AFTERBURN` | `OFF` / `NO_AFTERBURN` / `FULL` | See [Fire resistance modes](#fire-resistance-modes). |
| `poison` | `true` | true / false | Can't be poisoned. Turning it on cures golems that already are. |
| `magma` | `true` | true / false | No damage from standing on magma blocks. |
| `plants` | `true` | true / false | No damage from cactus or sweet berry bushes. |
| `freezing` | `true` | true / false | Don't freeze in powder snow. |

Vanilla iron golems already ignore drowning and fall damage.

### `[ironGolems.creepers]`

| Option | Default | Range | Description |
|---|---|---|---|
| `attack` | `false` | true / false | Golems attack creepers, which vanilla golems ignore. |
| `villagerSafetyRadius` | `8.0` | 0 – 32 | Leave a creeper alone while a villager or wandering trader is within this many blocks of it, and back off if one walks into range mid-fight. Doubled for charged creepers. `0` = always attack. |

A creeper blast hurts out to 6 blocks, 12 when charged, so the default 8 (16 charged) covers both with margin.

## Snow golems — `[snowGolems]`

| Option | Default | Range | Description |
|---|---|---|---|
| `snowTrails` | `true` | true / false | Leave snow layers while walking, like vanilla. Still needs the `mobGriefing` gamerule. `false` = never. |

### `[snowGolems.stats]`

| Option | Default | Range | Description |
|---|---|---|---|
| `armor` | `1.0` | 0 – 30 | Armor points added. `0` = vanilla. |
| `toughness` | `0.0` | 0 – 20 | Armor toughness added. |

### `[snowGolems.immunities]`

| Option | Default | Values | Description |
|---|---|---|---|
| `water` | `true` | true / false | No damage from rain or water. |
| `fire` | `NO_AFTERBURN` | `OFF` / `NO_AFTERBURN` / `FULL` | Same modes as iron golems. `FULL` also stops melting in hot biomes. |
| `poison` | `true` | true / false | Can't be poisoned. Turning it on cures golems that already are. |
| `magma` | `true` | true / false | No damage from standing on magma blocks. |
| `plants` | `true` | true / false | No damage from cactus or sweet berry bushes. |

### `[snowGolems.snowballs]`

| Option | Default | Range | Description |
|---|---|---|---|
| `yellowChance` | `0.1` | 0 – 1 | Chance per throw of a yellow snowball: poison and nausea for 5 seconds. |
| `rockChance` | `0.1` | 0 – 1 | Chance per throw of a rock snowball: 1 damage and extra knockback. |

Yellow is rolled first. If the two chances add up to more than 1, rock only gets what's left. Details on [Snow Golems](Snow-Golems).

## Fire resistance modes

| Mode | In fire / lava | After leaving it |
|---|---|---|
| `OFF` | Vanilla damage | Keeps burning (vanilla) |
| `NO_AFTERBURN` | Vanilla damage | Fire goes out immediately |
| `FULL` | No damage from fire, lava, burning, magma or fireballs | Fire goes out immediately |

`FULL` uses the same damage tag as the vanilla Fire Resistance potion, so it blocks magma damage even with the `magma` option off. It breaks lava and fire iron farms; see [Iron Farms](Iron-Farms).

## Live reload

Saving the file while a world is running updates every loaded golem right away. Golems in unloaded chunks update the next time they load.

- Raising `bonusHealth` heals golems by the increase. Lowering it clamps health to the new max.
- Turning on `playerCreatedOnly` strips buffs and immunities from golems that no longer qualify.
- Turning on a `poison` immunity cures golems that are already poisoned.
- Creeper hunting re-checks the config every target tick, so toggling `attack` takes effect mid-fight.

## Example

```toml
[ironGolems]
    playerCreatedOnly = false

    [ironGolems.stats]
        armor = 15.0
        toughness = 8.0
        bonusHealth = 0.0

    [ironGolems.immunities]
        fire = "NO_AFTERBURN"
        poison = true
        magma = true
        plants = true
        freezing = true

    [ironGolems.creepers]
        attack = false
        villagerSafetyRadius = 8.0

[snowGolems]
    snowTrails = true

    [snowGolems.stats]
        armor = 1.0
        toughness = 0.0

    [snowGolems.immunities]
        water = true
        fire = "NO_AFTERBURN"
        poison = true
        magma = true
        plants = true

    [snowGolems.snowballs]
        yellowChance = 0.1
        rockChance = 0.1
```
