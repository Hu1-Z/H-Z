package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.annotation.ExcludeBvrSync
import com.atsuishio.superbwarfare.client.animation.AnimationPlayType
import com.atsuishio.superbwarfare.client.animation.entity.VehicleAnimationContext
import com.atsuishio.superbwarfare.client.animation.entity.VehicleAnimationInstance
import com.atsuishio.superbwarfare.entity.EntityUtilKt
import com.atsuishio.superbwarfare.entity.vehicle.base.SpArtilleryEntity
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.tools.VectorTool
import com.atsuishio.superbwarfare.tools.VectorToolKt
import net.minecraft.ChatFormatting
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.network.syncher.SynchedEntityData.Builder
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.Mth
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import org.jetbrains.annotations.NotNull
import org.joml.Vector3f

public open class Fh77bwEntity(type: EntityType<Fh77bwEntity>, world: Level) : SpArtilleryEntity(type, world) {
   private final var wasClose: Boolean
   private final var wasOut: Boolean
   private final var wasHoeUp: Boolean

   public open var close: Boolean
      public open get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(CLOSE, this, $$delegatedProperties[0])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(CLOSE, this, $$delegatedProperties[0], var1)
      }


   @JvmStatic
   fun `getClose$delegate`(var0: Fh77bwEntity) {
      CLOSE
   }

   public open var opened: Boolean
      public open get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(OPENED, this, $$delegatedProperties[1])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(OPENED, this, $$delegatedProperties[1], var1)
      }


   @JvmStatic
   fun `getOpened$delegate`(var0: Fh77bwEntity) {
      OPENED
   }

   public open var out: Boolean
      public open get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(OUT, this, $$delegatedProperties[2])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(OUT, this, $$delegatedProperties[2], var1)
      }


   @JvmStatic
   fun `getOut$delegate`(var0: Fh77bwEntity) {
      OUT
   }

   public open var hoeUp: Boolean
      public open get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(HOE_UP, this, $$delegatedProperties[3])
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(HOE_UP, this, $$delegatedProperties[3], var1)
      }


   @JvmStatic
   fun `getHoeUp$delegate`(var0: Fh77bwEntity) {
      HOE_UP
   }

   public override fun baseTick() {
      super.baseTick()
      val tryMove: Boolean = this.forwardInputDown() || this.backInputDown()
      if (this.getNthEntity(this.getTurretControllerIndex()) == null) {
         if ((this.getDeltaMovement().horizontalDistanceSqr() > 0.007 || tryMove) && !this.getLockTurret()) {
            val var10001: Vector3f = this.getViewVec(this, 1.0F).toVector3f()
            this.setShootVec(var10001)
            if (VectorToolKt.angleTo(VectorToolKt.toVec3(this.getShootVec()), this.getShootVec("Main", 1.0F)) < 0.5) {
               this.close = true
               Mod.Companion.queueServerWork(3, { 
                  `this$0`.setLockTurret(true)
               })
            } else {
               this.close = false
            }

            val var10000: Vec3 = VectorToolKt.toVec3(this.getShootVec())
            val var6: Vec3 = this.getShootVec("Main", 1.0F).multiply(1.0, 0.0, 1.0)
            if (VectorToolKt.angleTo(var10000, var6) > 2.0) {
               this.setTurretXRot(
                  RangesKt.coerceAtMost(this.getTurretXRot(), -10.0F * Mth.clamp(((float)25 - Mth.abs(this.getTurretYRot())) * 0.15F, 0.0F, 1.0F))
               )
            }

            if (VectorToolKt.angleTo(VectorToolKt.toVec3(this.getShootVec()), this.getShootVec("Main", 1.0F)) < 25.0) {
               this.out = false
            }
         }

         this.opened = false
      } else {
         Mod.Companion.queueServerWork(10, { 
            `this$0`.setLockTurret(false)
         })
         this.close = false
         if (this.opened) {
            this.close = true
            this.out = true
         }
      }

      if (this.getNthEntity(this.getTurretControllerIndex()) != null) {
         val var3: Vec3 = this.getLookAngle()
         if (VectorToolKt.angleTo(var3, this.getShootVec("Main", 1.0F)) > 25.0) {
            this.opened = true
         }
      }

      if (this.getDeltaMovement().horizontalDistanceSqr() > 0.004) {
         this.hoeUp = true
      } else {
         this.hoeUp = false
      }

      if (this.level().isClientSide) {
         val var4: VehicleAnimationInstance = this.getAnim()
         if (var4 == null) {
            return
         }

         val var5: VehicleAnimationContext = var4.context
         if (var5 == null) {
            return
         }

         if (this.close && !this.wasClose) {
            var5.stopAnimation("animation.fh_77bw.open", 80)
         } else if (!this.close && this.wasClose) {
            var5.playAnimation("animation.fh_77bw.open", AnimationPlayType.LOOP, 80)
         }

         if (this.out && !this.wasOut) {
            var5.playAnimation("animation.fh_77bw.out", AnimationPlayType.LOOP, 80)
         } else if (!this.out && this.wasOut) {
            var5.stopAnimation("animation.fh_77bw.out", 80)
         }

         if (this.hoeUp && !this.wasHoeUp) {
            var5.playAnimation("animation.fh_77bw.hoe_up", AnimationPlayType.LOOP, 80)
         } else if (!this.hoeUp && this.wasHoeUp) {
            var5.stopAnimation("animation.fh_77bw.hoe_up", 80)
         }

         this.wasClose = this.close
         this.wasOut = this.out
         this.wasHoeUp = this.hoeUp
      }

      if (!this.getLockTurret()) {
         this.setPower(0.0F)
      }
   }

   public override fun beforeShoot(living: LivingEntity?, weaponName: String?) {
      val level: Level = if (living != null) living.level() else null
      if (level is ServerLevel && weaponName == "Main") {
         ParticleTool.spawnBigCannonMuzzleParticles(this.getShootVec("Main", 1.0F), this.getShootPos("Main", 1.0F), level as ServerLevel, this)
      }
   }

   public open val turretTurnXSpeed: Float
      public open get() {
         return if (this.getLockTurret()) 0.0F else super.getTurretTurnXSpeed()
      }


   public open val turretTurnYSpeed: Float
      public open get() {
         return if (this.getLockTurret()) 0.0F else super.getTurretTurnYSpeed()
      }


   public open val customTurretMinPitch: Float
      public open get() {
         return if (Mth.abs(this.getTurretYRot()) < 18.0F && !this.getLockTurret() && !(this.getShootVec() == this.getViewVec(this, 1.0F).toVector3f()))
            10.0F * Mth.clamp(((float)18 - Mth.abs(this.getTurretYRot())) * 0.4F, 0.0F, 1.0F)
            else
            0.0F
         }


   public override fun canShoot(living: LivingEntity?): Boolean {
      if (living == this.getNthEntity(1)) {
         if (VectorTool.calculateAngle(this.getUpVec(1.0F), Vec3(0.0, 1.0, 0.0)) > 1.0) {
            if (living is Player) {
               (living as Player)
                  .displayClientMessage(Component.translatable("tips.superbwarfare.fh77bw.body_tilted").withStyle(ChatFormatting.RED) as Component, true)
               }

            return false
         }

         if (this.getDeltaMovement().lengthSqr() > 0.001) {
            if (living is Player) {
               (living as Player)
                  .displayClientMessage(Component.translatable("tips.superbwarfare.fh77bw.not_stopped").withStyle(ChatFormatting.RED) as Component, true)
               }

            return false
         }
      }

      return super.canShoot(living)
   }

   protected override fun defineSynchedData(builder: Builder) {
      super.defineSynchedData(builder)
      builder.define(CLOSE, true)
      builder.define(OPENED, false)
      builder.define(OUT, false)
      builder.define(HOE_UP, false)
   }

   public override fun addAdditionalSaveData(compound: CompoundTag) {
      super.addAdditionalSaveData(compound)
      compound.putBoolean("Close", this.close)
      compound.putBoolean("Opened", this.opened)
      compound.putBoolean("Out", this.out)
      compound.putBoolean("HoeUp", this.hoeUp)
   }

   protected override fun readAdditionalSaveData(compound: CompoundTag) {
      super.readAdditionalSaveData(compound)
      if (compound.contains("Close")) {
         this.close = compound.getBoolean("Close")
      }

      if (compound.contains("Opened")) {
         this.opened = compound.getBoolean("Opened")
      }

      if (compound.contains("Out")) {
         this.out = compound.getBoolean("Out")
      }

      if (compound.contains("HoeUp")) {
         this.hoeUp = compound.getBoolean("HoeUp")
      }
   }

   @JvmStatic
   fun {
      var var10000: EntityDataAccessor = SynchedEntityData.defineId(Fh77bwEntity.class, EntityDataSerializers.BOOLEAN)
      CLOSE = var10000
      var10000 = SynchedEntityData.defineId(Fh77bwEntity.class, EntityDataSerializers.BOOLEAN)
      OPENED = var10000
      var10000 = SynchedEntityData.defineId(Fh77bwEntity.class, EntityDataSerializers.BOOLEAN)
      OUT = var10000
      var10000 = SynchedEntityData.defineId(Fh77bwEntity.class, EntityDataSerializers.BOOLEAN)
      HOE_UP = var10000
   }

   public companion object {
      @ExcludeBvrSync(nbtKey = "Close")
      @JvmField
      @NotNull
      public final val CLOSE: EntityDataAccessor<Boolean>

      @ExcludeBvrSync(nbtKey = "Opened")
      @JvmField
      @NotNull
      public final val OPENED: EntityDataAccessor<Boolean>

      @ExcludeBvrSync(nbtKey = "Out")
      @JvmField
      @NotNull
      public final val OUT: EntityDataAccessor<Boolean>

      @ExcludeBvrSync(nbtKey = "HoeUp")
      @JvmField
      @NotNull
      public final val HOE_UP: EntityDataAccessor<Boolean>
   }
}
