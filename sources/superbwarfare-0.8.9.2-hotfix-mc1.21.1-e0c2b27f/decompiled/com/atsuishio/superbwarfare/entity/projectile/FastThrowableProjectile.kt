package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.event.ProjectileHitEvent
import com.atsuishio.superbwarfare.client.lighting.ClientLightingHandler
import com.atsuishio.superbwarfare.client.particle.CustomCloudOption
import com.atsuishio.superbwarfare.client.particle.CustomFlareOption
import com.atsuishio.superbwarfare.compat.sable.SableCompatHandler
import com.atsuishio.superbwarfare.config.server.ExplosionConfig
import com.atsuishio.superbwarfare.config.server.ProjectileConfig
import com.atsuishio.superbwarfare.entity.EntityUtilKt
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.item.weapon.BeastItem
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage
import com.atsuishio.superbwarfare.network.message.receive.MissileTrailParticleMessage
import com.atsuishio.superbwarfare.tools.CustomExplosion
import com.atsuishio.superbwarfare.tools.DamageHandlerKt
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.SeekTool
import com.atsuishio.superbwarfare.tools.VectorTool
import com.atsuishio.superbwarfare.tools.CustomExplosion.Builder
import com.atsuishio.superbwarfare.world.phys.EntityResult
import com.atsuishio.superbwarfare.world.phys.ExtendedEntityRayTraceResult
import com.atsuishio.superbwarfare.world.saveddata.ProjectileChunkSavedData
import java.util.HashSet
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentHashMap.KeySetView
import java.util.function.Consumer
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Holder
import net.minecraft.core.Position
import net.minecraft.core.RegistryAccess
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.Tag
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientboundSoundPacket
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.entity.projectile.ThrowableItemProjectile
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.level.gameevent.GameEvent.Context
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.HitResult.Type
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn
import net.neoforged.neoforge.entity.PartEntity
import org.jetbrains.annotations.NotNull

@SourceDebugExtension(["SMAP\nFastThrowableProjectile.kt\nKotlin\n*S Kotlin\n*F\n+ 1 FastThrowableProjectile.kt\ncom/atsuishio/superbwarfare/entity/projectile/FastThrowableProjectile\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 3 _Sequences.kt\nkotlin/sequences/SequencesKt___SequencesKt\n+ 4 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,904:1\n1#2:905\n1321#3:906\n1322#3:909\n1869#4,2:907\n*S KotlinDebug\n*F\n+ 1 FastThrowableProjectile.kt\ncom/atsuishio/superbwarfare/entity/projectile/FastThrowableProjectile\n*L\n594#1:906\n594#1:909\n598#1:907,2\n*E\n"])
public abstract class FastThrowableProjectile : ThrowableItemProjectile, IFastMotionSync, IEntityWithComplexSpawn, IBulletProperties, IAdvancedHitDetection {
   protected final var damageValue: Float
      internal set

   protected final var explosionDamageValue: Float
      internal set

   protected final var explosionRadiusValue: Float
      internal set

   protected final var headShotValue: Float = 1.0F
      internal set

   protected final var legShotValue: Float = 1.0F
      internal set

   protected final var velocityValue: Float = 4.0F
      internal set

   protected final var gravityValue: Float = 0.05F
      internal set

   protected final var lifeValue: Int = 400
      internal set

   protected final var durability: Int = 50
      internal set

   protected final var firstHit: Boolean = true
      internal set

   protected final var beastValue: Boolean
      internal set

   protected final var penetratingValue: Boolean
      internal set

   protected final val effectsValue: MutableSet<MobEffectInstance> = HashSet() as java.util.Set

   protected final var underwaterMotionScaleValue: Float = 0.75F
      internal set

   protected final var explosionDestroyValue: Boolean = true
      internal set

   private final var isFastMoving: Boolean

   public final var exploded: Boolean
      internal set

   public override fun getDamage(): Float {
      return this.damageValue
   }

