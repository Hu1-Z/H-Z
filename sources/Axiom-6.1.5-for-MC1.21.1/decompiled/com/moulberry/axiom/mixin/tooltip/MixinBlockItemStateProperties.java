package com.moulberry.axiom.mixin.tooltip;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.hooks.BlockItemStatePropertiesExt;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_5250;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(targets = "net/minecraft/class_9275")
public abstract class MixinBlockItemStateProperties implements BlockItemStatePropertiesExt {
   @Unique
   private List<class_2561> cachedTooltipLines = null;

   @Shadow
   public abstract Map<String, String> comp_2381();

   @Override
   public void axiom$addToTooltip(Consumer<class_2561> consumer, Set<String> ignore) {
      if (Axiom.configuration.visuals.showBlockStateTooltip) {
         if (this.cachedTooltipLines == null) {
            this.cachedTooltipLines = new ArrayList<>();
            ArrayList<Entry<String, String>> properties = new ArrayList<>(this.comp_2381().entrySet());
            properties.sort(Entry.comparingByKey());

            for (Entry<String, String> entry : properties) {
               if (!ignore.contains(entry.getKey())) {
                  String value = entry.getValue();
                  if (!value.isBlank()) {
                     class_5250 component = class_2561.method_43470(entry.getKey() + ": ").method_27692(class_124.field_1080);
                     boolean isNumber = true;
                     int length = value.length();

                     for (int i = 0; i < length; i++) {
                        char c = value.charAt(i);
                        if (c < '0' || c > '9') {
                           isNumber = false;
                           break;
                        }
                     }

                     if (isNumber) {
                        component = component.method_10852(class_2561.method_43470(value).method_27692(class_124.field_1078));
                        this.cachedTooltipLines.add(component);
                     } else {
                        String lower = value.toLowerCase(Locale.ROOT);
                        if (lower.equals("true")) {
                           component = component.method_10852(class_2561.method_43470(value).method_27692(class_124.field_1060));
                           this.cachedTooltipLines.add(component);
                        } else if (lower.equals("false")) {
                           component = component.method_10852(class_2561.method_43470(value).method_27692(class_124.field_1061));
                           this.cachedTooltipLines.add(component);
                        } else {
                           component = component.method_10852(class_2561.method_43470(value).method_27692(class_124.field_1075));
                           this.cachedTooltipLines.add(component);
                        }
                     }
                  }
               }
            }
         }

         this.cachedTooltipLines.forEach(consumer);
      }
   }
}
