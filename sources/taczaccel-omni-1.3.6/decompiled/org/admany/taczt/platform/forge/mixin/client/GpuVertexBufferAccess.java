package org.admany.taczt.platform.forge.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem.AutoStorageIndexBuffer;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(VertexBuffer.class)
public interface GpuVertexBufferAccess {
   @Accessor("vertexBufferId")
   int taczt$bufferId();

   @Accessor("format")
   void taczt$format(VertexFormat var1);

   @Accessor("sequentialIndices")
   void taczt$indices(AutoStorageIndexBuffer var1);

   @Accessor("indexCount")
   void taczt$count(int var1);

   @Accessor("mode")
   void taczt$mode(Mode var1);
}
