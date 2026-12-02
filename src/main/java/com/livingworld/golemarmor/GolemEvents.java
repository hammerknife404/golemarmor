package com.livingworld.golemarmor;

import static com.livingworld.golemarmor.IronGolemArmor.MOD_ID;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityMobGriefingEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/** Game-bus handlers for both golem types and their snowballs. */
@EventBusSubscriber(modid = MOD_ID)
public final class GolemEvents {
    private GolemEvents() {}

    private static final ResourceLocation ARMOR_ID =
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "golem_armor");
    private static final ResourceLocation TOUGHNESS_ID =
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "golem_toughness");
    private static final ResourceLocation HEALTH_ID =
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "golem_health");
    private static final ResourceLocation SNOW_ARMOR_ID =
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "snow_golem_armor");
    private static final ResourceLocation SNOW_TOUGHNESS_ID =
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "snow_golem_toughness");
    /** Poison and nausea from a yellow snowball. */
    private static final int YELLOW_EFFECT_TICKS = 5 * 20;
    /** Extra knockback from a rock snowball, the same push as a Punch I arrow. */
    private static final double ROCK_KNOCKBACK = 0.6;
    /**
     * Snowball variants ride on vanilla items so the mod stays optional on clients:
     * no new registry entries means vanilla and mod-less clients can still join.
     * Those clients see plain flint or yellow dye in flight. Clients with the mod see the
     * snowball textures via custom_model_data overrides on the vanilla item models.
     * Values must match assets/minecraft/models/item/{flint,yellow_dye}.json.
     */
    private static final int YELLOW_SNOWBALL_MODEL = 4041701;
    private static final int ROCK_SNOWBALL_MODEL = 4041702;

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        if (event.getEntity() instanceof IronGolem golem) joinIronGolem(golem);
        else if (event.getEntity() instanceof SnowGolem golem) updateSnowGolem(golem);
        else if (event.getEntity() instanceof Snowball ball) rollSnowball(ball);
    }

    private static void joinIronGolem(IronGolem golem) {
        update(golem);
        // Goals aren't saved, so every golem instance needs one. Always added; it checks the config itself.
        if (golem.targetSelector.getAvailableGoals().stream()
                .noneMatch(w -> w.getGoal() instanceof CreeperTargetGoal)) {
            // Same priority as the vanilla golem's monster-targeting goal.
            golem.targetSelector.addGoal(3, new CreeperTargetGoal(golem));
        }
    }

    /** Snowballs thrown by snow golems get a variant here; the item they carry decides what they do on impact. */
    private static void rollSnowball(Snowball ball) {
        if (!(ball.getOwner() instanceof SnowGolem)) return;
        // Saved projectiles rejoin when their chunk loads with their item intact; don't reroll them.
        if (!ball.getItem().is(Items.SNOWBALL)) return;

        float roll = ball.getRandom().nextFloat();
        double yellowChance = Config.YELLOW_SNOWBALL_CHANCE.get();
        if (roll < yellowChance) {
            ball.setItem(variant(Items.YELLOW_DYE, YELLOW_SNOWBALL_MODEL));
        } else if (roll < yellowChance + Config.ROCK_SNOWBALL_CHANCE.get()) {
            ball.setItem(variant(Items.FLINT, ROCK_SNOWBALL_MODEL));
        }
    }

    @SubscribeEvent
    public static void onSnowballImpact(ProjectileImpactEvent event) {
        if (!(event.getProjectile() instanceof Snowball ball)) return;
        if (!(event.getRayTraceResult() instanceof EntityHitResult hit)) return;
        if (!(hit.getEntity() instanceof LivingEntity target)) return;

        // Snow golems' snowballs pass through other snow golems instead of hitting them.
        // Covers plain snowballs too, which vanilla lets knock back the golem they hit.
        if (target instanceof SnowGolem && ball.getOwner() instanceof SnowGolem) {
            event.setCanceled(true);
            return;
        }
        // The impact event also fires on the client; effects, damage and knockback are server-side only.
        if (ball.level().isClientSide()) return;

        ItemStack stack = ball.getItem();
        if (isVariant(stack, Items.FLINT, ROCK_SNOWBALL_MODEL)) {
            // Vanilla's own hit lands after this one and does 3 to blazes, which i-frames would cap
            // at this hit's damage. Deal vanilla's 3 plus the rock's 1 up front instead.
            float damage = target instanceof Blaze ? 4.0F : 1.0F;
            if (target.hurt(ball.damageSources().thrown(ball, ball.getOwner()), damage)) {
                // Pushed along the snowball's flight, scaled down by knockback resistance like arrows.
                double resistance = Math.max(0.0, 1.0 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
                Vec3 push = ball.getDeltaMovement().multiply(1.0, 0.0, 1.0).normalize().scale(ROCK_KNOCKBACK * resistance);
                if (push.lengthSqr() > 0.0) {
                    target.push(push.x, 0.1, push.z);
                    target.hurtMarked = true; // sync the new velocity to players
                }
            }
        } else if (isVariant(stack, Items.YELLOW_DYE, YELLOW_SNOWBALL_MODEL)) {
            target.addEffect(new MobEffectInstance(MobEffects.POISON, YELLOW_EFFECT_TICKS));
            target.addEffect(new MobEffectInstance(MobEffects.CONFUSION, YELLOW_EFFECT_TICKS));
        }
    }

    private static ItemStack variant(Item item, int model) {
        ItemStack stack = new ItemStack(item);
        stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(model));
        return stack;
    }

    private static boolean isVariant(ItemStack stack, Item item, int model) {
        CustomModelData data = stack.get(DataComponents.CUSTOM_MODEL_DATA);
        return stack.is(item) && data != null && data.value() == model;
    }

    @SubscribeEvent
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (!event.getEffectInstance().is(MobEffects.POISON)) return;
        boolean immune = event.getEntity() instanceof IronGolem golem
                ? Config.POISON_IMMUNITY.get() && isEligible(golem)
                : event.getEntity() instanceof SnowGolem && Config.SNOW_POISON_IMMUNITY.get();
        if (immune) event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        DamageSource source = event.getSource();
        boolean immune;
        if (event.getEntity() instanceof IronGolem golem) {
            immune = isEligible(golem)
                    && (isImmune(source, Config.FIRE_RESISTANCE.get(), Config.MAGMA_IMMUNITY.get(), Config.PLANT_IMMUNITY.get())
                            || (Config.FREEZE_IMMUNITY.get() && source.is(DamageTypes.FREEZE)));
        } else if (event.getEntity() instanceof SnowGolem) {
            // Vanilla hurts water-sensitive mobs in rain or water with the drown damage type.
            immune = isImmune(source, Config.SNOW_FIRE_RESISTANCE.get(), Config.SNOW_MAGMA_IMMUNITY.get(), Config.SNOW_PLANT_IMMUNITY.get())
                    || (Config.SNOW_WATER_IMMUNITY.get() && source.is(DamageTypes.DROWN));
        } else {
            return;
        }
        if (immune) event.setCanceled(true);
    }

    /** The hazards both golem types share, checked against one golem type's settings. */
    private static boolean isImmune(DamageSource source, FireResistance fire, boolean magma, boolean plants) {
        // IS_FIRE is the same tag the vanilla Fire Resistance effect checks. It includes on-fire damage,
        // so FULL also stops snow golems melting in hot biomes.
        return (fire == FireResistance.FULL && source.is(DamageTypeTags.IS_FIRE))
                || (magma && source.is(DamageTypes.HOT_FLOOR))
                || (plants && (source.is(DamageTypes.CACTUS) || source.is(DamageTypes.SWEET_BERRY_BUSH)));
    }

    /** Snow golems' snow trail is their only mob-griefing check, so denying it here only stops the trail. */
    @SubscribeEvent
    public static void onMobGriefing(EntityMobGriefingEvent event) {
        if (event.getEntity() instanceof SnowGolem && !Config.SNOW_TRAILS.get()) event.setCanGrief(false);
    }

    @SubscribeEvent
    public static void onTick(EntityTickEvent.Post event) {
        // Cheap checks first: this runs for every entity every tick.
        if (event.getEntity().level().isClientSide()) return;
        if (event.getEntity() instanceof IronGolem golem) tickIronGolem(golem);
        else if (event.getEntity() instanceof SnowGolem golem) tickSnowGolem(golem);
    }

    private static void tickSnowGolem(SnowGolem golem) {
        if (golem.getRemainingFireTicks() <= 0 || Config.SNOW_FIRE_RESISTANCE.get() == FireResistance.OFF) return;
        clearAfterburnOutsideFire(golem);
    }

    private static void tickIronGolem(IronGolem golem) {
        boolean burning = golem.getRemainingFireTicks() > 0;
        boolean freezing = golem.getTicksFrozen() > 0;
        if (!burning && !freezing) return;
        if (!isEligible(golem)) return;

        // Resetting every tick keeps the golem from ever reaching fully frozen,
        // which also stops the shaking animation.
        if (freezing && Config.FREEZE_IMMUNITY.get()) golem.setTicksFrozen(0);

        if (!burning || Config.FIRE_RESISTANCE.get() == FireResistance.OFF) return;
        clearAfterburnOutsideFire(golem);
    }

    /** Puts out burning once the entity is no longer standing in fire or lava. */
    private static void clearAfterburnOutsideFire(LivingEntity entity) {
        // Same "still in fire?" test vanilla uses in Entity.move before letting fire tick down.
        boolean inFire = entity.level()
                .getBlockStatesIfLoaded(entity.getBoundingBox().deflate(1.0E-6))
                .anyMatch(state -> state.is(BlockTags.FIRE) || state.is(Blocks.LAVA));
        if (!inFire) entity.clearFire();
    }

    /** Fired when the config file changes on disk, on FML's file-watcher thread. */
    static void onConfigReload(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() != Config.SPEC) return;
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return; // no world running; golems update when they load
        // Entities may only be touched on the server thread.
        server.execute(() -> {
            for (ServerLevel level : server.getAllLevels()) {
                for (IronGolem golem : level.getEntities(EntityType.IRON_GOLEM, g -> true)) {
                    update(golem);
                }
                for (SnowGolem golem : level.getEntities(EntityType.SNOW_GOLEM, g -> true)) {
                    updateSnowGolem(golem);
                }
            }
        });
    }

    private static void update(IronGolem golem) {
        // Ineligible golems still go through apply() with 0 so that turning on
        // playerCreatedOnly strips buffs from village golems buffed earlier.
        boolean eligible = isEligible(golem);

        apply(golem, Attributes.ARMOR, ARMOR_ID, eligible ? Config.ARMOR.get() : 0.0);
        apply(golem, Attributes.ARMOR_TOUGHNESS, TOUGHNESS_ID, eligible ? Config.TOUGHNESS.get() : 0.0);

        double added = apply(golem, Attributes.MAX_HEALTH, HEALTH_ID, eligible ? Config.BONUS_HEALTH.get() : 0.0);
        if (added > 0.0) {
            // Health bonus grew: top up by the increase so the golem isn't left at old-max HP.
            // A shrink needs nothing; health is clamped to the new max automatically.
            golem.heal((float) added);
        }

        // Cure golems already poisoned when poisonImmunity was off.
        if (eligible && Config.POISON_IMMUNITY.get()) golem.removeEffect(MobEffects.POISON);
    }

    private static void updateSnowGolem(SnowGolem golem) {
        apply(golem, Attributes.ARMOR, SNOW_ARMOR_ID, Config.SNOW_ARMOR.get());
        apply(golem, Attributes.ARMOR_TOUGHNESS, SNOW_TOUGHNESS_ID, Config.SNOW_TOUGHNESS.get());
        if (Config.SNOW_POISON_IMMUNITY.get()) golem.removeEffect(MobEffects.POISON);
    }

    static boolean canTargetCreeper(IronGolem golem, Creeper creeper) {
        if (!Config.ATTACK_CREEPERS.get() || !isEligible(golem)) return false;
        double radius = Config.CREEPER_VILLAGER_RADIUS.get();
        if (radius <= 0.0) return true;
        if (creeper.isPowered()) radius *= 2.0;
        return creeper.level()
                .getEntitiesOfClass(AbstractVillager.class, creeper.getBoundingBox().inflate(radius))
                .isEmpty();
    }

    private static boolean isEligible(IronGolem golem) {
        return !Config.PLAYER_CREATED_ONLY.get() || golem.isPlayerCreated();
    }

    /** Idempotent. Returns the change in modifier amount (new - old, 0 if unchanged). */
    private static double apply(LivingEntity golem, Holder<Attribute> attr, ResourceLocation id, double amount) {
        AttributeInstance inst = golem.getAttribute(attr);
        if (inst == null) return 0.0;

        AttributeModifier existing = inst.getModifier(id);
        double old = existing == null ? 0.0 : existing.amount();
        if (old == amount) return 0.0;

        if (existing != null) inst.removeModifier(id);
        if (amount != 0.0) {
            inst.addPermanentModifier(
                    new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_VALUE));
        }
        return amount - old;
    }
}
