package com.railwayteam.railways.mixin;

import com.railwayteam.railways.content.distant_signals.IOverridableSignal;
import com.railwayteam.railways.content.distant_signals.SemaphoreDisplayTarget;
import com.railwayteam.railways.content.distant_signals.SignalDisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.source.NixieTubeDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.SingleLineDisplaySource;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.content.trains.signal.SignalBlockEntity.SignalState;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = NixieTubeDisplaySource.class, remap = false)
public abstract class MixinNixieTubeDisplaySource extends SingleLineDisplaySource {
   @Inject(method = "allowsLabeling", at = @At("RETURN"), cancellable = true)
   private void railways$allowLabeling(DisplayLinkContext context, CallbackInfoReturnable<Boolean> cir) {
      if (context.blockEntity().activeTarget instanceof SemaphoreDisplayTarget) {
         cir.setReturnValue(false);
      }
   }

   @Inject(method = "provideLine", at = @At("HEAD"), cancellable = true)
   private void railways$provideLine(DisplayLinkContext context, DisplayTargetStats stats, CallbackInfoReturnable<MutableComponent> cir) {
      if (context.getSourceBlockEntity() instanceof IOverridableSignal signalBE) {
         Optional<SignalState> optionalState = signalBE.railways$getOverriddenState();
         if (optionalState.isPresent()) {
            SignalState state = optionalState.get();
            context.flapDisplayContext = null;
            if (SignalDisplaySource.isSignalTarget(context)) {
               cir.setReturnValue(Component.literal(state.name()));
            } else {
               cir.setReturnValue(Component.translatable("railways.display_source.signal." + state.name().toLowerCase(Locale.ROOT)));
            }
         }
      }
   }
}
