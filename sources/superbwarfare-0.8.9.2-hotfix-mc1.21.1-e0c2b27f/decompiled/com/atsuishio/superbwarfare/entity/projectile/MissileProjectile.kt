package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.config.server.SyncConfig
import com.atsuishio.superbwarfare.entity.IBvrSyncableEntity
import com.atsuishio.superbwarfare.init.ModSerializers
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.network.message.receive.EntityRelationSyncMessage
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.SeekTool
import com.atsuishio.superbwarfare.tools.ServerSyncedEntityHandler
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializer
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.network.syncher.SynchedEntityData.Builder
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.Entity.RemovalReason
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.ThrowableItemProjectile
import net.minecraft.world.level.Level
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn
import org.jetbrains.annotations.NotNull

public abstract class MissileProjectile : DestroyableProjectile, ITrackableProjectile, IEntityWithComplexSpawn, IBvrSyncableEntity {
   private final var guideTypeValue: Int
   private final var distractedValue: Boolean
   private final var lostValue: Boolean
   private final var lostTargetValue: Boolean

   public final var lostTargetTick: Int
      internal set

   public override fun getTargetPos(): Vec3? {
      val v: Vec3 = this.entityData.get(TARGET_POS) as Vec3
      return if (v == Vec3.ZERO) null else v
   }

   public override fun setTargetPos(value: Vec3?) {
      var var10002: Vec3 = value
      if (value == null) {
         var10002 = Vec3.ZERO
      }

      this.entityData.set(TARGET_POS, var10002)
   }

   public override fun getGuideType(): Int {
      return this.guideTypeValue
   }

   public override fun setGuideType(value: Int) {
      this.guideTypeValue = value
   }

   public override fun isDistracted(): Boolean {
      return this.distractedValue
   }

   public override fun setDistracted(value: Boolean) {
      this.distractedValue = value
   }

   public override fun isLost(): Boolean {
      return this.lostValue
   }

   public override fun setLost(value: Boolean) {
      this.lostValue = value
   }

   public override fun isLostTarget(): Boolean {
      return this.lostTargetValue
   }

   public override fun setLostTarget(value: Boolean) {
      this.lostTargetValue = value
   }

   public override fun getTargetUUID(): String {
      val var10000: Any = this.entityData.get(TARGET_UUID)
      return var10000 as java.lang.String
   }

   public override fun setTargetUUID(value: String) {
      this.entityData.set(TARGET_UUID, value)
   }

   open fun MissileProjectile(pEntityType: EntityType<out ThrowableItemProjectile>, pLevel: Level) {
      super(pEntityType, pLevel)
   }

   open fun MissileProjectile(pEntityType: EntityType<out ThrowableItemProjectile>, pShooter: Entity?, pLevel: Level) {
      super(pEntityType, pLevel)
      this.setOwner(pShooter)
      if (pShooter != null) {
         this.setPos(pShooter.getX(), pShooter.getEyeY() - 0.1, pShooter.getZ())
      }
   }

   public fun setTargetUuid(uuid: String) {
      this.setTargetUUID(uuid)
   }

   public fun setTargetVec(targetPos: Vec3?) {
      if (targetPos != null) {
         this.setTargetPos(targetPos)
      }
   }

   protected override fun defineSynchedData(builder: Builder) {
      super.defineSynchedData(builder)
      builder.define(TARGET_UUID, "none")
      builder.define(TARGET_POS, Vec3.ZERO)
   }

   public override fun buildBvrSyncNbt(tag: CompoundTag) {
      val var10000: java.lang.String = this.getEncodeId()
      if (var10000 != null) {
         tag.putString("id", var10000)
         tag.putInt("EntityId", this.getId())
         tag.putDouble("PosX", this.getX())
         tag.putDouble("PosY", this.getY())
         tag.putDouble("PosZ", this.getZ())
         tag.putDouble("MotionX", this.getDeltaMovement().x)
         tag.putDouble("MotionY", this.getDeltaMovement().y)
         tag.putDouble("MotionZ", this.getDeltaMovement().z)
         tag.putFloat("Yaw", this.getYRot())
         tag.putFloat("Pitch", this.getXRot())
         tag.putUUID("UUID", this.uuid)
         tag.putString("TargetUuid", this.getTargetUUID())
         val tp: Vec3 = this.getTargetPos()
         if (tp != null) {
            tag.putDouble("TargetPosX", tp.x)
            tag.putDouble("TargetPosY", tp.y)
            tag.putDouble("TargetPosZ", tp.z)
         }
      }
   }

