package com.github.franckyi.guapi.base.node;

import com.github.franckyi.databindings.api.BooleanProperty;
import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.CheckBox;
import net.minecraft.network.chat.Component;

public abstract class AbstractCheckBox extends AbstractLabeled implements CheckBox {
   private final BooleanProperty checkedProperty = BooleanProperty.create();

   protected AbstractCheckBox() {
      this(GuapiHelper.EMPTY_TEXT);
   }

   protected AbstractCheckBox(String label) {
      this(GuapiHelper.text(label));
   }

   protected AbstractCheckBox(Component label) {
      super(label);
      this.labelProperty().addListener(this::shouldComputeSize);
   }

   @Override
   public BooleanProperty checkedProperty() {
      return this.checkedProperty;
   }
}
