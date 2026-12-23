package dev.lopyluna.dndesires.events;

import com.simibubi.create.api.event.PipeCollisionEvent.Flow;
import com.simibubi.create.api.event.PipeCollisionEvent.Spill;
import com.simibubi.create.foundation.fluid.FluidHelper;
import dev.lopyluna.dndesires.register.DesiresFluids;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber
public class FluidReactionsEvent {
   @SubscribeEvent(priority = EventPriority.HIGH)
   public static void handlePipeFlowCollisionFallback(Flow event) {
      Level level = event.getLevel();
      BlockPos pos = event.getPos();
      Fluid f1 = event.getFirstFluid();
      Fluid f2 = event.getSecondFluid();
      if ((f1 != Fluids.WATER || f2 != Fluids.LAVA) && (f2 != Fluids.WATER || f1 != Fluids.LAVA)) {
         if (f1 == Fluids.LAVA && FluidHelper.hasBlockState(f2)) {
            Supplier<BlockState> lavaInteraction = DesiresFluids.getLavaInteractions(FluidHelper.convertToFlowing(f2).defaultFluidState(), level, pos);
            if (lavaInteraction != null) {
               event.setState(lavaInteraction.get());
            }
         } else if (f2 == Fluids.LAVA && FluidHelper.hasBlockState(f1)) {
            Supplier<BlockState> lavaInteraction = DesiresFluids.getLavaInteractions(FluidHelper.convertToFlowing(f1).defaultFluidState(), level, pos);
            if (lavaInteraction != null) {
               event.setState(lavaInteraction.get());
            }
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGH)
   public static void handlePipeSpillCollisionFallback(Spill event) {
      Level level = event.getLevel();
      BlockPos pos = event.getPos();
      Fluid pf = event.getPipeFluid();
      Fluid wf = event.getWorldFluid();
      if (pf == Fluids.LAVA) {
         Supplier<BlockState> lavaInteraction = DesiresFluids.getLavaInteractions(wf.defaultFluidState(), level, pos);
         if (lavaInteraction != null) {
            event.setState(lavaInteraction.get());
         }
      } else if (wf == Fluids.FLOWING_LAVA && FluidHelper.hasBlockState(pf)) {
         Supplier<BlockState> lavaInteraction = DesiresFluids.getLavaInteractions(FluidHelper.convertToFlowing(pf).defaultFluidState(), level, pos);
         if (lavaInteraction != null) {
            event.setState(lavaInteraction.get());
         }
      }
   }
}
