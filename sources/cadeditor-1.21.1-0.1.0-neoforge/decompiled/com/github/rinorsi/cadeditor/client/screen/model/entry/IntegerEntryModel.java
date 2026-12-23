package com.github.rinorsi.cadeditor.client.screen.model.entry;

import com.github.franckyi.guapi.api.util.Predicates;
import com.github.rinorsi.cadeditor.client.screen.model.category.CategoryModel;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.network.chat.MutableComponent;

public class IntegerEntryModel extends NumberEntryModel<Integer> {
   public IntegerEntryModel(CategoryModel category, MutableComponent label, int value, Consumer<Integer> action) {
      super(category, label, value, action, Predicates.IS_INT, i -> Integer.toString(i), Integer::parseInt);
   }

   public IntegerEntryModel(CategoryModel category, MutableComponent label, int value, Consumer<Integer> action, Predicate<Integer> validator) {
      super(category, label, value, action, validator, Predicates.IS_INT, i -> Integer.toString(i), Integer::parseInt);
   }

   @Override
   public double getArrowStepShift() {
      return 5.0;
   }

   @Override
   public double getArrowStepCtrl() {
      return 1.0;
   }

   public Integer offsetValue(Integer current, double delta) {
      long adjusted = Math.round(current.intValue() + delta);
      if (adjusted > 2147483647L) {
         return Integer.MAX_VALUE;
      } else {
         return adjusted < -2147483648L ? Integer.MIN_VALUE : (int)adjusted;
      }
   }
}
