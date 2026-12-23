package com.copycatsplus.copycats.foundation.copycat.model.assembly.neoforge;

import com.copycatsplus.copycats.foundation.copycat.model.assembly.AssemblyTransform;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableAABB;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableCullFace;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableQuad;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableUV;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableVec3;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableVertex;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadAutoCull;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.quad.QuadTransform;
import com.copycatsplus.copycats.foundation.copycat.multistate.MultiStateTextureAtlasSprite;
import com.simibubi.create.foundation.model.BakedModelHelper;
import com.simibubi.create.foundation.model.BakedQuadHelper;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.ApiStatus.Internal;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Internal
public class CopycatRenderContextNeoForge
   extends CopycatRenderContext.Base<List<CopycatRenderContextNeoForge.CopycatBakedQuad>, List<CopycatRenderContextNeoForge.CopycatBakedQuad>> {
   public CopycatRenderContextNeoForge(
      List<CopycatRenderContextNeoForge.CopycatBakedQuad> source, List<CopycatRenderContextNeoForge.CopycatBakedQuad> destination, String property
   ) {
      super(source, destination, property);
   }

   @Override
   public void assemblePiece(AssemblyTransform assemblyTransform, MutableVec3 offset, MutableAABB select, MutableCullFace cull) {
      assemblyTransform.apply(select);
      assemblyTransform.apply(offset);
      assemblyTransform.apply(cull);
      AABB aabb = select.toAABB();
      Vec3 vec3 = offset.toVec3().subtract(select.minX, select.minY, select.minZ);

      for (CopycatRenderContextNeoForge.CopycatBakedQuad quad : this.source()) {
         if (!cull.isCulled(quad.getDirection())) {
            assembleQuad(quad, this.destination(), this.key(), aabb, vec3, assemblyTransform);
         }
      }
   }

   @Override
   public void assemblePiece(AssemblyTransform assemblyTransform, MutableVec3 offset, MutableAABB select, MutableCullFace cull, QuadTransform... transforms) {
      assemblyTransform.apply(select);
      assemblyTransform.apply(offset);
      assemblyTransform.apply(cull);
      AABB aabb = select.toAABB();
      Vec3 vec3 = offset.toVec3().subtract(select.minX, select.minY, select.minZ);

      for (CopycatRenderContextNeoForge.CopycatBakedQuad quad : this.source()) {
         if (!cull.isCulled(quad.getDirection())) {
            assembleQuad(quad, this.destination(), this.key(), aabb, vec3, assemblyTransform, transforms);
         }
      }
   }

   @Override
   public void assembleAll() {
      for (CopycatRenderContextNeoForge.CopycatBakedQuad quad : this.source()) {
         assembleQuad(quad, this.destination());
      }
   }

   private static void assembleQuad(CopycatRenderContextNeoForge.CopycatBakedQuad src, List<CopycatRenderContextNeoForge.CopycatBakedQuad> dest) {
      dest.add(src);
   }

   @Override
   public void assembleRaw(AABB crop, Vec3 move) {
      for (CopycatRenderContextNeoForge.CopycatBakedQuad quad : this.source()) {
         assembleQuad(quad, this.destination(), this.key(), crop, move, AssemblyTransform.IDENTITY);
      }
   }

   @Override
   public void assembleRaw(AABB crop, Vec3 move, QuadTransform... transforms) {
      for (CopycatRenderContextNeoForge.CopycatBakedQuad quad : this.source()) {
         assembleQuad(quad, this.destination(), this.key(), crop, move, AssemblyTransform.IDENTITY, transforms);
      }
   }

   private static void assembleQuad(
      CopycatRenderContextNeoForge.CopycatBakedQuad src,
      List<CopycatRenderContextNeoForge.CopycatBakedQuad> dest,
      String key,
      AABB crop,
      Vec3 move,
      AssemblyTransform assemblyTransform,
      QuadTransform... transforms
   ) {
      int[] vertices = BakedModelHelper.cropAndMove(src.getVertices(), src.getSprite(), crop, move);
      MutableQuad mutableQuad = getMutableQuad(vertices, src.cullFace);
      assemblyTransform.apply(mutableQuad);
      mutableQuad.undoMutate();

      for (QuadTransform transform : transforms) {
         if (!transform.transformQuad(mutableQuad, src.getSprite())) {
            return;
         }
      }

      if (mutableQuad.disableFinalAutoCull || QuadAutoCull.BLOCK.transformQuad(mutableQuad, src.getSprite())) {
         mutableQuad.mutate();

         for (int i = 0; i < 4; i++) {
            BakedQuadHelper.setXYZ(vertices, i, mutableQuad.vertices.get(i).xyz.toVec3());
            BakedQuadHelper.setU(vertices, i, mutableQuad.vertices.get(i).uv.u);
            BakedQuadHelper.setV(vertices, i, mutableQuad.vertices.get(i).uv.v);
         }

         dest.add(
            new CopycatRenderContextNeoForge.CopycatBakedQuad(
               vertices, src.getTintIndex(), mutableQuad.computeLightFace(), src.getSprite(), src.isShade(), mutableQuad.cullFace, key
            )
         );
      }
   }

   public static MutableQuad getMutableQuad(int[] vertexData, @Nullable Direction cullFace) {
      List<MutableVertex> vertices = new ArrayList<>(4);

      for (int i = 0; i < 4; i++) {
         MutableVec3 xyz = new MutableVec3(BakedQuadHelper.getXYZ(vertexData, i));
         MutableUV uv = new MutableUV(BakedQuadHelper.getU(vertexData, i), BakedQuadHelper.getV(vertexData, i));
         vertices.add(new MutableVertex(xyz, uv));
      }

      return new MutableQuad(vertices, cullFace);
   }

   public static class CopycatBakedQuad extends BakedQuad {
      @Nullable
      public Direction cullFace;
      public final String property;

      public CopycatBakedQuad(
         int[] vertices, int tintIndex, Direction direction, TextureAtlasSprite sprite, boolean shade, @Nullable Direction cullFace, String property
      ) {
         super(vertices, tintIndex, direction, sprite, shade);
         this.cullFace = cullFace;
         this.property = property;
      }

      public CopycatBakedQuad(BakedQuad quad, @Nullable Direction cullFace, String property) {
         this(quad.getVertices(), quad.getTintIndex(), quad.getDirection(), quad.getSprite(), quad.isShade(), cullFace, property);
      }

      public BakedQuad toBakedQuad() {
         return new BakedQuad(
            this.getVertices(), this.getTintIndex(), this.getDirection(), new MultiStateTextureAtlasSprite(this.property, this.getSprite()), this.isShade()
         );
      }
   }
}
