package net.mehvahdjukaar.supplementaries.common.block.blocks;

import com.google.common.base.Suppliers;
import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import net.mehvahdjukaar.moonlight.api.block.IPistonMotionReact;
import net.mehvahdjukaar.moonlight.api.block.ISoftFluidConsumer;
import net.mehvahdjukaar.moonlight.api.block.IWashable;
import net.mehvahdjukaar.moonlight.api.block.WaterBlock;
import net.mehvahdjukaar.moonlight.api.fluids.MLBuiltinSoftFluids;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluidStack;
import net.mehvahdjukaar.moonlight.api.util.FakePlayerManager;
import net.mehvahdjukaar.moonlight.api.util.PotionBottleType;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.moonlight.api.util.math.MthUtils;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BambooSpikesBlockTile;
import net.mehvahdjukaar.supplementaries.common.items.BambooSpikesTippedItem;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.QuarkCompat;
import net.mehvahdjukaar.supplementaries.reg.ModComponents;
import net.mehvahdjukaar.supplementaries.reg.ModDamageSources;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.LingeringPotionItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class BambooSpikesBlock extends WaterBlock implements ISoftFluidConsumer, EntityBlock, IWashable, IPistonMotionReact {
   public static final DirectionProperty FACING = DirectionalBlock.FACING;
   public static final BooleanProperty TIPPED = ModBlockProperties.TIPPED;
   protected static final EnumMap<Direction, VoxelShape> SHAPES = MthUtils.getAllRotatedVoxelShapes(Block.box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0));
   private static final GameProfile SPIKE_PLAYER = new GameProfile(UUID.randomUUID(), "Spike Fake Player");
   private static final Supplier<Boolean> TIPPED_ENABLED = Suppliers.memoize(CommonConfigs.Functional.TIPPED_SPIKES_ENABLED::get);

   public BambooSpikesBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH)).setValue(WATERLOGGED, false))
            .setValue(TIPPED, false)
      );
   }

   public static DamageSource getDamageSource(Level level) {
      if (CommonConfigs.Functional.BAMBOO_SPIKES_DROP_LOOT.get()) {
         Player fakePlayer = FakePlayerManager.get(SPIKE_PLAYER, level);
         if (fakePlayer instanceof ServerPlayer sp) {
            sp.getAdvancements().stopListening();
            sp.setGameMode(GameType.SPECTATOR);
         }

         return ModDamageSources.spikePlayer(fakePlayer);
      } else {
         return ModDamageSources.spike(level);
      }
   }

   public static boolean tryAddingPotion(BlockState state, LevelAccessor world, BlockPos pos, PotionContents potion, @Nullable Entity adder) {
      world.setBlock(pos, (BlockState)state.setValue(TIPPED, true), 0);
      BlockEntity te = world.getBlockEntity(pos);
      if (te instanceof BambooSpikesBlockTile tile && tile.tryApplyPotion(potion)) {
         world.playSound(null, pos, SoundEvents.HONEY_BLOCK_FALL, SoundSource.BLOCKS, 0.5F, 1.5F);
         world.setBlock(pos, (BlockState)state.setValue(TIPPED, true), 3);
         world.gameEvent(adder, GameEvent.BLOCK_CHANGE, pos);
         return true;
      } else {
         if (te != null) {
            te.setRemoved();
         }

         world.setBlock(pos, (BlockState)state.setValue(TIPPED, false), 0);
         return false;
      }
   }

   public BlockState rotate(BlockState state, Rotation rot) {
      return (BlockState)state.setValue(FACING, rot.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirrorIn) {
      return state.rotate(mirrorIn.getRotation((Direction)state.getValue(FACING)));
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      ItemStack stack = context.getItemInHand();
      Integer charges = (Integer)stack.getOrDefault(ModComponents.CHARGES.get(), 0);
      boolean hasPotion = stack.has(DataComponents.POTION_CONTENTS);
      return (BlockState)((BlockState)super.getStateForPlacement(context).setValue(FACING, context.getClickedFace()))
         .setValue(TIPPED, charges != 0 && hasPotion);
   }

   public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder builder) {
      List<ItemStack> list = new ArrayList<>();
      list.add(this.getSpikeItem((BlockEntity)builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY)));
      return list;
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return SHAPES.get(state.getValue(FACING));
   }

   public VoxelShape getInteractionShape(BlockState state, BlockGetter worldIn, BlockPos pos) {
      return Shapes.block();
   }

   public void entityInside(BlockState state, Level level, BlockPos pos, Entity entityIn) {
      if (!(entityIn instanceof Player player && player.isCreative())) {
         if (entityIn instanceof LivingEntity le && entityIn.isAlive()) {
            boolean up = state.getValue(FACING) == Direction.UP;
            double vy = up ? 0.45 : 0.95;
            float fall = entityIn.fallDistance;
            entityIn.makeStuckInBlock(state, new Vec3(0.95, vy, 0.95));
            entityIn.fallDistance = fall;
            if (!level.isClientSide) {
               if (up && entityIn instanceof Player && entityIn.isShiftKeyDown()) {
                  return;
               }

               float damage = entityIn.getY() > pos.getY() + 0.0625 ? 3.0F : 1.5F;
               entityIn.hurt(getDamageSource(level), damage);
               if ((Boolean)state.getValue(TIPPED) && level.getBlockEntity(pos) instanceof BambooSpikesBlockTile te && te.interactWithEntity(le, level)) {
                  level.setBlock(pos, (BlockState)state.setValue(TIPPED, false), 3);
                  level.gameEvent(entityIn, GameEvent.BLOCK_CHANGE, pos);
               }
            }
         }
      }
   }

   @Nullable
   public PathType getBlockPathType(BlockState state, BlockGetter level, BlockPos pos, @Nullable Mob mob) {
      return PathType.DAMAGE_OTHER;
   }

   @Nullable
   public PathType getAdjacentBlockPathType(BlockState state, BlockGetter level, BlockPos pos, @Nullable Mob mob, PathType originalType) {
      return PathType.DAMAGE_OTHER;
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      if (!TIPPED_ENABLED.get() || (Boolean)state.getValue(TIPPED)) {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }

      if (stack.getItem() instanceof LingeringPotionItem) {
         PotionContents potion = BambooSpikesTippedItem.getPotion(stack);
         if (tryAddingPotion(state, level, pos, potion, player) && !player.isCreative()) {
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack.copy(), player, new ItemStack(Items.GLASS_BOTTLE), false));
         }

         return ItemInteractionResult.sidedSuccess(level.isClientSide);
      } else {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, WATERLOGGED, TIPPED});
   }

   public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
      return this.getSpikeItem(level.getBlockEntity(pos));
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
      return pState.getValue(TIPPED) ? new BambooSpikesBlockTile(pPos, pState) : null;
   }

   public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
      if (0.01 > random.nextFloat() && (Boolean)state.getValue(TIPPED) && world.getBlockEntity(pos) instanceof BambooSpikesBlockTile tile) {
         tile.makeParticle(world);
      }
   }

   public boolean tryAcceptingFluid(Level world, BlockState state, BlockPos pos, SoftFluidStack fluid) {
      if (TIPPED_ENABLED.get() && !(Boolean)state.getValue(TIPPED)) {
         if (fluid.is(MLBuiltinSoftFluids.POTION) && PotionBottleType.getOrDefault(fluid) == PotionBottleType.LINGERING) {
            PotionContents content = BambooSpikesTippedItem.getPotion(fluid);
            return tryAddingPotion(state, world, pos, content, null);
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public boolean tryWash(Level level, BlockPos pos, BlockState state, Vec3 hitVec) {
      if ((Boolean)state.getValue(TIPPED)) {
         if (!level.isClientSide) {
            BlockEntity te = level.getBlockEntity(pos);
            if (te != null) {
               te.setRemoved();
            }

            level.setBlock(pos, (BlockState)state.setValue(TIPPED, false), 3);
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean ticksWhileMoved() {
      return true;
   }

   public void moveTick(Level level, BlockPos pos, BlockState movedState, AABB aabb, PistonMovingBlockEntity tile) {
      boolean sameDir = ((Direction)movedState.getValue(FACING)).equals(tile.getDirection());
      if (CompatHandler.QUARK) {
         QuarkCompat.tickPiston(level, pos, movedState, aabb, sameDir, tile);
      }
   }

   public ItemStack getSpikeItem(@Nullable BlockEntity te) {
      return te instanceof BambooSpikesBlockTile tile ? Utils.saveTileToItem(tile) : ModRegistry.BAMBOO_SPIKES_ITEM.get().getDefaultInstance();
   }
}
