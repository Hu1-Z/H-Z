package com.railwayteam.railways.content.fuel.tank;

import com.railwayteam.railways.registry.neoforge.CRBlockEntitiesImpl;
import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.fluids.transfer.GenericItemEmptying;
import com.simibubi.create.content.fluids.transfer.GenericItemFilling;
import com.simibubi.create.foundation.advancement.AdvancementBehaviour;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.blockEntity.ComparatorUtil;
import com.simibubi.create.foundation.fluid.FluidHelper;
import com.simibubi.create.foundation.fluid.FluidHelper.FluidExchange;
import net.createmod.catnip.lang.Lang;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

public class FuelTankBlock extends Block implements IWrenchable, IBE<FuelTankBlockEntity> {
   public static final BooleanProperty TOP = BooleanProperty.create("top");
   public static final BooleanProperty BOTTOM = BooleanProperty.create("bottom");
   public static final EnumProperty<FuelTankBlock.Shape> SHAPE = EnumProperty.create("shape", FuelTankBlock.Shape.class);
   public static final SoundType SILENCED_METAL = new SoundType(
      0.1F, 1.5F, SoundEvents.METAL_BREAK, SoundEvents.METAL_STEP, SoundEvents.METAL_PLACE, SoundEvents.METAL_HIT, SoundEvents.METAL_FALL
   );

   public void setPlacedBy(Level pLevel, BlockPos pPos, BlockState pState, LivingEntity pPlacer, ItemStack pStack) {
      super.setPlacedBy(pLevel, pPos, pState, pPlacer, pStack);
      AdvancementBehaviour.setPlacedBy(pLevel, pPos, pPlacer);
   }

