package com.atsuishio.superbwarfare.item.misc

import com.atsuishio.superbwarfare.entity.projectile.C4Entity
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import java.util.ArrayList
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.level.Level
import net.minecraft.world.level.entity.LevelEntityGetter

public open class DetonatorItem : Item(Properties().stacksTo(1)) {
   public open fun use(world: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
      val stack: ItemStack = player.getItemInHand(hand)
      player.getCooldowns().addCooldown(stack.getItem(), 10)
      if (player is ServerPlayer) {
         player.level().playSound(null, (player as ServerPlayer).getOnPos(), ModSounds.C4_DETONATOR_CLICK.get() as SoundEvent, SoundSource.PLAYERS, 1.0F, 1.0F)
      }

      this.releaseUsing(stack, player.level(), player as LivingEntity, 1)
      val var10000: DetonatorItem.Companion = Companion
      val var10002: Level = player.level()

      for (var8 in var10000.getC4(player, var10002)) {
         val e: Entity = var8 as Entity
         if (var8 as Entity is C4Entity && (var8 as Entity).getEntityData().get(C4Entity.IS_CONTROLLABLE) as java.lang.Boolean) {
            (e as C4Entity).explode()
         }
      }

      val var9: InteractionResultHolder = InteractionResultHolder.consume(stack)
      return var9
   }

   public companion object {
      public fun getC4(player: Player?, level: Level): MutableList<Entity> {
         val var3: LevelEntityGetter = EntityFindUtil.getEntities(level)
         if (var3 != null) {
            val var4: java.lang.Iterable = var3.getAll()
            if (var4 != null) {
               val var5: Sequence = CollectionsKt.asSequence(var4)
               if (var5 != null) {
                  val var6: Sequence = SequencesKt.filter(var5, { it: Entity ->
                     it is C4Entity && (it as C4Entity).getOwner() == `$player`
                  })
                  if (var6 != null) {
                     val var7: java.util.List = SequencesKt.toMutableList(var6)
                     if (var7 != null) {
                        return var7
                     }
                  }
               }
            }
         }

         return ArrayList<>()
      }
   }
}
