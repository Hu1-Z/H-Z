package com.moulberry.axiom.editor;

import com.moulberry.axiom.GeneralGameFeatures;
import com.moulberry.axiom.KeyPressOverlay;
import com.moulberry.axiom.UserAction;
import com.moulberry.axiom.editor.keybinds.Keybind;
import com.moulberry.axiom.editor.keybinds.KeybindCategory;
import com.moulberry.axiom.editor.keybinds.Keybinds;
import com.moulberry.axiom.editor.windows.clipboard.BlueprintBrowserWindow;
import com.moulberry.axiom.utils.AsyncFileDialogs;
import com.moulberry.axiom.utils.InputHelper;
import imgui.moulberry92.ImGui;
import imgui.moulberry92.ImGuiIO;
import imgui.moulberry92.ImGuiPlatformIO;
import imgui.moulberry92.ImGuiViewport;
import imgui.moulberry92.ImVec2;
import imgui.moulberry92.callback.ImStrConsumer;
import imgui.moulberry92.callback.ImStrSupplier;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_241;
import net.minecraft.class_310;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWCharCallback;
import org.lwjgl.glfw.GLFWCharModsCallback;
import org.lwjgl.glfw.GLFWCursorEnterCallback;
import org.lwjgl.glfw.GLFWCursorPosCallback;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.glfw.GLFWKeyCallback;
import org.lwjgl.glfw.GLFWMouseButtonCallback;
import org.lwjgl.glfw.GLFWNativeWin32;
import org.lwjgl.glfw.GLFWScrollCallback;
import org.lwjgl.glfw.GLFWWindowFocusCallback;

public class CustomImGuiImplGlfw implements CustomImGuiWindower {
   private static final String OS = System.getProperty("os.name", "generic").toLowerCase();
   protected static final boolean IS_WINDOWS = OS.contains("win");
   protected static final boolean IS_APPLE = OS.contains("mac") || OS.contains("darwin");
   private long mainWindowPtr;
   private final int[] winWidth = new int[1];
   private final int[] winHeight = new int[1];
   private final int[] fbWidth = new int[1];
   private final int[] fbHeight = new int[1];
   private final float[] windowScaleX = new float[1];
   private final float[] windowScaleY = new float[1];
   private final long[] mouseCursors = new long[11];
   private final long[] keyOwnerWindows = new long[512];
   private final boolean[] keyPressedGame = new boolean[512];
   private final boolean[] mouseJustPressed = new boolean[5];
   private final ImVec2 mousePosBackup = new ImVec2();
   private final double[] mouseX = new double[1];
   private final double[] mouseY = new double[1];
   private final int[] windowX = new int[1];
   private final int[] windowY = new int[1];
   private GLFWWindowFocusCallback prevUserCallbackWindowFocus = null;
   private GLFWMouseButtonCallback prevUserCallbackMouseButton = null;
   private GLFWScrollCallback prevUserCallbackScroll = null;
   private GLFWCursorPosCallback prevUserCallbackCursorPos = null;
   private GLFWKeyCallback prevUserCallbackKey = null;
   private GLFWCharModsCallback prevUserCallbackCharMods = null;
   private GLFWCharCallback prevUserCallbackChar = null;
   private GLFWCursorEnterCallback prevUserCallbackCursorEnter = null;
   private double time = 0.0;
   private long mouseWindowPtr;
   private MouseHandledBy grabbed = null;
   private int ignoreMouseMovements = 0;
   private boolean releasedAllKeysBecauseOfDialog = false;
   private boolean releasedAllKeysBecauseOfDisable = false;
   private final double[] grabbedOriginalMouseX = new double[1];
   private final double[] grabbedOriginalMouseY = new double[1];
   private int grabLinkedKey = 0;
   private List<class_241> interframeMousePositions = new ArrayList<>();
   private List<class_241> capturedInterframeMousePositions = new ArrayList<>();
   public float contentScale = 1.0F;
   private static double grabbedLastMouseX = 0.0;
   private static double grabbedLastMouseY = 0.0;
   private static double grabbedCurrMouseX = 0.0;
   private static double grabbedCurrMouseY = 0.0;

   @Override
   public MouseHandledBy getMouseHandledBy() {
      if (!EditorUI.isActive()) {
         return MouseHandledBy.GAME;
      } else if (this.grabbed != null) {
         return this.grabbed;
      } else {
         return EditorUI.getIO().getWantCaptureMouse() ? MouseHandledBy.IMGUI : MouseHandledBy.BOTH;
      }
   }

