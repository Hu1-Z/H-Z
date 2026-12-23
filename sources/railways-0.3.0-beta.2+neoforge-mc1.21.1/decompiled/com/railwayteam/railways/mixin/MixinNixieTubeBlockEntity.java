package com.railwayteam.railways.mixin;

import com.railwayteam.railways.content.distant_signals.IOverridableSignal;
import com.railwayteam.railways.multiloader.PlayerSelection;
import com.railwayteam.railways.registry.CRPackets;
import com.railwayteam.railways.util.packet.OverridableSignalPacket;
import com.simibubi.create.content.redstone.nixieTube.NixieTubeBlockEntity;
import com.simibubi.create.content.trains.signal.SignalBlockEntity;
import com.simibubi.create.content.trains.signal.SignalBlockEntity.SignalState;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import java.lang.ref.WeakReference;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = NixieTubeBlockEntity.class, remap = false)
public abstract class MixinNixieTubeBlockEntity extends SmartBlockEntity implements IOverridableSignal {
   @Shadow
   private WeakReference<SignalBlockEntity> cachedSignalTE;
   @Shadow
   public SignalState signalState;
   private int overrideLastingTicks = -1;

   private MixinNixieTubeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
      throw new UnsupportedOperationException("Cannot instantiate mixin class");
   }

   @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
   private void railways$handleOverride(CallbackInfo ci) {
      if (this.overrideLastingTicks > 0) {
         this.overrideLastingTicks--;
         ci.cancel();
         SignalBlockEntity signalBE = this.cachedSignalTE.get();
         if (signalBE != null && !signalBE.isRemoved()) {
            this.signalState = signalBE.getState();
         }
      } else if (this.overrideLastingTicks == 0) {
         this.overrideLastingTicks--;
         this.cachedSignalTE.clear();
         this.signalState = null;
      }
   }

   @Override
   public void railways$refresh(@Nullable SignalBlockEntity signalBE, SignalState state, int ticks, boolean distantSignal) {
      if (this.level != null) {
         this.cachedSignalTE = new WeakReference<>(signalBE);
         this.signalState = state;
         this.overrideLastingTicks = ticks;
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
}
