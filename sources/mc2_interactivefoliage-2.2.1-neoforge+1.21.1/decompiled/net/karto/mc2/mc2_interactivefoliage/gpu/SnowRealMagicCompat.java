package net.karto.mc2.mc2_interactivefoliage.gpu;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.karto.mc2.mc2_interactivefoliage.ModTemplate;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class SnowRealMagicCompat {
   private static final String MOD_ID = "snowrealmagic";
   private static final String[] SNOW_BLOCKS = new String[]{"snownee.snow.block.EntitySnowLayerBlock", "snownee.snow.block.SRMSnowLayerBlock"};
   private static final String SNOW_BLOCK_ENTITY = "snownee.snow.block.entity.SnowBlockEntity";
   private static final String CORE_MODULE = "snownee.snow.CoreModule";
   private static final float OFFSET_Y = 0.101F;
   private static final boolean LOADED = ModTemplate.xplat().isModLoaded("snowrealmagic");
   private static final MethodHandle CONTAINED = LOADED ? findContained() : null;
   private static final TagKey<?> RAISED = LOADED ? findRaisedTag() : null;
   private static final Set<Block> SNOW_BLOCK_SET = Collections.newSetFromMap(new IdentityHashMap<>());
   private static boolean snowBlocksSought;
   private static boolean warned;
   private static final String SNOW_VARIANT_MODEL = "snownee.snow.client.model.SnowVariantModel";
   private static final String SNOW_CLIENT_CONFIG = "snownee.snow.client.SnowClientConfig";
   private static final String[] WRAPPED_FIELDS = new String[]{"wrapped", "parent", "originalModel"};
   private static Field snowyVariantModel;
   private static Field snowVariantsOn;
   private static boolean variantsUnknown;
   private static final Map<BakedModel, Object> VARIANTS = new WeakHashMap<>();
   private static final Object NO_VARIANT = new Object();

   private SnowRealMagicCompat() {
   }

   private static MethodHandle findContained() {
      try {
         Class<?> entity = Class.forName("snownee.snow.block.entity.SnowBlockEntity", false, SnowRealMagicCompat.class.getClassLoader());
         return MethodHandles.publicLookup()
            .findVirtual(entity, "getContainedState", MethodType.methodType(BlockState.class))
            .asType(MethodType.methodType(BlockState.class, Object.class));
      } catch (ReflectiveOperationException | LinkageError e) {
         ModTemplate.LOGGER.warn("Snow! Real Magic is installed, but not a version the GPU renderer knows: plants in its snow are left to the chunk mesh", e);
         return null;
      }
   }

   private static TagKey<?> findRaisedTag() {
      try {
         return (TagKey<?>)Class.forName("snownee.snow.CoreModule", false, SnowRealMagicCompat.class.getClassLoader()).getField("OFFSET_Y").get(null);
      } catch (ReflectiveOperationException | LinkageError | ClassCastException e) {
         return null;
      }
   }

   static boolean isAvailable() {
      return CONTAINED != null;
   }

   static boolean isSnowBlock(BlockState state) {
      if (CONTAINED == null) {
         return false;
      }

      if (!snowBlocksSought) {
         snowBlocksSought = true;

         for (String name : SNOW_BLOCKS) {
            Class<?> type;
            try {
               type = Class.forName(name, false, SnowRealMagicCompat.class.getClassLoader());
            } catch (ClassNotFoundException | LinkageError e) {
               continue;
            }

            for (Block block : BuiltInRegistries.BLOCK) {
               if (type.isInstance(block)) {
                  SNOW_BLOCK_SET.add(block);
               }
            }
         }
      }

      return SNOW_BLOCK_SET.contains(state.getBlock());
   }

   static BlockState plantIn(BlockGetter level, BlockPos pos, BlockState state) {
      if (isSnowBlock(state) && (!state.hasProperty(SnowLayerBlock.LAYERS) || (Integer)state.getValue(SnowLayerBlock.LAYERS) < 8)) {
         BlockEntity entity = level.getBlockEntity(pos);
         if (entity == null) {
            return null;
         }

         try {
            BlockState plant = (BlockState)CONTAINED.invokeExact((Object)entity);
            return plant != null && !plant.isAir() ? plant : null;
         } catch (Throwable e) {
            if (!warned) {
               warned = true;
               ModTemplate.LOGGER.warn("Could not read the plant inside Snow! Real Magic's snow", e);
            }

            return null;
         }
      } else {
         return null;
      }
   }

   static BlockState plantAt(BlockGetter level, BlockPos pos) {
      BlockState state = level.getBlockState(pos);
      BlockState plant = plantIn(level, pos, state);
      return plant != null ? plant : state;
   }

   static BakedModel snowyVariant(BakedModel model, BlockState state, BlockGetter level, BlockPos pos, boolean inSnow) {
      if (!inSnow && !standsOnSnow(level, pos, state)) {
         return model;
      }

      BakedModel variant = snowyVariantOf(model);
      return variant != null ? variant : model;
   }

   public static BakedModel snowyVariantOf(BakedModel model) {
      if (CONTAINED != null && !variantsUnknown) {
         try {
            if (snowVariantsOn == null) {
               ClassLoader loader = SnowRealMagicCompat.class.getClassLoader();
               snowyVariantModel = Class.forName("snownee.snow.client.model.SnowVariantModel", false, loader).getDeclaredField("variantModel");
               snowyVariantModel.setAccessible(true);
               snowVariantsOn = Class.forName("snownee.snow.client.SnowClientConfig", false, loader).getField("snowVariants");
            }

            if (!snowVariantsOn.getBoolean(null)) {
               return null;
            }

            Object known = VARIANTS.get(model);
            if (known != null) {
               return known == NO_VARIANT ? null : (BakedModel)known;
            }

            BakedModel found = null;
            Object current = model;

            for (int depth = 0; depth < 8 && current != null; depth++) {
               if (current.getClass().getName().equals("snownee.snow.client.model.SnowVariantModel")) {
                  found = (BakedModel)snowyVariantModel.get(current);
                  break;
               }

               current = wrappedBy(current);
            }

            VARIANTS.put(model, found != null ? found : NO_VARIANT);
            return found;
         } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            variantsUnknown = true;
            ModTemplate.LOGGER.warn("Could not find Snow! Real Magic's snowy plant models: plants in its snow are drawn without snow", e);
            return null;
         }
      } else {
         return null;
      }
   }

   private static Object wrappedBy(Object wrapper) throws IllegalAccessException {
      for (Class<?> type = wrapper.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
         for (String name : WRAPPED_FIELDS) {
            Field field;
            try {
               field = type.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
               continue;
            }

            if (BakedModel.class.isAssignableFrom(field.getType())) {
               field.setAccessible(true);
               Object inner = field.get(wrapper);
               return inner != wrapper ? inner : null;
            }
         }
      }

      return null;
   }

   public static boolean drawnSnowy(BlockGetter level, BlockPos pos, BlockState plant) {
      return CONTAINED != null && (isSnowBlock(level.getBlockState(pos)) && !isSnowBlock(plant) || standsOnSnow(level, pos, plant));
   }

   public static boolean standsOnSnow(BlockGetter level, BlockPos pos, BlockState state) {
      return CONTAINED != null && state.hasProperty(DoublePlantBlock.HALF) && isSnowBlock(level.getBlockState(pos.below()));
   }

   static float liftOf(BlockState plant) {
      return RAISED != null && plant.is(RAISED) ? 0.101F : 0.0F;
   }
}
