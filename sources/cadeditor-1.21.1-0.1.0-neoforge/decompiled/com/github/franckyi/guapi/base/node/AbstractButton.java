package com.github.franckyi.guapi.base.node;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.Button;
import net.minecraft.network.chat.Component;

public abstract class AbstractButton extends AbstractLabeled implements Button {
   protected AbstractButton() {
      this(GuapiHelper.EMPTY_TEXT);
   }

   protected AbstractButton(String text) {
      this(GuapiHelper.text(text));
   }

   protected AbstractButton(Component label) {
      super(label);
      this.labelProperty().addListener(this::shouldComputeSize);
   }
}
