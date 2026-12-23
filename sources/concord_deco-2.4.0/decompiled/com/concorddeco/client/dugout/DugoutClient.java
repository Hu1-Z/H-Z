package com.concorddeco.client.dugout;

import com.concorddeco.clutter.Cavity;
import com.concorddeco.dugout.DugoutCollision;
import com.concorddeco.dugout.DugoutLayout;
import com.concorddeco.dugout.Lining;
import com.concorddeco.platform.Ids;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexBuffer.Usage;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;

@EventBusSubscriber(modid = "concord_deco", value = Dist.CLIENT)
public final class DugoutClient {
   private static final double RANGE = 128.0;
   private static final int BUILDS_PER_FRAME = 3;
   private static final ResourceLocation PLANKS = Ids.parse("block/oak_planks");
   private static final ResourceLocation BARK = Ids.parse("block/oak_log");
   private static final ResourceLocation DIRT = Ids.parse("block/dirt");
   private static final ResourceLocation BEAM = Ids.of("concord_deco", "block/dugout/frame");
   private static final ResourceLocation BEAM_END = Ids.of("concord_deco", "block/dugout/frame_end");
   private static final ResourceLocation TARP = Ids.of("concord_deco", "block/dugout/tarp");
   private static final Map<Long, DugoutClient.Chunk> CHUNKS = new HashMap<>();
   private static final Map<BlockPos, Lining> CELLS = new ConcurrentHashMap<>();

   private DugoutClient() {
   }

