package com.atsuishio.superbwarfare.client.renderer.molang;

import java.util.function.DoubleSupplier;
import software.bernie.geckolib.loading.math.MathParser;
import software.bernie.geckolib.loading.math.value.Variable;

public class MolangVariable {
   public static final String SBW_SYSTEM_TIME = "sbw.system_time";

   public static void register() {
      register("sbw.system_time", () -> 0.0);
   }

   private static void register(String name, DoubleSupplier supplier) {
      MathParser.registerVariable(new Variable(name, supplier));
   }
}