   public override fun setDamage(value: Float) {
      this.damageValue = value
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

   public override fun getLife(): Int {
      return this.lifeValue
   }

   public override fun setLife(value: Int) {
      this.lifeValue = value
   }

   public override fun getVelocity(): Float {
      return this.velocityValue
   }

   public override fun setVelocity(value: Float) {
      this.velocityValue = value
   }

   public override fun isBeast(): Boolean {
      return this.beastValue
   }

   public override fun setBeast(value: Boolean) {
      this.beastValue = value
   }

   public override fun isPenetrating(): Boolean {
      return this.penetratingValue
   }

   public override fun setPenetrating(value: Boolean) {
      this.penetratingValue = value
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

   public override fun getEffects(): Set<MobEffectInstance> {
      return this.effectsValue
   }

   public override fun setEffects(effects: List<MobEffectInstance>) {
      this.effectsValue.addAll(effects)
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

   open fun FastThrowableProjectile(entityType: EntityType<out ThrowableItemProjectile>, level: Level) {
      super(entityType, level)
      this.noCulling = true
   }

   open fun FastThrowableProjectile(entityType: EntityType<out ThrowableItemProjectile>, x: Double, y: Double, z: Double, level: Level) {
      super(entityType, level)
      this.noCulling = true
      this.setPos(x, y, z)
   }

   open fun FastThrowableProjectile(entityType: EntityType<out ThrowableItemProjectile>, shooter: Entity?, level: Level) {
      super(entityType, level)
      this.noCulling = true
      this.setOwner(shooter)
      if (shooter != null) {
         this.setPos(shooter.getX(), shooter.getEyeY() - 0.1, shooter.getZ())
      }
   }

   public open fun readAdditionalSaveData(compound: CompoundTag) {
      super.readAdditionalSaveData(compound)
      if (compound.contains("Damage")) {
         this.damageValue = compound.getFloat("Damage")
      }

      if (compound.contains("ExplosionDamage")) {
         this.explosionDamageValue = compound.getFloat("ExplosionDamage")
      }

      if (compound.contains("Radius")) {
         this.explosionRadiusValue = compound.getFloat("Radius")
      }

      if (compound.contains("Durability")) {
         this.durability = compound.getInt("Durability")
      }

      if (compound.contains("Life")) {
         this.lifeValue = compound.getInt("Life")
      }

      if (compound.contains("SyncedTick")) {
         this.syncedTick = compound.getInt("SyncedTick")
      }

      if (compound.contains("UnderwaterMotionScale")) {
         this.underwaterMotionScaleValue = compound.getFloat("UnderwaterMotionScale")
      }

      if (compound.contains("ExplosionDestroy")) {
         this.explosionDestroyValue = compound.getBoolean("ExplosionDestroy")
      }

      val listTag: ListTag = compound.getList("CustomPotionEffects", 10)
      var i: Int = 0

      for (var4 in (listTag as java.util.Collection).size()..i) {
         val instance: MobEffectInstance = MobEffectInstance.load(listTag.getCompound(i))
         if (instance != null) {
            this.effectsValue.add(instance)
         }
      }
   }

   public open fun addAdditionalSaveData(compound: CompoundTag) {
      super.addAdditionalSaveData(compound)
      if (this.damageValue > 0.0F) {
         compound.putFloat("Damage", this.damageValue)
      }

      if (this.explosionDamageValue > 0.0F) {
         compound.putFloat("ExplosionDamage", this.explosionDamageValue)
      }

      if (this.explosionRadiusValue > 0.0F) {
         compound.putFloat("Radius", this.explosionRadiusValue)
      }

      if (this.durability > 0) {
         compound.putInt("Durability", this.durability)
      }

      if (this.lifeValue > 0) {
         compound.putInt("Life", this.lifeValue)
      }

      compound.putInt("SyncedTick", this.syncedTick)
      if (this.underwaterMotionScaleValue > 0.0F) {
         compound.putFloat("UnderwaterMotionScale", this.underwaterMotionScaleValue)
      }

      compound.putBoolean("ExplosionDestroy", this.explosionDestroyValue)
      if (!this.effectsValue.isEmpty()) {
         val list: ListTag = ListTag()

         for (instance in this.effectsValue) {
            list.add(instance.save())
         }

         compound.put("CustomPotionEffects", list as Tag)
      }
   }

   public open fun tick() {
      super.baseTick()
      if (!this.level().isClientSide) {
         this.syncedTick = this.syncedTick + 1
      }

      val var16: Level = this.level()
      if (var16.isClientSide) {
         ClientLightingHandler.handleProjectileTick(this as Entity)
      }

      if (!var16.isClientSide() && this.tickCount > this.getNoHitTicks()) {
         val currentChunkPos: Int = var16.getMinBuildHeight()
         val nextChunkPos: Int = var16.getMaxBuildHeight()
         val nextNextChunkPos: Int = (int)this.getY()
         if (currentChunkPos <= nextNextChunkPos && nextNextChunkPos <= nextChunkPos) {
            val var17: Vec3 = this.position()
            val var19: Vec3 = var17.add(this.getDeltaMovement())
            val var10000: BlockHitResult
            if (SableCompatHandler.hasMod()) {
               var10000 = SableCompatHandler.rayTraceBlocksWithSable(
                  var16,
                  ClipContext(var17, var19, Block.COLLIDER, if (this.canPassThroughFluid()) Fluid.NONE else Fluid.ANY, this as Entity),
                  if (this.isPenetrating()) { it: BlockState ->
                     true
                  } else { it: BlockState ->
                     false
                  }
               )
            } else {
               val var28: IAdvancedHitDetection.Companion = IAdvancedHitDetection.Companion
               var10000 = var28.rayTraceBlocks(
                  var16,
                  ClipContext(var17, var19, Block.COLLIDER, if (this.canPassThroughFluid()) Fluid.NONE else Fluid.ANY, this as Entity),
                  if (this.isPenetrating()) { it: BlockState ->
                     true
                  } else { it: BlockState ->
                     false
                  }
               )
            }

            run label160@{
               var21 = if (var10000.getType() != Type.MISS) var10000 else null
               if (var21 != null) {
                  var29 = var21.getLocation()
                  if (var29 != null) {
                     return@label160
                  }
               }

               var29 = var19
            }

            val var24: java.util.List = this.findEntitiesOnPath(var17, var29)
            var var25: HitResult = var21 as HitResult
            var closestDist: Double = if (var21 != null) var17.distanceToSqr(var21.getLocation()) else java.lang.Double.MAX_VALUE

            for (entityResult in var24) {
               val entity: Entity = entityResult.entity
               val var26: Entity = this.getOwner()
               if ((entity !is Player || var26 !is Player || (var26 as Player).canHarmPlayer(entity as Player))
                  && !(entity == var26)
                  && !(entity == (if (var26 != null) var26.getVehicle() else null))) {
                  val var27: Double = var17.distanceToSqr(entityResult.hitVec)
                  if (var27 < closestDist) {
                     closestDist = var27
                     var25 = ExtendedEntityRayTraceResult(entityResult) as HitResult
                  }
               }
            }

            if (var25 != null) {
               this.onHit(var25)
            }
         }
      }

      this.projectileMove(var16)
      this.syncMotion()
      if (this.tickCount > this.lifeValue) {
         if (this.explosionRadiusValue > 0.0F) {
            val var10001: Vec3 = this.position()
            this.causeExplode(var10001)
         }

         this.discard()
      }

      if (!this.isFastMoving && this.isFastMoving() && this.level().isClientSide) {
         playFlySound.accept(this)
         playNearFlySound.accept(this)
      }

      this.isFastMoving = this.isFastMoving()
      this.updateManualTickRegistration()
      if (var16 is ServerLevel
         && this.forceLoadChunk()
         && ProjectileConfig.PROJECTILE_CHUNK_LOADING.get() as java.lang.Boolean
         && this.getY() <= (var16 as ServerLevel).getMaxBuildHeight()) {
         val var18: ChunkPos = this.chunkPosition()
         val var20: ChunkPos = ChunkPos(BlockPos.containing(this.position().add(this.getDeltaMovement()) as Position))
         val var22: ChunkPos = ChunkPos(BlockPos.containing(this.position().add(this.getDeltaMovement().scale(2.0)) as Position))
         val var31: ProjectileChunkSavedData.Companion = ProjectileChunkSavedData.Companion
         val var32: ServerLevel = var16 as ServerLevel
         var31.queueForceLoad(var32, var18)
         if (!(var20 == var18)) {
            ProjectileChunkSavedData.Companion.queueForceLoad(var16 as ServerLevel, var20)
         }

         if (!(var22 == var20)) {
            ProjectileChunkSavedData.Companion.queueForceLoad(var16 as ServerLevel, var22)
         }
      }
   }

   public open fun projectileMove(level: Level) {
      val vec: Vec3 = this.getDeltaMovement()
      val posX: Double = this.getX() + vec.x
      val posY: Double = this.getY() + vec.y
      val posZ: Double = this.getZ() + vec.z
      this.updateRotation()
      this.setDeltaMovement(vec.scale(if (this.isInWater()) 0.8 else 1.0))
      this.setDeltaMovement(this.getDeltaMovement().add(0.0, -((double)this.getCustomGravity()), 0.0))
      this.setPos(posX, posY, posZ)
      if (level is ServerLevel && this.canPassThroughFluid()) {
         val var10001: Vec3 = this.position()
         if (VectorTool.isInLiquid(level, var10001)) {
            this.setDeltaMovement(this.getDeltaMovement().scale(RangesKt.coerceIn((double)this.underwaterMotionScaleValue, 0.0, 1.0)))
         }
      }
   }

   public open fun canPassThroughFluid(): Boolean {
      return false
   }

   protected open fun updateRotation() {
      val vec3: Vec3 = this.getDeltaMovement()
      this.setXRot(ThrowableItemProjectile.lerpRotation(this.xRotO, -((float)(Mth.atan2(vec3.y, vec3.horizontalDistance()) * 180.0F / (float)Math.PI))))
      this.setYRot(ThrowableItemProjectile.lerpRotation(this.yRotO, -((float)(Mth.atan2(vec3.x, vec3.z) * 180.0F / (float)Math.PI))))
   }

   public open fun onHit(result: HitResult) {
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
         this.level().gameEvent(GameEvent.PROJECTILE_LAND as Holder, hitVec, Context.of(this as Entity, state))
         this.onHitBlock(result as BlockHitResult)
      }

      if (result is ExtendedEntityRayTraceResult) {
         val var7: Entity = (result as ExtendedEntityRayTraceResult).getEntity()
         if (this.getOwner() is Player) {
            val var10001: Entity = this.getOwner()
            if (var7.hasIndirectPassenger(var10001)) {
               return
            }
         }

         this.level().gameEvent(GameEvent.PROJECTILE_LAND as Holder, (result as ExtendedEntityRayTraceResult).getLocation(), Context.of(this as Entity, null))
         this.onHitEntity(result as EntityHitResult)
      }
   }

   public open fun onHitEntity(result: EntityHitResult) {
      if (result is ExtendedEntityRayTraceResult) {
         var var10000: Entity = (result as ExtendedEntityRayTraceResult).getEntity()
         if (var10000 != null) {
            var entity: Entity = var10000
            val headshot: Boolean = (result as ExtendedEntityRayTraceResult).headshot
            val legShot: Boolean = (result as ExtendedEntityRayTraceResult).legShot
            if (!MinecraftUtil.postEvent(ProjectileHitEvent.HitEntity(this.getOwner(), this as Projectile, result as ExtendedEntityRayTraceResult))
               .isCanceled()) {
               if (var10000 is PartEntity) {
                  var10000 = (var10000 as PartEntity).getParent()
                  entity = var10000
               }

               if (entity is LivingEntity && this.isBeast()) {
                  BeastItem.Companion.beastKill(this.getOwner(), entity)
               } else {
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

                     this.performOnHit(entity, this.damageValue, true, (double)this.getKnockback())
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

                        this.damageValue = this.damageValue * this.getLegShot()
                     }

                     this.performOnHit(entity, this.damageValue, false, (double)this.getKnockback())
                  }

                  this.afterHitEntity(result)
               }
            }
         }
      }
   }

