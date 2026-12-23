package com.github.franckyi.guapi.base.theme.vanilla;

import com.github.franckyi.guapi.api.node.HBox;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.theme.Skin;

public class VanillaHBoxSkin extends AbstractVanillaGroupSkin<HBox> {
   public static final Skin<HBox> INSTANCE = new VanillaHBoxSkin();

   private VanillaHBoxSkin() {
   }

   public int computeWidth(HBox node) {
      return node.getChildren().parallelStream().mapToInt(Node::getWidth).sum() + node.getSpacing() * (node.getChildren().size() - 1);
   }

   public int computeHeight(HBox node) {
      return node.getChildren().parallelStream().mapToInt(Node::getHeight).max().orElse(0);
   }
}
