package com.railwayteam.railways.content.custom_tracks.generic_crossing;

import com.mojang.blaze3d.vertex.PoseStack;
import com.railwayteam.railways.registry.CRBlockEntities;
import com.railwayteam.railways.registry.CRTrackMaterials;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllShapes;
import com.simibubi.create.api.schematic.requirement.SpecialBlockItemRequirement;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.content.schematics.requirement.ItemRequirement.ItemUseType;
import com.simibubi.create.content.trains.graph.TrackNodeLocation;
import com.simibubi.create.content.trains.graph.TrackNodeLocation.DiscoveredLocation;
import com.simibubi.create.content.trains.track.BezierTrackPointLocation;
import com.simibubi.create.content.trains.track.ITrackBlock;
import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.content.trains.track.TrackMaterial;
import com.simibubi.create.content.trains.track.TrackPropagator;
import com.simibubi.create.content.trains.track.TrackShape;
import com.simibubi.create.content.trains.track.TrackTargetingBehaviour.RenderedTrackOverlayType;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.block.ProperWaterloggedBlock;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.transform.Affine;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import javax.annotation.ParametersAreNonnullByDefault;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.ticks.LevelTickAccess;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class GenericCrossingBlock
   extends Block
   implements IBE<GenericCrossingBlockEntity>,
   ITrackBlock,
   IWrenchable,
   SpecialBlockItemRequirement,
   ProperWaterloggedBlock {
   public static final EnumProperty<TrackShape> SHAPE = TrackBlock.SHAPE;

   public GenericCrossingBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)this.defaultBlockState().setValue(SHAPE, TrackShape.CR_O)).setValue(WATERLOGGED, false));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{SHAPE, WATERLOGGED});
   }

   public FluidState getFluidState(BlockState state) {
      return this.fluidState(state);
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return this.withWater(super.getStateForPlacement(context), context);
   }

   public BlockState updateShape(
      BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos currentPos, BlockPos neighborPos
   ) {
      this.updateWater(level, state, currentPos);
      return state;
   }

   public Vec3 getUpNormal(BlockGetter world, BlockPos pos, BlockState state) {
      return ((TrackShape)state.getValue(SHAPE)).getNormal();
   }

   public List<Vec3> getTrackAxes(BlockGetter world, BlockPos pos, BlockState state) {
      return ((TrackShape)state.getValue(SHAPE)).getAxes();
   }

   public Vec3 getCurveStart(BlockGetter world, BlockPos pos, BlockState state, Vec3 axis) {
      boolean vertical = axis.y != 0.0;
      return VecHelper.getCenterOf(pos).add(0.0, vertical ? 0.0F : -0.5F, 0.0).add(axis.scale(0.5));
   }

   public BlockState getBogeyAnchor(BlockGetter world, BlockPos pos, BlockState state) {
      return Blocks.AIR.defaultBlockState();
   }

   public boolean trackEquals(BlockState state1, BlockState state2) {
      return false;
   }

   @OnlyIn(Dist.CLIENT)
   public <Self extends Affine<Self>> PartialModel prepareTrackOverlay(
      Affine<Self> affine,
      BlockGetter blockGetter,
      BlockPos blockPos,
      BlockState blockState,
      BezierTrackPointLocation bezierTrackPointLocation,
      AxisDirection axisDirection,
      RenderedTrackOverlayType renderedTrackOverlayType
   ) {
      return ((TrackBlock)AllBlocks.TRACK.get())
         .prepareTrackOverlay(affine, blockGetter, blockPos, blockState, bezierTrackPointLocation, axisDirection, renderedTrackOverlayType);
   }

   @OnlyIn(Dist.CLIENT)
   public PartialModel prepareAssemblyOverlay(BlockGetter world, BlockPos pos, BlockState state, Direction direction, PoseStack ms) {
      return ((TrackBlock)AllBlocks.TRACK.get()).prepareAssemblyOverlay(world, pos, state, direction, ms);
   }

   public TrackMaterial getMaterial() {
      return CRTrackMaterials.PHANTOM;
   }

   public InteractionResult onWrenched(BlockState state, UseOnContext context) {
      return InteractionResult.SUCCESS;
   }

   public ItemRequirement getRequiredItems(BlockState state, BlockEntity be) {
      List<ItemStack> stacks = new ArrayList<>();
      return new ItemRequirement(ItemUseType.CONSUME, stacks);
   }

   public Class<GenericCrossingBlockEntity> getBlockEntityClass() {
      return GenericCrossingBlockEntity.class;
   }

   public BlockEntityType<? extends GenericCrossingBlockEntity> getBlockEntityType() {
      return (BlockEntityType<? extends GenericCrossingBlockEntity>)CRBlockEntities.GENERIC_CROSSING.get();
   }

   public VoxelShape getShape(BlockState state, BlockGetter p_60556_, BlockPos p_60557_, CollisionContext p_60558_) {
      return this.getFullShape(state);
   }

   public VoxelShape getInteractionShape(BlockState state, BlockGetter pLevel, BlockPos pPos) {
      return this.getFullShape(state);
   }

   private VoxelShape getFullShape(BlockState state) {
      switch ((TrackShape)state.getValue(SHAPE)) {
         case AE:
            return AllShapes.TRACK_ASC.get(Direction.EAST);
         case AW:
            return AllShapes.TRACK_ASC.get(Direction.WEST);
         case AN:
            return AllShapes.TRACK_ASC.get(Direction.NORTH);
         case AS:
            return AllShapes.TRACK_ASC.get(Direction.SOUTH);
         case CR_D:
            return AllShapes.TRACK_CROSS_DIAG;
         case CR_NDX:
            return AllShapes.TRACK_CROSS_ORTHO_DIAG.get(Direction.SOUTH);
         case CR_NDZ:
            return AllShapes.TRACK_CROSS_DIAG_ORTHO.get(Direction.SOUTH);
         case CR_O:
            return AllShapes.TRACK_CROSS;
         case CR_PDX:
            return AllShapes.TRACK_CROSS_DIAG_ORTHO.get(Direction.EAST);
         case CR_PDZ:
            return AllShapes.TRACK_CROSS_ORTHO_DIAG.get(Direction.EAST);
         case ND:
            return AllShapes.TRACK_DIAG.get(Direction.SOUTH);
         case PD:
            return AllShapes.TRACK_DIAG.get(Direction.EAST);
         case XO:
            return AllShapes.TRACK_ORTHO.get(Direction.EAST);
         case ZO:
            return AllShapes.TRACK_ORTHO.get(Direction.SOUTH);
         case TE:
            return AllShapes.TRACK_ORTHO_LONG.get(Direction.EAST);
         case TW:
            return AllShapes.TRACK_ORTHO_LONG.get(Direction.WEST);
         case TS:
            return AllShapes.TRACK_ORTHO_LONG.get(Direction.SOUTH);
         case TN:
            return AllShapes.TRACK_ORTHO_LONG.get(Direction.NORTH);
         case NONE:
         default:
            return AllShapes.TRACK_FALLBACK;
      }
   }

   public VoxelShape getCollisionShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
      return switch ((TrackShape)pState.getValue(SHAPE)) {
         case AE, AW, AN, AS -> Shapes.empty();
         default -> AllShapes.TRACK_COLLISION;
      };
   }

   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource p_60465_) {
      TrackPropagator.onRailAdded(level, pos, state);
   }

   public void onPlace(BlockState pState, Level pLevel, BlockPos pPos, BlockState pOldState, boolean pIsMoving) {
      if (pOldState.getBlock() != this) {
         if (!pLevel.isClientSide) {
            LevelTickAccess<Block> blockTicks = pLevel.getBlockTicks();
            if (!blockTicks.hasScheduledTick(pPos, this)) {
               pLevel.scheduleTick(pPos, this, 1);
            }
         }
      }
   }

   public Collection<DiscoveredLocation> getConnected(BlockGetter worldIn, BlockPos pos, BlockState state, boolean linear, TrackNodeLocation connectedTo) {
      BlockGetter world = (BlockGetter)(connectedTo != null && worldIn instanceof ServerLevel sl ? sl.getServer().getLevel(connectedTo.dimension) : worldIn);
      Collection<DiscoveredLocation> list;
      if (this.getTrackAxes(world, pos, state).size() > 1) {
         Vec3 center = Vec3.atBottomCenterOf(pos).add(0.0, this.getElevationAtCenter(world, pos, state), 0.0);
         TrackShape shape = (TrackShape)state.getValue(TrackBlock.SHAPE);
         list = new ArrayList<>();

         for (Vec3 axis : this.getTrackAxes(world, pos, state)) {
            for (boolean fromCenter : Iterate.trueAndFalse) {
               ITrackBlock.addToListIfConnected(
                  connectedTo,
                  list,
                  (d, b) -> axis.scale(b ? 0.0 : (fromCenter ? -d : d)).add(center),
                  b -> shape.getNormal(),
                  b -> world instanceof Level l ? l.dimension() : Level.OVERWORLD,
                  v -> 0,
                  axis,
                  null,
                  (b, v) -> ITrackBlock.getMaterialSimple(world, v)
               );
            }
         }
      } else {
         list = super.getConnected(world, pos, state, linear, connectedTo);
      }

      return list;
   }

   public BlockState playerWillDestroy(Level pLevel, BlockPos pPos, BlockState pState, Player pPlayer) {
      super.playerWillDestroy(pLevel, pPos, pState, pPlayer);
      if (pLevel.isClientSide()) {
         return pState;
      }

      if (!pPlayer.isCreative()) {
         return pState;
      }

      this.withBlockEntityDo(pLevel, pPos, be -> be.cancelDrops = true);
      return pState;
   }

   public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
      Player player = context.getPlayer();
      Level level = context.getLevel();
      if (!level.isClientSide && level.getBlockEntity(context.getClickedPos()) instanceof GenericCrossingBlockEntity crossingBE) {
         crossingBE.cancelDrops = true;
         if (!player.isCreative()) {
            Item a = crossingBE.getPrimary().getBlock().asItem();
            Item b = crossingBE.getSecondary().getBlock().asItem();
            player.getInventory().placeItemBackInInventory(new ItemStack(a));
            player.getInventory().placeItemBackInInventory(new ItemStack(b));
         }
      }

      return super.onSneakWrenched(state, context);
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      if (!state.is(newState.getBlock())) {
         if (level.getBlockEntity(pos) instanceof GenericCrossingBlockEntity crossingBE && !crossingBE.cancelDrops) {
            Item a = crossingBE.getPrimary().getBlock().asItem();
            Item b = crossingBE.getSecondary().getBlock().asItem();
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), new ItemStack(a));
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), new ItemStack(b));
         }

         TrackPropagator.onRailRemoved(level, pos, state);
         super.onRemove(state, level, pos, newState, isMoving);
      }
   }
}
