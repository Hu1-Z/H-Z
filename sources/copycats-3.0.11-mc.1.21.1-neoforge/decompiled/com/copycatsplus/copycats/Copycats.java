package com.copycatsplus.copycats;

import com.copycatsplus.copycats.config.CCConfigs;
import com.copycatsplus.copycats.datagen.recipes.CCStandardRecipes;
import com.copycatsplus.copycats.foundation.tooltip.CopycatDescription;
import com.copycatsplus.copycats.network.CCPackets;
import com.copycatsplus.copycats.utility.TooltipUtils;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.item.KineticStats;
import com.simibubi.create.foundation.item.TooltipModifier;
import com.simibubi.create.foundation.item.ItemDescription.Modifier;
import java.util.concurrent.CompletableFuture;
import net.createmod.catnip.lang.FontHelper.Palette;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.DataGenerator.PackGenerator;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Copycats {
   public static final String MODID = "copycats";
   public static final String NAME = "Copycats";
   public static final int DATA_FIXER_VERSION = 1;
   public static final Logger LOGGER = LoggerFactory.getLogger("Copycats+");
   private static final CreateRegistrate REGISTRATE = ((CreateRegistrate)CreateRegistrate.create("copycats").defaultCreativeTab((ResourceKey)null))
      .setTooltipModifierFactory(
         item -> TooltipUtils.sequential(
            CopycatDescription.create(item), new Modifier(item, Palette.STANDARD_CREATE), TooltipModifier.mapNull(KineticStats.create(item))
         )
      );

   public static void init() {
      CCBlocks.register();
      CCBlockEntityTypes.register();
      CCCatVariants.register();
      CCItems.register();
      CCConfigs.register();
      CCPackets.register();
   }

   public static void gatherData(PackGenerator gen, CompletableFuture<Provider> lookupProvider) {
      gen.addProvider(output -> new CCStandardRecipes(output, lookupProvider));
   }

   public static CreateRegistrate getRegistrate() {
      return REGISTRATE;
   }

   public static ResourceLocation asResource(String path) {
      return ResourceLocation.fromNamespaceAndPath("copycats", path);
   }
}
