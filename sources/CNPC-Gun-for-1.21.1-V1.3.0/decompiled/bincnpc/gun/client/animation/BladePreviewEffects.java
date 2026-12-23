package bincnpc.gun.client.animation;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Map;
import java.util.WeakHashMap;
import mods.flammpfeil.slashblade.RegistryEvents;
import mods.flammpfeil.slashblade.capability.slashblade.BladeStateAccess;
import mods.flammpfeil.slashblade.entity.EntityAbstractSummonedSword;
import mods.flammpfeil.slashblade.entity.EntitySlashEffect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.util.Mth;
import noppes.npcs.entity.EntityNPCInterface;

public final class BladePreviewEffects {
   private static final Map<EntityNPCInterface, BladePreviewEffects.Visual> VISUALS = new WeakHashMap<>();

   private BladePreviewEffects() {
   }

   public static void start(EntityNPCInterface npc, JsonObject info, JsonObject parameters, int duration) {
      if (npc.getId() < 0 && npc.level().isClientSide) {
         String type = info.get("type").getAsString();
         if (!type.equals("SPECIAL_ATTACK") && !type.equals("PHANTOM_SWORD")) {
            VISUALS.remove(npc);
         } else {
            VISUALS.put(npc, new BladePreviewEffects.Visual(npc, info, parameters, duration));
         }
      }
   }

   public static void clear(EntityNPCInterface npc) {
      VISUALS.remove(npc);
   }

   public static void tick(EntityNPCInterface npc) {
      BladePreviewEffects.Visual visual = VISUALS.get(npc);
      if (visual != null && ++visual.age > visual.duration + visual.delay) {
         VISUALS.remove(npc);
      }
   }

   public static void render(EntityNPCInterface npc, PoseStack pose, MultiBufferSource buffers, int light, float partialTick) {
      BladePreviewEffects.Visual visual = VISUALS.get(npc);
      if (visual != null && visual.age >= visual.delay) {
         float elapsed = visual.age - visual.delay + partialTick;
         float progress = Mth.clamp(elapsed / Math.max(1, visual.duration - visual.delay), 0.0F, 1.0F);
         EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
         pose.pushPose();

         try {
            pose.translate(0.0, 1.5, 0.0);
            pose.scale(1.0F, -1.0F, 1.0F);
            if (visual.kind.startsWith("phantom:")) {
               EntityRenderer<? super EntityAbstractSummonedSword> renderer = dispatcher.getRenderer(visual.sword);

               for (int i = 0; i < visual.count; i++) {
                  double angle = i * Math.PI * 2.0 / visual.count + elapsed * 0.16;
                  double x = Math.cos(angle) * 0.85;
                  double y = 1.1 + Math.sin(angle) * 0.25;
                  double z = Math.sin(angle) * 0.7;
                  float yaw = (float)Math.toDegrees(angle);
                  float pitch = 0.0F;
                  if (visual.kind.contains("rain")) {
                     x = (i % 6 - 2.5) * 0.3;
                     y = 2.6 - progress * 2.0 + i / 6 * 0.15;
                     z = -0.4;
                     yaw = 0.0F;
                     pitch = -90.0F;
                  } else if (visual.kind.contains("blistering")) {
                     x = (i % 2 == 0 ? 1 : -1) * (0.7 - i / 2 * 0.05);
                     y = 1.3 + i / 2 * 0.12;
                     z = -progress * 1.5;
                     yaw = 0.0F;
                  } else if (visual.kind.contains("basic") || visual.kind.contains("spiral_fire")) {
                     x = (i % 2 == 0 ? 1 : -1) * 0.5;
                     y = 1.3;
                     z = -progress * 2.0F;
                     yaw = 0.0F;
                  }

                  visual.sword.setYRot(yaw);
                  visual.sword.yRotO = yaw;
                  visual.sword.setXRot(pitch);
                  visual.sword.xRotO = pitch;
                  visual.sword.setRoll(i * 360.0F / visual.count);
                  pose.pushPose();
                  pose.translate(x, y, z);

                  try {
                     renderer.render(visual.sword, yaw, partialTick, pose, buffers, light);
                  } finally {
                     pose.popPose();
                  }
               }
            } else {
               EntityRenderer<? super EntitySlashEffect> renderer = dispatcher.getRenderer(visual.slash);
               int cuts = !visual.kind.contains("judgement") && !visual.kind.contains("native_super") ? 1 : 3;
               visual.slash.tickCount = 2 + (int)elapsed % 9;

               for (int i = 0; i < cuts; i++) {
                  visual.slash.setRotationRoll(i * 60.0F - 30.0F);
                  visual.slash.setRotationOffset(i * 90.0F);
                  pose.pushPose();
                  pose.translate(0.0, 1.05 + i * 0.08, -0.35);

                  try {
                     renderer.render(visual.slash, 0.0F, partialTick, pose, buffers, light);
                  } finally {
                     pose.popPose();
                  }
               }
            }
         } finally {
            pose.popPose();
         }
      }
   }

   private static final class Visual {
      final EntityAbstractSummonedSword sword;
      final EntitySlashEffect slash;
      final String kind;
      final int count;
      final int duration;
      final int delay;
      int age;

      Visual(EntityNPCInterface npc, JsonObject info, JsonObject parameters, int duration) {
         this.kind = info.has("backend") ? info.get("backend").getAsString() : "";
         this.duration = Mth.clamp(duration, 1, 2400);
         this.delay = parameters.has("delay") ? Mth.clamp(parameters.get("delay").getAsInt(), 0, 100) : 0;
         this.count = parameters.has("count")
            ? Mth.clamp(parameters.get("count").getAsInt(), 1, 32)
            : (this.kind.contains("rain") ? 18 : (this.kind.contains("basic") ? 1 : 8));
         int color = BladeStateAccess.of(npc.getMainHandItem()).map(state -> state.getColorCode()).orElse(7838207);
         this.sword = new EntityAbstractSummonedSword(RegistryEvents.SummonedSword, npc.level());
         this.sword.setId(-2);
         this.sword.setColor(color);
         this.sword.setDamage(0.0);
         this.sword.setNoClip(true);
         this.slash = new EntitySlashEffect(RegistryEvents.SlashEffect, npc.level());
         this.slash.setId(-3);
         this.slash.setColor(color);
         this.slash.setDamage(0.0);
         this.slash.setMute(true);
         this.slash.setNoClip(true);
         this.slash.setRank(5.0F);
         this.slash.setLifetime(12);
         this.slash.setBaseSize(0.5F);
      }
   }
}
