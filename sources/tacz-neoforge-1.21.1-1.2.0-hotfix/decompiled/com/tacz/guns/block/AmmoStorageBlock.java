package com.tacz.guns.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.tacz.guns.api.DefaultAssets;
import com.tacz.guns.api.item.IAmmoBox;
import com.tacz.guns.block.entity.AmmoStorageBlockEntity;
import com.tacz.guns.config.sync.SyncConfig;
import com.tacz.guns.init.ModBlocks;
import com.tacz.guns.util.AmmoStorageHelper;
import com.tacz.guns.util.AmmoStorageInteractionHelper;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class AmmoStorageBlock extends BaseEntityBlock {
   public static final MapCodec<AmmoStorageBlock> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(Codec.INT.fieldOf("capacityStacks").forGetter(block -> block.capacityStacks), propertiesCodec())
         .apply(instance, AmmoStorageBlock::new)
   );
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final int IRON_CAPACITY_STACKS = 216;
   public static final int GOLD_CAPACITY_STACKS = 432;
   public static final int DIAMOND_CAPACITY_STACKS = 864;
   private final int capacityStacks;

   protected MapCodec<? extends BaseEntityBlock> codec() {
      return CODEC;
   }

   public AmmoStorageBlock() {
      this(216);
   }

   public AmmoStorageBlock(int capacityStacks) {
      this(capacityStacks, Properties.of().mapColor(MapColor.METAL).sound(SoundType.METAL).strength(2.0F).dynamicShape());
   }

   public AmmoStorageBlock(int capacityStacks, Properties properties) {
      super(properties);
      this.capacityStacks = capacityStacks;
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH));
   }

   public int getCapacityStacks() {
      return this.capacityStacks;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING});
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new AmmoStorageBlockEntity(pos, state);
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return (BlockState)this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
   }

   protected BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
   ) {
      InteractionResult result = this.interact(state, level, pos, player, hand, hit);

      return switch (result) {
         case SUCCESS, SUCCESS_NO_ITEM_USED -> ItemInteractionResult.SUCCESS;
         case CONSUME -> ItemInteractionResult.CONSUME;
         case CONSUME_PARTIAL -> ItemInteractionResult.CONSUME_PARTIAL;
         case FAIL -> ItemInteractionResult.FAIL;
         default -> ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      };
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      return this.interact(state, level, pos, player, InteractionHand.MAIN_HAND, hit);
   }

   private InteractionResult interact(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      if (level.getBlockEntity(pos) instanceof AmmoStorageBlockEntity storage) {
         ItemStack held = player.getItemInHand(hand);
         if (held.getItem() instanceof IAmmoBox ammoBox) {
            if (level.isClientSide()) {
               return InteractionResult.SUCCESS;
            } else {
               return player.isShiftKeyDown()
                  ? AmmoStorageInteractionHelper.unloadAmmoBox(storage, held, ammoBox, player)
                  : this.fillAmmoBox(storage, held, ammoBox, player);
            }
         } else {
            if (level.isClientSide()) {
               return InteractionResult.SUCCESS;
            }

            if (player instanceof ServerPlayer serverPlayer) {
               serverPlayer.openMenu(storage);
            }

            return InteractionResult.CONSUME;
         }
      } else {
         return InteractionResult.PASS;
      }
   }

   private InteractionResult fillAmmoBox(AmmoStorageBlockEntity storage, ItemStack boxStack, IAmmoBox ammoBox, Player player) {
      ResourceLocation ammoId = ammoBox.getAmmoId(boxStack);
      if (ammoId.equals(DefaultAssets.EMPTY_AMMO_ID)) {
         player.displayClientMessage(Component.translatable("message.tacz.ammo_storage.ammo_box_empty"), true);
         return InteractionResult.CONSUME;
      } else {
         int current = ammoBox.getAmmoCount(boxStack);
         int levelMultiplier = ammoBox.getAmmoLevel(boxStack) + 1;
         int max = AmmoStorageHelper.getStackSize(AmmoStorageHelper.createAmmoStack(ammoId, 1))
            * (Integer)SyncConfig.AMMO_BOX_STACK_SIZE.get()
            * levelMultiplier;
         int need = Math.max(0, max - current);
         if (need <= 0) {
            return InteractionResult.CONSUME;
         } else {
            ItemStack extracted = storage.extractAmmo(ammoId, need, false);
            if (extracted.isEmpty()) {
               player.displayClientMessage(Component.translatable("message.tacz.ammo_storage.no_ammo_box_stock"), true);
               return InteractionResult.CONSUME;
            } else {
               ammoBox.setAmmoCount(boxStack, current + extracted.getCount());
               player.displayClientMessage(
                  Component.translatable("message.tacz.ammo_storage.picked", new Object[]{extracted.getHoverName(), extracted.getCount()}), true
               );
               player.level().playSound(null, player.blockPosition(), (SoundEvent)SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.PLAYERS, 0.8F, 1.0F);
               return InteractionResult.CONSUME;
            }
         }
      }
   }

   public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder builder) {
      BlockEntity blockEntity = (BlockEntity)builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
      ItemStack stack = new ItemStack(state.getBlock());
      if (blockEntity instanceof AmmoStorageBlockEntity storage) {
         CompoundTag tag = storage.saveWithoutMetadata(builder.getLevel().registryAccess());
         if (!tag.isEmpty()) {
            BlockItem.setBlockEntityData(stack, (BlockEntityType)ModBlocks.AMMO_STORAGE_BE.get(), tag);
         }
      }

      return Collections.singletonList(stack);
   }

   public boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
      return level.getBlockEntity(pos) instanceof AmmoStorageBlockEntity storage ? storage.getComparatorSignal() : 0;
   }

   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   public PushReaction getPistonPushReaction(BlockState state) {
      return PushReaction.DESTROY;
   }
}