   public open fun onHitBlock(result: BlockHitResult) {
      val level: Level = this.level()
      val pos: BlockPos = result.getBlockPos()
      val face: Direction = result.getDirection()
      val state: BlockState = level.getBlockState(pos)
      val location: Vec3 = result.getLocation()
      val var10005: Entity = this.getOwner()
      val var10006: Projectile = this as Projectile
      if (!MinecraftUtil.postEvent(ProjectileHitEvent.HitBlock(pos, state, face, var10005, var10006, location)).isCanceled()) {
         state.onProjectileHit(level, state, result, this as Projectile)
         this.afterHitBlock(result)
      }
   }

   public open fun afterHitEntity(result: EntityHitResult) {
      if (this.explosionDamageValue > 0.0F) {
         var var10001: Vec3 = result.getLocation()
         this.causeExplode(var10001)
         var10001 = result.getLocation()
         this.causeRangedEffects(var10001)
      }

      this.discard()
   }

   public open fun afterHitBlock(result: BlockHitResult) {
      if (this.explosionDamageValue > 0.0F) {
         var var10001: Vec3 = result.getLocation()
         this.causeExplode(var10001)
         var10001 = result.getLocation()
         this.causeRangedEffects(var10001)
      }

      this.discard()
   }

   public override fun performDamage(entity: Entity, damage: Float, isHeadshot: Boolean) {
      entity.invulnerableTime = 0
      val headShotModifier: Float = if (isHeadshot) this.getHeadShot() else 1.0F
      if (damage > 0.0F) {
         val var5: DamageSource
         if (isHeadshot) {
            val var10001: RegistryAccess = this.level().registryAccess()
            var5 = ModDamageTypes.causeProjectileHitHeadshotDamage(var10001, this as Entity, this.getOwner())
         } else {
            val var6: RegistryAccess = this.level().registryAccess()
            var5 = ModDamageTypes.causeProjectileHitDamage(var6, this as Entity, this.getOwner())
         }

         DamageHandlerKt.forceHurt(entity, var5, damage * headShotModifier)
         entity.invulnerableTime = 0
      }
   }

