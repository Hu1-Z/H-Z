package com.atsuishio.superbwarfare.event

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.event.ReloadEvent
import com.atsuishio.superbwarfare.capability.player.PlayerVariable
import com.atsuishio.superbwarfare.data.gun.Ammo
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.ReloadType
import com.atsuishio.superbwarfare.data.gun.SoundInfo
import com.atsuishio.superbwarfare.data.gun.subdata.Reload
import com.atsuishio.superbwarfare.data.gun.value.ReloadState
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModAttachments
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.perk.PerkInstance
import com.atsuishio.superbwarfare.tools.InventoryTool
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.SoundTool
import java.util.function.Consumer
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.Vec3i
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler
import net.neoforged.neoforge.energy.IEnergyStorage
import net.neoforged.neoforge.items.IItemHandler

@SourceDebugExtension(["SMAP\nGunEventHandler.kt\nKotlin\n*S Kotlin\n*F\n+ 1 GunEventHandler.kt\ncom/atsuishio/superbwarfare/event/GunEventHandler\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,837:1\n1869#2,2:838\n*S KotlinDebug\n*F\n+ 1 GunEventHandler.kt\ncom/atsuishio/superbwarfare/event/GunEventHandler\n*L\n149#1:838,2\n*E\n"])
public object GunEventHandler {
   private fun handleGunBolt(data: GunData) {
      if (!data.item.useSpecialFireProcedure(data)) {
         if (data.bolt.actionTimer.get() > 0) {
            data.nbtVersion.invalidateStructural()
         }

         data.bolt.actionTimer.reduce()
         val var10000: Consumer = data.item.boltTimeBehaviors.get(data.bolt.actionTimer.get())
         if (var10000 != null) {
            var10000.accept(data)
         }

         if (data.bolt.actionTimer.get() == 1) {
            data.bolt.needed.set(false)
         }
      }
   }

   public fun playGunBoltSounds(shooter: Entity?, data: GunData) {
      if (shooter is ServerPlayer) {
         val sound: SoundEvent = (data.get(GunProp.SOUND_INFO) as SoundInfo).bolt
         if (sound != null) {
            SoundTool.playLocalSound(shooter as ServerPlayer, sound, 2.0F, 1.0F)
         }

         val shooterHeight: Double = (shooter as ServerPlayer)
            .getEyePosition()
            .distanceTo(
               Vec3.atLowerCornerOf(
                  (shooter as ServerPlayer)
                     .level()
                     .clip(
                        ClipContext(
                           (shooter as ServerPlayer).getEyePosition(),
                           (shooter as ServerPlayer).getEyePosition().add(Vec3(0.0, -1.0, 0.0).scale(10.0)),
                           Block.OUTLINE,
                           Fluid.NONE,
                           shooter
                        )
                     )
                     .getBlockPos() as Vec3i
               )
            )
            Mod.Companion.queueServerWork((int)((double)data.bolt.actionTimer.get() / 2.0 + 1.5 * shooterHeight), { 
            if (GunData.selectedAmmoConsumer$default(`$data`, null, 1, null).type === AmmoConsumer.AmmoConsumeType.PLAYER_AMMO) {
               val ammoType: Ammo = GunData.selectedAmmoConsumer$default(`$data`, null, 1, null).playerAmmoType
               when (if (ammoType == null) -1 else GunEventHandler.WhenMappings.$EnumSwitchMapping$0[ammoType.ordinal()]) {
                  1 -> {
                     val var6: ServerPlayer = `$shooter` as ServerPlayer
                     val var9: Any = ModSounds.SHELL_CASING_SHOTGUN.get()
                     SoundTool.playLocalSound(var6, var9 as SoundEvent, (float)Math.max(0.75 - 0.12 * `$shooterHeight`, 0.0), 1.0F)
                  }
                  2, 3 -> {
                     val var5: ServerPlayer = `$shooter` as ServerPlayer
                     val var8: Any = ModSounds.SHELL_CASING_50CAL.get()
                     SoundTool.playLocalSound(var5, var8 as SoundEvent, (float)Math.max((double)1 - 0.15 * `$shooterHeight`, 0.0), 1.0F)
                  }
                  else -> {
                     val var10000: ServerPlayer = `$shooter` as ServerPlayer
                     val var10001: Any = ModSounds.SHELL_CASING_NORMAL.get()
                     SoundTool.playLocalSound(var10000, var10001 as SoundEvent, (float)Math.max(1.5 - 0.2 * `$shooterHeight`, 0.0), 1.0F)
                  }
               }
            } else {
               val var7: ServerPlayer = `$shooter` as ServerPlayer
               val var10: Any = ModSounds.SHELL_CASING_NORMAL.get()
               SoundTool.playLocalSound(var7, var10 as SoundEvent, (float)Math.max(1.5 - 0.2 * `$shooterHeight`, 0.0), 1.0F)
            }
         })
      }
   }

