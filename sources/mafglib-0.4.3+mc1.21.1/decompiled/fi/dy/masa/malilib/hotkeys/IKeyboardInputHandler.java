package fi.dy.masa.malilib.hotkeys;

public interface IKeyboardInputHandler {
   default boolean onKeyInput(int keyCode, int scanCode, int modifiers, boolean eventKeyState) {
      return false;
   }
}
