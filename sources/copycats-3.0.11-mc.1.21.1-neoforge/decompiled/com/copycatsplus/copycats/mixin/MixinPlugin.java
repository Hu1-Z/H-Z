package com.copycatsplus.copycats.mixin;

import com.copycatsplus.copycats.compat.Mods;
import com.copycatsplus.copycats.foundation.annotation.ModMixin;
import com.llamalad7.mixinextras.MixinExtrasBootstrap;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.MixinService;
import org.spongepowered.asm.util.Annotations;

public class MixinPlugin implements IMixinConfigPlugin {
   public static final Logger LOGGER = LoggerFactory.getLogger("Copycats+ | MixinPlugin");
   private boolean isFrameworkInstalled;

   public void onLoad(String mixinPackage) {
      MixinExtrasBootstrap.init();

      try {
         Class.forName("com.copycatsplus.copycats.Copycats", false, this.getClass().getClassLoader());
         this.isFrameworkInstalled = true;
      } catch (Exception e) {
         this.isFrameworkInstalled = false;
      }
   }

   public String getRefMapperConfig() {
      return null;
   }

   public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
      try {
         List<AnnotationNode> annotationNodes = MixinService.getService().getBytecodeProvider().getClassNode(mixinClassName).visibleAnnotations;
         if (annotationNodes == null) {
            return true;
         }

         boolean shouldApply = true;

         for (AnnotationNode node : annotationNodes) {
            if (node.desc.equals(Type.getDescriptor(ModMixin.class))) {
               List<Mods> mods = Annotations.getValue(node, "requiredMods", true, Mods.class);
               boolean applyIfPresent = (Boolean)Annotations.getValue(node, "applyIfPresent", Boolean.TRUE);
               boolean anyModsLoaded = anyModsLoaded(mods);
               shouldApply = anyModsLoaded == applyIfPresent;
               LOGGER.debug(
                  "{} is {} being applied because the mod(s) {} are {} loaded",
                  new Object[]{mixinClassName, shouldApply ? " " : " not ", mods, anyModsLoaded ? " " : " not "}
               );
            }
         }

         return shouldApply;
      } catch (ClassNotFoundException | IOException e) {
         LOGGER.error("An error occurred when checking if {} has the ModMixin annotation", mixinClassName, e);
         return this.isFrameworkInstalled;
      }
   }

   private static boolean anyModsLoaded(List<Mods> mods) {
      for (Mods mod : mods) {
         if (mod.isLoaded) {
            return true;
         }
      }

      return false;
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
