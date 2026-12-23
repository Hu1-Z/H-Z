package com.mrcrayfish.framework.api.network;

import org.jetbrains.annotations.Nullable;

public record FrameworkResponse(boolean state, @Nullable String message) {
   public static final FrameworkResponse SUCCESS = success();

   public boolean isError() {
      return !this.state;
   }

   public static FrameworkResponse success() {
      return new FrameworkResponse(true, null);
   }

   public static FrameworkResponse error(String message) {
      return new FrameworkResponse(false, message);
   }
}
