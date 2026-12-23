package com.atsuishio.superbwarfare.block

import com.atsuishio.superbwarfare.block.entity.ContainerBlockEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModBlockEntities
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.resource.vehicle.SponsorInfo
import com.atsuishio.superbwarfare.resource.vehicle.VehicleResource
import com.mojang.serialization.MapCodec
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.component.DataComponents
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.chat.Style
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.item.component.CustomData
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.BaseEntityBlock
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.HorizontalDirectionalBlock
import net.minecraft.world.level.block.RenderShape
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityTicker
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.BlockBehaviour.Properties
import net.minecraft.world.level.block.state.StateDefinition.Builder
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.level.block.state.properties.DirectionProperty
import net.minecraft.world.level.block.state.properties.Property
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.VoxelShape
import org.jetbrains.annotations.NotNull

public open class ContainerBlock : BaseEntityBlock(Properties.of().sound(SoundType.METAL).strength(3.0F).noOcclusion().requiresCorrectToolForDrops()) {
   protected open fun useItemOn(
      stack: ItemStack,
      state: BlockState,
      level: Level,
      pos: BlockPos,
      player: Player,
      hand: InteractionHand,
      hitResult: BlockHitResult
   ): ItemInteractionResult {
      val blockEntity: BlockEntity = level.getBlockEntity(pos)
      if (level.isClientSide
         || state.getValue(OPENED as Property) as java.lang.Boolean
         || blockEntity !is ContainerBlockEntity
         || hand === InteractionHand.OFF_HAND) {
         return ItemInteractionResult.FAIL
      } else if (!stack.is(ModTags.Items.TOOLS_CROWBAR)) {
         player.displayClientMessage(Component.translatable("des.superbwarfare.container.fail.crowbar") as Component, true)
         return ItemInteractionResult.FAIL
      } else if (!this.hasEntity(level, pos)) {
         player.displayClientMessage(Component.translatable("des.superbwarfare.container.fail.empty") as Component, true)
         return ItemInteractionResult.FAIL
      } else if (Companion.canOpen(level, pos, (blockEntity as ContainerBlockEntity).entityType, (blockEntity as ContainerBlockEntity).entityTag)) {
         level.setBlockAndUpdate(pos, state.setValue(OPENED as Property, true) as BlockState)
         level.playSound(
            null,
            BlockPos.containing((double)pos.getX(), (double)pos.getY(), (double)pos.getZ()),
            ModSounds.OPEN.get() as SoundEvent,
            SoundSource.BLOCKS,
            1.0F,
            1.0F
         )
         return ItemInteractionResult.SUCCESS
      } else {
         player.displayClientMessage(Component.translatable("des.superbwarfare.container.fail.open") as Component, true)
         return ItemInteractionResult.FAIL
      }
   }

   public fun hasEntity(pLevel: Level, pPos: BlockPos): Boolean {
      val blockEntity: BlockEntity = pLevel.getBlockEntity(pPos)
      return blockEntity is ContainerBlockEntity
         && ((blockEntity as ContainerBlockEntity).entityTag != null || (blockEntity as ContainerBlockEntity).entityType != null)
      }

