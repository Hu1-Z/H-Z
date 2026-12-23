package dev.rilith.swinginglanterns.client.ui.core;

import dev.rilith.swinginglanterns.client.ui.preview.PreviewBlock;
import dev.rilith.swinginglanterns.client.ui.preview.PreviewCapabilities;
import dev.rilith.swinginglanterns.client.ui.schema.Translator;
import java.util.Map;

public interface UiPlatform extends Translator {
   long millis();

   String languageCode();

   @Override
   String tr(String var1, Object... var2);

   boolean has(String var1);

   void playSound(String var1, float var2, float var3);

   void openLink(String var1);

   boolean inWorld();

   Boolean lanternPassThroughStatus();

   Boolean addonPassThroughStatus(String var1);

   void rebuildChunks();

   boolean reducedMotion();

   boolean hideLightningFlashes();

   String minecraftVersion();

   String loaderName();

   boolean textureExists(UiTexture var1);

   boolean itemExists(String var1);

   void narrate(String var1);

   Map<PreviewBlock, Object> previewStates();

   PreviewCapabilities previewCapabilities();

   void close();

   int heldModifiers();
}
