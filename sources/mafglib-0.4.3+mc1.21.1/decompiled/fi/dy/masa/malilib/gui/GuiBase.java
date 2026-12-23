package fi.dy.masa.malilib.gui;

import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.IButtonActionListener;
import fi.dy.masa.malilib.gui.interfaces.IMessageConsumer;
import fi.dy.masa.malilib.gui.interfaces.ITextFieldListener;
import fi.dy.masa.malilib.gui.widgets.WidgetBase;
import fi.dy.masa.malilib.gui.widgets.WidgetLabel;
import fi.dy.masa.malilib.gui.wrappers.TextFieldWrapper;
import fi.dy.masa.malilib.interfaces.IStringConsumer;
import fi.dy.masa.malilib.render.MessageRenderer;
import fi.dy.masa.malilib.render.RenderUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public abstract class GuiBase extends Screen implements IMessageConsumer, IStringConsumer {
   public static final String TXT_AQUA = ChatFormatting.AQUA.toString();
   public static final String TXT_BLACK = ChatFormatting.BLACK.toString();
   public static final String TXT_BLUE = ChatFormatting.BLUE.toString();
   public static final String TXT_GOLD = ChatFormatting.GOLD.toString();
   public static final String TXT_GRAY = ChatFormatting.GRAY.toString();
   public static final String TXT_GREEN = ChatFormatting.GREEN.toString();
   public static final String TXT_RED = ChatFormatting.RED.toString();
   public static final String TXT_WHITE = ChatFormatting.WHITE.toString();
   public static final String TXT_YELLOW = ChatFormatting.YELLOW.toString();
   public static final String TXT_BOLD = ChatFormatting.BOLD.toString();
   public static final String TXT_ITALIC = ChatFormatting.ITALIC.toString();
   public static final String TXT_RST = ChatFormatting.RESET.toString();
   public static final String TXT_STRIKETHROUGH = ChatFormatting.STRIKETHROUGH.toString();
   public static final String TXT_UNDERLINE = ChatFormatting.UNDERLINE.toString();
   public static final String TXT_DARK_AQUA = ChatFormatting.DARK_AQUA.toString();
   public static final String TXT_DARK_BLUE = ChatFormatting.DARK_BLUE.toString();
   public static final String TXT_DARK_GRAY = ChatFormatting.DARK_GRAY.toString();
   public static final String TXT_DARK_GREEN = ChatFormatting.DARK_GREEN.toString();
   public static final String TXT_DARK_PURPLE = ChatFormatting.DARK_PURPLE.toString();
   public static final String TXT_DARK_RED = ChatFormatting.DARK_RED.toString();
   public static final String TXT_LIGHT_PURPLE = ChatFormatting.LIGHT_PURPLE.toString();
   protected static final String BUTTON_LABEL_ADD = TXT_DARK_GREEN + "+" + TXT_RST;
   protected static final String BUTTON_LABEL_REMOVE = TXT_DARK_RED + "-" + TXT_RST;
   public static final ResourceLocation BG_TEXTURE = ResourceLocation.withDefaultNamespace("textures/gui/inworld_menu_list_background.png");
   public static final int COLOR_WHITE = -1;
   public static final int TOOLTIP_BACKGROUND = -1342177280;
   public static final int COLOR_HORIZONTAL_BAR = -6710887;
   protected static final int LEFT = 20;
   protected static final int TOP = 10;
   public final Minecraft mc = Minecraft.getInstance();
   public final Font textRenderer = this.mc.font;
   public final int fontHeight = 9;
   private final List<ButtonBase> buttons = new ArrayList<>();
   private final List<WidgetBase> widgets = new ArrayList<>();
   private final List<TextFieldWrapper<? extends GuiTextFieldGeneric>> textFields = new ArrayList<>();
   private final MessageRenderer messageRenderer = new MessageRenderer(-587202560, -6710887);
   protected GuiGraphics drawContext;
   private long openTime;
   protected WidgetBase hoveredWidget = null;
   protected String title = "";
   protected boolean useTitleHierarchy = true;
   private int keyInputCount;
   private double mouseWheelHorizontalDeltaSum;
   private double mouseWheelVerticalDeltaSum;
   @Nullable
   private Screen parent;

   protected GuiBase() {
      super(CommonComponents.EMPTY);
      this.minecraft = this.mc;
   }

   public GuiBase setParent(@Nullable Screen parent) {
      if (parent == null || parent.getClass() != this.getClass()) {
         this.parent = parent;
      }

      return this;
   }

   @Nullable
   public Screen getParent() {
      return this.parent;
   }

   public String getTitleString() {
      return this.useTitleHierarchy && this.parent instanceof GuiBase ? ((GuiBase)this.parent).getTitleString() + " => " + this.title : this.title;
   }

   public Component getTitle() {
      return Component.nullToEmpty(this.getTitleString());
   }

   public void setTitle(String title) {
      this.title = title;
   }

   public boolean isPauseScreen() {
      return false;
   }

   public void resize(Minecraft mc, int width, int height) {
      if (this.getParent() != null) {
         this.getParent().resize(mc, width, height);
      }

      super.resize(mc, width, height);
   }

   public void init() {
      super.init();
      this.initGui();
      this.openTime = System.nanoTime();
   }

   public void initGui() {
      this.clearElements();
   }

   protected void closeGui(boolean showParent) {
      if (showParent) {
         this.mc.setScreen(this.parent);
      } else {
         this.onClose();
      }
   }

   public int getScreenHeight() {
      return this.height;
   }

   public int getScreenWidth() {
      return this.width;
   }

   public void render(GuiGraphics drawContext, int mouseX, int mouseY, float partialTicks) {
      drawContext = new MalilibDrawContext(this.minecraft, drawContext.bufferSource());
      if (this.drawContext == null || !this.drawContext.equals(drawContext)) {
         this.drawContext = drawContext;
      }

      this.drawScreenBackground(mouseX, mouseY);
      this.drawTitle(drawContext, mouseX, mouseY, partialTicks);
      this.drawWidgets(mouseX, mouseY, drawContext);
      this.drawTextFields(mouseX, mouseY, drawContext);
      this.drawButtons(mouseX, mouseY, partialTicks, drawContext);
      this.drawContents(drawContext, mouseX, mouseY, partialTicks);
      this.drawHoveredWidget(mouseX, mouseY, drawContext);
      this.drawButtonHoverTexts(mouseX, mouseY, partialTicks, drawContext);
      this.drawGuiMessages(drawContext);
   }

   protected GuiGraphics getDrawContext() {
      return this.drawContext;
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      if (this.mouseWheelHorizontalDeltaSum != 0.0 && Math.signum(horizontalAmount) != Math.signum(this.mouseWheelHorizontalDeltaSum)) {
         this.mouseWheelHorizontalDeltaSum = 0.0;
      }

      if (this.mouseWheelVerticalDeltaSum != 0.0 && Math.signum(verticalAmount) != Math.signum(this.mouseWheelVerticalDeltaSum)) {
         this.mouseWheelVerticalDeltaSum = 0.0;
      }

      this.mouseWheelHorizontalDeltaSum += horizontalAmount;
      this.mouseWheelVerticalDeltaSum += verticalAmount;
      horizontalAmount = (int)this.mouseWheelHorizontalDeltaSum;
      verticalAmount = (int)this.mouseWheelVerticalDeltaSum;
      if (horizontalAmount != 0.0 || verticalAmount != 0.0) {
         this.mouseWheelHorizontalDeltaSum -= horizontalAmount;
         this.mouseWheelVerticalDeltaSum -= verticalAmount;
         if (this.onMouseScrolled((int)mouseX, (int)mouseY, horizontalAmount, verticalAmount)) {
            return true;
         }
      }

      return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
   }

   public boolean mouseClicked(double mouseX, double mouseY, int mouseButton) {
      return !this.onMouseClicked((int)mouseX, (int)mouseY, mouseButton) ? super.mouseClicked(mouseX, mouseY, mouseButton) : false;
   }

   public boolean mouseReleased(double mouseX, double mouseY, int mouseButton) {
      return !this.onMouseReleased((int)mouseX, (int)mouseY, mouseButton) ? super.mouseReleased(mouseX, mouseY, mouseButton) : false;
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      this.keyInputCount++;
      return this.onKeyTyped(keyCode, scanCode, modifiers) ? true : super.keyPressed(keyCode, scanCode, modifiers);
   }

   public boolean charTyped(char charIn, int modifiers) {
      if (this.keyInputCount <= 0 && System.nanoTime() - this.openTime <= 100000000L) {
         this.keyInputCount++;
         return true;
      } else {
         return this.onCharTyped(charIn, modifiers) ? true : super.charTyped(charIn, modifiers);
      }
   }

   public boolean onMouseClicked(int mouseX, int mouseY, int mouseButton) {
      for (ButtonBase button : this.buttons) {
         if (button.onMouseClicked(mouseX, mouseY, mouseButton)) {
            return true;
         }
      }

      boolean handled = false;

      for (TextFieldWrapper<?> entry : this.textFields) {
         if (entry.mouseClicked(mouseX, mouseY, mouseButton)) {
            handled = true;
         }
      }

      if (!handled) {
         for (WidgetBase widget : this.widgets) {
            if (widget.isMouseOver(mouseX, mouseY) && widget.onMouseClicked(mouseX, mouseY, mouseButton)) {
               handled = true;
               break;
            }
         }
      }

      return handled;
   }

   public boolean onMouseReleased(int mouseX, int mouseY, int mouseButton) {
      for (WidgetBase widget : this.widgets) {
         widget.onMouseReleased(mouseX, mouseY, mouseButton);
      }

      return false;
   }

   public boolean onMouseScrolled(int mouseX, int mouseY, double horizontalAmount, double verticalAmount) {
      for (ButtonBase button : this.buttons) {
         if (button.onMouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)) {
            return true;
         }
      }

      for (WidgetBase widget : this.widgets) {
         if (widget.onMouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)) {
            return true;
         }
      }

      return false;
   }

   public boolean onKeyTyped(int keyCode, int scanCode, int modifiers) {
      boolean handled = false;
      int selected = -1;

      for (int i = 0; i < this.textFields.size(); i++) {
         TextFieldWrapper<?> entry = this.textFields.get(i);
         if (entry.isFocused()) {
            if (keyCode == 258) {
               entry.setFocused(false);
               selected = i;
            } else {
               entry.onKeyTyped(keyCode, scanCode, modifiers);
            }

            handled = keyCode != 256;
            break;
         }
      }

      if (!handled) {
         for (WidgetBase widget : this.widgets) {
            if (widget.onKeyTyped(keyCode, scanCode, modifiers)) {
               handled = true;
               break;
            }
         }
      }

      if (!handled && keyCode == 256) {
         this.closeGui(!isShiftDown());
         return true;
      }

      if (selected >= 0) {
         if (isShiftDown()) {
            selected = selected > 0 ? selected - 1 : this.textFields.size() - 1;
         } else {
            selected = (selected + 1) % this.textFields.size();
         }

         this.textFields.get(selected).setFocused(true);
      }

      return handled;
   }

   public boolean onCharTyped(char charIn, int modifiers) {
      boolean handled = false;

      for (TextFieldWrapper<?> entry : this.textFields) {
         if (entry.onCharTyped(charIn, modifiers)) {
            handled = true;
            break;
         }
      }

      if (!handled) {
         for (WidgetBase widget : this.widgets) {
            if (widget.onCharTyped(charIn, modifiers)) {
               handled = true;
               break;
            }
         }
      }

      return handled;
   }

   @Override
   public void setString(String string) {
      this.messageRenderer.addMessage(3000L, string);
   }

   @Override
   public void addMessage(Message.MessageType type, String messageKey, Object... args) {
      this.addGuiMessage(type, 5000, messageKey, args);
   }

   @Override
   public void addMessage(Message.MessageType type, int lifeTime, String messageKey, Object... args) {
      this.addGuiMessage(type, lifeTime, messageKey, args);
   }

   public void addGuiMessage(Message.MessageType type, int displayTimeMs, String messageKey, Object... args) {
      this.messageRenderer.addMessage(type, displayTimeMs, messageKey, args);
   }

   public void setNextMessageType(Message.MessageType type) {
      this.messageRenderer.setNextMessageType(type);
   }

   protected void drawGuiMessages(GuiGraphics drawContext) {
      this.messageRenderer.drawMessages(this.width / 2, this.height / 2, drawContext);
   }

   public void bindTexture(ResourceLocation texture) {
      RenderUtils.bindTexture(texture);
   }

   public <T extends ButtonBase> T addButton(T button, IButtonActionListener listener) {
      button.setActionListener(listener);
      this.buttons.add(button);
      return button;
   }

   public <T extends GuiTextFieldGeneric> TextFieldWrapper<T> addTextField(T textField, @Nullable ITextFieldListener<T> listener) {
      TextFieldWrapper<T> wrapper = new TextFieldWrapper<>(textField, listener);
      this.textFields.add(wrapper);
      return wrapper;
   }

   public <T extends WidgetBase> T addWidget(T widget) {
      this.widgets.add(widget);
      return widget;
   }

   public WidgetLabel addLabel(int x, int y, int width, int height, int textColor, String... lines) {
      return this.addLabel(x, y, width, height, textColor, Arrays.asList(lines));
   }

   public WidgetLabel addLabel(int x, int y, int width, int height, int textColor, List<String> lines) {
      if (lines.size() > 0 && width == -1) {
         for (String line : lines) {
            width = Math.max(width, this.getStringWidth(line));
         }
      }

      return this.addWidget(new WidgetLabel(x, y, width, height, textColor, lines));
   }

   protected boolean removeWidget(WidgetBase widget) {
      if (widget != null && this.widgets.contains(widget)) {
         this.widgets.remove(widget);
         return true;
      } else {
         return false;
      }
   }

   protected void clearElements() {
      this.clearWidgets();
      this.clearButtons();
      this.clearTextFields();
   }

   protected void clearWidgets() {
      this.widgets.clear();
   }

   protected void clearButtons() {
      this.buttons.clear();
   }

   protected void clearTextFields() {
      this.textFields.clear();
   }

   protected void drawScreenBackground(int mouseX, int mouseY) {
      this.drawScreenBackground(this.getDrawContext(), mouseX, mouseY);
   }

   protected void drawScreenBackground(GuiGraphics drawContext, int mouseX, int mouseY) {
      RenderUtils.drawRect(0, 0, this.width, this.height, -1342177280);
   }

   protected void drawTexturedBG(GuiGraphics drawContext, int topX, int topY, int width, int height, boolean blur) {
   }

   protected void drawTitle(GuiGraphics drawContext, int mouseX, int mouseY, float partialTicks) {
      this.drawString(drawContext, this.getTitleString(), 20, 10, -1);
   }

   protected void drawContents(GuiGraphics drawContext, int mouseX, int mouseY, float partialTicks) {
   }

   protected void drawButtons(int mouseX, int mouseY, float partialTicks, GuiGraphics drawContext) {
      for (ButtonBase button : this.buttons) {
         button.render(mouseX, mouseY, button.isMouseOver(), drawContext);
      }
   }

   protected void drawTextFields(int mouseX, int mouseY, GuiGraphics drawContext) {
      for (TextFieldWrapper<?> entry : this.textFields) {
         entry.draw(mouseX, mouseY, drawContext);
      }
   }

   protected void drawWidgets(int mouseX, int mouseY, GuiGraphics drawContext) {
      this.hoveredWidget = null;
      if (!this.widgets.isEmpty()) {
         for (WidgetBase widget : this.widgets) {
            widget.render(mouseX, mouseY, false, drawContext);
            if (widget.isMouseOver(mouseX, mouseY)) {
               this.hoveredWidget = widget;
            }
         }
      }
   }

   protected void drawButtonHoverTexts(int mouseX, int mouseY, float partialTicks, GuiGraphics drawContext) {
      if (this.shouldRenderHoverStuff()) {
         for (ButtonBase button : this.buttons) {
            if (button.hasHoverText() && button.isMouseOver()) {
               RenderUtils.drawHoverText(mouseX, mouseY, button.getHoverStrings(), drawContext);
            }
         }
      }
   }

   protected boolean shouldRenderHoverStuff() {
      return this.mc.screen == this;
   }

   protected void drawHoveredWidget(int mouseX, int mouseY, GuiGraphics drawContext) {
      if (this.shouldRenderHoverStuff()) {
         if (this.hoveredWidget != null) {
            this.hoveredWidget.postRenderHovered(mouseX, mouseY, false, drawContext);
         }
      }
   }

   public static boolean isMouseOver(int mouseX, int mouseY, int x, int y, int width, int height) {
      return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
   }

   public int getStringWidth(String text) {
      return this.textRenderer.width(text);
   }

   public void drawString(GuiGraphics drawContext, String text, int x, int y, int color) {
      drawContext.drawString(this.textRenderer, text, x, y, color, false);
   }

   public void drawStringWithShadow(GuiGraphics drawContext, String text, int x, int y, int color) {
      drawContext.drawString(this.textRenderer, text, x, y, color);
   }

   public int getMaxPrettyNameLength(List<? extends IConfigBase> configs) {
      int width = 0;

      for (IConfigBase config : configs) {
         width = Math.max(width, this.getStringWidth(config.getConfigGuiDisplayName()));
      }

      return width;
   }

   public static void openGui(Screen gui) {
      Minecraft.getInstance().setScreen(gui);
   }

   public static boolean isShiftDown() {
      return hasShiftDown();
   }

   public static boolean isCtrlDown() {
      return hasControlDown();
   }

   public static boolean isAltDown() {
      return hasAltDown();
   }
}
