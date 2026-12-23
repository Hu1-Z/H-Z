package com.mrcrayfish.framework.api.config.validate;

import net.minecraft.network.chat.Component;

public interface Validator<T> {
   boolean test(T var1);

   Component getHint();

   default String getCommentHint() {
      return "";
   }
}
