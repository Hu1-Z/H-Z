package com.atsuishio.superbwarfare.item.container

import com.atsuishio.superbwarfare.api.event.RegisterContainersEvent
import com.atsuishio.superbwarfare.client.renderer.item.ContainerBlockItemRenderer
import com.atsuishio.superbwarfare.init.ModBlockEntities
import com.atsuishio.superbwarfare.init.ModBlocks
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModItems
import java.util.Optional
import net.minecraft.client.model.geom.EntityModelSet
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher
import net.minecraft.core.component.DataComponents
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.tags.DamageTypeTags
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.component.CustomData
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.HitResult.Type
import net.neoforged.bus.api.EventPriority
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent

public class ContainerBlockItem : BlockItem(ModBlocks.CONTAINER.get() as Block, Properties().stacksTo(1).fireResistant()) {
   public open fun canBeHurtBy(stack: ItemStack, source: DamageSource): Boolean {
      return super.canBeHurtBy(stack, source) && !source.is(DamageTypeTags.IS_EXPLOSION) && !source.is(DamageTypes.CACTUS)
   }

   public open fun useOn(context: UseOnContext): InteractionResult {
      return InteractionResult.PASS
   }

   public open fun use(level: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack?> {
      val playerPOVHitResult: BlockHitResult = BlockItem.getPlayerPOVHitResult(level, player, Fluid.ANY)
      if (playerPOVHitResult.getType() === Type.MISS) {
         val var10000: InteractionResultHolder = super.use(level, player, hand)
         return var10000
      } else {
         return InteractionResultHolder(
            super.useOn(UseOnContext(player, hand, playerPOVHitResult.withPosition(playerPOVHitResult.getBlockPos().above()))), player.getItemInHand(hand)
         )
      }
   }

   public open fun place(pContext: BlockPlaceContext): InteractionResult {
      val stack: ItemStack = pContext.getItemInHand()
      val player: Player = pContext.getPlayer()
      val res: InteractionResult = super.place(pContext)
      if (player != null) {
         val tag: CustomData = stack.get(DataComponents.BLOCK_ENTITY_DATA) as CustomData
         if (tag != null && tag.copyTag().get("Entity") != null) {
            if (player.level().isClientSide && res === InteractionResult.SUCCESS) {
               player.getInventory().removeItem(stack)
            }

            if (!player.level().isClientSide && res === InteractionResult.CONSUME) {
               player.getInventory().removeItem(stack)
            }
         }
      }

      return res
   }

   public open fun getName(stack: ItemStack): Component {
      val var10000: CustomData = stack.get(DataComponents.BLOCK_ENTITY_DATA) as CustomData
      val tag: CompoundTag = if (var10000 != null) var10000.copyTag() else null
      var args: MutableComponent = Component.translatable("des.superbwarfare.container.empty")
      if (tag != null && tag.contains("EntityType")) {
         val entityType: Optional = EntityType.byString(tag.getString("EntityType"))
         if (entityType.isPresent()) {
            args = Component.translatable((entityType.get() as EntityType).getDescriptionId())
         }
      }

      val var7: MutableComponent = Component.translatable("item.superbwarfare.container", arrayOf(args))
      return var7 as Component
   }

   @EventBusSubscriber(modid = "superbwarfare")
   public companion object {
      @SubscribeEvent(priority = EventPriority.HIGH)
      public fun registerContainers(event: RegisterContainersEvent) {
         event.add(ModEntities.WHEEL_CHAIR)
         event.add(ModEntities.SODAYO_PICK_UP)
         event.add(ModEntities.SODAYO_PICK_UP_HMG)
         event.add(ModEntities.SODAYO_PICK_UP_TOW)
         event.add(ModEntities.SODAYO_PICK_UP_ROCKET)
         event.add(ModEntities.TRUCK)
         event.add(ModEntities.TYPE_63)
         event.add(ModEntities.TOW)
         event.add(ModEntities.MK_42)
         event.add(ModEntities.MLE_1934)
         event.add(ModEntities.BL_132)
         event.add(ModEntities.HPJ_11)
         event.add(ModEntities.LASER_TOWER)
         event.add(ModEntities.WAVEFORCE_TOWER)
         event.add(ModEntities.ANNIHILATOR)
         event.add(ModEntities.TINY_SPEEDBOAT)
         event.add(ModEntities.SPEEDBOAT)
         event.add(ModEntities.LAV_150)
         event.add(ModEntities.LAV_25)
         event.add(ModEntities.BMP_2)
         event.add(ModEntities.BRADLEY)
         event.add(ModEntities.LAV_AD)
         event.add(ModEntities.PRISM_TANK)
         event.add(ModEntities.ZTZ_99A)
         event.add(ModEntities.T_90A)
         event.add(ModEntities.M_1A_2)
         event.add(ModEntities.YX_100)
         event.add(ModEntities.PLZ_05)
         event.add(ModEntities.FH_77BW)
         event.add(ModEntities.AH_6)
         event.add(ModEntities.MI_28)
         event.add(ModEntities.TOM_6)
         event.add(ModEntities.KV_16)
         event.add(ModEntities.JU_87)
         event.add(ModEntities.A_10A)
         event.add(ModEntities.AC_130H)
         event.add(ModEntities.AIR_SHEEP)
         event.add(ModEntities.HAPPIEST_GHAST)
         event.add(ModEntities.KIROV)
      }

      @SubscribeEvent
      private fun registerArmorExtensions(event: RegisterClientExtensionsEvent) {
         event.registerItem(object : IClientItemExtensions {
            private final var renderer: BlockEntityWithoutLevelRenderer?

            public open fun getCustomRenderer(): BlockEntityWithoutLevelRenderer {
               if (this.renderer == null) {
                  val var10003: BlockEntityRenderDispatcher = mc.getBlockEntityRenderDispatcher()
                  val var10004: EntityModelSet = mc.getEntityModels()
                  this.renderer = ContainerBlockItemRenderer(var10003, var10004)
               }

               val var10000: BlockEntityWithoutLevelRenderer = this.renderer
               return var10000
            }
         }, arrayOf(ModItems.CONTAINER))
      }

      public fun createInstance(entity: Entity): ItemStack {
         val stack: ItemStack = ItemStack(ModBlocks.CONTAINER.get() as ItemLike)
         val data: CustomData = stack.get(DataComponents.BLOCK_ENTITY_DATA) as CustomData
         val tag: CompoundTag = if (data != null) data.copyTag() else CompoundTag()
         val entityTag: CompoundTag = CompoundTag()
         val encodedId: java.lang.String = entity.getEncodeId()
         if (encodedId != null) {
            entityTag.putString("id", encodedId)
         }

         entity.saveWithoutId(entityTag)
         tag.put("Entity", entityTag as Tag)
         tag.putString("EntityType", EntityType.getKey(entity.getType()).toString())
         BlockItem.setBlockEntityData(stack, ModBlockEntities.CONTAINER.get() as BlockEntityType, tag)
         return stack
      }

      public fun createInstance(entityType: EntityType<*>): ItemStack {
         val stack: ItemStack = ItemStack(ModBlocks.CONTAINER.get() as ItemLike)
         val data: CustomData = stack.get(DataComponents.BLOCK_ENTITY_DATA) as CustomData
         val tag: CompoundTag = if (data != null) data.copyTag() else CompoundTag()
         tag.putString("EntityType", EntityType.getKey(entityType).toString())
         BlockItem.setBlockEntityData(stack, ModBlockEntities.CONTAINER.get() as BlockEntityType, tag)
         return stack
      }
   }
}
