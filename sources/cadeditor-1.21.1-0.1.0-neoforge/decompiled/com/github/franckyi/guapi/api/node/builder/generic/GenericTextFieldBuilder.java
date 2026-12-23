package com.github.franckyi.guapi.api.node.builder.generic;

import com.github.franckyi.guapi.api.node.TextField;
import java.util.Collection;
import java.util.function.Predicate;
import net.minecraft.network.chat.Component;

public interface GenericTextFieldBuilder<N extends TextField> extends TextField, GenericLabeledBuilder<N> {
   default N text(String value) {
      return this.with(n -> n.setText(value));
   }

   default N maxLength(int value) {
      return this.with(n -> n.setMaxLength(value));
   }

   default N validator(Predicate<String> value) {
      return this.with(n -> n.setValidator(value));
   }

   default N validationForced(boolean value) {
      return this.with(n -> n.setValidationForced(value));
   }

   default N suggestions(String... value) {
      return this.with(n -> n.getSuggestions().setAll(value));
   }

   default N suggestion(Collection<? extends String> value) {
      return this.with(n -> n.getSuggestions().setAll(value));
   }

   default N placeholder(Component value) {
      return this.with(n -> n.setPlaceholder(value));
   }
}
