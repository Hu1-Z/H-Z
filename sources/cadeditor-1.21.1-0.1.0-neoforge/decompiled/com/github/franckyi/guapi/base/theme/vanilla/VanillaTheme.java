package com.github.franckyi.guapi.base.theme.vanilla;

import com.github.franckyi.guapi.api.node.Button;
import com.github.franckyi.guapi.api.node.CheckBox;
import com.github.franckyi.guapi.api.node.EnumButton;
import com.github.franckyi.guapi.api.node.HBox;
import com.github.franckyi.guapi.api.node.ImageView;
import com.github.franckyi.guapi.api.node.ItemView;
import com.github.franckyi.guapi.api.node.Label;
import com.github.franckyi.guapi.api.node.ListView;
import com.github.franckyi.guapi.api.node.Slider;
import com.github.franckyi.guapi.api.node.SpriteView;
import com.github.franckyi.guapi.api.node.TextArea;
import com.github.franckyi.guapi.api.node.TextField;
import com.github.franckyi.guapi.api.node.TexturedButton;
import com.github.franckyi.guapi.api.node.TexturedToggleButton;
import com.github.franckyi.guapi.api.node.ToggleButton;
import com.github.franckyi.guapi.api.node.TreeView;
import com.github.franckyi.guapi.api.node.VBox;
import com.github.franckyi.guapi.api.theme.Theme;
import com.github.franckyi.guapi.base.theme.AbstractTheme;

public final class VanillaTheme extends AbstractTheme {
   public static final Theme INSTANCE = new VanillaTheme();

   private VanillaTheme() {
      this.registerSkinInstance(Label.class, VanillaLabelSkin.INSTANCE);
      this.registerSkinInstance(HBox.class, VanillaHBoxSkin.INSTANCE);
      this.registerSkinInstance(VBox.class, VanillaVBoxSkin.INSTANCE);
      this.registerSkinInstance(ImageView.class, VanillaImageViewSkin.INSTANCE);
      this.registerSkinInstance(ItemView.class, VanillaItemViewSkin.INSTANCE);
      this.registerSkinInstance(SpriteView.class, VanillaSpriteViewSkin.INSTANCE);
      this.registerSkinSupplier(Button.class, VanillaButtonSkin::new);
      this.registerSkinSupplier(TexturedButton.class, VanillaTexturedButtonSkin::new);
      this.registerGenericSkinSupplier(EnumButton.class, VanillaEnumButtonSkin::new);
      this.registerSkinSupplier(TextField.class, VanillaTextFieldSkin::new);
      this.registerSkinSupplier(CheckBox.class, VanillaCheckBoxSkin::new);
      this.registerGenericSkinSupplier(ListView.class, VanillaListViewSkin::new);
      this.registerGenericSkinSupplier(TreeView.class, VanillaTreeViewSkin::new);
      this.registerSkinSupplier(ToggleButton.class, VanillaToggleButtonSkin::new);
      this.registerSkinSupplier(TexturedToggleButton.class, VanillaTexturedToggleButtonSkin::new);
      this.registerSkinSupplier(Slider.class, VanillaSliderSkin::new);
      this.registerSkinSupplier(TextArea.class, VanillaTextAreaSkin::new);
   }
}
