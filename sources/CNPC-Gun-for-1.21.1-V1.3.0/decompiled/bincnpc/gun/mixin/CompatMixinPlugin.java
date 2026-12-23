package bincnpc.gun.mixin;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.MixinService;

public final class CompatMixinPlugin implements IMixinConfigPlugin {
   public void onLoad(String mixinPackage) {
   }

   public String getRefMapperConfig() {
      return null;
   }

   public boolean shouldApplyMixin(String target, String mixin) {
      if (!mixin.contains(".compat.")) {
         return true;
      }

      try {
         if (mixin.endsWith("TaczAnimationAccess")) {
            MixinService.getService().getBytecodeProvider().getClassNode("dev.kosmx.playerAnim.core.data.KeyframeAnimation", true);
         }

         ClassNode node = MixinService.getService().getBytecodeProvider().getClassNode(target, true);
         return mixin.endsWith("TaczBurstMixin")
            ? node.methods
               .stream()
               .anyMatch(
                  method -> method.name.equals("modifyProperty")
                     && method.desc.equals("(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)Ljava/lang/Object;")
               )
            : true;
      } catch (ClassNotFoundException | IOException e) {
         return false;
      }
   }

   public void acceptTargets(Set<String> mine, Set<String> others) {
   }

   public List<String> getMixins() {
      return null;
   }

   public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {
   }

   public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {
   }
}