   public open fun destroyBlock(blockHitResult: BlockHitResult) {
      val resultPos: BlockPos = blockHitResult.getBlockPos()
      if (this.level().getBlockState(resultPos).getBlock().defaultDestroyTime() != -1.0F) {
         if (this.firstHit) {
            val var10001: Vec3 = blockHitResult.getLocation()
            this.causeExplode(var10001)
            this.firstHit = false
            Mod.Companion.queueServerWork(3, { 
               `this$0`.discard()
            })
         }

         if (ExplosionConfig.EXPLOSION_DESTROY.get() as java.lang.Boolean
            && ExplosionConfig.EXTRA_EXPLOSION_EFFECT.get() as java.lang.Boolean
            && this.explosionDestroyValue) {
            this.level().destroyBlock(resultPos, true)
         }
      } else {
         val var4: Vec3 = blockHitResult.getLocation()
         this.causeExplode(var4)
         this.discard()
      }
   }

   public open fun buildExplosion(vec3: Vec3): Builder {
      return CustomExplosion.Builder(this as Entity)
         .attacker(this.getOwner())
         .damage(this.explosionDamageValue)
         .radius(this.explosionRadiusValue)
         .position(vec3)
         .beast(this.isBeast())
         .destroyBlock(this.explosionDestroyValue)
      }

