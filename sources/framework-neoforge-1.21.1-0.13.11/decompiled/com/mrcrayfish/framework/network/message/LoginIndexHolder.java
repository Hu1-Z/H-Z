package com.mrcrayfish.framework.network.message;

import java.util.function.IntSupplier;

public abstract class LoginIndexHolder implements IntSupplier {
   private int loginIndex;

   public void setLoginIndex(int loginIndex) {
      this.loginIndex = loginIndex;
   }

   public int getLoginIndex() {
      return this.loginIndex;
   }

   @Override
   public int getAsInt() {
      return this.getLoginIndex();
   }
}
