package dev.rilith.swinginglanterns.client.ui.core;

public final class UiKeys {
   public static final int SPACE = 32;
   public static final int APOSTROPHE = 39;
   public static final int COMMA = 44;
   public static final int MINUS = 45;
   public static final int PERIOD = 46;
   public static final int SLASH = 47;
   public static final int KEY_0 = 48;
   public static final int KEY_9 = 57;
   public static final int A = 65;
   public static final int C = 67;
   public static final int F = 70;
   public static final int G = 71;
   public static final int P = 80;
   public static final int S = 83;
   public static final int V = 86;
   public static final int X = 88;
   public static final int Y = 89;
   public static final int Z = 90;
   public static final int ESCAPE = 256;
   public static final int ENTER = 257;
   public static final int TAB = 258;
   public static final int BACKSPACE = 259;
   public static final int INSERT = 260;
   public static final int DELETE = 261;
   public static final int RIGHT = 262;
   public static final int LEFT = 263;
   public static final int DOWN = 264;
   public static final int UP = 265;
   public static final int PAGE_UP = 266;
   public static final int PAGE_DOWN = 267;
   public static final int HOME = 268;
   public static final int END = 269;
   public static final int F1 = 290;
   public static final int F9 = 298;
   public static final int KP_DECIMAL = 330;
   public static final int KP_ENTER = 335;
   public static final int LEFT_SHIFT = 340;
   public static final int LEFT_CONTROL = 341;
   public static final int LEFT_ALT = 342;
   public static final int LEFT_SUPER = 343;
   public static final int RIGHT_SHIFT = 344;
   public static final int RIGHT_CONTROL = 345;
   public static final int RIGHT_ALT = 346;
   public static final int RIGHT_SUPER = 347;
   public static final int MOD_SHIFT = 1;
   public static final int MOD_CONTROL = 2;
   public static final int MOD_ALT = 4;
   public static final int MOD_SUPER = 8;
   public static final int MOD_CAPS_LOCK = 16;
   public static final int MOD_NUM_LOCK = 32;
   public static final int MOUSE_LEFT = 0;
   public static final int MOUSE_RIGHT = 1;
   public static final int MOUSE_MIDDLE = 2;

   private UiKeys() {
   }

   public static boolean ctrl(int mods) {
      return (mods & 10) != 0;
   }

   public static boolean shift(int mods) {
      return (mods & 1) != 0;
   }

   public static boolean alt(int mods) {
      return (mods & 4) != 0;
   }

   public static boolean ctrlKey(int key, int mods, int letter) {
      return key == letter && ctrl(mods);
   }

   public static int letter(char c) {
      char upper = Character.toUpperCase(c);
      if (upper >= 'A' && upper <= 'Z') {
         return upper;
      } else {
         throw new IllegalArgumentException("not a letter: " + c);
      }
   }

   public static boolean enter(int key) {
      return key == 257 || key == 335;
   }

   public static boolean activate(int key) {
      return enter(key) || key == 32;
   }

   public static boolean isModifier(int key) {
      return key >= 340 && key <= 347;
   }
}
