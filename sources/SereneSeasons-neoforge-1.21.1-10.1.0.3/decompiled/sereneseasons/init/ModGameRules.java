package sereneseasons.init;

import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameRules.BooleanValue;
import net.minecraft.world.level.GameRules.Category;
import sereneseasons.api.SSGameRules;

public class ModGameRules {
   public static void init() {
      SSGameRules.RULE_DOSEASONCYCLE = GameRules.register("doSeasonCycle", Category.UPDATES, BooleanValue.create(true));
   }
}
