package com.mrcrayfish.furniture.refurbished.computer.client.graphics;

import com.mrcrayfish.furniture.refurbished.computer.Display;
import com.mrcrayfish.furniture.refurbished.computer.app.Marketplace;
import com.mrcrayfish.furniture.refurbished.computer.client.DisplayableProgram;
import com.mrcrayfish.furniture.refurbished.computer.client.Icon;
import com.mrcrayfish.furniture.refurbished.computer.client.Scene;
import com.mrcrayfish.furniture.refurbished.computer.client.widget.ComputerButton;
import com.mrcrayfish.furniture.refurbished.computer.client.widget.ComputerSelectionList;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ObjectSelectionList.Entry;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class MarketplaceGraphics extends DisplayableProgram<Marketplace> {
   private static final ResourceLocation TEXTURE = Utils.resource("textures/gui/program/marketplace.png");
   private final Scene catalogueScene = new MarketplaceGraphics.CatalogueScene(this);
   private final Scene shoppingCartScene = new MarketplaceGraphics.ShoppingCartScene(this);
   private final Scene mailboxScene = new MarketplaceGraphics.MailboxScene(this);

   public MarketplaceGraphics(Marketplace program) {
      super(program, 112, 54);
      this.setScene(new MarketplaceGraphics.ComingSoon(this));
   }

   public static class CatalogueScene extends Scene {
      private final MarketplaceGraphics program;
      private final ComputerSelectionList<MarketplaceGraphics.CatalogueScene.Item> itemList;

      private CatalogueScene(MarketplaceGraphics program) {
         this.program = program;
         this.itemList = this.addWidget(new ComputerSelectionList(program.getWidth() - 10, program.getHeight() - 26, 0, 100, 30));
         this.itemList.children().add(new MarketplaceGraphics.CatalogueScene.Item());
         this.itemList.children().add(new MarketplaceGraphics.CatalogueScene.Item());
         this.itemList.children().add(new MarketplaceGraphics.CatalogueScene.Item());
         this.itemList.children().add(new MarketplaceGraphics.CatalogueScene.Item());
         this.itemList.children().add(new MarketplaceGraphics.CatalogueScene.Item());
         this.itemList.children().add(new MarketplaceGraphics.CatalogueScene.Item());
      }

      @Override
      public void updateWidgets(int contentStart, int contentTop) {
         this.itemList.setPosition(contentStart + 5, contentTop + 21);
      }

      @Override
      public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
         graphics.fill(0, 0, this.program.getWidth(), 16, -10143432);
         graphics.blit(MarketplaceGraphics.TEXTURE, 5, 2, 0, 0, 12, 12);
         graphics.drawString(Minecraft.getInstance().font, Integer.toString(this.getEmeraldCount()), 50, 5, -1);
      }

      private int getEmeraldCount() {
         return Optional.ofNullable(this.program.getProgram().getComputer().getMenu()).map(menu -> (int)menu.getProgramData()).orElse(0);
      }

      private static class Item extends Entry<MarketplaceGraphics.CatalogueScene.Item> {
         private final ComputerButton buyButton = new ComputerButton(50, 16, Component.literal("Buy"), btn -> System.out.println("Hello"));

         public Item() {
         }

         public Component getNarration() {
            return CommonComponents.EMPTY;
         }

         public void render(
            GuiGraphics graphics, int index, int top, int left, int rowWidth, int rowHeight, int mouseX, int mouseY, boolean hovered, float partialTick
         ) {
            graphics.fill(left, top, left + rowWidth, top + rowHeight, -1);
            this.buyButton.setPosition(left + rowWidth - this.buyButton.getWidth(), top);
            this.buyButton.render(graphics, mouseX, mouseY, partialTick);
         }

         public boolean mouseClicked(double mouseX, double mouseY, int button) {
            this.buyButton.mouseClicked(mouseX, mouseY, button);
            return true;
         }
      }
   }

   public static class ComingSoon extends Scene {
      private final MarketplaceGraphics program;

      public ComingSoon(MarketplaceGraphics program) {
         this.program = program;
      }

      @Override
      public void updateWidgets(int contentStart, int contentTop) {
      }

      @Override
      public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
         Icon icon = Display.get().getIcon(this.program.getProgram().getId());
         if (icon != null) {
            graphics.blit(icon.texture(), (this.program.getWidth() - 16) / 2, 10, icon.u(), icon.v(), 16, 16, 128, 128);
         }

         graphics.drawCenteredString(Minecraft.getInstance().font, "Coming Soon!", 56, 35, -1);
      }
   }

   public static class MailboxScene extends Scene {
      private MailboxScene(MarketplaceGraphics program) {
      }

      @Override
      public void updateWidgets(int contentStart, int contentTop) {
      }

      @Override
      public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      }
   }

   public static class ShoppingCartScene extends Scene {
      private ShoppingCartScene(MarketplaceGraphics program) {
      }

      @Override
      public void updateWidgets(int contentStart, int contentTop) {
      }

      @Override
      public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      }
   }
}
