package fr.madu59.fwa.config.configscreen.entries.builders;

import fr.madu59.fwa.config.configscreen.MyConfigListWidget;
import java.util.function.BooleanSupplier;

public class CategoryBuilder extends AbstractEntryBuilder {
   public CategoryBuilder(MyConfigListWidget list, String name) {
      this.parent = list;
      this.name = name;
   }

   public CategoryBuilder isEnabled(BooleanSupplier supplier) {
      this.isEnabledSupplier = supplier;
      return this;
   }

   public void build() {
      this.parent.addBuiltEntry(new MyConfigListWidget.CategoryEntry(this.parent, this.name, this.isEnabledSupplier));
   }
}
