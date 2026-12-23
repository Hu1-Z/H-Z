package com.moulberry.axiom.packets;

import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.editor.EditorWarningType;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_5455;

public class AxiomClientboundEditorWarning implements AxiomClientboundPacket {
   private static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:editor_warning");
   private final EditorWarningType warningType;
   private final boolean enabled;

   public AxiomClientboundEditorWarning(EditorWarningType warningType, boolean enabled) {
      this.warningType = warningType;
      this.enabled = enabled;
   }

   public AxiomClientboundEditorWarning(class_2540 friendlyByteBuf) {
      this.warningType = (EditorWarningType)friendlyByteBuf.method_10818(EditorWarningType.class);
      this.enabled = friendlyByteBuf.readBoolean();
   }

   @Override
   public class_2960 packetIdentifier() {
      return IDENTIFIER;
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      friendlyByteBuf.method_10817(this.warningType);
      friendlyByteBuf.method_52964(this.enabled);
   }

   @Override
   public void handle(class_310 client, class_5455 registryAccess) {
      if (this.enabled) {
         EditorUI.warnings.add(this.warningType);
      } else {
         EditorUI.warnings.remove(this.warningType);
      }
   }

   public static void register() {
      AxiomClientboundPacket.register(IDENTIFIER, AxiomClientboundEditorWarning::new);
   }
}
