package com.atsuishio.superbwarfare.item.curio

import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.tools.NBTTool
import net.minecraft.nbt.CompoundTag
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import top.theillusivec4.curios.api.CuriosApi
import top.theillusivec4.curios.api.SlotContext
import top.theillusivec4.curios.api.type.capability.ICurioItem

public class ParachuteItem : Item(Properties().stacksTo(1).durability(600)), ICurioItem {
   public open fun isValidRepairItem(pStack: ItemStack, pRepairCandidate: ItemStack): Boolean {
      return pRepairCandidate.is(Items.PHANTOM_MEMBRANE)
   }

   public open fun canEquip(slotContext: SlotContext, stack: ItemStack?): Boolean {
      val var3: Any = CuriosApi.getCuriosInventory(slotContext.entity()).map({ p0: Any ->
         `$tmp0`(p0) as java.lang.Boolean
      }).orElseGet({ 
         false
      })
      return var3 as java.lang.Boolean
   }

   public open fun curioTick(slotContext: SlotContext, stack: ItemStack) {
      val entity: LivingEntity = slotContext.entity()
      val tag: CompoundTag = NBTTool.getTag(stack)
      if (entity !is Player && !tag.getBoolean("Open") && entity.getDeltaMovement().y < -0.6 && entity.fallDistance > 4.0F) {
         tag.putBoolean("Open", true)
         entity.level()
            .playSound(null, entity.getX(), entity.getY(), entity.getZ(), ModSounds.PARACHUTE_OPEN.get() as SoundEvent, SoundSource.PLAYERS, 1.0F, 1.0F)
         }

      if (tag.getBoolean("Open")) {
         val level: Level = entity.level()
         if (entity.onGround()
            || entity.isInWater()
            || entity.isFallFlying()
            || entity.getVehicle() != null
            || entity is Player && (entity as Player).getAbilities().flying) {
            tag.putBoolean("Open", false)
            NBTTool.saveTag(stack, tag)
            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), ModSounds.PARACHUTE_CLOSE.get() as SoundEvent, SoundSource.PLAYERS, 1.0F, 1.0F)
         }

         if (entity is Player) {
            if ((entity as Player).level().isClientSide) {
               (entity as Player).addDeltaMovement(Vec3((entity as Player).getLookAngle().x, 0.0, (entity as Player).getLookAngle().z).normalize().scale(0.05))
               (entity as Player).setDeltaMovement((entity as Player).getDeltaMovement().multiply(1.03, 0.75, 1.03))
            }
         } else if (!entity.level().isClientSide) {
            entity.addDeltaMovement(Vec3(entity.getLookAngle().x, 0.0, entity.getLookAngle().z).normalize().scale(0.05))
            entity.setDeltaMovement(entity.getDeltaMovement().multiply(1.03, 0.75, 1.03))
         }

         if (entity.tickCount % 40 == 0 && level is ServerLevel) {
            stack.hurtAndBreak(1, level as ServerLevel, entity, { it: Item ->
            })
         }

         entity.resetFallDistance()
      }
   }

   public companion object {
      public const val TAG_OPEN: String = "Open"

      public fun isParachuteOpen(entity: LivingEntity?): Boolean {
         val var2: Any = CuriosApi.getCuriosInventory(entity).map({ p0: Any ->
            `$tmp0`(p0) as java.lang.Boolean
         }).orElseGet({ 
            false
         })
         return var2 as java.lang.Boolean
      }

      public fun isParachuteVisible(entity: LivingEntity?): Boolean {
         val var2: Any = CuriosApi.getCuriosInventory(entity).map({ p0: Any ->
            `$tmp0`(p0) as java.lang.Boolean
         }).orElseGet({ 
            false
         })
         return var2 as java.lang.Boolean
      }
   }
}
