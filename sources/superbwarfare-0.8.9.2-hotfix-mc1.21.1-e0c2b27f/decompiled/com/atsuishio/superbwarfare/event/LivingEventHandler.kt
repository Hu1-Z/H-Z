package com.atsuishio.superbwarfare.event

import com.atsuishio.superbwarfare.api.event.PreKillEvent
import com.atsuishio.superbwarfare.api.event.PreKillEvent.Indicator
import com.atsuishio.superbwarfare.api.event.PreKillEvent.SendKillMessage
import com.atsuishio.superbwarfare.capability.player.PlayerVariable
import com.atsuishio.superbwarfare.config.common.GameplayConfig
import com.atsuishio.superbwarfare.config.server.MiscConfig
import com.atsuishio.superbwarfare.config.server.VehicleConfig
import com.atsuishio.superbwarfare.data.gun.Ammo
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.SoundInfo
import com.atsuishio.superbwarfare.data.gun.value.ReloadState
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo
import com.atsuishio.superbwarfare.entity.living.TargetEntity
import com.atsuishio.superbwarfare.entity.mixin.ICustomKnockback
import com.atsuishio.superbwarfare.entity.vehicle.base.AutoAimableEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModAttachments
import com.atsuishio.superbwarfare.init.ModAttributes
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModPerks
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage
import com.atsuishio.superbwarfare.network.message.receive.DrawClientMessage
import com.atsuishio.superbwarfare.network.message.receive.LivingGunKillMessage
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.PerkInstance
import com.atsuishio.superbwarfare.tools.CustomExplosion
import com.atsuishio.superbwarfare.tools.DamageTypeTool
import com.atsuishio.superbwarfare.tools.FormatTool
import com.atsuishio.superbwarfare.tools.GunsTool
import com.atsuishio.superbwarfare.tools.InventoryTool
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.NBTTool
import com.atsuishio.superbwarfare.tools.SoundTool
import java.util.ArrayList
import java.util.UUID
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.Holder
import net.minecraft.core.NonNullList
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.OwnableEntity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Explosion
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.common.util.TriState
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent
import net.neoforged.neoforge.event.entity.living.LivingFallEvent
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent
import net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable
import net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable.Result
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent.Pre
import net.neoforged.neoforge.event.level.ExplosionKnockbackEvent
import net.neoforged.neoforge.event.level.ExplosionEvent.Detonate

@EventBusSubscriber
@SourceDebugExtension(["SMAP\nLivingEventHandler.kt\nKotlin\n*S Kotlin\n*F\n+ 1 LivingEventHandler.kt\ncom/atsuishio/superbwarfare/event/LivingEventHandler\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,784:1\n1869#2,2:785\n1869#2,2:787\n1869#2,2:789\n1869#2,2:791\n1869#2,2:794\n1#3:793\n*S KotlinDebug\n*F\n+ 1 LivingEventHandler.kt\ncom/atsuishio/superbwarfare/event/LivingEventHandler\n*L\n426#1:785,2\n465#1:787,2\n561#1:789,2\n603#1:791,2\n680#1:794,2\n*E\n"])
public object LivingEventHandler {
   @SubscribeEvent
   public fun onLivingChangeTargetEvent(event: LivingChangeTargetEvent) {
      val entity: LivingEntity = event.getEntity()
      val vehicle: Entity = entity.getVehicle()
      if (entity is Mob && vehicle is VehicleEntity) {
         if (entity === (vehicle as VehicleEntity).getNthEntity((vehicle as VehicleEntity).turretControllerIndex)) {
            if (event.getNewAboutToBeSetTarget() != null) {
               val var10000: VehicleEntity = vehicle as VehicleEntity
               val var10001: LivingEntity = event.getNewAboutToBeSetTarget()
               val var5: java.lang.String = var10001.getStringUUID()
               var10000.aiTurretTargetUUID = var5
            } else {
               (vehicle as VehicleEntity).aiTurretTargetUUID = "undefined"
            }
         }

         if (entity === (vehicle as VehicleEntity).getNthEntity((vehicle as VehicleEntity).passengerWeaponStationControllerIndex)) {
            if (event.getNewAboutToBeSetTarget() != null) {
               val var4: VehicleEntity = vehicle as VehicleEntity
               val var6: LivingEntity = event.getNewAboutToBeSetTarget()
               val var7: java.lang.String = var6.getStringUUID()
               var4.aiPassengerWeaponTargetUUID = var7
            } else {
               (vehicle as VehicleEntity).aiPassengerWeaponTargetUUID = "undefined"
            }
         }
      }
   }

