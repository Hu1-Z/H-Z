package dev.rilith.swinginglanterns.client.ui.theme;

import dev.rilith.swinginglanterns.client.ui.addons.OfficialAddon;
import dev.rilith.swinginglanterns.client.ui.addons.OfficialAddons;
import dev.rilith.swinginglanterns.client.ui.core.UiCanvas;
import dev.rilith.swinginglanterns.client.ui.core.UiTexture;
import java.util.List;

public final class Sprites {
   private static final String GUI = "swinginglanterns:textures/gui/";
   public static final UiTexture UI = UiTexture.of("swinginglanterns:textures/gui/sl_ui.png", 128, 128);
   public static final UiTexture GLOW = UiTexture.of("swinginglanterns:textures/gui/sl_glow.png", 64, 64);
   public static final UiTexture LOGO_256 = UiTexture.of("swinginglanterns:textures/gui/logo/logo_256.png", 256, 39);
   public static final UiTexture LOGO_512 = UiTexture.of("swinginglanterns:textures/gui/logo/logo_512.png", 512, 79);
   public static final UiTexture LOGO_1024 = UiTexture.of("swinginglanterns:textures/gui/logo/logo_1024.png", 1024, 158);
   public static final UiTexture WORDMARK_256 = UiTexture.of("swinginglanterns:textures/gui/logo/wordmark_256.png", 256, 24);
   public static final UiTexture WORDMARK_512 = UiTexture.of("swinginglanterns:textures/gui/logo/wordmark_512.png", 512, 49);
   public static final UiTexture WORDMARK_1024 = UiTexture.of("swinginglanterns:textures/gui/logo/wordmark_1024.png", 1024, 97);
   public static final UiTexture ADDON_BELLS = UiTexture.of(OfficialAddons.BELLS.icon(), 128, 128);
   public static final UiTexture ADDON_SIGNS = UiTexture.of(OfficialAddons.SIGNS.icon(), 128, 128);
   public static final UiTexture ADDON_CHAINS = UiTexture.of(OfficialAddons.CHAINS.icon(), 128, 128);
   public static final float LOGO_ASPECT = 6.49F;
   public static final float WORDMARK_ASPECT = 10.53F;
   private static final float MIN_ASSET_RATIO = 0.9F;
   public static final Sprites.Sprite CHECK = icon8("check", 0);
   public static final Sprites.Sprite CHEVRON_RIGHT = icon8("chevron_right", 1);
   public static final Sprites.Sprite CHEVRON_DOWN = icon8("chevron_down", 2);
   public static final Sprites.Sprite CHEVRON_LEFT = icon8("chevron_left", 3);
   public static final Sprites.Sprite UNDO = icon8("undo", 4);
   public static final Sprites.Sprite REDO = icon8("redo", 5);
   public static final Sprites.Sprite RESET = icon8("reset", 6);
   public static final Sprites.Sprite LINK_OUT = icon8("link_out", 7);
   public static final Sprites.Sprite SEARCH = icon8("search", 8);
   public static final Sprites.Sprite EYE = icon8("eye", 9);
   public static final Sprites.Sprite EYE_OFF = icon8("eye_off", 10);
   public static final Sprites.Sprite CLOSE = icon8("close", 11);
   public static final Sprites.Sprite STAR = icon8("star", 12);
   public static final Sprites.Sprite LOCK = icon8("lock", 13);
   public static final Sprites.Sprite INFO = icon8("info", 14);
   public static final Sprites.Sprite PLUS = icon8("plus", 15);
   public static final Sprites.Sprite SUN = icon9("sun", 0);
   public static final Sprites.Sprite RAIN = icon9("rain", 1);
   public static final Sprites.Sprite STORM = icon9("storm", 2);
   public static final Sprites.Sprite SNOW = icon9("snow", 3);
   public static final Sprites.Sprite MOON = icon9("moon", 4);
   public static final Sprites.Sprite ROOF = icon9("roof", 5);
   public static final Sprites.Sprite GUST = icon9("gust", 6);
   public static final Sprites.Sprite BLAST = icon9("blast", 7);
   public static final Sprites.Sprite CAMERA_RESET = icon9("camera_reset", 8);
   public static final Sprites.Sprite KNOB = new Sprites.Sprite("knob", 0, 20, 8, 8);
   public static final Sprites.Sprite THUMB = new Sprites.Sprite("thumb", 9, 20, 6, 12);
   public static final Sprites.Sprite PILL_CAP_L = new Sprites.Sprite("pill_cap_l", 16, 20, 6, 12);
   public static final Sprites.Sprite PILL_CAP_R = new Sprites.Sprite("pill_cap_r", 23, 20, 6, 12);
   public static final Sprites.Sprite BADGE_CAP_L = new Sprites.Sprite("badge_cap_l", 30, 20, 4, 10);
   public static final Sprites.Sprite BADGE_CAP_R = new Sprites.Sprite("badge_cap_r", 35, 20, 4, 10);
   public static final Sprites.Sprite PIP = new Sprites.Sprite("pip", 40, 20, 4, 3);
   public static final Sprites.Sprite DIAMOND = new Sprites.Sprite("diamond", 45, 20, 3, 3);
   public static final Sprites.Sprite HOOK = new Sprites.Sprite("hook", 49, 20, 8, 12);
   public static final List<Sprites.Sprite> ALL = List.of(
      CHECK,
      CHEVRON_RIGHT,
      CHEVRON_DOWN,
      CHEVRON_LEFT,
      UNDO,
      REDO,
      RESET,
      LINK_OUT,
      SEARCH,
      EYE,
      EYE_OFF,
      CLOSE,
      STAR,
      LOCK,
      INFO,
      PLUS,
      SUN,
      RAIN,
      STORM,
      SNOW,
      MOON,
      ROOF,
      GUST,
      BLAST,
      CAMERA_RESET,
      KNOB,
      THUMB,
      PILL_CAP_L,
      PILL_CAP_R,
      BADGE_CAP_L,
      BADGE_CAP_R,
      PIP,
      DIAMOND,
      HOOK
   );

