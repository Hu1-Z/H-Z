package net.geforcemods.securitycraft.blockentities;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.Option;
import net.geforcemods.securitycraft.blocks.SometimesVisibleBlock;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.misc.TargetingMode;
import net.geforcemods.securitycraft.util.ITickingBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class FloorTrapBlockEntity extends DisguisableBlockEntity implements ITickingBlockEntity {
   private Option.IgnoreOwnerOption ignoreOwner = new Option.IgnoreOwnerOption(true);
   private Option.BooleanOption disappearInstantlyInChains = new Option.BooleanOption("disappearInstantlyInChains", true);
   private Option.IntOption disappearDelay = new Option.IntOption("disappearDelay", 5, 0, 200, 1);
   private Option.IntOption reappearDelay = new Option.IntOption("reappearDelay", 20, 5, 200, 1);
   private Option.TargetingModeOption targetingMode = new Option.TargetingModeOption(TargetingMode.PLAYERS);
   private boolean shouldDisappear = false;
   private boolean shouldReappear = false;
   private int ticksUntilDisappearing = -1;
   private int ticksUntilReappearing = -1;

   public FloorTrapBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType<?>)SCContent.FLOOR_TRAP_BLOCK_ENTITY.get(), pos, state);
   }

   @Override
   public void tick(Level level, BlockPos pos, BlockState state) {
      if (!this.shouldReappear && this.shouldDisappear) {
         if (this.ticksUntilDisappearing-- <= 0) {
            this.disappear();
         }
      } else {
         TargetingMode mode = (TargetingMode)this.targetingMode.get();
         this.shouldDisappear = level.getEntitiesOfClass(
               LivingEntity.class,
               new AABB(pos.above()).setMaxY(pos.getY() + 1.1666),
               e -> e.canBeSeenByAnyone()
                  && !(e instanceof OwnableEntity ownableEntity && this.allowsOwnableEntity(ownableEntity))
                  && !this.isAllowed(e)
                  && (!this.isOwnedBy(e) || !this.ignoresOwner())
            )
            .stream()
            .anyMatch(entity -> mode.allowsPlayers() && entity instanceof Player || mode.allowsMobs());
         if (this.shouldReappear && this.ticksUntilReappearing-- <= 0 && !this.shouldDisappear) {
            this.reappear();
         }

         this.scheduleDisappear(false);
      }
   }

   public static void particleTick(Level level, BlockPos pos, BlockState state, FloorTrapBlockEntity blockEntity) {
      level.addParticle((ParticleOptions)SCContent.FLOOR_TRAP_CLOUD.get(), false, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 0.0, 0.0, 0.0);
   }

   public void scheduleDisappear(boolean force) {
      this.scheduleDisappear((Integer)this.disappearDelay.get(), force);
   }

   public void scheduleDisappear(int delay, boolean force) {
      if (force) {
         this.shouldDisappear = true;
      }

      if (this.shouldDisappear) {
         this.ticksUntilDisappearing = delay;
      }
   }

   public void disappear() {
      this.level.setBlockAndUpdate(this.worldPosition, (BlockState)this.getBlockState().setValue(SometimesVisibleBlock.INVISIBLE, true));
      this.level.playSound(null, this.worldPosition, SoundEvents.ENDER_DRAGON_FLAP, SoundSource.BLOCKS, 1.0F, 2.0F);
      this.shouldDisappear = false;
      this.scheduleReappear();
   }

   public void scheduleReappear() {
      this.scheduleReappear((Integer)this.reappearDelay.get());
   }

   public void scheduleReappear(int delay) {
      this.shouldReappear = true;
      this.ticksUntilReappearing = delay;
   }

   public void reappear() {
      this.level.setBlockAndUpdate(this.worldPosition, (BlockState)this.getBlockState().setValue(SometimesVisibleBlock.INVISIBLE, false));
      this.shouldReappear = false;
   }

   @Override
   public void saveAdditional(CompoundTag tag, Provider lookupProvider) {
      super.saveAdditional(tag, lookupProvider);
      tag.putBoolean("should_disappear", this.shouldDisappear);
      tag.putBoolean("should_reappear", this.shouldReappear);
      tag.putInt("ticks_until_disappearing", this.ticksUntilDisappearing);
      tag.putInt("ticks_until_reappearing", this.ticksUntilReappearing);
   }

   @Override
   public void loadAdditional(CompoundTag tag, Provider lookupProvider) {
      super.loadAdditional(tag, lookupProvider);
      this.shouldDisappear = tag.getBoolean("should_disappear");
      this.shouldReappear = tag.getBoolean("should_reappear");
      this.ticksUntilDisappearing = tag.getInt("ticks_until_disappearing");
      this.ticksUntilReappearing = tag.getInt("ticks_until_reappearing");
   }

   @Override
   public ModuleType[] acceptedModules() {
      return new ModuleType[]{ModuleType.DISGUISE, ModuleType.ALLOWLIST, ModuleType.SMART};
   }

   @Override
   public Option<?>[] customOptions() {
      return new Option[]{this.ignoreOwner, this.targetingMode, this.disappearInstantlyInChains, this.disappearDelay, this.reappearDelay};
   }

   @Override
   public boolean ignoresOwner() {
      return (Boolean)this.ignoreOwner.get();
   }

   public boolean shouldDisappearInstantlyInChains() {
      return (Boolean)this.disappearInstantlyInChains.get();
   }
}