   @SubscribeEvent
   public fun onEntityAttacked(event: LivingIncomingDamageEvent) {
      val source: DamageSource = event.getSource()
      val var10000: LivingEntity = event.getEntity()
      if (var10000 != null) {
         val vehicle: Entity = var10000.getVehicle()
         if (!source.is(ModDamageTypes.VEHICLE_EXPLOSION)
            && !source.is(ModDamageTypes.AIR_CRASH)
            && vehicle is VehicleEntity
            && (vehicle as VehicleEntity).isEnclosed(event.getEntity() as Entity)) {
            if (!source.is(ModTags.DamageTypes.VEHICLE_NOT_ABSORB)) {
               val var5: VehicleEntity = vehicle as VehicleEntity
               var5.hurt(source, event.getAmount())
            }

            event.setCanceled(true)
         }
      }
   }

   @SubscribeEvent
   public fun onEntityHurt(event: LivingIncomingDamageEvent?) {
      if (event != null) {
         this.handleVehicleHurt(event)
         this.handleGunPerksWhenHurt(event)
         this.renderDamageIndicator(event)
         this.reduceDamage(event)
         this.giveExpToWeapon(event)
         this.handleGunLevels(event)
      }
   }

   @SubscribeEvent
   public fun onEntityDeath(event: LivingDeathEvent) {
      if (event.getEntity() != null) {
         this.killIndication(event)
         this.handleGunPerksWhenDeath(event)
         this.handlePlayerKillEntity(event)
         this.giveKillExpToWeapon(event)
      }
   }

   public fun handleVehicleHurt(event: LivingIncomingDamageEvent) {
      val entity: LivingEntity = event.getEntity()
      val vehicle: Entity = entity.getVehicle()
      if (vehicle is VehicleEntity) {
         val source: DamageSource = event.getSource()
         if (source.is(ModTags.DamageTypes.VEHICLE_IGNORE)) {
            return
         }

         if ((vehicle as VehicleEntity).isEnclosed(entity as Entity)) {
            if (!source.is(ModDamageTypes.VEHICLE_EXPLOSION) && !source.is(ModDamageTypes.AIR_CRASH)) {
               event.setCanceled(true)
            }
         } else {
            val var10000: SeatInfo = (vehicle as VehicleEntity).getSeat(entity as Entity)
            val rate: Float = if (var10000 != null) var10000.damageAbsorbRate else 0.0F
            if (!source.is(ModTags.DamageTypes.VEHICLE_NOT_ABSORB)) {
               val var6: VehicleEntity = vehicle as VehicleEntity
               var6.hurt(source, RangesKt.coerceIn(rate, 0.0F, 1.0F) * event.getAmount())
            }

            event.setAmount(event.getAmount() * RangesKt.coerceIn((float)1 - rate, 0.0F, 1.0F))
         }
      }
   }

   private fun reduceDamage(event: LivingIncomingDamageEvent) {
      val source: DamageSource = event.getSource()
      val entity: LivingEntity = event.getEntity()
      val var10000: Entity = source.getEntity()
      if (var10000 != null) {
         if (!var10000.level().isClientSide) {
            val amount: Double = event.getAmount()
            var damage: Double = amount
            val stack: ItemStack = if (var10000 is LivingEntity) (var10000 as LivingEntity).getMainHandItem() else ItemStack.EMPTY
            if (DamageTypeTool.isGunDamage(source) && stack.getItem() is GunItem) {
               val var17: GunData.Companion = GunData.Companion
               val armor: GunData = GunData.Companion.from$default(var17, stack, null, 2, null)
               damage = this.reduceDamageByDistance(
                  amount, entity.position().distanceTo(var10000.position()), armor.damageReduceRate, armor.damageReduceMinDistance
               )
            }

            val var14: ItemStack = entity.getItemBySlot(EquipmentSlot.CHEST)
            val var15: CompoundTag = NBTTool.getTag(var14)
            if (!(var14 == ItemStack.EMPTY) && var15.contains("ArmorPlate")) {
               val armorValue: Double = var15.getDouble("ArmorPlate")
               var15.putDouble("ArmorPlate", Math.max(armorValue - damage, 0.0))
               NBTTool.saveTag(var14, var15)
               damage = Math.max(damage - armorValue, 0.0)
            }

            if (source.is(ModTags.DamageTypes.PROJECTILE) || source.is(DamageTypes.MOB_PROJECTILE)) {
               damage *= 1 - 0.8 * Mth.clamp(entity.getAttributeValue(ModAttributes.BULLET_RESISTANCE as Holder), 0.0, 1.0)
            }

            if (source.is(ModTags.DamageTypes.PROJECTILE_ABSOLUTE)) {
               damage *= 1 - 0.2 * Mth.clamp(entity.getAttributeValue(ModAttributes.BULLET_RESISTANCE as Holder), 0.0, 1.0)
            }

            if (source.is(ModDamageTypes.PROJECTILE_EXPLOSION)
               || source.is(ModDamageTypes.MINE)
               || source.is(ModDamageTypes.PROJECTILE_HIT)
               || source.is(ModDamageTypes.CUSTOM_EXPLOSION)
               || source.is(DamageTypes.EXPLOSION)
               || source.is(DamageTypes.PLAYER_EXPLOSION)) {
               damage *= 1 - 0.3 * Mth.clamp(entity.getAttributeValue(ModAttributes.BULLET_RESISTANCE as Holder), 0.0, 1.0)
            }

            event.setAmount((float)damage)
            if (entity is TargetEntity && var10000 is Player) {
               if (event.getSource().is(ModDamageTypes.BEAST)) {
                  damage = java.lang.Double.POSITIVE_INFINITY
               }

               (var10000 as Player)
                  .displayClientMessage(
                     Component.translatable(
                        "tips.superbwarfare.target.damage",
                        arrayOf(
                           FormatTool.format2D$default(damage, null, 2, null),
                           FormatTool.format1D((entity as TargetEntity).position().distanceTo(var10000.position()), "m")
                        )
                     ) as Component,
                     false
                  )
               }
         }
      }
   }

