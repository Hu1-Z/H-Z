package org.admany.taczt.platform.forge.mixin.client;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.DefaultedVertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import org.admany.taczt.platform.forge.client.BedrockCubeCompiler;
import org.admany.taczt.platform.forge.client.PackedGunVertexSink;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(BufferBuilder.class)
public abstract class PackedGunBufferMixin extends DefaultedVertexConsumer implements PackedGunVertexSink {
   @Shadow
   private ByteBuffer f_85648_;
   @Shadow
   private int f_85652_;
   @Shadow
   private int f_85654_;
   @Shadow
   private int f_85656_;
   @Shadow
   private VertexFormat f_85658_;
   @Shadow
   private Mode f_85657_;
   @Shadow
   private boolean f_85661_;
   @Shadow
   private boolean f_85659_;
   @Shadow
   private boolean f_85660_;
   @Shadow
   private boolean f_166762_;

   @Shadow
   protected abstract void m_85722_(int var1);

   @Override
   public boolean taczt$writeCube(
      BedrockCubeCompiler.CompiledGeometry geometry, Pose pose, int light, int overlay, float red, float green, float blue, float alpha
   ) {
      if (this.f_85661_
         && this.f_85659_
         && this.f_85660_
         && !this.f_166762_
         && !this.f_85824_
         && this.f_85656_ == 0
         && this.f_85658_ == DefaultVertexFormat.f_85812_
         && this.f_85657_ == Mode.QUADS
         && this.f_85648_.order() == ByteOrder.LITTLE_ENDIAN
         && geometry.quads()) {
         int count = geometry.vertexCount();
         this.m_85722_(count * 36 + 36);
         BedrockCubeCompiler.pack(geometry, pose, this.f_85648_, this.f_85652_, light, overlay, red, green, blue, alpha);
         this.f_85652_ += count * 36;
         this.f_85654_ += count;
         return true;
      } else {
         return false;
      }
   }
}
