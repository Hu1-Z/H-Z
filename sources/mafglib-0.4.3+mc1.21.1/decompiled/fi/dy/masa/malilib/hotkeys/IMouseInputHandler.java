package fi.dy.masa.malilib.hotkeys;

public interface IMouseInputHandler {
   default boolean onMouseClick(int mouseX, int mouseY, int eventButton, boolean eventButtonState) {
      return false;
   }

   default boolean onMouseScroll(int mouseX, int mouseY, double amount) {
      return false;
   }

   default void onMouseMove(int mouseX, int mouseY) {
   }
}
