package com.moulberry.axiom.datagen;

import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider.BlockTagProvider;
import net.minecraft.class_2248;
import net.minecraft.class_2261;
import net.minecraft.class_2283;
import net.minecraft.class_2346;
import net.minecraft.class_2504;
import net.minecraft.class_2506;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_2960;
import net.minecraft.class_4863;
import net.minecraft.class_5688;
import net.minecraft.class_5689;
import net.minecraft.class_6862;
import net.minecraft.class_7923;
import net.minecraft.class_7924;
import net.minecraft.class_8170;
import net.minecraft.class_7225.class_7874;

public class BlockTagGenerator extends BlockTagProvider {
   private static final class_6862<class_2248> EXISTING = class_6862.method_40092(class_7924.field_41254, class_2960.method_60654("axiom:existing"));
   private static final class_6862<class_2248> SOLID = class_6862.method_40092(class_7924.field_41254, class_2960.method_60654("axiom:solid"));
   private static final class_6862<class_2248> NONSOLID = class_6862.method_40092(class_7924.field_41254, class_2960.method_60654("axiom:nonsolid"));
   private static final class_6862<class_2248> CAN_BE_WATERLOGGED = class_6862.method_40092(
      class_7924.field_41254, class_2960.method_60654("axiom:can_be_waterlogged")
   );
   private static final class_6862<class_2248> PLANTS = class_6862.method_40092(class_7924.field_41254, class_2960.method_60654("axiom:plants"));
   private static final class_6862<class_2248> UNDERWATER_PLANTS = class_6862.method_40092(
      class_7924.field_41254, class_2960.method_60654("axiom:underwater_plants")
   );
   private static final class_6862<class_2248> FALLING_BLOCKS = class_6862.method_40092(class_7924.field_41254, class_2960.method_60654("axiom:falling_blocks"));
   private static final class_6862<class_2248> STAINED_GLASS = class_6862.method_40092(class_7924.field_41254, class_2960.method_60654("axiom:stained_glass"));

   public BlockTagGenerator(FabricDataOutput output, CompletableFuture<class_7874> registriesFuture) {
      super(output, registriesFuture);
   }

   protected void method_10514(class_7874 arg) {
      AxiomTagCreator<class_2248> tagCreator = tag -> {
         final FabricTagProvider<class_2248>.FabricTagBuilder builder = this.getOrCreateTagBuilder(tag);
         return new AxiomTagAppender<class_2248>() {
            @Override
            public void addTag(class_6862<class_2248> tag) {
               builder.addTag(tag);
            }

            public void add(class_2248 tag) {
               builder.add(tag);
            }
         };
      };
      MaterialBlockTagGenerator.addTags(arg, tagCreator);
      ColourBlockTagGenerator.addTags(arg, tagCreator);
      AxiomTagAppender<class_2248> existing = tagCreator.create(EXISTING);
      AxiomTagAppender<class_2248> solid = tagCreator.create(SOLID);
      AxiomTagAppender<class_2248> nonsolid = tagCreator.create(NONSOLID);
      AxiomTagAppender<class_2248> canBeWaterlogged = tagCreator.create(CAN_BE_WATERLOGGED);
      AxiomTagAppender<class_2248> plants = tagCreator.create(PLANTS);
      AxiomTagAppender<class_2248> underwaterPlants = tagCreator.create(UNDERWATER_PLANTS);
      AxiomTagAppender<class_2248> fallingBlocks = tagCreator.create(FALLING_BLOCKS);
      AxiomTagAppender<class_2248> stainedGlass = tagCreator.create(STAINED_GLASS);

      for (class_2248 block : class_7923.field_41175) {
         class_2680 defaultState = block.method_9564();
         if (!defaultState.method_26215()) {
            existing.add(block);
            if (defaultState.method_51367() && !block.method_9538(defaultState)) {
               solid.add(block);
            } else {
               nonsolid.add(block);
            }

            if (defaultState.method_28498(class_2741.field_12508)) {
               canBeWaterlogged.add(block);
            }

            if (block instanceof class_2261 || block instanceof class_4863 || block instanceof class_2283) {
               plants.add(block);
               if (!defaultState.method_28498(class_2741.field_12508) && !defaultState.method_26227().method_15769()) {
                  underwaterPlants.add(block);
               }
            }

            if (block instanceof class_2506 || block instanceof class_2504) {
               stainedGlass.add(block);
            }

            if (!(block instanceof class_2346) && !(block instanceof class_8170)) {
               if (block instanceof class_5688 && !(block instanceof class_5689)) {
                  throw new RuntimeException(block + " is fallable but isn't included... care to explain?");
               }
            } else {
               fallingBlocks.add(block);
            }
         }
      }
   }
}