   @Override
   public float getContentScale() {
      return this.contentScale;
   }

   @Override
   public boolean isGrabbed() {
      return this.grabbed != null;
   }

   @Override
   public void ungrab() {
      if (this.grabbed != null) {
         this.grabbed = null;
         this.grabLinkedKey = 0;
         GLFW.glfwSetInputMode(this.mainWindowPtr, 208897, 212993);
         GLFW.glfwSetCursorPos(this.mainWindowPtr, this.grabbedOriginalMouseX[0], this.grabbedOriginalMouseY[0]);
      }
   }

   @Override
   public void setGrabbed(boolean passthroughToGame, int grabLinkedKey, double x, double y) {
      if (grabLinkedKey != 0) {
         if (grabLinkedKey < 0) {
            if (!InputHelper.isMouseDownRaw(this.mainWindowPtr, -grabLinkedKey - 1)) {
               this.ungrab();
               return;
            }
         } else if (!InputHelper.isKeyDownRaw(this.mainWindowPtr, grabLinkedKey)) {
            this.ungrab();
            return;
         }
      }

      if (this.grabbed == null) {
         this.grabbed = passthroughToGame ? MouseHandledBy.GAME : MouseHandledBy.EDITOR_GRABBED;
         if (grabLinkedKey != 0) {
            this.grabLinkedKey = grabLinkedKey;
         }

         if (x >= 0.0 && y >= 0.0) {
            this.grabbedOriginalMouseX[0] = x;
            this.grabbedOriginalMouseY[0] = y;
         } else {
            GLFW.glfwGetCursorPos(this.mainWindowPtr, this.grabbedOriginalMouseX, this.grabbedOriginalMouseY);
         }

         GLFW.glfwSetInputMode(this.mainWindowPtr, 208897, 212995);
         this.ignoreMouseMovements = 2;
         class_310.method_1551().field_1729.method_1599();
      }
   }

   @Override
   public double getGrabbedMouseDeltaX() {
      double delta = grabbedCurrMouseX - grabbedLastMouseX;
      grabbedLastMouseX = grabbedCurrMouseX;
      return delta;
   }

   @Override
   public double getGrabbedMouseDeltaY() {
      double delta = grabbedCurrMouseY - grabbedLastMouseY;
      grabbedLastMouseY = grabbedCurrMouseY;
      return delta;
   }

   public void mouseButtonCallback(long windowId, int button, int action, int mods) {
      if (!AsyncFileDialogs.hasDialog()) {
         if (action != 0) {
            KeyPressOverlay.addKey(-button - 1);
         } else {
            KeyPressOverlay.removeKey(-button - 1);
         }

         if (!EditorUI.isActive()) {
            if (this.prevUserCallbackMouseButton != null && windowId == this.mainWindowPtr) {
               this.prevUserCallbackMouseButton.invoke(windowId, button, action, mods);
            }
         } else {
            if (this.grabbed != null && action == 0 && this.grabLinkedKey < 0 && button == -this.grabLinkedKey - 1) {
               this.ungrab();
            }

            MouseHandledBy handledBy = this.getMouseHandledBy();
            this.updateKeyModifiers(EditorUI.getIO(), windowId);
            if (handledBy.allowGame() && this.prevUserCallbackMouseButton != null && windowId == this.mainWindowPtr) {
               this.prevUserCallbackMouseButton.invoke(windowId, button, action, mods);
            }

            if (handledBy.allowImgui() && action == 1 && button >= 0 && button < this.mouseJustPressed.length) {
               this.mouseJustPressed[button] = true;
            }
         }
      }
   }

   public void scrollCallback(long windowId, double xOffset, double yOffset) {
      if (!AsyncFileDialogs.hasDialog()) {
         if (xOffset != 0.0) {
            int id = xOffset > 0.0 ? -202 : -203;
            KeyPressOverlay.addKey(id);
            KeyPressOverlay.removeKey(id);
         }

         if (yOffset != 0.0) {
            int id = yOffset < 0.0 ? -201 : -200;
            KeyPressOverlay.addKey(id);
            KeyPressOverlay.removeKey(id);
         }

         if (EditorUI.isActive()) {
            ImGuiIO io = EditorUI.getIO();
            io.setMouseWheelH(io.getMouseWheelH() + (float)xOffset);
            io.setMouseWheel(io.getMouseWheel() + (float)yOffset);
            if (class_310.method_1551().field_1705.field_2035.field_1755 == null || !EditorUI.isMainFrameHovered()) {
               return;
            }
         }

         if (this.prevUserCallbackScroll != null && windowId == this.mainWindowPtr) {
            this.prevUserCallbackScroll.invoke(windowId, xOffset, yOffset);
         }
      }
   }

