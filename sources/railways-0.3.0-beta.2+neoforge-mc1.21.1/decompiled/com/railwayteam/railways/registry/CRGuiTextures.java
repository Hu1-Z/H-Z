package com.railwayteam.railways.registry;

import com.mojang.blaze3d.systems.RenderSystem;
import com.railwayteam.railways.content.switches.TrackSwitchBlock;
import net.createmod.catnip.gui.element.ScreenElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public enum CRGuiTextures implements ScreenElement {
   TRAIN_HUD_SWITCH_BRASS("widgets", 0, 0, 42, 16),
   TRAIN_HUD_SWITCH_ANDESITE("widgets", 0, 16, 42, 16),
   TRAIN_HUD_SWITCH_LEFT("widgets", 1, 33, 10, 10),
   TRAIN_HUD_SWITCH_STRAIGHT("widgets", 13, 33, 10, 10),
   TRAIN_HUD_SWITCH_RIGHT("widgets", 25, 33, 10, 10),
   TRAIN_HUD_SWITCH_LEFT_WRONG("widgets", 1, 45, 10, 10),
   TRAIN_HUD_SWITCH_STRAIGHT_WRONG("widgets", 13, 45, 10, 10),
   TRAIN_HUD_SWITCH_RIGHT_WRONG("widgets", 25, 45, 10, 10),
   TRAIN_HUD_SWITCH_LOCKED("widgets", 37, 45, 10, 10),
   BOGEY_MENU("bogeymenu", 279, 184),
   BOGEY_MENU_SCROLL_BAR("bogeymenu", 280, 0, 8, 15),
   BOGEY_MENU_SCROLL_BAR_DISABLED("bogeymenu", 288, 0, 8, 15);

   public static final int FONT_COLOR = 5726074;
   public final ResourceLocation location;
   public final int width;
   public final int height;
   public final int startX;
   public final int startY;

   CRGuiTextures(String location, int width, int height) {
      this(location, 0, 0, width, height);
   }

   CRGuiTextures(int startX, int startY) {
      this("icons", startX * 16, startY * 16, 16, 16);
   }

   CRGuiTextures(String location, int startX, int startY, int width, int height) {
      this("railways", location, startX, startY, width, height);
   }

   CRGuiTextures(String namespace, String location, int startX, int startY, int width, int height) {
      this.location = ResourceLocation.fromNamespaceAndPath(namespace, "textures/gui/" + location + ".png");
      this.width = width;
      this.height = height;
      this.startX = startX;
      this.startY = startY;
   }

   public static CRGuiTextures getForSwitch(TrackSwitchBlock.SwitchState switchState, boolean isWrong) {
      if (isWrong) {
         return switch (switchState) {
            case NORMAL -> TRAIN_HUD_SWITCH_STRAIGHT_WRONG;
            case REVERSE_RIGHT -> TRAIN_HUD_SWITCH_RIGHT_WRONG;
            case REVERSE_LEFT -> TRAIN_HUD_SWITCH_LEFT_WRONG;
         };
      } else {
         return switch (switchState) {
            case NORMAL -> TRAIN_HUD_SWITCH_STRAIGHT;
            case REVERSE_RIGHT -> TRAIN_HUD_SWITCH_RIGHT;
            case REVERSE_LEFT -> TRAIN_HUD_SWITCH_LEFT;
         };
      }
   }

   @OnlyIn(Dist.CLIENT)
   public void bind() {
      RenderSystem.setShaderTexture(0, this.location);
   }

   @OnlyIn(Dist.CLIENT)
   public void render(GuiGraphics graphics, int x, int y) {
      graphics.blit(this.location, x, y, this.startX, this.startY, this.width, this.height);
   }

   @OnlyIn(Dist.CLIENT)
   public void render(GuiGraphics graphics, int x, int y, int textureWidth, int textureHeight) {
      graphics.blit(this.location, x, y, this.startX, this.startY, this.width, this.height, textureWidth, textureHeight);
   }
}
