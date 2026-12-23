package com.atsuishio.superbwarfare.init

import com.atsuishio.superbwarfare.config.server.SpawnConfig
import com.atsuishio.superbwarfare.entity.living.DPSGeneratorEntity
import com.atsuishio.superbwarfare.entity.living.SenpaiEntity
import com.atsuishio.superbwarfare.entity.living.SteelCoilEntity
import com.atsuishio.superbwarfare.entity.living.TargetEntity
import com.atsuishio.superbwarfare.entity.misc.CatapultShuttleEntity
import com.atsuishio.superbwarfare.entity.projectile.Agm65Entity
import com.atsuishio.superbwarfare.entity.projectile.Blu43Entity
import com.atsuishio.superbwarfare.entity.projectile.Bor57Entity
import com.atsuishio.superbwarfare.entity.projectile.C4Entity
import com.atsuishio.superbwarfare.entity.projectile.CannonShellEntity
import com.atsuishio.superbwarfare.entity.projectile.ClaymoreEntity
import com.atsuishio.superbwarfare.entity.projectile.EDDEntity
import com.atsuishio.superbwarfare.entity.projectile.Fim92MissileEntity
import com.atsuishio.superbwarfare.entity.projectile.FlareDecoyEntity
import com.atsuishio.superbwarfare.entity.projectile.GrapeshotEntity
import com.atsuishio.superbwarfare.entity.projectile.GunGrenadeEntity
import com.atsuishio.superbwarfare.entity.projectile.HandGrenadeEntity
import com.atsuishio.superbwarfare.entity.projectile.IglaMissileEntity
import com.atsuishio.superbwarfare.entity.projectile.JavelinMissileEntity
import com.atsuishio.superbwarfare.entity.projectile.Kh39Entity
import com.atsuishio.superbwarfare.entity.projectile.M18SmokeGrenadeEntity
import com.atsuishio.superbwarfare.entity.projectile.MedicalKitEntity
import com.atsuishio.superbwarfare.entity.projectile.MediumRocketEntity
import com.atsuishio.superbwarfare.entity.projectile.MelonBombEntity
import com.atsuishio.superbwarfare.entity.projectile.Mk82Entity
import com.atsuishio.superbwarfare.entity.projectile.Mk84Entity
import com.atsuishio.superbwarfare.entity.projectile.MortarShellEntity
import com.atsuishio.superbwarfare.entity.projectile.PrismaticBoltEntity
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity
import com.atsuishio.superbwarfare.entity.projectile.Ptkm1rEntity
import com.atsuishio.superbwarfare.entity.projectile.PtkmProjectileEntity
import com.atsuishio.superbwarfare.entity.projectile.RgoGrenadeEntity
import com.atsuishio.superbwarfare.entity.projectile.RpgRocketStandardEntity
import com.atsuishio.superbwarfare.entity.projectile.RpgRocketTBGEntity
import com.atsuishio.superbwarfare.entity.projectile.Ru3m14MissileEntity
import com.atsuishio.superbwarfare.entity.projectile.Ru9m100MissileEntity
import com.atsuishio.superbwarfare.entity.projectile.Ru9m336MissileEntity
import com.atsuishio.superbwarfare.entity.projectile.Sc250Entity
import com.atsuishio.superbwarfare.entity.projectile.Sc50Entity
import com.atsuishio.superbwarfare.entity.projectile.SmallCannonShellEntity
import com.atsuishio.superbwarfare.entity.projectile.SmallRocketEntity
import com.atsuishio.superbwarfare.entity.projectile.SmokeDecoyEntity
import com.atsuishio.superbwarfare.entity.projectile.SuperStarProjectileEntity
import com.atsuishio.superbwarfare.entity.projectile.SwarmDroneEntity
import com.atsuishio.superbwarfare.entity.projectile.TaserBulletEntity
import com.atsuishio.superbwarfare.entity.projectile.Tm62Entity
import com.atsuishio.superbwarfare.entity.projectile.WhitePhosphorusProjectileEntity
import com.atsuishio.superbwarfare.entity.projectile.WireGuideMissileEntity
import com.atsuishio.superbwarfare.entity.vehicle.A10Entity
import com.atsuishio.superbwarfare.entity.vehicle.Ac130hEntity
import com.atsuishio.superbwarfare.entity.vehicle.AirSheepEntity
import com.atsuishio.superbwarfare.entity.vehicle.AnnihilatorEntity
import com.atsuishio.superbwarfare.entity.vehicle.Bl132Entity
import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import com.atsuishio.superbwarfare.entity.vehicle.Fh77bwEntity
import com.atsuishio.superbwarfare.entity.vehicle.HappiestGhastEntity
import com.atsuishio.superbwarfare.entity.vehicle.Ju87Entity
import com.atsuishio.superbwarfare.entity.vehicle.KirovEntity
import com.atsuishio.superbwarfare.entity.vehicle.M1A2Entity
import com.atsuishio.superbwarfare.entity.vehicle.Mk42Entity
import com.atsuishio.superbwarfare.entity.vehicle.Mle1934Entity
import com.atsuishio.superbwarfare.entity.vehicle.MortarEntity
import com.atsuishio.superbwarfare.entity.vehicle.Plz05Entity
import com.atsuishio.superbwarfare.entity.vehicle.PrismTankEntity
import com.atsuishio.superbwarfare.entity.vehicle.SodayoPickUpEntity
import com.atsuishio.superbwarfare.entity.vehicle.SodayoPickUpHmgEntity
import com.atsuishio.superbwarfare.entity.vehicle.SodayoPickUpRocketEntity
import com.atsuishio.superbwarfare.entity.vehicle.SodayoPickUpTowEntity
import com.atsuishio.superbwarfare.entity.vehicle.SpeedboatEntity
import com.atsuishio.superbwarfare.entity.vehicle.T90aEntity
import com.atsuishio.superbwarfare.entity.vehicle.TinySpeedboatEntity
import com.atsuishio.superbwarfare.entity.vehicle.Tom6Entity
import com.atsuishio.superbwarfare.entity.vehicle.TowEntity
import com.atsuishio.superbwarfare.entity.vehicle.TruckEntity
import com.atsuishio.superbwarfare.entity.vehicle.TurretWreckEntity
import com.atsuishio.superbwarfare.entity.vehicle.Type63Entity
import com.atsuishio.superbwarfare.entity.vehicle.VehicleAssemblingTableVehicleEntity
import com.atsuishio.superbwarfare.entity.vehicle.WheelChairEntity
import com.atsuishio.superbwarfare.entity.vehicle.Yx100Entity
import com.atsuishio.superbwarfare.entity.vehicle.Ztz99aEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.AutoAimableEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.core.BlockPos
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.util.RandomSource
import net.minecraft.world.Difficulty
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.SpawnPlacementTypes
import net.minecraft.world.entity.EntityType.Builder
import net.minecraft.world.entity.monster.Monster
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.levelgen.Heightmap.Types
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent.Operation
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister
import org.jetbrains.annotations.NotNull

