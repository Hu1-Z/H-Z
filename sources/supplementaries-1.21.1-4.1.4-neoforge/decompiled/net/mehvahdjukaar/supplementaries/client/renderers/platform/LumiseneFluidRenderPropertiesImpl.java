package net.mehvahdjukaar.supplementaries.client.renderers.platform;

import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import net.mehvahdjukaar.supplementaries.client.LumiseneFluidRenderProperties;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer.FogMode;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import org.joml.Vector3f;

public class LumiseneFluidRenderPropertiesImpl extends LumiseneFluidRenderProperties implements IClientFluidTypeExtensions {
   public ResourceLocation getFlowingTexture() {
      return SINGLE_FLOWING_TEXTURE;
   }

   public ResourceLocation getStillTexture() {
      return SINGLE_STILL_TEXTURE;
   }

   public ResourceLocation getRenderOverlayTexture(Minecraft mc) {
      return UNDERWATER_TEXTURE;
   }

   public Vector3f modifyFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance, float darkenWorldAmount, Vector3f fluidFogColor) {
      return new Vector3f(1.0F, 0.9647059F, 0.8156863F);
   }

   public void modifyFogRender(Camera camera, FogMode mode, float renderDistance, float partialTick, float nearDistance, float farDistance, FogShape shape) {
      RenderSystem.setShaderFogStart(0.1F);
      RenderSystem.setShaderFogEnd(8.0F);
   }
}
