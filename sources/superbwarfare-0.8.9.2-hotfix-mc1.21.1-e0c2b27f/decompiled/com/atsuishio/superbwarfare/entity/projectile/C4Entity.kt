package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.config.server.ExplosionConfig
import com.atsuishio.superbwarfare.entity.EntityUtilKt
import com.atsuishio.superbwarfare.entity.OBBEntity
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.resource.model.ProjectileModelReloadListener
import com.atsuishio.superbwarfare.tools.CustomExplosion
import com.atsuishio.superbwarfare.tools.DamageHandlerKt
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.NBTTool
import com.atsuishio.superbwarfare.tools.OBB
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakedBedrockModel
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import java.util.Optional
import java.util.UUID
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderGetter
import net.minecraft.core.RegistryAccess
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtUtils
import net.minecraft.nbt.Tag
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.network.syncher.SynchedEntityData.Builder
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.players.OldUsersConverter
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.MoverType
import net.minecraft.world.entity.OwnableEntity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.ProjectileUtil
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.HitResult.Type
import net.minecraft.world.phys.shapes.VoxelShape
import net.neoforged.neoforge.items.ItemHandlerHelper
import org.jetbrains.annotations.NotNull
import org.joml.Quaterniond
import org.joml.Quaterniondc
import org.joml.Quaternionf
import org.joml.Vector3d
import org.joml.Vector3f

@SourceDebugExtension(["SMAP\nC4Entity.kt\nKotlin\n*S Kotlin\n*F\n+ 1 C4Entity.kt\ncom/atsuishio/superbwarfare/entity/projectile/C4Entity\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,760:1\n1869#2,2:761\n*S KotlinDebug\n*F\n+ 1 C4Entity.kt\ncom/atsuishio/superbwarfare/entity/projectile/C4Entity\n*L\n643#1:761,2\n*E\n"])
public open class C4Entity : Entity, OwnableEntity {
   protected final var inGround: Boolean
      internal set

   public open val modelInstance: BakedModelInstance?
   private final var lastState: BlockState?

   protected final var qxO: Float
      internal set

   protected final var qyO: Float
      internal set

   protected final var qzO: Float
      internal set

   protected final var qwO: Float
      internal set

