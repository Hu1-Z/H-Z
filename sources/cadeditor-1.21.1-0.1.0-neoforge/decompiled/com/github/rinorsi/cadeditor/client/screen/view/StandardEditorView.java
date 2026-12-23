package com.github.rinorsi.cadeditor.client.screen.view;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.HBox;
import com.github.franckyi.guapi.api.node.TexturedButton;
import com.github.rinorsi.cadeditor.client.ModTextures;
import com.github.rinorsi.cadeditor.client.util.texteditor.StyleType;
import com.github.rinorsi.cadeditor.client.util.texteditor.TextEditorActionHandler;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

public class StandardEditorView extends CategoryEntryScreenView {
   private List<TexturedButton> styleButtons;
   private List<TexturedButton> colorButtons;
   private TexturedButton resetColorButton;
   private TexturedButton customColorButton;
   private TexturedButton chooseCustomColorButton;
   private HBox textEditorButtons;
   private Supplier<TextEditorActionHandler> textEditorSupplier;

   @Override
   public void build() {
      super.build();
      this.colorButtons = Arrays.asList(
         this.createTextColorButton("black", ModTextures.COLOR_BLACK, ModTexts.BLACK),
         this.createTextColorButton("dark_blue", ModTextures.COLOR_DARK_BLUE, ModTexts.DARK_BLUE),
         this.createTextColorButton("dark_green", ModTextures.COLOR_DARK_GREEN, ModTexts.DARK_GREEN),
         this.createTextColorButton("dark_aqua", ModTextures.COLOR_DARK_AQUA, ModTexts.DARK_AQUA),
         this.createTextColorButton("dark_red", ModTextures.COLOR_DARK_RED, ModTexts.DARK_RED),
         this.createTextColorButton("dark_purple", ModTextures.COLOR_DARK_PURPLE, ModTexts.DARK_PURPLE),
         this.createTextColorButton("gold", ModTextures.COLOR_GOLD, ModTexts.GOLD),
         this.createTextColorButton("gray", ModTextures.COLOR_GRAY, ModTexts.GRAY),
         this.createTextColorButton("dark_gray", ModTextures.COLOR_DARK_GRAY, ModTexts.DARK_GRAY),
         this.createTextColorButton("blue", ModTextures.COLOR_BLUE, ModTexts.BLUE),
         this.createTextColorButton("green", ModTextures.COLOR_GREEN, ModTexts.GREEN),
         this.createTextColorButton("aqua", ModTextures.COLOR_AQUA, ModTexts.AQUA),
         this.createTextColorButton("red", ModTextures.COLOR_RED, ModTexts.RED),
         this.createTextColorButton("light_purple", ModTextures.COLOR_LIGHT_PURPLE, ModTexts.LIGHT_PURPLE),
         this.createTextColorButton("yellow", ModTextures.COLOR_YELLOW, ModTexts.YELLOW),
         this.createTextColorButton("white", ModTextures.COLOR_WHITE, ModTexts.WHITE)
      );
      this.styleButtons = Arrays.asList(
         this.createTextButton(StyleType.BOLD, ModTextures.TEXT_BOLD, ModTexts.BOLD),
         this.createTextButton(StyleType.ITALIC, ModTextures.TEXT_ITALIC, ModTexts.ITALIC),
         this.createTextButton(StyleType.UNDERLINED, ModTextures.TEXT_UNDERLINED, ModTexts.UNDERLINED),
         this.createTextButton(StyleType.STRIKETHROUGH, ModTextures.TEXT_STRIKETHROUGH, ModTexts.STRIKETHROUGH),
         this.createTextButton(StyleType.OBFUSCATED, ModTextures.TEXT_OBFUSCATED, ModTexts.OBFUSCATED)
      );
      this.buttonBarRight
         .getChildren()
         .add(
            0,
            this.textEditorButtons = GuapiHelper.hBox(
                  buttons -> {
                     buttons.add(GuapiHelper.hBox(middle -> {
                        this.styleButtons.forEach(middle::add);
                        middle.spacing(2);
                     }));
                     buttons.add(
                        GuapiHelper.hBox(
                           right -> {
                              right.add(GuapiHelper.vBox(colors -> {
                                 colors.add(GuapiHelper.hBox(2, this.colorButtons.subList(0, this.colorButtons.size() / 2)));
                                 colors.add(GuapiHelper.hBox(2, this.colorButtons.subList(this.colorButtons.size() / 2, this.colorButtons.size())));
                                 colors.spacing(2);
                              }));
                              right.add(
                                 this.customColorButton = GuapiHelper.texturedButton(null, 1, 1, false)
                                    .prefSize(7, 16)
                                    .visible(false)
                                    .tooltip(ModTexts.CUSTOM_COLOR)
                              );
                              right.add(
                                 this.chooseCustomColorButton = GuapiHelper.texturedButton(ModTextures.COLOR_CUSTOM, 16, 16, false)
                                    .tooltip(ModTexts.choose(ModTexts.CUSTOM_COLOR))
                              );
                              right.spacing(2);
                           }
                        )
                     );
                     buttons.spacing(10);
                  }
               )
               .align(GuapiHelper.CENTER_RIGHT)
         );
   }

   private TexturedButton createTextButton(StyleType target, ResourceLocation id, MutableComponent tooltipText) {
      return GuapiHelper.texturedButton(id, 16, 16, false).tooltip(tooltipText).action(e -> {
         if (this.textEditorSupplier != null) {
            e.consume();
            this.textEditorSupplier.get().addStyleFormatting(target);
         }
      });
   }

   private TexturedButton createTextColorButton(String color, ResourceLocation id, MutableComponent tooltipText) {
      return GuapiHelper.texturedButton(id, 7, 7, false).tooltip(tooltipText).action(e -> {
         if (this.textEditorSupplier != null) {
            e.consume();
            this.textEditorSupplier.get().addColorFormatting(color);
         }
      });
   }

   public TexturedButton getCustomColorButton() {
      return this.customColorButton;
   }

   public TexturedButton getChooseCustomColorButton() {
      return this.chooseCustomColorButton;
   }

   public HBox getTextEditorButtons() {
      return this.textEditorButtons;
   }

   public void setTextEditorSupplier(Supplier<TextEditorActionHandler> supplier) {
      this.textEditorSupplier = supplier;
   }

   public void updateTextEditorToolbar(TextEditorActionHandler handler) {
      boolean hasEditor = handler != null;
      boolean allowColors = hasEditor && handler.supportsColorFormatting();
      boolean allowStyles = hasEditor && handler.supportsStyleFormatting();
      if (hasEditor && handler.supportsColorReset()) {
         boolean allowReset = true;
      } else {
         boolean allowReset = false;
      }

      boolean allowCustomPicker = hasEditor && handler.supportsCustomColorPicker();
      this.styleButtons.forEach(button -> button.setDisable(!allowStyles));
      this.colorButtons.forEach(button -> button.setDisable(!allowColors));
      this.chooseCustomColorButton.setDisable(!allowColors);
      this.chooseCustomColorButton.setVisible(allowCustomPicker);
      this.customColorButton.setDisable(!allowColors);
      this.customColorButton.setVisible(allowCustomPicker);
   }
}
