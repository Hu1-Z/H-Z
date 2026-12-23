package bin.cnpcplus.mixin.leakfix;

import java.util.Map;
import noppes.npcs.controllers.data.MarkData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = MarkData.class, remap = false)
public interface MarkDataAccessor {
   @Accessor("dataMap")
   static Map<Integer, MarkData> cnpcplus$dataMap() {
      throw new AssertionError("mixin");
   }
}
