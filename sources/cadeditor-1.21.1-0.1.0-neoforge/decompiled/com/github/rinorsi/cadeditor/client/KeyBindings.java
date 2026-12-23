package com.github.rinorsi.cadeditor.client;

import net.minecraft.client.KeyMapping;

public final class KeyBindings {
   private static final KeyMapping editorKey = new KeyMapping("cadeditor.key.editor", 73, "cadeditor");
   private static final KeyMapping nbtEditorKey = new KeyMapping("cadeditor.key.nbt_editor", 78, "cadeditor");
   private static final KeyMapping snbtEditorKey = new KeyMapping("cadeditor.key.snbt_editor", 82, "cadeditor");
   private static final KeyMapping vaultKey = new KeyMapping("cadeditor.key.vault", 74, "cadeditor");

   public static KeyMapping getEditorKey() {
      return editorKey;
   }

   public static KeyMapping getNBTEditorKey() {
      return nbtEditorKey;
   }

   public static KeyMapping getSNBTEditorKey() {
      return snbtEditorKey;
   }

   public static KeyMapping getVaultKey() {
      return vaultKey;
   }
}
