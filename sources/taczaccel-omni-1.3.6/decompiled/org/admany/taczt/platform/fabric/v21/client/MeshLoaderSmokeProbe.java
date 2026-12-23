package org.admany.taczt.platform.fabric.v21.client;

import java.util.Arrays;
import org.admany.taczt.platform.fabric.v21.TacztForge;

public final class MeshLoaderSmokeProbe {
   private static final boolean ENABLED = Boolean.getBoolean("taczt.smoke.mesh");
   private static boolean checked;

   private MeshLoaderSmokeProbe() {
   }

   public static void check() {
      if (ENABLED && !checked) {
         checked = true;

         try {
            Class<?> target = Class.forName("com.example.taczmeshloader.core.PolyMesh");
            if (Arrays.stream(target.getDeclaredMethods()).noneMatch(m -> m.getName().contains("taczt$"))) {
               throw new IllegalStateException("Mesh loader optimizer did not inject");
            }

            TacztForge.logBenchmark("MESH_MIXIN_PASS");
         } catch (ClassNotFoundException failure) {
            throw new IllegalStateException("Missing mesh loader for smoke test", failure);
         }
      }
   }
}
