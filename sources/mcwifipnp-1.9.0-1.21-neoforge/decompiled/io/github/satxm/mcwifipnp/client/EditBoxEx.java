package io.github.satxm.mcwifipnp.client;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

public class EditBoxEx<T> extends EditBox {
   public static final int TEXT_COLOR_HINT = 7368816;
   public static final int TEXT_COLOR_NORMAL = 14737632;
   public static final int TEXT_COLOR_WARN = 16777045;
   public static final int TEXT_COLOR_ERROR = 16733525;
   protected T defaultValue;
   protected EditBoxEx.ValidatorResult defaultState;
   protected Function<T, String> valueToStringMap;
   protected Function<String, T> stringToValueMap;
   protected BiConsumer<EditBoxEx.ValidatorResult, T> responder;
   protected Function<T, EditBoxEx.ValidatorResult> validator;
   protected EditBoxEx.ValidatorResult validatorFailedState;

   public EditBoxEx(Font font, int x, int y, int width, int height, Component name) {
      super(font, x, y, width, height, name);
   }

   public void onTextChanged(String newText) {
      T newValue;
      EditBoxEx.ValidatorResult newState;
      if (newText.isBlank()) {
         newValue = this.defaultValue;
         newState = this.defaultState;
      } else {
         newValue = null;
         newState = this.validatorFailedState;

         try {
            newValue = this.stringToValueMap.apply(newText);
            if (this.defaultValue.equals(newValue)) {
               newState = this.defaultState;
            } else {
               newState = this.validator.apply(newValue);
               if (newState == null) {
                  newState = EditBoxEx.ValidatorResult.normal(this.defaultState.toolTip());
               }
            }
         } catch (Exception var5) {
         }
      }

      this.setTextColor(newState.textColor());
      this.setTooltip(newState.toolTip());
      this.responder.accept(newState, newState == this.validatorFailedState ? null : newValue);
   }

   public void setFocused(boolean newValue) {
      super.setFocused(newValue);
      if (!newValue && this.getValue().isBlank()) {
         this.setValue(this.valueToStringMap.apply(this.defaultValue));
      }
   }

   public static EditBoxEx<Integer> numerical(Font font, int x, int y, int width, int height, Component name) {
      EditBoxEx<Integer> instance = new EditBoxEx<>(font, x, y, width, height, name);
      instance.valueToStringMap = i -> Integer.toString(i);
      instance.stringToValueMap = Integer::parseInt;
      return instance;
   }

   public static EditBoxEx<String> text(Font font, int x, int y, int width, int height, Component name) {
      EditBoxEx<String> instance = new EditBoxEx<>(font, x, y, width, height, name);
      instance.valueToStringMap = Function.identity();
      instance.stringToValueMap = Function.identity();
      return instance;
   }

   public EditBoxEx<T> defaults(T defaultValue, int textColor, Tooltip toolTip) {
      this.defaultValue = defaultValue;
      this.defaultState = new EditBoxEx.ValidatorResult(textColor, toolTip, true, true);
      this.setValue(this.valueToStringMap.apply(defaultValue));
      this.setTextColor(this.defaultState.textColor());
      this.setTooltip(this.defaultState.toolTip());
      return this;
   }

   public EditBoxEx<T> invalid(int textColor, Tooltip toolTip) {
      this.validatorFailedState = new EditBoxEx.ValidatorResult(textColor, toolTip, false, false);
      return this;
   }

   public EditBoxEx<T> validator(Function<T, EditBoxEx.ValidatorResult> validator) {
      this.validator = validator;
      return this;
   }

   public EditBoxEx<T> bistate(T defaultValue, Tooltip toolTip, Predicate<T> validator) {
      this.defaults(defaultValue, 7368816, toolTip);
      this.invalid(16733525, toolTip);
      this.validator(t -> validator.test(t) ? new EditBoxEx.ValidatorResult(14737632, toolTip, true, true) : this.validatorFailedState);
      return this;
   }

   public EditBoxEx<T> maxLength(int len) {
      this.setMaxLength(len);
      return this;
   }

   public EditBoxEx<T> responder(BiConsumer<EditBoxEx.ValidatorResult, T> responder) {
      this.responder = responder;
      this.setResponder(this::onTextChanged);
      return this;
   }

   public record ValidatorResult(int textColor, Tooltip toolTip, boolean valid, boolean updateBackendValue) {
      public static EditBoxEx.ValidatorResult normal(Tooltip toolTip) {
         return new EditBoxEx.ValidatorResult(14737632, toolTip, true, true);
      }
   }
}