   private fun reduceDamageByDistance(amount: Double, distance: Double, rate: Double, minDistance: Double): Double {
      return amount / (1 + rate * Math.max(0.0, distance - minDistance))
   }

   private fun giveExpToWeapon(event: LivingIncomingDamageEvent) {
      val var10000: DamageSource = event.getSource()
      if (var10000 != null) {
         val entity: Entity = var10000.getEntity()
         val var9: LivingEntity = entity as? LivingEntity
         if ((entity as? LivingEntity) != null) {
            val stack: ItemStack = var9.getMainHandItem()
            if (stack.getItem() is GunItem) {
               val var8: LivingEntity = event.getEntity()
               if (!var8.getType().is(ModTags.EntityTypes.NO_EXPERIENCE)) {
                  val var10: GunData.Companion = GunData.Companion
                  val data: GunData = GunData.Companion.from$default(var10, stack, null, 2, null)
                  val amount: Float = RangesKt.coerceAtMost(0.5F * event.getAmount(), var8.getMaxHealth())
                  if (var10000.is(ModDamageTypes.PROJECTILE_EXPLOSION)
                     && (
                        data.get(GunProp.EXPLOSION_DAMAGE).doubleValue() > 0.0
                           || GunData.Companion.from$default(GunData.Companion, stack, null, 2, null).perk.getLevel(ModPerks.INSTANCE.HE_BULLET) > 0
                     )) {
                     data.exp.set(data.exp.get() + (double)amount)
                  }

                  if (DamageTypeTool.isGunDamage(var10000) || var10000.is(DamageTypes.PLAYER_ATTACK)) {
                     data.exp.set(data.exp.get() + (double)amount)
                     data.save()
                  }
               }
            }
         }
      }
   }

   private fun giveKillExpToWeapon(event: LivingDeathEvent) {
      val var10000: DamageSource = event.getSource()
      if (var10000 != null) {
         val data: Entity = var10000.getEntity()
         val var15: LivingEntity = data as? LivingEntity
         if ((data as? LivingEntity) != null) {
            val stack: ItemStack = var15.getMainHandItem()
            if (stack.getItem() is GunItem) {
               if (!event.getEntity().getType().is(ModTags.EntityTypes.NO_EXPERIENCE)) {
                  val var16: GunData.Companion = GunData.Companion
                  val var13: GunData = GunData.Companion.from$default(var16, stack, null, 2, null)
                  val amount: Double = 20 + 2 * event.getEntity().getMaxHealth()
                  if (var10000.is(ModDamageTypes.PROJECTILE_EXPLOSION)
                     && (
                        var13.get(GunProp.EXPLOSION_DAMAGE).doubleValue() > 0.0
                           || GunData.Companion.from$default(GunData.Companion, stack, null, 2, null).perk.getLevel(ModPerks.INSTANCE.HE_BULLET) > 0
                     )) {
                     var13.exp.add(amount)
                  }

                  if (DamageTypeTool.isGunDamage(var10000) || var10000.is(DamageTypes.PLAYER_ATTACK)) {
                     var13.exp.add(amount)
                  }

                  var level: Int = var13.level.get()
                  var exp: Double = var13.exp.get()
                  var upgradeExpNeeded: Double = 20 * Math.pow((double)level, 2.0) + 160 * level + 20

                  while (exp >= upgradeExpNeeded) {
                     exp -= upgradeExpNeeded
                     level = var13.level.get() + 1
                     upgradeExpNeeded = 20 * Math.pow((double)level, 2.0) + 160 * level + 20
                     var13.exp.set(exp)
                     var13.level.set(level)
                  }

                  var13.save()
               }
            }
         }
      }
   }

