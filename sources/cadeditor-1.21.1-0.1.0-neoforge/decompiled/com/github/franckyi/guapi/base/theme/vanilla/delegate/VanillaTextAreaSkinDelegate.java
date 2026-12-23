package com.github.franckyi.guapi.base.theme.vanilla.delegate;

import com.github.franckyi.guapi.api.node.TextArea;
import com.github.rinorsi.cadeditor.mixin.MultiLineEditBoxMixin;
import com.github.rinorsi.cadeditor.mixin.MultilineTextFieldMixin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.Whence;
import net.minecraft.client.gui.screens.Screen;

public class VanillaTextAreaSkinDelegate<N extends TextArea> extends MultiLineEditBox implements VanillaWidgetSkinDelegate {
   private final N node;
   private final MultiLineEditBoxMixin self;
   private final MultilineTextFieldMixin textFieldMixin;

   public VanillaTextAreaSkinDelegate(N node) {
      super(Minecraft.getInstance().font, node.getX(), node.getY(), node.getWidth() - 8, node.getHeight(), node.getPlaceholder(), node.getLabel());
      this.node = node;
      this.self = (MultiLineEditBoxMixin)this;
      this.textFieldMixin = (MultilineTextFieldMixin)this.self.getTextField();
      this.active = !node.isDisabled();
      this.setCharacterLimit(node.getMaxLength());
      this.setValue(node.getText());
      this.setFocused(node.isFocused());
      this.setValueListener(node::setText);
      node.xProperty().addListener(this::setX);
      node.yProperty().addListener(this::setY);
      node.widthProperty().addListener(newVal -> {
         this.setWidth(newVal - 8);
         this.textFieldMixin.setWidth(newVal - 8);
         this.textFieldMixin.invokeReflowDisplayLines();
      });
      node.heightProperty().addListener(newVal -> this.height = newVal);
      node.disabledProperty().addListener(newVal -> this.active = !newVal);
      node.labelProperty().addListener(this::setMessage);
      node.maxLengthProperty().addListener(this::setCharacterLimit);
      node.textProperty().addListener(this::updateText);
      node.focusedProperty().addListener(this::setFocused);
      this.self.getTextField().seekCursor(Whence.ABSOLUTE, 0);
   }

   private void updateText(String text) {
      if (this.node.getValidator().test(text)) {
         if (text.length() > this.node.getMaxLength()) {
            this.textFieldMixin.setRawValue(text.substring(0, this.node.getMaxLength()));
         } else {
            this.textFieldMixin.setRawValue(text);
         }

         this.textFieldMixin.invokeReflowDisplayLines();
      }
   }

   public boolean mouseClicked(double d, double e, int i) {
      if (this.withinContentAreaPoint(d, e) && i == 0) {
         this.self.getTextField().setSelecting(Screen.hasShiftDown());
         this.self.invokeSeekCursorScreen(d, e);
         return true;
      } else {
         return super.mouseClicked(d, e, i);
      }
   }
}
