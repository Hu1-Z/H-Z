package dev.rilith.swinginglanterns.client.ui.platform;

import dev.rilith.swinginglanterns.client.ui.preview.PreviewCapabilities;

public final class PreviewVersion {
   public static final boolean BLOCK_ENTITY_PARTS = true;
   public static final boolean SIGN_TEXT = true;
   public static final boolean SIGN_BOARD_IS_BLOCK_MODEL = false;
   public static final PreviewCapabilities CAPABILITIES = new PreviewCapabilities(true, true, false, false);

   private PreviewVersion() {
   }
}
