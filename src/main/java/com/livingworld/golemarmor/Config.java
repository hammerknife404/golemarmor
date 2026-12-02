package com.livingworld.golemarmor;

import static com.livingworld.golemarmor.IronGolemArmor.LOGGER;
import static com.livingworld.golemarmor.IronGolemArmor.MOD_ID;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.toml.TomlFormat;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Options are grouped into sections so the in-game config screen shows them as sub-menus.
 * Every entry and section has an explicit translation key, so its label and mouse-over
 * text come from the lang file (key and key + ".tooltip"); the comments only document the TOML file.
 */
public final class Config {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.DoubleValue ARMOR;
    public static final ModConfigSpec.DoubleValue TOUGHNESS;
    public static final ModConfigSpec.DoubleValue BONUS_HEALTH;
    public static final ModConfigSpec.BooleanValue PLAYER_CREATED_ONLY;
    public static final ModConfigSpec.BooleanValue POISON_IMMUNITY;
    public static final ModConfigSpec.EnumValue<FireResistance> FIRE_RESISTANCE;
    public static final ModConfigSpec.BooleanValue MAGMA_IMMUNITY;
    public static final ModConfigSpec.BooleanValue PLANT_IMMUNITY;
    public static final ModConfigSpec.BooleanValue FREEZE_IMMUNITY;
    public static final ModConfigSpec.BooleanValue ATTACK_CREEPERS;
    public static final ModConfigSpec.DoubleValue CREEPER_VILLAGER_RADIUS;
    public static final ModConfigSpec.BooleanValue SNOW_TRAILS;
    public static final ModConfigSpec.DoubleValue SNOW_ARMOR;
    public static final ModConfigSpec.DoubleValue SNOW_TOUGHNESS;
    public static final ModConfigSpec.BooleanValue SNOW_WATER_IMMUNITY;
    public static final ModConfigSpec.EnumValue<FireResistance> SNOW_FIRE_RESISTANCE;
    public static final ModConfigSpec.BooleanValue SNOW_MAGMA_IMMUNITY;
    public static final ModConfigSpec.BooleanValue SNOW_PLANT_IMMUNITY;
    public static final ModConfigSpec.BooleanValue SNOW_POISON_IMMUNITY;
    public static final ModConfigSpec.DoubleValue YELLOW_SNOWBALL_CHANCE;
    public static final ModConfigSpec.DoubleValue ROCK_SNOWBALL_CHANCE;

    private Config() {}

    private static String tr(String path) {
        return MOD_ID + ".configuration." + path;
    }

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();

        b.comment("Iron golem settings.").translation(tr("ironGolems")).push("ironGolems");
        PLAYER_CREATED_ONLY = b.comment("If true, only player-built golems are buffed; village golems stay vanilla.")
                .translation(tr("ironGolems.playerCreatedOnly"))
                .define("playerCreatedOnly", false);

        b.comment("Armor, toughness and health.").translation(tr("ironGolems.stats")).push("stats");
        ARMOR = b.comment("Armor points added. 15 = full vanilla iron set.")
                .translation(tr("ironGolems.stats.armor"))
                .defineInRange("armor", 15.0, 0.0, 30.0);
        TOUGHNESS = b.comment("Armor toughness added. 8 = full diamond set, 12 = full netherite set.")
                .translation(tr("ironGolems.stats.toughness"))
                .defineInRange("toughness", 8.0, 0.0, 20.0);
        BONUS_HEALTH = b.comment("Extra max health added to the vanilla 100. Max 924 (vanilla caps max health at 1024).")
                .translation(tr("ironGolems.stats.bonusHealth"))
                .defineInRange("bonusHealth", 0.0, 0.0, 924.0);
        b.pop();

