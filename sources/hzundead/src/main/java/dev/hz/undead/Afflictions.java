package dev.hz.undead;

import dev.fieldmed.BodyPart;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class Afflictions {
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, "hzundead");
    private static final DeferredHolder<MobEffect, MobEffect> INFECTION = EFFECTS.register("infection",
            () -> new Illness(false).addAttributeModifier(Attributes.ATTACK_DAMAGE,
                    ResourceLocation.fromNamespaceAndPath("hzundead","infection"), -2, AttributeModifier.Operation.ADD_VALUE));
    private static final DeferredHolder<MobEffect, MobEffect> BILE = EFFECTS.register("bile", () -> new Illness(true));
    static void register(IEventBus bus) { EFFECTS.register(bus); }

    static void infect(ServerPlayer p) {
        if (NightVision.eligible(p)) p.addEffect(new MobEffectInstance(INFECTION,500,0));
    }
    static boolean infected(ServerPlayer p) { return p.hasEffect(INFECTION); }
    static boolean marked(ServerPlayer p) { return p.hasEffect(BILE); }
    static void splash(ServerPlayer p, boolean spray) {
        if (!NightVision.eligible(p)) return;
        // A single effect handles overlapping footprints and jets. Do not layer vanilla poison on top.
        p.addEffect(new MobEffectInstance(BILE,spray ? 120 : 60,0));
        if (spray) p.addEffect(new MobEffectInstance(MobEffects.CONFUSION,120,0));
    }

    /** Marker for the FieldMedicine body part selector. Its own before/after damage hooks still do the work. */
    public static final class AcidDamage extends DamageSource {
        public final BodyPart limb;
        private AcidDamage(ServerPlayer p, boolean feet) {
            super(p.damageSources().magic().typeHolder());
            int side = p.getRandom().nextInt(2);
            limb = feet || p.getRandom().nextBoolean() ? BodyPart.LEGS[side] : BodyPart.ARMS[side];
        }
    }

    private static final class Illness extends MobEffect {
        private final boolean bile;
        Illness(boolean bile) {
            super(MobEffectCategory.HARMFUL, bile ? 0x9ca538 : 0x693d39);
            this.bile = bile;
        }
        @Override public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) { return true; }
        @Override public boolean applyEffectTick(LivingEntity entity, int amplifier) {
            if (!(entity instanceof ServerPlayer p) || !NightVision.eligible(p)) return true;
            if (bile && p.tickCount % 20 == 0) {
                boolean feet = Bile.inPool(p);
                p.hurt(new AcidDamage(p, feet), feet ? 2f : 1f);
            } else if (!bile && p.tickCount % 80 == 0 && p.getHealth() > 1)
                p.hurt(p.damageSources().magic(), 1f);
            return true;
        }
    }
}
