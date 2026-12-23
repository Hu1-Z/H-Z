package com.moulberry.axiom.mixin.render;

import com.moulberry.axiom.hooks.WorldRenderHook;
import com.moulberry.axiom.render.ChunkRenderOverrider;
import com.moulberry.mixinconstraints.annotations.IfModAbsent;
import net.minecraft.class_2338;
import net.minecraft.class_8679;
import net.minecraft.class_846.class_849;
import net.minecraft.class_846.class_851;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@IfModAbsent(value = "sodium", aliases = "embeddium")
@Mixin(class_8679.class)
public class MixinSectionOcclusionGraphWithoutSodium {
   @Redirect(
      method = "method_52825",
      require = 1,
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_846$class_851;method_3677()Lnet/minecraft/class_846$class_849;")
   )
   public class_849 updateRenderChunks_checkEmpty(class_851 instance) {
      class_2338 origin = instance.method_3670();
      return ChunkRenderOverrider.isOverridingSection(origin.method_10263() >> 4, origin.method_10264() >> 4, origin.method_10260() >> 4)
         ? WorldRenderHook.VERY_VISIBLE_CHUNK
         : instance.method_3677();
   }
}