   private fun handleGunLevels(event: LivingIncomingDamageEvent) {
      val var10000: DamageSource = event.getSource()
      if (var10000 != null) {
         val data: Entity = var10000.getEntity()
         val var13: LivingEntity = data as? LivingEntity
         if ((data as? LivingEntity) != null) {
            val stack: ItemStack = var13.getMainHandItem()
            if (stack.getItem() is GunItem) {
               if (!event.getEntity().getType().is(ModTags.EntityTypes.NO_EXPERIENCE)) {
                  val var14: GunData.Companion = GunData.Companion
                  val var11: GunData = GunData.Companion.from$default(var14, stack, null, 2, null)
                  var level: Int = var11.level.get()
                  var exp: Double = var11.exp.get()
                  var upgradeExpNeeded: Double = 20 * Math.pow((double)level, 2.0) + 160 * level + 20

                  while (exp >= upgradeExpNeeded) {
                     exp -= upgradeExpNeeded
                     level = var11.level.get() + 1
                     upgradeExpNeeded = 20 * Math.pow((double)level, 2.0) + 160 * level + 20
                     var11.exp.set(exp)
                     var11.level.set(level)
                  }

                  var11.save()
               }
            }
         }
      }
   }

   private fun killIndication(event: LivingDeathEvent) {
      if (MiscConfig.SEND_KILL_FEEDBACK.get() as java.lang.Boolean) {
         val source: DamageSource = event.getSource()
         val var10000: Entity = source.getEntity()
         if (var10000 != null) {
            if (!GameplayConfig.GLOBAL_INDICATION.get() as java.lang.Boolean) {
               if (!DamageTypeTool.isModDamage(source)) {
                  return
               }
            }

            if (!var10000.level().isClientSide() && var10000 is ServerPlayer) {
               val var10002: LivingEntity = var10000 as LivingEntity
               val var10004: LivingEntity = event.getEntity()
               if (MinecraftUtil.postEvent(PreKillEvent.Indicator(var10002, source, var10004)).isCanceled()) {
                  return
               }

               val var4: ServerPlayer = var10000 as ServerPlayer
               val var10001: Any = ModSounds.TARGET_DOWN.get()
               SoundTool.playLocalSound(var4, var10001 as SoundEvent, 3.0F, 1.0F)
               MinecraftUtil.sendPacketTo(var10000 as Player, ClientIndicatorMessage(2, 8))
            }
         }
      }
   }

   private fun renderDamageIndicator(event: LivingIncomingDamageEvent?) {
      if (event != null) {
         val damagesource: DamageSource = event.getSource()
         val var10000: Entity = damagesource.getEntity()
         if (var10000 != null) {
            if (var10000 is ServerPlayer
               && (
                  damagesource.is(DamageTypes.EXPLOSION)
                     || damagesource.is(DamageTypes.PLAYER_EXPLOSION)
                     || damagesource.is(ModDamageTypes.MINE)
                     || damagesource.is(ModDamageTypes.PROJECTILE_EXPLOSION)
               )) {
               val var4: ServerPlayer = var10000 as ServerPlayer
               val var10001: Any = ModSounds.INDICATION.get()
               SoundTool.playLocalSound(var4, var10001 as SoundEvent, 1.0F, 1.0F)
               MinecraftUtil.sendPacketTo(var10000 as Player, ClientIndicatorMessage(0, 5))
            }
         }
      }
   }

