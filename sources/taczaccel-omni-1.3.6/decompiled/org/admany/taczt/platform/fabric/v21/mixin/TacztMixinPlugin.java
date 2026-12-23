package org.admany.taczt.platform.fabric.v21.mixin;

import java.io.InputStream;
import java.util.List;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import org.admany.taczt.platform.fabric.v21.PlatformMods;
import org.admany.taczt.platform.fabric.v21.core.PoseStackCompatibility;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class TacztMixinPlugin implements IMixinConfigPlugin {
   private static final boolean OPTIMIZATIONS_ENABLED = Boolean.parseBoolean(System.getProperty("taczt.optimizations.enabled", "true"));
   private static final boolean FRAME_ONLY_BENCHMARK = Boolean.getBoolean("taczt.benchmark.frameOnly");
   private static final boolean DETAILED_PROFILING = Boolean.getBoolean("taczt.profile.render") || Boolean.getBoolean("taczt.profile.bullets");
   private static final Set<String> PROFILING_MIXINS = Set.of(
      "LuaAnimationProfileMixin",
      "AnimationChannelProfileMixin",
      "ScopeRenderProfileMixin",
      "AttachmentLookupProfileMixin",
      "BedrockModelMixin",
      "BedrockGunModelProfileMixin",
      "EntityBulletRenderProfileMixin",
      "GunItemRenderProfileMixin"
   );
   private static final Set<String> ARCANA_RENDER_MIXINS = Set.of(
      "AttachmentRenderMixin", "BedrockModelMixin", "BedrockGunModelMixin", "EntityBulletRenderProfileMixin"
   );
   private static final Set<String> ACCELERATED_RENDERING_MIXINS = Set.of("AcceleratedBedrockPartCacheMixin", "AcceleratedRenderStateMixin");

   public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
      try {
         Class.forName("net.fabricmc.loader.api.FabricLoader", false, TacztMixinPlugin.class.getClassLoader());
      } catch (ClassNotFoundException wrongLoader) {
         return false;
      }

      if (mixinClassName.endsWith(".GpuWindowContextMixin") && FabricLoader.getInstance().isModLoaded("sodium")) {
         return false;
      }

      if (mixinClassName.endsWith(".MeshLoaderEventsMixin")) {
         return TacztMixinPlugin.class.getClassLoader().getResource("com/example/taczmeshloader/render/ShaderStateTracker.class") != null;
      }

      String simpleName = mixinClassName.substring(mixinClassName.lastIndexOf(46) + 1);
      boolean modernAttachmentApi = hasModernAttachmentRenderApi();
      if (!hasNativePassThroughBlockCache() || !simpleName.equals("BlockRayTraceMixin") && !simpleName.equals("TaczConfigLifecycleMixin")) {
         Set<String> legacyRenderMixins = Set.of(
            "AttachmentRenderMixin",
            "BedrockModelMixin",
            "GpuBedrockModelMixin",
            "BedrockModelDelegateListMixin",
            "BedrockPartMixin",
            "FunctionalBedrockPartMixin",
            "ScopeGeometryMixin",
            "HandRenderMixin"
         );
         Set<String> modernRenderMixins = Set.of(
            "AttachmentRenderModernMixin",
            "BedrockModelModernMixin",
            "GpuBedrockModelModernMixin",
            "BedrockModelDelegateListModernMixin",
            "BedrockPartModernMixin",
            "FunctionalBedrockPartModernMixin",
            "ScopeGeometryModernMixin",
            "HandRenderModernMixin"
         );
         if (legacyRenderMixins.contains(simpleName) && modernAttachmentApi) {
            return false;
         } else if (modernRenderMixins.contains(simpleName) && !modernAttachmentApi) {
            return false;
         } else if (mixinClassName.endsWith(".IrisCompositeProfileMixin")
            || mixinClassName.endsWith(".IrisFinalProfileMixin")
            || mixinClassName.endsWith(".IrisShadowProfileMixin")) {
            return Boolean.getBoolean("taczt.profile.passes")
               && TacztMixinPlugin.class.getClassLoader().getResource("net/irisshaders/iris/pipeline/CompositeRenderer.class") != null;
         } else if (!OPTIMIZATIONS_ENABLED) {
            return Boolean.getBoolean("taczt.benchmark.firstperson")
               && (
                  simpleName.equals("GpuMinecraftLifecycleMixin")
                     || simpleName.equals(modernAttachmentApi ? "GpuBedrockModelModernMixin" : "GpuBedrockModelMixin")
                     || Boolean.getBoolean("taczt.profile.passes")
                        && simpleName.equals(modernAttachmentApi ? "ScopeGeometryModernMixin" : "ScopeGeometryMixin")
               );
         } else if (simpleName.equals("BedrockGunModelMixin") && modernAttachmentApi) {
            return false;
         } else if (simpleName.equals("PoseStackMixin") && !PoseStackCompatibility.useLocalPool(TacztMixinPlugin.class.getClassLoader())) {
            return false;
         } else if (simpleName.equals("MeshLoaderConsumerMixin")) {
            return Boolean.parseBoolean(System.getProperty("taczt.render.meshLoader", "true"))
               && TacztMixinPlugin.class.getClassLoader().getResource("com/example/taczmeshloader/core/PolyMesh.class") != null;
         } else if (simpleName.equals("IrisShaderSourceMixin")) {
            return TacztMixinPlugin.class.getClassLoader().getResource("net/irisshaders/iris/pipeline/programs/ShaderCreator.class") != null;
         } else if (simpleName.equals("IrisDirectUniformMixin")) {
            return TacztMixinPlugin.class.getClassLoader().getResource("net/irisshaders/iris/pipeline/programs/ExtendedShader.class") != null;
         } else if (simpleName.equals("IrisDepthTargetsMixin")) {
            return TacztMixinPlugin.class.getClassLoader().getResource("net/irisshaders/iris/targets/Blaze3dRenderTargetExt.class") != null;
         } else if (simpleName.equals("IrisScopeStencilMixin")) {
            return Boolean.getBoolean("taczt.render.scopeStencilEarly")
               && TacztMixinPlugin.class.getClassLoader().getResource("net/irisshaders/iris/pipeline/IrisRenderingPipeline.class") != null;
         } else if (simpleName.equals("AnimationChannelCursorMixin") && !Boolean.parseBoolean(System.getProperty("taczt.animation.cursor", "true"))) {
            return false;
         } else if (ACCELERATED_RENDERING_MIXINS.contains(simpleName) && !acceleratedRenderingLoaded()) {
            return false;
         } else if (PROFILING_MIXINS.contains(simpleName) && !DETAILED_PROFILING) {
            return false;
         } else {
            return !arcanaLoaded()
               ? !FRAME_ONLY_BENCHMARK || !PROFILING_MIXINS.contains(simpleName)
               : !ARCANA_RENDER_MIXINS.contains(simpleName) && (!FRAME_ONLY_BENCHMARK || !PROFILING_MIXINS.contains(simpleName));
         }
      } else {
         return false;
      }
   }

   private static boolean hasModernAttachmentRenderApi() {
      String classResource = "com/tacz/guns/client/model/functional/AttachmentRender.class";
      String methodDescriptor = "(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;Lcom/tacz/guns/api/item/attachment/AttachmentType;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;IILnet/minecraft/client/renderer/MultiBufferSource;Ljava/util/function/Consumer;)V";
      ClassLoader loader = TacztMixinPlugin.class.getClassLoader();

      try (InputStream stream = loader == null ? null : loader.getResourceAsStream(classResource)) {
         if (stream == null) {
            return false;
         }

         ClassNode target = new ClassNode();
         new ClassReader(stream).accept(target, 7);
         return target.methods.stream().anyMatch(method -> method.name.equals("renderAttachment") && method.desc.equals(methodDescriptor));
      } catch (Exception ignored) {
         return false;
      }
   }

   static boolean hasNativePassThroughBlockCache() {
      String classResource = "com/tacz/guns/config/util/AmmoBlockConfigRead.class";
      String methodDescriptor = "(Lnet/minecraft/world/level/block/state/BlockState;)Z";
      ClassLoader loader = TacztMixinPlugin.class.getClassLoader();

      try (InputStream stream = loader == null ? null : loader.getResourceAsStream(classResource)) {
         if (stream == null) {
            return false;
         }

         ClassNode target = new ClassNode();
         new ClassReader(stream).accept(target, 7);
         return target.methods.stream().anyMatch(method -> method.name.equals("canPassThrough") && method.desc.equals(methodDescriptor));
      } catch (Exception ignored) {
         return false;
      }
   }

   private static boolean acceleratedRenderingLoaded() {
      try {
         return PlatformMods.get().isLoaded("acceleratedrendering");
      } catch (Throwable ignored) {
         return false;
      }
   }

   private static boolean arcanaLoaded() {
      try {
         if (PlatformMods.get().isLoaded("taczexpands")) {
            return true;
         }
      } catch (Throwable var7) {
      }

      String[] markers = new String[]{"group/taczexpands/client/mixin/MixinBedrockGunModel.class", "group/taczexpands/coremod/TACZExpandsPlugin.class"};

      try {
         ClassLoader loader = TacztMixinPlugin.class.getClassLoader();
         if (loader != null) {
            for (String marker : markers) {
               if (loader.getResource(marker) != null) {
                  return true;
               }
            }
         }

         ClassLoader contextLoader = Thread.currentThread().getContextClassLoader();
         if (contextLoader != null) {
            for (String marker : markers) {
               if (contextLoader.getResource(marker) != null) {
                  return true;
               }
            }
         }

         return false;
      } catch (Throwable ignored) {
         return false;
      }
   }

   public void onLoad(String mixinPackage) {
   }

   public String getRefMapperConfig() {
      return null;
   }

   public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
   }

   public List<String> getMixins() {
      return null;
   }

   public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
      if (mixinClassName.endsWith(".MeshLoaderEventsMixin")) {
         ClassNode remapped = new ClassNode();
         targetClass.accept(
            new ClassRemapper(
               remapped,
               new Remapper() {
                  public String map(String name) {
                     String old = "cn/sh1rocu/tacz/api/event/RenderTickEvent";
                     return !name.equals(old) && !name.startsWith(old + "$")
                        ? name
                        : "cn/sh1rocu/simplebedrockmodel/api/event/RenderTickEvent" + name.substring(old.length());
                  }

                  public String mapFieldName(String owner, String name, String descriptor) {
                     return owner.equals("cn/sh1rocu/tacz/api/event/RenderTickEvent") && name.equals("CALLBACK") ? "EVENT" : name;
                  }
               }
            )
         );
         targetClass.fields = remapped.fields;
         targetClass.methods = remapped.methods;
      }
   }

   public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
   }
}
