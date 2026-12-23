package com.railwayteam.railways.util;

import com.google.common.collect.ImmutableSet;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.client.renderer.debug.DebugRenderer.SimpleDebugRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class DebugRendererExtensions {
   private static final Set<DebugRendererExtensions.Renderers> EMPTY = ImmutableSet.of();

   @OnlyIn(Dist.CLIENT)
   public static Set<DebugRendererExtensions.Renderers> getEnabledRenderers() {
      return (Set<DebugRendererExtensions.Renderers>)(!Utils.isDevEnv() ? EMPTY : ImmutableSet.of());
   }

   @OnlyIn(Dist.CLIENT)
   public static void render(PoseStack poseStack, BufferSource bufferSource, double camX, double camY, double camZ) {
      for (DebugRendererExtensions.Renderers renderer : getEnabledRenderers()) {
         renderer.getRenderer().render(poseStack, bufferSource, camX, camY, camZ);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public enum Renderers {
      PATHFINDING(d -> d.pathfindingRenderer),
      WATER(d -> d.waterDebugRenderer),
      HEIGHT_MAP(d -> d.heightMapRenderer),
      COLLISION_BOX(d -> d.collisionBoxRenderer),
      NEIGHBORS_UPDATE(d -> d.neighborsUpdateRenderer),
      STRUCTURE(d -> d.structureRenderer),
      LIGHT(d -> d.lightDebugRenderer),
      WORLD_GEN_ATTEMPT(d -> d.worldGenAttemptRenderer),
      SOLID_FACE(d -> d.solidFaceRenderer),
      CHUNK(d -> d.chunkRenderer),
      BRAIN(d -> d.brainDebugRenderer),
      VILLAGE_SECTIONS(d -> d.villageSectionsDebugRenderer),
      BEE(d -> d.beeDebugRenderer),
      RAID(d -> d.raidDebugRenderer),
      GOAL_SELECTOR(g -> g.goalSelectorRenderer),
      GAME_TEST(g -> g.gameTestDebugRenderer),
      GAME_EVENT(g -> g.gameEventListenerRenderer);

      private final Function<DebugRenderer, SimpleDebugRenderer> rendererSupplier;

      Renderers(Function<DebugRenderer, SimpleDebugRenderer> rendererSupplier) {
         this.rendererSupplier = rendererSupplier;
      }

      public SimpleDebugRenderer getRenderer() {
         return this.rendererSupplier.apply(Minecraft.getInstance().debugRenderer);
      }
   }
}
