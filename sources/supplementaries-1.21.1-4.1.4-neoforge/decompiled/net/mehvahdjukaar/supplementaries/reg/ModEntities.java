package net.mehvahdjukaar.supplementaries.reg;

import java.util.function.Supplier;
import net.mehvahdjukaar.moonlight.api.entity.ImprovedFallingBlockEntity;
import net.mehvahdjukaar.moonlight.api.misc.RegSupplier;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper.AttributeEvent;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.entities.BombEntity;
import net.mehvahdjukaar.supplementaries.common.entities.CannonBallEntity;
import net.mehvahdjukaar.supplementaries.common.entities.CannonBoatEntity;
import net.mehvahdjukaar.supplementaries.common.entities.FallingAshEntity;
import net.mehvahdjukaar.supplementaries.common.entities.FallingUrnEntity;
import net.mehvahdjukaar.supplementaries.common.entities.HatStandEntity;
import net.mehvahdjukaar.supplementaries.common.entities.PearlMarker;
import net.mehvahdjukaar.supplementaries.common.entities.PignataEntity;
import net.mehvahdjukaar.supplementaries.common.entities.PlundererEntity;
import net.mehvahdjukaar.supplementaries.common.entities.RedMerchantEntity;
import net.mehvahdjukaar.supplementaries.common.entities.RopeArrowEntity;
import net.mehvahdjukaar.supplementaries.common.entities.SlimeBallEntity;
import net.mehvahdjukaar.supplementaries.common.entities.SlingshotProjectileEntity;
import net.mehvahdjukaar.supplementaries.common.entities.ThrowableBrickEntity;
import net.mehvahdjukaar.supplementaries.common.entities.dispenser_minecart.DispenserMinecartEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraft.world.entity.EntityType.EntityFactory;
import net.minecraft.world.entity.ai.village.poi.PoiType;

public class ModEntities {
   public static final Supplier<EntityType<PearlMarker>> PEARL_MARKER = regEntity(
      "pearl_marker", PearlMarker::new, MobCategory.MISC, 0.999F, 0.999F, 4, false, -1
   );
   public static final Supplier<EntityType<DispenserMinecartEntity>> DISPENSER_MINECART = regEntity(
      "dispenser_minecart", () -> Builder.of(DispenserMinecartEntity::new, MobCategory.MISC).sized(0.98F, 0.7F).clientTrackingRange(8)
   );
   public static final Supplier<EntityType<HatStandEntity>> HAT_STAND = regEntity(
      "hat_stand", HatStandEntity::new, MobCategory.MISC, 0.625F, 0.75F, 10, false, 3
   );
   public static final Supplier<EntityType<PignataEntity>> PIGNATA = regEntity(
      "pignata", () -> Builder.of(PignataEntity::new, MobCategory.MISC).sized(0.75F, 1.0F).clientTrackingRange(10).updateInterval(2)
   );
   public static final Supplier<EntityType<RedMerchantEntity>> RED_MERCHANT = regEntity(
      "red_merchant", RedMerchantEntity::new, MobCategory.CREATURE, 0.6F, 1.95F, 10, true, 3
   );
   public static final Supplier<EntityType<PlundererEntity>> PLUNDERER = regEntity(
      "plunderer",
      () -> Builder.of(PlundererEntity::new, MobCategory.MONSTER)
         .canSpawnFarFromPlayer()
         .sized(0.6F, 1.95F)
         .passengerAttachments(new float[]{2.0F})
         .ridingOffset(-0.6F)
         .clientTrackingRange(8)
   );
   public static final Supplier<EntityType<FallingUrnEntity>> FALLING_URN = regEntity(
      "falling_urn", () -> Builder.of(FallingUrnEntity::new, MobCategory.MISC).sized(0.98F, 0.98F).clientTrackingRange(10).updateInterval(20)
   );
   public static final Supplier<EntityType<FallingAshEntity>> FALLING_ASH = regEntity(
      "falling_ash", () -> Builder.of(FallingAshEntity::new, MobCategory.MISC).sized(0.98F, 0.98F).clientTrackingRange(10).updateInterval(20)
   );
   public static final Supplier<EntityType<ImprovedFallingBlockEntity>> FALLING_SACK = regEntity(
      "falling_sack", () -> Builder.of(ImprovedFallingBlockEntity::new, MobCategory.MISC).sized(0.98F, 0.98F).clientTrackingRange(10).updateInterval(20)
   );
   public static final Supplier<EntityType<ThrowableBrickEntity>> THROWABLE_BRICK = regEntity(
      "brick_projectile", () -> Builder.of(ThrowableBrickEntity::new, MobCategory.MISC).sized(0.25F, 0.25F).clientTrackingRange(6).updateInterval(5)
   );
   public static final Supplier<EntityType<SlimeBallEntity>> THROWABLE_SLIMEBALL = regEntity(
      "slimeball_projectile", () -> Builder.of(SlimeBallEntity::new, MobCategory.MISC).sized(0.25F, 0.25F).clientTrackingRange(6).updateInterval(5)
   );
   public static final Supplier<EntityType<BombEntity>> BOMB = regEntity(
      "bomb", () -> Builder.of(BombEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(5)
   );
   public static final Supplier<EntityType<CannonBallEntity>> CANNONBALL = regEntity(
      "cannonball", () -> Builder.of(CannonBallEntity::new, MobCategory.MISC).sized(0.75F, 0.75F).clientTrackingRange(10).updateInterval(1)
   );
   public static final Supplier<EntityType<RopeArrowEntity>> ROPE_ARROW = regEntity(
      "rope_arrow", () -> Builder.of(RopeArrowEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(6).updateInterval(20)
   );
   public static final Supplier<EntityType<SlingshotProjectileEntity>> SLINGSHOT_PROJECTILE = regEntity(
      "slingshot_projectile", () -> Builder.of(SlingshotProjectileEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(6).updateInterval(1)
   );
   public static final Supplier<EntityType<CannonBoatEntity>> CANNON_BOAT = regEntity(
      "cannon_boat", () -> Builder.of(CannonBoatEntity::new, MobCategory.MISC).sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10)
   );
   public static final RegSupplier<? extends PoiType> USABLE_CANNON = RegHelper.registerPOI(
      Supplementaries.res("cannon"), 1, 1, new Supplier[]{ModRegistry.CANNON}
   );

   public static void init() {
      RegHelper.addAttributeRegistration(ModEntities::registerEntityAttributes);
   }

   public static void registerEntityAttributes(AttributeEvent event) {
      event.register(RED_MERCHANT.get(), Mob.createMobAttributes());
      event.register(PLUNDERER.get(), PlundererEntity.createAttributes());
      event.register(HAT_STAND.get(), LivingEntity.createLivingAttributes());
   }

   public static <T extends Entity> Supplier<EntityType<T>> regEntity(String name, Supplier<Builder<T>> builder) {
      return RegHelper.registerEntityType(Supplementaries.res(name), builder.get());
   }

   public static <T extends Entity> Supplier<EntityType<T>> regEntity(
      String name,
      EntityFactory<T> factory,
      MobCategory category,
      float width,
      float height,
      int clientTrackingRange,
      boolean velocityUpdates,
      int updateInterval
   ) {
      return RegHelper.registerEntityType(
         Supplementaries.res(name),
         () -> PlatHelper.newEntityType(name, factory, category, width, height, clientTrackingRange, velocityUpdates, updateInterval)
      );
   }
}
