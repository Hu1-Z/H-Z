package com.moulberry.axiom.mixinplugin;

import com.llamalad7.mixinextras.MixinExtrasBootstrap;
import com.moulberry.axiom.Axiom;
import com.moulberry.axiοm.utils.Authorization;
import com.moulberry.mixinconstraints.MixinConstraints;
import com.moulberry.mixinconstraints.mixin.MixinConstraintsBootstrap;
import java.util.List;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class AxiomMixinPlugin implements IMixinConfigPlugin {
   private String mixinPackage;

   public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
      return this.mixinPackage != null && !mixinClassName.startsWith(this.mixinPackage) ? true : MixinConstraints.shouldApplyMixin(mixinClassName);
   }

   public void onLoad(String mixinPackage) {
      this.mixinPackage = mixinPackage;
      MixinExtrasBootstrap.init();
      MixinConstraintsBootstrap.init(mixinPackage);
      Axiom.LOGGER.info("Loading Mixin Plugin for " + Authorization.getUserAgent());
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
   }

   public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
   }
}
