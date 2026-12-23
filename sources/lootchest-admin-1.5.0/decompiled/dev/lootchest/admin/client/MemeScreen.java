package dev.lootchest.admin.client;

import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;

final class MemeScreen extends Screen {
   private static final ResourceLocation CREEPER = ResourceLocation.withDefaultNamespace("textures/entity/creeper/creeper.png");
   private static final long DURATION_MS = 1700L;
   private final Screen parent;
   private final long started = Util.getMillis();
   private boolean playedSound;

   MemeScreen(Screen var1) {
      super(LootClient.tr("panel.cat"));
      this.parent = var1;
   }

   protected void init() {
      if (!this.playedSound) {
         this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.CREEPER_PRIMED, 1.05F, 0.65F));
         this.playedSound = true;
      }
   }

   public void tick() {
      if (Util.getMillis() - this.started >= 1700L) {
         this.onClose();
      }
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      var1.fill(0, 0, this.width, this.height, -15590637);
      int var5 = Math.min(154, Math.min(this.width - 32, this.height - 58));
      float var6 = Math.clamp((float)(Util.getMillis() - this.started) / 180.0F, 0.0F, 1.0F);
      int var7 = Math.round(var5 * (0.25F + 0.75F * var6));
      var1.blit(CREEPER, (this.width - var7) / 2, (this.height - var7) / 2 - 14, var7, var7, 8.0F, 8.0F, 8, 8, 64, 32);
      var1.pose().pushPose();
      var1.pose().translate(this.width / 2.0F, this.height / 2.0F + var5 / 2.0F, 0.0F);
      var1.pose().scale(2.0F, 2.0F, 1.0F);
      var1.drawCenteredString(this.font, LootClient.tr("meme.message"), 0, 0, -7268);
      var1.pose().popPose();
   }

   public boolean isPauseScreen() {
      return false;
   }

   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }
}
