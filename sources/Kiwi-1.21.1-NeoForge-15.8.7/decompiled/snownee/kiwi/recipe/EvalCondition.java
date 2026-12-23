package snownee.kiwi.recipe;

import com.google.gson.JsonSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.conditions.ICondition.IContext;
import snownee.kiwi.shadowed.com.ezylang.evalex.Expression;
import snownee.kiwi.util.KEval;

public record EvalCondition(String expression) implements ICondition {
   public static final MapCodec<EvalCondition> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(Codec.STRING.fieldOf("ex").forGetter(EvalCondition::expression)).apply(instance, EvalCondition::new)
   );

   public boolean test(IContext context) {
      try {
         return new Expression(this.expression, KEval.config()).evaluate().getBooleanValue();
      } catch (Throwable e) {
         throw new JsonSyntaxException(e);
      }
   }

   public MapCodec<? extends ICondition> codec() {
      return CODEC;
   }
}