   public final var onEntity: Boolean
      public final get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(ON_ENTITY, this, $$delegatedProperties[0])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(ON_ENTITY, this, $$delegatedProperties[0], var1)
      }


   @JvmStatic
   fun `getOnEntity$delegate`(var0: C4Entity) {
      ON_ENTITY
   }

   public constructor(type: EntityType<C4Entity>, level: Level) : super(type, level) {
      val var10001: BakedBedrockModel = ProjectileModelReloadListener.INSTANCE.getModel(MODEL)
      this.modelInstance = if (var10001 != null) var10001.createInstance() else null
      this.qwO = 1.0F
   }

   @JvmOverloads
   public constructor(owner: LivingEntity?, level: Level, isControllable: Boolean = false) : super(ModEntities.C4.get() as EntityType, level) {
      val var10001: BakedBedrockModel = ProjectileModelReloadListener.INSTANCE.getModel(MODEL)
      this.modelInstance = if (var10001 != null) var10001.createInstance() else null
      this.qwO = 1.0F
      if (owner != null) {
         this.setOwnerUUID(owner.getUUID())
      }

      this.entityData.set(IS_CONTROLLABLE, isControllable)
   }

   protected open fun defineSynchedData(builder: Builder) {
      builder.define(OWNER_UUID, Optional.empty())
      builder.define(LAST_ATTACKER_UUID, "undefined")
      builder.define(TARGET_UUID, "undefined")
      builder.define(IS_CONTROLLABLE, false)
      builder.define(BOMB_TICK, 0)
      builder.define(STICKY_ON_OBB, false)
      builder.define(STICKY_OBB_LOCAL_POS, Vector3f())
      builder.define(STICKY_OBB_FACE, 0)
      builder.define(STICKY_OBB_INDEX, -1)
      builder.define(STICKY_Y_OFFSET, 0.0F)
      builder.define(ON_ENTITY, false)
      builder.define(QUATERNION, Quaternionf())
   }

   public fun setOwnerUUID(pUuid: UUID?) {
      this.entityData.set(OWNER_UUID, Optional.ofNullable(pUuid))
   }

   public open fun getOwnerUUID(): UUID? {
      return (this.entityData.get(OWNER_UUID) as Optional).orElse(null) as UUID
   }

   public final var quaternion: Quaternionf
      public final get() {
         return EntityUtilKt.getValue(QUATERNION, this, $$delegatedProperties[1])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(QUATERNION, this, $$delegatedProperties[1], var1)
      }


   @JvmStatic
   fun `getQuaternion$delegate`(var0: C4Entity) {
      QUATERNION
   }

   public open fun setQuaternion(quaternion: Quaterniond) {
      this.quaternion = Quaternionf((float)quaternion.x, (float)quaternion.y, (float)quaternion.z, (float)quaternion.w)
   }

   public open fun getQuaternion(tickDelta: Float): Quaternionf {
      return Quaternionf(
         Mth.lerp(tickDelta, this.qxO, this.quaternion.x()),
         Mth.lerp(tickDelta, this.qyO, this.quaternion.y()),
         Mth.lerp(tickDelta, this.qzO, this.quaternion.z()),
         Mth.lerp(tickDelta, this.qwO, this.quaternion.w())
      )
   }

   public open fun baseTick() {
      this.qxO = this.quaternion.x()
      this.qyO = this.quaternion.y()
      this.qzO = this.quaternion.z()
      this.qwO = this.quaternion.w()
      super.baseTick()
   }

   public open fun addAdditionalSaveData(compound: CompoundTag) {
      compound.putString("Target", this.entityData.get(TARGET_UUID) as java.lang.String)
      compound.putString("LastAttacker", this.entityData.get(LAST_ATTACKER_UUID) as java.lang.String)
      var var10002: Any = this.entityData.get(IS_CONTROLLABLE)
      compound.putBoolean("IsControllable", var10002 as java.lang.Boolean)
      var10002 = this.entityData.get(BOMB_TICK)
      compound.putInt("BombTick", (var10002 as java.lang.Number).intValue())
      val localPos: Vector3f = this.entityData.get(STICKY_OBB_LOCAL_POS) as Vector3f
      compound.putFloat("StickyObbLocalX", localPos.x())
      compound.putFloat("StickyObbLocalY", localPos.y())
      compound.putFloat("StickyObbLocalZ", localPos.z())
      var10002 = this.entityData.get(STICKY_OBB_FACE)
      compound.putInt("StickyObbFace", (var10002 as java.lang.Number).intValue())
      var10002 = this.entityData.get(STICKY_OBB_INDEX)
      compound.putInt("StickyObbIndex", (var10002 as java.lang.Number).intValue())
      var10002 = this.entityData.get(STICKY_Y_OFFSET)
      compound.putFloat("StickyYOffset", (var10002 as java.lang.Number).floatValue())
      compound.putBoolean("InGround", this.inGround)
      val q: Quaternionf = this.entityData.get(QUATERNION) as Quaternionf
      compound.putFloat("Qx", q.x())
      compound.putFloat("Qy", q.y())
      compound.putFloat("Qz", q.z())
      compound.putFloat("Qw", q.w())
      if (this.lastState != null) {
         val var8: BlockState = this.lastState
         compound.put("InBlockState", NbtUtils.writeBlockState(var8) as Tag)
      }

      if (this.getOwnerUUID() != null) {
         val var9: UUID = this.getOwnerUUID()
         compound.putUUID("Owner", var9)
      }
   }

   public open fun readAdditionalSaveData(compound: CompoundTag) {
      if (compound.contains("LastAttacker")) {
         this.entityData.set(LAST_ATTACKER_UUID, compound.getString("LastAttacker"))
      }

      if (compound.contains("Target")) {
         this.entityData.set(TARGET_UUID, compound.getString("Target"))
      }

      if (compound.contains("InBlockState", 10)) {
         this.lastState = NbtUtils.readBlockState(this.level().holderLookup(Registries.BLOCK) as HolderGetter, compound.getCompound("InBlockState"))
      }

      if (compound.contains("IsControllable")) {
         this.entityData.set(IS_CONTROLLABLE, compound.getBoolean("IsControllable"))
      }

      if (compound.contains("BombTick")) {
         this.entityData.set(BOMB_TICK, compound.getInt("BombTick"))
      }

      if (compound.contains("StickyOnObb")) {
         this.entityData.set(STICKY_ON_OBB, compound.getBoolean("StickyOnObb"))
         this.entityData
            .set(
               STICKY_OBB_LOCAL_POS, Vector3f(compound.getFloat("StickyObbLocalX"), compound.getFloat("StickyObbLocalY"), compound.getFloat("StickyObbLocalZ"))
            )
            this.entityData.set(STICKY_OBB_FACE, compound.getInt("StickyObbFace"))
         this.entityData.set(STICKY_OBB_INDEX, compound.getInt("StickyObbIndex"))
      }

      if (compound.contains("StickyYOffset")) {
         this.entityData.set(STICKY_Y_OFFSET, compound.getFloat("StickyYOffset"))
      }

      if (compound.contains("InGround")) {
         this.inGround = compound.getBoolean("InGround")
      }

      if (compound.contains("Qx")) {
         this.entityData.set(QUATERNION, Quaternionf(compound.getFloat("Qx"), compound.getFloat("Qy"), compound.getFloat("Qz"), compound.getFloat("Qw")))
      }

      val var9: UUID
      if (compound.hasUUID("Owner")) {
         var9 = compound.getUUID("Owner")
      } else {
         val s: java.lang.String = compound.getString("Owner")
         val server: MinecraftServer = this.getServer()
         val var10000: UUID
         if (server == null) {
            var var5: UUID
            try {
               var5 = UUID.fromString(s)
            } catch (var8: Exception) {
               var5 = null
            }

            var10000 = var5
         } else {
            var10000 = OldUsersConverter.convertMobOwnerIfNecessary(server, s)
         }

         var9 = var10000
      }

      if (var9 != null) {
         try {
            this.setOwnerUUID(var9)
         } catch (var7: java.lang.Throwable) {
         }
      }
   }

   public open fun interact(player: Player, hand: InteractionHand): InteractionResult {
      if (this.getOwner() === player && player.isShiftKeyDown()) {
         if (!this.level().isClientSide()) {
            this.discard()
         }

         if (!player.getAbilities().instabuild) {
            ItemHandlerHelper.giveItemToPlayer(player, this.itemStack)
         }

         val var10000: InteractionResult = InteractionResult.sidedSuccess(this.level().isClientSide())
         return var10000
      } else {
         return InteractionResult.PASS
      }
   }

   public open fun tick() {
      super.tick()
      if (!this.entityData.get(IS_CONTROLLABLE) as java.lang.Boolean) {
         val motion: Int = this.entityData.get(BOMB_TICK) as Int
         if (motion >= (ExplosionConfig.C4_EXPLOSION_COUNTDOWN.get() as java.lang.Number).intValue()) {
            this.explode()
         }

         val blockpos: Int = ExplosionConfig.C4_EXPLOSION_COUNTDOWN.get() as Int
         var var10000: Int = blockpos
         if (var10000 - motion > 39) {
            var10000 = motion
            val var10001: Int = 20 * (blockpos - motion)
            if (var10000 % (var10001 / blockpos + 1) == 0) {
               this.level().playSound(null, this.getOnPos(), ModSounds.C4_BEEP.get() as SoundEvent, SoundSource.PLAYERS, 1.0F, 1.0F)
            }
         }

         if (motion == blockpos - 39) {
            this.level().playSound(null, this.getOnPos(), ModSounds.C4_FINAL.get() as SoundEvent, SoundSource.PLAYERS, 2.0F, 1.0F)
         }

         this.entityData.set(BOMB_TICK, motion + 1)
      }

      var var24: Vec3 = this.getDeltaMovement()
      if (this.xRotO == 0.0F && this.yRotO == 0.0F && !this.inGround) {
         val var26: Double = var24.horizontalDistance()
         this.setYRot((float)(Mth.atan2(var24.x, var24.z) * 180.0F / (float)Math.PI))
         this.setXRot((float)(Mth.atan2(var24.y, var26) * 180.0F / (float)Math.PI))
         this.yRotO = this.getYRot()
         this.xRotO = this.getXRot()
      }

      val var27: BlockPos = this.blockPosition()
      val var28: BlockState = this.level().getBlockState(var27)
      if (!this.onEntity && !this.inGround && !var28.isAir()) {
         val target: VoxelShape = var28.getCollisionShape(this.level() as BlockGetter, var27)
         if (!target.isEmpty()) {
            val yOffset: Vec3 = this.position()

            for (aabb in target.toAabbs()) {
               if (aabb.move(var27).contains(yOffset)) {
                  this.inGround = true
                  break
               }
            }
         }
      }

      if (this.inGround) {
         if (this.lastState != var28 && this.shouldFall()) {
            this.startFalling()
         }
      } else if (!this.onEntity) {
         val var29: Vec3 = this.position()
         var var31: Vec3 = var29.add(var24)
         var var34: HitResult = this.level().clip(ClipContext(var29, var31, Block.COLLIDER, Fluid.NONE, this)) as HitResult
         if (var34.getType() != Type.MISS) {
            var31 = var34.getLocation()
         }

         while (!this.isRemoved()) {
            val var10002: Vec3 = var31.add(var24)
            val var36: EntityHitResult = this.findHitEntity(var29, var10002)
            if (var36 != null) {
               var34 = var36 as HitResult
            }

            if (var34 != null && var34.getType() != Type.MISS) {
               this.onHit(var34)
               this.hasImpulse = true
               break
            }

            if (var36 == null) {
               break
            }

            var34 = null
         }

         if (this.isRemoved()) {
            return
         }

         var24 = this.getDeltaMovement()
         val var37: Double = var24.x
         val localX: Double = var24.y
         val localY: Double = var24.z
         val localZ: Double = this.getX() + var37
         val faceIndex: Double = this.getY() + localX
         val obbCenter: Double = this.getZ() + localY
         this.updateRotation()
         var f: Float = 0.99F
         if (this.isInWater()) {
            val vec34: Byte = 3

            repeat(vec34) { var21 ->
               this.level()
                  .addParticle(
                     ParticleTypes.BUBBLE as ParticleOptions,
                     localZ - var37 * 0.25,
                     faceIndex - localX * 0.25,
                     obbCenter - localY * 0.25,
                     var37,
                     localX,
                     localY
                  )
               }

            f = this.waterInertia
         }

         this.setDeltaMovement(var24.scale((double)f))
         if (!this.isNoGravity()) {
            val var47: Vec3 = this.getDeltaMovement()
            this.setDeltaMovement(var47.x, var47.y - 0.05, var47.z)
         }

         this.setPos(localZ, faceIndex, obbCenter)
         this.checkInsideBlocks()
      } else {
         val var49: Level = this.level()
         val var30: Entity = EntityFindUtil.findEntity(var49, this.entityData.get(TARGET_UUID) as java.lang.String)
         if (var30 != null) {
            if (this.entityData.get(STICKY_ON_OBB) as java.lang.Boolean && var30 is OBBEntity && !(var30 as OBBEntity).enableAABB()) {
               val var33: java.util.List = (var30 as OBBEntity).getOBBs()
               val var35: Int = this.entityData.get(STICKY_OBB_INDEX) as Int
               val var38: Int = var33.size()
               val localPosVec: Int = var35
               if (0 <= localPosVec && localPosVec < var38) {
                  val var39: OBB = var33.get(var35) as OBB
                  val var41: Vector3f = this.entityData.get(STICKY_OBB_LOCAL_POS) as Vector3f
                  val var42: Double = var41.x()
                  val var43: Double = var41.y()
                  val var44: Double = var41.z()
                  val var45: Int = this.entityData.get(STICKY_OBB_FACE) as Int
                  val localPos: Vector3d = Vector3d(var42, var43, var44)
                  var39.rotation.transform(localPos)
                  this.setPos(var39.center.x + localPos.x, var39.center.y + localPos.y, var39.center.z + localPos.z)
                  this.weldToObb(var39, var45)
               } else {
                  this.entityData.set(STICKY_ON_OBB, false)
                  this.setPos(var30.getX(), var30.getBoundingBox().maxY, var30.getZ())
                  this.setQuaternion(this.eulerToQuat(this.getYRot(), -90.0F))
               }
            } else {
               this.setPos(var30.getX(), var30.getY() + (double)(this.entityData.get(STICKY_Y_OFFSET) as java.lang.Number).floatValue(), var30.getZ())
            }
         }
      }

      if (!this.onEntity || !this.entityData.get(STICKY_ON_OBB) as java.lang.Boolean) {
         this.setQuaternion(this.eulerToQuat(this.getYRot(), this.getXRot()))
      }

      this.refreshDimensions()
   }

   private fun eulerToQuat(yaw: Float, pitch: Float): Quaterniond {
      val var10000: Quaterniond = Quaterniond().rotateY(Math.toRadians((double)(-yaw))).rotateX(Math.toRadians((double)pitch + 90.0))
      return var10000
   }

   private fun faceIndexToLocalQuat(faceIndex: Int): Quaterniond {
      val nx: Double = if (Math.abs(faceIndex) == 1) Math.signum((double)faceIndex) else 0.0
      val ny: Double = if (Math.abs(faceIndex) == 2) Math.signum((double)faceIndex) else 0.0
      val nz: Double = if (Math.abs(faceIndex) == 3) Math.signum((double)faceIndex) else 0.0
      return this.eulerToQuat((float)(Mth.atan2(-nx, nz) * (180.0 / Math.PI)), (float)(-Mth.atan2(ny, Math.sqrt(nx * nx + nz * nz)) * (180.0 / Math.PI)))
   }

   private fun computeFaceIndex(localPos: Vector3d, extents: Vector3d): Int {
      val dx: Double = extents.x - Math.abs(localPos.x)
      val dy: Double = extents.y - Math.abs(localPos.y)
      val dz: Double = extents.z - Math.abs(localPos.z)
      var index: Int = 1
      var min: Double = dx
      if (dy < dx) {
         min = dy
         index = 2
      }

      if (dz < min) {
         index = 3
      }

      var var10000: Int
      when (index) {
         1 -> var10000 = if (localPos.x < 0.0) -1 else 1
         2 -> var10000 = if (localPos.y < 0.0) -1 else 1
         else -> var10000 = if (localPos.z < 0.0) -1 else 1
      }

      return index * var10000
   }

   private fun weldToObb(obb: OBB, faceIndex: Int) {
      val worldQuat: Quaterniond = Quaterniond(obb.rotation as Quaterniondc).mul(this.faceIndexToLocalQuat(faceIndex) as Quaterniondc)
      this.setQuaternion(worldQuat)
   }

   private fun shouldFall(): Boolean {
      return this.inGround && this.level().noCollision(AABB(this.position(), this.position()).inflate(0.06))
   }

   private fun startFalling() {
      this.inGround = false
      this.setDeltaMovement(
         this.getDeltaMovement()
            .multiply((double)(this.random.nextFloat() * 0.2F), (double)(this.random.nextFloat() * 0.2F), (double)(this.random.nextFloat() * 0.2F))
      )
   }

   public open fun move(pType: MoverType, pPos: Vec3) {
      super.move(pType, pPos)
      if (pType != MoverType.SELF && this.shouldFall()) {
         this.startFalling()
      }
   }

   public fun look(pTarget: Vec3) {
      this.setXRot(Mth.wrapDegrees((float)(-(Mth.atan2(pTarget.y, Math.sqrt(pTarget.x * pTarget.x + pTarget.z * pTarget.z)) * 180.0F / (float)Math.PI))))
      this.setYHeadRot(this.getYRot())
      this.xRotO = this.getXRot()
      this.yRotO = this.getYRot()
   }

   protected fun updateRotation() {
      if (this.getDeltaMovement().length() > 0.05 && !this.inGround && !this.onEntity) {
         val vec3: Vec3 = this.getDeltaMovement()
         this.setXRot(lerpRotation(this.xRotO, (float)(Mth.atan2(vec3.y, vec3.horizontalDistance()) * 180.0F / (float)Math.PI)))
         this.setYRot(lerpRotation(this.yRotO, (float)(Mth.atan2(vec3.x, vec3.z) * 180.0F / (float)Math.PI)))
      }
   }

   protected fun findHitEntity(pStartVec: Vec3, pEndVec: Vec3): EntityHitResult? {
      return ProjectileUtil.getEntityHitResult(
         this.level(), this, pStartVec, pEndVec, this.getBoundingBox().expandTowards(this.getDeltaMovement()).inflate(1.0), { it: Entity ->
            `this$0`.canHitEntity(it)
         }
      )
   }

   protected fun canHitEntity(pTarget: Entity): Boolean {
      if (!pTarget.canBeHitByProjectile()) {
         return false
      } else {
         val entity: Entity = this.getOwner() as Entity
         return entity == null || entity === pTarget && this.tickCount > 2 || !entity.isPassengerOfSameVehicle(pTarget)
      }
   }

   protected fun onHit(pResult: HitResult) {
      val var10000: Type = pResult.getType()
      when (if (var10000 == null) -1 else C4Entity.WhenMappings.$EnumSwitchMapping$0[var10000.ordinal()]) {
         1 -> this.onHitEntity(pResult as EntityHitResult)
         2 -> this.onHitBlock(pResult as BlockHitResult)
         else -> {}
      }
   }

   protected fun onHitEntity(pResult: EntityHitResult) {
      val entity: Entity = pResult.getEntity()
      if (this.tickCount >= 2 && entity != this.getVehicle() && entity !is C4Entity) {
         val rayStart: Vec3 = this.position().subtract(this.getDeltaMovement())
         val rayEnd: Vec3 = rayStart.add(this.getDeltaMovement().scale(3.0))
         this.entityData.set(TARGET_UUID, entity.getStringUUID())
         this.onEntity = true
         this.setDeltaMovement(Vec3.ZERO)
         val aabb: AABB = entity.getBoundingBox()
         this.entityData.set(STICKY_ON_OBB, false)
         this.entityData.set(STICKY_Y_OFFSET, (float)(aabb.maxY - entity.getY()))
         this.setPos(entity.getX(), aabb.maxY, entity.getZ())
         this.setXRot(-90.0F)
         this.xRotO = this.getXRot()
         if (this.level() is ServerLevel && entity is OBBEntity && !(entity as OBBEntity).enableAABB()) {
            val obbs: java.util.List = (entity as OBBEntity).getOBBs()
            var closestHit: Triple = null

            for (obb in obbs) {
               if (obb.part != OBB.Part.COLLISION) {
                  val var10000: OBB.Companion = OBB.Companion
                  val hitPos: Vec3 = var10000.rayIntersect(obb, rayStart, rayEnd)
                  if (hitPos != null) {
                     val obbCenter: Double = rayStart.distanceToSqr(hitPos)
                     if (closestHit == null || obbCenter < (closestHit.getThird() as java.lang.Number).doubleValue()) {
                        closestHit = Triple(obb, hitPos, obbCenter)
                     }
                  }
               }
            }

            if (closestHit != null) {
               val var17: OBB = closestHit.component1() as OBB
               val var18: Vec3 = closestHit.component2() as Vec3
               val var19: Vector3d = var17.center
               val inverseRot: Quaterniond = Quaterniond(var17.rotation as Quaterniondc).conjugate()
               val localPos: Vector3d = Vector3d(var18.x - var19.x, var18.y - var19.y, var18.z - var19.z)
               inverseRot.transform(localPos)
               val faceIndex: Int = this.computeFaceIndex(localPos, var17.extents)
               val obbIndex: Int = obbs.indexOf(var17)
               this.entityData.set(STICKY_ON_OBB, true)
               this.entityData.set(STICKY_OBB_LOCAL_POS, Vector3f((float)localPos.x, (float)localPos.y, (float)localPos.z))
               this.entityData.set(STICKY_OBB_FACE, faceIndex)
               this.entityData.set(STICKY_OBB_INDEX, obbIndex)
               this.setPos(var18.x, var18.y, var18.z)
               this.weldToObb(var17, faceIndex)
            }
         }
      }
   }

   protected fun onHitBlock(pResult: BlockHitResult) {
      this.lastState = this.level().getBlockState(pResult.getBlockPos())
      val vec3: Vec3 = pResult.getLocation().subtract(this.getX(), this.getY(), this.getZ())
      this.setDeltaMovement(vec3)
      val vec31: Vec3 = vec3.normalize().scale(0.05)
      this.setPosRaw(this.getX() - vec31.x, this.getY() - vec31.y, this.getZ() - vec31.z)
      val var10001: Vec3 = Vec3.atLowerCornerOf(pResult.getDirection().getNormal())
      this.look(var10001)
      this.setYRot((float)(pResult.getDirection().get2DDataValue() * 90))
      val resultPos: BlockPos = pResult.getBlockPos()
      val state: BlockState = this.level().getBlockState(resultPos)
      val event: SoundEvent = state.getBlock().getSoundType(state, this.level() as LevelReader, resultPos, this).getBreakSound()
      val speed: Double = this.getDeltaMovement().length()
      if (speed > 0.1) {
         this.level()
            .playSound(
               null,
               pResult.getLocation().x,
               pResult.getLocation().y,
               pResult.getLocation().z,
               event,
               SoundSource.AMBIENT,
               Math.min(4.0F, (float)speed / 4.0F + 0.5F),
               1.0F
            )
         }

      this.inGround = true
   }

   public fun explode() {
      val pos: Vec3 = this.position()
      if (this.onEntity) {
         val var10000: Level = this.level()
         val radius: Entity = EntityFindUtil.findEntity(var10000, this.entityData.get(TARGET_UUID) as java.lang.String)
         if (radius != null) {
            val var10001: RegistryAccess = this.level().registryAccess()
            DamageHandlerKt.forceHurt(
               radius,
               ModDamageTypes.causeCustomExplosionDamage(var10001, this, this.getOwner() as Entity),
               (float)(ExplosionConfig.C4_EXPLOSION_DAMAGE.get() as java.lang.Number).intValue() * 0.5F
            )
            radius.invulnerableTime = 0
         }
      }

      if (this.level() is ServerLevel
         && ExplosionConfig.EXPLOSION_DESTROY.get() as java.lang.Boolean
         && ExplosionConfig.EXTRA_EXPLOSION_EFFECT.get() as java.lang.Boolean) {
         val var12: java.util.List = BlockPos.betweenClosedStream(AABB(pos, pos).inflate(2.0)).toList()

         for (`element$iv` in var12) {
            val it: BlockPos = `element$iv` as BlockPos
            if (this.level().getBlockState(`element$iv` as BlockPos).getBlock().defaultDestroyTime() != -1.0F) {
               this.level().destroyBlock(it, true)
            }
         }
      }

      val var13: CustomExplosion.Builder = CustomExplosion.Builder(this)
         .attacker(this.getOwner() as Entity)
         .damage((float)(ExplosionConfig.C4_EXPLOSION_DAMAGE.get() as java.lang.Number).intValue())
         .radius((float)(ExplosionConfig.C4_EXPLOSION_RADIUS.get() as java.lang.Number).intValue())
         var13.position(pos).explode()
      this.discard()
   }

   protected final val waterInertia: Float
      protected final get() {
         return 0.6F
      }


   public open fun isPickable(): Boolean {
      return true
   }

   public final val itemStack: ItemStack
      public final get() {
         val stack: ItemStack = ItemStack(ModItems.C4_BOMB.get() as ItemLike)
         if (this.getEntityData().get(IS_CONTROLLABLE) as java.lang.Boolean) {
            val tag: CompoundTag = NBTTool.getTag(stack)
            tag.putBoolean("Control", true)
            NBTTool.saveTag(stack, tag)
         }

         return stack
      }


   public fun defuse() {
      this.discard()
      val entity: ItemEntity = ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), this.itemStack)
      if (!this.level().isClientSide) {
         this.level().addFreshEntity(entity as Entity)
      }
   }

   public final val bombTick: Int
      public final get() {
         val var10000: Any = this.entityData.get(BOMB_TICK)
         return (var10000 as java.lang.Number).intValue()
      }


   @JvmOverloads
   open fun C4Entity(owner: LivingEntity?, level: Level) {
      this(owner, level, false, 4, null)
   }

   @JvmStatic
   fun {
      var var10000: EntityDataAccessor = SynchedEntityData.defineId(C4Entity.class, EntityDataSerializers.OPTIONAL_UUID)
      OWNER_UUID = var10000
      var10000 = SynchedEntityData.defineId(C4Entity.class, EntityDataSerializers.STRING)
      LAST_ATTACKER_UUID = var10000
      var10000 = SynchedEntityData.defineId(C4Entity.class, EntityDataSerializers.STRING)
      TARGET_UUID = var10000
      var10000 = SynchedEntityData.defineId(C4Entity.class, EntityDataSerializers.BOOLEAN)
      IS_CONTROLLABLE = var10000
      var10000 = SynchedEntityData.defineId(C4Entity.class, EntityDataSerializers.INT)
      BOMB_TICK = var10000
      var10000 = SynchedEntityData.defineId(C4Entity.class, EntityDataSerializers.BOOLEAN)
      STICKY_ON_OBB = var10000
      var10000 = SynchedEntityData.defineId(C4Entity.class, EntityDataSerializers.VECTOR3)
      STICKY_OBB_LOCAL_POS = var10000
      var10000 = SynchedEntityData.defineId(C4Entity.class, EntityDataSerializers.INT)
      STICKY_OBB_FACE = var10000
      var10000 = SynchedEntityData.defineId(C4Entity.class, EntityDataSerializers.INT)
      STICKY_OBB_INDEX = var10000
      var10000 = SynchedEntityData.defineId(C4Entity.class, EntityDataSerializers.FLOAT)
      STICKY_Y_OFFSET = var10000
      var10000 = SynchedEntityData.defineId(C4Entity.class, EntityDataSerializers.BOOLEAN)
      ON_ENTITY = var10000
      var10000 = SynchedEntityData.defineId(C4Entity.class, EntityDataSerializers.QUATERNION)
      QUATERNION = var10000
   }

   public companion object {
      public final val MODEL: ResourceLocation

      @JvmField
      @NotNull
      protected final val OWNER_UUID: EntityDataAccessor<Optional<UUID>>

      @JvmField
      @NotNull
      protected final val LAST_ATTACKER_UUID: EntityDataAccessor<String>

      @JvmField
      @NotNull
      protected final val TARGET_UUID: EntityDataAccessor<String>

      @JvmField
      @NotNull
      public final val IS_CONTROLLABLE: EntityDataAccessor<Boolean>

      @JvmField
      @NotNull
      public final val BOMB_TICK: EntityDataAccessor<Int>

      @JvmField
      @NotNull
      public final val STICKY_ON_OBB: EntityDataAccessor<Boolean>

      @JvmField
      @NotNull
      public final val STICKY_OBB_LOCAL_POS: EntityDataAccessor<Vector3f>

      @JvmField
      @NotNull
      public final val STICKY_OBB_FACE: EntityDataAccessor<Int>

      @JvmField
      @NotNull
      public final val STICKY_OBB_INDEX: EntityDataAccessor<Int>

      @JvmField
      @NotNull
      public final val STICKY_Y_OFFSET: EntityDataAccessor<Float>

      @JvmField
      @NotNull
      public final val ON_ENTITY: EntityDataAccessor<Boolean>

      @JvmField
      @NotNull
      public final val QUATERNION: EntityDataAccessor<Quaternionf>

      public const val DEFAULT_DEFUSE_PROGRESS: Int = 100

      protected fun lerpRotation(pCurrentRotation: Float, pTargetRotation: Float): Float {
         var pCurrentRotationx: Float = pCurrentRotation

         while (pTargetRotation - pCurrentRotationx < -180.0F) {
            pCurrentRotationx -= 360.0F
         }

         while (pTargetRotation - pCurrentRotationx >= 180.0F) {
            pCurrentRotationx += 360.0F
         }

         return Mth.lerp(0.2F, pCurrentRotationx, pTargetRotation)
      }
   }
}
