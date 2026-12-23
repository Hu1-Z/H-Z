package com.railwayteam.railways.content.conductor.vent.neoforge;

import com.railwayteam.railways.content.conductor.ClientHandler;
import com.railwayteam.railways.content.conductor.vent.CopycatVentModel;
import com.railwayteam.railways.content.conductor.vent.VentBlock;
import com.railwayteam.railways.registry.CRBlocks;
import com.simibubi.create.foundation.model.BakedModelHelper;
import com.simibubi.create.foundation.model.BakedQuadHelper;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.data.ModelData;

public class CopycatVentModelImpl extends CopycatVentModel {
   public CopycatVentModelImpl(BakedModel originalModel) {
      super(originalModel);
   }

   protected List<BakedQuad> getCroppedQuads(
      BlockState state, Direction side, RandomSource rand, BlockState material, ModelData wrappedData, RenderType renderType
   ) {
      if (ClientHandler.isPlayerMountedOnCamera()) {
         material = (BlockState)CRBlocks.CONDUCTOR_VENT.getDefaultState().setValue(VentBlock.CONDUCTOR_VISIBLE, true);
         if (getModelOf(material) instanceof CopycatVentModelImpl impl) {
            return impl.originalModel.getQuads(state, side, rand, wrappedData, renderType);
         }
      }

      BakedModel model = getModelOf(material);
      List<BakedQuad> templateQuads = model.getQuads(material, side, rand, wrappedData, renderType);
      List<BakedQuad> quads = new ArrayList<>();

      for (BakedQuad quad : templateQuads) {
         quads.add(BakedQuadHelper.cloneWithCustomGeometry(quad, BakedModelHelper.cropAndMove(quad.getVertices(), quad.getSprite(), CUBE_AABB, Vec3.ZERO)));
      }

      return quads;
   }

   public static CopycatVentModel create(BakedModel bakedModel) {
      return new CopycatVentModelImpl(bakedModel);
   }
}
