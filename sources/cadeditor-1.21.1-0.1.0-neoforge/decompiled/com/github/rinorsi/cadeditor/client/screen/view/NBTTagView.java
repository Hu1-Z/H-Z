package com.github.rinorsi.cadeditor.client.screen.view;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.mvc.View;
import com.github.franckyi.guapi.api.node.HBox;
import com.github.franckyi.guapi.api.node.Label;
import com.github.franckyi.guapi.api.node.TextField;
import com.github.franckyi.guapi.api.node.TexturedButton;
import com.github.rinorsi.cadeditor.client.ModTextures;
import java.util.function.Predicate;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

public class NBTTagView implements View {
   private final ResourceLocation texture;
   private final MutableComponent tooltip;
   private Predicate<String> validator;
   private HBox root;
   private TextField nameField;
   private Label separator;
   private TextField valueField;
   private TexturedButton suggestionButton;

   public NBTTagView(ResourceLocation texture, MutableComponent tooltip, Predicate<String> validator) {
      this(texture, tooltip);
      this.validator = validator;
   }

   public NBTTagView(ResourceLocation texture, MutableComponent tooltip) {
      this.texture = texture;
      this.tooltip = tooltip;
   }

   @Override
   public void build() {
      this.root = GuapiHelper.hBox(root -> {
         root.add(GuapiHelper.imageView(this.texture, 16, 16).tooltip(this.tooltip));
         root.add(this.nameField = GuapiHelper.textField().prefHeight(14).prefWidth(120));
         root.add(this.separator = GuapiHelper.label(":"));
         root.add(this.valueField = GuapiHelper.textField().prefHeight(14));
         root.add(this.suggestionButton = GuapiHelper.texturedButton(ModTextures.SEARCH, 16, 16, false));
         root.spacing(5).align(GuapiHelper.CENTER_LEFT);
      });
      if (this.validator != null) {
         this.valueField.setValidator(this.validator);
      }

      this.suggestionButton.setVisible(false);
      this.suggestionButton.setDisable(true);
   }

   public HBox getRoot() {
      return this.root;
   }

   public TextField getNameField() {
      return this.nameField;
   }

   public Label getSeparator() {
      return this.separator;
   }

   public TextField getValueField() {
      return this.valueField;
   }

   public TexturedButton getSuggestionButton() {
      return this.suggestionButton;
   }
}
