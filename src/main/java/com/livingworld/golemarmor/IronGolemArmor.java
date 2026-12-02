package com.livingworld.golemarmor;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

/**
 * Gives vanilla Iron Golems armor, armor toughness and optional bonus health,
 * plus optional resistance to fire and immunities to poison, magma blocks, plants and freezing,
 * and can make them attack creepers. Snow Golems get their own armor, immunities, a snow trail
 * toggle and a chance to throw yellow (poison and nausea) or rock-filled (damage and knockback) snowballs.
 *
 * Uses permanent attribute modifiers applied on EntityJoinLevelEvent instead of
 * EntityAttributeModificationEvent, because attribute base values are saved in each
 * entity's NBT: golems that already exist in a world would keep their old base values
 * and never pick up a changed default. A modifier with a fixed ID is applied
 * idempotently, so existing golems get patched the next time their chunk loads.
 * Editing the config file while a world is running re-applies to every loaded golem.
 */
@Mod(IronGolemArmor.MOD_ID)
public class IronGolemArmor {
    public static final String MOD_ID = "golemarmor";
    static final Logger LOGGER = LogUtils.getLogger();

    public IronGolemArmor(IEventBus modBus, ModContainer container) {
        // Must run before the config file is loaded, so the loader sees the sectioned layout.
        Config.migrateFlatLayout();
        container.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        modBus.addListener(GolemEvents::onConfigReload);
    }
}
