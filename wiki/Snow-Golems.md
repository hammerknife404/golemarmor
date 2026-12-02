# Snow Golems

Snow golems get the same kind of buffs as iron golems, with their own options under `[snowGolems]` (see [Configuration](Configuration#snow-golems--snowgolems)). Snow golems are always player-built, so there's no player-built-only option for them.

## What changes

| | Vanilla | With the mod (defaults) |
|---|---|---|
| Armor | 0 | 1 |
| Rain and water | Damaged | Immune |
| Fire / lava | Burns until it goes out | Fire goes out on leaving it (`NO_AFTERBURN`) |
| Hot biomes (desert, Nether) | Melts | Melts; immune only with `fire = "FULL"` |
| Poison, magma, cactus, berry bushes | Damaged | Immune |
| Snow trail | Yes | Yes; `snowTrails = false` turns it off |
| Snowballs | Plain | 10% yellow, 10% rock, 80% plain |

## Special snowballs

Each snowball a snow golem throws is rolled once, when it's thrown.

| Snowball | Chance option | On hit |
|---|---|---|
| Yellow | `yellowChance` (0.1) | Poison and nausea for 5 seconds |
| Rock | `rockChance` (0.1) | 1 damage plus knockback (same push as a Punch I arrow, reduced by knockback resistance) |
| Plain | Whatever's left | Vanilla: no damage except 3 to blazes |

- Yellow is rolled first. With `yellowChance = 0.7` and `rockChance = 0.5`, rock only gets 0.3.
- Rock snowballs hitting a blaze deal 4 (vanilla's 3 plus the rock's 1).
- Snowballs from snow golems pass straight through other snow golems, so a group doesn't knock itself around.
- Snowballs saved in unloaded chunks keep their type when the chunk reloads.

## Textures and clients

The variants ride on vanilla items so the mod stays optional for clients:

| Variant | Underlying item | Mod-less client sees | Modded client sees |
|---|---|---|---|
| Yellow | Yellow dye + custom model data `4041701` | Yellow dye | Yellow snowball |
| Rock | Flint + custom model data `4041702` | Flint | Rock snowball |

Resource packs that override `minecraft:item/yellow_dye` or `minecraft:item/flint` may hide the snowball textures. To keep them, the pack's model needs the same `custom_model_data` overrides.
