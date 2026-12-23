package com.railwayteam.railways.neoforge.asm;

import org.objectweb.asm.Label;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public class ContainerLevelAccessASM {
   public static void processNode(ClassNode classNode) {
      for (MethodNode node : classNode.methods) {
         if (node.name.equals("create") || node.name.equals("m_39289_")) {
            InsnList instructions = node.instructions;
            InsnList newInstructions = new InsnList();
            newInstructions.add(new VarInsnNode(25, 0));
            newInstructions.add(
               new MethodInsnNode(
                  184,
                  "com/railwayteam/railways/content/moving_bes/GuiBlockUtils",
                  "createNewGuiContraptionWorld",
                  "(Lnet/minecraft/world/level/Level;)Lcom/railwayteam/railways/content/moving_bes/GuiBlockLevelAccess;",
                  false
               )
            );
            newInstructions.add(new InsnNode(89));
            LabelNode label = new LabelNode(new Label());
            newInstructions.add(new JumpInsnNode(198, label));
            newInstructions.add(new InsnNode(176));
            newInstructions.add(label);
            newInstructions.add(new InsnNode(87));
            instructions.insertBefore(instructions.getFirst(), newInstructions);
         }
      }
   }
}
