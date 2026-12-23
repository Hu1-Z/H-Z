package fr.madu59.fwa.config.configscreen.entries.builders;

import fr.madu59.fwa.config.Option;
import fr.madu59.fwa.config.configscreen.MyConfigListWidget;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public class ButtonBuilder extends AbstractEntryBuilder {
   private Button button;
   private Option<?> option;
   private String indent = "";

   public ButtonBuilder(MyConfigListWidget list, Option<?> option) {
      this.parent = list;
      this.option = option;
      this.name = option.getName();
   }

   public ButtonBuilder isEnabled(BooleanSupplier supplier) {
      this.isEnabledSupplier = supplier;
      return this;
   }

   public ButtonBuilder indent(String indent) {
      this.indent = indent;
      return this;
   }

   public ButtonBuilder indent() {
      this.indent = this.getDefaultIndent();
      return this;
   }

   public void build() {
      this.button = Button.builder(
            Component.translatable("fwa.config.value." + this.option.getValue().toString().toLowerCase()), btn -> this.option.setToNextValue()
         )
         .bounds(0, 0, 100, 20)
         .build();
      this.parent.addBuiltEntry(new MyConfigListWidget.ButtonEntry(this.parent, this.button, this.option, this.indent, this.isEnabledSupplier));
   }
}
