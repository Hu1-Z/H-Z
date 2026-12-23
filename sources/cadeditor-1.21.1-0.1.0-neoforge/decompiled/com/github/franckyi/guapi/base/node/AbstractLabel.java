package com.github.franckyi.guapi.base.node;

import com.github.franckyi.databindings.api.BooleanProperty;
import com.github.franckyi.databindings.api.ObjectProperty;
import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.Label;
import com.github.franckyi.guapi.api.util.Align;
import net.minecraft.network.chat.Component;

public abstract class AbstractLabel extends AbstractLabeled implements Label {
   private final ObjectProperty<Align> textAlignProperty = ObjectProperty.create(Align.TOP_LEFT);
   private final BooleanProperty shadowProperty = BooleanProperty.create(true);

   protected AbstractLabel() {
      this(GuapiHelper.EMPTY_TEXT);
   }

   protected AbstractLabel(String text) {
      this(text, true);
   }

   protected AbstractLabel(Component text) {
      this(text, true);
   }

   protected AbstractLabel(String text, boolean shadow) {
      this(GuapiHelper.text(text), shadow);
   }

   protected AbstractLabel(Component label, boolean shadow) {
      super(label);
      this.setShadow(shadow);
      this.labelProperty().addListener(this::shouldComputeSize);
   }

   @Override
   public ObjectProperty<Align> textAlignProperty() {
      return this.textAlignProperty;
   }

   @Override
   public BooleanProperty shadowProperty() {
      return this.shadowProperty;
   }
}
