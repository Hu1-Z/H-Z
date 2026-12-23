package dev.rilith.swinginglanterns.client.ui.preview;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.IntUnaryOperator;

public final class PreviewSignQuotes {
   public static final List<String> ALL = List.of(
      "Welcome!",
      "Hello!",
      "Hiya!",
      "Howdy!",
      "Oh, hi!",
      "Ahoy!",
      "Hey!",
      "Swing!",
      "Swingy!",
      "Swing it!",
      "Swaying!",
      "Sway!",
      "Wheee!",
      "Woosh!",
      "Wobble!",
      "Boing!",
      "Breezy!",
      "Gusty!",
      "Stay lit!",
      "Lit!",
      "Glowy!",
      "Flicker!",
      "Cozy!",
      "Warm!",
      "Click me!",
      "Look up!",
      "Boop!",
      "Thunk!",
      "Clang!",
      "Ding!",
      "Clink!",
      "Gravity!",
      "Inertia!",
      "Torque!",
      "Whoa!",
      "Ta-da!"
   );
   public static final List<String> ASK_FOR_A_CLICK = List.of("Click me!");
   private static final List<String> WITHOUT_CLICK_ASKS;

   private PreviewSignQuotes() {
   }

   public static List<String> lines(boolean clicksPush) {
      return clicksPush ? ALL : WITHOUT_CLICK_ASKS;
   }

   public static boolean asksForAClick(String line) {
      return line != null && ASK_FOR_A_CLICK.contains(line);
   }

   public static String pick(IntUnaryOperator random, String current) {
      return pick(random, current, true);
   }

   public static String pick(IntUnaryOperator random, String current, boolean clicksPush) {
      Objects.requireNonNull(random, "random");
      List<String> pool = lines(clicksPush);
      int at = current != null ? pool.indexOf(current) : -1;
      int choices = at >= 0 ? pool.size() - 1 : pool.size();
      int index = Math.floorMod(random.applyAsInt(choices), choices);
      if (at >= 0 && index >= at) {
         index++;
      }

      return pool.get(index);
   }

   static {
      List<String> rest = new ArrayList<>(ALL);
      rest.removeAll(ASK_FOR_A_CLICK);
      WITHOUT_CLICK_ASKS = List.copyOf(rest);
   }
}
