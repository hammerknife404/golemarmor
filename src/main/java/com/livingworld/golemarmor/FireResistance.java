package com.livingworld.golemarmor;

import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.TranslatableEnum;

public enum FireResistance implements TranslatableEnum {
    OFF, NO_AFTERBURN, FULL;

    @Override
    public Component getTranslatedName() {
        return Component.translatable(IronGolemArmor.MOD_ID + ".configuration.fireResistance." + name().toLowerCase(Locale.ROOT));
    }
}