@EventBusSubscriber
public object ModEntities {
   public final val REGISTRY: DeferredRegister<EntityType<*>>

   @JvmField
   @NotNull
   public final val TARGET: DeferredHolder<EntityType<*>, EntityType<TargetEntity>>

   @JvmField
   @NotNull
   public final val DPS_GENERATOR: DeferredHolder<EntityType<*>, EntityType<DPSGeneratorEntity>>

   @JvmField
   @NotNull
   public final val SENPAI: DeferredHolder<EntityType<*>, EntityType<SenpaiEntity>>

   @JvmField
   @NotNull
   public final val STEEL_COIL: DeferredHolder<EntityType<*>, EntityType<SteelCoilEntity>>

   @JvmField
   @NotNull
   public final val FLARE_DECOY: DeferredHolder<EntityType<*>, EntityType<FlareDecoyEntity>>

   @JvmField
   @NotNull
   public final val CATAPULT_SHUTTLE: DeferredHolder<EntityType<*>, EntityType<CatapultShuttleEntity>>

   @JvmField
   @NotNull
   public final val PRISMATIC_BOLT: DeferredHolder<EntityType<*>, EntityType<PrismaticBoltEntity>>

   @JvmField
   @NotNull
   public final val SMOKE_DECOY: DeferredHolder<EntityType<*>, EntityType<SmokeDecoyEntity>>

   @JvmField
   @NotNull
   public final val CLAYMORE: DeferredHolder<EntityType<*>, EntityType<ClaymoreEntity>>

   @JvmField
   @NotNull
   public final val BLU_43: DeferredHolder<EntityType<*>, EntityType<Blu43Entity>>

   @JvmField
   @NotNull
   public final val TM_62: DeferredHolder<EntityType<*>, EntityType<Tm62Entity>>

   @JvmField
   @NotNull
   public final val PTKM_1R: DeferredHolder<EntityType<*>, EntityType<Ptkm1rEntity>>

   @JvmField
   @NotNull
   public final val C4: DeferredHolder<EntityType<*>, EntityType<C4Entity>>

   @JvmField
   @NotNull
   public final val MEDICAL_KIT: DeferredHolder<EntityType<*>, EntityType<MedicalKitEntity>>

   @JvmField
   @NotNull
   public final val EDD: DeferredHolder<EntityType<*>, EntityType<EDDEntity>>

   @JvmField
   @NotNull
   public final val TASER_BULLET: DeferredHolder<EntityType<*>, EntityType<TaserBulletEntity>>

   @JvmField
   @NotNull
   public final val WHITE_PHOSPHORUS_PROJECTILE: DeferredHolder<EntityType<*>, EntityType<WhitePhosphorusProjectileEntity>>

   @JvmField
   @NotNull
   public final val SUPER_STAR_PROJECTILE: DeferredHolder<EntityType<*>, EntityType<SuperStarProjectileEntity>>

   @JvmField
   @NotNull
   public final val SMALL_CANNON_SHELL: DeferredHolder<EntityType<*>, EntityType<SmallCannonShellEntity>>

