package top.cnpcplus.transport.client;

import java.nio.file.Path;
import java.util.List;

public final class TransportDropHandler {
   private static volatile TransportDropHandler.DropTarget active;

   private TransportDropHandler() {
   }

   public static void setActive(TransportDropHandler.DropTarget target) {
      active = target;
   }

   public static void clear(TransportDropHandler.DropTarget target) {
      if (active == target) {
         active = null;
      }
   }

   public static void accept(List<Path> paths) {
      TransportDropHandler.DropTarget t = active;
      if (t != null && paths != null && !paths.isEmpty()) {
         t.cnpcplus$onDrop(paths);
      }
   }

   public interface DropTarget {
      void cnpcplus$onDrop(List<Path> var1);
   }
}
