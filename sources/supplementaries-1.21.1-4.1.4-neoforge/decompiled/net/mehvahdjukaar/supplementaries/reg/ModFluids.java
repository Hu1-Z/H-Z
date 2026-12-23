package net.mehvahdjukaar.supplementaries.reg;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.function.Supplier;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluid;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluidRegistry;
import net.mehvahdjukaar.moonlight.api.misc.HolderRef;
import net.mehvahdjukaar.moonlight.api.misc.RegSupplier;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.fluids.FiniteFluid;
import net.mehvahdjukaar.supplementaries.common.fluids.FlammableLiquidBlock;
import net.mehvahdjukaar.supplementaries.common.fluids.LumiseneFluid;
import net.mehvahdjukaar.supplementaries.common.items.LumiseneBottleItem;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.reg.platform.ModFluidsImpl;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties.Builder;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.PushReaction;

public class ModFluids {
   public static final int LUMISENE_MAX_LAYERS = 16;
   public static final int LUMISENE_FAKE_LIGHT_EMISSION = 11;
   public static final Supplier<FiniteFluid> LUMISENE_FLUID = registerFluid("lumisene", LumiseneFluid::new);
   public static final RegSupplier<FlammableLiquidBlock> LUMISENE_BLOCK = RegHelper.registerBlock(
      Supplementaries.res("lumisene"),
      () -> new FlammableLiquidBlock(
         LUMISENE_FLUID,
         Properties.of()
            .replaceable()
            .instabreak()
            .noTerrainParticles()
            .mapColor(DyeColor.ORANGE)
            .pushReaction(PushReaction.DESTROY)
            .liquid()
            .noCollission()
            .noLootTable()
            .hasPostProcess((state, level, pos) -> true)
            .sound(SoundType.EMPTY)
            .strength(0.0F, 100.0F),
         0
      )
   );
   public static final Supplier<BucketItem> LUMISENE_BUCKET = RegHelper.registerItem(Supplementaries.res("lumisene_bucket"), ModFluids::createLumiseneBucket);
   public static final Supplier<Item> LUMISENE_BOTTLE = RegHelper.registerItem(
      Supplementaries.res("lumisene_bottle"),
      () -> new LumiseneBottleItem(
         new net.minecraft.world.item.Item.Properties()
            .stacksTo(1)
            .craftRemainder(Items.GLASS_BOTTLE)
            .food(
               new Builder()
                  .nutrition(0)
                  .saturationModifier(0.0F)
                  .alwaysEdible()
                  .effect(new MobEffectInstance(MobEffects.GLOWING, CommonConfigs.Functional.GLOWING_DURATION.get(), 0), 1.0F)
                  .effect(new MobEffectInstance(ModRegistry.FLAMMABLE, CommonConfigs.Functional.FLAMMABLE_DURATION.get(), 0), 1.0F)
                  .build()
            )
      )
   );
   public static final HolderRef<SoftFluid> LUMISENE_SOFT_FLUID = HolderRef.of(Supplementaries.res("lumisene"), SoftFluidRegistry.KEY);

   public static void init() {
   }

   public static <T extends Fluid> Supplier<T> registerFluid(String name, Supplier<T> fluidSupplier) {
      return RegHelper.registerFluid(Supplementaries.res(name), fluidSupplier);
   }

   public static int getLumiseneFaceLight(BlockAndTintGetter level, BlockPos pos, Operation<Integer> original) {
      if (level.getFluidState(pos).is(LUMISENE_FLUID.get())) {
         int i = level.getBrightness(LightLayer.SKY, pos);
         int j = level.getBrightness(LightLayer.BLOCK, pos);
         int minLight = 11;
         if (j < minLight) {
            j = minLight;
         }

         return i << 20 | j << 4;
      } else {
         return (Integer)original.call(new Object[]{level, pos});
      }
   }

   private static BucketItem createLumiseneBucket() {
      return ModFluidsImpl.createLumiseneBucket();
   }
}