   @JvmField
   @NotNull
   public final val RPG_ROCKET_TBG: DeferredHolder<EntityType<*>, EntityType<RpgRocketTBGEntity>>

   @JvmField
   @NotNull
   public final val RPG_ROCKET_STANDARD: DeferredHolder<EntityType<*>, EntityType<RpgRocketStandardEntity>>

   @JvmField
   @NotNull
   public final val MORTAR_SHELL: DeferredHolder<EntityType<*>, EntityType<MortarShellEntity>>

   @JvmField
   @NotNull
   public final val PROJECTILE: DeferredHolder<EntityType<*>, EntityType<ProjectileEntity>>

   @JvmField
   @NotNull
   public final val CANNON_SHELL: DeferredHolder<EntityType<*>, EntityType<CannonShellEntity>>

   @JvmField
   @NotNull
   public final val GUN_GRENADE: DeferredHolder<EntityType<*>, EntityType<GunGrenadeEntity>>

   @JvmField
   @NotNull
   public final val GRAPESHOT: DeferredHolder<EntityType<*>, EntityType<GrapeshotEntity>>

   @JvmField
   @NotNull
   public final val MELON_BOMB: DeferredHolder<EntityType<*>, EntityType<MelonBombEntity>>

   @JvmField
   @NotNull
   public final val PTKM_PROJECTILE: DeferredHolder<EntityType<*>, EntityType<PtkmProjectileEntity>>

   @JvmField
   @NotNull
   public final val HAND_GRENADE: DeferredHolder<EntityType<*>, EntityType<HandGrenadeEntity>>

   @JvmField
   @NotNull
   public final val RGO_GRENADE: DeferredHolder<EntityType<*>, EntityType<RgoGrenadeEntity>>

   @JvmField
   @NotNull
   public final val M18_SMOKE_GRENADE: DeferredHolder<EntityType<*>, EntityType<M18SmokeGrenadeEntity>>

   @JvmField
   @NotNull
   public final val JAVELIN_MISSILE: DeferredHolder<EntityType<*>, EntityType<JavelinMissileEntity>>

   @JvmField
   @NotNull
   public final val IGLA_MISSILE: DeferredHolder<EntityType<*>, EntityType<IglaMissileEntity>>

   @JvmField
   @NotNull
   public final val RU_9M336_MISSILE: DeferredHolder<EntityType<*>, EntityType<Ru9m336MissileEntity>>

   @JvmField
   @NotNull
   public final val RU_9M100_MISSILE: DeferredHolder<EntityType<*>, EntityType<Ru9m100MissileEntity>>

   @JvmField
   @NotNull
   public final val RU_3M14_MISSILE: DeferredHolder<EntityType<*>, EntityType<Ru3m14MissileEntity>>

   @JvmField
   @NotNull
   public final val FIM_92_MISSILE: DeferredHolder<EntityType<*>, EntityType<Fim92MissileEntity>>

   @JvmField
   @NotNull
   public final val AGM_65: DeferredHolder<EntityType<*>, EntityType<Agm65Entity>>

   @JvmField
   @NotNull
   public final val KH_39: DeferredHolder<EntityType<*>, EntityType<Kh39Entity>>

   @JvmField
   @NotNull
   public final val SMALL_ROCKET: DeferredHolder<EntityType<*>, EntityType<SmallRocketEntity>>

   @JvmField
   @NotNull
   public final val MEDIUM_ROCKET: DeferredHolder<EntityType<*>, EntityType<MediumRocketEntity>>

   @JvmField
   @NotNull
   public final val WIRE_GUIDE_MISSILE: DeferredHolder<EntityType<*>, EntityType<WireGuideMissileEntity>>

   @JvmField
   @NotNull
   public final val SWARM_DRONE: DeferredHolder<EntityType<*>, EntityType<SwarmDroneEntity>>

   @JvmField
   @NotNull
   public final val MK_82: DeferredHolder<EntityType<*>, EntityType<Mk82Entity>>

   @JvmField
   @NotNull
   public final val SC_250: DeferredHolder<EntityType<*>, EntityType<Sc250Entity>>

   @JvmField
   @NotNull
   public final val SC_50: DeferredHolder<EntityType<*>, EntityType<Sc50Entity>>

   @JvmField
   @NotNull
   public final val MK_84: DeferredHolder<EntityType<*>, EntityType<Mk84Entity>>

   @JvmField
   @NotNull
   public final val BOR_57: DeferredHolder<EntityType<*>, EntityType<Bor57Entity>>

   @JvmField
   @NotNull
   public final val TYPE_63: DeferredHolder<EntityType<*>, EntityType<Type63Entity>>

   @JvmField
   @NotNull
   public final val MK_42: DeferredHolder<EntityType<*>, EntityType<Mk42Entity>>

   @JvmField
   @NotNull
   public final val HPJ_11: DeferredHolder<EntityType<*>, EntityType<AutoAimableEntity>>

   @JvmField
   @NotNull
   public final val MLE_1934: DeferredHolder<EntityType<*>, EntityType<Mle1934Entity>>

