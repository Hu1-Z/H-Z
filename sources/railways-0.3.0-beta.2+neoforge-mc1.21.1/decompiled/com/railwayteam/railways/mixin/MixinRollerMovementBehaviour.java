package com.railwayteam.railways.mixin;

import com.railwayteam.railways.content.roller_extensions.TrackReplacePaver;
import com.simibubi.create.content.contraptions.actors.roller.PaveTask;
import com.simibubi.create.content.contraptions.actors.roller.RollerMovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.trains.track.ITrackBlock;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RollerMovementBehaviour.class, remap = false)
public abstract class MixinRollerMovementBehaviour {
   @Shadow
   protected abstract BlockState getStateToPaveWith(MovementContext var1);

   @Shadow
   @Nullable
   protected abstract PaveTask createHeightProfileForTracks(MovementContext var1);

   @Inject(method = "triggerPaver", at = @At("HEAD"), cancellable = true)
   private void skipTracksAndPaveTracks(MovementContext context, BlockPos pos, CallbackInfo ci) {
      BlockState stateToPaveWith = this.getStateToPaveWith(context);
      int mode = context.blockEntityData.getInt("ScrollValue");
      if (mode == 3) {
         ci.cancel();
         TrackReplacePaver.pave(context, pos, stateToPaveWith, this.createHeightProfileForTracks(context));
      } else if (stateToPaveWith.getBlock() instanceof ITrackBlock) {
         ci.cancel();
      }
   }
}
