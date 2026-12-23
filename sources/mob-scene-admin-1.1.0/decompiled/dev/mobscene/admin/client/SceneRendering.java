package dev.mobscene.admin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.client.event.RenderLivingEvent.Post;
import net.neoforged.neoforge.client.event.RenderLivingEvent.Pre;

final class SceneRendering {
   private static final Map<UUID, SceneRendering.Pose> POSES = new HashMap<>();
   private static final Map<LivingEntity, SceneRendering.RenderState> RENDERING = new IdentityHashMap<>();

   private SceneRendering() {
   }

   static void pose(CompoundTag var0) {
      ClientLevel var1 = Minecraft.getInstance().level;
      if (var1 != null && var0.hasUUID("mob") && var0.hasUUID("token")) {
         POSES.put(var0.getUUID("mob"), new SceneRendering.Pose(var0.getUUID("token"), var0.getFloat("yaw"), var1.getGameTime() + 260L + 40L));
      }
   }

   static void unpose(CompoundTag var0) {
      if (var0.hasUUID("mob") && var0.hasUUID("token")) {
         POSES.computeIfPresent(var0.getUUID("mob"), (var1, var2) -> (SceneRendering.Pose)(var2.token().equals(var0.getUUID("token")) ? null : var2));
      }
   }

   static void expire() {
      ClientLevel var0 = Minecraft.getInstance().level;
      if (var0 != null && !POSES.isEmpty()) {
         long var1 = var0.getGameTime();
         POSES.values().removeIf(var2 -> var2.expires() < var1);
      }
   }

   static void before(Pre<?, ?> var0) {
      LivingEntity var1 = var0.getEntity();
      SceneRendering.Pose var2 = POSES.get(var1.getUUID());
      if (var2 != null && !RENDERING.containsKey(var1)) {
         HumanoidModel var3 = var0.getRenderer().getModel() instanceof HumanoidModel var4 ? var4 : null;
         PoseStack var6 = var0.getPoseStack();
         RENDERING.put(
            var1,
            new SceneRendering.RenderState(
               var1.yBodyRot, var1.yBodyRotO, var1.yHeadRot, var1.yHeadRotO, var1.getXRot(), var1.xRotO, var3, var3 != null && var3.crouching, var6
            )
         );
         var1.yBodyRot = var1.yBodyRotO = var1.yHeadRot = var1.yHeadRotO = var2.yaw();
         var1.setXRot(48.0F);
         var1.xRotO = 48.0F;
         if (var3 != null) {
            var3.crouching = true;
         } else {
            var6.pushPose();
            var6.scale(1.0F, 0.78F, 1.0F);
         }
      }
   }

   static void after(Post<?, ?> var0) {
      SceneRendering.RenderState var1 = RENDERING.remove(var0.getEntity());
      if (var1 != null) {
         var1.restore(var0.getEntity());
      }
   }

   static void reset() {
      POSES.clear();
      RENDERING.clear();
   }

   private record Pose(UUID token, float yaw, long expires) {
   }

   private record RenderState(
      float body, float oldBody, float head, float oldHead, float pitch, float oldPitch, HumanoidModel<?> humanoid, boolean crouching, PoseStack stack
   ) {
      void restore(LivingEntity var1) {
         var1.yBodyRot = this.body;
         var1.yBodyRotO = this.oldBody;
         var1.yHeadRot = this.head;
         var1.yHeadRotO = this.oldHead;
         var1.setXRot(this.pitch);
         var1.xRotO = this.oldPitch;
         if (this.humanoid != null) {
            this.humanoid.crouching = this.crouching;
         } else {
            this.stack.popPose();
         }
      }
   }
}
