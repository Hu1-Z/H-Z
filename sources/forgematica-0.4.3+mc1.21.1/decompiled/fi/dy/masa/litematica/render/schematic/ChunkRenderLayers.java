package fi.dy.masa.litematica.render.schematic;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.renderer.RenderType;

public record ChunkRenderLayers() {
   public static final List<RenderType> LAYERS = getLayers();
   public static final List<OverlayRenderType> TYPES = getTypes();

   private static List<RenderType> getLayers() {
      List<RenderType> list = new ArrayList<>(RenderType.chunkBufferLayers());
      list.add(RenderType.waterMask());
      return list;
   }

   private static List<OverlayRenderType> getTypes() {
      return Arrays.stream(OverlayRenderType.values()).toList();
   }

   public static String getFriendlyName(RenderType layer) {
      String base = layer.toString();
      if (base.contains(":")) {
         String[] results1 = base.split(":", 2);
         if (results1[0].contains("[")) {
            String[] results2 = results1[0].split("\\[");
            return layer.mode().name() + "/" + results2[1];
         } else {
            return layer.mode().name() + "/" + results1[0];
         }
      } else {
         return layer.mode().name() + "/" + base;
      }
   }
}
