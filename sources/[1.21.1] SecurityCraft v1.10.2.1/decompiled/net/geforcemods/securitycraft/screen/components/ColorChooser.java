package net.geforcemods.securitycraft.screen.components;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.util.ClientUtils;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarratableEntry.NarrationPriority;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.gui.widget.ExtendedSlider;
import org.apache.commons.lang3.StringUtils;

public class ColorChooser extends Screen implements GuiEventListener, NarratableEntry {
   private static final ResourceLocation TEXTURE = SecurityCraft.resLoc("textures/gui/container/color_chooser.png");
   private static final ResourceLocation HUE_SLIDER_SPRITE = SecurityCraft.resLoc("widget/color_chooser/hue_slider");
   private static final ResourceLocation HUE_SLIDER_HIGHLIGHTED_SPRITE = SecurityCraft.resLoc("widget/color_chooser/hue_slider_highlighted");
   private static final ResourceLocation FIELD_SELECTOR_SPRITE = SecurityCraft.resLoc("widget/color_chooser/field_selector");
   private static final ResourceLocation FIELD_SELECTOR_HIGHLIGHTED_SPRITE = SecurityCraft.resLoc("widget/color_chooser/field_selector_highlighted");
   private static final int COLOR_FIELD_SIZE = 75;
   protected boolean disabled = true;
   private final int xStart;
   private final int yStart;
   private final List<Rect2i> extraAreas = new ArrayList<>();
   private final Component rText = Component.literal("R");
   private final Component gText = Component.literal("G");
   private final Component bText = Component.literal("B");
   private final Component rgbHexText = Component.literal("#");
   private boolean clickedInDragRegion = false;
   private float h;
   private float s;
   private float b;
   private int colorFieldTop;
   private int colorFieldBottom;
   private int colorFieldLeft;
   private int colorFieldRight;
   private final HoverChecker colorFieldHoverChecker;
   private float selectionX;
   private float selectionY;
   private final Consumer<Integer> onColorChange;
   private int rgbColor;
   private ColorChooser.ColorEditBox rBox;
   private ColorChooser.ColorEditBox gBox;
   private ColorChooser.ColorEditBox bBox;
   private ColorChooser.ColorEditBox rgbHexBox;
   private ColorChooser.HueSlider hueSlider;

   public ColorChooser(Component title, int xStart, int yStart, int rgbColor, Consumer<Integer> onColorChange) {
      super(title);
      this.xStart = xStart;
      this.yStart = yStart;
      this.colorFieldLeft = xStart + 6;
      this.colorFieldTop = yStart + 6;
      this.colorFieldRight = this.colorFieldLeft + 75;
      this.colorFieldBottom = this.colorFieldTop + 75;
      this.rgbColor = rgbColor & 16777215;
      this.onColorChange = onColorChange;
      this.initHSBValues();
      this.colorFieldHoverChecker = new HoverChecker(this.colorFieldTop, this.colorFieldBottom, this.colorFieldLeft, this.colorFieldRight);
   }

