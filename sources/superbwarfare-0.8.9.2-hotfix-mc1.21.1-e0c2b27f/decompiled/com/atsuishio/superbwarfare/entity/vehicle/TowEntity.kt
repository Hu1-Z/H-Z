package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.data.gun.AmmoConsumer
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.entity.EntityUtilKt
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.tools.FormatTool
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.tools.VectorToolKt
import java.util.UUID
import net.minecraft.core.RegistryAccess
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.network.syncher.SynchedEntityData.Builder
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level
import net.minecraft.world.level.Level.ExplosionInteraction
import net.minecraft.world.level.entity.EntityTypeTest
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import org.jetbrains.annotations.NotNull
import org.joml.Math

public class TowEntity(type: EntityType<TowEntity>, world: Level) : VehicleEntity(type, world) {
   protected override fun defineSynchedData(builder: Builder) {
      super.defineSynchedData(builder)
      builder.define(LOADED, false)
      builder.define(RELOAD_COOLDOWN, 0)
   }

   public final var loaded: Boolean
      public final get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(LOADED, this, $$delegatedProperties[0])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(LOADED, this, $$delegatedProperties[0], var1)
      }


   @JvmStatic
   fun `getLoaded$delegate`(var0: TowEntity) {
      LOADED
   }

   public final var reloadCooldown: Int
      public final get() {
         return EntityUtilKt.<java.lang.Number>getValue(RELOAD_COOLDOWN, this, $$delegatedProperties[1]).intValue()
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(RELOAD_COOLDOWN, this, $$delegatedProperties[1], var1)
      }


   @JvmStatic
   fun `getReloadCooldown$delegate`(var0: TowEntity) {
      RELOAD_COOLDOWN
   }

   public override fun addAdditionalSaveData(compound: CompoundTag) {
      super.addAdditionalSaveData(compound)
      compound.putBoolean("State", this.loaded)
      compound.putInt("ReloadCoolDown", this.reloadCooldown)
   }

   protected override fun readAdditionalSaveData(compound: CompoundTag) {
      super.readAdditionalSaveData(compound)
      this.loaded = compound.getBoolean("State")
      this.reloadCooldown = compound.getInt("ReloadCoolDown")
   }

   public override fun interact(player: Player, hand: InteractionHand): InteractionResult {
      val var10000: GunData = this.getGunData(0)
      if (var10000 == null) {
         return InteractionResult.SUCCESS
      } else {
         val coolDown: Int = (int)Math.ceil(20.0F / ((float)this.vehicleWeaponRpm(0) / (float)60))
         val stack: ItemStack = player.getMainHandItem()
         if (var10000.hasEnoughAmmoToShoot(player as Entity)) {
            this.loaded = true
            return super.interact(player, hand)
         } else {
            if (!this.loaded) {
               val var7: AmmoConsumer = GunData.selectedAmmoConsumer$default(var10000, null, 1, null)
               if (!var7.isAmmoItem(stack)) {
                  return super.interact(player, hand)
               }

               val level: Level = this.level()
               if (level is ServerLevel && this.reloadCooldown == 0) {
                  this.modifyGunData(0, { data: GunData ->
                     GunData.reloadAmmo$default(data, `$player` as Entity, false, 2, null)
                  })
                  this.loaded = true
                  (level as ServerLevel)
                     .playSound(
                        null, this.getOnPos(), ModSounds.TYPE_63_RELOAD.get() as SoundEvent, SoundSource.PLAYERS, 1.0F, this.random.nextFloat() * 0.1F + 0.9F
                     )
                  } else {
                  player.displayClientMessage(
                     Component.literal(
                        "${FormatTool.format1DZ$default((double)(coolDown - this.reloadCooldown) / (double)20, null, 2, null)} / ${FormatTool.format1DZ$default(
                           (double)coolDown / (double)20, null, 2, null
                        )}"
                     ) as Component,
                     true
                  )
               }
            } else {
               this.loaded = false
            }

            return InteractionResult.SUCCESS
         }
      }
   }

   public override fun baseTick() {
      super.baseTick()
      if (this.reloadCooldown > 0) {
         this.reloadCooldown = this.reloadCooldown + -1
      }
   }

   public override fun vehicleShoot(living: LivingEntity?, uuid: UUID?, targetPos: Vec3?) {
      super.vehicleShoot(living, uuid, targetPos)
      val barrelVector: Vec3 = this.getBarrelVector(1.0F)
      val pos: Vec3 = this.getShootPos(living as Entity, 1.0F).add(barrelVector.scale(-0.5))
      val ab: AABB = AABB(pos, pos).inflate(0.75).move(barrelVector.scale(-2.0)).expandTowards(barrelVector.scale(-5.0))
      this.reloadCooldown = (int)Math.ceil(20.0F / ((float)this.vehicleWeaponRpm(0) / (float)60))
      this.loaded = false

      for (entity in this.level().getEntities(EntityTypeTest.forClass(Entity.class), ab, { p0: Any ->
         `$tmp0`(p0)
      })) {
         val var10001: RegistryAccess = entity.level().registryAccess()
         entity.hurt(ModDamageTypes.causeBurnDamage(var10001, living as Entity), (float)30 - (float)2 * entity.distanceTo(this))
         val force: Double = 4 - 0.7 * entity.distanceTo(this)
         entity.push(-force * barrelVector.x, -force * barrelVector.y, -force * barrelVector.z)
      }

      val var12: Level = this.level()
      if (var12 is ServerLevel) {
         val var10000: Vec3 = VectorToolKt.unaryMinus(barrelVector)
         ParticleTool.spawnMediumCannonMuzzleParticles(var10000, pos, var12 as ServerLevel, this)
         ParticleTool.spawnMediumCannonMuzzleParticles(barrelVector, pos, var12 as ServerLevel, this)
      }
   }

   public override fun destroy() {
      val level: Level = this.level()
      if (level is ServerLevel) {
         val x: Double = this.getX()
         val y: Double = this.getY()
         val z: Double = this.getZ()
         (level as ServerLevel).explode(null, x, y, z, 0.0F, ExplosionInteraction.NONE)
         val mortar: ItemEntity = ItemEntity(level, x, y + 1, z, ItemStack(ModItems.MORTAR_BARREL.get() as ItemLike))
         mortar.setPickUpDelay(10)
         (level as ServerLevel).addFreshEntity(mortar as Entity)
      }

      super.destroy()
      this.discard()
   }

   @JvmStatic
   fun {
      var var10000: EntityDataAccessor = SynchedEntityData.defineId(TowEntity.class, EntityDataSerializers.BOOLEAN)
      LOADED = var10000
      var10000 = SynchedEntityData.defineId(TowEntity.class, EntityDataSerializers.INT)
      RELOAD_COOLDOWN = var10000
   }

   public companion object {
      @JvmField
      @NotNull
      public final val LOADED: EntityDataAccessor<Boolean>

      public final val RELOAD_COOLDOWN: EntityDataAccessor<Int>
   }
}