   public static void setChunk(long pos, List<Lining> linings) {
      DugoutClient.Chunk chunk = CHUNKS.get(pos);
      int low = Integer.MAX_VALUE;
      int high = Integer.MIN_VALUE;

      for (Lining lining : chunk == null ? linings : concat(chunk.linings, linings)) {
         low = Math.min(low, lining.cell().getY() >> 4);
         high = Math.max(high, lining.cell().getY() >> 4);
      }

      if (chunk != null) {
         chunk.linings.forEach(lining -> CELLS.remove(lining.cell()));
      }

      if (linings.isEmpty()) {
         if (chunk != null) {
            chunk.close();
            CHUNKS.remove(pos);
         }
      } else {
         linings.forEach(lining -> CELLS.put(lining.cell(), lining));
         if (chunk == null) {
            CHUNKS.put(pos, new DugoutClient.Chunk(pos, List.copyOf(linings)));
         } else {
            chunk.set(List.copyOf(linings));
         }
      }

      ChunkPos at = new ChunkPos(pos);
      LevelRenderer renderer = Minecraft.getInstance().levelRenderer;

      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            dirty(ChunkPos.asLong(at.x + dx, at.z + dz));
            if (Minecraft.getInstance().level != null) {
               for (int y = low - 1; y <= high + 1; y++) {
                  renderer.setSectionDirty(at.x + dx, y, at.z + dz);
               }
            }
         }
      }
   }

   private static List<Lining> concat(List<Lining> a, List<Lining> b) {
      List<Lining> all = new ArrayList<>(a);
      all.addAll(b);
      return all;
   }

   private static void dirty(long pos) {
      DugoutClient.Chunk chunk = CHUNKS.get(pos);
      if (chunk != null) {
         chunk.dirty = true;
      }
   }

   public static void sectionDirty(int sectionX, int sectionZ) {
      if (!CHUNKS.isEmpty()) {
         dirty(ChunkPos.asLong(sectionX, sectionZ));
      }
   }

   public static boolean empty() {
      return CELLS.isEmpty();
   }

   @Nullable
   public static Lining at(BlockPos cell) {
      return CELLS.get(cell);
   }

   public static double depth(BlockPos cell, Direction face) {
      Lining lining = CELLS.get(cell);
      return lining == null ? 0.0 : lining.depth(face);
   }

   @SubscribeEvent
   public static void onLogout(LoggingOut event) {
      CHUNKS.values().forEach(DugoutClient.Chunk::close);
      CHUNKS.clear();
      CELLS.clear();
   }

   public static DugoutMesher.Sprites sprites() {
      TextureAtlas atlas = Minecraft.getInstance().getModelManager().getAtlas(InventoryMenu.BLOCK_ATLAS);
      return new DugoutMesher.Sprites(
         sprite(atlas, PLANKS), sprite(atlas, BARK), sprite(atlas, BEAM), sprite(atlas, BEAM_END), sprite(atlas, TARP), sprite(atlas, DIRT)
      );
   }

   private static DugoutMesher.Sprite sprite(TextureAtlas atlas, ResourceLocation name) {
      final TextureAtlasSprite sprite = atlas.getSprite(name);
      return new DugoutMesher.Sprite() {
         @Override
         public float u(float px) {
            return sprite.getU(px);
         }

         @Override
         public float v(float px) {
            return sprite.getV(px);
         }
      };
   }

   private static DugoutLayout.View view(final ClientLevel level) {
      return new DugoutLayout.View() {
         @Nullable
         @Override
         public Lining at(BlockPos cell) {
            return DugoutClient.CELLS.get(cell);
         }

         @Override
         public boolean open(BlockPos pos) {
            return Cavity.isOpen(level, pos, level.getBlockState(pos));
         }
      };
   }

   private static BlockPos origin(long pos) {
      ChunkPos chunk = new ChunkPos(pos);
      return new BlockPos(chunk.getMinBlockX(), 0, chunk.getMinBlockZ());
   }

   static float shade(float nx, float ny, float nz) {
      float up = ny > 0.0F ? 1.0F : 0.5F;
      return Math.min(1.0F, nx * nx * 0.6F + ny * ny * up + nz * nz * 0.8F);
   }

   private static void build(DugoutClient.Chunk chunk, ClientLevel level, DugoutMesher.Sprites sprites) {
      chunk.dirty = false;
      ByteBufferBuilder bytes = new ByteBufferBuilder(4096);
      BufferBuilder builder = new BufferBuilder(bytes, Mode.QUADS, DefaultVertexFormat.BLOCK);
      Map<BlockPos, Integer> lights = new HashMap<>();
      int[] quads = new int[]{0};
      DugoutMesher.Sink sink = (xyz, uv, nx, ny, nz, rgb, light) -> {
         int packed = lights.computeIfAbsent(light, pos -> LevelRenderer.getLightColor(level, pos));
         float shade = shade(nx, ny, nz);

         for (int k = 0; k < 4; k++) {
            int colour = rgb[k];
            int red = Math.round((colour >> 16 & 0xFF) * shade);
            int green = Math.round((colour >> 8 & 0xFF) * shade);
            int blue = Math.round((colour & 0xFF) * shade);
            builder.addVertex(xyz[k * 3], xyz[k * 3 + 1], xyz[k * 3 + 2])
               .setColor(red, green, blue, 255)
               .setUv(uv[k * 2], uv[k * 2 + 1])
               .setLight(packed)
               .setNormal(nx, ny, nz);
         }

         quads[0]++;
      };
      DugoutLayout.View view = view(level);
      BlockPos origin = origin(chunk.pos);

      for (Lining lining : chunk.linings) {
         DugoutMesher.mesh(lining, view, sprites, origin, sink);
      }

      MeshData rendered = builder.build();
      if (quads[0] != 0 && rendered != null) {
         chunk.empty = false;
         if (chunk.buffer == null) {
            chunk.buffer = new VertexBuffer(Usage.STATIC);
         }

         chunk.buffer.bind();
         chunk.buffer.upload(rendered);
         VertexBuffer.unbind();
         bytes.close();
      } else {
         if (rendered != null) {
            rendered.close();
         }

         bytes.close();
         chunk.close();
         chunk.empty = true;
      }
   }

   @SubscribeEvent
   public static void onRenderLevel(RenderLevelStageEvent event) {
      if (event.getStage() == Stage.AFTER_SOLID_BLOCKS && !CHUNKS.isEmpty()) {
         ClientLevel level = Minecraft.getInstance().level;
         if (level != null) {
            Vec3 camera = event.getCamera().getPosition();
            Frustum frustum = event.getFrustum();
            double range = 16384.0;
            List<DugoutClient.Chunk> visible = new ArrayList<>();

            for (DugoutClient.Chunk chunk : CHUNKS.values()) {
               if (chunk.bounds != null && chunk.bounds.distanceToSqr(camera) <= range && frustum.isVisible(chunk.bounds)) {
                  visible.add(chunk);
               }
            }

            if (!visible.isEmpty()) {
               visible.sort((a, b) -> Double.compare(a.bounds.distanceToSqr(camera), b.bounds.distanceToSqr(camera)));
               DugoutMesher.Sprites sprites = null;
               int builds = 0;

               for (DugoutClient.Chunk chunk : visible) {
                  boolean fresh = chunk.buffer == null && !chunk.empty;
                  if (chunk.dirty && (builds < 3 || fresh)) {
                     if (sprites == null) {
                        sprites = sprites();
                     }

                     build(chunk, level, sprites);
                     builds++;
                  }
               }

               RenderType type = RenderType.cutoutMipped();
               type.setupRenderState();
               ShaderInstance shader = RenderSystem.getShader();
               if (shader != null) {
                  for (DugoutClient.Chunk chunk : visible) {
                     if (chunk.buffer != null && !chunk.empty) {
                        BlockPos origin = origin(chunk.pos);
                        if (shader.CHUNK_OFFSET != null) {
                           shader.CHUNK_OFFSET.set((float)(origin.getX() - camera.x), (float)(origin.getY() - camera.y), (float)(origin.getZ() - camera.z));
                        }

                        chunk.buffer.bind();
                        chunk.buffer.drawWithShader(event.getPoseStack().last().pose(), event.getProjectionMatrix(), shader);
                     }
                  }

                  if (shader.CHUNK_OFFSET != null) {
                     shader.CHUNK_OFFSET.set(0.0F, 0.0F, 0.0F);
                  }
               }

               VertexBuffer.unbind();
               type.clearRenderState();
            }
         }
      }
   }

   static {
      DugoutCollision.setClientCells(new DugoutCollision.Cells() {
         @Override
         public boolean any() {
            return !DugoutClient.CELLS.isEmpty();
         }

         @Override
         public Lining at(BlockPos cell) {
            return DugoutClient.CELLS.get(cell);
         }
      });
   }

   private static final class Chunk {
      final long pos;
      List<Lining> linings;
      AABB bounds;
      @Nullable
      VertexBuffer buffer;
      boolean dirty = true;
      boolean empty;

      Chunk(long pos, List<Lining> linings) {
         this.pos = pos;
         this.set(linings);
      }

      void set(List<Lining> linings) {
         this.linings = linings;
         AABB box = null;

         for (Lining lining : linings) {
            AABB cell = new AABB(lining.cell()).inflate(1.0);
            box = box == null ? cell : box.minmax(cell);
         }

         this.bounds = box;
         this.dirty = true;
      }

      void close() {
         if (this.buffer != null) {
            this.buffer.close();
            this.buffer = null;
         }
      }
   }
}
