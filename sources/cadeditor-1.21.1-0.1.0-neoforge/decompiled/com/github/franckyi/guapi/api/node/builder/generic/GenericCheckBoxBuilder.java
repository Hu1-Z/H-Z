package com.github.franckyi.guapi.api.node.builder.generic;

import com.github.franckyi.guapi.api.node.CheckBox;

public interface GenericCheckBoxBuilder<N extends CheckBox> extends CheckBox, GenericLabeledBuilder<N> {
   default N checked(boolean value) {
      return this.with(n -> n.setChecked(value));
   }

   default N checked() {
      return this.checked(true);
   }
}
