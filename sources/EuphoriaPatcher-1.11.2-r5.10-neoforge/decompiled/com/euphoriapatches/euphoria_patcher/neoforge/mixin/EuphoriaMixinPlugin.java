package com.euphoriapatches.euphoria_patcher.neoforge.mixin;

import java.util.List;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class EuphoriaMixinPlugin implements IMixinConfigPlugin {
   public static final String MODERN_IRIS_CLASS = "net.irisshaders.iris.gl.shader.StandardMacros";
   public static final String IRIS_HEADER_ENTRY_CLASS = "net.irisshaders.iris.gui.element.ShaderPackOptionList$HeaderEntry";
   public static final String IRIS_SHADER_PROPERTIES_CLASS = "net.irisshaders.iris.shaderpack.properties.ShaderProperties";
   public static final String IRIS_OPTION_MENU_ELEMENT_CLASS = "net.irisshaders.iris.shaderpack.option.menu.OptionMenuElement";
   public static final String IRIS_OPTION_MENU_CONTAINER_CLASS = "net.irisshaders.iris.shaderpack.option.menu.OptionMenuContainer";
   public static final String IRIS_PROFILE_ELEMENT_WIDGET_CLASS = "net.irisshaders.iris.gui.element.widget.ProfileElementWidget";
   public static final String IRIS_PACK_RENDER_TARGETS_CLASS = "net.irisshaders.iris.shaderpack.properties.PackRenderTargetDirectives";
   public static final String RENDER_TYPE_CLASS = "net.minecraft.client.renderer.rendertype.RenderType";
   public static final String ENDER_DRAGON_RENDERER_CLASS = "net.minecraft.client.renderer.entity.EnderDragonRenderer";
   public static final String RENDER_STATE_SHARD_CLASS = "net.minecraft.client.renderer.RenderStateShard";
   public static final String MACE_ITEM_CLASS = "net.minecraft.world.item.MaceItem";
   public static final String PARTICLE_UTILS_CLASS = "net.minecraft.util.ParticleUtils";
   public static final String MULTI_PLAYER_GAME_MODE_CLASS = "net.minecraft.client.multiplayer.MultiPlayerGameMode";
   public static final String IRIS_EXCLUSIVE_UNIFORMS_CLASS = "net.irisshaders.iris.uniforms.IrisExclusiveUniforms";
   public static final String PREPARED_RENDER_TYPE_CLASS = "net.minecraft.client.renderer.rendertype.PreparedRenderType";
   public static final String IRIS_EXTENDED_DATA_HELPER_CLASS = "net.irisshaders.iris.vertices.ExtendedDataHelper";
   public static final String MODERN_SHADER_PACK_CLASS = "net.irisshaders.iris.shaderpack.ShaderPack";
   public static final String MODERN_PIPELINE_MANAGER_CLASS = "net.irisshaders.iris.pipeline.PipelineManager";
   public static final String NATIVE_IMAGE_CLASS = "com.mojang.blaze3d.platform.NativeImage";
   public static final String SCREENSHOT_CLASS = "net.minecraft.client.Screenshot";
   public static final String RENDER_SYSTEM_CLASS = "com.mojang.blaze3d.systems.RenderSystem";
   public static final String IRIS_PIPELINES_CLASS = "net.irisshaders.iris.pipeline.IrisPipelines";
   public static final String SHADER_INSTANCE_CLASS = "net.minecraft.client.renderer.ShaderInstance";
   public static final String IRIS_SHADER_PACK_SCREEN_CLASS = "net.irisshaders.iris.gui.screen.ShaderPackScreen";
   public static final String MODERN_IRIS_MAIN_CLASS = "net.irisshaders.iris.Iris";

   public void onLoad(String mixinPackage) {
   }

   public String getRefMapperConfig() {
      return null;
   }

   public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
      if (mixinClassName.contains("IrisModernStandardMacrosMixin")) {
         return this.checkClassExists("net.irisshaders.iris.gl.shader.StandardMacros");
      }

      if (mixinClassName.contains("IrisHeaderEntryMixin")) {
         return this.checkClassExists("net.irisshaders.iris.gui.element.ShaderPackOptionList$HeaderEntry");
      }

      if (mixinClassName.contains("IrisModernShaderPropertiesMixin")) {
         return this.checkClassExists("net.irisshaders.iris.shaderpack.properties.ShaderProperties");
      }

      if (mixinClassName.contains("IrisModernOptionMenuElementMixin")) {
         return this.checkClassExists("net.irisshaders.iris.shaderpack.option.menu.OptionMenuElement");
      }

      if (mixinClassName.contains("IrisModernOptionMenuContainerMixin")) {
         return this.checkClassExists("net.irisshaders.iris.shaderpack.option.menu.OptionMenuContainer");
      }

      if (mixinClassName.contains("IrisModernProfileElementWidgetMixin")) {
         return this.checkClassExists("net.irisshaders.iris.gui.element.widget.ProfileElementWidget");
      }

      if (mixinClassName.contains("IrisModernPackRenderTargetDirectivesMixin")) {
         return this.checkClassExists("net.irisshaders.iris.shaderpack.properties.PackRenderTargetDirectives");
      }

      if (mixinClassName.contains("EnderDragonRendererMixin")) {
         return this.checkClassExists("net.minecraft.client.renderer.entity.EnderDragonRenderer")
            && this.checkClassExists("net.minecraft.client.renderer.RenderStateShard");
      }

      if (mixinClassName.contains("RenderTypeMixin")) {
         return this.checkClassExists("net.minecraft.client.renderer.rendertype.RenderType")
            && !this.checkClassExists("net.minecraft.client.renderer.RenderStateShard");
      }

      if (mixinClassName.contains("MaceParticlesMixin")) {
         return this.checkClassExists("net.minecraft.util.ParticleUtils") && this.checkClassExists("net.minecraft.world.item.MaceItem");
      }

      if (mixinClassName.contains("MultiPlayerGameModeMixin")) {
         return this.checkClassExists("net.minecraft.client.multiplayer.MultiPlayerGameMode") && this.checkClassExists("net.minecraft.world.item.MaceItem");
      }

      if (mixinClassName.contains("IrisModernExclusiveUniformsMixin")) {
         return this.checkClassExists("net.irisshaders.iris.uniforms.IrisExclusiveUniforms");
      }

      if (mixinClassName.contains("PreparedRenderTypeMixin")) {
         return this.checkClassExists("net.minecraft.client.renderer.rendertype.PreparedRenderType");
      }

      if (mixinClassName.contains("IrisModernExtendedDataHelperMixin")) {
         return this.checkClassExists("net.irisshaders.iris.vertices.ExtendedDataHelper");
      }

      if (mixinClassName.contains("IrisModernShaderPackMixin")) {
         return this.checkClassExists("net.irisshaders.iris.shaderpack.ShaderPack");
      }

      if (mixinClassName.contains("IrisModernPipelineManagerMixin")) {
         return this.checkClassExists("net.irisshaders.iris.pipeline.PipelineManager");
      }

      if (mixinClassName.contains("NativeImageMixin")) {
         return this.checkClassExists("com.mojang.blaze3d.platform.NativeImage");
      }

      if (mixinClassName.contains("IrisPipelinesTransformMixin")) {
         return this.checkClassExists("net.irisshaders.iris.pipeline.IrisPipelines");
      }

      if (!mixinClassName.contains("RenderSystemShaderTransformMixin")) {
         if (mixinClassName.contains("ScreenshotMixin")) {
            return this.checkClassExists("net.minecraft.client.Screenshot");
         } else if (mixinClassName.contains("IrisShaderPackScreenMixin")) {
            return this.checkClassExists("net.irisshaders.iris.gui.screen.ShaderPackScreen");
         } else if (mixinClassName.contains("SodiumMessagePopup")) {
            return this.checkClassExists("net.irisshaders.iris.gui.screen.ShaderPackScreen");
         } else if (mixinClassName.contains("IrisModernErrorReportMixin")) {
            return this.checkClassExists("net.irisshaders.iris.Iris");
         } else {
            return mixinClassName.contains("IrisConfigPropertiesMixin") ? this.checkClassExists("net.irisshaders.iris.Iris") : true;
         }
      } else {
         return this.checkClassExists("com.mojang.blaze3d.systems.RenderSystem") && this.checkClassExists("net.minecraft.client.renderer.ShaderInstance");
      }
   }

   private boolean checkClassExists(String className) {
      String resourceName = className.replace('.', '/') + ".class";
      return this.getClass().getClassLoader().getResource(resourceName) != null;
   }

   public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
   }

   public List<String> getMixins() {
      return null;
   }

   public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
   }

   public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
   }
}