   private fun finishReload(shooter: Entity?, data: GunData) {
      if (data.item.isOpenBolt(data)) {
         if (!data.hasEnoughAmmoToShoot(shooter)) {
            this.finishGunEmptyReload(shooter, data)
         } else {
            this.finishGunNormalReload(shooter, data)
         }
      } else {
         this.finishGunEmptyReload(shooter, data)
      }

      data.reload.setTime(0)
      data.reload.setState(ReloadState.NOT_RELOADING)
      data.reload.reloadStarter.finish()
      data.nbtVersion.invalidateStructural()
   }

   public fun init(shooter: Entity?, data: GunData) {
      if (!data.initialized()) {
         data.initialize()
         if (shooter is Player && (shooter as Player).isCreative()) {
            data.ammo.set(data.get(GunProp.MAGAZINE).intValue())
         }
      }
   }

   public fun tickPerk(shooter: Entity?, data: GunData) {
      for (type in GunData.PERK_TYPES) {
         for (`element$iv` in data.perk.getInstances(type)) {
            (`element$iv` as PerkInstance).perk.tick(data, `element$iv` as PerkInstance, shooter)
         }
      }
   }

   public fun autoReload(shooter: Entity?, data: GunData, inMainHand: Boolean) {
      val var10000: java.lang.Boolean = data.get(GunProp.AUTO_RELOAD)
      if (var10000 != null) {
         if (inMainHand && var10000) {
            if (!data.hasEnoughAmmoToShoot(shooter)) {
               this.tryStartReload(shooter, data, false)
            }
         }
      }
   }

   public fun tryStartReload(shooter: Entity?, data: GunData, save: Boolean = true) {
      if (!data.useBackpackAmmo() && !data.meleeOnly()) {
         if ((shooter == null || !shooter.isSpectator())
            && !data.charging()
            && !data.reloading()
            && data.reload.time() == 0
            && data.bolt.actionTimer.get() == 0) {
            if (!data.hasBackupAmmo(shooter)) {
               return
            }

            val reloadTypes: java.util.Set = data.get(GunProp.RELOAD_TYPES)
            val canMagazineReload: Boolean = reloadTypes.contains(ReloadType.MAGAZINE) && !reloadTypes.contains(ReloadType.CLIP)
            val canClipLoad: Boolean = !data.hasEnoughAmmoToShoot(shooter) && reloadTypes.contains(ReloadType.CLIP)
            val canSingleReload: Boolean = reloadTypes.contains(ReloadType.ITERATIVE)
            if (!canMagazineReload && !canClipLoad) {
               if (!canSingleReload || data.ammo.get() >= data.get(GunProp.MAGAZINE).intValue()) {
                  return
               }

               data.reload.singleReloadStarter.markStart()
               data.nbtVersion.invalidateStructural()
            } else if (data.ammo.get()
               < data.get(GunProp.MAGAZINE).intValue() + (if (data.item.isOpenBolt(data) && data.item.hasBulletInBarrel(data)) 1 else 0)) {
               data.startReload()
            }

            data.burstAmount.reset()
            if (save) {
               data.save()
            }
         }
      }
   }

