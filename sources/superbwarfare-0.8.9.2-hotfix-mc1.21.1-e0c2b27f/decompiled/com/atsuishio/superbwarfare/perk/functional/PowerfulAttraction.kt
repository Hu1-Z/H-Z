package com.atsuishio.superbwarfare.perk.functional

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.tools.DamageTypeTool
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent

@EventBusSubscriber
@SourceDebugExtension(["SMAP\nPowerfulAttraction.kt\nKotlin\n*S Kotlin\n*F\n+ 1 PowerfulAttraction.kt\ncom/atsuishio/superbwarfare/perk/functional/PowerfulAttraction\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,52:1\n1869#2,2:53\n*S KotlinDebug\n*F\n+ 1 PowerfulAttraction.kt\ncom/atsuishio/superbwarfare/perk/functional/PowerfulAttraction\n*L\n27#1:53,2\n*E\n"])
public object PowerfulAttraction : Perk("powerful_attraction", Perk.Type.FUNCTIONAL) {
   @SubscribeEvent
   public fun onLivingDrops(event: LivingDropsEvent) {
      val var10000: DamageSource = event.getSource()
      if (var10000 != null) {
         val sourceEntity: Entity = var10000.getEntity()
         if (sourceEntity is Player) {
            val stack: ItemStack = (sourceEntity as Player).getMainHandItem()
            if (stack.getItem() is GunItem) {
               val var14: GunData.Companion = GunData.Companion
               if (GunData.Companion.from$default(var14, stack, null, 2, null).perk.getLevel(this) > 0
                  && (DamageTypeTool.isGunDamage(var10000) || var10000.is(DamageTypes.PLAYER_ATTACK))) {
                  val drops: java.util.Collection = event.getDrops()

                  for (`element$iv` in drops) {
                     val item: ItemStack = (`element$iv` as ItemEntity).getItem()
                     if (!(sourceEntity as Player).addItem(item.copy())) {
                        (sourceEntity as Player).drop(item, false)
                     }
                  }

                  event.setCanceled(true)
               }
            }
         }
      }
   }

   @SubscribeEvent
   public fun onLivingExperienceDrop(event: LivingExperienceDropEvent) {
      val var10000: Player = event.getAttackingPlayer()
      if (var10000 != null) {
         val source: DamageSource = event.getEntity().lastDamageSource
         val stack: ItemStack = var10000.getMainHandItem()
         if (stack.getItem() is GunItem) {
            val var6: GunData.Companion = GunData.Companion
            val level: Short = GunData.Companion.from$default(var6, stack, null, 2, null).perk.getLevel(this)
            if (source != null && level > 0 && (DamageTypeTool.isGunDamage(source) || source.is(DamageTypes.PLAYER_ATTACK))) {
               var10000.giveExperiencePoints((int)((float)event.getDroppedExperience() * (0.8F + 0.2F * (float)level)))
               event.setCanceled(true)
            }
         }
      }
   }
}
