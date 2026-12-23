package top.cnpcplus.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import noppes.npcs.client.renderer.RenderProjectile;
import noppes.npcs.entity.EntityProjectile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcplus.ranged.RangedSpinStore;

@Mixin(value = RenderProjectile.class, remap = false)
public class MixinRenderProjectileRoll {
   private static final String RENDER_METHOD = "render(Lnoppes/npcs/entity/EntityProjectile;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V";

   @Inject(
      method = "render(Lnoppes/npcs/entity/EntityProjectile;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;renderStatic(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;IILcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;I)V",
         ordinal = 0,
         shift = Shift.BEFORE
      ),
      require = 1,
      remap = false
   )
   private void cnpcplus$applyContinuousSpin(
      EntityProjectile projectile, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight, CallbackInfo ci
   ) {
      if (!projectile.isArrow() && projectile.is3D()) {
         float x = RangedSpinStore.angleOf(projectile, 0, partialTicks);
         float y = RangedSpinStore.angleOf(projectile, 1, partialTicks);
         float z = RangedSpinStore.angleOf(projectile, 2, partialTicks);
         if (x != 0.0F || y != 0.0F || z != 0.0F) {
            poseStack.mulPose(Axis.XP.rotationDegrees(x));
            poseStack.mulPose(Axis.YP.rotationDegrees(y));
            poseStack.mulPose(Axis.ZP.rotationDegrees(z));
         }
      }
   }
}
