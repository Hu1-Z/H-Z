package com.railwayteam.railways.registry;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.content.palettes.PalettesColor;
import com.railwayteam.railways.content.palettes.painting.PaintFluid;
import com.simibubi.create.content.fluids.VirtualFluid;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.FluidEntry;
import java.util.function.Consumer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.FluidType.Properties;
import org.jetbrains.annotations.Nullable;

public class CRFluids {
   private static final CreateRegistrate REGISTRATE = Railways.registrate();
   private static final ResourceLocation STILL_TEXTURE = Railways.asResource("fluid/paint_still");
   private static final ResourceLocation FLOWING_TEXTURE = Railways.asResource("fluid/paint_flow");
   public static final FluidEntry<VirtualFluid> PAINT = REGISTRATE.virtualFluid(
         "paint", STILL_TEXTURE, FLOWING_TEXTURE, CRFluids.PaintFluidType::new, VirtualFluid::createSource, VirtualFluid::createFlowing
      )
      .lang("Paint")
      .register();

   public static Fluid paintSource() {
      return ((VirtualFluid)PAINT.get()).getSource();
   }

   public static void register() {
   }

   private static class PaintFluidType extends FluidType {
      private final ResourceLocation stillTexture;
      private final ResourceLocation flowingTexture;

      public PaintFluidType(Properties properties, ResourceLocation stillTexture, ResourceLocation flowingTexture) {
         super(properties);
         this.stillTexture = stillTexture;
         this.flowingTexture = flowingTexture;
      }

      public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
         consumer.accept(new IClientFluidTypeExtensions() {
            private ResourceLocation $getStillTexture(@Nullable PalettesColor color) {
               if (color == null) {
                  color = PalettesColor.NETHERITE;
               }

               return PaintFluidType.this.stillTexture.withSuffix("/" + color.getSerializedName());
            }

            private ResourceLocation $getFlowingTexture(@Nullable PalettesColor color) {
               if (color == null) {
                  color = PalettesColor.NETHERITE;
               }

               return PaintFluidType.this.flowingTexture.withSuffix("/" + color.getSerializedName());
            }

            public ResourceLocation getStillTexture() {
               return this.$getStillTexture(null);
            }

            public ResourceLocation getStillTexture(FluidStack stack) {
               CompoundTag tag = null;
               CustomData data = (CustomData)stack.get(DataComponents.CUSTOM_DATA);
               if (data != null) {
                  tag = data.copyTag();
               }

               return this.$getStillTexture(PaintFluid.getColor(tag).orElse(null));
            }

            public ResourceLocation getFlowingTexture() {
               return this.$getFlowingTexture(null);
            }

            public ResourceLocation getFlowingTexture(FluidStack stack) {
               CompoundTag tag = null;
               CustomData data = (CustomData)stack.get(DataComponents.CUSTOM_DATA);
               if (data != null) {
                  tag = data.copyTag();
               }

               return this.$getFlowingTexture(PaintFluid.getColor(tag).orElse(null));
            }
         });
      }

      public String getDescriptionId(FluidStack stack) {
         CompoundTag tag = null;
         CustomData data = (CustomData)stack.get(DataComponents.CUSTOM_DATA);
         if (data != null) {
            tag = data.copyTag();
         }

         return PaintFluid.getColor(tag).map(PalettesColor::getPaintNameId).orElse("fluid.railways.paint");
      }
   }
}
