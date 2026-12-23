package org.admany.taczt.platform.fabric.v21.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem.class_5590;
import net.minecraft.class_291;
import net.minecraft.class_293;
import net.minecraft.class_293.class_5596;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(class_291.class)
public interface GpuVertexBufferAccess {
   @Accessor("vertexBufferId")
   int taczt$bufferId();

   @Accessor("format")
   void taczt$format(class_293 var1);

   @Accessor("sequentialIndices")
   void taczt$indices(class_5590 var1);

   @Accessor("indexCount")
   void taczt$count(int var1);

   @Accessor("mode")
   void taczt$mode(class_5596 var1);
}
