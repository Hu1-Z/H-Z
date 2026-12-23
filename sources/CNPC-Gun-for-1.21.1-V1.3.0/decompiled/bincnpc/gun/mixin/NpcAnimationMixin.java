package bincnpc.gun.mixin;

import bincnpc.gun.client.animation.BladePreviewEffects;
import bincnpc.gun.client.animation.NpcAnimations;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.fml.ModList;
import noppes.npcs.client.renderer.RenderCustomNpc;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class NpcAnimationMixin {
   @Shadow
   protected EntityModel<?> model;

   @Unique
   private Model cnpcgun$visibleModel() {
      return (Model)(this instanceof RenderCustomNpc<?, ?> renderer && this.model != renderer.npcmodel ? renderer.otherModel : this.model);
   }

   @Inject(
      method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
      at = @At("HEAD")
   )
   private void cnpcgun$restoreBefore(LivingEntity living, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, CallbackInfo ci) {
      NpcAnimations.restore(this.cnpcgun$visibleModel());
   }

   @Inject(
      method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/EntityModel;setupAnim(Lnet/minecraft/world/entity/Entity;FFFFF)V", shift = Shift.AFTER)
   )
   private void cnpcgun$pose(LivingEntity living, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, CallbackInfo ci) {
      if (living instanceof EntityNPCInterface npc && this.cnpcgun$visibleModel() instanceof HumanoidModel<?> humanoid) {
         NpcAnimations.apply(npc, humanoid, partialTick);
         if (NpcAnimations.nativeRoot(npc)) {
            NpcAnimations.root(npc, pose, partialTick);
         }
      }
   }

   @Inject(
      method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V", ordinal = 0)
   )
   private void cnpcgun$beforePop(LivingEntity living, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, CallbackInfo ci) {
      if (living instanceof EntityNPCInterface npc && ModList.get().isLoaded("slashblade")) {
         BladePreviewEffects.render(npc, pose, buffers, light, partialTick);
      }
   }

   @Inject(
      method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
      at = @At("RETURN")
   )
   private void cnpcgun$restoreAfter(LivingEntity living, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, CallbackInfo ci) {
      NpcAnimations.restore(this.cnpcgun$visibleModel());
   }
}
