package net.mehvahdjukaar.supplementaries.common.block.blocks;

import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.List;
import net.mehvahdjukaar.moonlight.api.block.ItemDisplayTile;
import net.mehvahdjukaar.moonlight.api.misc.HolderRef;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.tiles.UrnBlockTile;
import net.mehvahdjukaar.supplementaries.common.entities.FallingUrnEntity;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class UrnBlock extends FallingBlock implements EntityBlock, SimpleWaterloggedBlock {
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final BooleanProperty TREASURE = ModBlockProperties.TREASURE;
   public static final MapCodec<UrnBlock> CODEC = simpleCodec(UrnBlock::new);
   private static final VoxelShape SHAPE = Shapes.or(
      box(4.0, 0.0, 4.0, 12.0, 10.0, 12.0), new VoxelShape[]{box(5.0, 10.0, 5.0, 11.0, 12.0, 11.0), box(4.0, 12.0, 4.0, 12.0, 14.0, 12.0)}
   );

   public UrnBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(WATERLOGGED, false)).setValue(TREASURE, false));
   }

   private static int getFortuneLevel(ItemStack stack, Level level) {
      HolderRef<Enchantment> holder = HolderRef.of(Enchantments.FORTUNE);
      return EnchantmentHelper.getItemEnchantmentLevel(holder.getHolder(level), stack);
   }

   public static void spawnExtraBrokenParticles(BlockState state, BlockPos pos, Level level) {
      if (level.isClientSide && (Boolean)state.getValue(TREASURE)) {
         level.addDestroyBlockEffect(pos, state);
         if (level.random.nextInt(20) == 0) {
            double x = pos.getX() + 0.5;
            double y = pos.getY() + 0.3125;
            double z = pos.getZ() + 0.5;
            level.addParticle(ParticleTypes.SOUL, x, y, z, 0.0, 0.05, 0.0);
            float f = level.random.nextFloat() * 0.4F + level.random.nextFloat() > 0.9F ? 0.6F : 0.0F;
            level.playSound(null, x, y, z, SoundEvents.SOUL_ESCAPE, SoundSource.BLOCKS, f, 0.6F + level.random.nextFloat() * 0.4F);
         }
      }
   }

   protected MapCodec<? extends FallingBlock> codec() {
      return CODEC;
   }

   public int getDustColor(BlockState state, BlockGetter reader, BlockPos pos) {
      return 6173722;
   }

   public void onPlace(BlockState state, Level worldIn, BlockPos pos, BlockState oldState, boolean isMoving) {
      if (state.getBlock() != oldState.getBlock()) {
         worldIn.scheduleTick(pos, this, this.getDelayAfterPlace());
      }
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{WATERLOGGED, TREASURE});
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      boolean flag = context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER;
      return (BlockState)this.defaultBlockState().setValue(WATERLOGGED, flag);
   }

   protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
      return false;
   }

   public BlockState updateShape(BlockState stateIn, Direction facing, BlockState facingState, LevelAccessor worldIn, BlockPos currentPos, BlockPos facingPos) {
      if ((Boolean)stateIn.getValue(WATERLOGGED)) {
         worldIn.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(worldIn));
      }

      worldIn.scheduleTick(currentPos, this, this.getDelayAfterPlace());
      return super.updateShape(stateIn, facing, facingState, worldIn, currentPos, facingPos);
   }

   public void tick(BlockState state, ServerLevel pLevel, BlockPos pos, RandomSource pRand) {
      if (isFree(pLevel.getBlockState(pos.below())) && pos.getY() >= pLevel.getMinBuildHeight()) {
         CompoundTag tag = null;
         if (pLevel.getBlockEntity(pos) instanceof UrnBlockTile tile) {
            tag = tile.saveWithoutMetadata(pLevel.registryAccess());
            tile.clearContent();
            tile.setRemoved();
         }

         FallingBlockEntity fallingblockentity = FallingUrnEntity.fall(pLevel, pos, state);
         fallingblockentity.blockData = tag;
         this.falling(fallingblockentity);
      }
   }

   public boolean propagatesSkylightDown(BlockState state, BlockGetter reader, BlockPos pos) {
      return false;
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return SHAPE;
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
      return !pState.getValue(TREASURE) ? new UrnBlockTile(pPos, pState) : null;
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      return level.getBlockEntity(pos) instanceof ItemDisplayTile tile && tile.isEmpty()
         ? tile.interactWithPlayerItem(player, hand, stack)
         : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      Containers.dropContentsOnDestroy(state, newState, level, pos);
      super.onRemove(state, level, pos, newState, isMoving);
   }

   public boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   public int getAnalogOutputSignal(BlockState blockState, Level world, BlockPos pos) {
      return !blockState.getValue(TREASURE) && !(world.getBlockEntity(pos) instanceof Container tile && !tile.isEmpty()) ? 0 : 15;
   }

   public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder builder) {
      if (!(builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof UrnBlockTile tile)) {
         return super.getDrops(state, builder);
      } else {
         if (!tile.hasLevel()) {
            tile.setLevel(builder.getLevel());
         }

         List<ItemStack> l = super.getDrops(state, builder);

         for (int i = 0; i < tile.getContainerSize(); i++) {
            l.add(tile.getItem(i));
         }

         return l;
      }
   }

   public BlockState playerWillDestroy(Level pLevel, BlockPos pPos, BlockState pState, Player pPlayer) {
      if (pLevel.isClientSide && getFortuneLevel(pPlayer.getUseItem(), pPlayer.level()) == 0) {
         spawnExtraBrokenParticles(pState, pPos, pLevel);
      }

      return super.playerWillDestroy(pLevel, pPos, pState, pPlayer);
   }

   public void onProjectileHit(Level pLevel, BlockState pState, BlockHitResult pHit, Projectile pProjectile) {
      super.onProjectileHit(pLevel, pState, pHit, pProjectile);
      BlockPos pos = pHit.getBlockPos();
      if (pProjectile.mayInteract(pLevel, pos) && pProjectile.mayBreak(pLevel)) {
         pLevel.destroyBlock(pos, true);
         spawnExtraBrokenParticles(pState, pos, pLevel);
      }
   }

   public void spawnAfterBreak(BlockState state, ServerLevel level, BlockPos pos, ItemStack stack, boolean bl) {
      super.spawnAfterBreak(state, level, pos, stack, bl);
      if ((Boolean)state.getValue(TREASURE)) {
         if (level.random.nextFloat() < CommonConfigs.Functional.URN_ENTITY_SPAWN_CHANCE.get()
            && level.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS)
            && !EnchantmentHelper.hasTag(stack, EnchantmentTags.PREVENTS_INFESTED_SPAWNS)) {
            List<EntityType<?>> list = new ArrayList<>();

            for (Holder<EntityType<?>> e : BuiltInRegistries.ENTITY_TYPE.getTagOrEmpty(ModTags.URN_SPAWN)) {
               list.add((EntityType<?>)e.value());
            }

            if (!list.isEmpty()) {
               EntityType<?> e = list.get(level.getRandom().nextInt(list.size()));
               Entity entity = e.create(level);
               if (entity != null) {
                  if (entity instanceof Slime slime) {
                     slime.setSize(0, true);
                  }

                  entity.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
                  level.addFreshEntity(entity);
               }
            }
         }
      }
   }
}
