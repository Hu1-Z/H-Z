package biomesoplenty.api.block;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.WoodType;

public class BOPWoodTypes {
   public static final WoodType FIR = WoodType.register(new WoodType("biomesoplenty:fir", BOPBlockSetTypes.FIR));
   public static final WoodType PINE = WoodType.register(new WoodType("biomesoplenty:pine", BOPBlockSetTypes.PINE));
   public static final WoodType MAPLE = WoodType.register(
      new WoodType(
         "biomesoplenty:maple",
         BOPBlockSetTypes.MAPLE,
         SoundType.CHERRY_WOOD,
         SoundType.CHERRY_WOOD_HANGING_SIGN,
         SoundEvents.CHERRY_WOOD_FENCE_GATE_CLOSE,
         SoundEvents.CHERRY_WOOD_FENCE_GATE_OPEN
      )
   );
   public static final WoodType REDWOOD = WoodType.register(new WoodType("biomesoplenty:redwood", BOPBlockSetTypes.REDWOOD));
   public static final WoodType MAHOGANY = WoodType.register(new WoodType("biomesoplenty:mahogany", BOPBlockSetTypes.MAHOGANY));
   public static final WoodType JACARANDA = WoodType.register(
      new WoodType(
         "biomesoplenty:jacaranda",
         BOPBlockSetTypes.JACARANDA,
         SoundType.CHERRY_WOOD,
         SoundType.CHERRY_WOOD_HANGING_SIGN,
         SoundEvents.CHERRY_WOOD_FENCE_GATE_CLOSE,
         SoundEvents.CHERRY_WOOD_FENCE_GATE_OPEN
      )
   );
   public static final WoodType PALM = WoodType.register(new WoodType("biomesoplenty:palm", BOPBlockSetTypes.PALM));
   public static final WoodType WILLOW = WoodType.register(new WoodType("biomesoplenty:willow", BOPBlockSetTypes.WILLOW));
   public static final WoodType DEAD = WoodType.register(new WoodType("biomesoplenty:dead", BOPBlockSetTypes.DEAD));
   public static final WoodType MAGIC = WoodType.register(
      new WoodType(
         "biomesoplenty:magic",
         BOPBlockSetTypes.MAGIC,
         SoundType.CHERRY_WOOD,
         SoundType.CHERRY_WOOD_HANGING_SIGN,
         SoundEvents.CHERRY_WOOD_FENCE_GATE_CLOSE,
         SoundEvents.CHERRY_WOOD_FENCE_GATE_OPEN
      )
   );
   public static final WoodType UMBRAN = WoodType.register(
      new WoodType(
         "biomesoplenty:umbran",
         BOPBlockSetTypes.UMBRAN,
         SoundType.NETHER_WOOD,
         SoundType.NETHER_WOOD_HANGING_SIGN,
         SoundEvents.NETHER_WOOD_FENCE_GATE_CLOSE,
         SoundEvents.NETHER_WOOD_FENCE_GATE_OPEN
      )
   );
   public static final WoodType HELLBARK = WoodType.register(
      new WoodType(
         "biomesoplenty:hellbark",
         BOPBlockSetTypes.HELLBARK,
         SoundType.NETHER_WOOD,
         SoundType.NETHER_WOOD_HANGING_SIGN,
         SoundEvents.NETHER_WOOD_FENCE_GATE_CLOSE,
         SoundEvents.NETHER_WOOD_FENCE_GATE_OPEN
      )
   );
   public static final WoodType EMPYREAL = WoodType.register(
      new WoodType(
         "biomesoplenty:empyreal",
         BOPBlockSetTypes.EMPYREAL,
         SoundType.NETHER_WOOD,
         SoundType.NETHER_WOOD_HANGING_SIGN,
         SoundEvents.NETHER_WOOD_FENCE_GATE_CLOSE,
         SoundEvents.NETHER_WOOD_FENCE_GATE_OPEN
      )
   );
}