        b.comment("Environmental immunities.").translation(tr("ironGolems.immunities")).push("immunities");
        FIRE_RESISTANCE = b.comment("OFF: vanilla.",
                        "NO_AFTERBURN: stop burning as soon as they leave fire or lava, but still take damage while in it.",
                        "FULL: like the Fire Resistance potion, no damage from fire, lava, burning, magma or fireballs.",
                        "FULL stops lava-based iron farms from killing golems.")
                .translation(tr("ironGolems.immunities.fire"))
                .defineEnum("fire", FireResistance.NO_AFTERBURN);
        POISON_IMMUNITY = b.comment("If true, golems can't be poisoned.")
                .translation(tr("ironGolems.immunities.poison"))
                .define("poison", true);
        MAGMA_IMMUNITY = b.comment("If true, no damage from standing on magma blocks.")
                .translation(tr("ironGolems.immunities.magma"))
                .define("magma", true);
        PLANT_IMMUNITY = b.comment("If true, no damage from cactus or sweet berry bushes.")
                .translation(tr("ironGolems.immunities.plants"))
                .define("plants", true);
        FREEZE_IMMUNITY = b.comment("If true, golems don't freeze in powder snow.")
                .translation(tr("ironGolems.immunities.freezing"))
                .define("freezing", true);
        b.pop();

        b.comment("Creeper hunting.").translation(tr("ironGolems.creepers")).push("creepers");
        ATTACK_CREEPERS = b.comment("If true, golems attack creepers. Vanilla golems ignore them.")
                .translation(tr("ironGolems.creepers.attack"))
                .define("attack", false);
        CREEPER_VILLAGER_RADIUS = b.comment("Leave a creeper alone while a villager or wandering trader is within this many blocks of it,",
                        "and back off if one walks into range mid-fight. Doubled for charged creepers. 0 = always attack.",
                        "A creeper explosion hurts out to 6 blocks, 12 when charged.")
                .translation(tr("ironGolems.creepers.villagerSafetyRadius"))
                .defineInRange("villagerSafetyRadius", 8.0, 0.0, 32.0);
        b.pop();
        b.pop();

        b.comment("Snow golem settings.").translation(tr("snowGolems")).push("snowGolems");
        SNOW_TRAILS = b.comment("If true, snow golems leave snow layers as they walk (vanilla; also needs the mobGriefing gamerule).",
                        "If false, they never leave trails.")
                .translation(tr("snowGolems.snowTrails"))
                .define("snowTrails", true);

        b.comment("Armor and toughness.").translation(tr("snowGolems.stats")).push("stats");
        SNOW_ARMOR = b.comment("Armor points added. 0 = vanilla.")
                .translation(tr("snowGolems.stats.armor"))
                .defineInRange("armor", 1.0, 0.0, 30.0);
        SNOW_TOUGHNESS = b.comment("Armor toughness added.")
                .translation(tr("snowGolems.stats.toughness"))
                .defineInRange("toughness", 0.0, 0.0, 20.0);
        b.pop();

        b.comment("Environmental immunities.").translation(tr("snowGolems.immunities")).push("immunities");
        SNOW_WATER_IMMUNITY = b.comment("If true, no damage from rain or water.")
                .translation(tr("snowGolems.immunities.water"))
                .define("water", true);
        SNOW_FIRE_RESISTANCE = b.comment("Same modes as the iron golem fire option. FULL also stops snow golems melting in hot biomes.")
                .translation(tr("snowGolems.immunities.fire"))
                .defineEnum("fire", FireResistance.NO_AFTERBURN);
        SNOW_POISON_IMMUNITY = b.comment("If true, snow golems can't be poisoned.")
                .translation(tr("snowGolems.immunities.poison"))
                .define("poison", true);
        SNOW_MAGMA_IMMUNITY = b.comment("If true, no damage from standing on magma blocks.")
                .translation(tr("snowGolems.immunities.magma"))
                .define("magma", true);
        SNOW_PLANT_IMMUNITY = b.comment("If true, no damage from cactus or sweet berry bushes.")
                .translation(tr("snowGolems.immunities.plants"))
                .define("plants", true);
        b.pop();