   @JvmField
   @NotNull
   public final val BL_132: DeferredHolder<EntityType<*>, EntityType<Bl132Entity>>

   @JvmField
   @NotNull
   public final val ANNIHILATOR: DeferredHolder<EntityType<*>, EntityType<AnnihilatorEntity>>

   @JvmField
   @NotNull
   public final val LASER_TOWER: DeferredHolder<EntityType<*>, EntityType<AutoAimableEntity>>

   @JvmField
   @NotNull
   public final val WAVEFORCE_TOWER: DeferredHolder<EntityType<*>, EntityType<AutoAimableEntity>>

   @JvmField
   @NotNull
   public final val TOW: DeferredHolder<EntityType<*>, EntityType<TowEntity>>

   @JvmField
   @NotNull
   public final val SPEEDBOAT: DeferredHolder<EntityType<*>, EntityType<SpeedboatEntity>>

   @JvmField
   @NotNull
   public final val TINY_SPEEDBOAT: DeferredHolder<EntityType<*>, EntityType<TinySpeedboatEntity>>

   @JvmField
   @NotNull
   public final val WHEEL_CHAIR: DeferredHolder<EntityType<*>, EntityType<WheelChairEntity>>

   @JvmField
   @NotNull
   public final val LAV_150: DeferredHolder<EntityType<*>, EntityType<VehicleEntity>>

   @JvmField
   @NotNull
   public final val LAV_AD: DeferredHolder<EntityType<*>, EntityType<VehicleEntity>>

   @JvmField
   @NotNull
   public final val LAV_25: DeferredHolder<EntityType<*>, EntityType<VehicleEntity>>

   @JvmField
   @NotNull
   public final val BMP_2: DeferredHolder<EntityType<*>, EntityType<VehicleEntity>>

   @JvmField
   @NotNull
   public final val BRADLEY: DeferredHolder<EntityType<*>, EntityType<VehicleEntity>>

   @JvmField
   @NotNull
   public final val ZTZ_99A: DeferredHolder<EntityType<*>, EntityType<Ztz99aEntity>>

   @JvmField
   @NotNull
   public final val T_90A: DeferredHolder<EntityType<*>, EntityType<T90aEntity>>

   @JvmField
   @NotNull
   public final val M_1A_2: DeferredHolder<EntityType<*>, EntityType<M1A2Entity>>

   @JvmField
   @NotNull
   public final val YX_100: DeferredHolder<EntityType<*>, EntityType<Yx100Entity>>

   @JvmField
   @NotNull
   public final val PRISM_TANK: DeferredHolder<EntityType<*>, EntityType<PrismTankEntity>>

   @JvmField
   @NotNull
   public final val PLZ_05: DeferredHolder<EntityType<*>, EntityType<Plz05Entity>>

   @JvmField
   @NotNull
   public final val FH_77BW: DeferredHolder<EntityType<*>, EntityType<Fh77bwEntity>>

   @JvmField
   @NotNull
   public final val TOM_6: DeferredHolder<EntityType<*>, EntityType<Tom6Entity>>

   @JvmField
   @NotNull
   public final val AH_6: DeferredHolder<EntityType<*>, EntityType<VehicleEntity>>

   @JvmField
   @NotNull
   public final val MI_28: DeferredHolder<EntityType<*>, EntityType<VehicleEntity>>

   @JvmField
   @NotNull
   public final val KV_16: DeferredHolder<EntityType<*>, EntityType<VehicleEntity>>

   @JvmField
   @NotNull
   public final val JU_87: DeferredHolder<EntityType<*>, EntityType<Ju87Entity>>

   @JvmField
   @NotNull
   public final val A_10A: DeferredHolder<EntityType<*>, EntityType<A10Entity>>

   @JvmField
   @NotNull
   public final val J_16: DeferredHolder<EntityType<*>, EntityType<VehicleEntity>>

   @JvmField
   @NotNull
   public final val AC_130H: DeferredHolder<EntityType<*>, EntityType<Ac130hEntity>>

   @JvmField
   @NotNull
   public final val AIR_SHEEP: DeferredHolder<EntityType<*>, EntityType<AirSheepEntity>>

   @JvmField
   @NotNull
   public final val HAPPIEST_GHAST: DeferredHolder<EntityType<*>, EntityType<HappiestGhastEntity>>

   @JvmField
   @NotNull
   public final val KIROV: DeferredHolder<EntityType<*>, EntityType<KirovEntity>>

   @JvmField
   @NotNull
   public final val DRONE: DeferredHolder<EntityType<*>, EntityType<DroneEntity>>

   @JvmField
   @NotNull
   public final val MORTAR: DeferredHolder<EntityType<*>, EntityType<MortarEntity>>

   @JvmField
   @NotNull
   public final val VEHICLE_ASSEMBLING_TABLE: DeferredHolder<EntityType<*>, EntityType<VehicleAssemblingTableVehicleEntity>>

   @JvmField
   @NotNull
   public final val SODAYO_PICK_UP: DeferredHolder<EntityType<*>, EntityType<SodayoPickUpEntity>>

