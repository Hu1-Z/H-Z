package com.tacz.guns.network;

import java.util.function.IntSupplier;

public abstract class LoginIndexHolder implements IntSupplier {
   private int loginIndex;

   public int getLoginIndex() {
      return this.loginIndex;
   }

   public void setLoginIndex(int loginIndex) {
      this.loginIndex = loginIndex;
   }

   @Override
   public int getAsInt() {
      return this.getLoginIndex();
   }
}
