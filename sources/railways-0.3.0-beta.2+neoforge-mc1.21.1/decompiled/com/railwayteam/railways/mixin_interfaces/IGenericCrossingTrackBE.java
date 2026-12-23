package com.railwayteam.railways.mixin_interfaces;

import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.content.trains.track.TrackMaterial;
import com.simibubi.create.content.trains.track.TrackShape;
import java.util.List;
import net.createmod.catnip.data.Pair;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface IGenericCrossingTrackBE {
   @Nullable
   Pair<TrackMaterial, TrackShape> railways$getFirstCrossingPiece();

   @Nullable
   Pair<TrackMaterial, TrackShape> railways$getSecondCrossingPiece();

   @OnlyIn(Dist.CLIENT)
   @NotNull
   static BakedModel getModel(@NotNull Pair<TrackMaterial, TrackShape> data) {
      return getModel((TrackMaterial)data.getFirst(), (TrackShape)data.getSecond());
   }

   @OnlyIn(Dist.CLIENT)
   @NotNull
   static BakedModel getModel(@NotNull TrackMaterial material, @NotNull TrackShape shape) {
      TrackBlock track = material.getBlock();
      return Minecraft.getInstance()
         .getModelManager()
         .getBlockModelShaper()
         .getBlockModel((BlockState)track.defaultBlockState().setValue(TrackBlock.SHAPE, shape));
   }

   @OnlyIn(Dist.CLIENT)
   @NotNull
   static List<BakedQuad> getQuads(@NotNull Pair<TrackMaterial, TrackShape> data, @Nullable Direction side, @NotNull RandomSource rand) {
      return getQuads((TrackMaterial)data.getFirst(), (TrackShape)data.getSecond(), side, rand);
   }

   @OnlyIn(Dist.CLIENT)
   @NotNull
   static List<BakedQuad> getQuads(@NotNull TrackMaterial material, @NotNull TrackShape shape, @Nullable Direction side, @NotNull RandomSource rand) {
      BakedModel model = getModel(material, shape);
      return model.getQuads((BlockState)material.getBlock().defaultBlockState().setValue(TrackBlock.SHAPE, shape), side, rand);
   }
}
