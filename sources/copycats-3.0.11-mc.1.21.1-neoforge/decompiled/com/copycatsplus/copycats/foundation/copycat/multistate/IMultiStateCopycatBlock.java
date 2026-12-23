package com.copycatsplus.copycats.foundation.copycat.multistate;

import com.copycatsplus.copycats.CCKeys;
import com.copycatsplus.copycats.compat.AthenaCompat;
import com.copycatsplus.copycats.compat.Mods;
import com.copycatsplus.copycats.foundation.copycat.CopycatExternalContext;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.IStateType;
import com.copycatsplus.copycats.foundation.copycat.StateType;
import com.copycatsplus.copycats.foundation.copycat.model.ScaledBlockAndTintGetter;
import com.copycatsplus.copycats.network.CCPackets;
import com.copycatsplus.copycats.network.FillCopycatPacket;
import com.copycatsplus.copycats.utility.BlockEntityUtils;
import com.copycatsplus.copycats.utility.BlockFaceUtils;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.equipment.wrench.WrenchItem;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.content.schematics.requirement.ItemRequirement.ItemUseType;
import com.simibubi.create.content.schematics.requirement.ItemRequirement.StackRequirement;
import java.util.Optional;
import java.util.Set;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.common.Tags.Items;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public interface IMultiStateCopycatBlock extends ICopycatBlock, IStateType {
   @Override
   default StateType stateType() {
      return StateType.MULTI;
   }

   @Nullable
   default IMultiStateCopycatBlockEntity getCopycatBlockEntity(BlockGetter worldIn, BlockPos pos) {
      BlockEntity blockEntity = worldIn.getBlockEntity(pos);
      if (blockEntity == null) {
         return null;
      } else {
         return blockEntity instanceof IMultiStateCopycatBlockEntity copycatBE ? copycatBE : null;
      }
   }

   String defaultProperty();

   Vec3i vectorScale(BlockState var1);

   Set<String> storageProperties();

   int getColorIndex(String var1);

   boolean partExists(BlockState var1, String var2);

   Vec3i getVectorFromProperty(BlockState var1, String var2);

   String getPropertyFromInteraction(BlockState var1, BlockGetter var2, Vec3i var3, BlockPos var4, Direction var5, Vec3 var6);

   default String getPropertyFromInteraction(BlockState state, BlockGetter level, BlockPos pos, Vec3 hitVec, Direction face, boolean targetingSolid) {
      if (targetingSolid) {
         hitVec = hitVec.subtract(Vec3.atLowerCornerOf(face.getNormal()).scale(0.05));
      } else {
         hitVec = hitVec.add(Vec3.atLowerCornerOf(face.getNormal()).scale(0.05));
      }

      hitVec = hitVec.add(-pos.getX(), -pos.getY(), -pos.getZ());
      Vec3 unscaledHit = hitVec;
      Vec3i scale = this.vectorScale(state);
      hitVec = hitVec.multiply(scale.getX(), scale.getY(), scale.getZ());
      BlockPos location = new BlockPos((int)hitVec.x(), (int)hitVec.y(), (int)hitVec.z());
      return this.getPropertyFromInteraction(state, level, location, pos, face, unscaledHit);
   }

   default String getPropertyFromInteraction(BlockState state, BlockGetter level, BlockPos pos, BlockHitResult hit, boolean targetingSolid) {
      Vec3 hitVec = hit.getLocation();
      return this.getPropertyFromInteraction(state, level, pos, hitVec, hit.getDirection(), targetingSolid);
   }

   default String getPropertyFromRender(String renderingProperty, BlockState state, BlockGetter level, Vec3i vector, BlockPos blockPos) {
      Vec3i scale = this.vectorScale(state);
      return this.getPropertyFromInteraction(
         state, level, vector, blockPos, Direction.UP, Vec3.atLowerCornerOf(vector).multiply(1.0 / scale.getX(), 1.0 / scale.getY(), 1.0 / scale.getZ())
      );
   }

   @Override
   default InteractionResult toggleCT(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      if (player.isShiftKeyDown()) {
         if (!this.canToggleCT(state, level, pos)) {
            return InteractionResult.PASS;
         }

         String property = this.getPropertyFromInteraction(state, level, pos, hitResult, true);
         IMultiStateCopycatBlockEntity be = this.getCopycatBlockEntity(level, pos);
         if (be == null) {
            return InteractionResult.PASS;
         }

         be.setEnableCT(property, !be.getMaterialItemStorage().getMaterialItem(property).enableCT());
         BlockEntityUtils.redraw((BlockEntity)be);
         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }

   @Override
   default InteractionResult onWrenched(BlockState state, UseOnContext context) {
      IMultiStateCopycatBlockEntity copycatBE = this.getCopycatBlockEntity(context.getLevel(), context.getClickedPos());
      if (copycatBE == null) {
         return InteractionResult.PASS;
      }

      String property = this.getPropertyFromInteraction(
         state, context.getLevel(), context.getClickedPos(), context.getClickLocation(), context.getClickedFace(), true
      );
      if (!this.partExists(state, property)) {
         return InteractionResult.PASS;
      }

      MaterialItemStorage.MaterialItem material = copycatBE.getMaterialItemStorage().getMaterialItem(property);
      ItemStack consumedItem = material.consumedItem();
      if (!consumedItem.isEmpty()) {
         for (String prop : copycatBE.getMaterialItemStorage().getAllProperties()) {
            if (!prop.equals(property)) {
               MaterialItemStorage.MaterialItem materialItem = copycatBE.getMaterialItemStorage().getMaterialItem(prop);
               if (materialItem.material().getBlock().equals(material.material().getBlock()) && materialItem.consumedItem().isEmpty()) {
                  copycatBE.setConsumedItem(prop, consumedItem);
                  consumedItem = ItemStack.EMPTY;
                  break;
               }
            }
         }
      }

      if (!copycatBE.getMaterialItemStorage().hasCustomMaterial(property)) {
         return InteractionResult.PASS;
      }

      Player player = context.getPlayer();
      if (!player.isCreative()) {
         player.getInventory().placeItemBackInInventory(consumedItem);
      }

      context.getLevel().levelEvent(2001, context.getClickedPos(), Block.getId(material.material()));
      copycatBE.setMaterial(property, AllBlocks.COPYCAT_BASE.getDefaultState());
      copycatBE.setConsumedItem(property, ItemStack.EMPTY);
      return InteractionResult.SUCCESS;
   }

   @Nullable
   default BlockState getAcceptedBlockState(String property, Level pLevel, BlockPos pPos, ItemStack item, Direction face) {
      return this.getAcceptedBlockState(pLevel, pPos, item, face);
   }

   @Override
   default ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      if (stack.is(Items.TOOLS_WRENCH)) {
         InteractionResult result = ((WrenchItem)AllItems.WRENCH.get()).useOn(new UseOnContext(player, hand, hitResult));
         if (result.indicateItemUse()) {
            player.swing(hand);
         }

         if (result.consumesAction()) {
            return ItemInteractionResult.CONSUME;
         }
      }

      if (player != null && player.mayBuild()) {
         String property = this.getPropertyFromInteraction(state, level, pos, hitResult, true);
         Direction face = hitResult.getDirection();
         BlockState material = this.getAcceptedBlockState(property, level, pos, stack, face);
         if (material != null) {
            material = this.prepareMaterial(level, pos, state, player, hand, hitResult, material);
         }

         if (material == null) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
         }

         IMultiStateCopycatBlockEntity copycatBE = this.getCopycatBlockEntity(level, pos);
         if (copycatBE == null) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
         }

         if (!this.partExists(state, property)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
         }

         if (!copycatBE.getMaterialItemStorage().getMaterialItem(property).material().is(material.getBlock())) {
            if (copycatBE.getMaterialItemStorage().hasCustomMaterial(property)) {
               return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }

            if (level.isClientSide()) {
               if (CCKeys.FILL_COPYCAT.isPressed()) {
                  this.fillEmptyParts(level, pos, state, material);
                  CCPackets.network().sendToServer(new FillCopycatPacket(pos, material, property));
               }

               return ItemInteractionResult.SUCCESS;
            } else {
               boolean freeToApply = copycatBE.getMaterialItemStorage().getAllConsumedItems().stream().anyMatch(s -> s.getItem() == stack.getItem());
               copycatBE.setMaterial(property, material);
               if (!freeToApply) {
                  copycatBE.setConsumedItem(property, stack);
               }

               copycatBE.getLevel().playSound(null, copycatBE.getBlockPos(), material.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1.0F, 0.75F);
               if (player.isCreative()) {
                  return ItemInteractionResult.SUCCESS;
               }

               if (!freeToApply) {
                  stack.shrink(1);
               }

               if (stack.isEmpty()) {
                  player.setItemInHand(hand, ItemStack.EMPTY);
               }

               return ItemInteractionResult.SUCCESS;
            }
         } else {
            if (!copycatBE.cycleMaterial(property)) {
               return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }

            copycatBE.getLevel().playSound(null, copycatBE.getBlockPos(), SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.75F, 0.95F);
            return ItemInteractionResult.SUCCESS;
         }
      } else {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }
   }

   @Override
   default void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
      if (placer != null) {
         ItemStack offhandItem = placer.getItemInHand(InteractionHand.OFF_HAND);
         BlockState appliedState = this.getAcceptedBlockState(level, pos, offhandItem, Direction.orderedByNearest(placer)[0]);
         if (appliedState != null) {
            IMultiStateCopycatBlockEntity copycatBE = this.getCopycatBlockEntity(level, pos);
            if (copycatBE != null) {
               for (String property : this.storageProperties()) {
                  if (this.partExists(state, property) && !copycatBE.getMaterialItemStorage().hasCustomMaterial(property)) {
                     boolean freeToApply = copycatBE.getMaterialItemStorage()
                        .getAllConsumedItems()
                        .stream()
                        .anyMatch(s -> s.getItem() == offhandItem.getItem());
                     copycatBE.setMaterial(property, appliedState);
                     if (!freeToApply) {
                        copycatBE.setConsumedItem(property, offhandItem);
                     }

                     if (!(placer instanceof Player player && player.isCreative())) {
                        if (!freeToApply) {
                           offhandItem.shrink(1);
                        }

                        if (offhandItem.isEmpty()) {
                           placer.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
                           break;
                        }
                     }
                  }
               }

               BlockEntityUtils.redraw((BlockEntity)copycatBE);
            }
         }
      }
   }

   @Override
   default void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving, ICopycatBlock.OnRemoveHandler handler) {
      if (state.hasBlockEntity() && state.getBlock() != newState.getBlock()) {
         if (!isMoving) {
            IMultiStateCopycatBlockEntity copycatBE = this.getCopycatBlockEntity(level, pos);
            if (copycatBE != null) {
               copycatBE.getMaterialItemStorage().getAllConsumedItems().forEach(stack -> Block.popResource(level, pos, stack));
            }
         }

         handler.handle(state, level, pos, newState, isMoving);
         level.removeBlockEntity(pos);
      }
   }

   @Override
   default BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
      if (player.isCreative()) {
         IMultiStateCopycatBlockEntity copycatBE = this.getCopycatBlockEntity(level, pos);
         if (copycatBE != null) {
            copycatBE.getMaterialItemStorage()
               .getAllProperties()
               .forEach(key -> copycatBE.getMaterialItemStorage().getMaterialItem(key).setConsumedItem(ItemStack.EMPTY));
         }
      }

      return state;
   }

   default void fillEmptyParts(Level level, BlockPos pos, BlockState state, BlockState material) {
      IMultiStateCopycatBlockEntity copycatBE = this.getCopycatBlockEntity(level, pos);
      if (copycatBE != null) {
         for (String property : copycatBE.getMaterialItemStorage().getAllProperties()) {
            if (!copycatBE.getMaterialItemStorage().hasCustomMaterial(property) && this.partExists(state, property)) {
               copycatBE.setMaterial(property, material);
            }
         }
      }
   }

   static BlockState getAppearance(
      IMultiStateCopycatBlock block,
      BlockState state,
      BlockAndTintGetter level,
      BlockPos pos,
      Direction side,
      @Nullable BlockState queryState,
      @Nullable BlockPos queryPos
   ) {
      BlockAndTintGetter reader = Mods.ATHENA.<BlockAndTintGetter>runIfInstalled(() -> () -> AthenaCompat.unwrapAthenaGetter(level)).orElse(level);
      if (reader instanceof ScaledBlockAndTintGetter scaledLevel && state.getBlock() instanceof IMultiStateCopycatBlock) {
         CopycatExternalContext.setPropertyForAppearance(scaledLevel.getPropertyForRender(state, pos));
      } else {
         CopycatExternalContext.setPropertyForAppearance(block.defaultProperty());
      }

      if (block.isIgnoredConnectivitySide(reader, state, side, pos, queryPos, queryState)) {
         return state;
      }

      String property = CopycatExternalContext.getPropertyForAppearance();
      if (property == null) {
         property = block.defaultProperty();
      }

      BlockState material = getMaterial(reader, pos, property);
      return material.is(Blocks.AIR) ? AllBlocks.COPYCAT_BASE.getDefaultState() : material;
   }

   VoxelShape getPartialFaceShape(BlockGetter var1, BlockState var2, String var3, Direction var4);

   static BlockState getMaterial(BlockGetter reader, BlockPos targetPos, String property) {
      return reader.getBlockEntity(targetPos) instanceof IMultiStateCopycatBlockEntity cbe && cbe.getMaterialItemStorage().getMaterialItem(property) != null
         ? cbe.getMaterialItemStorage().getMaterialItem(property).material()
         : Blocks.AIR.defaultBlockState();
   }

   void transformStorage(BlockState var1, IMultiStateCopycatBlockEntity var2, StructureTransform var3);

   static ItemRequirement getRequiredItemsForParts(BlockState state, BooleanProperty... property) {
      int count = 0;

      for (BooleanProperty part : property) {
         if ((Boolean)state.getValue(part)) {
            count++;
         }
      }

      return count == 0
         ? ItemRequirement.NONE
         : new ItemRequirement(
            IntStream.range(0, count).mapToObj($ -> new StackRequirement(new ItemStack(state.getBlock().asItem()), ItemUseType.CONSUME)).toList()
         );
   }

   default boolean canConnectTexturesToward(String property, BlockAndTintGetter reader, BlockPos fromPos, BlockPos toPos, BlockState state) {
      return this.canConnectTexturesToward(reader, fromPos, toPos, state);
   }

   @Override
   default boolean canOcclude(BlockGetter level, BlockState state, BlockPos pos) {
      return level instanceof ScaledBlockAndTintGetter scaledWorld ? this.canOcclude(scaledWorld.getPropertyForRender(state, pos), level, state, pos) : false;
   }

   default boolean canOcclude(String property, BlockGetter level, BlockState state, BlockPos pos) {
      BlockState material = getMaterial(level, pos, property);
      return AllBlocks.COPYCAT_BASE.has(material) ? false : material.canOcclude();
   }

   @Override
   default Optional<Boolean> shapeCanOccludeNeighbor(BlockGetter level, BlockPos pos, BlockState state, BlockPos neighborPos, Direction dir) {
      BlockState neighborState = level.getBlockState(neighborPos);
      return Optional.of(BlockFaceUtils.canOcclude(level, neighborState, neighborPos, state, pos, dir.getOpposite()));
   }

   @OnlyIn(Dist.CLIENT)
   static BlockColor wrappedColor() {
      return new IMultiStateCopycatBlock.WrappedBlockColor();
   }

   @OnlyIn(Dist.CLIENT)
   class WrappedBlockColor implements BlockColor {
      public int getColor(BlockState pState, @Nullable BlockAndTintGetter pLevel, @Nullable BlockPos pPos, int pTintIndex) {
         if (pLevel != null && pPos != null) {
            String renderingProperty = CopycatExternalContext.getPropertyForBlockColor();
            if (renderingProperty != null) {
               return Minecraft.getInstance()
                  .getBlockColors()
                  .getColor(IMultiStateCopycatBlock.getMaterial(pLevel, pPos, renderingProperty), pLevel, pPos, pTintIndex);
            }

            int tint = Minecraft.getInstance().getBlockColors().getColor(ICopycatBlock.getMaterial(pLevel, pPos), pLevel, pPos, pTintIndex);
            if (tint == -1 && pLevel.getBlockEntity(pPos) instanceof IMultiStateCopycatBlockEntity mscb) {
               for (String property : mscb.getMaterialItemStorage().getAllProperties()) {
                  int anyTint = Minecraft.getInstance()
                     .getBlockColors()
                     .getColor(IMultiStateCopycatBlock.getMaterial(pLevel, pPos, property), pLevel, pPos, pTintIndex);
                  if (anyTint != -1) {
                     return anyTint;
                  }
               }
            }

            return tint;
         } else {
            return GrassColor.get(0.5, 1.0);
         }
      }
   }
}
