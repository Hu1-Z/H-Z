package com.railwayteam.railways.neoforge.mixin;

import com.railwayteam.railways.neoforge.asm.ContainerLevelAccessASM;
import com.railwayteam.railways.neoforge.asm.RollingModeEnumAdder;
import com.railwayteam.railways.util.ConditionalMixinManager;
import java.util.List;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class CRMixinPlugin implements IMixinConfigPlugin {
   public void onLoad(String mixinPackage) {
   }

   public String getRefMapperConfig() {
      return null;
   }

   public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
      return ConditionalMixinManager.shouldApply(mixinClassName);
   }

   public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
   }

   public List<String> getMixins() {
      return null;
   }

   public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
      if (targetClassName.equals("com.simibubi.create.content.contraptions.actors.roller.RollerBlockEntity$RollingMode")) {
         RollingModeEnumAdder.processRollingMode(targetClass);
      }
   }

   public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
      if (targetClassName.equals("net.minecraft.world.inventory.ContainerLevelAccess")) {
         ContainerLevelAccessASM.processNode(targetClass);
      }
   }
}
