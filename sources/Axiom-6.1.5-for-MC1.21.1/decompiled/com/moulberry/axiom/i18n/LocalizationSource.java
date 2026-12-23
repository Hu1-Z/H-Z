package com.moulberry.axiom.i18n;

import com.moulberry.axiom.utils.ResourcePackUtils;
import java.util.function.Consumer;
import net.minecraft.class_2561;
import net.minecraft.class_3262;
import net.minecraft.class_3285;
import net.minecraft.class_3288;

public class LocalizationSource implements class_3285 {
   public static LocalizationSource INSTANCE = new LocalizationSource();
   private boolean attemptedLoadImmediate = false;
   private class_3262 packResources = null;

   public void setResources(class_3262 packResources) {
      this.packResources = packResources;
   }

   public void method_14453(Consumer<class_3288> consumer) {
      if (this.packResources != null) {
         class_3288 pack = ResourcePackUtils.createBuiltIn("axiom_translations", class_2561.method_43470("Axiom Translations"), this.packResources);
         consumer.accept(pack);
      } else if (!this.attemptedLoadImmediate) {
         this.attemptedLoadImmediate = true;
         LocalizationLoader.applyCachedTranslations();
         if (this.packResources != null) {
            class_3288 pack = ResourcePackUtils.createBuiltIn("axiom_translations", class_2561.method_43470("Axiom Translations"), this.packResources);
            consumer.accept(pack);
         }
      }
   }
}
