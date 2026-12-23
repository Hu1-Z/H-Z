package noppes.npcs.shared.client.model.util;

import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderStateShard.ShaderStateShard;
import net.minecraft.client.renderer.RenderStateShard.TransparencyStateShard;
import net.minecraft.client.renderer.RenderType.CompositeState;
import org.joml.Vector4f;

public class CustomRenderStates extends RenderStateShard {
   public static final Vector4f WHITE = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
   public static VertexFormat POS_COL_TEX_LIGHT_FADE_NORMAL;
   public static VertexFormat POS_COL_TEX_NORMAL;
   public static final VertexFormat POS_TEX_NORMAL = VertexFormat.builder()
      .add("Position", VertexFormatElement.POSITION)
      .add("UV0", VertexFormatElement.UV0)
      .add("Normal", VertexFormatElement.NORMAL)
      .padding(1)
      .build();
   protected static final TransparencyStateShard ADDITIVE_TRANSPARENCY = new TransparencyStateShard("lm_additive_transparency", () -> {
      RenderSystem.enableBlend();
      RenderSystem.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE);
   }, () -> {
      RenderSystem.disableBlend();
      RenderSystem.defaultBlendFunc();
   });
   protected static final TransparencyStateShard SUBTRACTIVE_TRANSPARENCY = new TransparencyStateShard("lm_subtractive_transparency", () -> {
      RenderSystem.enableBlend();
      RenderSystem.blendFunc(SourceFactor.DST_COLOR, DestFactor.ONE_MINUS_SRC_ALPHA);
   }, () -> {
      RenderSystem.disableBlend();
      RenderSystem.defaultBlendFunc();
   });
   private static final RenderType[] OBJ_RENDER_TYPES = new RenderType[CustomRenderStates.BLEND.values().length * 2];
   public static final RenderType OBJ_OUTLINE_RENDER_TYPE;
   protected static final ShaderStateShard RENDERTYPE_ENTITY_CUTOUT_SHADER;

   public CustomRenderStates(String p_i225973_1_, Runnable p_i225973_2_, Runnable p_i225973_3_) {
      super(p_i225973_1_, p_i225973_2_, p_i225973_3_);
   }

   public static RenderType getObjVBORenderType(int blending, boolean glow) {
      return OBJ_RENDER_TYPES[blending << 1 | (glow ? 1 : 0)];
   }

   static {
      for (CustomRenderStates.BLEND blend : CustomRenderStates.BLEND.values()) {
         for (int glow = 0; glow < 2; glow++) {
            OBJ_RENDER_TYPES[blend.id * 2 + glow] = RenderType.create(
               "lm_obj_" + blend.toString() + (glow == 1 ? "_glow" : ""),
               POS_TEX_NORMAL,
               Mode.TRIANGLES,
               256,
               true,
               false,
               CompositeState.builder()
                  .setTransparencyState(
                     blend == CustomRenderStates.BLEND.ADD
                        ? ADDITIVE_TRANSPARENCY
                        : (blend == CustomRenderStates.BLEND.SUB ? SUBTRACTIVE_TRANSPARENCY : TRANSLUCENT_TRANSPARENCY)
                  )
                  .setCullState(NO_CULL)
                  .setLightmapState(LIGHTMAP)
                  .setOverlayState(OVERLAY)
                  .createCompositeState(false)
            );
         }
      }

      OBJ_OUTLINE_RENDER_TYPE = RenderType.create(
         "lm_obj_outline_no_cull",
         POS_TEX_NORMAL,
         Mode.TRIANGLES,
         256,
         true,
         false,
         CompositeState.builder().setDepthTestState(NO_DEPTH_TEST).setCullState(NO_CULL).setOutputState(OUTLINE_TARGET).createCompositeState(false)
      );
      RENDERTYPE_ENTITY_CUTOUT_SHADER = new ShaderStateShard(GameRenderer::getRendertypeEntityCutoutShader);
   }

   public enum BLEND {
      NORMAL(0),
      ADD(1),
      SUB(2);

      public final int id;

      BLEND(int value) {
         this.id = value;
      }

      public int getValue() {
         return this.id;
      }
   }
}
