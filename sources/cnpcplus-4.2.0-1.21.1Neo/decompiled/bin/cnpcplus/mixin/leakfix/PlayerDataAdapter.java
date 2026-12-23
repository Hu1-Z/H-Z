package bin.cnpcplus.mixin.leakfix;

import java.util.Map;
import noppes.npcs.controllers.data.PlayerData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = PlayerData.class, remap = false)
public interface PlayerDataAdapter {
   @Accessor("dataMap")
   static Map<Integer, PlayerData> cnpcplus$dataMap() {
      throw new AssertionError("mixin");
   }
}