   public open fun causeRangedEffects(vec3: Vec3) {
      if (this.getOwner() != null) {
         if (this.level() is ServerLevel) {
            val var10002: Entity = this.getOwner()

            for (`element$iv` in SequencesKt.filter(
               CollectionsKt.asSequence(
                  SeekTool.Builder(var10002, false, 2, null)
                     .withinRange(vec3, (double)this.explosionRadiusValue)
                     .notItsVehicle()
                     .baseFilter()
                     .noVehicle()
                     .build()
               ),
               { it: Entity ->
                  it is LivingEntity && (it !is Player || !(it as Player).isCreative())
               }
            )) {
               val entity: Entity = `element$iv` as Entity
               val dis: Double = vec3.distanceTo((`element$iv` as Entity).position())
               if (this.checkNoClip(entity, vec3)) {
                  for (`element$ivx` in this.getEffects()) {
                     val instance: MobEffectInstance = MobEffectInstance(
                        (`element$ivx` as MobEffectInstance).getEffect(),
                        (int)((`element$ivx` as MobEffectInstance).getDuration() * (dis / this.explosionRadiusValue)),
                        (`element$ivx` as MobEffectInstance).getAmplifier(),
                        (`element$ivx` as MobEffectInstance).isAmbient(),
                        (`element$ivx` as MobEffectInstance).isVisible(),
                        (`element$ivx` as MobEffectInstance).showIcon()
                     )
                     (entity as LivingEntity).addEffect(instance, this.getOwner())
                  }
               }
            }
         }
      }
   }

   public open fun causeExplode(vec3: Vec3) {
      if (!this.exploded) {
         this.exploded = true
         this.buildExplosion(vec3).explode()
      }

      if (this.discardAfterExplode()) {
         this.discard()
      }
   }

   public open fun discardAfterExplode(): Boolean {
      return false
   }

   public override fun isFastMoving(): Boolean {
      return this.getDeltaMovement().length() >= 0.5
   }

   public open fun writeSpawnData(buffer: RegistryFriendlyByteBuf) {
      val motion: Vec3 = this.getDeltaMovement()
      buffer.writeFloat((float)motion.x)
      buffer.writeFloat((float)motion.y)
      buffer.writeFloat((float)motion.z)
      buffer.writeFloat(this.explosionRadiusValue)
   }

   public open fun readSpawnData(additionalData: RegistryFriendlyByteBuf) {
      this.setDeltaMovement((double)additionalData.readFloat(), (double)additionalData.readFloat(), (double)additionalData.readFloat())
      this.explosionRadiusValue = additionalData.readFloat()
   }

   public open fun getSound(): SoundEvent {
      val var10000: SoundEvent = SoundEvents.EMPTY
      return var10000
   }

   public open fun getVolume(): Float {
      return 0.5F
   }