   public void keyCallback(long windowId, int key, int scancode, int action, int mods) {
      if (!AsyncFileDialogs.hasDialog()) {
         if (key >= 32 && key <= 348) {
            boolean shiftMod = (mods & 1) != 0;
            boolean ctrlMod = (mods & 2) != 0;
            boolean altMod = (mods & 4) != 0;
            boolean superMod = (mods & 8) != 0;
            int minecraftKey = key;
            int imguiKey = InputHelper.glfwKeysymToImguiKey(key);
            boolean keyInBoundsForGame = minecraftKey >= 0 && minecraftKey < this.keyPressedGame.length;
            if (action != 0) {
               KeyPressOverlay.addKey(key);
            } else {
               KeyPressOverlay.removeKey(key);
            }

            ImGuiIO io = EditorUI.getIO();
            if (this.grabbed != null && action == 0 && this.grabLinkedKey > 0 && imguiKey == this.grabLinkedKey) {
               this.ungrab();
            }

            if (EditorUI.isActive() && class_310.method_1551().field_1705.field_2035.field_1755 == null) {
               if (action == 1 && key != 256 && ImGuiHelper.getEditingKeybind() != null) {
                  shiftMod &= key != 340 && key != 344;
                  ctrlMod &= key != 341 && key != 345;
                  altMod &= key != 342 && key != 346;
                  superMod &= key != 343 && key != 347;
                  if (class_310.field_1703) {
                     boolean temp = ctrlMod;
                     ctrlMod = superMod;
                     superMod = temp;
                  }

                  ImGuiHelper.getEditingKeybind().set(key, shiftMod, ctrlMod, altMod, superMod);
               } else {
                  if (action == 1 && ImGuiHelper.getWantsSpecialInput()) {
                     if (key == 259 && ImGuiHelper.backspaceInput(ctrlMod)) {
                        return;
                     }

                     if (key == 32) {
                        return;
                     }
                  }

                  boolean wantsTextInput = EditorUI.getIO().getWantTextInput() || ImGuiHelper.getWantsSpecialInput();
                  if (wantsTextInput || key != 256 || action == 0 || UserAction.ESCAPE.call(null) != UserAction.ActionResult.USED_STOP) {
                     if (action != 0 && GLFW.glfwGetKey(windowId, 292) != 0) {
                        this.prevUserCallbackKey.invoke(windowId, minecraftKey, scancode, action, mods);
                        if (keyInBoundsForGame) {
                           this.keyPressedGame[minecraftKey] = action != 0;
                        }
                     } else {
                        boolean passToMinecraft = (
                              EditorUI.allowGameInputWhileCaptureKeyboard()
                                 || EditorUI.isMainFrameHovered() && io.getMouseDown(0)
                                 || !io.getWantCaptureKeyboard()
                           )
                           && !wantsTextInput;
                        if ((minecraftKey == 340 || minecraftKey == 344) && BlueprintBrowserWindow.selectMultiple) {
                           passToMinecraft = false;
                        }

                        if (action == 0) {
                           if (keyInBoundsForGame && this.keyPressedGame[minecraftKey]) {
                              passToMinecraft = true;
                           }
                        } else if (passToMinecraft) {
                           label259:
                           for (KeybindCategory category : Keybinds.categories) {
                              if (category.preventPassToGame()) {
                                 for (Keybind keybind : category.keybinds()) {
                                    if (keybind.wouldBePressed(key, shiftMod, ctrlMod, altMod, superMod)) {
                                       passToMinecraft = false;
                                       break label259;
                                    }
                                 }
                              }
                           }
                        }

                        if (passToMinecraft && this.prevUserCallbackKey != null && windowId == this.mainWindowPtr) {
                           this.prevUserCallbackKey.invoke(windowId, minecraftKey, scancode, action, mods);
                           if (keyInBoundsForGame) {
                              this.keyPressedGame[minecraftKey] = action != 0;
                           }
                        }

                        this.updateKeyModifiers(io, windowId);
                        if (key >= 0 && key < this.keyOwnerWindows.length) {
                           if (action != 1 && action != 2) {
                              if (action == 0) {
                                 if (imguiKey != 0) {
                                    io.addKeyEvent(imguiKey, false);
                                    io.setKeyEventNativeData(imguiKey, key, scancode);
                                 }

                                 this.keyOwnerWindows[key] = 0L;
                              }
                           } else {
                              if (imguiKey != 0) {
                                 io.addKeyEvent(imguiKey, true);
                                 io.setKeyEventNativeData(imguiKey, key, scancode);
                              }

                              this.keyOwnerWindows[key] = windowId;
                           }
                        }
                     }
                  }
               }
            } else {
               if (action == 0 && key >= 0 && key < this.keyOwnerWindows.length) {
                  if (imguiKey != 0) {
                     io.addKeyEvent(imguiKey, false);
                  }

                  this.keyOwnerWindows[key] = 0L;
               }

               if (this.prevUserCallbackKey != null && windowId == this.mainWindowPtr) {
                  boolean pressed = action != 0;
                  boolean passToMinecraft = true;
                  if (class_310.method_1551().field_1705.field_2035.field_1755 == null
                     && GeneralGameFeatures.handleRawKeyInput(imguiKey, pressed, shiftMod, ctrlMod, altMod, superMod)) {
                     passToMinecraft = false;
                  }

                  if (passToMinecraft || action == 0 && keyInBoundsForGame && !this.keyPressedGame[minecraftKey]) {
                     if (keyInBoundsForGame) {
                        this.keyPressedGame[minecraftKey] = action != 0;
                     }

                     this.prevUserCallbackKey.invoke(windowId, minecraftKey, scancode, action, mods);
                  }
               }
            }
         } else {
            if (this.prevUserCallbackKey != null && windowId == this.mainWindowPtr) {
               this.prevUserCallbackKey.invoke(windowId, key, scancode, action, mods);
            }
         }
      }
   }

