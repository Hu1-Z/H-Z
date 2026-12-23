package com.atsuishio.superbwarfare.item.projectile

import com.atsuishio.superbwarfare.entity.projectile.C4Entity
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.item.DispenserLaunchable
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.NBTTool
import net.minecraft.ChatFormatting
import net.minecraft.core.Direction
import net.minecraft.core.Position
import net.minecraft.core.dispenser.BlockSource
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior
import net.minecraft.core.dispenser.DispenseItemBehavior
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.item.crafting.RecipeType
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.DispenserBlock
import net.minecraft.world.level.block.state.properties.Property
import net.minecraft.world.phys.Vec3

public open class C4BombItem : Item(Properties()), DispenserLaunchable {
   public open fun use(level: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack?> {
      val stack: ItemStack = player.getItemInHand(hand)
      if (!level.isClientSide) {
         val entity: C4Entity = C4Entity(player as LivingEntity, level, MinecraftUtil.getOrCreateTag(stack).getBoolean("Control"))
         entity.setPos(
            player.getX() + 0.25 * player.getLookAngle().x,
            player.getEyeY() - (double)0.2F + 0.25 * player.getLookAngle().y,
            player.getZ() + 0.25 * player.getLookAngle().z
         )
         entity.setDeltaMovement(0.5 * player.getLookAngle().x, 0.5 * player.getLookAngle().y, 0.5 * player.getLookAngle().z)
         entity.setOwnerUUID(player.getUUID())
         level.addFreshEntity(entity)
      }

      if (player is ServerPlayer) {
         player.level().playSound(null, (player as ServerPlayer).getOnPos(), ModSounds.C4_THROW.get() as SoundEvent, SoundSource.PLAYERS, 1.0F, 1.0F)
      }

      player.getCooldowns().addCooldown(this, 20)
      if (!player.getAbilities().instabuild) {
         stack.shrink(1)
      }

      val var10000: InteractionResultHolder = InteractionResultHolder.consume(stack)
      return var10000
   }

   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      if (NBTTool.getTag(stack).getBoolean("Control")) {
         val var10001: MutableComponent = Component.translatable("des.superbwarfare.c4_bomb.control").withStyle(ChatFormatting.GRAY)
         tooltipComponents.add(var10001)
      } else {
         val var6: MutableComponent = Component.translatable("des.superbwarfare.c4_bomb.time").withStyle(ChatFormatting.GRAY)
         tooltipComponents.add(var6)
      }
   }

   public override fun getLaunchBehavior(): DispenseItemBehavior {
      return object : DefaultDispenseItemBehavior {
         public open fun execute(pSource: BlockSource, pStack: ItemStack): ItemStack {
            val var10000: ServerLevel = pSource.level()
            val level: Level = var10000 as Level
            val position: Position = DispenserBlock.getDispensePosition(pSource)
            val direction: Direction = pSource.state().getValue(DispenserBlock.FACING as Property) as Direction
            val var10002: Any = ModEntities.C4.get()
            val entity: C4Entity = C4Entity(var10002 as EntityType<C4Entity>, level)
            entity.setPos(position.x(), position.y(), position.z())
            val vec3: Vec3 = Vec3((double)direction.getStepX(), (double)((float)direction.getStepY() + 0.1F), (double)direction.getStepZ())
               .normalize()
               .scale(0.05)
               entity.setDeltaMovement(vec3)
            val d0: Double = vec3.horizontalDistance()
            entity.setYRot((float)(Mth.atan2(vec3.x, vec3.z) * 180.0F / (float)Math.PI))
            entity.setXRot((float)(Mth.atan2(vec3.y, d0) * 180.0F / (float)Math.PI))
            entity.yRotO = entity.getYRot()
            entity.xRotO = entity.getXRot()
            level.addFreshEntity(entity)
            pStack.shrink(1)
            return pStack
         }
      } as DispenseItemBehavior
   }

   public open fun getBurnTime(itemStack: ItemStack, recipeType: RecipeType<*>?): Int {
      return 20000
   }

   public companion object {
      public const val TAG_CONTROL: String = "Control"

      public fun makeInstance(): ItemStack {
         val stack: ItemStack = ItemStack(ModItems.C4_BOMB.get() as ItemLike)
         val tag: CompoundTag = NBTTool.getTag(stack)
         tag.putBoolean("Control", true)
         NBTTool.saveTag(stack, tag)
         return stack
      }
   }
}
