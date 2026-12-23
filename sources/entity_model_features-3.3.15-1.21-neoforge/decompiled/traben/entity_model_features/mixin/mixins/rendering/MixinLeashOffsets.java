package traben.entity_model_features.mixin.mixins.rendering;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.Map;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import traben.entity_model_features.utils.EMFEntity;

@Mixin(EntityRenderer.class)
public class MixinLeashOffsets {
   private static final String METHOD = "renderLeash";
   @Unique
   private boolean foundQuadLeashHolderOffsets = false;

   @ModifyExpressionValue(
      method = "renderLeash",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getLeashOffset(F)Lnet/minecraft/world/phys/Vec3;")
   )
   private Vec3 emf$leash(Vec3 original, @Local(ordinal = 0, argsOnly = true) Entity leashable) {
      return this.leashModify(original, "", ((EMFEntity)leashable).emf$getVariableMap(), false);
   }

   @ModifyExpressionValue(
      method = "renderLeash",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getRopeHoldPosition(F)Lnet/minecraft/world/phys/Vec3;")
   )
   private Vec3 emf$leashHold(Vec3 original, @Local(ordinal = 1, argsOnly = true) Entity roper) {
      return this.leashModify(original, "", ((EMFEntity)roper).emf$getVariableMap(), true);
   }

   @Unique
   private Vec3 leashModify(Vec3 original, String variant, Map<String, Float> variable, boolean holder) {
      String type = holder ? "_holder" : "";
      Float modifiedX = variable.getOrDefault("render.leash" + type + "_offset_x" + variant, 0.0F);
      Float modifiedY = variable.getOrDefault("render.leash" + type + "_offset_y" + variant, 0.0F);
      Float modifiedZ = variable.getOrDefault("render.leash" + type + "_offset_z" + variant, 0.0F);
      if (modifiedX == 0.0F && modifiedY == 0.0F && modifiedZ == 0.0F) {
         return original;
      }

      this.foundQuadLeashHolderOffsets = true;
      return original.add(modifiedX.floatValue(), modifiedY.floatValue(), modifiedZ.floatValue());
   }
}