   @JvmOverloads
   public fun handleCooldown(shooter: Entity?, data: GunData, environmentRate: Double? = null) {
      val rate: Double = environmentRate ?: this.computeEnvironmentRate(shooter, data)
      val heatO: Double = data.heat.get()
      val heat: Double = Math.max(heatO - data.get(GunProp.NATURAL_COOLDOWN).doubleValue() * rate, 0.0)
      if (heat != heatO) {
         data.nbtVersion.invalidateStructural()
         data.heat.set(heat)
      }

      if (data.heat.get() < 80.0 && data.overHeat.get()) {
         data.overHeat.set(false)
      }
   }

   public fun computeEnvironmentRate(shooter: Entity?, data: GunData): Double {
      if (shooter == null) {
         return 1.0
      } else {
         return if (shooter.wasInPowderSnow)
            data.get(GunProp.IN_SNOW_COOLDOWN_RATE).doubleValue()
            else
            (
               if (shooter.isInWaterOrRain())
                  data.get(GunProp.IN_WATER_COOLDOWN_RATE).doubleValue()
                  else
                  (
                     if (shooter.isOnFire())
                        data.get(GunProp.IN_FIRE_COOLDOWN_RATE).doubleValue()
                        else
                        (if (shooter.isInLava()) data.get(GunProp.IN_LAVA_COOLDOWN_RATE).doubleValue() else 1.0)
                  )
            )
         }
   }

   public fun redrawExtraAmmo(shooter: Entity?, data: GunData) {
      val hasBulletInBarrel: Boolean = data.item.hasBulletInBarrel(data)
      val ammoCount: Int = data.ammo.get()
      val magazine: Int = data.get(GunProp.MAGAZINE).intValue()
      if (hasBulletInBarrel && ammoCount > magazine + 1 || !hasBulletInBarrel && ammoCount > magazine) {
         val count: Int = ammoCount - magazine - (if (hasBulletInBarrel) 1 else 0)
         if (shooter is Player) {
            val capability: PlayerVariable = ((shooter as Player).getData(ModAttachments.PLAYER_VARIABLE) as PlayerVariable).watch()
            if (GunData.selectedAmmoConsumer$default(data, null, 1, null).type === AmmoConsumer.AmmoConsumeType.PLAYER_AMMO) {
               val ammoType: Ammo = GunData.selectedAmmoConsumer$default(data, null, 1, null).playerAmmoType
               if (ammoType != null) {
                  ammoType.add(capability, count)
               }
            }

            (shooter as Player).setData(ModAttachments.PLAYER_VARIABLE, capability)
            capability.sync(shooter)
         }

         data.ammo.set(magazine + (if (hasBulletInBarrel) 1 else 0))
      }
   }

   public fun gunTick(shooter: Entity?, data: GunData, inMainHand: Boolean) {
      this.gunTick(shooter, data, inMainHand, this.computeEnvironmentRate(shooter, data))
   }