   public override fun readAdditionalSaveData(compound: CompoundTag) {
      super.readAdditionalSaveData(compound)
      if (compound.contains("TargetUuid")) {
         val var10001: java.lang.String = compound.getString("TargetUuid")
         this.setTargetUUID(var10001)
      }

      if (compound.contains("TargetPosX")) {
         this.setTargetPos(Vec3(compound.getDouble("TargetPosX"), compound.getDouble("TargetPosY"), compound.getDouble("TargetPosZ")))
      }
   }

   public override fun addAdditionalSaveData(compound: CompoundTag) {
      super.addAdditionalSaveData(compound)
      compound.putString("TargetUuid", this.getTargetUUID())
      val tp: Vec3 = this.getTargetPos()
      if (tp != null) {
         compound.putDouble("TargetPosX", tp.x)
         compound.putDouble("TargetPosY", tp.y)
         compound.putDouble("TargetPosZ", tp.z)
      }
   }

   public override fun afterHitBlock(result: BlockHitResult) {
      if (this.level() is ServerLevel) {
         this.destroyBlock(result)
      }
   }

   protected override fun updateRotation() {
   }

   public open fun isNoGravity(): Boolean {
      return true
   }

   public override fun getCustomGravity(): Float {
      return 0.0F
   }

   public override fun tick() {
      super.tick()
      this.distractedByDecoy()
      if (this.level() is ServerLevel && this.getOwner() != null && this.isAlive()) {
         val var10000: Level = this.level()
         val targetEntity: Entity = EntityFindUtil.findEntity(var10000, this.getTargetUUID())
         if (targetEntity != null) {
            this.setTargetPos(targetEntity.position())
         }

         val var7: Int = this.tickCount
         val var10001: Any = SyncConfig.SYNC_ENTITY_INTERVAL.get()
         if (var7 % (var10001 as java.lang.Number).intValue() == 0) {
            ServerSyncedEntityHandler.register(this as Entity, this.getTargetPos())
            val srv: MinecraftServer = this.getServer()
            if (srv != null) {
               val dim: ResourceLocation = this.level().dimension().location()
               val msg: EntityRelationSyncMessage = EntityRelationSyncMessage(dim, CollectionsKt.listOf(this.getId()), null, null, 12, null)

               for (player in srv.getPlayerList().getPlayers()) {
                  if (SeekTool.IS_FRIENDLY.test(player, this.getOwner())) {
                     MinecraftUtil.sendPacketTo(player as Player, msg)
                  }
               }
            }
         }

         if (this.lostTargetTick > 100) {
            this.discard()
            val var8: Vec3 = this.position()
            this.causeExplode(var8)
         }
      }
   }

   public open fun remove(reason: RemovalReason) {
      if (!this.level().isClientSide) {
         ServerSyncedEntityHandler.unregister(this as Entity)
      }

      super.remove(reason)
   }

   public override fun forceLoadChunk(): Boolean {
      return true
   }

   public open fun distractedByDecoy() {
      if (!this.isDistracted()) {
         for (d in SequencesKt.toList(SequencesKt.filter(CollectionsKt.asSequence(SeekTool.seekLivingEntities(this as Entity, 32.0, 60.0)), { it: Entity ->
            it.getType().is(ModTags.EntityTypes.DECOY)
         }))) {
            if (Math.random() < 0.25) {
               val var10001: java.lang.String = d.getStringUUID()
               this.setTargetUUID(var10001)
               this.setDistracted(true)
               return
            }
         }
      }
   }

   public override fun getNoHitTicks(): Int {
      return 3
   }

   override fun turn(vec3: Vec3, turnSpeed: Float) {
      ITrackableProjectile.DefaultImpls.turn(this, vec3, turnSpeed)
   }

   override fun turnYaw(vec3: Vec3, turnSpeed: Float) {
      ITrackableProjectile.DefaultImpls.turnYaw(this, vec3, turnSpeed)
   }

   @JvmStatic
   fun {
      var var10000: EntityDataAccessor = SynchedEntityData.defineId(MissileProjectile.class, EntityDataSerializers.STRING)
      TARGET_UUID = var10000
      var10000 = SynchedEntityData.defineId(MissileProjectile.class, ModSerializers.VEC3_SERIALIZER.get() as EntityDataSerializer)
      TARGET_POS = var10000
   }

   public companion object {
      @JvmField
      @NotNull
      public final val TARGET_UUID: EntityDataAccessor<String>

      @JvmField
      @NotNull
      public final val TARGET_POS: EntityDataAccessor<Vec3>
   }
}
