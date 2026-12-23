package frontline.combat.fcp.init;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.FoodProperties.Builder;

public class ModFoods {
   public static final FoodProperties DELICIOUS_SNACK = new Builder().alwaysEdible().nutrition(5).saturationModifier(0.6F).build();
   public static final FoodProperties REDBULL = new Builder()
      .alwaysEdible()
      .nutrition(5)
      .saturationModifier(0.6F)
      .effect(() -> new MobEffectInstance(MobEffects.LEVITATION, 60, 0), 1.0F)
      .build();
}
