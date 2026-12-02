# Iron Farms

By default every iron golem is buffed, including the ones villagers summon. Most farms keep working, but some kill methods don't.

## Quick fix

If you only want player-built golems buffed:

```toml
[ironGolems]
    playerCreatedOnly = true
```

Village-spawned golems then stay fully vanilla, with no armor and no immunities, and every farm works as before.

## By kill method

| Kill method | Defaults | Breaks with | Notes |
|---|---|---|---|
| Lava blade at head height (constant contact) | Works, slower | `fire = "FULL"` | Armor roughly doubles survival time, so more golems are alive at once. |
| Brief lava/fire dip, then afterburn | **Broken** | `NO_AFTERBURN` (default) or `FULL` | Set `fire = "OFF"`. |
| Magma floor | **Broken** | `magma = true` (default) or `fire = "FULL"` | Set `magma = false` and keep `fire` below `FULL`. |
| Cramming | Works, slower with `bonusHealth` | — | Cramming ignores armor. Only `bonusHealth` slows it, so keep it low on servers with many farms. |
| Cactus | **Broken** | `plants = true` (default) | Set `plants = false`. |
| Player / mob melee, drowning, fall | Works | — | Golems ignore drowning and fall damage in vanilla anyway. |

## Creeper hunting

With `attack = true`, golems attack creepers. A farm that also collects creeper drops may lose them to golem kills. The villager safety radius keeps golems away from creepers near the farm's villagers, which also keeps the villagers out of the blast.
