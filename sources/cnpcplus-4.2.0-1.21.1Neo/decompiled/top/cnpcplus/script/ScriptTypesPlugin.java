package top.cnpcplus.script;

import java.util.List;
import java.util.Set;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class ScriptTypesPlugin implements IMixinConfigPlugin {
   public void onLoad(String mixinPackage) {
   }

   public String getRefMapperConfig() {
      return null;
   }

   public boolean shouldApplyMixin(String target, String mixin) {
      return true;
   }

   public void acceptTargets(Set<String> own, Set<String> others) {
   }

   public List<String> getMixins() {
      return null;
   }

   public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {
   }

   public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {
      if (mixin.equals("top.cnpcplus.mixin.MixinScriptTypes")) {
         String array = "[L" + node.name + ";";
         MethodNode init = node.methods.stream().filter(method -> method.name.equals("<clinit>")).findFirst().orElseThrow();
         AbstractInsnNode end = init.instructions.getLast();

         while (end.getOpcode() != 177) {
            end = end.getPrevious();
         }

         InsnList code = new InsnList();
         code.add(new TypeInsnNode(187, node.name));
         code.add(new InsnNode(89));
         code.add(new LdcInsnNode("TICKFIX"));
         code.add(new FieldInsnNode(178, node.name, "$VALUES", array));
         code.add(new InsnNode(190));
         code.add(new LdcInsnNode("tickfix"));
         code.add(new MethodInsnNode(183, node.name, "<init>", "(Ljava/lang/String;ILjava/lang/String;)V", false));
         code.add(new FieldInsnNode(178, node.name, "$VALUES", array));
         code.add(new MethodInsnNode(184, "top/cnpcplus/script/ExtraScriptHook", "register", "(L" + node.name + ";" + array + ")" + array, false));
         code.add(new FieldInsnNode(179, node.name, "$VALUES", array));
         init.instructions.insertBefore(end, code);
         init.maxStack = Math.max(init.maxStack, 5);
      }
   }
}