   @SubscribeEvent
   public fun handleChangeSlot(event: LivingEquipmentChangeEvent) {
      val entity: LivingEntity = event.getEntity()
      if (entity is Player && event.getSlot() === EquipmentSlot.MAINHAND) {
         if ((entity as Player).level().isClientSide) {
            return
         }

         val oldStack: ItemStack = event.getFrom()
         val newStack: ItemStack = event.getTo()
         if (entity is ServerPlayer) {
            if (newStack.getItem() is GunItem) {
               this.checkCopyGuns(newStack, entity as Player)
            }

            label109@
            if (newStack.getItem() === oldStack.getItem()) {
               if (newStack.getItem() is GunItem) {
                  val var10000: GunData.Companion = GunData.Companion
                  if (!GunData.Companion.from$default(var10000, newStack, null, 2, null).initialized()) {
                     break@label109
                  }
               }

               if (oldStack.getItem() is GunItem) {
                  val var17: GunData.Companion = GunData.Companion
                  if (!GunData.Companion.from$default(var17, oldStack, null, 2, null).initialized()) {
                     break@label109
                  }
               }

               if (newStack.getItem() !is GunItem || oldStack.getItem() !is GunItem) {
                  return
               }

               val var18: GunsTool = GunsTool.INSTANCE
               val var19: UUID = var18.getGunUUID(NBTTool.getTag(newStack))
               val var10001: GunsTool = GunsTool.INSTANCE
               if (var19 == var10001.getGunUUID(NBTTool.getTag(oldStack))) {
                  return
               }
            }

            MinecraftUtil.sendPacketTo(entity as Player, DrawClientMessage.INSTANCE)
            val oldGun: Item = oldStack.getItem()
            if (oldGun is GunItem) {
               val var20: GunData.Companion = GunData.Companion
               val newData: GunData = GunData.Companion.from$default(var20, oldStack, null, 2, null)
               stopGunReloadSound(entity as ServerPlayer, newData)
               if (newData.get(GunProp.BOLT_ACTION_TIME).intValue() > 0) {
                  newData.bolt.actionTimer.reset()
               }

               newData.reload.setTime(0)
               newData.reload.setState(ReloadState.NOT_RELOADING)
               if (newData.get(GunProp.ITERATIVE_TIME).intValue() != 0) {
                  newData.stopped.set(false)
                  newData.forceStop.set(false)
                  newData.reload.setStage(0)
                  newData.reload.prepareTimer.reset()
                  newData.reload.prepareLoadTimer.reset()
                  newData.reload.iterativeLoadTimer.reset()
                  newData.reload.finishTimer.reset()
               }

               if (oldStack.is(ModItems.SENTINEL.get() as Item)) {
                  newData.charge.timer.reset()
               }

               (oldGun as GunItem).onChangeSlot(newData, entity as Entity)
               newData.save()
            }

            if (newStack.getItem() is GunItem) {
               val var21: GunData.Companion = GunData.Companion
               val var16: GunData = GunData.Companion.from$default(var21, newStack, null, 2, null)
               if (var16.get(GunProp.BOLT_ACTION_TIME).intValue() > 0) {
                  var16.bolt.actionTimer.reset()
               }

               var16.reload.setState(ReloadState.NOT_RELOADING)
               var16.reload.reloadTimer.reset()
               if (var16.get(GunProp.ITERATIVE_TIME).intValue() != 0) {
                  var16.forceStop.set(false)
                  var16.stopped.set(false)
                  var16.reload.setStage(0)
                  var16.reload.prepareTimer.reset()
                  var16.reload.prepareLoadTimer.reset()
                  var16.reload.iterativeLoadTimer.reset()
                  var16.reload.finishTimer.reset()
               }

               if (newStack.is(ModItems.SENTINEL.get() as Item)) {
                  var16.charge.timer.reset()
               }

               for (type in Perk.Type.getEntries()) {
                  for (`element$iv` in var16.perk.getInstances(type)) {
                     (`element$iv` as PerkInstance).perk.onChangeSlot(var16, `element$iv` as PerkInstance, entity as Entity)
                  }
               }

               var16.save()
            }
         }
      }
   }

