package com.mrh0.createaddition.datagen.TagProvider;

import com.mrh0.createaddition.index.CAFluids;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.FluidTagsProvider;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider.IntrinsicTagAppender;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

public class CAFluidTagProvider extends FluidTagsProvider {
   public CAFluidTagProvider(PackOutput output, CompletableFuture<Provider> provider, @Nullable ExistingFileHelper existingFileHelper) {
      super(output, provider, "createaddition", existingFileHelper);
   }

   protected void addTags(Provider provider) {
      this.tag(CATagRegister.Fluids.BIOFUEL).add(new Fluid[]{(Fluid)CAFluids.BIOETHANOL.get(), CAFluids.BIOETHANOL.getSource()});
      this.tag(CATagRegister.Fluids.PLANTOIL).add(new Fluid[]{(Fluid)CAFluids.SEED_OIL.get(), CAFluids.SEED_OIL.getSource()});
      IntrinsicTagAppender<Fluid> ignites = this.tag(CATagRegister.Fluids.IGNITES);
      List.of(
            CATagRegister.Fluids.BIOFUEL,
            CATagRegister.Fluids.CREOSOTE,
            CATagRegister.Fluids.CRUDE_OIL,
            CATagRegister.Fluids.PLANTOIL,
            CATagRegister.Fluids.ETHANOL,
            CATagRegister.Fluids.GASOLINE,
            CATagRegister.Fluids.DIESEL,
            CATagRegister.Fluids.BIODIESEL
         )
         .forEach(ignites::addOptionalTag);
      this.tag(CATagRegister.Fluids.CREOSOTE);
      this.tag(CATagRegister.Fluids.CRUDE_OIL);
   }
}
