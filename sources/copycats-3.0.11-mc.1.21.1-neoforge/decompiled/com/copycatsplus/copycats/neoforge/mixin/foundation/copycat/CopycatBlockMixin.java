package com.copycatsplus.copycats.neoforge.mixin.foundation.copycat;

import com.copycatsplus.copycats.Copycats;
import com.copycatsplus.copycats.content.copycat.button.CopycatButtonBlock;
import com.copycatsplus.copycats.content.copycat.door.CopycatDoorBlock;
import com.copycatsplus.copycats.content.copycat.fence.CopycatFenceBlock;
import com.copycatsplus.copycats.content.copycat.fence_gate.CopycatFenceGateBlock;
import com.copycatsplus.copycats.content.copycat.fluid_pipe.CopycatFluidPipeBlock;
import com.copycatsplus.copycats.content.copycat.fluid_pipe.CopycatGlassFluidPipeBlock;
import com.copycatsplus.copycats.content.copycat.ladder.CopycatLadderBlock;
import com.copycatsplus.copycats.content.copycat.pane.CopycatPaneBlock;
import com.copycatsplus.copycats.content.copycat.pressure_plate.CopycatPressurePlateBlock;
import com.copycatsplus.copycats.content.copycat.pressure_plate.CopycatWeightedPressurePlate;
import com.copycatsplus.copycats.content.copycat.shaft.CopycatShaftBlock;
import com.copycatsplus.copycats.content.copycat.sliding_door.CopycatSlidingDoorBlock;
import com.copycatsplus.copycats.content.copycat.stairs.CopycatStairsBlock;
import com.copycatsplus.copycats.content.copycat.trapdoor.CopycatTrapdoorBlock;
import com.copycatsplus.copycats.content.copycat.wall.CopycatWallBlock;
import com.copycatsplus.copycats.foundation.copycat.CCCopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.simibubi.create.AllBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.common.world.AuxiliaryLightManager;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(
   {
         CCCopycatBlock.class,
         CopycatButtonBlock.class,
         CopycatFenceBlock.class,
         CopycatFenceGateBlock.class,
         CopycatLadderBlock.class,
         CopycatPressurePlateBlock.class,
         CopycatWeightedPressurePlate.class,
         CopycatStairsBlock.class,
         CopycatDoorBlock.class,
         CopycatTrapdoorBlock.class,
         CopycatWallBlock.class,
         CopycatShaftBlock.class,
         CopycatFluidPipeBlock.class,
         CopycatGlassFluidPipeBlock.class,
         CopycatDoorBlock.class,
         CopycatSlidingDoorBlock.class,
         CopycatPaneBlock.class
   }
)
public abstract class CopycatBlockMixin extends Block implements ICopycatBlock {
   public CopycatBlockMixin(Properties properties) {
      super(properties);
   }

   public SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos, Entity entity) {
      return ICopycatBlock.getMaterial(level, pos).getSoundType();
   }

   public float getFriction(BlockState state, LevelReader level, BlockPos pos, Entity entity) {
      return ICopycatBlock.getMaterial(level, pos).getFriction(level, pos, entity);
   }

   public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
      AuxiliaryLightManager lightManager = level.getAuxLightManager(pos);
      return lightManager != null ? lightManager.getLightAt(pos) : super.getLightEmission(state, level, pos);
   }

   public boolean canHarvestBlock(BlockState state, BlockGetter level, BlockPos pos, Player player) {
      return ICopycatBlock.getMaterial(level, pos).canHarvestBlock(level, pos, player);
   }

   public float getExplosionResistance(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion) {
      return ICopycatBlock.getMaterial(level, pos).getExplosionResistance(level, pos, explosion);
   }

   public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
      BlockState material = ICopycatBlock.getMaterial(level, pos);
      return !AllBlocks.COPYCAT_BASE.has(material) && (player == null || !player.isShiftKeyDown())
         ? material.getCloneItemStack(target, level, pos, player)
         : this.getCloneItemStack(level, pos, state);
   }

   public boolean addLandingEffects(BlockState state1, ServerLevel level, BlockPos pos, BlockState state2, LivingEntity entity, int numberOfParticles) {
      BlockState material = ICopycatBlock.getMaterial(level, pos);
      if (material.addLandingEffects(level, pos, state2, entity, numberOfParticles)) {
         return true;
      }

      level.sendParticles(
         new BlockParticleOption(ParticleTypes.BLOCK, material).setPos(pos),
         entity.getX(),
         entity.getY(),
         entity.getZ(),
         numberOfParticles,
         0.0,
         0.0,
         0.0,
         0.15F
      );
      return true;
   }

   public boolean addRunningEffects(BlockState state, Level level, BlockPos pos, Entity entity) {
      Copycats.LOGGER.info("Running !!");
      return ICopycatBlock.getMaterial(level, pos).addRunningEffects(level, pos, entity);
   }

   public float getEnchantPowerBonus(BlockState state, LevelReader level, BlockPos pos) {
      return ICopycatBlock.getMaterial(level, pos).getEnchantPowerBonus(level, pos);
   }

   public boolean canEntityDestroy(BlockState state, BlockGetter level, BlockPos pos, Entity entity) {
      return ICopycatBlock.getMaterial(level, pos).canEntityDestroy(level, pos, entity);
   }

   public void fallOn(@NotNull Level pLevel, @NotNull BlockState pState, @NotNull BlockPos pPos, @NotNull Entity pEntity, float p_152430_) {
      BlockState material = ICopycatBlock.getMaterial(pLevel, pPos);
      material.getBlock().fallOn(pLevel, material, pPos, pEntity, p_152430_);
   }

   public float getDestroyProgress(@NotNull BlockState pState, @NotNull Player pPlayer, @NotNull BlockGetter pLevel, @NotNull BlockPos pPos) {
      return ICopycatBlock.getMaterial(pLevel, pPos).getDestroyProgress(pPlayer, pLevel, pPos);
   }

   public BlockState getAppearance(
      BlockState state, BlockAndTintGetter level, BlockPos pos, Direction side, @Nullable BlockState queryState, @Nullable BlockPos queryPos
   ) {
      return ICopycatBlock.getAppearance(this, state, level, pos, side, queryState, queryPos);
   }

   @Unique
   @Override
   public abstract BlockState rotate(BlockState var1, Rotation var2);

   @Unique
   @Override
   public abstract BlockState mirror(@NotNull BlockState var1, @NotNull Mirror var2);

   @Unique
   @Override
   public abstract ItemInteractionResult useItemOn(
      ItemStack var1, BlockState var2, Level var3, BlockPos var4, Player var5, InteractionHand var6, BlockHitResult var7
   );

   @Unique
   @Override
   public abstract InteractionResult useWithoutItem(BlockState var1, Level var2, BlockPos var3, Player var4, BlockHitResult var5);
}