   public fun gunTick(shooter: Entity?, data: GunData, inMainHand: Boolean, environmentRate: Double) {
      this.init(shooter, data)
      this.autoReload(shooter, data, inMainHand)
      this.tickPerk(shooter, data)
      this.handleCooldown(shooter, data, environmentRate)
      this.redrawExtraAmmo(shooter, data)
      data.shootAnimationTimer.set(Math.max(data.shootAnimationTimer.get() - 1, 0))
      data.shootTimer.set(Math.max(data.shootTimer.get() - 1, 0))
      if (inMainHand) {
         this.handleGunBolt(data)
         if (data.reload.reloadStarter.start()) {
            MinecraftUtil.postEvent(ReloadEvent.Pre(shooter, data))
            this.startReload(shooter, data)
         }

         val soundInfo: SoundInfo = data.get(GunProp.SOUND_INFO)
         val sound1p: SoundEvent = soundInfo.vehicleReload
         if (data.reload.time()
               == (
                  if (soundInfo.vehicleReloadSoundTime != 0)
                     Mth.clamp(soundInfo.vehicleReloadSoundTime, 1, data.get(GunProp.EMPTY_RELOAD_TIME).intValue() - 1)
                     else
                     data.get(GunProp.EMPTY_RELOAD_TIME).intValue() - 1
               )
            && shooter is VehicleEntity) {
            for (passenger in (shooter as VehicleEntity).getPassengers()) {
               if (passenger is ServerPlayer) {
                  SoundTool.playLocalSound(passenger as ServerPlayer, sound1p, 3.0F, 1.0F)
               }
            }

            (shooter as VehicleEntity)
               .level()
               .playSound(shooter, (shooter as VehicleEntity).getOnPos(), soundInfo.vehicleReload3p, SoundSource.PLAYERS, 2.0F, 1.0F)
            }

         if (data.reload.time() > 0) {
            data.nbtVersion.invalidateStructural()
         }

         data.reload.reduce()
         val var10000: Consumer = data.item.reloadTimeBehaviors.get(data.reload.time())
         if (var10000 != null) {
            var10000.accept(data)
         }

         if (data.reload.time() == 1) {
            this.finishReload(shooter, data)
         }

         this.handleGunSingleReload(shooter, data)
         this.handleSentinelCharge(shooter, data)
      }

      if (inMainHand && !data.reloading()) {
         if (data.currentAvailableShots(shooter) <= data.item.hideBulletChainBelowShots()) {
            data.hideBulletChain.set(true)
         }

         if (!data.hasEnoughAmmoToShoot(shooter)) {
            data.item.whenNoAmmo(data)
         }
      }

      data.item.tick(shooter, data, inMainHand)
      data.save()
   }

   private fun startReload(shooter: Entity?, data: GunData) {
      val reload: Reload = data.reload
      data.nbtVersion.invalidateStructural()
      if (data.item.isOpenBolt(data)) {
         if (!data.hasEnoughAmmoToShoot(shooter)) {
            reload.setTime(data.get(GunProp.EMPTY_RELOAD_TIME).intValue() + 1)
            reload.setState(ReloadState.EMPTY_RELOADING)
            this.playGunEmptyReloadSounds(shooter, data)
         } else {
            reload.setTime(data.get(GunProp.NORMAL_RELOAD_TIME).intValue() + 1)
            reload.setState(ReloadState.NORMAL_RELOADING)
            this.playGunNormalReloadSounds(shooter, data)
         }
      } else {
         reload.setTime(data.get(GunProp.EMPTY_RELOAD_TIME).intValue() + 2)
         reload.setState(ReloadState.EMPTY_RELOADING)
         this.playGunEmptyReloadSounds(shooter, data)
      }
   }

   public fun finishGunNormalReload(shooter: Entity?, data: GunData) {
      data.reloadAmmo(shooter, data.item().hasBulletInBarrel(data))
      MinecraftUtil.postEvent(ReloadEvent.Post(shooter, data))
   }

   public fun finishGunEmptyReload(shooter: Entity?, data: GunData) {
      GunData.reloadAmmo$default(data, shooter, false, 2, null)
      MinecraftUtil.postEvent(ReloadEvent.Post(shooter, data))
   }

   public fun playGunEmptyReloadSounds(shooter: Entity?, data: GunData) {
      if (shooter is ServerPlayer) {
         val sound: SoundEvent = (data.get(GunProp.SOUND_INFO) as SoundInfo).reloadEmpty
         if (sound != null) {
            SoundTool.playLocalSound(shooter as ServerPlayer, sound, 8.0F, 1.0F)
         }
      }
   }

   public fun playGunNormalReloadSounds(shooter: Entity?, data: GunData) {
      if (shooter is ServerPlayer) {
         val sound: SoundEvent = (data.get(GunProp.SOUND_INFO) as SoundInfo).reloadNormal
         if (sound != null) {
            SoundTool.playLocalSound(shooter as ServerPlayer, sound, 8.0F, 1.0F)
         }
      }
   }