   @JvmField
   @NotNull
   public final val SODAYO_PICK_UP_HMG: DeferredHolder<EntityType<*>, EntityType<SodayoPickUpHmgEntity>>

   @JvmField
   @NotNull
   public final val SODAYO_PICK_UP_ROCKET: DeferredHolder<EntityType<*>, EntityType<SodayoPickUpRocketEntity>>

   @JvmField
   @NotNull
   public final val SODAYO_PICK_UP_TOW: DeferredHolder<EntityType<*>, EntityType<SodayoPickUpTowEntity>>

   @JvmField
   @NotNull
   public final val TRUCK: DeferredHolder<EntityType<*>, EntityType<TruckEntity>>

   @JvmField
   @NotNull
   public final val TURRET_WRECK: DeferredHolder<EntityType<*>, EntityType<TurretWreckEntity>>

   private fun <T : Entity> register(name: String, entityTypeBuilder: Builder<T>): DeferredHolder<EntityType<*>, EntityType<T>> {
      val var10000: DeferredHolder = REGISTRY.register(name, { 
         `$entityTypeBuilder`.build(`$name`)
      })
      return var10000
   }

   private fun <T : Entity> misc(entity: (EntityType<T>, Level) -> T): Builder<T> {
      val var10000: Builder = Builder.of({ p0: EntityType, p1: Level ->
         `$tmp0`(p0, p1) as Entity
      }, MobCategory.MISC)
      return var10000
   }

   private fun vehicle(): Builder<VehicleEntity> {
      val var10000: Builder = this.misc(<unrepresentable>.INSTANCE).setTrackingRange(512).setUpdateInterval(1).fireImmune()
      return var10000
   }

   private fun <T : Entity> vehicle(entity: (EntityType<T>, Level) -> T): Builder<T> {
      val var10000: Builder = this.misc(entity).setTrackingRange(512).setUpdateInterval(1).fireImmune()
      return var10000
   }

   private fun <T : Entity> fastProjectile(entity: (EntityType<T>, Level) -> T, receiveVelocityUpdates: Boolean = false): Builder<T> {
      val var10000: Builder = this.misc(entity).setShouldReceiveVelocityUpdates(receiveVelocityUpdates).setTrackingRange(64).setUpdateInterval(1)
      return var10000
   }

   @SubscribeEvent
   public fun onRegisterSpawnPlacement(event: RegisterSpawnPlacementsEvent) {
      event.register(
         SENPAI.get() as EntityType,
         SpawnPlacementTypes.ON_GROUND,
         Types.MOTION_BLOCKING_NO_LEAVES,
         { entityType: EntityType, world: ServerLevelAccessor, reason: MobSpawnType, pos: BlockPos, random: RandomSource ->
            world.getDifficulty() != Difficulty.PEACEFUL
               && SpawnConfig.SPAWN_SENPAI.get()
               && Monster.isDarkEnoughToSpawn(world, pos, random)
               && Mob.checkMobSpawnRules(entityType, world as LevelAccessor, reason, pos, random)
            },
         Operation.OR
      )
      event.register(
         STEEL_COIL.get() as EntityType,
         SpawnPlacementTypes.ON_GROUND,
         Types.MOTION_BLOCKING_NO_LEAVES,
         { entityType: EntityType, world: ServerLevelAccessor, reason: MobSpawnType, pos: BlockPos, random: RandomSource ->
            world.getDifficulty() != Difficulty.PEACEFUL
               && SpawnConfig.SPAWN_STEEL_COIL.get()
               && Monster.isDarkEnoughToSpawn(world, pos, random)
               && Mob.checkMobSpawnRules(entityType, world as LevelAccessor, reason, pos, random)
            },
         Operation.OR
      )
   }

   @SubscribeEvent
   public fun registerAttributes(event: EntityAttributeCreationEvent) {
      event.put(TARGET.get() as EntityType, TargetEntity.Companion.createAttributes().build())
      event.put(DPS_GENERATOR.get() as EntityType, DPSGeneratorEntity.Companion.createAttributes().build())
      event.put(SENPAI.get() as EntityType, SenpaiEntity.Companion.createAttributes().build())
      event.put(STEEL_COIL.get() as EntityType, SteelCoilEntity.Companion.createAttributes().build())
   }