   protected void updateKeyModifiers(ImGuiIO io, long window) {
      io.addKeyEvent(4096, GLFW.glfwGetKey(window, 341) == 1 || GLFW.glfwGetKey(window, 345) == 1);
      io.addKeyEvent(8192, GLFW.glfwGetKey(window, 340) == 1 || GLFW.glfwGetKey(window, 344) == 1);
      io.addKeyEvent(16384, GLFW.glfwGetKey(window, 342) == 1 || GLFW.glfwGetKey(window, 346) == 1);
      io.addKeyEvent(32768, GLFW.glfwGetKey(window, 343) == 1 || GLFW.glfwGetKey(window, 347) == 1);
   }

   public void cursorPosCallback(long windowId, double xpos, double ypos) {
      if (!AsyncFileDialogs.hasDialog()) {
         if (!EditorUI.isActive()) {
            if (this.prevUserCallbackCursorPos != null && windowId == this.mainWindowPtr) {
               this.prevUserCallbackCursorPos.invoke(windowId, xpos, ypos);
            }
         } else {
            MouseHandledBy handledBy = this.getMouseHandledBy();
            if (this.ignoreMouseMovements > 0) {
               grabbedCurrMouseX = xpos;
               grabbedCurrMouseY = ypos;
               grabbedLastMouseX = xpos;
               grabbedLastMouseY = ypos;
               this.ignoreMouseMovements--;
            } else {
               if (handledBy.allowGame() && this.prevUserCallbackCursorPos != null && windowId == this.mainWindowPtr) {
                  this.prevUserCallbackCursorPos.invoke(windowId, EditorUI.getNewMouseX(xpos), EditorUI.getNewMouseY(ypos));
               }

               if (handledBy == MouseHandledBy.EDITOR_GRABBED) {
                  grabbedCurrMouseX = xpos;
                  grabbedCurrMouseY = ypos;
               } else {
                  this.interframeMousePositions.add(new class_241((float)xpos, (float)ypos));
               }
            }
         }
      }
   }

   public void windowFocusCallback(long windowId, boolean focused) {
      if (this.prevUserCallbackWindowFocus != null && windowId == this.mainWindowPtr) {
         this.prevUserCallbackWindowFocus.invoke(windowId, focused);
      }

      EditorUI.getIO().addFocusEvent(focused);
   }