   private fun handleGunSingleReload(shooter: Entity?, data: GunData) {
      val stack: ItemStack = data.stack()
      val reload: Reload = data.reload
      data.reload.prepareTimer.reduce()
      reload.prepareLoadTimer.reduce()
      reload.iterativeLoadTimer.reduce()
      reload.finishTimer.reduce()
      if (reload.singleReloadStarter.start()) {
         MinecraftUtil.postEvent(ReloadEvent.Pre(shooter, data))
         if (data.get(GunProp.PREPARE_LOAD_TIME).intValue() == 0 || data.hasEnoughAmmoToShoot(shooter) && !stack.is(ModItems.SECONDARY_CATACLYSM.get() as Item)
            )
          {
            if (data.get(GunProp.PREPARE_EMPTY_TIME).intValue() != 0 && !data.hasEnoughAmmoToShoot(shooter)) {
               this.playGunEmptyPrepareSounds(shooter, data)
               reload.prepareTimer.set(data.get(GunProp.PREPARE_EMPTY_TIME).intValue() + 1)
            } else {
               this.playGunPrepareReloadSounds(shooter, data)
               reload.prepareTimer.set(data.get(GunProp.PREPARE_TIME).intValue() + 1)
            }
         } else {
            this.playGunPrepareLoadReloadSounds(shooter, data)
            reload.prepareLoadTimer.set(data.get(GunProp.PREPARE_LOAD_TIME).intValue() + 1)
         }

         data.forceStop.set(false)
         data.stopped.set(false)
         reload.setStage(1)
         reload.setState(ReloadState.NORMAL_RELOADING)
         data.nbtVersion.invalidateStructural()
      }

      if (reload.prepareLoadTimer.get() == data.get(GunProp.PREPARE_AMMO_LOAD_TIME).intValue()) {
         this.prepareLoad(shooter, data)
      }

      if (reload.prepareTimer.get() == 1 || reload.prepareLoadTimer.get() == 1) {
         if (data.hasBackupAmmo(shooter) && data.ammo.get() < data.get(GunProp.MAGAZINE).intValue()) {
            reload.setStage(2)
         } else {
            reload.stage3Starter.markStart()
         }
      }

      if (data.forceStop.get() && reload.stage() == 2 && reload.iterativeLoadTimer.get() > 0) {
         data.stopped.set(true)
      }

      if ((reload.prepareTimer.get() == 0 || reload.iterativeLoadTimer.get() == 0)
         && reload.stage() == 2
         && reload.iterativeLoadTimer.get() == 0
         && !data.stopped.get()
         && data.ammo.get() < data.get(GunProp.MAGAZINE).intValue()) {
         this.playGunLoopReloadSounds(shooter, data)
         reload.iterativeLoadTimer.set(data.get(GunProp.ITERATIVE_TIME).intValue())
         data.loadIndex.set(if (data.loadIndex.get() == 1) 0 else 1)
         data.nbtVersion.invalidateStructural()
      }

      if (data.get(GunProp.ITERATIVE_AMMO_LOAD_TIME).intValue() == reload.iterativeLoadTimer.get()) {
         this.iterativeLoad(shooter, data)
      }

      if (reload.iterativeLoadTimer.get() == 1) {
         if (!data.hasBackupAmmo(shooter) || data.ammo.get() >= data.get(GunProp.MAGAZINE).intValue()) {
            reload.setStage(3)
         }

         if (data.stopped.get()) {
            reload.setStage(3)
            data.stopped.set(false)
            data.forceStop.set(false)
         }
      }

      if (reload.iterativeLoadTimer.get() == 1 && reload.stage() == 3 || reload.stage3Starter.shouldStart()) {
         reload.setStage(3)
         reload.stage3Starter.finish()
         reload.finishTimer.set(data.get(GunProp.FINISH_TIME).intValue() + 2)
         this.playGunEndReloadSounds(shooter, data)
      }

      if (stack.getItem() === ModItems.MARLIN.get() && reload.finishTimer.get() == 10) {
         data.isEmpty.set(false)
         data.closeStrike.set(false)
      }

      if (reload.finishTimer.get() == 1) {
         reload.setStage(0)
         if (data.get(GunProp.BOLT_ACTION_TIME).intValue() > 0) {
            data.bolt.needed.set(false)
            data.nbtVersion.invalidateStructural()
         }

         reload.setState(ReloadState.NOT_RELOADING)
         reload.singleReloadStarter.finish()
         MinecraftUtil.postEvent(ReloadEvent.Post(shooter, data))
      }

      if (reload.state() != ReloadState.NOT_RELOADING || reload.singleReloadStarter.shouldStart()) {
         data.nbtVersion.invalidateState()
      }
   }

