package dev.rilith.swinginglanterns.client.ui.platform;

import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;

public final class LinkOpener {
   private LinkOpener() {
   }

   public static void open(String url, Screen parent) {
      ConfirmLinkScreen.confirmLinkNow(parent, url);
   }
}