   public open fun <T : BlockEntity?> getTicker(pLevel: Level, pState: BlockState, pBlockEntityType: BlockEntityType<T>): BlockEntityTicker<T?>? {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.IllegalStateException: Anonymous class does not have Class Kotlin metadata
      //   at org.vineflower.kotlin.KotlinWriter.writeClassDefinition(KotlinWriter.java:742)
      //   at org.vineflower.kotlin.KotlinWriter.writeClass(KotlinWriter.java:309)
      //   at org.vineflower.kotlin.expr.KNewExprent.toJava(KNewExprent.java:178)
      //   at org.vineflower.kotlin.expr.KFunctionExprent.toJava(KFunctionExprent.java:196)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.getCastedExprent(ExprProcessor.java:1054)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.appendParamList(InvocationExprent.java:1151)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.toJava(InvocationExprent.java:921)
      //
      // Bytecode:
      // 00: aload 1
      // 01: ldc "pLevel"
      // 03: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullParameter (Ljava/lang/Object;Ljava/lang/String;)V
      // 06: aload 2
      // 07: ldc_w "pState"
      // 0a: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullParameter (Ljava/lang/Object;Ljava/lang/String;)V
      // 0d: aload 3
      // 0e: ldc_w "pBlockEntityType"
      // 11: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullParameter (Ljava/lang/Object;Ljava/lang/String;)V
      // 14: aload 1
      // 15: getfield net/minecraft/world/level/Level.isClientSide Z
      // 18: ifne 3a
      // 1b: aload 3
      // 1c: getstatic com/atsuishio/superbwarfare/init/ModBlockEntities.CONTAINER Lnet/neoforged/neoforge/registries/DeferredHolder;
      // 1f: invokevirtual net/neoforged/neoforge/registries/DeferredHolder.get ()Ljava/lang/Object;
      // 22: checkcast net/minecraft/world/level/block/entity/BlockEntityType
      // 25: getstatic com/atsuishio/superbwarfare/block/entity/ContainerBlockEntity.Companion Lcom/atsuishio/superbwarfare/block/entity/ContainerBlockEntity$Companion;
      // 28: astore 4
      // 2a: new com/atsuishio/superbwarfare/block/ContainerBlock$getTicker$1
      // 2d: dup
      // 2e: aload 4
      // 30: invokespecial com/atsuishio/superbwarfare/block/ContainerBlock$getTicker$1.<init> (Lcom/atsuishio/superbwarfare/block/entity/ContainerBlockEntity$Companion;)V
      // 33: checkcast net/minecraft/world/level/block/entity/BlockEntityTicker
      // 36: invokestatic net/minecraft/world/level/block/BaseEntityBlock.createTickerHelper (Lnet/minecraft/world/level/block/entity/BlockEntityType;Lnet/minecraft/world/level/block/entity/BlockEntityType;Lnet/minecraft/world/level/block/entity/BlockEntityTicker;)Lnet/minecraft/world/level/block/entity/BlockEntityTicker;
      // 39: areturn
      // 3a: aconst_null
      // 3b: areturn
   }

   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltip: MutableList<Component>, flag: TooltipFlag) {
      super.appendHoverText(stack, context, tooltip, flag)
      val data: CustomData = stack.get(DataComponents.BLOCK_ENTITY_DATA) as CustomData
      val tag: CompoundTag = if (data != null) data.copyTag() else CompoundTag()
      if (tag.contains("EntityType")) {
         val type: java.lang.String = tag.getString("EntityType")
         val var10000: ResourceLocation = ResourceLocation.tryParse(type)
         if (var10000 == null) {
            return
         }

         var entity: Entity = null
         val info: MutableComponent = Component.translatableWithFallback("info.${var10000.getNamespace()}.${var10000.getPath()}", "")
         val var24: java.lang.String = info.getString()
         if (flag.hasShiftDown() && var24.length() != 0) {
            var var25: MutableComponent = info.withStyle(ChatFormatting.GRAY)
            tooltip.add(var25)
            var25 = Component.empty()
            tooltip.add(var25)
            var25 = Component.translatableWithFallback("info.${var10000.getNamespace()}.mod_id", var10000.getNamespace())
               .withStyle(ChatFormatting.ITALIC)
               .withStyle(ChatFormatting.AQUA)
               tooltip.add(var25)
         } else {
            val var10001: MutableComponent = Component.translatable(
                  "des.superbwarfare.container.info", arrayOf(Component.literal("[Shift]").withStyle(ChatFormatting.AQUA))
               )
               .withStyle(ChatFormatting.GRAY)
               tooltip.add(var10001)
         }

         val entityType: EntityType = EntityType.byString(type).orElse(null) as EntityType
         val var18: Level = context.level()
         if (entityType != null && var18 != null) {
            var resource: Float = 0.0F
            entity = entityType.create(var18)
            val var22: Int
            if (tag.contains("Entity") && entity != null) {
               entity.load(tag.getCompound("Entity"))
               resource = (float)Math.ceil((double)(entity.getType().getDimensions().width() / (float)2))
               var22 = (int)(entity.getType().getDimensions().height() + 1)
            } else {
               resource = (float)Math.ceil((double)(entityType.getDimensions().width() / (float)2))
               var22 = (int)(entityType.getDimensions().height() + 1)
            }

            if (resource != 0.0F && var22 != 0) {
               resource = resource * 2.0F
               if ((int)(resource * 2.0F) % 2 == 0) {
                  resource += 1.0F
               }

               val var28: MutableComponent = Component.literal("${(int)resource} x ${(int)resource} x $var22").withStyle(ChatFormatting.YELLOW)
               tooltip.add(var28)
            }
         }

         if (entity is VehicleEntity) {
            val var23: SponsorInfo = VehicleResource.Companion.compute(entity as VehicleEntity).sponsor
            if (var23 != null) {
               val var29: MutableComponent = Component.translatable(
                     "des.superbwarfare.container.sponsor", arrayOf(Component.literal("[${var23.name}]").withStyle(Style.EMPTY.withColor(var23.color.color)))
                  )
                  .withStyle(Style.EMPTY.withColor(8252025))
                  tooltip.add(var29)
            }
         }
      }
   }

   protected open fun getShape(state: BlockState, world: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape {
      val var10000: VoxelShape
      if (state.getValue(OPENED as Property) as java.lang.Boolean) {
         var10000 = BaseEntityBlock.box(1.0, 0.0, 1.0, 15.0, 14.0, 15.0)
      } else {
         var10000 = BaseEntityBlock.box(0.0, 0.0, 0.0, 16.0, 15.0, 16.0)
      }

      return var10000
   }

   protected open fun codec(): MapCodec<ContainerBlock> {
      return CODEC
   }

   protected open fun getRenderShape(state: BlockState): RenderShape {
      return RenderShape.ENTITYBLOCK_ANIMATED
   }

   public open fun newBlockEntity(blockPos: BlockPos, blockState: BlockState): BlockEntity? {
      return ContainerBlockEntity(blockPos, blockState)
   }

   protected open fun createBlockStateDefinition(builder: Builder<Block?, BlockState?>) {
      builder.add(arrayOf(FACING)).add(arrayOf(OPENED))
   }

   public open fun getStateForPlacement(context: BlockPlaceContext): BlockState? {
      return (this.defaultBlockState().setValue(FACING as Property, context.getHorizontalDirection().getOpposite() as java.lang.Comparable) as BlockState)
         .setValue(OPENED as Property, false) as BlockState
   }

   public open fun getCloneItemStack(state: BlockState, target: HitResult, level: LevelReader, pos: BlockPos, player: Player): ItemStack {
      val itemStack: ItemStack = super.getCloneItemStack(state, target, level, pos, player)
      level.getBlockEntity(pos, ModBlockEntities.CONTAINER.get() as BlockEntityType).ifPresent({ p0: Any ->
         `$tmp0`(p0)
      })
      return itemStack
   }

   @JvmStatic
   fun {
      val var10000: DirectionProperty = HorizontalDirectionalBlock.FACING
      FACING = var10000
      val var0: BooleanProperty = BooleanProperty.create("opened")
      OPENED = var0
      val var1: MapCodec = BaseEntityBlock.simpleCodec({ var0: Properties ->
         ContainerBlock()
      })
      CODEC = var1
   }

   @SourceDebugExtension(["SMAP\nContainerBlock.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ContainerBlock.kt\ncom/atsuishio/superbwarfare/block/ContainerBlock$Companion\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 ArraysJVM.kt\nkotlin/collections/ArraysKt__ArraysJVMKt\n*L\n1#1,301:1\n739#2,9:302\n37#3,2:311\n*S KotlinDebug\n*F\n+ 1 ContainerBlock.kt\ncom/atsuishio/superbwarfare/block/ContainerBlock$Companion\n*L\n291#1:302,9\n291#1:311,2\n*E\n"])
   public companion object {
      @JvmField
      @NotNull
      public final val FACING: DirectionProperty

      @JvmField
      @NotNull
      public final val OPENED: BooleanProperty

      @JvmField
      @NotNull
      public final val CODEC: MapCodec<ContainerBlock>

      public fun canOpen(pLevel: Level, pPos: BlockPos, entityType: EntityType<*>?, tag: CompoundTag?): Boolean {
         if (entityType == null) {
            return false
         } else {
            val entity: Entity = entityType.create(pLevel)
            if (entity != null && tag != null) {
               entity.load(tag)
            }

            var flag: Boolean = true
            var w: Int = (int)(entityType.getDimensions().width() / 2 + 1)
            var h: Int = (int)(entityType.getDimensions().height() + 1)
            if (entity != null) {
               w = (int)(entity.getType().getDimensions().width() / 2 + 1)
               h = (int)(entity.getType().getDimensions().height() + 1)
            }

            var i: Int = -w

            for (var10 in w + 1..i) {
               var j: Int = 0

               for (var12 in h..j) {
                  var k: Int = -w

                  for (var14 in w + 1..k) {
                     if (i != 0 || j != 0 || k != 0) {
                        val state: BlockState = pLevel.getBlockState(pPos.offset(i, j, k))
                        if (state.canOcclude() && !state.is(Blocks.SNOW)) {
                           flag = false
                        }
                     }
                  }
               }
            }

            return flag
         }
      }

      public fun getEntityTranslationKey(path: String): String? {
         var var10000: java.util.List
         run label39@{
            val var8: java.util.List = Regex(":").split(path, 0)
            if (!var8.isEmpty()) {
               val var12: java.util.ListIterator = var8.listIterator(var8.size())

               while (var12.hasPrevious()) {
                  if ((var12.previous() as java.lang.String).length() != 0) {
                     var10000 = CollectionsKt.take(var8, var12.nextIndex() + 1)
                     return@label39
                  }
               }
            }

            var10000 = CollectionsKt.emptyList()
         }

         val parts: Array<java.lang.String> = var10000.toArray(arrayOfNulls(0))
         return if (parts.length > 1) "entity.${parts[0]}.${parts[1]}" else null
      }
   }
}
