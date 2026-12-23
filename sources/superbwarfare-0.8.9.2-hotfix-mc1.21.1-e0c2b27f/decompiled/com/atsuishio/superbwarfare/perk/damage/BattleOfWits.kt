package com.atsuishio.superbwarfare.perk.damage

import com.atsuishio.superbwarfare.data.PMC
import com.atsuishio.superbwarfare.data.gun.DefaultGunData
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.PerkInstance
import com.atsuishio.superbwarfare.tools.FormatTool
import com.atsuishio.superbwarfare.tools.SoundToolKt
import net.minecraft.ChatFormatting
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.ServerChatEvent

@EventBusSubscriber
public object BattleOfWits : Perk("battle_of_wits", Perk.Type.DAMAGE) {
   public override fun modifyProperty(modifier: PMC<GunData, DefaultGunData>) {
      super.modifyProperty(modifier)
      val var10000: CompoundTag = (modifier.data as GunData).perk.getTag(this)
      if (var10000 != null) {
         val rate: Float = var10000.getFloat("DamageRate")
         if (rate > 0.0F) {
            modifier.set(GunProp.DAMAGE, modifier.get(GunProp.DAMAGE).doubleValue() * (double)((float)1 + rate))
         }
      }
   }

   public override fun onHit(attacker: LivingEntity, data: GunData, instance: PerkInstance, target: Entity) {
      val var10000: CompoundTag = data.perk.getTag(this)
      if (var10000 != null) {
         var10000.remove("DamageRate")
         super.onHit(attacker, data, instance, target)
      }
   }

   public override fun tick(data: GunData, instance: PerkInstance, entity: Entity?) {
      super.tick(data, instance, entity)
      val var10000: CompoundTag = data.perk.getTag(this)
      if (var10000 != null) {
         if (!var10000.contains("DamageRate")) {
            data.perk.reduceCooldown(this, "Cooldown")
            if (entity is ServerPlayer && var10000.getInt("Cooldown") == 1) {
               (entity as ServerPlayer)
                  .displayClientMessage(
                     Component.translatable("tips.superbwarfare.battle_of_wits.cooldown").withStyle(ChatFormatting.YELLOW) as Component, true
                  )
                  val var5: ServerPlayer = entity as ServerPlayer
               val var10001: SoundEvent = SoundEvents.ARROW_HIT_PLAYER
               SoundToolKt.playLocalSound$default(var5, var10001, null, 0.0F, 0.0F, 14, null)
            }
         }
      }
   }

   @SubscribeEvent
   public fun onChatEvent(event: ServerChatEvent) {
      val player: ServerPlayer = event.getPlayer()
      val stack: ItemStack = player.getMainHandItem()
      if (stack.getItem() is GunItem) {
         val text: java.lang.String = event.getRawText()
         if (text.length() != 0) {
            val var10000: GunData.Companion = GunData.Companion
            val data: GunData = GunData.Companion.from$default(var10000, stack, null, 2, null)
            val level: Short = data.perk.getLevel(this)
            if (level > 0) {
               val var14: CompoundTag = data.perk.getTag(this)
               if (var14 != null) {
                  if (var14.getInt("Cooldown") <= 0) {
                     val sub: java.lang.String = StringsKt.take(text, 20 + level * 4)
                     val var9: Pair = TuplesKt.to(StringsKt.toSet(sub).size(), sub.length())
                     val rate: Float = ((var9.component1() as java.lang.Number).intValue() * 8.5F + (var9.component2() as java.lang.Number).intValue() * 7.5F)
                        / 100.0F
                        var14.putFloat("DamageRate", rate)
                     var14.putInt("Cooldown", 100)
                     player.displayClientMessage(
                        Component.translatable(
                              "tips.superbwarfare.battle_of_wits.active", arrayOf("${FormatTool.format1DZ$default((double)rate * 100.0, null, 2, null)}%")
                           )
                           .withStyle(ChatFormatting.LIGHT_PURPLE) as Component,
                        false
                     )
                  }
               }
            }
         }
      }
   }
}