   protected void init() {
      Predicate<String> boxFilter = string -> string.isEmpty() || StringUtils.isNumeric(string);
      Function<EditBox, Consumer<String>> boxResponder = box -> string -> {
         if (!string.isEmpty()) {
            int number = Integer.parseInt(string);
            ToIntFunction<EditBox> parsingFunction = editBox -> editBox.getValue().isEmpty() ? 0 : Integer.parseInt(editBox.getValue());
            if (number < 0) {
               box.setValue("0");
            } else if (number > 255) {
               box.setValue("255");
            }

            this.updateHSBValues(parsingFunction.applyAsInt(this.rBox), parsingFunction.applyAsInt(this.gBox), parsingFunction.applyAsInt(this.bBox));
            this.updateTextFields(box);
            this.onColorChange();
         }
      };
      int red = this.rgbColor >> 16 & 0xFF;
      int green = this.rgbColor >> 8 & 0xFF;
      int blue = this.rgbColor & 0xFF;
      this.updateHSBValues(red, green, blue);
      this.extraAreas.add(new Rect2i(this.xStart, this.yStart, 144, 108));
      this.hueSlider = (ColorChooser.HueSlider)this.addRenderableWidget(
         new ColorChooser.HueSlider(this.colorFieldLeft - 2, this.yStart + 85, 82, 20, this.h * 360.0) {
            protected void applyValue() {
               ColorChooser.this.h = this.getValueInt() / 360.0F;
               ColorChooser.this.updateTextFields(null);
               ColorChooser.this.onColorChange();
            }
         }
      );
      this.rBox = (ColorChooser.ColorEditBox)this.addRenderableWidget(
         new ColorChooser.ColorEditBox(this.font, this.colorFieldRight + 13, this.colorFieldTop, 26, 10, this.rText)
      );
      this.gBox = (ColorChooser.ColorEditBox)this.addRenderableWidget(
         new ColorChooser.ColorEditBox(this.font, this.colorFieldRight + 13, this.colorFieldTop + 15, 26, 10, this.gText)
      );
      this.bBox = (ColorChooser.ColorEditBox)this.addRenderableWidget(
         new ColorChooser.ColorEditBox(this.font, this.colorFieldRight + 13, this.colorFieldTop + 30, 26, 10, this.bText)
      );
      this.rgbHexBox = (ColorChooser.ColorEditBox)this.addRenderableWidget(
         new ColorChooser.ColorEditBox(this.font, this.colorFieldRight + 13, this.colorFieldTop + 45, 46, 10, this.rgbHexText)
      );
      this.rBox.setValue(red + "");
      this.gBox.setValue(green + "");
      this.bBox.setValue(blue + "");
      this.getRgbHexBox().setValue(Integer.toHexString(this.rgbColor));
      this.rBox.setMaxLength(3);
      this.gBox.setMaxLength(3);
      this.bBox.setMaxLength(3);
      this.getRgbHexBox().setMaxLength(6);
      this.rBox.setFilter(boxFilter);
      this.gBox.setFilter(boxFilter);
      this.bBox.setFilter(boxFilter);
      this.getRgbHexBox().setFilter(string -> string.matches("[0-9a-fA-F]*"));
      this.rBox.setResponder(boxResponder.apply(this.rBox));
      this.gBox.setResponder(boxResponder.apply(this.gBox));
      this.bBox.setResponder(boxResponder.apply(this.bBox));
      this.getRgbHexBox().setResponder(string -> {
         if (!string.isEmpty()) {
            int hexColor = Integer.parseInt(string, 16);
            this.updateHSBValues(hexColor >> 16 & 0xFF, hexColor >> 8 & 0xFF, hexColor & 0xFF);
            this.updateTextFields(this.getRgbHexBox());
            this.onColorChange();
         }
      });
   }