   public fun prepareLoad(shooter: Entity?, data: GunData) {
      val available: Int = Math.min(Math.min(data.get(GunProp.MAGAZINE).intValue() - data.ammo.get(), 1), data.countBackupAmmo(shooter))
      data.ammo.add(available)
      data.nbtVersion.invalidateStructural()
      if (!InventoryTool.hasCreativeAmmoBox(shooter)) {
         data.consumeBackupAmmo(shooter, available)
      }
   }

   public fun iterativeLoad(shooter: Entity?, data: GunData) {
      val available: Int = Math.min(
         Math.min(data.get(GunProp.MAGAZINE).intValue() - data.ammo.get(), data.get(GunProp.ITERATIVE_LOAD_AMOUNT).intValue()), data.countBackupAmmo(shooter)
      )
      data.ammo.add(available)
      data.nbtVersion.invalidateStructural()
      if (!InventoryTool.hasCreativeAmmoBox(shooter)) {
         if (shooter != null) {
            shooter.setData(ModAttachments.PLAYER_VARIABLE, shooter.getData(ModAttachments.PLAYER_VARIABLE) as PlayerVariable)
         }

         data.consumeBackupAmmo(shooter, available)
      }
   }

   public fun playGunPrepareReloadSounds(shooter: Entity?, data: GunData) {
      if (shooter is ServerPlayer) {
         val sound: SoundEvent = (data.get(GunProp.SOUND_INFO) as SoundInfo).reloadPrepare
         if (sound != null) {
            SoundTool.playLocalSound(shooter as ServerPlayer, sound, 10.0F, 1.0F)
         }
      }
   }

   public fun playGunEmptyPrepareSounds(shooter: Entity?, data: GunData) {
      if (shooter is ServerPlayer) {
         val sound: SoundEvent = (data.get(GunProp.SOUND_INFO) as SoundInfo).reloadPrepareEmpty
         if (sound != null) {
            SoundTool.playLocalSound(shooter as ServerPlayer, sound, 10.0F, 1.0F)
         }

         val shooterHeight: Double = (shooter as ServerPlayer)
            .getEyePosition()
            .distanceTo(
               Vec3.atLowerCornerOf(
                  (shooter as ServerPlayer)
                     .level()
                     .clip(
                        ClipContext(
                           (shooter as ServerPlayer).getEyePosition(),
                           (shooter as ServerPlayer).getEyePosition().add(Vec3(0.0, -1.0, 0.0).scale(10.0)),
                           Block.OUTLINE,
                           Fluid.NONE,
                           shooter
                        )
                     )
                     .getBlockPos() as Vec3i
               )
            )
            Mod.Companion.queueServerWork((int)(data.get(GunProp.PREPARE_EMPTY_TIME).doubleValue() / 2.0 + (double)3 + 1.5 * shooterHeight), { 
            if (GunData.selectedAmmoConsumer$default(`$data`, null, 1, null).type === AmmoConsumer.AmmoConsumeType.PLAYER_AMMO) {
               val ammoType: Ammo = GunData.selectedAmmoConsumer$default(`$data`, null, 1, null).playerAmmoType
               when (if (ammoType == null) -1 else GunEventHandler.WhenMappings.$EnumSwitchMapping$0[ammoType.ordinal()]) {
                  1 -> {
                     val var6: ServerPlayer = `$shooter` as ServerPlayer
                     val var9: Any = ModSounds.SHELL_CASING_SHOTGUN.get()
                     SoundTool.playLocalSound(var6, var9 as SoundEvent, (float)Math.max(0.75 - 0.12 * `$shooterHeight`, 0.0), 1.0F)
                  }
                  2, 3 -> {
                     val var5: ServerPlayer = `$shooter` as ServerPlayer
                     val var8: Any = ModSounds.SHELL_CASING_50CAL.get()
                     SoundTool.playLocalSound(var5, var8 as SoundEvent, (float)Math.max((double)1 - 0.15 * `$shooterHeight`, 0.0), 1.0F)
                  }
                  else -> {
                     val var10000: ServerPlayer = `$shooter` as ServerPlayer
                     val var10001: Any = ModSounds.SHELL_CASING_NORMAL.get()
                     SoundTool.playLocalSound(var10000, var10001 as SoundEvent, (float)Math.max(1.5 - 0.2 * `$shooterHeight`, 0.0), 1.0F)
                  }
               }
            } else {
               val var7: ServerPlayer = `$shooter` as ServerPlayer
               val var10: Any = ModSounds.SHELL_CASING_NORMAL.get()
               SoundTool.playLocalSound(var7, var10 as SoundEvent, (float)Math.max(1.5 - 0.2 * `$shooterHeight`, 0.0), 1.0F)
            }
         })
      }
   }

