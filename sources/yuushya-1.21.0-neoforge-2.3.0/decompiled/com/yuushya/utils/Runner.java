package com.yuushya.utils;

import java.util.Objects;

public interface Runner {
   void run();

   default Runner andThen(Runner after) {
      Objects.requireNonNull(after);
      return () -> {
         this.run();
         after.run();
      };
   }
}