        b.comment("Special snowballs.").translation(tr("snowGolems.snowballs")).push("snowballs");
        YELLOW_SNOWBALL_CHANCE = b.comment("Chance per throw of a yellow snowball: poison and nausea for 5 seconds. 0 = never.")
                .translation(tr("snowGolems.snowballs.yellowChance"))
                .defineInRange("yellowChance", 0.1, 0.0, 1.0);
        ROCK_SNOWBALL_CHANCE = b.comment("Chance per throw of a rock-filled snowball: 1 damage and extra knockback. 0 = never.",
                        "Yellow is rolled first, so if the two chances add up to more than 1, rock only gets the leftover share.")
                .translation(tr("snowGolems.snowballs.rockChance"))
                .defineInRange("rockChance", 0.1, 0.0, 1.0);
        b.pop();
        b.pop();

        SPEC = b.build();
    }

    /** Flat keys used up to 1.7.0, and where each now lives. */
    private static final Map<String, String> FLAT_KEYS = Map.ofEntries(
            Map.entry("armor", "ironGolems.stats.armor"),
            Map.entry("toughness", "ironGolems.stats.toughness"),
            Map.entry("bonusHealth", "ironGolems.stats.bonusHealth"),
            Map.entry("playerCreatedOnly", "ironGolems.playerCreatedOnly"),
            Map.entry("poisonImmunity", "ironGolems.immunities.poison"),
            Map.entry("fireResistance", "ironGolems.immunities.fire"),
            Map.entry("magmaImmunity", "ironGolems.immunities.magma"),
            Map.entry("plantImmunity", "ironGolems.immunities.plants"),
            Map.entry("freezeImmunity", "ironGolems.immunities.freezing"),
            Map.entry("attackCreepers", "ironGolems.creepers.attack"),
            Map.entry("creeperVillagerRadius", "ironGolems.creepers.villagerSafetyRadius"),
            Map.entry("snowArmor", "snowGolems.stats.armor"),
            Map.entry("snowToughness", "snowGolems.stats.toughness"),
            Map.entry("snowWaterImmunity", "snowGolems.immunities.water"),
            Map.entry("snowFireResistance", "snowGolems.immunities.fire"),
            Map.entry("snowMagmaImmunity", "snowGolems.immunities.magma"),
            Map.entry("snowPlantImmunity", "snowGolems.immunities.plants"),
            Map.entry("snowPoisonImmunity", "snowGolems.immunities.poison"),
            Map.entry("yellowSnowballChance", "snowGolems.snowballs.yellowChance"),
            Map.entry("rockSnowballChance", "snowGolems.snowballs.rockChance"));

    /**
     * Moves values from the flat layout (1.7.0 and older) into the sections, so upgrading keeps
     * custom settings. Without this the loader would drop the old keys and reset everything to
     * defaults. Best effort: on any error the file is left alone and the loader resets it as usual.
     */
    static void migrateFlatLayout() {
        Path file = FMLPaths.CONFIGDIR.get().resolve(MOD_ID + "-common.toml");
        if (!Files.isRegularFile(file)) return;
        try (CommentedFileConfig config = CommentedFileConfig.builder(file, TomlFormat.instance()).build()) {
            config.load();
            boolean changed = false;
            for (Map.Entry<String, String> key : FLAT_KEYS.entrySet()) {
                if (!config.contains(key.getKey())) continue;
                Object value = config.remove(key.getKey());
                if (!config.contains(key.getValue())) config.set(key.getValue(), value);
                changed = true;
            }
            if (changed) {
                config.save();
                LOGGER.info("Moved {} settings into the sectioned config layout", MOD_ID);
            }
        } catch (Exception e) {
            LOGGER.warn("Couldn't migrate {}; old settings will reset to defaults", file, e);
        }
    }
}