   public fun playGunPrepareLoadReloadSounds(shooter: Entity?, data: GunData) {
      if (shooter is ServerPlayer) {
         val sound: SoundEvent = (data.get(GunProp.SOUND_INFO) as SoundInfo).reloadPrepareLoad
         if (sound != null) {
            SoundTool.playLocalSound(shooter as ServerPlayer, sound, 10.0F, 1.0F)
         }

         val shooterHeight: Double = (shooter as ServerPlayer)
            .getEyePosition()
            .distanceTo(
               Vec3.atLowerCornerOf(
                  (shooter as ServerPlayer)
                     .level()
                     .clip(
                        ClipContext(
                           (shooter as ServerPlayer).getEyePosition(),
                           (shooter as ServerPlayer).getEyePosition().add(Vec3(0.0, -1.0, 0.0).scale(10.0)),
                           Block.OUTLINE,
                           Fluid.NONE,
                           shooter
                        )
                     )
                     .getBlockPos() as Vec3i
               )
            )
            Mod.Companion.queueServerWork((int)((double)8 + 1.5 * shooterHeight), { 
            if (GunData.selectedAmmoConsumer$default(`$data`, null, 1, null).type === AmmoConsumer.AmmoConsumeType.PLAYER_AMMO) {
               val ammoType: Ammo = GunData.selectedAmmoConsumer$default(`$data`, null, 1, null).playerAmmoType
               when (if (ammoType == null) -1 else GunEventHandler.WhenMappings.$EnumSwitchMapping$0[ammoType.ordinal()]) {
                  1 -> {
                     val var6: ServerPlayer = `$shooter` as ServerPlayer
                     val var9: Any = ModSounds.SHELL_CASING_SHOTGUN.get()
                     SoundTool.playLocalSound(var6, var9 as SoundEvent, (float)Math.max(0.75 - 0.12 * `$shooterHeight`, 0.0), 1.0F)
                  }
                  2, 3 -> {
                     val var5: ServerPlayer = `$shooter` as ServerPlayer
                     val var8: Any = ModSounds.SHELL_CASING_50CAL.get()
                     SoundTool.playLocalSound(var5, var8 as SoundEvent, (float)Math.max((double)1 - 0.15 * `$shooterHeight`, 0.0), 1.0F)
                  }
                  else -> {
                     val var10000: ServerPlayer = `$shooter` as ServerPlayer
                     val var10001: Any = ModSounds.SHELL_CASING_NORMAL.get()
                     SoundTool.playLocalSound(var10000, var10001 as SoundEvent, (float)Math.max(1.5 - 0.2 * `$shooterHeight`, 0.0), 1.0F)
                  }
               }
            } else {
               val var7: ServerPlayer = `$shooter` as ServerPlayer
               val var10: Any = ModSounds.SHELL_CASING_NORMAL.get()
               SoundTool.playLocalSound(var7, var10 as SoundEvent, (float)Math.max(1.5 - 0.2 * `$shooterHeight`, 0.0), 1.0F)
            }
         })
      }
   }

