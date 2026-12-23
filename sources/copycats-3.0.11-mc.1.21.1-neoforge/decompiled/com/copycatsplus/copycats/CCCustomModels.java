package com.copycatsplus.copycats;

import com.copycatsplus.copycats.foundation.copycat.model.CopycatModelCore;
import com.copycatsplus.copycats.neoforge.CCCustomModelsImpl;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.nullness.NonNullConsumer;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

public class CCCustomModels {
   @NotNull
   public static <Model extends CopycatModelCore> NonNullConsumer<? super Block> createBlockModel(Supplier<Model> model) {
      return CreateRegistrate.blockModel(() -> original -> CopycatModelCore.createModel(original, model.get()));
   }

   @NotNull
   public static <Model extends CopycatModelCore> NonNullConsumer<? super Block> createBlockModel(
      Function<BakedModel, BakedModel> baseModel, Supplier<Model> model
   ) {
      return CreateRegistrate.blockModel(() -> original -> CopycatModelCore.createModel(baseModel.apply(original), model.get()));
   }

   @NotNull
   public static <Model extends CopycatModelCore> NonNullConsumer<? super BlockItem> createItemModel(Supplier<Model> model) {
      return CreateRegistrate.itemModel(() -> original -> CopycatModelCore.createModel(original, model.get()));
   }

   @NotNull
   public static <Model extends CopycatModelCore> NonNullConsumer<? super BlockItem> createItemModel(
      Function<BakedModel, BakedModel> baseModel, Supplier<Model> model
   ) {
      return CreateRegistrate.itemModel(() -> original -> CopycatModelCore.createModel(baseModel.apply(original), model.get()));
   }

   @ExpectPlatform
   @Transformed
   public static BakedModel getFluidPipeModel(BakedModel original, CopycatModelCore copycat, boolean disableAO) {
      return CCCustomModelsImpl.getFluidPipeModel(original, copycat, disableAO);
   }
}
