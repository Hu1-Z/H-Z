package net.mehvahdjukaar.moonlight.core.client.config;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.mehvahdjukaar.moonlight.api.client.gui.GuiHelper;
import net.mehvahdjukaar.moonlight.api.client.gui.Icon;
import net.mehvahdjukaar.moonlight.api.client.gui.misc.ConfigGuiColors;
import net.mehvahdjukaar.moonlight.core.Moonlight;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class DescriptionPanel extends AbstractWidget {
   private static final Map<ResourceLocation, Optional<Icon>> IMAGES = new HashMap<>();
   private final Font font;
   private final ConfigRowList list;
   @Nullable
   private ConfigRow shownRow;
   @Nullable
   private DescriptionPanel.Content shown;
   private double scroll;
   private int maxScroll;

   public DescriptionPanel(Font font, ConfigRowList list, int x, int y, int width, int height) {
      super(x, y, width, height, Component.empty());
      this.font = font;
      this.list = list;
   }

   public void show(DescriptionPanel.Content content) {
      this.shown = content;
      this.shownRow = null;
      this.scroll = 0.0;
   }

   protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      ConfigRow hovered = this.list.getHovered(mouseX, mouseY);
      DescriptionPanel.Content content = hovered == null ? null : hovered.panelContent();
      if (content != null) {
         if (hovered != this.shownRow) {
            this.scroll = 0.0;
         }

         this.shownRow = hovered;
         this.shown = content;
      }

      int bottom = this.getBottom();
      GuiHelper.renderListBackground(graphics, this.getX(), this.getY(), bottom, this.width, 0.0);
      GuiHelper.renderVerticalSeparator(graphics, this.getX(), this.getY(), bottom);
      GuiHelper.renderFooterSeparator(graphics, this.getX(), bottom, this.width);
      if (this.shown != null) {
         int textX = this.getX() + 8;
         int textWidth = this.width - 16;
         int y = this.getY() + 8 - (int)this.scroll;
         graphics.enableScissor(this.getX(), this.getY(), this.getRight(), bottom);
         y = this.drawLines(graphics, this.font.split(this.shown.title(), textWidth), textX, y, ConfigGuiColors.TEXT);
         Icon image = this.shown.image() == null ? null : getImage(this.shown.image());
         if (image != null) {
            int imageHeight = Math.round((float)(textWidth * image.height()) / image.width());
            GuiHelper.renderModIcon(graphics, image, textX, y + 4, textWidth, imageHeight);
            y += 4 + imageHeight;
         }

         if (this.shown.description() != null) {
            y = this.drawLines(graphics, this.font.split(this.shown.description(), textWidth), textX, y + 4, ConfigGuiColors.DESCRIPTION);
         }

         for (GutterHints.Hint hint : this.shown.hints()) {
            y += 4;
            graphics.blitSprite(hint.icon(), textX, y, 8, 8);
            y = this.drawLines(graphics, this.font.split(hint.text(), textWidth - 11), textX + 11, y, ConfigGuiColors.TEXT);
         }

         graphics.disableScissor();
         int contentHeight = y + (int)this.scroll - this.getY() + 8;
         this.maxScroll = Math.max(0, contentHeight - this.height);
         this.scroll = Math.min(this.scroll, this.maxScroll);
         GuiHelper.renderScrollbar(graphics, this.getY(), bottom, this.getRight(), this.scroll, this.maxScroll);
      }
   }

   @Nullable
   public static Icon getImage(ResourceLocation texture) {
      return IMAGES.computeIfAbsent(texture, t -> {
         Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(t);
         if (resource.isEmpty()) {
            Moonlight.LOGGER.warn("Missing config image {}", t);
            return Optional.empty();
         }

         try (InputStream stream = resource.get().open()) {
            NativeImage img = NativeImage.read(stream);

            Optional var4;
            try {
               var4 = Optional.of(new Icon(t, img.getWidth(), img.getHeight()));
            } catch (Throwable var8) {
               if (img != null) {
                  try {
                     img.close();
                  } catch (Throwable var7) {
                     var8.addSuppressed(var7);
                  }
               }

               throw var8;
            }

            if (img != null) {
               img.close();
            }

            return var4;
         } catch (Exception e) {
            Moonlight.LOGGER.warn("Failed to read config image {}", t, e);
            return Optional.empty();
         }
      }).orElse(null);
   }

   private int drawLines(GuiGraphics graphics, List<FormattedCharSequence> lines, int x, int y, int color) {
      for (FormattedCharSequence line : lines) {
         graphics.drawString(this.font, line, x, y, color);
         y += 9;
      }

      return y;
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
      if (this.maxScroll == 0) {
         return false;
      }

      this.scroll = Mth.clamp(this.scroll - scrollY * 2.0 * 9.0, 0.0, this.maxScroll);
      return true;
   }

   @Nullable
   public ComponentPath nextFocusPath(FocusNavigationEvent event) {
      return null;
   }

   protected void updateWidgetNarration(NarrationElementOutput output) {
   }

   public record Content(Component title, @Nullable ResourceLocation image, @Nullable Component description, List<GutterHints.Hint> hints) {
   }
}
