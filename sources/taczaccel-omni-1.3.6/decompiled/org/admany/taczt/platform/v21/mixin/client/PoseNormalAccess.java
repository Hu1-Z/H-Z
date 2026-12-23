package org.admany.taczt.platform.v21.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack.Pose;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Pose.class)
public interface PoseNormalAccess {
   @Accessor("trustedNormals")
   boolean taczt$trustedNormals();

   @Accessor("trustedNormals")
   void taczt$trustedNormals(boolean var1);
}
