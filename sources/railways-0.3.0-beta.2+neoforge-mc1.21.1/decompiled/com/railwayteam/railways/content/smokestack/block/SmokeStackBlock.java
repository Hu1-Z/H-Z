package com.railwayteam.railways.content.smokestack.block;

import com.railwayteam.railways.content.smokestack.RotationType;
import com.railwayteam.railways.content.smokestack.SmokeEmissionParams;
import com.railwayteam.railways.content.smokestack.SmokestackStyle;
import com.railwayteam.railways.content.smokestack.block.be.SmokeStackBlockEntity;
import com.railwayteam.railways.registry.CRBlockEntities;
import com.railwayteam.railways.util.ShapeWrapper;
import com.simibubi.create.foundation.block.IBE;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class SmokeStackBlock extends AbstractSmokeStackBlock<SmokeStackBlockEntity> {
   public static final EnumProperty<SmokestackStyle> STYLE = EnumProperty.create("style", SmokestackStyle.class);
   public final SmokeEmissionParams emissionParams;
   public final RotationType rotationType;
   public final boolean createsStationarySmoke;
   private static final ThreadLocal<RotationType> definitionRotationType = new ThreadLocal<>();

   private static Properties setDefinitionRotationType(Properties properties, RotationType rotationType) {
      definitionRotationType.set(rotationType);
      return properties;
   }

   public SmokeStackBlock(
      Properties properties, RotationType rotationType, SmokeEmissionParams emissionParams, ShapeWrapper shape, boolean createsStationarySmoke
   ) {
      super(setDefinitionRotationType(properties, rotationType), shape);
      definitionRotationType.remove();
      this.rotationType = rotationType;
      this.emissionParams = emissionParams;
      this.createsStationarySmoke = createsStationarySmoke;
      this.registerDefaultState(this.makeDefaultState());
   }

   protected RotationType getConstructSafeRotationType() {
      return this.rotationType != null ? this.rotationType : definitionRotationType.get();
   }

   @Override
   protected BlockState makeDefaultState() {
      return (BlockState)super.makeDefaultState().setValue(STYLE, SmokestackStyle.STEEL);
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder.add(new Property[]{STYLE}));
      this.getConstructSafeRotationType().createBlockStateDefinition(builder);
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState state = super.getStateForPlacement(context);
      return state == null ? null : this.rotationType.getStateForPlacement(context, state);
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      return this.rotationType.rotate(state, rotation);
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return this.rotationType.mirror(state, mirror);
   }

   @Override
   public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
      return this.rotationType.getShape(pState, this.shape);
   }

   @Override
   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit
   ) {
      if (stack.getItem() instanceof DyeItem dyeItem) {
         DyeColor color = dyeItem.getDyeColor();
         this.withBlockEntityDo(pLevel, pPos, te -> te.setColor(color));
         if (!pPlayer.isCreative()) {
            stack.shrink(1);
         }

         return ItemInteractionResult.sidedSuccess(pLevel.isClientSide);
      } else if (stack.is(ItemTags.SOUL_FIRE_BASE_BLOCKS)) {
         this.withBlockEntityDo(pLevel, pPos, te -> te.setSoul(true));
         if (!pPlayer.isCreative()) {
            stack.shrink(1);
         }

         return ItemInteractionResult.sidedSuccess(pLevel.isClientSide);
      } else if (pPlayer.isShiftKeyDown()) {
         this.withBlockEntityDo(pLevel, pPos, te -> {
            te.setSoul(false);
            te.setColor(null);
         });
         return ItemInteractionResult.sidedSuccess(pLevel.isClientSide);
      } else {
         return super.useItemOn(stack, pState, pLevel, pPos, pPlayer, pHand, pHit);
      }
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
      IBE.onRemove(state, level, pos, newState);
   }

   public Class<SmokeStackBlockEntity> getBlockEntityClass() {
      return SmokeStackBlockEntity.class;
   }

   public BlockEntityType<? extends SmokeStackBlockEntity> getBlockEntityType() {
      return (BlockEntityType<? extends SmokeStackBlockEntity>)CRBlockEntities.SMOKE_STACK.get();
   }

   public BlockState getRotatedBlockState(BlockState originalState, Direction targetedFace) {
      if (targetedFace.getAxis() != Axis.Y) {
         targetedFace = Direction.UP;
      }

      return super.getRotatedBlockState(originalState, targetedFace);
   }
}
