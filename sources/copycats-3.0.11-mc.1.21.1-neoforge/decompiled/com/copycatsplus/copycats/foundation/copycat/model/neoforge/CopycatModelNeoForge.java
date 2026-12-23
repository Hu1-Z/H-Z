package com.copycatsplus.copycats.foundation.copycat.model.neoforge;

import com.copycatsplus.copycats.CCBlockStateProperties;
import com.copycatsplus.copycats.CCBlocks;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import com.copycatsplus.copycats.foundation.copycat.model.CopycatModelCore;
import com.copycatsplus.copycats.foundation.copycat.model.FilteredBlockAndTintGetter;
import com.copycatsplus.copycats.foundation.copycat.model.ScaledBlockAndTintGetter;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.neoforge.CopycatRenderContextNeoForge;
import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlockEntity;
import com.copycatsplus.copycats.utility.neoforge.ModelDataUtils;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.foundation.model.BakedModelWrapperWithData;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import net.createmod.catnip.data.Iterate;
import net.createmod.ponder.render.VirtualRenderHelper;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import net.neoforged.neoforge.client.model.data.ModelData.Builder;
import net.neoforged.neoforge.common.util.TriState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CopycatModelNeoForge extends BakedModelWrapperWithData {
   public static final ModelProperty<BlockState> MATERIAL_PROPERTY = new ModelProperty();
   public static final ModelProperty<Map<String, BlockState>> MATERIALS_PROPERTY = new ModelProperty();
   private static final ModelProperty<Map<String, CopycatModelNeoForge.OcclusionData>> OCCLUSION_PROPERTY = new ModelProperty();
   private static final ModelProperty<Map<String, ModelData>> WRAPPED_DATA_PROPERTY = new ModelProperty();
   private static final ChunkRenderTypeSet allRenderTypes = ChunkRenderTypeSet.of(
      new RenderType[]{RenderType.solid(), RenderType.cutout(), RenderType.cutoutMipped(), RenderType.translucent()}
   );
   protected final CopycatModelCore core;
   private final boolean disableAO;
   protected final List<CopycatModelCore.ModelEntry> entries = new ArrayList<>();
   private final ThreadLocal<CopycatModelNeoForge.RenderSession> renderSession = ThreadLocal.withInitial(
      () -> new CopycatModelNeoForge.RenderSession(this::getQuads)
   );

   public CopycatModelNeoForge(BakedModel originalModel, CopycatModelCore core, boolean disableAO) {
      super(originalModel);
      this.core = core;
      this.disableAO = disableAO;
      core.registerModels(this.entries);
   }

   public boolean isCustomRenderer() {
      return true;
   }

   public boolean useAmbientOcclusion() {
      return this.disableAO ? false : super.useAmbientOcclusion();
   }

   @NotNull
   public TriState useAmbientOcclusion(@NotNull BlockState state, @NotNull ModelData data, @NotNull RenderType renderType) {
      return this.disableAO ? TriState.FALSE : super.useAmbientOcclusion(state, data, renderType);
   }

   @NotNull
   public ChunkRenderTypeSet getRenderTypes(@NotNull BlockState state, @NotNull RandomSource rand, @NotNull ModelData data) {
      ChunkRenderTypeSet renderTypes = allRenderTypes;
      Map<String, BlockState> materials = getMaterials(data);
      this.prepareModelCore(state, rand, data);

      for (CopycatModelCore.ModelEntry entry : this.entries) {
         BlockState material = materials.get(entry.key());
         if (material != null || !entry.type().useCopycatLogic()) {
            BakedModel model = this.getModelForEntry(entry, state, material);
            if (model != null) {
               if (entry.type().useCopycatLogic()) {
                  if (material != null) {
                     renderTypes = ChunkRenderTypeSet.union(new ChunkRenderTypeSet[]{renderTypes, model.getRenderTypes(material, rand, data)});
                  }
               } else {
                  renderTypes = ChunkRenderTypeSet.union(new ChunkRenderTypeSet[]{renderTypes, model.getRenderTypes(state, rand, data)});
               }
            }
         }
      }

      return renderTypes;
   }

   public Builder gatherModelData(Builder builder, BlockAndTintGetter world, BlockPos pos, BlockState state, ModelData blockEntityData) {
      if (!(this.originalModel instanceof BakedModelWrapperWithData)) {
         ModelDataUtils.copyModelData(this.originalModel.getModelData(world, pos, state, blockEntityData), builder);
      }

      Map<String, BlockState> materials = getMaterials(blockEntityData);
      if (materials.isEmpty()) {
         BlockState material = (BlockState)blockEntityData.get(MATERIAL_PROPERTY);
         if (material != null) {
            materials = Map.of("material", material);
         }
      }

      if (materials.isEmpty()) {
         return builder;
      }

      builder.with(MATERIALS_PROPERTY, new HashMap<>(materials));
      if (state.getBlock() instanceof ICopycatBlock copycatBlock) {
         if (copycatBlock instanceof IMultiStateCopycatBlock multiStateBlock) {
            Map<String, ModelData> wrappedDataMap = new HashMap<>();
            Map<String, CopycatModelNeoForge.OcclusionData> occlusionMap = new HashMap<>();

            for (Entry<String, BlockState> s : materials.entrySet()) {
               Vec3i inner = multiStateBlock.getVectorFromProperty(state, s.getKey());
               boolean enableCT = !(world.getBlockEntity(pos) instanceof IMultiStateCopycatBlockEntity);
               if (world.getBlockEntity(pos) instanceof IMultiStateCopycatBlockEntity multiStateBE
                  && multiStateBE.getMaterialItemStorage().getMaterialItem(s.getKey()) != null) {
                  try {
                     enableCT = multiStateBE.getMaterialItemStorage().getMaterialItem(s.getKey()).enableCT();
                  } catch (Exception ignored) {
                     enableCT = true;
                  }
               }

               ScaledBlockAndTintGetter scaledWorld = new ScaledBlockAndTintGetterForge(
                  s.getKey(), world, pos, inner, multiStateBlock.vectorScale(state), p -> true
               );
               CopycatModelNeoForge.OcclusionData occlusionData = new CopycatModelNeoForge.OcclusionData();
               if (!VirtualRenderHelper.isVirtual(blockEntityData)) {
                  this.gatherOcclusionData(scaledWorld, pos, state, s.getValue(), occlusionData, copycatBlock);
               }

               occlusionMap.put(s.getKey(), occlusionData);
               boolean finalEnableCT = enableCT;
               ScaledBlockAndTintGetter filteredWorld = new ScaledBlockAndTintGetterForge(
                  s.getKey(),
                  world,
                  pos,
                  inner,
                  multiStateBlock.vectorScale(state),
                  targetPos -> !finalEnableCT ? false : multiStateBlock.canConnectTexturesToward(s.getKey(), scaledWorld, pos, targetPos, state)
               );
               wrappedDataMap.put(s.getKey(), CopycatModelCore.getModelOf(s.getValue()).getModelData(filteredWorld, pos, s.getValue(), ModelData.EMPTY));
            }

            return builder.with(OCCLUSION_PROPERTY, occlusionMap).with(WRAPPED_DATA_PROPERTY, wrappedDataMap);
         } else {
            BlockState material = materials.get("material");
            if (material == null) {
               return builder;
            }

            CopycatModelNeoForge.OcclusionData occlusionData = new CopycatModelNeoForge.OcclusionData();
            if (!VirtualRenderHelper.isVirtual(blockEntityData)) {
               this.gatherOcclusionData(world, pos, state, material, occlusionData, copycatBlock);
            }

            Map<String, CopycatModelNeoForge.OcclusionData> occlusionMap = Map.of("material", occlusionData);
            builder.with(OCCLUSION_PROPERTY, occlusionMap);
            FilteredBlockAndTintGetter filteredWorld = new FilteredBlockAndTintGetterForge(
               world,
               targetPos -> world.getBlockEntity(pos) instanceof ICopycatBlockEntity copycatBE && !copycatBE.isCTEnabled()
                  ? false
                  : copycatBlock.canConnectTexturesToward(world, pos, targetPos, state)
            );
            Map<String, ModelData> wrappedDataMap = Map.of(
               "material", CopycatModelCore.getModelOf(material).getModelData(filteredWorld, pos, material, ModelData.EMPTY)
            );
            return builder.with(WRAPPED_DATA_PROPERTY, wrappedDataMap);
         }
      } else {
         return builder;
      }
   }

   private void gatherOcclusionData(
      BlockAndTintGetter world,
      BlockPos pos,
      BlockState state,
      BlockState material,
      CopycatModelNeoForge.OcclusionData occlusionData,
      ICopycatBlock copycatBlock
   ) {
      MutableBlockPos mutablePos = new MutableBlockPos();

      for (Direction face : Iterate.directions) {
         MutableBlockPos neighbourPos = mutablePos.setWithOffset(pos, face);
         BlockState neighbourState = world.getBlockState(neighbourPos);
         if (state.supportsExternalFaceHiding() && neighbourState.hidesNeighborFace(world, neighbourPos, material, face.getOpposite())) {
            occlusionData.occlude(face);
         } else if (!Block.shouldRenderFace(state, world, pos, face, neighbourPos)) {
            occlusionData.occlude(face);
         }
      }
   }

   @NotNull
   protected List<CopycatRenderContextNeoForge.CopycatBakedQuad> getQuads(
      BlockState state, @NotNull RandomSource rand, @NotNull ModelData data, RenderType renderType
   ) {
      this.prepareModelCore(state, rand, data);
      List<CopycatRenderContextNeoForge.CopycatBakedQuad> allQuads = new ArrayList<>();
      Map<String, BlockState> materials = getMaterials(data);
      Map<String, CopycatModelNeoForge.OcclusionData> occlusionDataMap = getOcclusion(data);
      Map<String, ModelData> wrappedDataMap = getWrappedData(data);
      boolean isVirtual = VirtualRenderHelper.isVirtual(data);
      Iterator var10 = this.entries.iterator();

      while (true) {
         CopycatModelCore.ModelEntry entry;
         BlockState material;
         while (true) {
            if (!var10.hasNext()) {
               return allQuads;
            }

            entry = (CopycatModelCore.ModelEntry)var10.next();
            material = entry.materialMapper().map(state, materials.get(entry.key()));
            if (!entry.type().onlyWhenVirtual() || isVirtual) {
               if (!entry.type().useCopycatLogic() || material != null) {
                  break;
               }

               if (materials.isEmpty() && isVirtual) {
                  material = AllBlocks.COPYCAT_BASE.getDefaultState();
                  break;
               }
            }
         }

         BakedModel model = this.getModelForEntry(entry, state, material);
         if (model != null) {
            BlockState wrappedState = state;
            ModelData wrappedData = data;
            if (entry.type().useCopycatLogic()) {
               wrappedState = material;
               wrappedData = wrappedDataMap.get(entry.key());
               if (wrappedData == null) {
                  wrappedData = ModelData.EMPTY;
               }
            }

            if (renderType == null || model.getRenderTypes(wrappedState, rand, wrappedData).contains(renderType)) {
               if (VirtualRenderHelper.isVirtual(wrappedData) != isVirtual) {
                  wrappedData = ModelDataUtils.mergeData(wrappedData, VirtualRenderHelper.VIRTUAL_DATA).build();
               }

               List<CopycatRenderContextNeoForge.CopycatBakedQuad> quads = new ArrayList<>();

               for (Direction side : Iterate.directions) {
                  for (BakedQuad templateQuad : model.getQuads(wrappedState, side, rand, wrappedData, renderType)) {
                     quads.add(new CopycatRenderContextNeoForge.CopycatBakedQuad(templateQuad, side, entry.key()));
                  }
               }

               for (BakedQuad templateQuad : model.getQuads(wrappedState, null, rand, wrappedData, renderType)) {
                  quads.add(new CopycatRenderContextNeoForge.CopycatBakedQuad(templateQuad, null, entry.key()));
               }

               List<CopycatRenderContextNeoForge.CopycatBakedQuad> croppedQuads = this.getCroppedQuads(entry, state, quads, material);
               CopycatModelNeoForge.OcclusionData occlusionData = occlusionDataMap.get(entry.key());

               for (CopycatRenderContextNeoForge.CopycatBakedQuad croppedQuad : croppedQuads) {
                  if (occlusionData == null || !occlusionData.isOccluded(croppedQuad.cullFace)) {
                     if (entry.type().useCopycatLogic()) {
                        croppedQuad.cullFace = null;
                     }

                     allQuads.add(croppedQuad);
                  }
               }
            }
         }
      }
   }

   @NotNull
   public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction direction, @NotNull RandomSource random) {
      return this.getQuads(state, direction, random, ModelData.EMPTY, null);
   }

   @NotNull
   public List<BakedQuad> getQuads(BlockState state, Direction side, @NotNull RandomSource rand, @NotNull ModelData data, RenderType renderType) {
      List<CopycatRenderContextNeoForge.CopycatBakedQuad> templateQuads = this.renderSession.get().getQuads(state, rand, data, renderType);
      List<BakedQuad> quads = new ArrayList<>();

      for (CopycatRenderContextNeoForge.CopycatBakedQuad quad : templateQuads) {
         if (side == quad.cullFace) {
            quads.add(quad.toBakedQuad());
         }
      }

      return quads;
   }

   private List<CopycatRenderContextNeoForge.CopycatBakedQuad> getCroppedQuads(
      CopycatModelCore.ModelEntry entry, BlockState state, List<CopycatRenderContextNeoForge.CopycatBakedQuad> templateQuads, BlockState material
   ) {
      if (entry.part() == null) {
         return templateQuads;
      }

      List<CopycatRenderContextNeoForge.CopycatBakedQuad> quads = new ArrayList<>();
      CopycatRenderContextNeoForge context = new CopycatRenderContextNeoForge(templateQuads, quads, entry.key());
      entry.part().emitCopycatQuads(entry.key(), state, context, material);
      return quads;
   }

   public BakedModel getModelForEntry(CopycatModelCore.ModelEntry entry, BlockState state, BlockState material) {
      if (entry.model() == null) {
         return this.originalModel;
      }

      if (this.core.colorize && state.getBlock() instanceof IMultiStateCopycatBlock multiState && AllBlocks.COPYCAT_BASE.has(material)) {
         material = (BlockState)CCBlocks.COPYCAT_BASE.getDefaultState().setValue(CCBlockStateProperties.BASE_TYPE, multiState.getColorIndex(entry.key()) % 3);
      }

      return entry.model().getModel(state, material);
   }

   protected void prepareModelCore(@NotNull BlockState state, @NotNull RandomSource rand, @NotNull ModelData data) {
      this.core.prepareForRender();
   }

   @NotNull
   public TextureAtlasSprite getParticleIcon(@NotNull ModelData data) {
      Map<String, BlockState> material = getMaterials(data);
      if (material.isEmpty()) {
         return super.getParticleIcon(data);
      }

      Entry<String, BlockState> key = material.entrySet()
         .stream()
         .filter(s -> !s.getValue().is((Block)AllBlocks.COPYCAT_BASE.get()))
         .findFirst()
         .orElse(material.entrySet().iterator().next());
      return CopycatModelCore.getModelOf(key.getValue()).getParticleIcon(getWrappedData(data).get(key.getKey()));
   }

   @NotNull
   public static BlockState getMaterial(ModelData data) {
      BlockState material = data == null ? null : (BlockState)data.get(MATERIAL_PROPERTY);
      return material == null ? AllBlocks.COPYCAT_BASE.getDefaultState() : material;
   }

   @NotNull
   public static Map<String, BlockState> getMaterials(ModelData data) {
      Map<String, BlockState> materials = data == null ? null : (Map)data.get(MATERIALS_PROPERTY);
      return materials == null ? Map.of() : materials;
   }

   @NotNull
   public static Map<String, CopycatModelNeoForge.OcclusionData> getOcclusion(ModelData data) {
      Map<String, CopycatModelNeoForge.OcclusionData> occlusions = data == null ? null : (Map)data.get(OCCLUSION_PROPERTY);
      return occlusions == null ? Map.of() : occlusions;
   }

   @NotNull
   public static Map<String, ModelData> getWrappedData(ModelData data) {
      Map<String, ModelData> wrappedData = data == null ? null : (Map)data.get(WRAPPED_DATA_PROPERTY);
      return wrappedData == null ? Map.of() : wrappedData;
   }

   public static class OcclusionData {
      private final boolean[] occluded = new boolean[6];

      public void occlude(Direction face) {
         this.occluded[face.get3DDataValue()] = true;
      }

      public boolean isOccluded(Direction face) {
         return face != null && this.occluded[face.get3DDataValue()];
      }
   }

   public static class RenderSession implements CopycatModelNeoForge.Renderer {
      private final CopycatModelNeoForge.Renderer renderer;
      private BlockState state = null;
      private RandomSource rand = null;
      private ModelData data = null;
      private RenderType renderType = null;
      private List<CopycatRenderContextNeoForge.CopycatBakedQuad> result = null;

      public RenderSession(CopycatModelNeoForge.Renderer renderer) {
         this.renderer = renderer;
      }

      @Override
      public List<CopycatRenderContextNeoForge.CopycatBakedQuad> getQuads(
         BlockState state, @NotNull RandomSource rand, @NotNull ModelData data, RenderType renderType
      ) {
         if (Objects.equals(this.state, state) && this.rand == rand && this.data == data && this.renderType == renderType && this.result != null) {
            return this.result;
         }

         this.state = state;
         this.rand = rand;
         this.data = data;
         this.renderType = renderType;
         this.result = this.renderer.getQuads(state, rand, data, renderType);
         return this.result;
      }
   }

   @FunctionalInterface
   public interface Renderer {
      List<CopycatRenderContextNeoForge.CopycatBakedQuad> getQuads(BlockState var1, @NotNull RandomSource var2, @NotNull ModelData var3, RenderType var4);
   }
}
