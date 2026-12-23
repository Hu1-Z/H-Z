package net.mehvahdjukaar.supplementaries.common.block.blocks;

import com.mojang.serialization.MapCodec;
import java.util.EnumMap;
import java.util.List;
import java.util.Optional;
import net.mehvahdjukaar.moonlight.api.block.IAnalogRotatable;
import net.mehvahdjukaar.moonlight.api.block.ILightable;
import net.mehvahdjukaar.moonlight.api.block.IRotatable;
import net.mehvahdjukaar.moonlight.api.block.ILightable.FireSoundType;
import net.mehvahdjukaar.moonlight.api.client.util.RotHlpr;
import net.mehvahdjukaar.moonlight.api.misc.TileOrEntityTarget;
import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.moonlight.api.util.math.MthUtils;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.tiles.CannonBlockTile;
import net.mehvahdjukaar.supplementaries.common.network.ClientBoundControlCannonPacket;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class CannonBlock extends DirectionalBlock implements EntityBlock, ILightable, IRotatable, IAnalogRotatable {
   public static final int MAX_POWER_LEVELS = 4;
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   public static final EnumProperty<Rotation> ROTATE_TILE = ModBlockProperties.ROTATE_TILE;
   public static final MapCodec<CannonBlock> CODEC = simpleCodec(CannonBlock::new);
   protected static final EnumMap<Direction, VoxelShape> SHAPES = MthUtils.getAllRotatedVoxelShapes(Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 2.0));

   public CannonBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.UP)).setValue(ROTATE_TILE, Rotation.NONE))
            .setValue(POWERED, false)
      );
   }

   protected MapCodec<? extends DirectionalBlock> codec() {
      return CODEC;
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
      super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
      if (MiscUtils.showsHints(tooltipFlag)) {
         tooltipComponents.add(Component.translatable("message.supplementaries.cannon").withStyle(ChatFormatting.GRAY).withStyle(ChatFormatting.ITALIC));
      }
   }

   @Nullable
   public MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
      return level.getBlockEntity(pos) instanceof CannonBlockTile tile ? tile : null;
   }

   public boolean canBeReplaced(BlockState state, Fluid fluid) {
      return false;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{FACING, POWERED, ROTATE_TILE});
   }

   public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
      return state.getFluidState().isEmpty();
   }

   public float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
      return 1.0F;
   }

   public boolean isSignalSource(BlockState state) {
      return true;
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return (BlockState)((BlockState)this.defaultBlockState().setValue(FACING, context.getClickedFace()))
         .setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
   }

   public BlockState rotate(BlockState state, Rotation rot) {
      return (BlockState)((BlockState)state.setValue(FACING, rot.rotate((Direction)state.getValue(FACING))))
         .setValue(ROTATE_TILE, ((Rotation)state.getValue(ROTATE_TILE)).getRotated(rot));
   }

   public BlockState mirror(BlockState state, Mirror mirrorIn) {
      return state.rotate(mirrorIn.getRotation((Direction)state.getValue(FACING)));
   }

   public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
      super.setPlacedBy(level, pos, state, placer, stack);
      if (placer != null && level.getBlockEntity(pos) instanceof CannonBlockTile cannon) {
         Direction[] nearest = Direction.orderedByNearest(placer);
         Direction dir = nearest[0].getOpposite();
         Direction myDir = (Direction)state.getValue(FACING);
         if (dir == myDir) {
            dir = nearest[1].getOpposite();
         }

         cannon.setWorldOrientation(new Quaternionf(RotHlpr.rot(dir)));
         cannon.snapToWantedRotationInstantly();
      }
   }

   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
      if (!level.isClientSide) {
         boolean wasPowered = (Boolean)state.getValue(POWERED);
         if (wasPowered != level.hasNeighborSignal(pos)) {
            level.setBlock(pos, (BlockState)state.cycle(POWERED), 2);
            if (!wasPowered && level.getBlockEntity(pos) instanceof CannonBlockTile tile) {
               tile.ignite(null);
            }
         }
      }
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new CannonBlockTile(pos, state);
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, BlockState pState, BlockEntityType<T> pBlockEntityType) {
      return Utils.getTicker(pBlockEntityType, ModRegistry.CANNON_TILE.get(), (l, p, s, tile) -> tile.tick());
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      ItemInteractionResult r = this.lightableInteractWithPlayerItem(state, level, pos, player, hand, stack);
      if (r.consumesAction()) {
         return r;
      }

      if (level.getBlockEntity(pos) instanceof CannonBlockTile tile) {
         if (stack.isEmpty() && player.isSecondaryUseActive() && tile.canMount(player) && tile.isOnMuzzle(hitResult.getLocation())) {
            if (player instanceof ServerPlayer sp) {
               tile.mount(player);
               tile.setCurrentUser(player.getUUID());
               NetworkHelper.sendToClientPlayer(sp, new ClientBoundControlCannonPacket(TileOrEntityTarget.of(tile)));
            }

            return ItemInteractionResult.sidedSuccess(level.isClientSide());
         } else {
            if (player instanceof ServerPlayer sp) {
               if (player.isSecondaryUseActive()) {
                  if (tile.canBeUsedBy(pos, player)) {
                     tile.setCurrentUser(player.getUUID());
                     NetworkHelper.sendToClientPlayer(sp, new ClientBoundControlCannonPacket(TileOrEntityTarget.of(tile)));
                  }
               } else {
                  Utils.openGuiIfPossible(tile, sp, stack, hitResult.getDirection(), hitResult.getLocation());
               }
            }

            return ItemInteractionResult.sidedSuccess(level.isClientSide());
         }
      } else {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      Containers.dropContentsOnDestroy(state, newState, level, pos);
      super.onRemove(state, level, pos, newState, isMoving);
   }

   public boolean isLitUp(BlockState state, BlockGetter level, BlockPos pos) {
      return level.getBlockEntity(pos) instanceof CannonBlockTile tile ? tile.isFiring() : false;
   }

   public boolean tryLightUp(@Nullable Entity player, BlockState state, BlockPos pos, LevelAccessor world, FireSoundType fireSourceType) {
      return world.getBlockEntity(pos) instanceof CannonBlockTile tile && !tile.readyToFire()
         ? false
         : super.tryLightUp(player, state, pos, world, fireSourceType);
   }

   public void setLitUp(BlockState blockState, LevelAccessor levelAccessor, BlockPos blockPos, @Nullable Entity igniter, boolean on) {
      if (levelAccessor.getBlockEntity(blockPos) instanceof CannonBlockTile tile) {
         tile.ignite(igniter);
      }
   }

   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.ENTITYBLOCK_ANIMATED;
   }

   public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
      return SHAPES.get(((Direction)state.getValue(FACING)).getOpposite());
   }

   protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
      return false;
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      if (context instanceof EntityCollisionContext ec) {
         if (ec.getEntity() instanceof Projectile p && p.tickCount < 40) {
            return Shapes.empty();
         }

         if (ec.getEntity() != null) {
            return super.getCollisionShape(state, level, pos, context);
         }
      }

      return Shapes.empty();
   }

   public VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return SHAPES.get(state.getValue(FACING));
   }

   public boolean hasAnalogOutputSignal(BlockState blockState) {
      return true;
   }

   public int getAnalogOutputSignal(BlockState blockState, Level level, BlockPos blockPos) {
      int power = 0;
      if (level.getBlockEntity(blockPos) instanceof CannonBlockTile tile) {
         if (tile.isOnCooldown() || tile.isFiring()) {
            power += 15;
         }

         if (!tile.getProjectile().isEmpty()) {
            power += 8;
         }

         ItemStack ammo = tile.getFuel();
         int maxStackSize = ammo.getMaxStackSize();
         int ammoCount = ammo.getCount();
         int importantCount = Math.min(ammoCount, 4);
         power += importantCount;
         int nonImportantCount = maxStackSize - 4;
         float remainingPower = Mth.map(nonImportantCount, 0.0F, maxStackSize - 4, 0.0F, 3.0F);
         if (remainingPower > 0.0F) {
            power += (int)remainingPower;
         }
      }

      return Mth.clamp(power, 0, 15);
   }

   public Optional<BlockState> getRotatedState(
      BlockState state, LevelAccessor levelAccessor, BlockPos blockPos, Rotation rotation, Direction axis, @Nullable Vec3 hit
   ) {
      boolean ccw = rotation == Rotation.COUNTERCLOCKWISE_90;
      return Utils.getRotatedDirectionalBlock(state, axis, ccw).or(() -> Optional.of(state));
   }

   public void onRotated(BlockState newState, BlockState oldState, LevelAccessor world, BlockPos pos, Rotation rotation, Direction axis, @Nullable Vec3 hit) {
      if (axis.getAxis() == ((Direction)newState.getValue(FACING)).getAxis() && world.getBlockEntity(pos) instanceof CannonBlockTile tile) {
         float angle = rotation.rotate(0, 4) * -90;
         Quaternionf currentDir = tile.getWorldOrientation(1.0F);
         Quaternionf q = new Quaternionf().rotateAxis(angle * (float) (Math.PI / 180.0), axis.step());
         q.mul(currentDir);
         tile.setWorldOrientation(q);
         tile.snapToWantedRotationInstantly();
         tile.setChanged();
         tile.getLevel().sendBlockUpdated(pos, oldState, newState, 3);
      }
   }

   public void rotateAnalog(BlockState state, Level level, BlockPos pos, Direction face, boolean ccw, float speed) {
      if (level.getBlockEntity(pos) instanceof CannonBlockTile tile) {
         speed *= 0.01F;
         float deltaAngle = -speed * (ccw ? -1 : 1);
         Vector3f rotAxis = face.step();
         Quaternionf cannonRot = tile.getWorldOrientation(1.0F);
         cannonRot = new Quaternionf().rotateAxis(deltaAngle, rotAxis).mul(cannonRot);
         tile.setWorldOrientation(cannonRot);
         tile.setChanged();
      }
   }

   public boolean canRotateAnalog(BlockState state, Level level, BlockPos pos, Direction face) {
      return true;
   }
}
