package com.railwayteam.railways.util;

import com.railwayteam.railways.annotation.mixin.ConditionalMixin;
import com.railwayteam.railways.annotation.mixin.DevEnvMixin;
import com.railwayteam.railways.compat.Mods;
import com.railwayteam.railways.mixin.CRMixinPlugin;
import java.io.IOException;
import java.util.List;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;
import org.spongepowered.asm.service.MixinService;
import org.spongepowered.asm.util.Annotations;

public class ConditionalMixinManager {
   public static boolean shouldApply(String className) {
      try {
         ClassNode classNode = MixinService.getService().getBytecodeProvider().getClassNode(className);
         List<AnnotationNode> annotationNodes = classNode.visibleAnnotations;
         if (annotationNodes != null || classNode.methods != null && !classNode.methods.isEmpty()) {
            boolean shouldApply = true;
            if (annotationNodes != null) {
               for (AnnotationNode node : annotationNodes) {
                  if (node.desc.equals(Type.getDescriptor(ConditionalMixin.class))) {
                     List<Mods> mods = Annotations.getValue(node, "mods", true, Mods.class);
                     boolean applyIfPresent = (Boolean)Annotations.getValue(node, "applyIfPresent", Boolean.TRUE);
                     boolean anyModsLoaded = anyModsLoaded(mods);
                     shouldApply = anyModsLoaded == applyIfPresent;
                     CRMixinPlugin.LOGGER
                        .debug(
                           "{} is{}being applied because the mod(s) {} are{}loaded",
                           new Object[]{className, shouldApply ? " " : " not ", mods, anyModsLoaded ? " " : " not "}
                        );
                  }

                  if (node.desc.equals(Type.getDescriptor(DevEnvMixin.class))) {
                     shouldApply &= Utils.isDevEnv();
                     CRMixinPlugin.LOGGER
                        .debug(
                           "{} is{}being applied because it's marked with @DevEnvMixin and isDevEnv={}",
                           new Object[]{className, shouldApply ? " " : " not ", Utils.isDevEnv()}
                        );
                  }
               }
            }

            if (classNode.methods != null) {
               for (MethodNode method : classNode.methods) {
                  List<AnnotationNode> methodAnns = method.visibleAnnotations;
                  if (methodAnns != null) {
                     for (AnnotationNode node : methodAnns) {
                        if (node.desc.equals(Type.getDescriptor(DevEnvMixin.class))) {
                           shouldApply &= Utils.isDevEnv();
                           CRMixinPlugin.LOGGER
                              .debug(
                                 "{}#{} is{}being applied because the method is marked with @DevEnvMixin and isDevEnv={}",
                                 new Object[]{className, method.name, shouldApply ? " " : " not ", Utils.isDevEnv()}
                              );
                        }
                     }
                  }
               }
            }

            return shouldApply;
         } else {
            return true;
         }
      } catch (ClassNotFoundException | IOException e) {
         throw new RuntimeException(e);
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
}
