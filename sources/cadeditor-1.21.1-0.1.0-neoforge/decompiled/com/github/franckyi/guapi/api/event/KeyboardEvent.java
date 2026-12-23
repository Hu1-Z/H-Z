package com.github.franckyi.guapi.api.event;

public interface KeyboardEvent extends ScreenEvent {
   int getModifiers();

   default boolean isShiftKeyDown() {
      return (this.getModifiers() & 1) != 0;
   }

   default boolean isControlKeyDown() {
      return (this.getModifiers() & 2) != 0;
   }

   default boolean isAltKeyDown() {
      return (this.getModifiers() & 4) != 0;
   }

   default boolean isSuperKeyDown() {
      return (this.getModifiers() & 8) != 0;
   }

   default boolean isCapsLockEnabled() {
      return (this.getModifiers() & 16) != 0;
   }

   default boolean isNumLockEnabled() {
      return (this.getModifiers() & 32) != 0;
   }
}
