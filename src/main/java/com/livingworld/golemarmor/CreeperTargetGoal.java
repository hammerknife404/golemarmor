package com.livingworld.golemarmor;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Creeper;

/**
 * Vanilla golems never target creepers: their monster goal filters them out, and
 * IronGolem.canAttackType rejects them, which fails any combat TargetingConditions.
 * Non-combat conditions skip that type check; the golem's melee goal attacks whatever it targets.
 */
final class CreeperTargetGoal extends NearestAttackableTargetGoal<Creeper> {
    private final IronGolem golem;

    CreeperTargetGoal(IronGolem golem) {
        super(golem, Creeper.class, 5, false, false, null);
        this.golem = golem;
        // Replaces the combat conditions super just built.
        this.targetConditions = TargetingConditions.forNonCombat()
                .range(this.getFollowDistance())
                .selector(target -> GolemEvents.canTargetCreeper(golem, (Creeper) target));
    }

    @Override
    public boolean canContinueToUse() {
        // Re-check so the golem backs off when a villager wanders close or the option is turned off.
        LivingEntity target = golem.getTarget();
        if (target instanceof Creeper creeper && !GolemEvents.canTargetCreeper(golem, creeper)) return false;
        return super.canContinueToUse();
    }
}
