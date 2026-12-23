package com.railwayteam.railways.content.semaphore;

import com.railwayteam.railways.config.CRConfigs;
import com.railwayteam.railways.content.distant_signals.IOverridableSignal;
import com.railwayteam.railways.multiloader.PlayerSelection;
import com.railwayteam.railways.registry.CRIcons;
import com.railwayteam.railways.registry.CRPackets;
import com.railwayteam.railways.registry.CRTags;
import com.railwayteam.railways.util.packet.OverridableSignalPacket;
import com.simibubi.create.content.trains.signal.SignalBlock;
import com.simibubi.create.content.trains.signal.SignalBlockEntity;
import com.simibubi.create.content.trains.signal.SignalBlock.SignalType;
import com.simibubi.create.content.trains.signal.SignalBlockEntity.SignalState;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.INamedIconOptions;
import com.simibubi.create.foundation.gui.AllIcons;
import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Optional;
import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.animation.LerpedFloat.Chaser;
import net.createmod.catnip.lang.Lang;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class SemaphoreBlockEntity extends SmartBlockEntity implements IOverridableSignal {
   private WeakReference<SignalBlockEntity> cachedSignalTE;
   public SignalState signalState;
   public final LerpedFloat armPosition;
   public boolean isValid = false;
   public boolean isDistantSignal = false;
   protected boolean cachedWasUpsideDown = false;
   private int overrideLastingTicks = -1;

   public SemaphoreBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
      this.cachedSignalTE = new WeakReference<>(null);
      this.armPosition = LerpedFloat.linear().startWithValue(0.0);
      this.setLazyTickRate(10);
   }

   public boolean wasCachedSearchingUpsideDown() {
      return this.cachedWasUpsideDown;
   }

   protected void read(CompoundTag tag, Provider lookupProvider, boolean clientPacket) {
      super.read(tag, lookupProvider, clientPacket);
      this.cachedWasUpsideDown = tag.getBoolean("CachedWasUpsideDown");
   }

   protected void write(CompoundTag tag, Provider lookupProvider, boolean clientPacket) {
      super.write(tag, lookupProvider, clientPacket);
      tag.putBoolean("CachedWasUpsideDown", this.cachedWasUpsideDown);
   }

   public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
   }

   public void tick() {
      super.tick();
      if (this.level.isClientSide) {
         if (this.overrideLastingTicks > 0) {
            this.overrideLastingTicks--;
            SignalBlockEntity signalBE = this.cachedSignalTE.get();
            if (signalBE != null && !signalBE.isRemoved()) {
               this.signalState = signalBE.getState();
            }

            this.isValid = this.signalState != SignalState.INVALID;
            boolean isActive = false;
            if (this.isValid) {
               isActive = this.signalState == SignalState.YELLOW && !this.isDistantSignal || this.signalState == SignalState.GREEN;
            }

            float currentTarget = this.armPosition.getChaseTarget();
            int target = isActive ? 1 : 0;
            if (target != currentTarget) {
               this.armPosition.setValue(currentTarget);
               this.armPosition.chase(target, 0.05F, Chaser.LINEAR);
            }

            this.armPosition.tickChaser();
         } else {
            if (this.overrideLastingTicks == 0) {
               this.overrideLastingTicks--;
               this.cachedSignalTE.clear();
               this.signalState = null;
               this.updateSignalConnection();
            }

            SignalBlockEntity signalBlockEntity = this.cachedSignalTE.get();
            boolean isActive = false;
            if (signalBlockEntity != null && !signalBlockEntity.isRemoved() && this.isValid) {
               this.signalState = signalBlockEntity.getState();
               if (this.signalState == SignalState.INVALID) {
                  this.isValid = false;
               } else {
                  isActive = this.signalState == SignalState.YELLOW && !this.isDistantSignal || this.signalState == SignalState.GREEN;
               }
            }

            float currentTarget = this.armPosition.getChaseTarget();
            int target = isActive ? 1 : 0;
            if (target != currentTarget) {
               this.armPosition.setValue(currentTarget);
               this.armPosition.chase(target, 0.05F, Chaser.LINEAR);
            }

            this.armPosition.tickChaser();
         }
      }
   }

   public void lazyTick() {
      super.lazyTick();
      if (this.overrideLastingTicks <= 0) {
         this.signalState = null;
         this.updateSignalConnection();
      }
   }

   boolean updateSignalConnection() {
      if (this.updateSignalConnection(this.cachedWasUpsideDown)) {
         return true;
      } else if (this.updateSignalConnection(!this.cachedWasUpsideDown)) {
         this.cachedWasUpsideDown = !this.cachedWasUpsideDown;
         return true;
      } else {
         return false;
      }
   }

   boolean updateSignalConnection(boolean upsideDown) {
      this.isValid = false;
      this.isDistantSignal = false;
      BlockPos currentPos = upsideDown ? this.worldPosition.above() : this.worldPosition.below();
      int semaphoresBelow = 0;
      boolean constantOrder = !(Boolean)this.getBlockState().getValue(SemaphoreBlock.UPSIDE_DOWN)
         || !(Boolean)CRConfigs.server().semaphores.flipYellowOrder.get();

      for (int i = 0; i < 16; i++) {
         BlockState blockState = this.level.getBlockState(currentPos);
         BlockEntity blockEntity = this.level.getBlockEntity(currentPos);
         if (blockEntity instanceof SignalBlockEntity signal) {
            this.signalState = signal.getState();
            this.cachedSignalTE = new WeakReference<>(signal);
            this.isValid = true;
            SignalType stateType = (SignalType)blockState.getValue(SignalBlock.TYPE);
            if (semaphoresBelow == 0 != (upsideDown && constantOrder)) {
               currentPos = upsideDown ? (constantOrder ? currentPos : this.worldPosition).below() : this.worldPosition.above();

               for (int j = i + 1; j < 16; j++) {
                  blockState = this.level.getBlockState(currentPos);
                  if (this.level.getBlockEntity(currentPos) instanceof SemaphoreBlockEntity semaphore
                     && semaphore.wasCachedSearchingUpsideDown() == this.wasCachedSearchingUpsideDown()) {
                     this.isDistantSignal = true;
                     return this.isValid;
                  }

                  if (!CRTags.AllBlockTags.SEMAPHORE_POLES.matches(blockState)) {
                     return this.isValid;
                  }

                  currentPos = upsideDown ? currentPos.below() : currentPos.above();
               }
            }
            break;
         }

         if (blockEntity instanceof SemaphoreBlockEntity ? ++semaphoresBelow > 1 : !CRTags.AllBlockTags.SEMAPHORE_POLES.matches(blockState)) {
            break;
         }

         currentPos = upsideDown ? currentPos.above() : currentPos.below();
      }

      return this.isValid;
   }

   @Override
   public void railways$refresh(@Nullable SignalBlockEntity signalBE, SignalState state, int ticks, boolean distantSignal) {
      if (this.level != null) {
         this.cachedSignalTE = new WeakReference<>(signalBE);
         this.signalState = state;
         this.overrideLastingTicks = ticks;
         this.isDistantSignal = distantSignal;
         if (!this.level.isClientSide) {
            CRPackets.PACKETS
               .sendTo(
                  PlayerSelection.tracking(this),
                  new OverridableSignalPacket(this.getBlockPos(), signalBE == null ? null : signalBE.getBlockPos(), state, ticks, distantSignal)
               );
         }
      }
   }

   @Override
   public Optional<SignalState> railways$getOverriddenState() {
      return this.overrideLastingTicks > 0 && this.signalState != null ? Optional.of(this.signalState) : Optional.empty();
   }

   public enum SearchMode implements INamedIconOptions {
      SEARCH_DOWN(CRIcons.I_SEARCH_DOWN),
      SEARCH_UP(CRIcons.I_SEARCH_UP);

      private final String translationKey;
      private final AllIcons icon;

      SearchMode(AllIcons icon) {
         this.icon = icon;
         this.translationKey = "railways.semaphore.search_mode." + Lang.asId(this.name());
      }

      public AllIcons getIcon() {
         return this.icon;
      }

      public String getTranslationKey() {
         return this.translationKey;
      }

      public boolean isUpsideDown() {
         return this == SEARCH_UP;
      }

      public static SemaphoreBlockEntity.SearchMode fromUpsideDown(boolean upsideDown) {
         return upsideDown ? SEARCH_UP : SEARCH_DOWN;
      }
   }

   private static class SemaphoreValueBoxTransform extends CenteredSideValueBoxTransform {
      public SemaphoreValueBoxTransform() {
         super((state, d) -> {
            if (d.getAxis().isVertical()) {
               return false;
            }

            boolean flipped = (Boolean)state.getValue(SemaphoreBlock.FLIPPED);
            Direction facing = (Direction)state.getValue(SemaphoreBlock.FACING);
            return d == facing || facing.getCounterClockWise() == (flipped ? d.getOpposite() : d);
         });
      }

      protected Vec3 getSouthLocation() {
         return VecHelper.voxelSpace(8.0, 8.0, 11.0);
      }
   }
}
