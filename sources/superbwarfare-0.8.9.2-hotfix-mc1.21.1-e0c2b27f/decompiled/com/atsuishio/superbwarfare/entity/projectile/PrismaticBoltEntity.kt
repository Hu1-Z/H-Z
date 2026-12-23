package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.init.ModEntities
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.SynchedEntityData.Builder
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MoverType
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3

public open class PrismaticBoltEntity : Entity {
   public final var randomAngle: Float = (Math.random() * 2 - 1) * 45
      internal set

   public final var tickO: Int
      internal set

   public final var tick: Int
      internal set

   public constructor(type: EntityType<out PrismaticBoltEntity>, world: Level) : super(type, world)
   public constructor(level: Level) : super(ModEntities.PRISMATIC_BOLT.get() as EntityType, level)
   protected open fun readAdditionalSaveData(compoundTag: CompoundTag) {
   }

   protected open fun addAdditionalSaveData(compoundTag: CompoundTag) {
   }

   protected open fun defineSynchedData(builder: Builder) {
   }

   public open fun tick() {
      this.tickO = this.tick
      super.tick()
      val var1: Int = this.tick++
      if (this.tick > 4) {
         this.discard()
      }
   }

   public fun getLerpTick(tickDelta: Float): Float {
      return Mth.lerp(tickDelta, (float)this.tickO, (float)this.tick)
   }

   public open fun move(pType: MoverType, pPos: Vec3) {
   }
}
