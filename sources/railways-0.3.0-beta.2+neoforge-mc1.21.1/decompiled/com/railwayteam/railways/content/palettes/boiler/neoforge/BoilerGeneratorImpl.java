package com.railwayteam.railways.content.palettes.boiler.neoforge;

import com.railwayteam.railways.content.palettes.PalettesColor;
import com.railwayteam.railways.content.palettes.boiler.BoilerBlock;
import com.railwayteam.railways.content.palettes.boiler.BoilerGenerator;
import com.railwayteam.railways.registry.CRPalettes;
import com.railwayteam.railways.util.TextUtils;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.loaders.ObjModelBuilder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BoilerGeneratorImpl extends BoilerGenerator {
   protected BoilerGeneratorImpl(@NotNull PalettesColor color, @Nullable CRPalettes.Wrapping wrapping) {
      super(color, wrapping);
   }

   public <T extends Block> ModelFile getModel(DataGenContext<Block, T> ctx, RegistrateBlockstateProvider prov, BlockState state) {
      BoilerBlock.Style style = (BoilerBlock.Style)state.getValue(BoilerBlock.STYLE);
      Axis axis = (Axis)state.getValue(BoilerBlock.HORIZONTAL_AXIS);
      boolean raised = (Boolean)state.getValue(BoilerBlock.RAISED);
      String colorName = this.color.getSerializedName();
      return ((BlockModelBuilder)((BlockModelBuilder)((BlockModelBuilder)((ObjModelBuilder)((BlockModelBuilder)prov.models()
                        .withExistingParent(
                           "block/palettes/"
                              + TextUtils.prefixToFolder(ctx.getName(), colorName)
                              + "_"
                              + style.getSerializedName()
                              + "_"
                              + axis.getName()
                              + (raised ? "_raised" : ""),
                           prov.modLoc("block/palettes/boiler/boiler")
                        ))
                     .customLoader(ObjModelBuilder::begin))
                  .flipV(true)
                  .modelLocation(prov.modLoc("models/block/palettes/boiler/boiler_" + axis.getName() + (raised ? "_raised" : "") + ".obj"))
                  .end())
               .texture("front", prov.modLoc("block/palettes/" + colorName + "/" + style.getTexture())))
            .texture(
               "sides",
               prov.modLoc("block/palettes/" + colorName + "/" + (this.wrapping != null ? this.wrapping.prefix("wrapped_boiler_side") : "boiler_side"))
            ))
         .texture("particle", prov.modLoc("block/palettes/" + colorName + "/riveted_pillar_top"));
   }

   public static BoilerGenerator create(@NotNull PalettesColor color, @Nullable CRPalettes.Wrapping wrapping) {
      return new BoilerGeneratorImpl(color, wrapping);
   }
}
