package com.github.rinorsi.cadeditor.mixin;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.mixin.injection.InjectionPoint;

public final class CADEditorMixinPlugin implements IMixinConfigPlugin {
   private static final Logger LOGGER = LogManager.getLogger("CAD Editor");
   private static final String MIXIN_EXTRAS_BOOTSTRAP = "com.llamalad7.mixinextras.MixinExtrasBootstrap";

   public void onLoad(String mixinPackage) {
      try {
         Class<?> bootstrapClass = Class.forName("com.llamalad7.mixinextras.MixinExtrasBootstrap");
         Method initMethod = bootstrapClass.getMethod("init");
         initMethod.invoke(null);
         this.registerUppercaseMixinExtrasAliases();
      } catch (ClassNotFoundException var4) {
      } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException exception) {
         LOGGER.error("Failed to initialise Mixin Extras", exception);
         throw new IllegalStateException("Unable to bootstrap Mixin Extras", exception);
      }
   }

   private void registerUppercaseMixinExtrasAliases() {
      try {
         Field typesField = InjectionPoint.class.getDeclaredField("types");
         typesField.setAccessible(true);
         Map<String, Object> types = (Map<String, Object>)typesField.get(null);
         if (types == null || types.isEmpty()) {
            return;
         }

         Map<String, Object> aliases = new HashMap<>();

         for (Entry<String, Object> entry : types.entrySet()) {
            String id = entry.getKey();
            if (id.startsWith("mixinextras:")) {
               String uppercaseId = id.toUpperCase(Locale.ROOT);
               if (!types.containsKey(uppercaseId)) {
                  aliases.put(uppercaseId, entry.getValue());
               }
            }
         }

         if (aliases.isEmpty()) {
            return;
         }

         types.putAll(aliases);
         LOGGER.info("Registered {} uppercase alias(es) for Mixin Extras injection points", aliases.size());
      } catch (ReflectiveOperationException | RuntimeException exception) {
         LOGGER.warn("Failed to register uppercase aliases for Mixin Extras injection points", exception);
      }
   }

   public String getRefMapperConfig() {
      return null;
   }

   public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
      return true;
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
