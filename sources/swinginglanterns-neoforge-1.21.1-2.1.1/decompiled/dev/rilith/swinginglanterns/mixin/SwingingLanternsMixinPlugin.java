package dev.rilith.swinginglanterns.mixin;

import dev.rilith.swinginglanterns.util.LanternSuppressionAudit;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class SwingingLanternsMixinPlugin implements IMixinConfigPlugin {
   private static final Map<String, String> SKIP_WHEN_PRESENT = Map.of(
      "dev.rilith.swinginglanterns.mixin.client.WorldRendererMixin", "net.minecraftforge.client.model.data.ModelData"
   );
   private static final Map<String, List<String>> OPTIONAL_MIXINS = Map.ofEntries(
      Map.entry(
         "dev.rilith.swinginglanterns.mixin.client.sodium.SodiumBlockRendererMixin",
         List.of("net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer")
      ),
      Map.entry(
         "dev.rilith.swinginglanterns.mixin.client.sodium.SodiumModernBlockRendererMixin",
         List.of("net.caffeinemc.sodium.client.render.chunk.compile.pipeline.BlockRenderer")
      ),
      Map.entry(
         "dev.rilith.swinginglanterns.mixin.client.sodium.SodiumChunkBuilderMeshingTaskMixin",
         List.of("net.caffeinemc.mods.sodium.client.render.chunk.compile.tasks.ChunkBuilderMeshingTask")
      ),
      Map.entry("dev.rilith.swinginglanterns.mixin.client.sodium.SodiumLevelSliceMixin", List.of("net.caffeinemc.mods.sodium.client.world.LevelSlice")),
      Map.entry(
         "dev.rilith.swinginglanterns.mixin.client.sodium.SodiumCaffeinemcWorldSliceMixin", List.of("net.caffeinemc.mods.sodium.client.world.WorldSlice")
      ),
      Map.entry(
         "dev.rilith.swinginglanterns.mixin.client.sodium.SodiumLegacyBlockRendererMixin",
         List.of("me.jellysquid.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer")
      ),
      Map.entry(
         "dev.rilith.swinginglanterns.mixin.client.sodium.SodiumLegacyBlockRenderContextMixin",
         List.of("me.jellysquid.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderContext")
      ),
      Map.entry("dev.rilith.swinginglanterns.mixin.client.sodium.SodiumWorldSliceMixin", List.of("me.jellysquid.mods.sodium.client.world.WorldSlice")),
      Map.entry(
         "dev.rilith.swinginglanterns.neoforge.mixin.client.sodium.ForgeSodiumBlockRenderContextMixin",
         List.of("me.jellysquid.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderContext")
      ),
      Map.entry(
         "dev.rilith.swinginglanterns.mixin.client.sable.SableSubLevelRenderPlatformImplMixin",
         List.of("dev.ryanhcode.sable.fabric.platform.SableSubLevelRenderPlatformImpl", "dev.ryanhcode.sable.neoforge.platform.SableSubLevelRenderPlatformImpl")
      ),
      Map.entry(
         "dev.rilith.swinginglanterns.mixin.client.create.ClientContraptionMixin",
         List.of("com.simibubi.create.content.contraptions.render.ClientContraption", "com.zurrtum.create.client.content.contraptions.render.ClientContraption")
      ),
      Map.entry(
         "dev.rilith.swinginglanterns.mixin.client.create.ContraptionEntityRendererMixin",
         List.of(
            "com.simibubi.create.content.contraptions.render.ContraptionEntityRenderer",
            "com.zurrtum.create.client.content.contraptions.render.ContraptionEntityRenderer"
         )
      ),
      Map.entry(
         "dev.rilith.swinginglanterns.mixin.client.create.ContraptionVisualMixin",
         List.of("com.simibubi.create.content.contraptions.render.ContraptionVisual", "com.zurrtum.create.client.content.contraptions.render.ContraptionVisual")
      ),
      Map.entry(
         "dev.rilith.swinginglanterns.mixin.create.ContraptionCollidersMixin",
         List.of("com.simibubi.create.content.contraptions.Contraption", "com.zurrtum.create.content.contraptions.Contraption")
      ),
      Map.entry("dev.rilith.swinginglanterns.mixin.client.fwa.FwaSwingingBlockHelperMixin", List.of("fr.madu59.fwa.utils.SwingingBlockHelper"))
   );

   public void onLoad(String mixinPackage) {
   }

   public String getRefMapperConfig() {
      return null;
   }

   public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
      String skipWhenPresent = SKIP_WHEN_PRESENT.get(mixinClassName);
      if (skipWhenPresent != null && isClassPresent(skipWhenPresent)) {
         return false;
      }

      List<String> requiredClasses = OPTIONAL_MIXINS.get(mixinClassName);
      if (requiredClasses == null) {
         return true;
      }

      String normalizedTargetClassName = targetClassName.replace('/', '.');
      return !mixinClassName.startsWith("dev.rilith.swinginglanterns.mixin.client.sodium.")
            && !mixinClassName.startsWith("dev.rilith.swinginglanterns.mixin.client.fwa.")
         ? requiredClasses.contains(normalizedTargetClassName) && isClassPresent(normalizedTargetClassName)
         : requiredClasses.contains(normalizedTargetClassName);
   }

   public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
   }

   public List<String> getMixins() {
      return null;
   }

   public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
   }

   public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
      LanternSuppressionAudit.markApplied(mixinClassName);
   }

   private static boolean isClassPresent(String className) {
      String resourceName = className.replace('.', '/') + ".class";
      ClassLoader contextLoader = Thread.currentThread().getContextClassLoader();
      if (contextLoader != null && contextLoader.getResource(resourceName) != null) {
         return true;
      }

      ClassLoader fallbackLoader = SwingingLanternsMixinPlugin.class.getClassLoader();
      return fallbackLoader != null && fallbackLoader != contextLoader && fallbackLoader.getResource(resourceName) != null;
   }
}
