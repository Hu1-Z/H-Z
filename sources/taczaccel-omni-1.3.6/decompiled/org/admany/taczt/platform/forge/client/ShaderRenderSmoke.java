package org.admany.taczt.platform.forge.client;

import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.api.item.builder.GunItemBuilder;
import com.tacz.guns.client.input.AimKey;
import com.tacz.guns.compat.oculus.OculusCompat;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.admany.taczt.platform.forge.TacztForge;
import org.admany.taczt.platform.forge.client.gpu.GpuGunRenderer;
import org.admany.taczt.platform.forge.client.gpu.GunGpuBackend;
import org.admany.taczt.platform.forge.client.gpu.IrisDirectSource;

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
         Minecraft mc = Minecraft.m_91087_();
         if (mc.f_91073_ != null && mc.f_91074_ != null && mc.m_91265_() == null) {
            if (started == 0L) {
               if (!OculusCompat.isUsingRenderPack()) {
                  throw new IllegalStateException("Shader smoke requires an active shaderpack");
               }

               if (IrisDirectSource.enabled()) {
                  throw new IllegalStateException("Shader smoke must use the default shader sources");
               }

               mc.m_91152_(null);
               mc.f_91074_.m_150109_().m_6836_(0, gun(mc));
               mc.f_91074_.m_150109_().f_35977_ = 0;
               IntegratedServer server = mc.m_91092_();
               UUID id = mc.f_91074_.m_20148_();
               if (server != null) {
                  server.execute(() -> {
                     ServerPlayer player = server.m_6846_().m_11259_(id);
                     if (player != null) {
                        player.m_150109_().m_6836_(0, gun(mc));
                        player.m_150109_().f_35977_ = 0;
                        player.f_36095_.m_38946_();
                     }
                  });
               }

               GpuGunRenderer.use(GpuGunRenderer.Mode.GPU);
               captures = GpuGunRenderer.captures;
               checks = GunGpuBackend.stateChecks;
               yaw = mc.f_91074_.m_146908_();
               started = System.nanoTime();
               TacztForge.logBenchmark("SHADER_SMOKE_START gpu=GPU sourcePatch=false");
            }

            int next = (int)((System.nanoTime() - started) / 4000000000L);
            IClientPlayerGunOperator operator = IClientPlayerGunOperator.fromLocalPlayer(mc.f_91074_);
            if (next != phase) {
               if (phase == 1) {
                  Screenshot.m_92295_(
                     mc.f_91069_, "taczt-shader-scope.png", mc.m_91385_(), message -> TacztForge.logBenchmark("SHADER_SMOKE_SCREENSHOT " + message.getString())
                  );
               }

               phase = next;
               AimKey.AIM_KEY.m_7249_(phase == 1);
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
               mc.f_91074_.m_146922_(yaw + (float)Math.sin(seconds * 2.0) * 45.0F);
               mc.f_91074_.m_146926_((float)Math.sin(seconds) * 10.0F);
            }

            if (phase >= 4) {
               if (GpuGunRenderer.captures > captures && GunGpuBackend.stateChecks > checks && aimingFrames != 0) {
                  Screenshot.m_92295_(
                     mc.f_91069_, "taczt-shader-held.png", mc.m_91385_(), message -> TacztForge.logBenchmark("SHADER_SMOKE_SCREENSHOT " + message.getString())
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
                  AimKey.AIM_KEY.m_7249_(false);
                  operator.aim(false);
                  IntegratedServer server = mc.m_91092_();
                  if (server != null) {
                     server.m_7570_(false);
                  }

                  mc.m_91320_(new TitleScreen());
                  mc.m_91395_();
               } else {
                  throw new IllegalStateException("Shader smoke missed GPU draws, state checks or aiming: " + GpuGunRenderer.diagnostics());
               }
            }
         }
      }
   }

   private static ItemStack gun(Minecraft mc) {
      return GunItemBuilder.create()
         .setId(new ResourceLocation("tacz:m4a1"))
         .setAmmoCount(0)
         .putAttachment(AttachmentType.SCOPE, new ResourceLocation("tacz:scope_acog_ta31"))
         .build();
   }
}
