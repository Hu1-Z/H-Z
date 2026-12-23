package org.admany.taczt.platform.fabric.v21.mixin.client;

import net.minecraft.class_4587.class_4665;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(class_4665.class)
public interface PoseNormalAccess {
   @Accessor("trustedNormals")
   boolean taczt$trustedNormals();

   @Accessor("trustedNormals")
   void taczt$trustedNormals(boolean var1);
}
