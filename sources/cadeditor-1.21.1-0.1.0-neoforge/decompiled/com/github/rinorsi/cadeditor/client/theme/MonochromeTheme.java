package com.github.rinorsi.cadeditor.client.theme;

import com.github.franckyi.guapi.api.node.Button;
import com.github.franckyi.guapi.api.node.CheckBox;
import com.github.franckyi.guapi.api.node.EnumButton;
import com.github.franckyi.guapi.api.node.HBox;
import com.github.franckyi.guapi.api.node.ImageView;
import com.github.franckyi.guapi.api.node.ItemView;
import com.github.franckyi.guapi.api.node.Label;
import com.github.franckyi.guapi.api.node.ListView;
import com.github.franckyi.guapi.api.node.Node;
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
import com.github.franckyi.guapi.base.theme.vanilla.VanillaTheme;

public final class MonochromeTheme extends AbstractTheme {
   public static final Theme INSTANCE = new MonochromeTheme();

   private MonochromeTheme() {
      this.registerSkinInstance(Label.class, MonochromeLabelSkin.INSTANCE);
      this.registerSkinSupplier(Button.class, MonochromeButtonSkin::new);
      this.mirrorVanillaSkin(TexturedButton.class);
      this.mirrorVanillaSkin(EnumButton.class);
      this.mirrorVanillaSkin(TextField.class);
      this.mirrorVanillaSkin(CheckBox.class);
      this.mirrorVanillaSkin(ListView.class);
      this.mirrorVanillaSkin(TreeView.class);
      this.mirrorVanillaSkin(ToggleButton.class);
      this.mirrorVanillaSkin(TexturedToggleButton.class);
      this.mirrorVanillaSkin(Slider.class);
      this.mirrorVanillaSkin(TextArea.class);
      this.mirrorVanillaSkin(HBox.class);
      this.mirrorVanillaSkin(VBox.class);
      this.mirrorVanillaSkin(ImageView.class);
      this.mirrorVanillaSkin(ItemView.class);
      this.mirrorVanillaSkin(SpriteView.class);
   }

   private <N extends Node> void mirrorVanillaSkin(Class type) {
      this.registerGenericSkinSupplier(type, node -> VanillaTheme.INSTANCE.supplySkin(node, type));
   }
}