   @JvmStatic
   fun {
      val var10000: DeferredRegister = DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE as Registry, "superbwarfare")
      REGISTRY = var10000
      val var0: ModEntities = INSTANCE
      var var10002: Builder = Builder.of(com/atsuishio/superbwarfare/init/ModEntities##Lambda_4_343(), MobCategory.CREATURE)
         .setTrackingRange(64)
         .setUpdateInterval(3)
         .fireImmune()
         .eyeHeight(1.57F)
         .sized(0.875F, 2.0F)
         TARGET = var0.register("target", var10002)
      val var1: ModEntities = INSTANCE
      var10002 = Builder.of(com/atsuishio/superbwarfare/init/ModEntities##Lambda_5_343(), MobCategory.CREATURE)
         .setTrackingRange(64)
         .setUpdateInterval(3)
         .fireImmune()
         .eyeHeight(1.57F)
         .sized(0.875F, 2.0F)
         DPS_GENERATOR = var1.register("dps_generator", var10002)
      val var2: ModEntities = INSTANCE
      var10002 = Builder.of(com/atsuishio/superbwarfare/init/ModEntities##Lambda_6_343(), MobCategory.MONSTER)
         .setTrackingRange(64)
         .setUpdateInterval(3)
         .sized(0.65F, 2.0F)
         .eyeHeight(1.75F)
         SENPAI = var2.register("senpai", var10002)
      val var3: ModEntities = INSTANCE
      var10002 = Builder.of(com/atsuishio/superbwarfare/init/ModEntities##Lambda_7_343(), MobCategory.MONSTER)
         .setTrackingRange(64)
         .setUpdateInterval(3)
         .sized(2.0F, 2.0F)
         .fireImmune()
         STEEL_COIL = var3.register("steel_coil", var10002)
      val var4: ModEntities = INSTANCE
      var10002 = INSTANCE.misc(<unrepresentable>.INSTANCE).setTrackingRange(64).setUpdateInterval(1).noSave().sized(1.0F, 1.0F)
      FLARE_DECOY = var4.register("flare_decoy", var10002)
      val var5: ModEntities = INSTANCE
      var10002 = INSTANCE.misc(<unrepresentable>.INSTANCE).setTrackingRange(64).setUpdateInterval(1).sized(1.0F, 1.2F)
      CATAPULT_SHUTTLE = var5.register("catapult_shuttle", var10002)
      val var6: ModEntities = INSTANCE
      var10002 = INSTANCE.misc(<unrepresentable>.INSTANCE).setTrackingRange(64).setUpdateInterval(1).noSave().noSummon().fireImmune().sized(0.05F, 0.05F)
      PRISMATIC_BOLT = var6.register("prismatic_bolt", var10002)
      val var7: ModEntities = INSTANCE
      var10002 = INSTANCE.misc(<unrepresentable>.INSTANCE).setTrackingRange(64).setUpdateInterval(1).noSave().sized(5.5F, 5.5F)
      SMOKE_DECOY = var7.register("smoke_decoy", var10002)
      val var8: ModEntities = INSTANCE
      var10002 = INSTANCE.misc(<unrepresentable>.INSTANCE).setTrackingRange(64).setUpdateInterval(1).sized(0.25F, 0.25F)
      CLAYMORE = var8.register("claymore", var10002)
      val var9: ModEntities = INSTANCE
      var10002 = INSTANCE.misc(<unrepresentable>.INSTANCE).setTrackingRange(32).setUpdateInterval(1).sized(0.12F, 0.05F)
      BLU_43 = var9.register("blu_43", var10002)
      val var10: ModEntities = INSTANCE
      var10002 = INSTANCE.misc(<unrepresentable>.INSTANCE).setTrackingRange(32).setUpdateInterval(1).sized(0.5F, 0.15F)
      TM_62 = var10.register("tm_62", var10002)
      val var11: ModEntities = INSTANCE
      var10002 = INSTANCE.misc(<unrepresentable>.INSTANCE).setTrackingRange(64).setUpdateInterval(1).sized(0.2F, 0.7F)
      PTKM_1R = var11.register("ptkm_1r", var10002)
      val var12: ModEntities = INSTANCE
      var10002 = INSTANCE.misc(<unrepresentable>.INSTANCE).setTrackingRange(64).setUpdateInterval(1).sized(0.25F, 0.25F)
      C4 = var12.register("c4", var10002)
      val var13: ModEntities = INSTANCE
      var10002 = INSTANCE.misc(<unrepresentable>.INSTANCE).setTrackingRange(64).setUpdateInterval(1).sized(0.4F, 0.2F)
      MEDICAL_KIT = var13.register("medical_kit", var10002)
      val var14: ModEntities = INSTANCE
      var10002 = INSTANCE.misc(<unrepresentable>.INSTANCE).setTrackingRange(10).eyeHeight(0.0F).setUpdateInterval(Integer.MAX_VALUE).sized(0.5F, 0.5F)
      EDD = var14.register("edd", var10002)
      val var15: ModEntities = INSTANCE
      var10002 = INSTANCE.fastProjectile(<unrepresentable>.INSTANCE, true).sized(0.25F, 0.25F)
      TASER_BULLET = var15.register("taser_bullet", var10002)
      val var16: ModEntities = INSTANCE
      var10002 = INSTANCE.fastProjectile(<unrepresentable>.INSTANCE, true).sized(0.1F, 0.1F)
      WHITE_PHOSPHORUS_PROJECTILE = var16.register("white_phosphorus_projectile", var10002)
      val var17: ModEntities = INSTANCE
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.75F, 0.75F)
      SUPER_STAR_PROJECTILE = var17.register("super_star_projectile", var10002)
      val var18: ModEntities = INSTANCE
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.25F, 0.25F)
      SMALL_CANNON_SHELL = var18.register("small_cannon_shell", var10002)
      val var19: ModEntities = INSTANCE
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.5F, 0.5F)
      RPG_ROCKET_TBG = var19.register("rpg_rocket_tbg", var10002)
      val var20: ModEntities = INSTANCE
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.5F, 0.5F)
      RPG_ROCKET_STANDARD = var20.register("rpg_rocket_standard", var10002)
      val var21: ModEntities = INSTANCE
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.5F, 0.5F)
      MORTAR_SHELL = var21.register("mortar_shell", var10002)
      val var22: ModEntities = INSTANCE
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.25F, 0.25F).noSave()
      PROJECTILE = var22.register("projectile", var10002)
      val var23: ModEntities = INSTANCE
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.75F, 0.75F)
      CANNON_SHELL = var23.register("cannon_shell", var10002)
      val var24: ModEntities = INSTANCE
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.5F, 0.5F)
      GUN_GRENADE = var24.register("gun_grenade", var10002)
      val var25: ModEntities = INSTANCE
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.5F, 0.5F)
      GRAPESHOT = var25.register("grapeshot", var10002)
      val var26: ModEntities = INSTANCE
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(1.0F, 1.0F)
      MELON_BOMB = var26.register("melon_bomb", var10002)
      val var27: ModEntities = INSTANCE
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.5F, 0.5F)
      PTKM_PROJECTILE = var27.register("ptkm_projectile", var10002)
      val var28: ModEntities = INSTANCE
      var10002 = INSTANCE.fastProjectile(<unrepresentable>.INSTANCE, true).sized(0.3F, 0.3F)
      HAND_GRENADE = var28.register("hand_grenade", var10002)
      val var29: ModEntities = INSTANCE
      var10002 = INSTANCE.fastProjectile(<unrepresentable>.INSTANCE, true).sized(0.3F, 0.3F)
      RGO_GRENADE = var29.register("rgo_grenade", var10002)
      val var30: ModEntities = INSTANCE
      var10002 = INSTANCE.fastProjectile(<unrepresentable>.INSTANCE, true).sized(0.3F, 0.3F)
      M18_SMOKE_GRENADE = var30.register("m18_smoke_grenade", var10002)
      val var31: ModEntities = INSTANCE
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.5F, 0.5F)
      JAVELIN_MISSILE = var31.register("javelin_missile", var10002)
      val var32: ModEntities = INSTANCE
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.5F, 0.5F)
      IGLA_MISSILE = var32.register("igla_9k38_missile", var10002)
      val var33: ModEntities = INSTANCE
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.5F, 0.5F)
      RU_9M336_MISSILE = var33.register("ru_9m336_missile", var10002)
      val var34: ModEntities = INSTANCE
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.75F, 0.75F)
      RU_9M100_MISSILE = var34.register("ru_9m100_missile", var10002)
      val var35: ModEntities = INSTANCE
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(1.0F, 1.0F)
      RU_3M14_MISSILE = var35.register("ru_3m14_missile", var10002)
      val var36: ModEntities = INSTANCE
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.5F, 0.5F)
      FIM_92_MISSILE = var36.register("fim_92_missile", var10002)
      val var37: ModEntities = INSTANCE
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.75F, 0.75F)
      AGM_65 = var37.register("agm_65", var10002)
      val var38: ModEntities = INSTANCE
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.75F, 0.75F)
      KH_39 = var38.register("kh_39", var10002)
      val var39: ModEntities = INSTANCE
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.5F, 0.5F)
      SMALL_ROCKET = var39.register("small_rocket", var10002)
      val var40: ModEntities = INSTANCE
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.5F, 0.5F)
      MEDIUM_ROCKET = var40.register("medium_rocket", var10002)
      val var41: ModEntities = INSTANCE
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).fireImmune().sized(0.5F, 0.5F)
      WIRE_GUIDE_MISSILE = var41.register("wire_guide_missile", var10002)
      val var42: ModEntities = INSTANCE
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).fireImmune().sized(0.5F, 0.5F)
      SWARM_DRONE = var42.register("swarm_drone", var10002)
      val var43: ModEntities = INSTANCE
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.8F, 0.8F)
      MK_82 = var43.register("mk_82", var10002)
      val var44: ModEntities = INSTANCE
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.7F, 0.7F)
      SC_250 = var44.register("sc_250", var10002)
      val var45: ModEntities = INSTANCE
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.4F, 0.4F)
      SC_50 = var45.register("sc_50", var10002)
      val var46: ModEntities = INSTANCE
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.8F, 0.8F)
      MK_84 = var46.register("mk_84", var10002)
      val var47: ModEntities = INSTANCE
      var10002 = fastProjectile$default(INSTANCE, <unrepresentable>.INSTANCE, false, 2, null).sized(0.8F, 0.8F)
      BOR_57 = var47.register("bor_57", var10002)
      val var48: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(1.0F, 1.5F)
      TYPE_63 = var48.register("type_63", var10002)
      val var49: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(3.4F, 3.5F)
      MK_42 = var49.register("mk_42", var10002)
      val var50: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(2.8F, 2.4F)
      HPJ_11 = var50.register("hpj_11", var10002)
      val var51: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(4.5F, 2.8F)
      MLE_1934 = var51.register("mle_1934", var10002)
      val var52: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(7.0F, 4.4375F)
      BL_132 = var52.register("bl_132", var10002)
      val var53: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(13.0F, 4.2F)
      ANNIHILATOR = var53.register("annihilator", var10002)
      val var54: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(0.9F, 1.65F)
      LASER_TOWER = var54.register("laser_tower", var10002)
      val var55: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(1.75F, 3.3F)
      WAVEFORCE_TOWER = var55.register("waveforce_tower", var10002)
      val var56: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(0.5F, 1.35F)
      TOW = var56.register("tow", var10002)
      val var57: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(3.0F, 2.0F)
      SPEEDBOAT = var57.register("speedboat", var10002)
      val var58: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(1.4F, 0.6F)
      TINY_SPEEDBOAT = var58.register("tiny_speedboat", var10002)
      val var59: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(1.0F, 1.0F)
      WHEEL_CHAIR = var59.register("wheel_chair", var10002)
      val var60: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle().sized(2.8F, 2.45F)
      LAV_150 = var60.register("lav_150", var10002)
      val var61: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle().sized(2.8F, 2.35F)
      LAV_AD = var61.register("lav_ad", var10002)
      val var62: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle().sized(2.8F, 2.35F)
      LAV_25 = var62.register("lav_25", var10002)
      val var63: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle().sized(3.6F, 2.1F)
      BMP_2 = var63.register("bmp_2", var10002)
      val var64: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle().sized(3.6F, 2.3F)
      BRADLEY = var64.register("bradley", var10002)
      val var65: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(4.62F, 2.2F)
      ZTZ_99A = var65.register("ztz_99a", var10002)
      val var66: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(4.62F, 2.0F)
      T_90A = var66.register("t_90a", var10002)
      val var67: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(4.62F, 2.0F)
      M_1A_2 = var67.register("m_1a_2", var10002)
      val var68: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(5.75F, 4.0625F)
      YX_100 = var68.register("yx_100", var10002)
      val var69: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(5.0F, 2.6F)
      PRISM_TANK = var69.register("prism_tank", var10002)
      val var70: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(4.6F, 3.25F)
      PLZ_05 = var70.register("plz_05", var10002)
      val var71: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(13.0F, 4.0F)
      FH_77BW = var71.register("fh_77bw", var10002)
      val var72: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(1.05F, 1.0F)
      TOM_6 = var72.register("tom_6", var10002)
      val var73: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle().sized(2.25F, 2.175F)
      AH_6 = var73.register("ah_6", var10002)
      val var74: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle().sized(3.375F, 3.375F)
      MI_28 = var74.register("mi_28", var10002)
      val var75: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle().sized(1.0F, 1.0F)
      KV_16 = var75.register("kv_16", var10002)
      val var76: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(3.0F, 2.5F)
      JU_87 = var76.register("ju_87", var10002)
      val var77: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(3.375F, 2.625F)
      A_10A = var77.register("a_10a", var10002)
      val var78: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle().sized(3.375F, 2.625F)
      J_16 = var78.register("j_16", var10002)
      val var79: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(12.5F, 6.8125F)
      AC_130H = var79.register("ac_130h", var10002)
      val var80: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(3.0F, 5.25F)
      AIR_SHEEP = var80.register("air_sheep", var10002)
      val var81: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(4.0F, 4.0F)
      HAPPIEST_GHAST = var81.register("happiest_ghast", var10002)
      val var82: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(22.0F, 26.0F)
      KIROV = var82.register("kirov", var10002)
      val var83: ModEntities = INSTANCE
      var10002 = INSTANCE.misc(<unrepresentable>.INSTANCE).setTrackingRange(512).setUpdateInterval(1).sized(0.6F, 0.2F)
      DRONE = var83.register("drone", var10002)
      val var84: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(0.8F, 1.4F)
      MORTAR = var84.register("mortar", var10002)
      val var85: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(2.0F, 1.875F)
      VEHICLE_ASSEMBLING_TABLE = var85.register("vehicle_assembling_table", var10002)
      val var86: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(2.4F, 2.0F)
      SODAYO_PICK_UP = var86.register("sodayo_pick_up", var10002)
      val var87: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(2.4F, 2.0F)
      SODAYO_PICK_UP_HMG = var87.register("sodayo_pick_up_hmg", var10002)
      val var88: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(2.4F, 2.0F)
      SODAYO_PICK_UP_ROCKET = var88.register("sodayo_pick_up_rocket", var10002)
      val var89: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(2.4F, 2.0F)
      SODAYO_PICK_UP_TOW = var89.register("sodayo_pick_up_tow", var10002)
      val var90: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(2.6F, 3.0F)
      TRUCK = var90.register("truck", var10002)
      val var91: ModEntities = INSTANCE
      var10002 = INSTANCE.vehicle(<unrepresentable>.INSTANCE).sized(2.4F, 1.2F)
      TURRET_WRECK = var91.register("turret_wreck", var10002)
   }
}
