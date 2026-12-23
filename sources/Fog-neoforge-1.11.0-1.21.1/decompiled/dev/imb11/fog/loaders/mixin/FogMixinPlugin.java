package dev.imb11.fog.loaders.mixin;

import com.google.common.collect.ImmutableMap;
import dev.imb11.fog.client.FogClient;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class FogMixinPlugin implements IMixinConfigPlugin {
   @NotNull
   private static final Supplier<Boolean> TRUE = () -> true;
   @NotNull
   private static final String SODIUM_MOD_ID = "sodium";
   @NotNull
   private static final String EMBEDDIUM_MOD_ID = "embeddium";
   @NotNull
   private static final Map<String, Supplier<Boolean>> CONDITIONS = ImmutableMap.of(
      "dev.imb11.fog.mixin.client.rendering.WorldRendererMixin",
      (Supplier<Boolean>)() -> !FogClient.isModInstalled("sodium") && !FogClient.isModInstalled("embeddium")
   );

   public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
      return CONDITIONS.getOrDefault(mixinClassName, TRUE).get();
   }

   public void onLoad(String mixinPackage) {
   }

   @Nullable
   public String getRefMapperConfig() {
      return null;
   }

   public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
   }

   @Nullable
   public List<String> getMixins() {
      return null;
   }

   public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
   }

   public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
   }
}
