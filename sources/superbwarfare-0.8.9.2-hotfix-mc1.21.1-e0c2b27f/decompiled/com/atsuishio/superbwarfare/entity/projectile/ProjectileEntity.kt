package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.api.event.ProjectileHitEvent
import com.atsuishio.superbwarfare.client.lighting.ClientLightingHandler
import com.atsuishio.superbwarfare.client.particle.BulletDecalOption
import com.atsuishio.superbwarfare.config.server.ProjectileConfig
import com.atsuishio.superbwarfare.entity.EntityUtilKt
import com.atsuishio.superbwarfare.entity.OBBEntity
import com.atsuishio.superbwarfare.entity.living.DPSGeneratorEntity
import com.atsuishio.superbwarfare.entity.living.TargetEntity
import com.atsuishio.superbwarfare.entity.mixin.OBBHitter
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModParticleTypes
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.item.weapon.BeastItem
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage
import com.atsuishio.superbwarfare.resource.model.ProjectileModelReloadListener
import com.atsuishio.superbwarfare.tools.CustomExplosion
import com.atsuishio.superbwarfare.tools.DamageHandlerKt
import com.atsuishio.superbwarfare.tools.HitboxHelper
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.OBB
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.tools.VectorTool
import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.atsuishio.superbwarfare.tools.WaterSplashUtil
import com.atsuishio.superbwarfare.world.phys.EntityResult
import com.atsuishio.superbwarfare.world.phys.ExtendedEntityRayTraceResult
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakedBedrockModel
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import java.util.ArrayList
import java.util.function.Predicate
import java.util.function.Supplier
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Holder
import net.minecraft.core.Position
import net.minecraft.core.RegistryAccess
import net.minecraft.core.particles.BlockParticleOption
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientboundSoundPacket
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.network.syncher.SynchedEntityData.Builder
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.util.RandomSource
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.level.gameevent.GameEvent.Context
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.HitResult.Type
import net.neoforged.neoforge.entity.PartEntity
import net.neoforged.neoforge.event.EventHooks
import org.jetbrains.annotations.NotNull
import org.joml.Vector3d