   public void cursorEnterCallback(long windowId, boolean entered) {
      if (this.prevUserCallbackCursorEnter != null && windowId == this.mainWindowPtr) {
         this.prevUserCallbackCursorEnter.invoke(windowId, entered);
      }

      if (entered) {
         this.mouseWindowPtr = windowId;
      }

      if (!entered && this.mouseWindowPtr == windowId) {
         this.mouseWindowPtr = 0L;
      }
   }

   public void charModsCallback(long windowId, int c, int mods) {
      if (!AsyncFileDialogs.hasDialog()) {
         if (!EditorUI.isActive()) {
            if (this.prevUserCallbackCharMods != null && windowId == this.mainWindowPtr) {
               this.prevUserCallbackCharMods.invoke(windowId, c, mods);
            }
         } else if (ImGuiHelper.getEditingKeybind() == null) {
            ImGuiIO io = EditorUI.getIO();
            if (!io.getWantCaptureKeyboard() && !io.getWantTextInput() && this.prevUserCallbackCharMods != null && windowId == this.mainWindowPtr) {
               this.prevUserCallbackCharMods.invoke(windowId, c, mods);
            }
         }
      }
   }

   public void charCallback(long windowId, int c) {
      if (!AsyncFileDialogs.hasDialog()) {
         if (!EditorUI.isActive()) {
            if (this.prevUserCallbackChar != null && windowId == this.mainWindowPtr) {
               this.prevUserCallbackChar.invoke(windowId, c);
            }
         } else if (ImGuiHelper.getEditingKeybind() == null) {
            ImGuiIO io = EditorUI.getIO();
            if (!io.getWantCaptureKeyboard() && !io.getWantTextInput() && this.prevUserCallbackChar != null && windowId == this.mainWindowPtr) {
               this.prevUserCallbackChar.invoke(windowId, c);
            }

            if (!ImGuiHelper.addInputCharacter((char)c)) {
               io.addInputCharacter(c);
            }
         }
      }
   }

   @Override
   public void init(long windowId) {
      this.mainWindowPtr = windowId;
      ImGuiIO io = EditorUI.getIO();
      if (io.hasConfigFlags(1024)) {
         throw new UnsupportedOperationException();
      }

      io.addBackendFlags(2);
      io.setBackendPlatformName("Axiom GLFW");
      io.setGetClipboardTextFn(new ImStrSupplier() {
         @Override
         public String get() {
            String clipboardString = GLFW.glfwGetClipboardString(windowId);
            return clipboardString != null ? clipboardString : "";
         }
      });
      io.setSetClipboardTextFn(new ImStrConsumer() {
         @Override
         public void accept(String str) {
            GLFW.glfwSetClipboardString(windowId, str);
         }
      });
      GLFWErrorCallback prevErrorCallback = GLFW.glfwSetErrorCallback(null);
      this.mouseCursors[0] = GLFW.glfwCreateStandardCursor(221185);
      this.mouseCursors[1] = GLFW.glfwCreateStandardCursor(221186);
      this.mouseCursors[2] = GLFW.glfwCreateStandardCursor(221193);
      this.mouseCursors[3] = GLFW.glfwCreateStandardCursor(221190);
      this.mouseCursors[4] = GLFW.glfwCreateStandardCursor(221189);
      this.mouseCursors[5] = GLFW.glfwCreateStandardCursor(221185);
      this.mouseCursors[6] = GLFW.glfwCreateStandardCursor(221185);
      this.mouseCursors[7] = GLFW.glfwCreateStandardCursor(221188);
      this.mouseCursors[10] = GLFW.glfwCreateStandardCursor(221185);
      GLFW.glfwSetErrorCallback(prevErrorCallback);
      this.prevUserCallbackWindowFocus = GLFW.glfwSetWindowFocusCallback(windowId, this::windowFocusCallback);
      this.prevUserCallbackCursorEnter = GLFW.glfwSetCursorEnterCallback(windowId, this::cursorEnterCallback);
      this.prevUserCallbackMouseButton = GLFW.glfwSetMouseButtonCallback(windowId, this::mouseButtonCallback);
      this.prevUserCallbackScroll = GLFW.glfwSetScrollCallback(windowId, this::scrollCallback);
      this.prevUserCallbackCursorPos = GLFW.glfwSetCursorPosCallback(windowId, this::cursorPosCallback);
      this.prevUserCallbackKey = GLFW.glfwSetKeyCallback(windowId, this::keyCallback);
      this.prevUserCallbackCharMods = GLFW.glfwSetCharModsCallback(windowId, this::charModsCallback);
      this.prevUserCallbackChar = GLFW.glfwSetCharCallback(windowId, this::charCallback);
      this.updateContentScale(io);
      ImGuiViewport mainViewport = ImGui.getMainViewport();
      mainViewport.setPlatformHandle(this.mainWindowPtr);
      if (IS_WINDOWS) {
         mainViewport.setPlatformHandleRaw(GLFWNativeWin32.glfwGetWin32Window(windowId));
      }
   }