   public fun playGunLoopReloadSounds(shooter: Entity?, data: GunData) {
      if (shooter is ServerPlayer) {
         val sound: SoundEvent = (data.get(GunProp.SOUND_INFO) as SoundInfo).reloadLoop
         if (sound != null) {
            SoundTool.playLocalSound(shooter as ServerPlayer, sound, 10.0F, 1.0F)
         }
      }
   }

   public fun playGunEndReloadSounds(shooter: Entity?, data: GunData) {
      if (shooter is ServerPlayer) {
         val sound: SoundEvent = (data.get(GunProp.SOUND_INFO) as SoundInfo).reloadEnd
         if (sound != null) {
            SoundTool.playLocalSound(shooter as ServerPlayer, sound, 10.0F, 1.0F)
         }

         val shooterHeight: Double = (shooter as ServerPlayer)
            .getEyePosition()
            .distanceTo(
               Vec3.atLowerCornerOf(
                  (shooter as ServerPlayer)
                     .level()
                     .clip(
                        ClipContext(
                           (shooter as ServerPlayer).getEyePosition(),
                           (shooter as ServerPlayer).getEyePosition().add(Vec3(0.0, -1.0, 0.0).scale(10.0)),
                           Block.OUTLINE,
                           Fluid.NONE,
                           shooter
                        )
                     )
                     .getBlockPos() as Vec3i
               )
            )
            if (data.stack.is(ModItems.MARLIN.get() as Item)) {
            Mod.Companion.queueServerWork((int)((double)5 + 1.5 * shooterHeight), { 
               val var10000: ServerPlayer = `$shooter` as ServerPlayer
               val var10001: Any = ModSounds.SHELL_CASING_NORMAL.get()
               SoundTool.playLocalSound(var10000, var10001 as SoundEvent, (float)Math.max(1.5 - 0.2 * `$shooterHeight`, 0.0), 1.0F)
            })
         }
      }
   }

   private fun handleSentinelCharge(entity: Entity, data: GunData) {
      if (data.charge.starter.start()) {
         data.charge.timer.set(127)
         if (entity is ServerPlayer) {
            val var10000: ServerPlayer = entity as ServerPlayer
            val var10001: Any = ModSounds.SENTINEL_CHARGE.get()
            SoundTool.playLocalSound(var10000, var10001 as SoundEvent, 2.0F, 1.0F)
         }
      }

      data.charge.timer.reduce()
      if (data.charge.timer.get() == 17) {
         val var14: IItemHandler = entity.getCapability(ItemHandler.ENTITY) as IItemHandler
         if (var14 != null) {
            val itemHandler: IItemHandler = var14
            var i: Int = 0

            for (var5 in var14.getSlots()..i) {
               val cell: ItemStack = itemHandler.getStackInSlot(i)
               if (cell.is(ModItems.CELL.get() as Item)) {
                  val var15: IEnergyStorage = data.stack().getCapability(EnergyStorage.ITEM) as IEnergyStorage
                  if (var15 != null) {
                     val stackMaxEnergy: Int = var15.getMaxEnergyStored()
                     val stackEnergy: Int = var15.getEnergyStored()
                     val var16: IEnergyStorage = cell.getCapability(EnergyStorage.ITEM) as IEnergyStorage
                     if (var16 != null) {
                        val cellEnergy: Int = var16.getEnergyStored()
                        val stackEnergyNeed: Int = Math.min(cellEnergy, stackMaxEnergy - stackEnergy)
                        if (cellEnergy > 0) {
                           var16.extractEnergy(var15.receiveEnergy(stackEnergyNeed, false), false)
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @JvmOverloads
   fun handleCooldown(shooter: Entity?, data: GunData) {
      handleCooldown$default(this, shooter, data, null, 4, null)
   }
}
