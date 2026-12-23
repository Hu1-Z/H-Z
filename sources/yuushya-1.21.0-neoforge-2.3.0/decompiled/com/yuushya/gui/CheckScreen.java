package com.yuushya.gui;

import com.yuushya.registries.YuushyaConfig;
import com.yuushya.utils.CheckFileUtils;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.FocusableTextWidget;
import net.minecraft.client.gui.components.PlainTextButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class CheckScreen extends Screen {
   private static final Component TITLE = Component.translatable("gui.yuushya.checkScreen.header").withStyle(ChatFormatting.BOLD);
   private static final Component RESOURCEPACK = Component.translatable("gui.yuushya.checkScreen.resourcepack").withStyle(ChatFormatting.RED);
   private static final Component RECOMMEND = Component.translatable("gui.yuushya.checkScreen.recommend").withStyle(ChatFormatting.RED);
   private static final Component CTM = Component.translatable("gui.yuushya.checkScreen.ctm").withStyle(ChatFormatting.RED);
   private static final Component CHECK = Component.translatable("multiplayerWarning.check");
   private static final Component MESSAGE = Component.translatable("gui.yuushya.checkScreen.message");
   private static final Component CONGRATULATIONS = Component.translatable("gui.yuushya.checkScreen.congratulations");
   private static final Component NARRATION = TITLE.copy().append("\n").append(MESSAGE);
   private final Screen previous;
   private static final int MESSAGE_PADDING = 100;
   protected Checkbox stopShowing;
   protected FocusableTextWidget messageWidget;
   protected Button finishButton;
   private final List<CheckScreen.InfoPanel> resourcepackPanel = new ArrayList<>();
   private final List<CheckScreen.InfoPanel> recommendPanel = new ArrayList<>();
   private final List<CheckScreen.InfoPanel> ctmPanel = new ArrayList<>();
   private int resourcepackY;
   private int recommendY;
   private int ctmY;

   public CheckScreen(Screen previous) {
      super(TITLE);
      this.previous = previous;
   }

   public int center(int width) {
      return (this.width - width) / 2;
   }

   protected void init() {
      List<CheckFileUtils.Info> resourcepackCheck = CheckFileUtils.checkResourcePacks();
      List<CheckFileUtils.Info> recommendCheck = CheckFileUtils.checkRecommend();
      List<CheckFileUtils.Info> ctmCheck = CheckFileUtils.checkCTM();
      Component message = resourcepackCheck.isEmpty() && recommendCheck.isEmpty() && ctmCheck.isEmpty() ? CONGRATULATIONS : MESSAGE;
      this.messageWidget = new FocusableTextWidget(this.width - 100, message, this.font, 3);
      this.messageWidget.setX(this.center(this.messageWidget.getWidth()));
      this.messageWidget.setCentered(true);
      this.messageWidget.setY(23);
      int yCurrent = 45;
      this.resourcepackY = yCurrent - 9;

      for (CheckFileUtils.Info info : resourcepackCheck) {
         CheckScreen.InfoPanel infoPanel = new CheckScreen.InfoPanel(info, this.font, 20, yCurrent);
         infoPanel.init(this);
         this.resourcepackPanel.add(infoPanel);
         yCurrent += 2 * 9;
      }

      this.recommendY = yCurrent + 9;
      yCurrent += 2 * 9;

      for (CheckFileUtils.Info info : recommendCheck) {
         CheckScreen.InfoPanel infoPanel = new CheckScreen.InfoPanel(info, this.font, 20, yCurrent);
         infoPanel.init(this);
         this.recommendPanel.add(infoPanel);
         yCurrent += 2 * 9;
      }

      this.ctmY = yCurrent + 9;
      yCurrent += 2 * 9;

      for (CheckFileUtils.Info info : ctmCheck) {
         CheckScreen.InfoPanel infoPanel = new CheckScreen.InfoPanel(info, this.font, 20, yCurrent);
         infoPanel.init(this);
         this.ctmPanel.add(infoPanel);
         yCurrent += 2 * 9;
      }

      this.stopShowing = Checkbox.builder(CHECK, this.font).pos(this.width / 4 - 30, this.height - 35).build();
      this.finishButton = Button.builder(CommonComponents.GUI_PROCEED, button -> {
         if (this.stopShowing.selected()) {
            YuushyaConfig.CLIENT_CONFIG.check = false;
            YuushyaConfig.CLIENT_CONFIG.update();
         }

         this.minecraft.setScreen(this.previous);
      }).bounds(this.width / 4 * 3 - 60, this.height - 35, 120, 20).build();
      this.addRenderableWidget(this.stopShowing);
      this.addRenderableWidget(this.messageWidget);
      this.addRenderableWidget(this.finishButton);
   }

   public Component getNarrationMessage() {
      return NARRATION;
   }

   public void onClose() {
      this.minecraft.setScreen(this.previous);
   }

   public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
      super.render(guiGraphics, mouseX, mouseY, partialTick);
      guiGraphics.drawString(this.font, TITLE, this.center(this.font.width(TITLE)), 10, 16777215);
      if (!this.resourcepackPanel.isEmpty()) {
         guiGraphics.drawString(this.font, RESOURCEPACK, 0, this.resourcepackY, 16777215);
      }

      if (!this.recommendPanel.isEmpty()) {
         guiGraphics.drawString(this.font, RECOMMEND, 0, this.recommendY, 16777215);
      }

      if (!this.ctmPanel.isEmpty()) {
         guiGraphics.drawString(this.font, CTM, 0, this.ctmY, 16777215);
      }

      this.resourcepackPanel.forEach(panel -> panel.render(guiGraphics, mouseX, mouseY, partialTick));
      this.recommendPanel.forEach(panel -> panel.render(guiGraphics, mouseX, mouseY, partialTick));
      this.ctmPanel.forEach(panel -> panel.render(guiGraphics, mouseX, mouseY, partialTick));
   }

   public static class InfoPanel {
      private final CheckFileUtils.Info info;
      private final List<Button> links = new ArrayList<>();
      private final Font font;
      public final int x;
      public final int y;
      private final MutableComponent descriptionLine;
      private static final MutableComponent link = Component.translatable("gui.yuushya.checkScreen.link").append(Component.literal(" : "));

      public InfoPanel(CheckFileUtils.Info info, Font font, int x, int y) {
         this.info = info;
         this.font = font;
         this.x = x;
         this.y = y;
         this.descriptionLine = Component.empty()
            .append(Component.translatable("gui.yuushya.checkScreen.name." + info.id()).withStyle(ChatFormatting.BOLD).withStyle(ChatFormatting.GOLD))
            .append(Component.literal(" : "))
            .append(Component.translatable("gui.yuushya.checkScreen.description." + info.id()));
      }

      public void init(CheckScreen screen) {
         int widthCurrent = this.font.width(link);
         int yCurrent = this.y + 9;

         for (Entry<String, String> entry : this.info.link().entrySet()) {
            String text = entry.getKey();
            String url = entry.getValue();
            int widthText = this.font.width(text);
            this.links
               .add(
                  new PlainTextButton(
                     this.x + widthCurrent, yCurrent, widthText, 9, Component.literal(text), button -> Util.getPlatform().openUri(URI.create(url)), this.font
                  )
               );
            widthCurrent += widthText + 10;
         }

         this.links.forEach(x$0 -> {
            Button var10000 = (Button)screen.addRenderableWidget(x$0);
         });
      }

      public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
         guiGraphics.drawString(this.font, this.descriptionLine, this.x, this.y, 16777215);
         guiGraphics.drawString(this.font, link, this.x, this.y + 9, 16777215);
      }
   }
}