   private fun checkCopyGuns(stack: ItemStack, player: Player) {
      val data: GunData = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null)
      if (data.initialized()) {
         val uuid: UUID = data.gunDataTag.getUUID("UUID")
         val var10000: java.util.Iterator = player.getInventory().items.iterator()
         val var5: java.util.Iterator = var10000

         while (var5.hasNext()) {
            val item: ItemStack = var5.next() as ItemStack
            if (!(item == stack) && item.getItem() is GunItem) {
               val var9: GunData.Companion = GunData.Companion
               val dataTag: CompoundTag = GunData.Companion.from$default(var9, item, null, 2, null).gunDataTag
               if (dataTag.hasUUID("UUID") && dataTag.getUUID("UUID") == uuid) {
                  data.gunDataTag.putUUID("UUID", UUID.randomUUID())
                  return
               }
            }
         }
      }
   }

   @JvmStatic
   public fun stopGunReloadSound(player: ServerPlayer, data: GunData) {
      for (`element$iv` in (data.get(GunProp.SOUND_INFO) as SoundInfo).cancellableSounds.list) {
         val location: ResourceLocation = ResourceLocation.tryParse(`element$iv` as java.lang.String)
         if (location != null) {
            player.connection.send(ClientboundStopSoundPacket(location, SoundSource.PLAYERS) as Packet)
         }
      }
   }

   private fun handlePlayerKillEntity(event: LivingDeathEvent) {
      val entity: LivingEntity = event.getEntity()
      val source: DamageSource = event.getSource()
      val damageTypeResourceKey: ResourceKey = if (source.typeHolder().unwrapKey().isPresent())
         source.typeHolder().unwrapKey().get() as ResourceKey
         else
         DamageTypes.GENERIC
         var attacker: LivingEntity = null
      val sourceEntity: Entity = source.getEntity()
      val directEntity: Entity = source.getDirectEntity()
      if (sourceEntity is LivingEntity) {
         attacker = sourceEntity as LivingEntity
      }

      if (directEntity is Projectile && (directEntity as Projectile).getOwner() is LivingEntity) {
         val var10000: Entity = (directEntity as Projectile).getOwner()
         val owner: LivingEntity = var10000 as LivingEntity
         if (var10000 as LivingEntity is ServerPlayer) {
            attacker = owner
         } else if (owner is OwnableEntity && (owner as OwnableEntity).getOwner() is ServerPlayer) {
            attacker = owner
         }
      }

      if (attacker != null) {
         if (!MinecraftUtil.postEvent(PreKillEvent.SendKillMessage(attacker, source, entity)).isCanceled()) {
            if (MiscConfig.SEND_KILL_FEEDBACK.get() as java.lang.Boolean) {
               if (DamageTypeTool.isHeadshotDamage(source)) {
                  val var10002: Int = attacker.getId()
                  val var10003: Int = entity.getId()
                  MinecraftUtil.sendPacketToAll(LivingGunKillMessage(var10002, var10003, true, damageTypeResourceKey))
               } else {
                  val var9: Int = attacker.getId()
                  val var10: Int = entity.getId()
                  MinecraftUtil.sendPacketToAll(LivingGunKillMessage(var9, var10, false, damageTypeResourceKey))
               }
            }
         }
      }
   }

   private fun handleGunPerksWhenHurt(event: LivingIncomingDamageEvent) {
      val source: DamageSource = event.getSource()
      if (DamageTypeTool.isGunDamage(source) || source.is(DamageTypes.PLAYER_ATTACK)) {
         var attacker: LivingEntity = null
         val sourceEntity: Entity = source.getEntity()
         val directEntity: Entity = source.getDirectEntity()
         if (sourceEntity is LivingEntity) {
            attacker = sourceEntity as LivingEntity
         }

         if (directEntity is Projectile && (directEntity as Projectile).getOwner() is LivingEntity) {
            val var10000: Entity = (directEntity as Projectile).getOwner()
            val stack: LivingEntity = var10000 as LivingEntity
            if (var10000 as LivingEntity is ServerPlayer) {
               attacker = stack
            } else if (stack is OwnableEntity && (stack as OwnableEntity).getOwner() is ServerPlayer) {
               attacker = stack
            }
         }

         if (attacker != null) {
            val var18: ItemStack = attacker.getMainHandItem()
            if (var18.getItem() is GunItem) {
               var damage: Float = 0.0F
               damage = event.getAmount()
               val var20: GunData.Companion = GunData.Companion
               val data: GunData = GunData.Companion.from$default(var20, var18, null, 2, null)

               for (type in Perk.Type.getEntries()) {
                  for (`element$iv` in data.perk.getInstances(type)) {
                     val it: PerkInstance = `element$iv` as PerkInstance
                     if (DamageTypeTool.isGunDamage(source)) {
                        val var21: Perk = it.perk
                        var var10004: LivingEntity = event.getEntity()
                        damage = var21.getModifiedDamage(damage, data, it, var10004 as Entity, source)
                        val var22: Perk = it.perk
                        var10004 = event.getEntity()
                        var22.onHurtEntity(damage, data, it, var10004 as Entity, source)
                     } else if (source.is(DamageTypes.PLAYER_ATTACK)) {
                        val var23: Perk = it.perk
                        val var10003: LivingEntity = event.getEntity()
                        var23.onMeleeAttack(data, it, var10003 as Entity, source)
                     }
                  }
               }

               event.setAmount(damage)
            }
         }
      }
   }

   private fun handleGunPerksWhenDeath(event: LivingDeathEvent) {
      val source: DamageSource = event.getSource()
      if (DamageTypeTool.isGunDamage(source)) {
         var attacker: LivingEntity = null
         val sourceEntity: Entity = source.getEntity()
         val directEntity: Entity = source.getDirectEntity()
         if (sourceEntity is LivingEntity) {
            attacker = sourceEntity as LivingEntity
         }

         if (directEntity is Projectile && (directEntity as Projectile).getOwner() is LivingEntity) {
            val var10000: Entity = (directEntity as Projectile).getOwner()
            val stack: LivingEntity = var10000 as LivingEntity
            if (var10000 as LivingEntity is ServerPlayer) {
               attacker = stack
            } else if (stack is OwnableEntity && (stack as OwnableEntity).getOwner() is ServerPlayer) {
               attacker = stack
            }
         }

         if (attacker != null) {
            val var17: ItemStack = attacker.getMainHandItem()
            if (var17.getItem() is GunItem) {
               val var18: GunData.Companion = GunData.Companion
               val data: GunData = GunData.Companion.from$default(var18, var17, null, 2, null)

               for (type in Perk.Type.getEntries()) {
                  for (`element$iv` in data.perk.getInstances(type)) {
                     val it: PerkInstance = `element$iv` as PerkInstance
                     val var19: Perk = (`element$iv` as PerkInstance).perk
                     val var10003: LivingEntity = event.getEntity()
                     var19.onKill(data, it, var10003 as Entity, source)
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public fun onPickup(event: Pre) {
      if (VehicleConfig.VEHICLE_ITEM_PICKUP.get() as java.lang.Boolean) {
         val entity: Player = event.getPlayer()
         val stack: Entity = entity.getVehicle()
         val var10000: VehicleEntity = stack as? VehicleEntity
         if ((stack as? VehicleEntity) != null) {
            val pickUp: ItemEntity = event.getItemEntity()
            if (!var10000.level().isClientSide) {
               val var9: ItemStack = pickUp.getItem().copy()
               val oldCount: Int = var9.getCount()
               val var10: NonNullList = var10000.inventory.getItems()
               val count: Int = InventoryTool.insertItem(var10, var9)
               pickUp.discard()
               if (oldCount > count && entity != null) {
                  val item: ItemStack = var9.copy()
                  item.setCount(oldCount - count)
                  if (!entity.addItem(item)) {
                     entity.drop(item, false)
                  }
               }
            }

            event.setCanPickup(TriState.FALSE)
         }
      }
   }

   @SubscribeEvent
   public fun onLivingDrops(event: LivingDropsEvent) {
      this.playerDropAmmoBox(event)
      this.vehicleCollectDrops(event)
   }

   private fun playerDropAmmoBox(event: LivingDropsEvent) {
      val drop: LivingEntity = event.getEntity()
      val var10000: Player = drop as? Player
      if ((drop as? Player) != null) {
         if (MiscConfig.DROP_AMMO_BOX.get() as java.lang.Boolean) {
            val cap: PlayerVariable = (var10000.getData(ModAttachments.PLAYER_VARIABLE) as PlayerVariable).watch()
            val stack: java.lang.Iterable = LivingEventHandler.EntriesMappings.entries$0 as java.lang.Iterable
            var var6: Int = 0

            for (var8 in stack) {
               var6 += (var8 as Ammo).get(cap)
            }

            if (var6 > 0) {
               val var14: ItemStack = ItemStack(ModItems.AMMO_BOX.get() as ItemLike)

               for (var17 in LivingEventHandler.EntriesMappings.entries$0) {
                  var17.set(var14, var17.get(cap))
                  var17.set(cap, 0)
               }

               ammoBoxData = var14
               var10000.setData(ModAttachments.PLAYER_VARIABLE, cap)
               cap.sync(var10000 as Entity)
               val var18: java.util.Collection = event.getDrops()
               var18.add(ItemEntity(var10000.level(), var10000.getX(), var10000.getY() + (double)1, var10000.getZ(), var14))
            }
         }
      }
   }

   private fun vehicleCollectDrops(event: LivingDropsEvent) {
      if (VehicleConfig.COLLECT_DROPS_BY_CRASHING.get() as java.lang.Boolean) {
         val var10000: DamageSource = event.getSource()
         if (var10000 != null) {
            if (var10000.is(ModDamageTypes.VEHICLE_STRIKE)) {
               val drops: Entity = var10000.getEntity()
               val var16: Player = drops as? Player
               if ((drops as? Player) != null) {
                  val player: Player = var16
                  val removed: Entity = var16.getVehicle()
                  val var17: VehicleEntity = removed as? VehicleEntity
                  if ((removed as? VehicleEntity) != null) {
                     val vehicle: VehicleEntity = var17
                     val var14: java.util.Collection = event.getDrops()
                     val var15: ArrayList = ArrayList()

                     for (`element$iv` in var14) {
                        val it: ItemEntity = `element$iv` as ItemEntity
                        val stack: ItemStack = (`element$iv` as ItemEntity).getItem()
                        val var18: NonNullList = vehicle.inventory.getItems()
                        InventoryTool.insertItem(var18, stack)
                        if (stack.getCount() <= 0) {
                           player.drop(stack, false)
                           var15.add(it)
                        }
                     }

                     CollectionsKt.removeAll(var14, CollectionsKt.toSet(var15))
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public fun onLivingExperienceDrop(event: LivingExperienceDropEvent) {
      val var10000: Player = event.getAttackingPlayer()
      if (var10000 != null) {
         if (var10000.getVehicle() is VehicleEntity) {
            var10000.giveExperiencePoints(event.getDroppedExperience())
            event.setCanceled(true)
         }
      }
   }

   @SubscribeEvent
   public fun onKnockback(event: LivingKnockBackEvent) {
      val var10000: ICustomKnockback.Companion = ICustomKnockback.Companion
      val var10001: LivingEntity = event.getEntity()
      val knockback: ICustomKnockback = var10000.getInstance(var10001)
      if (knockback.superbWarfare$getKnockbackStrength() >= 0.0) {
         event.setStrength((float)knockback.superbWarfare$getKnockbackStrength())
      }
   }

   @SubscribeEvent
   public fun onEntityFall(event: LivingFallEvent) {
      if (event.getEntity().getVehicle() is VehicleEntity) {
         event.setCanceled(true)
      }
   }

   @SubscribeEvent
   public fun onPreSendKillMessage(event: SendKillMessage) {
      if (event.getSource().getDirectEntity() is AutoAimableEntity && event.getTarget() !is Player) {
         event.setCanceled(true)
      }
   }

   @SubscribeEvent
   public fun onPreIndicator(event: Indicator) {
      if (event.getSource().getDirectEntity() is AutoAimableEntity && event.getTarget() !is Player) {
         event.setCanceled(true)
      }
   }

   @SubscribeEvent
   public fun onEffectApply(event: Applicable) {
      var entity: LivingEntity
      var vehicle: Entity
      var var6: MobEffectCategory
      run label28@{
         entity = event.getEntity()
         vehicle = entity.getVehicle()
         val var10000: MobEffectInstance = event.getEffectInstance()
         if (var10000 != null) {
            val var4: Holder = var10000.getEffect()
            if (var4 != null) {
               val var5: MobEffect = var4.value() as MobEffect
               if (var5 != null) {
                  var6 = var5.getCategory()
                  return@label28
               }
            }
         }

         var6 = null
      }

      if (var6 === MobEffectCategory.HARMFUL
         && vehicle is VehicleEntity
         && (vehicle as VehicleEntity).isEnclosed((vehicle as VehicleEntity).getSeatIndex(entity as Entity))) {
         event.setResult(Result.DO_NOT_APPLY)
      }
   }

   @SubscribeEvent
   public fun onExplosionDetonate(event: Detonate) {
      val entity: Explosion = event.getExplosion()
      val var10000: CustomExplosion = entity as? CustomExplosion
      if ((entity as? CustomExplosion) != null) {
         val explosion: CustomExplosion = var10000
         val iterator: java.util.Iterator = event.getAffectedEntities().iterator()

         while (iterator.hasNext()) {
            val explosionRadius: Any = iterator.next()
            val var24: VehicleEntity = explosionRadius as? VehicleEntity
            if ((explosionRadius as? VehicleEntity) != null) {
               iterator.remove()
               val explosionPos: Vec3 = position
               val var23: Float = explosion.radius * 2.0F
               if (!var24.ignoreExplosion(explosion)) {
                  val distanceRatio: Double = Math.sqrt(var24.distanceToSqr(explosionPos)) / var23
                  if (distanceRatio <= 1.0) {
                     val dx: Double = var24.getX() - explosionPos.x
                     val dy: Double = var24.getEyeY() - explosionPos.y
                     val dz: Double = var24.getZ() - explosionPos.z
                     if (Math.sqrt(dx * dx + dy * dy + dz * dz) != 0.0) {
                        val var26: Float
                        if (!var24.enableAABB()) {
                           val var25: CustomExplosion.Companion = CustomExplosion.Companion
                           val var10001: Level = var24.level()
                           var26 = var25.getSeenPercentOptimized(var10001, explosionPos, var24)
                        } else {
                           var26 = Explosion.getSeenPercent(explosionPos, var24)
                        }

                        var24.hurt(
                           explosion.damageSource,
                           (float)(
                              ((1.0 - distanceRatio) * (double)var26 * ((1.0 - distanceRatio) * (double)var26) + (1.0 - distanceRatio) * (double)var26)
                                 / 2.0
                                 * (double)explosion.damage
                           )
                        )
                     }
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public fun onExplosionKnockback(event: ExplosionKnockbackEvent) {
      if (event.getAffectedEntity() is VehicleEntity) {
         event.setKnockbackVelocity(Vec3.ZERO)
      }
   }
}
