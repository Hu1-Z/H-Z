package software.bernie.geckolib.loading.math.function.generic;

import software.bernie.geckolib.loading.math.MathValue;
import software.bernie.geckolib.loading.math.function.MathFunction;

public final class ACosFunction extends MathFunction {
   private final MathValue value;

   public ACosFunction(MathValue... values) {
      super(values);
      this.value = values[0];
   }

   @Override
   public String getName() {
      return "math.acos";
   }

   @Override
   public double compute() {
      double value = this.value.get();
      if (value >= 1.0) {
         return 0.0;
      } else {
         return value <= -1.0 ? Math.PI : Math.acos(value);
      }
   }

   @Override
   public int getMinArgs() {
      return 1;
   }

   @Override
   public MathValue[] getArgs() {
      return new MathValue[]{this.value};
   }
}
