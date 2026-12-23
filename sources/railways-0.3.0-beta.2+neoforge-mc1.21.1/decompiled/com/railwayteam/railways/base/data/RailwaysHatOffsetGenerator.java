package com.railwayteam.railways.base.data;

import com.railwayteam.railways.registry.CREntities;
import com.simibubi.create.api.data.TrainHatInfoProvider;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;

public class RailwaysHatOffsetGenerator extends TrainHatInfoProvider {
   public RailwaysHatOffsetGenerator(PackOutput output, CompletableFuture<Provider> lookupProvider) {
      super(output, lookupProvider);
   }

   protected void createOffsets() {
      this.makeInfoFor((EntityType)CREntities.CONDUCTOR.get(), new Vec3(0.0, -1.0, 0.0));
   }

   public String getName() {
      return "Steam 'n' Rails Train Hat Information";
   }
}