   public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
      super.render(guiGraphics, mouseX, mouseY, partialTick);
      guiGraphics.blitSprite(
         this.colorFieldHoverChecker.checkHover(mouseX, mouseY) ? FIELD_SELECTOR_HIGHLIGHTED_SPRITE : FIELD_SELECTOR_SPRITE,
         (int)this.selectionX - 1,
         (int)this.selectionY - 1,
         3,
         3
      );
      guiGraphics.drawString(this.font, this.rText, this.colorFieldRight + 5, this.colorFieldTop + 1, 4210752, false);
      guiGraphics.drawString(this.font, this.gText, this.colorFieldRight + 5, this.colorFieldTop + 16, 4210752, false);
      guiGraphics.drawString(this.font, this.bText, this.colorFieldRight + 5, this.colorFieldTop + 31, 4210752, false);
      guiGraphics.drawString(this.font, this.rgbHexText, this.colorFieldRight + 5, this.colorFieldTop + 46, 4210752, false);
   }

   public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
      guiGraphics.blit(TEXTURE, this.xStart, this.yStart, 0, 0, 145, 109);
      ClientUtils.fillHorizontalGradient(
         guiGraphics,
         0,
         this.colorFieldLeft,
         this.colorFieldTop,
         this.colorFieldRight + 1,
         this.colorFieldBottom + 1,
         -1,
         ClientUtils.HSBtoRGB(this.h, 1.0F, 1.0F) | 0xFF000000
      );
      guiGraphics.fillGradient(this.colorFieldLeft, this.colorFieldTop, this.colorFieldRight + 1, this.colorFieldBottom + 1, 0, -16777216);
   }

   public void tick() {
      this.validateNotEmpty(this.rBox);
      this.validateNotEmpty(this.gBox);
      this.validateNotEmpty(this.bBox);
      if (this.getRgbHexBox() != null && !this.getRgbHexBox().isFocused() && this.getRgbHexBox().getValue().isEmpty()) {
         this.getRgbHexBox().setValue("000000");
      }
   }

   public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
      super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
      if (button == 0 && this.clickedInDragRegion) {
         this.setSelection(mouseX, mouseY);
         return true;
      } else {
         return false;
      }
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      super.mouseClicked(mouseX, mouseY, button);
      this.clickedInDragRegion = this.colorFieldHoverChecker.checkHover(mouseX, mouseY);
      if (this.clickedInDragRegion) {
         this.setSelection(mouseX, mouseY);
      }

      return false;
   }

   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      super.mouseReleased(mouseX, mouseY, button);
      this.clickedInDragRegion = false;
      return false;
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (this.minecraft.options.keyInventory.isActiveAndMatches(InputConstants.getKey(keyCode, scanCode))) {
         this.onClose();
         return true;
      } else {
         return super.keyPressed(keyCode, scanCode, modifiers);
      }
   }

   public void updateNarration(NarrationElementOutput narrationElementOutput) {
   }

   public NarrationPriority narrationPriority() {
      return NarrationPriority.NONE;
   }

   public void onClose() {
      super.onClose();
      this.disabled = true;
   }

   public List<Rect2i> getGuiExtraAreas() {
      return this.extraAreas;
   }

   public int getARGBColor() {
      return this.rgbColor | 0xFF000000;
   }

   public int getRGBColor() {
      return this.rgbColor;
   }

   private void setSelection(double mouseX, double mouseY) {
      this.selectionX = (int)Mth.clamp(mouseX, this.colorFieldLeft, this.colorFieldRight);
      this.selectionY = (int)Mth.clamp(mouseY, this.colorFieldTop, this.colorFieldBottom);
      this.s = (this.selectionX - this.colorFieldLeft) / 75.0F;
      this.b = 1.0F - (this.selectionY - this.colorFieldTop) / 75.0F;
      this.updateTextFields(null);
      this.onColorChange();
   }

   private void initHSBValues() {
      int red = this.rgbColor >> 16 & 0xFF;
      int green = this.rgbColor >> 8 & 0xFF;
      int blue = this.rgbColor & 0xFF;
      this.updateHSBValues(red, green, blue);
   }

   private void updateHSBValues(int red, int green, int blue) {
      float[] hsbColor = ClientUtils.RGBtoHSB(red, green, blue);
      this.h = hsbColor[0];
      this.s = hsbColor[1];
      this.b = hsbColor[2];
      this.updateSelection();
   }

   private void updateTextFields(EditBox excluded) {
      int currentRGBColor = ClientUtils.HSBtoRGB(this.h, this.s, this.b);
      int red = currentRGBColor >> 16 & 0xFF;
      int green = currentRGBColor >> 8 & 0xFF;
      int blue = currentRGBColor & 0xFF;
      this.rgbColor = currentRGBColor;
      this.trySetText(excluded, this.rBox, red + "");
      this.trySetText(excluded, this.gBox, green + "");
      this.trySetText(excluded, this.bBox, blue + "");
      this.trySetText(excluded, this.getRgbHexBox(), Integer.toHexString(currentRGBColor));
   }

   private void trySetText(EditBox excluded, ColorChooser.ColorEditBox editBox, String value) {
      if (excluded != editBox) {
         editBox.value = value;
         editBox.updateCursor();
      }
   }

   private void updateSelection() {
      this.selectionX = this.s * 75.0F + this.colorFieldLeft;
      this.selectionY = -this.b * 75.0F + 75.0F + this.colorFieldTop;
      if (this.hueSlider != null) {
         this.hueSlider.setValue(this.h * 360.0);
      }
   }

   public void onColorChange() {
      this.onColorChange.accept(this.rgbColor);
   }

   private void validateNotEmpty(EditBox box) {
      if (box != null && !box.isFocused() && box.getValue().isEmpty()) {
         box.setValue("0");
      }
   }

   public ColorChooser.ColorEditBox getRgbHexBox() {
      return this.rgbHexBox;
   }

   public boolean isPauseScreen() {
      return false;
   }

   public class ColorEditBox extends EditBox {
      public ColorEditBox(Font font, int x, int y, int width, int height, Component message) {
         super(font, x, y, width, height, message);
      }

      public void updateCursor() {
         this.setCursorPosition(this.value.length());
         this.setHighlightPos(this.getCursorPosition());
      }
   }

   class HueSlider extends ExtendedSlider {
      public HueSlider(int x, int y, int width, int height, double currentValue) {
         super(x, y, width, height, Component.empty(), Component.empty(), 0.0, 360.0, currentValue, 1.0, 0, false);
      }

      public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
         guiGraphics.blitSprite(
            this.isHoveredOrFocused() ? ColorChooser.HUE_SLIDER_HIGHLIGHTED_SPRITE : ColorChooser.HUE_SLIDER_SPRITE,
            this.getX() + (int)(this.value * (this.width - 8)),
            this.getY(),
            6,
            this.height
         );
      }
   }
}
