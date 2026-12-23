package org.admany.taczt.platform.v21.client;

import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.api.item.builder.GunItemBuilder;
import com.tacz.guns.client.input.AimKey;
import com.tacz.guns.compat.iris.IrisCompat;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.admany.taczt.platform.v21.TacztForge;
import org.admany.taczt.platform.v21.client.gpu.GpuGunRenderer;
import org.admany.taczt.platform.v21.client.gpu.GunGpuBackend;
import org.admany.taczt.platform.v21.client.gpu.IrisDirectSource;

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
         Minecraft mc = Minecraft.getInstance();
         if (mc.level != null && mc.player != null && mc.getOverlay() == null) {
            if (started == 0L) {
               if (!IrisCompat.isUsingRenderPack()) {
                  throw new IllegalStateException("Shader smoke requires an active shaderpack");
               }

               if (IrisDirectSource.enabled()) {
                  throw new IllegalStateException("Shader smoke must use the default shader sources");
               }

               mc.setScreen(null);
               mc.player.getInventory().setItem(0, gun(mc));
               mc.player.getInventory().selected = 0;
               IntegratedServer server = mc.getSingleplayerServer();
               UUID id = mc.player.getUUID();
               if (server != null) {
                  server.execute(() -> {
                     ServerPlayer player = server.getPlayerList().getPlayer(id);
                     if (player != null) {
                        player.getInventory().setItem(0, gun(mc));
                        player.getInventory().selected = 0;
                        player.inventoryMenu.broadcastChanges();
                     }
                  });
               }

               GpuGunRenderer.use(GpuGunRenderer.Mode.GPU);
               captures = GpuGunRenderer.captures;
               checks = GunGpuBackend.stateChecks;
               yaw = mc.player.getYRot();
               started = System.nanoTime();
               TacztForge.logBenchmark("SHADER_SMOKE_START gpu=GPU sourcePatch=false");
            }

            int next = (int)((System.nanoTime() - started) / 4000000000L);
            IClientPlayerGunOperator operator = IClientPlayerGunOperator.fromLocalPlayer(mc.player);
            if (next != phase) {
               if (phase == 1) {
                  Screenshot.grab(
                     mc.gameDirectory,
                     "taczt-shader-scope.png",
                     mc.getMainRenderTarget(),
                     message -> TacztForge.logBenchmark("SHADER_SMOKE_SCREENSHOT " + message.getString())
                  );
               }

               phase = next;
               AimKey.AIM_KEY.setDown(phase == 1);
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
               mc.player.setYRot(yaw + (float)Math.sin(seconds * 2.0) * 45.0F);
               mc.player.setXRot((float)Math.sin(seconds) * 10.0F);
            }

            if (phase >= 4) {
               if (GpuGunRenderer.captures > captures && GunGpuBackend.stateChecks > checks && aimingFrames != 0) {
                  Screenshot.grab(
                     mc.gameDirectory,
                     "taczt-shader-held.png",
                     mc.getMainRenderTarget(),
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
                  AimKey.AIM_KEY.setDown(false);
                  operator.aim(false);
                  IntegratedServer server = mc.getSingleplayerServer();
                  if (server != null) {
                     server.halt(false);
                  }

                  mc.disconnect(new TitleScreen());
                  mc.stop();
               } else {
                  throw new IllegalStateException("Shader smoke missed GPU draws, state checks or aiming: " + GpuGunRenderer.diagnostics());
               }
            }
         }
      }
   }

   private static ItemStack gun(Minecraft mc) {
      return GunItemBuilder.create()
         .setId(ResourceLocation.parse("tacz:m4a1"))
         .setAmmoCount(0)
         .putAttachment(AttachmentType.SCOPE, ResourceLocation.parse("tacz:scope_acog_ta31"))
         .build(mc.level.registryAccess());
   }
}
