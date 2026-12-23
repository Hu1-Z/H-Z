package com.atsuishio.superbwarfare.event

import com.atsuishio.superbwarfare.config.common.GameplayConfig
import com.atsuishio.superbwarfare.config.server.MiscConfig
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModParticleTypes
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.atsuishio.superbwarfare.tools.InventoryTool
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.NBTTool
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.tools.TraceTool
import net.minecraft.core.BlockPos
import net.minecraft.core.Position
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.nbt.CompoundTag
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.AnvilUpdateEvent
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Post

@EventBusSubscriber
public object PlayerEventHandler {
   @SubscribeEvent
   public fun onPlayerLoggedIn(event: PlayerLoggedInEvent) {
      val mainStack: ItemStack = event.getEntity().getMainHandItem()
      val tag: CompoundTag = NBTTool.getTag(mainStack)
      if (mainStack.is(ModItems.MONITOR.get() as Item) && tag.getBoolean("Using")) {
         tag.putBoolean("Using", false)
         NBTTool.saveTag(mainStack, tag)
      }
   }

   @SubscribeEvent
   public fun onPlayerRespawned(event: PlayerRespawnEvent) {
      val player: Player = event.getEntity()
      this.handleRespawnReload(player)
      this.handleRespawnAutoArmor(player)
   }

   @SubscribeEvent
   public fun onPlayerTick(event: Post) {
      val player: Player = event.getEntity()
      if (player.getMainHandItem().getItem() is GunItem) {
         this.handleSpecialWeaponAmmo(player)
      }
   }

   private fun handleSpecialWeaponAmmo(player: Player) {
      val stack: ItemStack = player.getMainHandItem()
      val var10000: GunData.Companion = GunData.Companion
      val data: GunData = GunData.Companion.from$default(var10000, stack, null, 2, null)
      if (MinecraftUtil.is(stack, ModItems.RPG, ModItems.BOCEK) && data.hasEnoughAmmoToShoot(player as Entity)) {
         data.isEmpty.set(false)
      }
   }

   private fun handleRespawnReload(player: Player) {
      if (GameplayConfig.RESPAWN_RELOAD.get() as java.lang.Boolean) {
         val var10000: java.util.Iterator = player.getInventory().items.iterator()
         val var2: java.util.Iterator = var10000

         while (var2.hasNext()) {
            val stack: ItemStack = var2.next() as ItemStack
            if (stack.getItem() is GunItem) {
               val var5: GunData.Companion = GunData.Companion
               val data: GunData = GunData.Companion.from$default(var5, stack, null, 2, null)
               if (!InventoryTool.hasCreativeAmmoBox(player as Entity)) {
                  GunData.reloadAmmo$default(data, player as Entity, false, 2, null)
               } else {
                  data.ammo.set(data.get(GunProp.MAGAZINE).intValue())
               }

               data.holdOpen.set(false)
               data.save()
            }
         }
      }
   }

   private fun handleRespawnAutoArmor(player: Player) {
      if (GameplayConfig.RESPAWN_AUTO_ARMOR.get() as java.lang.Boolean) {
         val armor: ItemStack = player.getItemBySlot(EquipmentSlot.CHEST)
         if (!(armor == ItemStack.EMPTY)) {
            val tag: CompoundTag = NBTTool.getTag(armor)
            val armorPlate: Double = tag.getDouble("ArmorPlate")
            var armorLevel: Int = MiscConfig.DEFAULT_ARMOR_LEVEL.get() as Int
            if (armor.is(ModTags.Items.MILITARY_ARMOR)) {
               armorLevel = MiscConfig.MILITARY_ARMOR_LEVEL.get() as Int
            } else if (armor.is(ModTags.Items.MILITARY_ARMOR_HEAVY)) {
               armorLevel = MiscConfig.HEAVY_MILITARY_ARMOR_LEVEL.get() as Int
            }

            var var10001: Int = armorLevel
            var var10002: Any = MiscConfig.ARMOR_POINT_PER_LEVEL.get()
            if (!(armorPlate >= var10001 * (var10002 as java.lang.Number).intValue())) {
               val var10000: java.util.Iterator = player.getInventory().items.iterator()
               val var7: java.util.Iterator = var10000

               label70@ while (var7.hasNext()) {
                  val stack: ItemStack = var7.next() as ItemStack
                  if (stack.is(ModItems.ARMOR_PLATE.get() as Item)) {
                     if (NBTTool.getTag(stack).getBoolean("Infinite")) {
                        val var16: Int = armorLevel
                        val var10003: Any = MiscConfig.ARMOR_POINT_PER_LEVEL.get()
                        tag.putDouble("ArmorPlate", (double)(var16 * (var10003 as java.lang.Number).intValue()))
                        if (player is ServerPlayer) {
                           player.level()
                              .playSound(
                                 null, (player as ServerPlayer).getOnPos(), SoundEvents.ARMOR_EQUIP_IRON.value() as SoundEvent, SoundSource.PLAYERS, 0.5F, 1.0F
                              )
                           }
                     } else {
                        var index0: Int = 0

                        while (true) {
                           val var11: Double = index0
                           var10001 = armorLevel
                           var10002 = MiscConfig.ARMOR_POINT_PER_LEVEL.get()
                           val var13: Double = var10001 * (var10002 as java.lang.Number).intValue() - armorPlate
                           var10002 = MiscConfig.ARMOR_POINT_PER_LEVEL.get()
                           if (!(var11 < Math.ceil(var13 / (var10002 as java.lang.Number).doubleValue()))) {
                              continue@label70
                           }

                           stack.finishUsingItem(player.level(), player as LivingEntity)
                           index0++
                        }
                     }
                  }
               }

               NBTTool.saveTag(armor, tag)
            }
         }
      }
   }

   @SubscribeEvent
   public fun onAnvilUpdate(event: AnvilUpdateEvent) {
      val left: ItemStack = event.getLeft()
      if (left.getItem() is GunItem && event.getRight().getItem() == ModItems.SHORTCUT_PACK.get()) {
         val output: ItemStack = left.copy()
         val var10000: GunData.Companion = GunData.Companion
         val data: GunData = GunData.Companion.from$default(var10000, output, null, 2, null)
         data.level.add(1)
         data.save()
         event.setOutput(output)
         event.setCost(10L)
         event.setMaterialCost(1)
      }
   }

   @SubscribeEvent
   public fun onAttackEntity(event: AttackEntityEvent) {
      val target: Entity = event.getTarget()
      if (target is VehicleEntity) {
         val var10000: Player = event.getEntity()
         val position: Vec3 = TraceTool.playerFindLookingPos(var10000 as Entity, target, event.getEntity().entityInteractionRange())
         if (position != null) {
            if ((target as VehicleEntity).shouldSendHitSounds()) {
               (target as VehicleEntity)
                  .level()
                  .playSound(null, BlockPos.containing(position as Position), ModSounds.HIT.get() as SoundEvent, SoundSource.PLAYERS, 1.0F, 1.0F)
               }

            val level: Level = (target as VehicleEntity).level()
            if ((target as VehicleEntity).shouldSendHitParticles() && level is ServerLevel) {
               val var5: ServerLevel = level as ServerLevel
               val var10001: Any = ModParticleTypes.FIRE_STAR.get()
               ParticleTool.sendParticle(var5, var10001 as ParticleOptions, position.x, position.y, position.z, 2, 0.0, 0.0, 0.0, 0.2, false)
            }
         }
      }
   }
}
