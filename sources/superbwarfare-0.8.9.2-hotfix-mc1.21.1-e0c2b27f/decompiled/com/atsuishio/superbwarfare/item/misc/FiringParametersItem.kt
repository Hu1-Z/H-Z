package com.atsuishio.superbwarfare.item.misc

import com.atsuishio.superbwarfare.client.TooltipTool
import com.atsuishio.superbwarfare.client.screens.FiringParametersScreen
import com.atsuishio.superbwarfare.entity.vehicle.base.ArtilleryEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.item.IVehicleInteract
import com.atsuishio.superbwarfare.item.ItemScreenProvider
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import net.minecraft.ChatFormatting
import net.minecraft.client.gui.screens.Screen
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.item.context.UseOnContext
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

public class FiringParametersItem : Item(Properties().stacksTo(1)), ItemScreenProvider, IVehicleInteract {
   public open fun useOn(context: UseOnContext): InteractionResult {
      val var10000: Player = context.getPlayer()
      if (var10000 == null) {
         return InteractionResult.PASS
      } else {
         val stack: ItemStack = context.getItemInHand()
         val pos: BlockPos = context.getClickedPos().relative(context.getClickedFace())
         if (var10000.isShiftKeyDown()) {
            val var10001: FiringParametersItem.Parameters = firingParameters
            firingParameters = stack
         }

         return InteractionResult.SUCCESS
      }
   }

   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      TooltipTool.addScreenProviderText(tooltipComponents)
      val var5: FiringParametersItem.Parameters = firingParameters
      val pos: BlockPos = var5.component1()
      val radius: Int = var5.component2()
      val isDepressed: Boolean = var5.component3()
      var var10001: MutableComponent = Component.translatable("tips.superbwarfare.mortar.target_pos")
         .withStyle(ChatFormatting.GRAY)
         .append(Component.literal("[${MinecraftUtil.component1(pos)}, ${MinecraftUtil.component2(pos)}, ${MinecraftUtil.component3(pos)}]") as Component)
         tooltipComponents.add(var10001)
      var10001 = Component.translatable("tips.superbwarfare.mortar.target_pos.radius", arrayOf(radius)).withStyle(ChatFormatting.GRAY)
      tooltipComponents.add(var10001)
      var10001 = Component.translatable(
            if (isDepressed) "tips.superbwarfare.mortar.target_pos.depressed_trajectory" else "tips.superbwarfare.mortar.target_pos.lofted_trajectory"
         )
         .withStyle(ChatFormatting.GRAY)
         tooltipComponents.add(var10001)
   }

   @OnlyIn(Dist.CLIENT)
   public override fun getItemScreen(stack: ItemStack, player: Player, hand: InteractionHand): Screen {
      return FiringParametersScreen(stack, hand)
   }

   public override fun onInteractVehicle(vehicle: VehicleEntity, stack: ItemStack, player: Player, hand: InteractionHand): InteractionResult? {
      if (vehicle !is ArtilleryEntity) {
         return null
      } else if (!player.isShiftKeyDown()) {
         return null
      } else {
         (vehicle as ArtilleryEntity).setTarget(stack, player as Entity, "Main")
         return InteractionResult.SUCCESS
      }
   }

   @JvmRecord
   public data class Parameters(pos: BlockPos, radius: Int, isDepressed: Boolean) : Record {
      public final val pos: BlockPos
      public final val radius: Int
      public final val isDepressed: Boolean

      init {
         this.pos = pos
         this.radius = radius
         this.isDepressed = isDepressed
      }

      public constructor(pos: BlockPos, isDepressed: Boolean) : this(pos, 0, isDepressed)
      @JvmOverloads
      public constructor(pos: BlockPos = BlockPos(0, 0, 0)) : this(pos, 0, false)
      public operator fun component1(): BlockPos {
         return this.pos
      }

      public operator fun component2(): Int {
         return this.radius
      }

      public operator fun component3(): Boolean {
         return this.isDepressed
      }

      public fun copy(pos: BlockPos = this.pos, radius: Int = this.radius, isDepressed: Boolean = this.isDepressed): com.atsuishio.superbwarfare.item.misc.FiringParametersItem.Parameters {
         return FiringParametersItem.Parameters(pos, radius, isDepressed)
      }

      public override fun toString(): String {
         return "Parameters(pos=${this.pos}, radius=${this.radius}, isDepressed=${this.isDepressed})"
      }

      public override fun hashCode(): Int {
         return (this.pos.hashCode() * 31 + Integer.hashCode(this.radius)) * 31 + java.lang.Boolean.hashCode(this.isDepressed)
      }

      public override operator fun equals(other: Any?): Boolean {
         label34@
         if (this === other) {
            return true
         } else {
            return other is FiringParametersItem.Parameters
               && this.pos == (other as FiringParametersItem.Parameters).pos
               && this.radius == (other as FiringParametersItem.Parameters).radius
               && this.isDepressed == (other as FiringParametersItem.Parameters).isDepressed
            }
      }

      @JvmOverloads
      fun Parameters() {
         this(null, 1, null)
      }
   }
}
