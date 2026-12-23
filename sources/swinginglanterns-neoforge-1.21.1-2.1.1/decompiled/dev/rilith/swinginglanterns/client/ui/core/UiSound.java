package dev.rilith.swinginglanterns.client.ui.core;

public record UiSound(String id, float pitch, float volume) {
   public static final String UI_CLICK = "minecraft:ui.button.click";
   public static final String LANTERN_HIT = "minecraft:block.lantern.hit";
   public static final String LANTERN_PLACE = "minecraft:block.lantern.place";
   public static final String BELL_USE = "minecraft:block.bell.use";
   public static final String CHAIN_HIT = "minecraft:block.chain.hit";
   public static final String HANGING_SIGN_HIT = "minecraft:block.hanging_sign.hit";
   public static final String EXPLODE = "minecraft:entity.generic.explode";
   public static final UiSound CLICK = new UiSound("minecraft:ui.button.click", 1.0F, 0.25F);
   public static final UiSound TOGGLE_ON = new UiSound("minecraft:ui.button.click", 1.15F, 0.25F);
   public static final UiSound TOGGLE_OFF = new UiSound("minecraft:ui.button.click", 0.85F, 0.25F);
   public static final UiSound SLIDER_RELEASE = new UiSound("minecraft:ui.button.click", 1.0F, 0.2F);
   public static final UiSound SLIDER_SNAP = new UiSound("minecraft:ui.button.click", 1.6F, 0.2F);
   public static final UiSound PRESET_APPLIED = new UiSound("minecraft:block.lantern.place", 1.25F, 0.35F);
   public static final UiSound RESET_CONFIRMED = new UiSound("minecraft:ui.button.click", 0.75F, 0.3F);
   public static final UiSound DISABLED = new UiSound("minecraft:ui.button.click", 0.5F, 0.15F);
   public static final UiSound LOGO = new UiSound("minecraft:block.lantern.hit", 1.2F, 0.3F);
   public static final UiSound HEADER_LANTERN = new UiSound("minecraft:block.lantern.hit", 1.0F, 0.3F);
   public static final UiSound PUSH_LANTERN = new UiSound("minecraft:block.lantern.hit", 1.0F, 0.4F);
   public static final UiSound PUSH_BELL = new UiSound("minecraft:block.bell.use", 1.0F, 0.25F);
   public static final UiSound PUSH_CHAIN = new UiSound("minecraft:block.chain.hit", 1.0F, 0.4F);
   public static final UiSound PUSH_SIGN = new UiSound("minecraft:block.hanging_sign.hit", 1.0F, 0.4F);
   public static final UiSound BLAST = new UiSound("minecraft:entity.generic.explode", 1.8F, 0.12F);
   public static final float SLIDER_TICK_VOLUME = 0.08F;
   public static final long SLIDER_TICK_MIN_GAP_MS = 40L;

   public static float sliderTickPitch(float fraction) {
      float f = fraction < 0.0F ? 0.0F : Math.min(fraction, 1.0F);
      return 0.8F + 0.6F * f;
   }
}