   public open fun isAlwaysTicking(): Boolean {
      return !this.level().isClientSide && this.forceLoadChunk()
   }

   public open fun forceLoadChunk(): Boolean {
      return false
   }

   private fun updateManualTickRegistration() {
      if (this.forceLoadChunk()) {
         val level: Level = this.level()
         if (level is ServerLevel && ProjectileConfig.PROJECTILE_CHUNK_LOADING.get() as java.lang.Boolean) {
            if (this.getY() > (level as ServerLevel).getMaxBuildHeight()) {
               Companion.registerForManualTick(this)
            } else {
               Companion.unregisterForManualTick(this)
            }
         } else {
            Companion.unregisterForManualTick(this)
         }
      }
   }

   public open fun shouldRenderAtSqrDistance(pDistance: Double): Boolean {
      return true
   }

   public override fun setCustomGravity(gravity: Float) {
      this.gravityValue = gravity
   }

   public override fun getCustomGravity(): Float {
      return this.gravityValue
   }

   public open fun hugeMissileTrail() {
      val level: Level = this.level()
      if (level is ServerLevel) {
         val var2: Int = (level as ServerLevel).getMinBuildHeight()
         val var3: Int = (level as ServerLevel).getMaxBuildHeight() * 2
         val var4: Int = (int)this.getY()
         if (var2 <= var4 && var4 <= var3) {
            MissileTrailParticleMessage.Companion
               .sendToNearbyPlayers(
                  level as ServerLevel,
                  this.getX(),
                  this.getY(),
                  this.getZ(),
                  (double)this.getBbHeight(),
                  this.getDeltaMovement().x,
                  this.getDeltaMovement().y,
                  this.getDeltaMovement().z
               )
            }
      }
   }

   public open fun largeTrail() {
      val level: Level = this.level()
      if (level.isClientSide && this.tickCount > 2) {
         val l: Int = level.getMinBuildHeight()
         val var3: Int = level.getMaxBuildHeight() * 2
         val i: Int = (int)this.getY()
         if (l <= i && i <= var3) {
            val var9: Double = this.getDeltaMovement().length()

            // $VF: Unable to resugar Kotlin loop from Java for loop
            var var10: Double = 0.0
            while (true) {
               if (var10 < var9) break
               val pos: Vec3 = Vec3(this.xo, this.yo + (double)(this.getBbHeight() / (float)2), this.zo).add(this.getDeltaMovement().normalize().scale(-var10))
               val random: Float = 2 * (this.random.nextFloat() - 0.5F)
               level.addParticle(
                  CustomFlareOption(0.5F, 0.43F, 0.36F, 160, 0.93F, (int)((float)10 + (float)8 * random), 0.03F, 0.75F),
                  pos.x + (double)random * 0.2,
                  pos.y + (double)random * 0.2,
                  pos.z + (double)random * 0.2,
                  0.0,
                  0.0,
                  0.0
               )

               var10 += 2
            }
         }
      }
   }

   public open fun mediumTrail() {
      val level: Level = this.level()
      if (level.isClientSide && this.tickCount > 2) {
         val l: Int = level.getMinBuildHeight()
         val var3: Int = level.getMaxBuildHeight() * 2
         val i: Int = (int)this.getY()
         if (l <= i && i <= var3) {
            val var9: Double = this.getDeltaMovement().length()

            // $VF: Unable to resugar Kotlin loop from Java for loop
            var var10: Double = 0.0
            while (true) {
               if (var10 < var9) break
               val pos: Vec3 = Vec3(this.xo, this.yo + (double)(this.getBbHeight() / (float)2), this.zo).add(this.getDeltaMovement().normalize().scale(-var10))
               val random: Float = 2 * (this.random.nextFloat() - 0.5F)
               level.addParticle(
                  CustomFlareOption(0.5F, 0.43F, 0.36F, 160, 0.93F, (int)((float)10 + (float)8 * random), 0.03F, 0.4F),
                  pos.x + (double)random * 0.125,
                  pos.y + (double)random * 0.125,
                  pos.z + (double)random * 0.125,
                  0.0,
                  0.0,
                  0.0
               )

               var10 += 1.5
            }
         }
      }
   }

