package org.admany.taczt.platform.fabric.v21.client;

import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.api.item.builder.GunItemBuilder;
import com.tacz.guns.client.input.AimKey;
import com.tacz.guns.compat.iris.IrisCompat;
import java.util.UUID;
import net.minecraft.class_1132;
import net.minecraft.class_1799;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_318;
import net.minecraft.class_3222;
import net.minecraft.class_442;
import org.admany.taczt.platform.fabric.v21.TacztForge;
import org.admany.taczt.platform.fabric.v21.client.gpu.GpuGunRenderer;
import org.admany.taczt.platform.fabric.v21.client.gpu.GunGpuBackend;
import org.admany.taczt.platform.fabric.v21.client.gpu.IrisDirectSource;

public final class ShaderRenderSmoke {
   private static final boolean ENABLED = Boolean.getBoolean("taczt.smoke.shader");
   private static long started;
   private static long captures;
   private static long checks;
   private static int phase = -1;
   private static int aimingFrames;
   private static float yaw;
   private static boolean stopped;

   private ShaderRenderSmoke() {
   }

   public static void frame() {
      if (ENABLED && !stopped) {
         class_310 mc = class_310.method_1551();
         if (mc.field_1687 != null && mc.field_1724 != null && mc.method_18506() == null) {
            if (started == 0L) {
               if (!IrisCompat.isUsingRenderPack()) {
                  throw new IllegalStateException("Shader smoke requires an active shaderpack");
               }

               if (IrisDirectSource.enabled()) {
                  throw new IllegalStateException("Shader smoke must use the default shader sources");
               }

               mc.method_1507(null);
               mc.field_1724.method_31548().method_5447(0, gun(mc));
               mc.field_1724.method_31548().field_7545 = 0;
               class_1132 server = mc.method_1576();
               UUID id = mc.field_1724.method_5667();
               if (server != null) {
                  server.execute(() -> {
                     class_3222 player = server.method_3760().method_14602(id);
                     if (player != null) {
                        player.method_31548().method_5447(0, gun(mc));
                        player.method_31548().field_7545 = 0;
                        player.field_7498.method_7623();
                     }
                  });
               }

               GpuGunRenderer.use(GpuGunRenderer.Mode.GPU);
               captures = GpuGunRenderer.captures;
               checks = GunGpuBackend.stateChecks;
               yaw = mc.field_1724.method_36454();
               started = System.nanoTime();
               TacztForge.logBenchmark("SHADER_SMOKE_START gpu=GPU sourcePatch=false");
            }

            int next = (int)((System.nanoTime() - started) / 4000000000L);
            IClientPlayerGunOperator operator = IClientPlayerGunOperator.fromLocalPlayer(mc.field_1724);
            if (next != phase) {
               if (phase == 1) {
                  class_318.method_22690(
                     mc.field_1697,
                     "taczt-shader-scope.png",
                     mc.method_1522(),
                     message -> TacztForge.logBenchmark("SHADER_SMOKE_SCREENSHOT " + message.getString())
                  );
               }

               phase = next;
               AimKey.AIM_KEY.method_23481(phase == 1);
               operator.aim(phase == 1);
               if (phase == 3) {
                  operator.reload();
               }

               TacztForge.logBenchmark("SHADER_SMOKE_PHASE " + phase);
            }

            if (operator.getClientAimingProgress(1.0F) > 0.9F) {
               aimingFrames++;
            }

            if (phase == 2) {
               double seconds = (System.nanoTime() - started) / 1.0E9;
               mc.field_1724.method_36456(yaw + (float)Math.sin(seconds * 2.0) * 45.0F);
               mc.field_1724.method_36457((float)Math.sin(seconds) * 10.0F);
            }

            if (phase >= 4) {
               if (GpuGunRenderer.captures > captures && GunGpuBackend.stateChecks > checks && aimingFrames != 0) {
                  class_318.method_22690(
                     mc.field_1697,
                     "taczt-shader-held.png",
                     mc.method_1522(),
                     message -> TacztForge.logBenchmark("SHADER_SMOKE_SCREENSHOT " + message.getString())
                  );
                  TacztForge.logBenchmark(
                     "SHADER_SMOKE_PASS captures="
                        + (GpuGunRenderer.captures - captures)
                        + " stateChecks="
                        + (GunGpuBackend.stateChecks - checks)
                        + " aimingFrames="
                        + aimingFrames
                        + " "
                        + GpuGunRenderer.diagnostics()
                  );
                  stopped = true;
                  AimKey.AIM_KEY.method_23481(false);
                  operator.aim(false);
                  class_1132 server = mc.method_1576();
                  if (server != null) {
                     server.method_3747(false);
                  }

                  mc.method_56134(new class_442());
                  mc.method_1592();
               } else {
                  throw new IllegalStateException("Shader smoke missed GPU draws, state checks or aiming: " + GpuGunRenderer.diagnostics());
               }
            }
         }
      }
   }

   private static class_1799 gun(class_310 mc) {
      return GunItemBuilder.create()
         .setId(class_2960.method_60654("tacz:m4a1"))
         .setAmmoCount(0)
         .putAttachment(AttachmentType.SCOPE, class_2960.method_60654("tacz:scope_acog_ta31"))
         .build(mc.field_1687.method_30349());
   }
}
