package dev.rilith.swinginglanterns.client.compat.macaws;

import dev.rilith.swinginglanterns.client.util.ClientWallLanterns;
import dev.rilith.swinginglanterns.client.util.LanternBodyProfile;
import dev.rilith.swinginglanterns.util.MacawsLightsBlocks;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public final class MacawWallLanternDraw {
   private static final Direction[] SIDES = Direction.values();
   private static final Map<BlockState, MacawWallLanternDraw.Info> INFO = new ConcurrentHashMap<>();

   private MacawWallLanternDraw() {
   }

   public static MacawWallLanternDraw.Info info(BlockEntity entity) {
      if (!ClientWallLanterns.isSwung(entity)) {
         return null;
      }

      BlockState state = entity.getBlockState();
      BakedModel source = Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
      MacawWallLanternDraw.Info info = INFO.get(state);
      if (info == null || info.source() != source) {
         info = compute(state, source);
         INFO.put(state, info);
      }

      return info;
   }

   public static void clearCaches() {
      INFO.clear();
   }

   private static MacawWallLanternDraw.Info compute(BlockState state, BakedModel whole) {
      Direction facing = state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)
         ? (Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING)
         : Direction.NORTH;
      boolean solid = !state.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty();
      LanternBodyProfile body = LanternBodyProfile.wallHookHung(
         MacawsLightsBlocks.hookX(facing.getStepX()), 0.8125, MacawsLightsBlocks.hookZ(facing.getStepZ()), 0.0, 0.5625, solid
      );
      if (whole == null) {
         return new MacawWallLanternDraw.Info(body, null, null, null, null);
      }

      String particle = id(whole.getParticleIcon());
      List<List<BakedQuad>> bracket = emptyFaces();
      List<List<BakedQuad>> lantern = emptyFaces();
      int bracketQuads = 0;
      int lanternQuads = 0;

      for (int face = 0; face <= SIDES.length; face++) {
         Direction side = face < SIDES.length ? SIDES[face] : null;

         for (BakedQuad quad : whole.getQuads(state, side, RandomSource.create(42L))) {
            if (MacawsLightsBlocks.isLanternFace(id(quad.getSprite()), particle)) {
               lantern.get(face).add(quad);
               lanternQuads++;
            } else {
               bracket.get(face).add(quad);
               bracketQuads++;
            }
         }
      }

      return bracketQuads != 0 && lanternQuads != 0
         ? new MacawWallLanternDraw.Info(body, new MacawWallLanternDraw.Faces(bracket, whole), new MacawWallLanternDraw.Faces(lantern, whole), whole, whole)
         : new MacawWallLanternDraw.Info(body, null, null, whole, whole);
   }

   private static List<List<BakedQuad>> emptyFaces() {
      List<List<BakedQuad>> faces = new ArrayList<>(SIDES.length + 1);

      for (int face = 0; face <= SIDES.length; face++) {
         faces.add(new ArrayList<>());
      }

      return faces;
   }

   private static String id(TextureAtlasSprite sprite) {
      return sprite == null ? null : sprite.contents().name().toString();
   }

   private record Faces(List<List<BakedQuad>> faces, BakedModel source) implements BakedModel {
      public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random) {
         return this.faces.get(side == null ? MacawWallLanternDraw.SIDES.length : side.ordinal());
      }

      public boolean useAmbientOcclusion() {
         return this.source.useAmbientOcclusion();
      }

      public boolean isGui3d() {
         return this.source.isGui3d();
      }

      public boolean usesBlockLight() {
         return this.source.usesBlockLight();
      }

      public boolean isCustomRenderer() {
         return false;
      }

      public TextureAtlasSprite getParticleIcon() {
         return this.source.getParticleIcon();
      }

      public ItemTransforms getTransforms() {
         return this.source.getTransforms();
      }

      public ItemOverrides getOverrides() {
         return this.source.getOverrides();
      }
   }

   public record Info(LanternBodyProfile body, BakedModel bracket, BakedModel lantern, BakedModel whole, Object source) {
      public boolean split() {
         return this.bracket != null && this.lantern != null;
      }
   }
}
