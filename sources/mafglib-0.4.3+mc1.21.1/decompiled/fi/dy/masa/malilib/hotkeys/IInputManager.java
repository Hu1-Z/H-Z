package fi.dy.masa.malilib.hotkeys;

public interface IInputManager {
   void registerKeyboardInputHandler(IKeyboardInputHandler var1);

   void unregisterKeyboardInputHandler(IKeyboardInputHandler var1);

   void registerMouseInputHandler(IMouseInputHandler var1);

   void unregisterMouseInputHandler(IMouseInputHandler var1);
}
