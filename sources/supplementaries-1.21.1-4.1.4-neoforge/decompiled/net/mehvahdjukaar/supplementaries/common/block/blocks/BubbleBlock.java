package net.mehvahdjukaar.supplementaries.common.block.blocks;

import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BubbleBlockTile;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModParticles;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class BubbleBlock extends Block implements EntityBlock {
   public BubbleBlock(Properties properties) {
      super(properties);
   }

   private static void playBreakSound(BlockState state, Level level, BlockPos pos, Player player) {
      SoundType soundtype = state.getSoundType();
      level.playSound(player, pos, soundtype.getBreakSound(), SoundSource.BLOCKS, (soundtype.getVolume() + 1.0F) / 2.0F, soundtype.getPitch() * 0.8F);
   }

   public static void sendParticles(BlockPos pos, ServerLevel level) {
      level.sendParticles(ModParticles.BUBBLE_BLOCK_PARTICLE.get(), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 1, 0.0, 0.0, 0.0, 0.0);
   }

   public static void breakBubble(Level level, BlockPos pos, BlockState state) {
      if (level instanceof ServerLevel sl) {
         level.removeBlock(pos, false);
         sendParticles(pos, sl);
         playBreakSound(state, level, pos, null);
      }
   }

   public boolean canBeReplaced(BlockState state, BlockPlaceContext placeContext) {
      return !placeContext.isSecondaryUseActive();
   }

   public boolean isPossibleToRespawnInThis(BlockState blockState) {
      return true;
   }

   public boolean propagatesSkylightDown(BlockState state, BlockGetter blockGetter, BlockPos pos) {
      return true;
   }

   public VoxelShape getShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext collisionContext) {
      return Shapes.block();
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext collisionContext) {
      return collisionContext.isAbove(Shapes.block(), pos, false)
            && collisionContext instanceof EntityCollisionContext ec
            && ec.getEntity() instanceof LivingEntity
         ? Shapes.block()
         : Shapes.empty();
   }

   public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
      if (CommonConfigs.Tools.BUBBLE_BREAK.get() && level instanceof ServerLevel serverLevel) {
         breakBubble(serverLevel, pos, state);
      }
   }

   protected void spawnDestroyParticles(Level level, Player player, BlockPos pos, BlockState state) {
      this.makeParticle(pos, level);
      playBreakSound(state, level, pos, player);
   }

   public boolean addLandingEffects(BlockState state1, ServerLevel worldserver, BlockPos pos, BlockState state2, LivingEntity entity, int numberOfParticles) {
      return true;
   }

   public void makeParticle(BlockPos pos, Level level) {
      level.addParticle((ParticleOptions)ModParticles.BUBBLE_BLOCK_PARTICLE.get(), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 0.0, 0.0, 0.0);
   }

   public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
      if (this.canPopBubble(entity)) {
         level.scheduleTick(pos, this, 5);
      }

      super.stepOn(level, pos, state, entity);
   }

   public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float v) {
      super.fallOn(level, state, pos, entity, v);
      if (!level.isClientSide && CommonConfigs.Tools.BUBBLE_BREAK.get() && this.canPopBubble(entity)) {
         if (v > 3.0F) {
            breakBubble(level, pos, state);
         } else {
            level.scheduleTick(pos, this, (int)Mth.clamp(7.0F - v / 2.0F, 1.0F, 5.0F));
         }
      }
   }

   protected boolean canPopBubble(Entity entity) {
      if (!CommonConfigs.Tools.BUBBLE_BREAK.get()) {
         return false;
      } else {
         return entity instanceof LivingEntity le ? !EnchantmentHelper.hasTag(le.getItemBySlot(EquipmentSlot.FEET), ModTags.PREVENTS_BUBBLE_POP) : true;
      }
   }

   public void tick(BlockState state, ServerLevel serverLevel, BlockPos pos, RandomSource random) {
      breakBubble(serverLevel, pos, state);
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new BubbleBlockTile(pos, state);
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> tBlockEntityType) {
      return Utils.getTicker(tBlockEntityType, ModRegistry.BUBBLE_BLOCK_TILE.get(), BubbleBlockTile::tick);
   }
}
