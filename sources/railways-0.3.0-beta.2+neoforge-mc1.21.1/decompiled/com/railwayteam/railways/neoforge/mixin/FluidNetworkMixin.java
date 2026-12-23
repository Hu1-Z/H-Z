package com.railwayteam.railways.neoforge.mixin;

import com.railwayteam.railways.content.fuel.psi.PortableFuelInterfaceBlockEntity;
import com.simibubi.create.content.contraptions.actors.psi.PortableFluidInterfaceBlockEntity.InterfaceFluidHandler;
import com.simibubi.create.content.fluids.FluidNetwork;
import com.simibubi.create.content.fluids.PipeConnection;
import com.simibubi.create.foundation.ICapabilityProvider;
import java.util.Set;
import net.createmod.catnip.data.Pair;
import net.createmod.catnip.math.BlockFace;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = FluidNetwork.class, remap = false)
public class FluidNetworkMixin {
   @Shadow
   Set<Pair<BlockFace, PipeConnection>> frontier;
   @Shadow
   @Nullable
   ICapabilityProvider<IFluidHandler> source;

   @Inject(method = "keepPortableFluidInterfaceEngaged", at = @At("HEAD"))
   private void keepPortableFluidInterfaceEngaged(CallbackInfo ci) {
      ICapabilityProvider<IFluidHandler> handler = this.source;
      if (handler instanceof PortableFuelInterfaceBlockEntity.InterfaceFluidHandler || handler instanceof InterfaceFluidHandler) {
         if (!this.frontier.isEmpty()) {
            if (handler instanceof PortableFuelInterfaceBlockEntity.InterfaceFluidHandler fluidHandler) {
               fluidHandler.keepAlive();
            }
         }
      }
   }
}
