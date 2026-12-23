package top.cnpcplus.transport.client;

import java.util.List;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;

public interface ITransportPanelUI {
   String cnpcplus$getSelected();

   void cnpcplus$setSelected(String var1);

   List<String> cnpcplus$getVisibleNames();

   int cnpcplus$getOffset();

   void cnpcplus$setOffset(int var1);

   CompoundTag cnpcplus$getMeta(String var1);

   default String cnpcplus$getDisplay(String name) {
      return name;
   }

   default void cnpcplus$removeLocations(Set<Integer> ids) {
   }
}