   @Override
   public List<class_241> getCapturedInterframeMousePositions() {
      return this.capturedInterframeMousePositions;
   }

   @Override
   public void newFrame() {
      ImGuiIO io = EditorUI.getIO();
      if (this.interframeMousePositions.isEmpty()) {
         this.capturedInterframeMousePositions.clear();
      } else {
         this.capturedInterframeMousePositions = this.interframeMousePositions;
         this.interframeMousePositions = new ArrayList<>();
      }

      this.updateContentScale(io);
      double currentTime = GLFW.glfwGetTime();
      io.setDeltaTime(this.time > 0.0 ? (float)(currentTime - this.time) : 0.016666668F);
      this.time = currentTime;
      if (AsyncFileDialogs.hasDialog()) {
         if (!this.releasedAllKeysBecauseOfDialog) {
            this.releasedAllKeysBecauseOfDialog = true;

            for (int key = 0; key < this.keyPressedGame.length; key++) {
               if (this.keyPressedGame[key]) {
                  int scancode = GLFW.glfwGetKeyScancode(key);
                  this.prevUserCallbackKey.invoke(this.mainWindowPtr, key, scancode, 0, 0);
               }
            }

            this.releaseAllImGuiKeys(io);
         }
      } else {
         this.releasedAllKeysBecauseOfDialog = false;
         boolean shiftDown = false;
         boolean ctrlDown = false;
         boolean altDown = false;
         boolean superDown = false;
         ImGuiPlatformIO platformIO = ImGui.getPlatformIO();

         for (int n = 0; n < platformIO.getViewportsSize(); n++) {
            ImGuiViewport viewport = platformIO.getViewports(n);
            long windowPtr = viewport.getPlatformHandle();
            if (GLFW.glfwGetWindowAttrib(windowPtr, 131073) != 0) {
               shiftDown |= GLFW.glfwGetKey(windowPtr, 340) != 0 || GLFW.glfwGetKey(windowPtr, 344) != 0;
               ctrlDown |= GLFW.glfwGetKey(windowPtr, 341) != 0 || GLFW.glfwGetKey(windowPtr, 345) != 0;
               altDown |= GLFW.glfwGetKey(windowPtr, 342) != 0 || GLFW.glfwGetKey(windowPtr, 346) != 0;
               superDown |= GLFW.glfwGetKey(windowPtr, 343) != 0 || GLFW.glfwGetKey(windowPtr, 347) != 0;
            }
         }

         io.setKeyShift(shiftDown);
         io.setKeyCtrl(ctrlDown);
         io.setKeyAlt(altDown);
         io.setKeySuper(superDown);
         this.updateMousePosAndButtons();
         this.updateMouseCursor();
      }
   }

   private void updateContentScale(ImGuiIO io) {
      GLFW.glfwGetWindowSize(this.mainWindowPtr, this.winWidth, this.winHeight);
      GLFW.glfwGetFramebufferSize(this.mainWindowPtr, this.fbWidth, this.fbHeight);
      io.setDisplaySize(this.winWidth[0], this.winHeight[0]);
      if (this.winWidth[0] > 0 && this.winHeight[0] > 0) {
         float scaleX = (float)this.fbWidth[0] / this.winWidth[0];
         float scaleY = (float)this.fbHeight[0] / this.winHeight[0];
         io.setDisplayFramebufferScale(scaleX, scaleY);
         GLFW.glfwGetWindowContentScale(this.mainWindowPtr, this.windowScaleX, this.windowScaleY);
         this.contentScale = Math.max(this.windowScaleX[0] / scaleX, this.windowScaleY[0] / scaleY);
      }
   }

