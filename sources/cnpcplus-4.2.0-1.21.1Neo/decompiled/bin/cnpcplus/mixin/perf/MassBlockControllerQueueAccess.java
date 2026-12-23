package bin.cnpcplus.mixin.perf;

import java.util.Queue;
import noppes.npcs.controllers.MassBlockController;
import noppes.npcs.controllers.MassBlockController.IMassBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = MassBlockController.class, remap = false)
public interface MassBlockControllerQueueAccess {
   @Accessor(value = "queue", remap = false)
   static Queue<IMassBlock> cnpcplus$getQueue() {
      throw new AssertionError("Mixin accessor 未被应用");
   }
}