   public open fun shellTrail() {
      val level: Level = this.level()
      if (level.isClientSide && this.tickCount > 2) {
         val l: Int = level.getMinBuildHeight()
         val var3: Int = level.getMaxBuildHeight() * 2
         val i: Int = (int)this.getY()
         if (l <= i && i <= var3) {
            val var9: Double = this.getDeltaMovement().length()

            // $VF: Unable to resugar Kotlin loop from Java for loop
            var var10: Double = 0.0
            while (true) {
               if (var10 < var9) break
               val pos: Vec3 = Vec3(this.xo, this.yo + (double)(this.getBbHeight() / (float)2), this.zo).add(this.getDeltaMovement().normalize().scale(-var10))
               val random: Float = this.random.nextFloat()
               this.level()
                  .addParticle(
                     CustomCloudOption(0.6F, 0.58F, 0.57F, (int)((float)120 + (float)40 * random), 1.5F + 0.5F * random, 0.0F, false, false),
                     pos.x + (double)(0.25F * random),
                     pos.y + (double)(0.25F * random),
                     pos.z + (double)(0.25F * random),
                     0.0,
                     0.0,
                     0.0
                  )

               var10 += 2.0
            }
         }
      }
   }

   public open fun smallTrail() {
      val level: Level = this.level()
      if (level.isClientSide && this.tickCount > 2) {
         val l: Int = level.getMinBuildHeight()
         val var3: Int = level.getMaxBuildHeight() * 2
         val i: Int = (int)this.getY()
         if (l <= i && i <= var3) {
            val var9: Double = this.getDeltaMovement().length()

            // $VF: Unable to resugar Kotlin loop from Java for loop
            var var10: Double = 0.0
            while (true) {
               if (var10 < var9) break
               val pos: Vec3 = Vec3(this.xo, this.yo + (double)(this.getBbHeight() / (float)2), this.zo).add(this.getDeltaMovement().normalize().scale(-var10))
               val random: Float = 2 * (this.random.nextFloat() - 0.5F)
               level.addParticle(
                  CustomFlareOption(0.5F, 0.43F, 0.36F, 80, 0.9F, (int)((float)10 + (float)8 * random), 0.01F, 0.25F),
                  pos.x + (double)random * 0.1,
                  pos.y + (double)random * 0.1,
                  pos.z + (double)random * 0.1,
                  0.0,
                  0.0,
                  0.0
               )

               var10 += 1
            }
         }
      }
   }

   public fun checkNoClip(target: Entity, pos: Vec3): Boolean {
      return this.level().clip(ClipContext(pos, target.getBoundingBox().getCenter(), Block.COLLIDER, Fluid.ANY, this as Entity)).getType() != Type.BLOCK
   }

   public open fun shoot(pX: Double, pY: Double, pZ: Double, pVelocity: Float, pInaccuracy: Float) {
      val vec3: Vec3 = Vec3(pX, pY, pZ)
         .normalize()
         .add(
            this.random.triangle(0.0, 0.0172275 * (double)pInaccuracy),
            this.random.triangle(0.0, 0.0172275 * (double)pInaccuracy),
            this.random.triangle(0.0, 0.0172275 * (double)pInaccuracy)
         )
         .scale((double)pVelocity)
         this.setDeltaMovement(vec3)
      val d0: Double = vec3.horizontalDistance()
      this.setYRot((float)(-Mth.atan2(vec3.x, vec3.z) * 180.0F / (float)Math.PI))
      this.setXRot((float)(-Mth.atan2(vec3.y, d0) * 180.0F / (float)Math.PI))
      this.yRotO = this.getYRot()
      this.xRotO = this.getXRot()
   }

   public open fun onAddedToLevel() {
      super.onAddedToLevel()
      if (this.level().isClientSide) {
         ClientLightingHandler.handleProjectileAdded(this as Entity)
      } else if (this.forceLoadChunk()) {
         this.updateManualTickRegistration()
      }
   }

   public open fun onRemovedFromLevel() {
      super.onRemovedFromLevel()
      if (this.level().isClientSide) {
         ClientLightingHandler.handleProjectileRemoved(this as Entity)
      } else if (this.forceLoadChunk()) {
         Companion.unregisterForManualTick(this)
      }
   }

