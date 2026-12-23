package com.moulberry.axiom.world_modification;

import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.ClientEvents;
import com.moulberry.axiom.packets.SupportedProtocol;
import com.moulberry.axiom.restrictions.AxiomPermission;
import java.util.Set;
import net.minecraft.class_2487;
import net.minecraft.class_2586;
import net.minecraft.class_2591;
import net.minecraft.class_7225.class_7874;
import org.jetbrains.annotations.Nullable;

public class ClientBlockEntitySerializer {
   private static final class_2487 EMPTY = new class_2487();
   private static final Set<class_2591<?>> NO_DATA = Set.of(
      class_2591.field_11901, class_2591.field_11898, class_2591.field_11900, class_2591.field_16413, class_2591.field_11910
   );
   private static final Set<class_2591<?>> CLIENT_DATA = Set.of(
      class_2591.field_11911,
      class_2591.field_40330,
      class_2591.field_11890,
      class_2591.field_11913,
      class_2591.field_11905,
      class_2591.field_11895,
      class_2591.field_11906,
      class_2591.field_11902,
      class_2591.field_16549,
      class_2591.field_42780
   );

   @Nullable
   public static class_2487 serialize(class_2586 blockEntity, class_7874 provider) {
      class_2591<?> type = blockEntity.method_11017();
      if (NO_DATA.contains(type)) {
         return EMPTY;
      } else {
         return !CLIENT_DATA.contains(type)
               && AxiomClient.hasPermission(AxiomPermission.CHUNK_REQUESTBLOCKENTITY)
               && ClientEvents.serverSupportsProtocol(SupportedProtocol.REQUEST_CHUNK)
            ? null
            : blockEntity.method_38244(provider);
      }
   }
}