   private Sprites() {
   }

   public static void draw(UiCanvas c, Sprites.Sprite s, int x, int y, int argb) {
      c.blit(UI, x, y, s.w(), s.h(), s.u(), s.v(), s.w(), s.h(), argb);
   }

   public static void draw(UiCanvas c, Sprites.Sprite s, int x, int y, int w, int h, int argb) {
      c.blit(UI, x, y, w, h, s.u(), s.v(), s.w(), s.h(), argb);
   }

   public static void drawWhole(UiCanvas c, UiTexture t, int x, int y, int w, int h, int argb) {
      c.blit(t, x, y, w, h, 0.0F, 0.0F, t.width(), t.height(), argb);
   }

   public static Sprites.Logo logo(int screenW, int screenH, float physicalScale, boolean physicsBuild) {
      boolean full;
      int height;
      if (screenH < 240 || screenW < 400) {
         full = false;
         height = 12;
      } else if (!physicsBuild) {
         full = false;
         height = 14;
      } else if (screenH >= 360) {
         full = true;
         height = 26;
      } else if (screenH >= 270) {
         full = true;
         height = 22;
      } else {
         full = false;
         height = 14;
      }

      UiTexture texture = full
         ? pickAsset(height, physicalScale, LOGO_256, LOGO_512, LOGO_1024)
         : pickAsset(height, physicalScale, WORDMARK_256, WORDMARK_512, WORDMARK_1024);
      int width = Math.round(height * (full ? 6.49F : 10.53F));
      return new Sprites.Logo(texture, full, width, height);
   }

   public static UiTexture addonIcon(OfficialAddon addon) {
      if (addon == OfficialAddons.SIGNS) {
         return ADDON_SIGNS;
      } else if (addon == OfficialAddons.CHAINS) {
         return ADDON_CHAINS;
      } else {
         return addon == OfficialAddons.BELLS ? ADDON_BELLS : UiTexture.of(addon.icon(), 128, 128);
      }
   }

   public static UiTexture modIcon(String modId) {
      return UiTexture.whole(modId + ":icon.png");
   }

   private static UiTexture pickAsset(int height, float physicalScale, UiTexture small, UiTexture medium, UiTexture large) {
      float needed = 0.9F * height * Math.max(physicalScale, 0.0F);
      if (small.height() >= needed) {
         return small;
      } else {
         return medium.height() >= needed ? medium : large;
      }
   }

   private static Sprites.Sprite icon8(String name, int index) {
      return new Sprites.Sprite(name, index * 8, 0, 8, 8);
   }

   private static Sprites.Sprite icon9(String name, int index) {
      return new Sprites.Sprite(name, index * 9, 8, 9, 9);
   }

   public record Logo(UiTexture texture, boolean full, int width, int height) {
   }

   public record Sprite(String name, int u, int v, int w, int h) {
   }
}
