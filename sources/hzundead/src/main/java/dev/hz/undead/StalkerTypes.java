package dev.hz.undead;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

final class StalkerTypes {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, "hzundead");
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, "hzundead");
    static final Supplier<EntityType<NightStalker>> STALKER = TYPES.register("night_stalker", () ->
            EntityType.Builder.of(NightStalker::new, MobCategory.MONSTER).sized(.88f, 2.1f)
                    .clientTrackingRange(10).updateInterval(2).build("hzundead:night_stalker"));
    static final Supplier<EntityType<BruteHead>> CROWN=head("brute_crown",1.13f,.94f);
    static final Supplier<EntityType<BruteHead>> SECOND=head("brute_secondary",.60f,.61f);
    private static Supplier<EntityType<BruteHead>> head(String name,float width,float height) {
        return TYPES.register(name,()->EntityType.Builder.<BruteHead>of(BruteHead::new,MobCategory.MISC)
                .sized(width,height).noSave().noSummon().fireImmune().clientTrackingRange(6)
                .updateInterval(1).build("hzundead:"+name));
    }
    static final Supplier<EntityType<AcidPatch>> ACID = TYPES.register("bile_pool", () ->
            EntityType.Builder.<AcidPatch>of(AcidPatch::new, MobCategory.MISC).sized(2.56f,.06f)
                    .noSave().noSummon().fireImmune().clientTrackingRange(5).updateInterval(100)
                    .build("hzundead:bile_pool"));
    static final Supplier<SoundEvent> CALL = SOUNDS.register("stalker_call", () ->
            SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("hzundead", "stalker_call")));

    static final Supplier<SoundEvent> SPITTER_BURST = SOUNDS.register("spitter_burst", () ->
            SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("hzundead", "spitter_burst")));

    private static final java.util.EnumMap<EliteRules.Mutant,Supplier<SoundEvent>> ALERTS =
            new java.util.EnumMap<>(EliteRules.Mutant.class);
    static {
        for(var role:EliteRules.Mutant.values()){
            String key="alert_"+role.name().toLowerCase(java.util.Locale.ROOT);
            ALERTS.put(role,SOUNDS.register(key,()->SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath("hzundead",key))));
        }
    }

    static void alert(Mob mob,EliteRules.Mutant role) {
        float volume=switch(role) {
            case BRUTE,MUTANT_BRUTE -> 2.35f;
            case CRAWLER -> 2.5f;
            case BLISTER -> 2.85f;
            case SPITTER -> 1.65f;
            default -> 1.95f;
        };
        mob.playSound(ALERTS.get(role).get(),volume,.94f+mob.getRandom().nextFloat()*.12f);
    }

    static void register(IEventBus bus) {
        TYPES.register(bus);
        SOUNDS.register(bus);
        bus.addListener(StalkerTypes::attributes);
        bus.addListener(StalkerTypes::placement);
    }
    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(STALKER.get(), Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 160)
                .add(Attributes.ATTACK_DAMAGE, 14).add(Attributes.MOVEMENT_SPEED, .285)
                .add(Attributes.FOLLOW_RANGE, HunterRules.STALKER_RANGE).add(Attributes.STEP_HEIGHT, 1)
                .add(Attributes.KNOCKBACK_RESISTANCE, .35).build());
    }
    private static void placement(RegisterSpawnPlacementsEvent event) {
        event.register(STALKER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, world, reason, pos, random) -> world.getLevel().dimension().equals(Level.OVERWORLD)
                        && EliteRules.darkHours(world.getLevel().getDayTime())
                        && Monster.checkMonsterSpawnRules(type, world, reason, pos, random),
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }
}