   private void releaseAllImGuiKeys(ImGuiIO io) {
      for (int key = 0; key < this.keyOwnerWindows.length; key++) {
         if (this.keyOwnerWindows[key] != 0L) {
            int imguiKey = InputHelper.glfwKeysymToImguiKey(key);
            if (imguiKey != 0) {
               io.addKeyEvent(imguiKey, false);
            }

            this.keyOwnerWindows[key] = 0L;
         }
      }

      io.setKeyCtrl(false);
      io.setKeyShift(false);
      io.setKeyAlt(false);
      io.setKeySuper(false);
   }

   @Override
   public void setReleaseAllKeys(boolean release) {
      if (release) {
         if (!this.releasedAllKeysBecauseOfDisable) {
            this.releasedAllKeysBecauseOfDisable = true;
            ImGuiIO io = EditorUI.getIO();
            this.releaseAllImGuiKeys(io);
            if (ImGui.getMouseCursor() != 0) {
               ImGuiPlatformIO platformIO = ImGui.getPlatformIO();

               for (int n = 0; n < platformIO.getViewportsSize(); n++) {
                  long windowPtr = platformIO.getViewports(n).getPlatformHandle();
                  GLFW.glfwSetCursor(windowPtr, this.mouseCursors[0]);
               }
            }
         }
      } else {
         this.releasedAllKeysBecauseOfDisable = false;
      }
   }

   private void updateMousePosAndButtons() {
      ImGuiIO io = EditorUI.getIO();
      MouseHandledBy mouseHandledBy = this.getMouseHandledBy();
      if (mouseHandledBy.allowImgui() && !AsyncFileDialogs.hasDialog()) {
         for (int i = 0; i < 5; i++) {
            io.setMouseDown(i, this.mouseJustPressed[i] || GLFW.glfwGetMouseButton(this.mainWindowPtr, i) != 0);
            this.mouseJustPressed[i] = false;
         }

         io.getMousePos(this.mousePosBackup);
         io.setMousePos(-Float.MAX_VALUE, -Float.MAX_VALUE);
         io.setMouseHoveredViewport(0);
         ImGuiPlatformIO platformIO = ImGui.getPlatformIO();

         for (int n = 0; n < platformIO.getViewportsSize(); n++) {
            ImGuiViewport viewport = platformIO.getViewports(n);
            long windowPtr = viewport.getPlatformHandle();
            boolean focused = GLFW.glfwGetWindowAttrib(windowPtr, 131073) != 0;
            if (focused) {
               for (int i = 0; i < 5; i++) {
                  if (!io.getMouseDown(i)) {
                     io.setMouseDown(i, GLFW.glfwGetMouseButton(windowPtr, i) != 0);
                  }
               }
            }

            if (this.mouseWindowPtr == windowPtr || focused) {
               GLFW.glfwGetCursorPos(windowPtr, this.mouseX, this.mouseY);
               io.setMousePos((float)this.mouseX[0], (float)this.mouseY[0]);
            }
         }
      } else {
         for (int i = 0; i < 5; i++) {
            io.setMouseDown(i, false);
            this.mouseJustPressed[i] = false;
         }
      }
   }

   private void updateMouseCursor() {
      if (!AsyncFileDialogs.hasDialog()) {
         ImGuiIO io = EditorUI.getIO();
         boolean noCursorChange = io.hasConfigFlags(32);
         boolean cursorDisabled = GLFW.glfwGetInputMode(this.mainWindowPtr, 208897) == 212995;
         if (!noCursorChange && !cursorDisabled) {
            int imguiCursor = ImGui.getMouseCursor();
            ImGuiPlatformIO platformIO = ImGui.getPlatformIO();

            for (int n = 0; n < platformIO.getViewportsSize(); n++) {
               long windowPtr = platformIO.getViewports(n).getPlatformHandle();
               if (imguiCursor != -1 && !io.getMouseDrawCursor()) {
                  GLFW.glfwSetCursor(windowPtr, this.mouseCursors[imguiCursor] != 0L ? this.mouseCursors[imguiCursor] : this.mouseCursors[0]);
                  GLFW.glfwSetInputMode(windowPtr, 208897, 212993);
               } else {
                  GLFW.glfwSetInputMode(windowPtr, 208897, 212994);
               }
            }
         }
      }
   }
}