   public FuelTankBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(TOP, true)).setValue(BOTTOM, true))
            .setValue(SHAPE, FuelTankBlock.Shape.WINDOW)
      );
   }

   public static boolean isTank(BlockState state) {
      return state.getBlock() instanceof FuelTankBlock;
   }

   public void onPlace(BlockState state, Level world, BlockPos pos, BlockState oldState, boolean moved) {
      if (oldState.getBlock() != state.getBlock()) {
         if (!moved) {
            this.withBlockEntityDo(world, pos, FuelTankBlockEntity::updateConnectivity);
         }
      }
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{TOP, BOTTOM, SHAPE});
   }

   public int getLightEmission(BlockState state, BlockGetter world, BlockPos pos) {
      FuelTankBlockEntity tankAt = (FuelTankBlockEntity)ConnectivityHandler.partAt(this.getBlockEntityType(), world, pos);
      if (tankAt == null) {
         return 0;
      }

      FuelTankBlockEntity controllerBE = tankAt.getControllerBE();
      return controllerBE != null && controllerBE.window ? tankAt.luminosity : 0;
   }

   public InteractionResult onWrenched(BlockState state, UseOnContext context) {
      this.withBlockEntityDo(context.getLevel(), context.getClickedPos(), FuelTankBlockEntity::toggleWindows);
      return InteractionResult.SUCCESS;
   }

   public VoxelShape getBlockSupportShape(BlockState pState, BlockGetter pReader, BlockPos pPos) {
      return Shapes.block();
   }

   public ItemInteractionResult useItemOn(
      ItemStack heldItem, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult ray
   ) {
      boolean onClient = world.isClientSide;
      if (heldItem.isEmpty()) {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }

      if (!player.isCreative()) {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }

      FluidExchange exchange = null;
      FuelTankBlockEntity be = (FuelTankBlockEntity)ConnectivityHandler.partAt(this.getBlockEntityType(), world, pos);
      if (be == null) {
         return ItemInteractionResult.FAIL;
      }

      IFluidHandler fluidTank = (IFluidHandler)world.getCapability(FluidHandler.BLOCK, be.getBlockPos(), ray.getDirection());
      if (fluidTank == null) {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }

      FluidStack prevFluidInTank = fluidTank.getFluidInTank(0).copy();
      if (FluidHelper.tryEmptyItemIntoBE(world, player, hand, heldItem, be)) {
         exchange = FluidExchange.ITEM_TO_TANK;
      } else if (FluidHelper.tryFillItemFromBE(world, player, hand, heldItem, be)) {
         exchange = FluidExchange.TANK_TO_ITEM;
      }

      if (exchange == null) {
         return !GenericItemEmptying.canItemBeEmptied(world, heldItem) && !GenericItemFilling.canItemBeFilled(world, heldItem)
            ? ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
            : ItemInteractionResult.sidedSuccess(world.isClientSide);
      }

      SoundEvent soundevent = null;
      BlockState fluidState = null;
      FluidStack fluidInTank = fluidTank.getFluidInTank(0);
      if (exchange == FluidExchange.ITEM_TO_TANK) {
         Fluid fluid = fluidInTank.getFluid();
         fluidState = fluid.defaultFluidState().createLegacyBlock();
         soundevent = FluidHelper.getEmptySound(fluidInTank);
      }

      if (exchange == FluidExchange.TANK_TO_ITEM) {
         Fluid fluid = prevFluidInTank.getFluid();
         fluidState = fluid.defaultFluidState().createLegacyBlock();
         soundevent = FluidHelper.getFillSound(prevFluidInTank);
      }

      if (soundevent != null && !onClient) {
         float pitch = Mth.clamp(1.0F - 1.0F * fluidInTank.getAmount() / (FuelTankBlockEntity.getCapacityMultiplier() * 16), 0.0F, 1.0F);
         pitch /= 1.5F;
         pitch += 0.5F;
         pitch += (world.random.nextFloat() - 0.5F) / 4.0F;
         world.playSound(null, pos, soundevent, SoundSource.BLOCKS, 0.5F, pitch);
      }

      if (!fluidInTank.isFluidStackIdentical(prevFluidInTank) && be instanceof FuelTankBlockEntity) {
         FuelTankBlockEntity controllerBE = be.getControllerBE();
         if (controllerBE != null) {
            if (fluidState != null && onClient) {
               BlockParticleOption blockParticleData = new BlockParticleOption(ParticleTypes.BLOCK, fluidState);
               float level = (float)fluidInTank.getAmount() / fluidTank.getTankCapacity(0);
               boolean reversed = fluidInTank.getFluid().getFluidType().isLighterThanAir();
               if (reversed) {
                  level = 1.0F - level;
               }

               Vec3 vec = ray.getLocation();
               vec = new Vec3(vec.x, controllerBE.getBlockPos().getY() + level * (controllerBE.height - 0.5F) + 0.25F, vec.z);
               Vec3 motion = player.position().subtract(vec).scale(0.05F);
               vec = vec.add(motion);
               world.addParticle(blockParticleData, vec.x, vec.y, vec.z, motion.x, motion.y, motion.z);
               return ItemInteractionResult.sidedSuccess(true);
            }

            controllerBE.sendDataImmediately();
            controllerBE.setChanged();
         }
      }

      return ItemInteractionResult.sidedSuccess(world.isClientSide);
   }

   public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean isMoving) {
      if (state.hasBlockEntity() && (state.getBlock() != newState.getBlock() || !newState.hasBlockEntity())) {
         if (!(world.getBlockEntity(pos) instanceof FuelTankBlockEntity tankBE)) {
            return;
         }

         world.removeBlockEntity(pos);
         ConnectivityHandler.splitMulti(tankBE);
      }
   }

   public Class<FuelTankBlockEntity> getBlockEntityClass() {
      return FuelTankBlockEntity.class;
   }

   public BlockEntityType<? extends FuelTankBlockEntity> getBlockEntityType() {
      return (BlockEntityType<? extends FuelTankBlockEntity>)CRBlockEntitiesImpl.FUEL_TANK.get();
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      if (mirror == Mirror.NONE) {
         return state;
      }

      boolean x = mirror == Mirror.FRONT_BACK;
      switch ((FuelTankBlock.Shape)state.getValue(SHAPE)) {
         case WINDOW_NW:
            return (BlockState)state.setValue(SHAPE, x ? FuelTankBlock.Shape.WINDOW_NE : FuelTankBlock.Shape.WINDOW_SW);
         case WINDOW_SW:
            return (BlockState)state.setValue(SHAPE, x ? FuelTankBlock.Shape.WINDOW_SE : FuelTankBlock.Shape.WINDOW_NW);
         case WINDOW_NE:
            return (BlockState)state.setValue(SHAPE, x ? FuelTankBlock.Shape.WINDOW_NW : FuelTankBlock.Shape.WINDOW_SE);
         case WINDOW_SE:
            return (BlockState)state.setValue(SHAPE, x ? FuelTankBlock.Shape.WINDOW_SW : FuelTankBlock.Shape.WINDOW_NE);
         default:
            return state;
      }
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      for (int i = 0; i < rotation.ordinal(); i++) {
         state = this.rotateOnce(state);
      }

      return state;
   }

   private BlockState rotateOnce(BlockState state) {
      switch ((FuelTankBlock.Shape)state.getValue(SHAPE)) {
         case WINDOW_NW:
            return (BlockState)state.setValue(SHAPE, FuelTankBlock.Shape.WINDOW_NE);
         case WINDOW_SW:
            return (BlockState)state.setValue(SHAPE, FuelTankBlock.Shape.WINDOW_NW);
         case WINDOW_NE:
            return (BlockState)state.setValue(SHAPE, FuelTankBlock.Shape.WINDOW_SE);
         case WINDOW_SE:
            return (BlockState)state.setValue(SHAPE, FuelTankBlock.Shape.WINDOW_SW);
         default:
            return state;
      }
   }

   public SoundType getSoundType(BlockState state, LevelReader world, BlockPos pos, Entity entity) {
      SoundType soundType = super.getSoundType(state, world, pos, entity);
      return entity != null && entity.getPersistentData().contains("SilenceTankSound") ? SILENCED_METAL : soundType;
   }

   public boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   public int getAnalogOutputSignal(BlockState blockState, Level worldIn, BlockPos pos) {
      return this.getBlockEntityOptional(worldIn, pos)
         .map(FuelTankBlockEntity::getControllerBE)
         .map(be -> ComparatorUtil.fractionToRedstoneLevel(be.getFillState()))
         .orElse(0);
   }

   public enum Shape implements StringRepresentable {
      PLAIN,
      WINDOW,
      WINDOW_NW,
      WINDOW_SW,
      WINDOW_NE,
      WINDOW_SE;

      public String getSerializedName() {
         return Lang.asId(this.name());
      }
   }
}