@SourceDebugExtension(["SMAP\nProjectileEntity.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ProjectileEntity.kt\ncom/atsuishio/superbwarfare/entity/projectile/ProjectileEntity\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,966:1\n1011#2,2:967\n1563#2:969\n1634#2,3:970\n*S KotlinDebug\n*F\n+ 1 ProjectileEntity.kt\ncom/atsuishio/superbwarfare/entity/projectile/ProjectileEntity\n*L\n359#1:967,2\n890#1:969\n890#1:970,3\n*E\n"])
public open class ProjectileEntity(entityType: EntityType<out ProjectileEntity>, level: Level) : Projectile(entityType, level),
   IBulletProperties,
   IAdvancedHitDetection,
   IFastMotionSync {
   public open val modelInstance: BakedModelInstance?

   protected final var damageValue: Float
      internal set

   protected final var headShotValue: Float
      internal set

   protected final var legShotValue: Float
      internal set

   protected final var beastValue: Boolean
      internal set

   protected final var isZoomValue: Boolean
      internal set

   protected final var explosionDamageValue: Float
      internal set

   protected final var fireLevelValue: Int
      internal set

   protected final var dragonBreathValue: Boolean
      internal set

   protected final var knockbackValue: Float
      internal set

   protected final var velocityValue: Float
      internal set

   protected final var forceKnockbackValue: Boolean
      internal set

   protected final var lifeValue: Int
      internal set

   protected final var bypassArmorRateValue: Float
      internal set

   protected final var penetratingValue: Boolean
      internal set

   protected final var underwaterMotionScaleValue: Float
      internal set

   protected final var explosionDestroyValue: Boolean
      internal set

   private final val mobEffects: ArrayList<Supplier<MobEffectInstance>>

   public final var gunItemId: String?
      private set

   private final var gravity: Float

   init {
      val var10001: BakedBedrockModel = ProjectileModelReloadListener.INSTANCE.getModel(MODEL)
      this.modelInstance = if (var10001 != null) var10001.createInstance() else null
      this.damageValue = 1.0F
      this.headShotValue = 1.0F
      this.legShotValue = 0.5F
      this.knockbackValue = 0.05F
      this.velocityValue = 20.0F
      this.lifeValue = 40
      this.underwaterMotionScaleValue = 0.75F
      this.explosionDestroyValue = true
      this.mobEffects = ArrayList<>()
      this.gravity = 0.05F
      this.noCulling = true
   }

   protected final var explosionRadiusValue: Float
      protected final get() {
         return EntityUtilKt.<java.lang.Number>getValue(EXPLOSION_RADIUS, this, $$delegatedProperties[0]).floatValue()
      }

      protected final set(<set-?>) {
         EntityUtilKt.setValue(EXPLOSION_RADIUS, this, $$delegatedProperties[0], var1)
      }


   @JvmStatic
   fun `getExplosionRadiusValue$delegate`(var0: ProjectileEntity) {
      EXPLOSION_RADIUS
   }

   public override fun getDamage(): Float {
      return this.damageValue
   }

   public override fun setDamage(value: Float) {
      this.damageValue = value
   }

   public override fun getHeadShot(): Float {
      return this.headShotValue
   }

   public override fun setHeadShot(value: Float) {
      this.headShotValue = value
   }

   public override fun getLegShot(): Float {
      return this.legShotValue
   }

   public override fun setLegShot(value: Float) {
      this.legShotValue = value
   }

   public override fun isBeast(): Boolean {
      return this.beastValue
   }

   public override fun setBeast(value: Boolean) {
      this.beastValue = value
   }

   public override fun isZoom(): Boolean {
      return this.isZoomValue
   }

   public override fun setZoom(value: Boolean) {
      this.isZoomValue = value
   }

   public override fun getExplosionDamage(): Float {
      return this.explosionDamageValue
   }

   public override fun setExplosionDamage(value: Float) {
      this.explosionDamageValue = value
   }

   public override fun getExplosionRadius(): Float {
      return this.explosionRadiusValue
   }

   public override fun setExplosionRadius(value: Float) {
      this.explosionRadiusValue = value
   }

   public override fun getFireLevel(): Int {
      return this.fireLevelValue
   }

   public override fun setFireLevel(value: Int) {
      this.fireLevelValue = value
   }

   public override fun isDragonBreath(): Boolean {
      return this.dragonBreathValue
   }

   public override fun setDragonBreath(value: Boolean) {
      this.dragonBreathValue = value
   }

   public override fun getKnockback(): Float {
      return this.knockbackValue
   }

   public override fun setKnockback(value: Float) {
      this.knockbackValue = value
   }

   public override fun getVelocity(): Float {
      return this.velocityValue
   }

   public override fun setVelocity(value: Float) {
      this.velocityValue = value
   }

   public override fun isForceKnockback(): Boolean {
      return this.forceKnockbackValue
   }

   public override fun setForceKnockback(value: Boolean) {
      this.forceKnockbackValue = value
   }

   public override fun getLife(): Int {
      return this.lifeValue
   }

   public override fun setLife(value: Int) {
      this.lifeValue = value
   }

   public override fun getBypassArmorRate(): Float {
      return this.bypassArmorRateValue
   }

   public override fun setBypassArmorRate(value: Float) {
      this.bypassArmorRateValue = value
   }

   public override fun isPenetrating(): Boolean {
      return this.penetratingValue
   }

   public override fun setPenetrating(value: Boolean) {
      this.penetratingValue = value
   }

   public override fun getUnderwaterMotionScale(): Float {
      return this.underwaterMotionScaleValue
   }

   public override fun setUnderwaterMotionScale(value: Float) {
      this.underwaterMotionScaleValue = value
   }

   public override fun hasExplosionDestroy(): Boolean {
      return this.explosionDestroyValue
   }

   public override fun setExplosionDestroy(value: Boolean) {
      this.explosionDestroyValue = value
   }

   public constructor(level: Level)  {
      val var10001: Any = ModEntities.PROJECTILE.get()
      this(var10001 as EntityType<out ProjectileEntity>, level)
   }

   public override fun getHitResult(entity: Entity, startVec: Vec3, endVec: Vec3): EntityResult? {
      val expandHeight: Double = if (entity is Player && !(entity as Player).isCrouching()) 0.0625 else 0.0
      var hitPos: Vec3 = null
      if (entity is OBBEntity && !(entity as OBBEntity).enableAABB()) {
         for (var18 in (entity as OBBEntity).getOBBs()) {
            if (var18.part != OBB.Part.COLLISION) {
               val var10000: Vector3d = var18.clip(VectorToolKt.toVector3d(startVec), VectorToolKt.toVector3d(endVec)).orElse(null)
               if (var10000 != null) {
                  val var23: Vec3 = VectorToolKt.toVec3(var10000)
                  hitPos = var23
                  val bodyHeight: Level = this.level()
                  if (bodyHeight is ServerLevel) {
                     (bodyHeight as ServerLevel)
                        .playSound(null, BlockPos.containing(var23 as Position), ModSounds.HIT.get() as SoundEvent, SoundSource.PLAYERS, 1.0F, 1.0F)
                        val var26: ServerLevel = bodyHeight as ServerLevel
                     var var10001: ParticleOptions = (ParticleOptions)ModParticleTypes.FIRE_STAR.get()
                     ParticleTool.sendParticle(var26, var10001, var23.x, var23.y, var23.z, 2, 0.0, 0.0, 0.0, 0.2, false)
                     val var27: ServerLevel = bodyHeight as ServerLevel
                     var10001 = ParticleTypes.SMOKE
                     ParticleTool.sendParticle(var27, var10001, var23.x, var23.y, var23.z, 2, 0.0, 0.0, 0.0, 0.01, false)
                  }

                  OBBHitter.Companion.getInstance(this as Entity).sbw$setCurrentHitPart(var18.part)
               }
            }
         }
      } else {
         var hitBoxPos: AABB = entity.getBoundingBox()
         var headshot: Vec3 = Vec3(entity.getX() - entity.xOld, entity.getY() - entity.yOld, entity.getZ() - entity.zOld)
         val legShot: Entity = this.getOwner()
         if (entity is ServerPlayer && legShot is ServerPlayer) {
            val eyeHeight: Int = Mth.floor((double)latency / 1000.0 * 20.0 + 0.5)
            hitBoxPos = HitboxHelper.getBoundingBox(entity as Player, eyeHeight)
            headshot = HitboxHelper.getVelocity(entity as Player, eyeHeight)
         }

         hitBoxPos = hitBoxPos.expandTowards(0.0, expandHeight, 0.0).expandTowards(headshot.x, headshot.y, headshot.z)
         if (entity is ServerPlayer) {
            if ((entity as ServerPlayer).getVehicle() != null) {
               hitBoxPos = hitBoxPos.move(headshot.multiply(3.0 / (double)2, 3.0 / (double)2, 3.0 / (double)2))
            }

            hitBoxPos = hitBoxPos.move(headshot.multiply(3.0, 3.0, 3.0))
         }

         if (entity.getVehicle() != null) {
            hitBoxPos = hitBoxPos.move(headshot.multiply(-2.5, -2.5, -2.5))
         }

         hitBoxPos = hitBoxPos.move(headshot.multiply(-5.0, -5.0, -5.0))
         if (this.isBeast()) {
            hitBoxPos = hitBoxPos.inflate(3.0)
         }

         hitPos = hitBoxPos.clip(startVec, endVec).orElse(null) as Vec3
      }

      if (hitPos == null) {
         return null
      } else {
         val var17: Vec3 = hitPos.subtract(entity.position())
         var var19: Boolean = false
         var var21: Boolean = false
         val var24: Float = entity.getEyeHeight()
         val var25: Float = entity.getBbHeight()
         if (var24 - 0.25 < var17.y && var17.y < var24 + 0.3 && entity is LivingEntity) {
            var19 = true
         }

         if (var17.y < 0.33 * var25 && entity is LivingEntity) {
            var21 = true
         }

         return EntityResult(entity, hitPos, var19, var21)
      }
   }

   protected open fun defineSynchedData(builder: Builder) {
      builder.define(COLOR_R, 1.0F)
      builder.define(COLOR_G, 0.87058824F)
      builder.define(COLOR_B, 0.15294118F)
      builder.define(EXPLOSION_RADIUS, 0.0F)
   }

   public open fun tick() {
      super.tick()
      this.updateHeading()
      val vec: Vec3 = this.getDeltaMovement()
      val level: Level = this.level()
      if (!level.isClientSide()) {
         val l: Vec3 = this.position()
         var endVec: Vec3 = l.add(this.getDeltaMovement())
         val var10000: IAdvancedHitDetection.Companion = IAdvancedHitDetection.Companion
         val var10002: ClipContext = ClipContext(l, endVec, Block.COLLIDER, Fluid.ANY, this as Entity)
         val var10003: Predicate
         if (this.isPenetrating() || this.isBeast()) {
            var10003 = { it: BlockState ->
               true
            }
         } else if (ProjectileConfig.PROJECTILE_DESTROY_BLOCKS.get() as java.lang.Boolean) {
            var10003 = IGNORE_LIST.and({ input: BlockState ->
               !input.is(ModTags.Blocks.BULLET_CAN_DESTROY)
            })
         } else {
            var10003 = IGNORE_LIST
         }

         val i: Pair = var10000.rayTraceBlocksWithFluid(level, var10002, var10003)
         val blockHitResult: BlockHitResult = i.component1() as BlockHitResult
         val startPos: BlockHitResult = i.component2() as BlockHitResult
         var pos: HitResult = blockHitResult as HitResult
         if (blockHitResult as HitResult != null && (blockHitResult as HitResult).getType() != Type.MISS) {
            endVec = pos.getLocation()
         }

         val entityResults: java.util.List = this.findEntitiesOnPath(l, endVec)
         if (this.getOwner() != null && entityResults.size() > 1) {
            CollectionsKt.sortWith(entityResults, ProjectileEntity$tick$$inlined$sortBy$1(this))
         }

         for (var22 in entityResults) {
            pos = ExtendedEntityRayTraceResult(var22) as HitResult
            val resEntity: Entity = (pos as ExtendedEntityRayTraceResult).getEntity()
            val shooter: Entity = this.getOwner()
            if (resEntity is Player && shooter is Player && !(shooter as Player).canHarmPlayer(resEntity as Player)) {
               pos = null
            }

            if (pos != null) {
               if (EventHooks.onProjectileImpact(this, pos)) {
                  continue
               }

               this.onHit(pos)
            }

            if (!this.isBeast()) {
               this.bypassArmorRateValue -= 0.2F
               if (this.bypassArmorRateValue < 0.8F
                  && pos != null
                  && (
                     resEntity !is TargetEntity
                        || ((resEntity as TargetEntity).getEntityData().get(TargetEntity.DOWN_TIME) as java.lang.Number).intValue() <= 0
                  )
                  && (
                     resEntity !is DPSGeneratorEntity
                        || ((resEntity as DPSGeneratorEntity).getEntityData().get(DPSGeneratorEntity.DOWN_TIME) as java.lang.Number).intValue() <= 0
                  )) {
                  break
               }
            }
         }

         if (entityResults.isEmpty() && pos != null) {
            this.onHit(pos)
         }

         val var10001: Vec3 = startPos.getLocation()
         this.onHitWater(var10001, startPos)
         this.setPos(this.getX() + vec.x, this.getY() + vec.y, this.getZ() + vec.z)
      } else {
         this.setPosRaw(this.getX() + vec.x, this.getY() + vec.y, this.getZ() + vec.z)
         ClientLightingHandler.handleProjectileTick(this as Entity)
      }

      this.setDeltaMovement(this.getDeltaMovement().add(0.0, -((double)this.gravity), 0.0))
      if (this.tickCount > this.lifeValue) {
         this.discard()
      }

      if (this.fireLevelValue > 0 && this.dragonBreathValue && level is ServerLevel) {
         val var14: Double = this.tickCount * 0.08 * (Math.random() - 0.5)
         val var23: ServerLevel = level as ServerLevel
         val var25: SimpleParticleType = ParticleTypes.FLAME
         ParticleTool.sendParticle(
            var23,
            var25 as ParticleOptions,
            (this.xo + this.getX()) / (double)2 + var14,
            (this.yo + this.getY()) / (double)2 + var14,
            (this.zo + this.getZ()) / (double)2 + var14,
            0,
            this.getDeltaMovement().x,
            this.getDeltaMovement().y,
            this.getDeltaMovement().z,
            Math.max(this.getDeltaMovement().length() - 1.1 * (double)this.tickCount, 0.2),
            true
         )
      }

      if (level is ServerLevel) {
         val var26: Vec3 = this.position()
         if (VectorTool.isInLiquid(level, var26)) {
            this.setDeltaMovement(this.getDeltaMovement().scale(RangesKt.coerceIn((double)this.underwaterMotionScaleValue, 0.0, 1.0)))
         }

         if (this.isInWater()) {
            val var15: Double = this.getDeltaMovement().length()
            var var16: Double = 0.0

            while (var16 < var15) {
               val var18: Vec3 = Vec3(this.xo, this.yo, this.zo).add(this.getDeltaMovement().normalize().scale(var16))
               val var24: ServerLevel = level as ServerLevel
               val var27: SimpleParticleType = ParticleTypes.BUBBLE_COLUMN_UP
               ParticleTool.sendParticle(var24, var27 as ParticleOptions, var18.x, var18.y, var18.z, 1, 0.0, 0.0, 0.0, 0.001, true)
               var16 += 1.0
            }
         }
      }

      this.syncMotion()
   }

   protected open fun onHit(result: HitResult) {
      if (result is BlockHitResult) {
         val entity: Level = this.level()
         if ((result as BlockHitResult).getType() === Type.MISS) {
            return
         }

         val resultPos: BlockPos = (result as BlockHitResult).getBlockPos()
         val state: BlockState = entity.getBlockState(resultPos)
         val event: SoundEvent = state.getBlock().getSoundType(state, entity as LevelReader, resultPos, this as Entity).getBreakSound()
         val hitVec: Vec3 = (result as BlockHitResult).getLocation()
         entity.playSound(null, hitVec.x, hitVec.y, hitVec.z, event, SoundSource.AMBIENT, 1.0F, 1.0F)
         entity.gameEvent(GameEvent.PROJECTILE_LAND as Holder, hitVec, Context.of(this as Entity, state))
         this.onHitBlock(result as BlockHitResult)
         if (this.fireLevelValue > 0 && entity is ServerLevel) {
            val var10000: ServerLevel = entity as ServerLevel
            val var10001: SimpleParticleType = ParticleTypes.LAVA
            ParticleTool.sendParticle(var10000, var10001 as ParticleOptions, hitVec.x, hitVec.y, hitVec.z, 3, 0.0, 0.0, 0.0, 0.5, true)
         }
      }

      if (result is EntityHitResult) {
         val var7: Entity = (result as EntityHitResult).getEntity()
         if (var7 == this.getOwner()) {
            return
         }

         if (this.getOwner() is Player) {
            val var8: Entity = this.getOwner()
            if (var7.hasIndirectPassenger(var8)) {
               return
            }
         }

         this.level().gameEvent(GameEvent.PROJECTILE_LAND as Holder, (result as EntityHitResult).getLocation(), Context.of(this as Entity, null))
         this.onHitEntity(result as EntityHitResult)
      }
   }

   protected fun onHitWater(location: Vec3, result: BlockHitResult) {
      val level: Level = this.level()
      if (level is ServerLevel) {
         WaterSplashUtil.handleFluidImpact(level as ServerLevel, this, location, result, this.damageValue, false)
      }
   }

   protected open fun onHitBlock(result: BlockHitResult) {
      val level: Level = this.level()
      val pos: BlockPos = result.getBlockPos()
      val face: Direction = result.getDirection()
      val state: BlockState = level.getBlockState(pos)
      val location: Vec3 = result.getLocation()
      val var10005: Entity = this.getOwner()
      val var10006: Projectile = this
      if (!MinecraftUtil.postEvent(ProjectileHitEvent.HitBlock(pos, state, face, var10005, var10006, location)).isCanceled()) {
         state.onProjectileHit(level, state, result, this)
         if (level is ServerLevel) {
            if (this.explosionDamageValue > 0.0F) {
               CustomExplosion.Builder(this as Entity)
                  .attacker(this.getOwner())
                  .damage(this.explosionDamageValue)
                  .radius(this.explosionRadiusValue)
                  .position(location)
                  .beast(this.isBeast())
                  .destroyBlock(this.explosionDestroyValue)
                  .explode()
               }

            val dir: Vec3 = Vec3(face.getStepX(), face.getStepY(), face.getStepZ())
            if (this.isBeast()) {
               val var10000: ServerLevel = level as ServerLevel
               val var10001: SimpleParticleType = ParticleTypes.END_ROD
               ParticleTool.sendParticle(var10000, var10001 as ParticleOptions, location.x, location.y, location.z, 15, 0.1, 0.1, 0.1, 0.05, true)
            } else {
               val var10002: Direction = result.getDirection()
               val var10003: BlockPos = result.getBlockPos()
               val var10004: Any = this.entityData.get(COLOR_R)
               val var15: Float = (var10004 as java.lang.Number).floatValue()
               val var16: Any = this.entityData.get(COLOR_G)
               val var17: Float = (var16 as java.lang.Number).floatValue()
               val var18: Any = this.entityData.get(COLOR_B)
               ParticleTool.sendParticle(
                  level as ServerLevel,
                  BulletDecalOption(var10002, var10003, var15, var17, (var18 as java.lang.Number).floatValue()),
                  location.x,
                  location.y,
                  location.z,
                  1,
                  0.0,
                  0.0,
                  0.0,
                  0.0,
                  true
               )
               this.summonVectorParticle(level as ServerLevel, state, location, dir)
            }

            (level as ServerLevel)
               .playSound(null, BlockPos((int)location.x, (int)location.y, (int)location.z), ModSounds.LAND.get() as SoundEvent, SoundSource.BLOCKS, 1.0F, 1.0F)
               this.discard()
         }
      }
   }

   public open fun summonVectorParticle(serverLevel: ServerLevel, state: BlockState, pos: Vec3, dir: Vec3) {
      val particleData: BlockParticleOption = BlockParticleOption(ParticleTypes.BLOCK, state)

      repeat(6) { blockPos ->
         val soundType: Vec3 = this.randomVec(dir, 40.0)
         ParticleTool.sendParticle(
            serverLevel,
            particleData as ParticleOptions,
            pos.x + 0.05 * (double)blockPos * dir.x,
            pos.y + 0.05 * (double)blockPos * dir.y,
            pos.z + 0.05 * (double)blockPos * dir.z,
            0,
            soundType.x,
            soundType.y,
            soundType.z,
            10.0,
            true
         )
      }

      repeat(2) { var10 ->
         val var12: Vec3 = this.randomVec(dir, 20.0)
         val var10001: SimpleParticleType = ParticleTypes.SMOKE
         ParticleTool.sendParticle(serverLevel, var10001 as ParticleOptions, pos.x, pos.y, pos.z, 0, var12.x, var12.y, var12.z, 0.05, true)
      }

      val var13: SoundType = state.getSoundType(serverLevel as LevelReader, BlockPos.containing(pos as Position), null)
      if (var13 === SoundType.METAL
         || var13 === SoundType.ANVIL
         || var13 === SoundType.CHAIN
         || var13 === SoundType.COPPER
         || var13 === SoundType.NETHERITE_BLOCK) {
         serverLevel.playSound(null, pos.x, pos.y, pos.z, ModSounds.HIT.get() as SoundEvent, SoundSource.BLOCKS, 2.0F, 1.0F)

         repeat(2) { i ->
            val vec3: Vec3 = this.randomVec(dir, 80.0)
            val var14: Any = ModParticleTypes.FIRE_STAR.get()
            ParticleTool.sendParticle(serverLevel, var14 as ParticleOptions, pos.x, pos.y, pos.z, 0, vec3.x, vec3.y, vec3.z, 0.2 + 0.1 * Math.random(), true)
         }
      }
   }

   public fun randomVec(vec3: Vec3, spread: Double): Vec3 {
      val var10000: VectorTool = VectorTool.INSTANCE
      val var10001: RandomSource = this.random
      return var10000.randomSpreadVec(var10001, vec3, spread)
   }

   protected open fun onHitEntity(result: EntityHitResult) {
      if (result is ExtendedEntityRayTraceResult) {
         var var10000: Entity = (result as ExtendedEntityRayTraceResult).getEntity()
         if (var10000 != null) {
            var entity: Entity = var10000
            val headshot: Boolean = (result as ExtendedEntityRayTraceResult).headshot
            val legShot: Boolean = (result as ExtendedEntityRayTraceResult).legShot
            if (!MinecraftUtil.postEvent(ProjectileHitEvent.HitEntity(this.getOwner(), this, result as ExtendedEntityRayTraceResult)).isCanceled()) {
               if (var10000 is PartEntity) {
                  var10000 = (var10000 as PartEntity).getParent()
                  entity = var10000
               }

               if (entity is LivingEntity) {
                  entity.level()
                     .playSound(
                        null,
                        (entity as LivingEntity).getOnPos(),
                        ModSounds.MELEE_HIT.get() as SoundEvent,
                        SoundSource.PLAYERS,
                        1.0F,
                        (float)((double)2 * Math.random() - (double)1) * 0.1F + 1.0F
                     )
                     if (this.isBeast()) {
                     BeastItem.Companion.beastKill(this.getOwner(), entity)
                     return
                  }
               }

               this.damageValue = this.damageValue * (float)RangesKt.coerceIn(this.getDeltaMovement().length() / (double)this.velocityValue, 0.0, 1.0)
               val shooter: Entity = this.getOwner()
               if (headshot) {
                  if (shooter is ServerPlayer) {
                     MinecraftUtil.sendPacketTo(
                        shooter as Player,
                        ClientboundSoundPacket(
                           Holder.direct(ModSounds.HEADSHOT.get()),
                           SoundSource.PLAYERS,
                           (shooter as ServerPlayer).getX(),
                           (shooter as ServerPlayer).getY(),
                           (shooter as ServerPlayer).getZ(),
                           1.0F,
                           1.0F,
                           (shooter as ServerPlayer).level().random.nextLong()
                        ) as Packet<*>
                     )
                     MinecraftUtil.sendPacketTo(shooter as Player, ClientIndicatorMessage(1, 5))
                  }

                  this.performOnHit(entity, this.damageValue, true, (double)this.knockbackValue)
               } else {
                  if (shooter is ServerPlayer) {
                     MinecraftUtil.sendPacketTo(
                        shooter as Player,
                        ClientboundSoundPacket(
                           Holder.direct(ModSounds.INDICATION.get()),
                           SoundSource.PLAYERS,
                           (shooter as ServerPlayer).getX(),
                           (shooter as ServerPlayer).getY(),
                           (shooter as ServerPlayer).getZ(),
                           1.0F,
                           1.0F,
                           (shooter as ServerPlayer).level().random.nextLong()
                        ) as Packet<*>
                     )
                     MinecraftUtil.sendPacketTo(shooter as Player, ClientIndicatorMessage(0, 5))
                  }

                  if (legShot) {
                     if (entity is LivingEntity) {
                        if (entity is Player && (entity as Player).isCreative()) {
                           return
                        }

                        if (!entity.level().isClientSide()) {
                           (entity as LivingEntity).addEffect(MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 2, false, false))
                        }
                     }

                     this.damageValue = this.damageValue * this.legShotValue
                  }

                  this.performOnHit(entity, this.damageValue, false, (double)this.knockbackValue)
               }

               if (!this.mobEffects.isEmpty() && entity is LivingEntity) {
                  val var11: java.util.Iterator = this.mobEffects.iterator()
                  val var9: java.util.Iterator = var11

                  while (var9.hasNext()) {
                     val var12: Any = var9.next()
                     (entity as LivingEntity).addEffect((var12 as Supplier).get() as MobEffectInstance, shooter)
                  }
               }

               if (this.explosionDamageValue > 0.0F) {
                  val var13: CustomExplosion.Builder = CustomExplosion.Builder(this as Entity)
                     .attacker(shooter)
                     .damage(this.explosionDamageValue)
                     .radius(this.explosionRadiusValue)
                     val var10001: Vec3 = (result as ExtendedEntityRayTraceResult).getLocation()
                  var13.position(var10001).beast(this.isBeast()).destroyBlock(this.explosionDestroyValue).explode()
               }

               this.discard()
            }
         }
      }
   }

   public open fun shoot(living: LivingEntity?, vecX: Double, vecY: Double, vecZ: Double, velocity: Float, spread: Float) {
      val vec3: Vec3 = Vec3(vecX, vecY, vecZ)
         .normalize()
         .add(
            this.random.triangle(0.0, 0.0172275 * (double)spread),
            this.random.triangle(0.0, 0.0172275 * (double)spread),
            this.random.triangle(0.0, 0.0172275 * (double)spread)
         )
         .scale((double)velocity)
         this.setDeltaMovement(vec3)
      val d0: Double = vec3.horizontalDistance()
      this.setYRot((float)(Mth.atan2(vec3.x, vec3.z) * 180.0F / (float)Math.PI))
      this.setXRot((float)(Mth.atan2(vec3.y, d0) * 180.0F / (float)Math.PI))
      this.yRotO = this.getYRot()
      this.xRotO = this.getXRot()
   }

   public open fun updateHeading() {
      val horizontalDistance: Double = this.getDeltaMovement().horizontalDistance()
      this.setYRot((float)(Mth.atan2(this.getDeltaMovement().x(), this.getDeltaMovement().z()) * (180.0 / Math.PI)))
      this.setXRot((float)(Mth.atan2(this.getDeltaMovement().y(), horizontalDistance) * (180.0 / Math.PI)))
      this.yRotO = this.getYRot()
      this.xRotO = this.getXRot()
   }

   public override fun performDamage(entity: Entity, damage: Float, isHeadshot: Boolean) {
      val rate: Float = RangesKt.coerceIn(this.bypassArmorRateValue, 0.0F, 1.0F)
      val normalDamage: Float = damage * RangesKt.coerceIn((float)1 - rate, 0.0F, 1.0F)
      val absoluteDamage: Float = damage * RangesKt.coerceIn(rate, 0.0F, 1.0F)
      entity.invulnerableTime = 0
      val headShotModifier: Float = if (isHeadshot) this.headShotValue else 1.0F
      if (absoluteDamage > 0.0F) {
         val var8: DamageSource
         if (isHeadshot) {
            val var10001: RegistryAccess = this.level().registryAccess()
            var8 = ModDamageTypes.causeGunFireHeadshotAbsoluteDamage(var10001, this as Entity, this.getOwner())
         } else {
            val var9: RegistryAccess = this.level().registryAccess()
            var8 = ModDamageTypes.causeGunFireAbsoluteDamage(var9, this as Entity, this.getOwner())
         }

         DamageHandlerKt.forceHurt(entity, var8, absoluteDamage * headShotModifier)
         entity.invulnerableTime = 0
         if (entity is VehicleEntity && this.bypassArmorRateValue > 1.0F) {
            val var10000: VehicleEntity = entity as VehicleEntity
            val var10: RegistryAccess = this.level().registryAccess()
            var10000.hurt(
               ModDamageTypes.causeGunFireAbsoluteDamage(var10, this as Entity, this.getOwner()),
               absoluteDamage * (this.bypassArmorRateValue - (float)1) * 0.5F
            )
         }
      }

      if (normalDamage > 0.0F) {
         val var12: DamageSource
         if (isHeadshot) {
            val var11: RegistryAccess = this.level().registryAccess()
            var12 = ModDamageTypes.causeGunFireHeadshotDamage(var11, this as Entity, this.getOwner())
         } else {
            val var13: RegistryAccess = this.level().registryAccess()
            var12 = ModDamageTypes.causeGunFireDamage(var13, this as Entity, this.getOwner())
         }

         DamageHandlerKt.forceHurt(entity, var12, normalDamage * headShotModifier)
         entity.invulnerableTime = 0
      }
   }

   public open fun onAddedToLevel() {
      super.onAddedToLevel()
      if (this.level().isClientSide) {
         ClientLightingHandler.handleProjectileAdded(this as Entity)
      }
   }

   public fun shooter(shooter: Entity?): ProjectileEntity {
      this.setOwner(shooter)
      return this
   }

   public fun damage(damage: Float): ProjectileEntity {
      this.damageValue = damage
      return this
   }

   public fun velocity(velocity: Float): ProjectileEntity {
      this.velocityValue = velocity
      return this
   }

   public fun headShot(headShot: Float): ProjectileEntity {
      this.headShotValue = headShot
      return this
   }

   public fun legShot(legShot: Float): ProjectileEntity {
      this.legShotValue = legShot
      return this
   }

   public fun beast(): ProjectileEntity {
      this.beastValue = true
      return this
   }

   public fun fireBullet(fireLevel: Int, dragonBreath: Boolean): ProjectileEntity {
      this.fireLevelValue = fireLevel
      this.dragonBreathValue = dragonBreath
      return this
   }

   public fun zoom(zoom: Boolean): ProjectileEntity {
      this.isZoomValue = zoom
      return this
   }

   public fun bypassArmorRate(bypassArmorRate: Float): ProjectileEntity {
      this.bypassArmorRateValue = bypassArmorRate
      return this
   }

   public fun effect(mobEffectInstances: List<Supplier<MobEffectInstance>>): ProjectileEntity {
      this.mobEffects.addAll(mobEffectInstances)
      return this
   }

   public override fun setRGB(rgb: FloatArray) {
      this.entityData.set(COLOR_R, rgb[0])
      this.entityData.set(COLOR_G, rgb[1])
      this.entityData.set(COLOR_B, rgb[2])
   }

   public override fun getRGB(): FloatArray {
      return floatArrayOf(
         (this.entityData.get(COLOR_R) as java.lang.Number).floatValue(),
         (this.entityData.get(COLOR_G) as java.lang.Number).floatValue(),
         (this.entityData.get(COLOR_B) as java.lang.Number).floatValue()
      )
   }

   public override fun setEffects(effects: List<MobEffectInstance>) {
      val `$this$map$iv`: java.lang.Iterable = effects
      val var11: ArrayList = this.mobEffects
      val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$iv`, 10))

      for (`item$iv$iv` in `$this$map$iv`) {
         `destination$iv$iv`.add({ 
            `$it`
         })
      }

      var11.addAll(`destination$iv$iv` as java.util.List)
   }

   public override fun setCustomGravity(gravity: Float) {
      this.gravity = gravity
   }

   public open fun onRemovedFromLevel() {
      super.onRemovedFromLevel()
      if (this.level().isClientSide) {
         ClientLightingHandler.handleProjectileRemoved(this as Entity)
      }
   }

   public fun setFireBullet(fireLevel: Int, dragonBreath: Boolean) {
      this.fireLevelValue = fireLevel
      this.dragonBreathValue = dragonBreath
   }

   public fun knockback(knockback: Float): ProjectileEntity {
      this.knockbackValue = knockback
      return this
   }

   public fun forceKnockback(): ProjectileEntity {
      this.forceKnockbackValue = true
      return this
   }

   public fun setGunItemId(stack: ItemStack): ProjectileEntity {
      this.gunItemId = stack.getDescriptionId()
      return this
   }

   public fun setGunItemId(id: String?): ProjectileEntity {
      this.gunItemId = id
      return this
   }

   override fun getEffects(): MutableSet<MobEffectInstance> {
      IBulletProperties.DefaultImpls.getEffects(this)
   }

   override fun getCustomGravity(): Float {
      IBulletProperties.DefaultImpls.getCustomGravity(this)
   }

   override fun getNoHitTicks(): Int {
      IBulletProperties.DefaultImpls.getNoHitTicks(this)
   }

   override fun findEntitiesOnPath(startVec: Vec3, endVec: Vec3): MutableList<EntityResult> {
      IAdvancedHitDetection.DefaultImpls.findEntitiesOnPath(this, startVec, endVec)
   }

   override fun performAddEffect(entity: Entity, damage: Float, isHeadshot: Boolean) {
      IAdvancedHitDetection.DefaultImpls.performAddEffect(this, entity, damage, isHeadshot)
   }

   override fun performOnHit(entity: Entity, damage: Float, headshot: Boolean, knockback: Double) {
      IAdvancedHitDetection.DefaultImpls.performOnHit(this, entity, damage, headshot, knockback)
   }

   override fun recordHitScore(direction: Direction, hitVec: Vec3) {
      IAdvancedHitDetection.DefaultImpls.recordHitScore(this, direction, hitVec)
   }

   override fun shouldSyncMotion(): Boolean {
      IFastMotionSync.DefaultImpls.shouldSyncMotion(this)
   }

   override fun syncMotionInterval(): Int {
      IFastMotionSync.DefaultImpls.syncMotionInterval(this)
   }

   override fun isFastMoving(): Boolean {
      IFastMotionSync.DefaultImpls.isFastMoving(this)
   }

   override fun syncMotion() {
      IFastMotionSync.DefaultImpls.syncMotion(this)
   }

   @JvmStatic
   fun {
      var var10000: EntityDataAccessor = SynchedEntityData.defineId(ProjectileEntity.class, EntityDataSerializers.FLOAT)
      COLOR_R = var10000
      var10000 = SynchedEntityData.defineId(ProjectileEntity.class, EntityDataSerializers.FLOAT)
      COLOR_G = var10000
      var10000 = SynchedEntityData.defineId(ProjectileEntity.class, EntityDataSerializers.FLOAT)
      COLOR_B = var10000
      var10000 = SynchedEntityData.defineId(ProjectileEntity.class, EntityDataSerializers.FLOAT)
      EXPLOSION_RADIUS = var10000
   }

   public companion object {
      public final val MODEL: ResourceLocation

      @JvmField
      @NotNull
      public final val PROJECTILE_TARGETS_FAST: Predicate<Entity?>

      @JvmField
      @NotNull
      public final val COLOR_R: EntityDataAccessor<Float>

      @JvmField
      @NotNull
      public final val COLOR_G: EntityDataAccessor<Float>

      @JvmField
      @NotNull
      public final val COLOR_B: EntityDataAccessor<Float>

      @JvmField
      @NotNull
      public final val EXPLOSION_RADIUS: EntityDataAccessor<Float>

      private final val IGNORE_LIST: Predicate<BlockState>
   }
}