   public open var syncedTick: Int
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(SYNCED_TICK, this, $$delegatedProperties[0]).intValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(SYNCED_TICK, this, $$delegatedProperties[0], var1)
      }


   @JvmStatic
   fun `getSyncedTick$delegate`(var0: FastThrowableProjectile) {
      SYNCED_TICK
   }

   protected open fun defineSynchedData(builder: net.minecraft.network.syncher.SynchedEntityData.Builder) {
      super.defineSynchedData(builder)
      builder.define(SYNCED_TICK, 0)
   }

   override fun shouldSyncMotion(): Boolean {
      IFastMotionSync.DefaultImpls.shouldSyncMotion(this)
   }

   override fun syncMotionInterval(): Int {
      IFastMotionSync.DefaultImpls.syncMotionInterval(this)
   }

   override fun syncMotion() {
      IFastMotionSync.DefaultImpls.syncMotion(this)
   }

   override fun getBypassArmorRate(): Float {
      IBulletProperties.DefaultImpls.getBypassArmorRate(this)
   }

   override fun setBypassArmorRate(value: Float) {
      IBulletProperties.DefaultImpls.setBypassArmorRate(this, value)
   }

   override fun getKnockback(): Float {
      IBulletProperties.DefaultImpls.getKnockback(this)
   }

   override fun setKnockback(value: Float) {
      IBulletProperties.DefaultImpls.setKnockback(this, value)
   }

   override fun isZoom(): Boolean {
      IBulletProperties.DefaultImpls.isZoom(this)
   }

   override fun setZoom(value: Boolean) {
      IBulletProperties.DefaultImpls.setZoom(this, value)
   }

   override fun isForceKnockback(): Boolean {
      IBulletProperties.DefaultImpls.isForceKnockback(this)
   }

   override fun setForceKnockback(value: Boolean) {
      IBulletProperties.DefaultImpls.setForceKnockback(this, value)
   }

   override fun getFireLevel(): Int {
      IBulletProperties.DefaultImpls.getFireLevel(this)
   }

   override fun setFireLevel(value: Int) {
      IBulletProperties.DefaultImpls.setFireLevel(this, value)
   }

   override fun isDragonBreath(): Boolean {
      IBulletProperties.DefaultImpls.isDragonBreath(this)
   }

   override fun setDragonBreath(value: Boolean) {
      IBulletProperties.DefaultImpls.setDragonBreath(this, value)
   }

   override fun setRGB(rgb: FloatArray) {
      IBulletProperties.DefaultImpls.setRGB(this, rgb)
   }

   override fun getRGB(): FloatArray {
      IBulletProperties.DefaultImpls.getRGB(this)
   }

   override fun getNoHitTicks(): Int {
      IBulletProperties.DefaultImpls.getNoHitTicks(this)
   }

   override fun findEntitiesOnPath(startVec: Vec3, endVec: Vec3): MutableList<EntityResult> {
      IAdvancedHitDetection.DefaultImpls.findEntitiesOnPath(this, startVec, endVec)
   }

   override fun getHitResult(entity: Entity, startVec: Vec3, endVec: Vec3): EntityResult? {
      IAdvancedHitDetection.DefaultImpls.getHitResult(this, entity, startVec, endVec)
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

   @JvmStatic
   fun {
      val var10000: EntityDataAccessor = SynchedEntityData.defineId(FastThrowableProjectile.class, EntityDataSerializers.INT)
      SYNCED_TICK = var10000
      val var1: KeySetView = ConcurrentHashMap.newKeySet()
      manualTickSet = var1
   }

   public companion object {
      @JvmField
      @NotNull
      public final val SYNCED_TICK: EntityDataAccessor<Int>

      public final var playFlySound: Consumer<FastThrowableProjectile>
         internal set

      public final var playNearFlySound: Consumer<FastThrowableProjectile>
         internal set

      private final val manualTickSet: MutableSet<FastThrowableProjectile>
      private final val lastTickCounts: MutableMap<Int, Int>

      private fun registerForManualTick(projectile: FastThrowableProjectile) {
         if (FastThrowableProjectile.manualTickSet.add(projectile)) {
            FastThrowableProjectile.lastTickCounts.put(projectile.getId(), projectile.tickCount)
         }
      }

      private fun unregisterForManualTick(projectile: FastThrowableProjectile) {
         FastThrowableProjectile.manualTickSet.remove(projectile)
         FastThrowableProjectile.lastTickCounts.remove(projectile.getId())
      }

      internal fun manualTickRegistered(): MutableSet<FastThrowableProjectile> {
         return FastThrowableProjectile.manualTickSet
      }

      internal fun unregisterForManualTickInternal(projectile: FastThrowableProjectile) {
         this.unregisterForManualTick(projectile)
      }

      internal fun lastManualTickCount(id: Int): Int? {
         return FastThrowableProjectile.lastTickCounts.get(id)
      }

      internal fun setLastManualTickCount(id: Int, value: Int) {
         if (FastThrowableProjectile.lastTickCounts.containsKey(id)) {
            FastThrowableProjectile.lastTickCounts.put(id, value)
         }
      }
   }
}
