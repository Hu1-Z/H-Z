package com.github.franckyi.guapi.base.theme.vanilla;

import com.github.franckyi.guapi.api.RenderHelper;
import com.github.franckyi.guapi.api.node.CheckBox;
import com.github.franckyi.guapi.base.theme.vanilla.delegate.VanillaCheckBoxSkinDelegate;

public class VanillaCheckBoxSkin extends AbstractVanillaWidgetSkin<CheckBox, VanillaCheckBoxSkinDelegate> {
   protected VanillaCheckBoxSkin(CheckBox node) {
      super(node, new VanillaCheckBoxSkinDelegate(node));
   }

   public int computeHeight(CheckBox node) {
      return 16;
   }

   public int computeWidth(CheckBox node) {
      return node.getLabel() != null && !node.getLabel().getString().isEmpty() ? RenderHelper.getFontWidth(node.getLabel()) + 20 : 16;
   }
}
