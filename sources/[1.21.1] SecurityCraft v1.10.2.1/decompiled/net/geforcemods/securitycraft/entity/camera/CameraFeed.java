package net.geforcemods.securitycraft.entity.camera;

import com.google.common.util.concurrent.AtomicDouble;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.blockentities.FrameBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher.CompiledSection;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSection;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ChunkTrackingView;
import net.minecraft.world.phys.AABB;

public class CameraFeed {
   private final Set<BlockPos> linkedFrames = new HashSet<>();
   private final AtomicDouble lastActiveTime = new AtomicDouble();
   private final List<RenderSection> sectionsInRange = new ArrayList<>();
   private final Set<Long> sectionsInRangePositions = new HashSet<>();
   private final List<RenderSection> visibleSections = new ArrayList<>();
   private final List<RenderSection> compilingSectionsQueue = new ArrayList<>();
   private final RenderTarget renderTarget;
   private boolean requiresFrustumUpdate = false;

   public CameraFeed(GlobalPos globalPos, RenderSection startingSection) {
      int resolution = (Integer)ConfigHandler.CLIENT.frameFeedResolution.get();
      this.renderTarget = new TextureTarget(resolution, resolution, true, Minecraft.ON_OSX);
      this.compilingSectionsQueue.add(startingSection);
      this.sectionsInRange.add(startingSection);
      this.sectionsInRangePositions.add(startingSection.getOrigin().asLong());
      this.discoverVisibleSections(globalPos, FrameFeedHandler.getFrameFeedViewDistance(null));
   }

   public void requestFrustumUpdate() {
      this.requiresFrustumUpdate = true;
   }

   public boolean requiresFrustumUpdate() {
      return this.requiresFrustumUpdate;
   }

   public void discoverVisibleSections(GlobalPos cameraPos, int viewDistance) {
      SectionPos cameraSectionPos = SectionPos.of(cameraPos.pos());
      Deque<RenderSection> queueToCheck = new ArrayDeque<>(this.compilingSectionsQueue);
      this.compilingSectionsQueue.clear();

      while (!queueToCheck.isEmpty()) {
         RenderSection currentSection = queueToCheck.poll();
         BlockPos origin = currentSection.getOrigin();
         CompiledSection currentCompiledSection = currentSection.getCompiled();
         if (currentCompiledSection == CompiledSection.UNCOMPILED) {
            this.compilingSectionsQueue.add(currentSection);
         } else {
            for (Direction dir : Direction.values()) {
               int cx = SectionPos.blockToSectionCoord(origin.getX()) + dir.getStepX();
               int cy = SectionPos.blockToSectionCoord(origin.getY()) + dir.getStepY();
               int cz = SectionPos.blockToSectionCoord(origin.getZ()) + dir.getStepZ();
               if (ChunkTrackingView.isInViewDistance(cameraSectionPos.x(), cameraSectionPos.z(), viewDistance, cx, cz)) {
                  RenderSection neighbourSection = CameraViewAreaExtension.rawFetch(cx, cy, cz, true);
                  if (neighbourSection != null) {
                     long neighbourPosAsLong = neighbourSection.getOrigin().asLong();
                     if (!this.sectionsInRangePositions.contains(neighbourPosAsLong) && this.canSeeNeighborFace(currentCompiledSection, dir)) {
                        this.sectionsInRange.add(neighbourSection);
                        this.sectionsInRangePositions.add(neighbourSection.getOrigin().asLong());
                        this.compilingSectionsQueue.add(neighbourSection);
                        this.requestFrustumUpdate();
                     }
                  }
               }
            }
         }
      }
   }

   private boolean canSeeNeighborFace(CompiledSection currentCompiledSection, Direction dir) {
      for (int j = 0; j < Direction.values().length; j++) {
         if (currentCompiledSection.facesCanSeeEachother(Direction.values()[j].getOpposite(), dir)) {
            return true;
         }
      }

      return false;
   }

   public void updateVisibleSections(Frustum frustum) {
      this.requiresFrustumUpdate = false;
      this.visibleSections.clear();

      for (RenderSection section : this.sectionsInRange) {
         if (frustum.isVisible(section.getBoundingBox())) {
            this.visibleSections.add(section);
         }
      }
   }

   public void applyVisibleSections(List<RenderSection> currentVisibleSections) {
      currentVisibleSections.clear();
      currentVisibleSections.addAll(this.visibleSections);
   }

   public boolean hasVisibleSections() {
      return !this.visibleSections.isEmpty();
   }

   public boolean hasFrameInFrustum(Frustum frustum) {
      for (BlockPos framePos : this.linkedFrames) {
         if (frustum.isVisible(new AABB(framePos))) {
            return true;
         }
      }

      return false;
   }

   public void linkFrame(FrameBlockEntity be) {
      this.linkedFrames.add(be.getBlockPos());
   }

   public void unlinkFrame(FrameBlockEntity be) {
      this.linkedFrames.remove(be.getBlockPos());
   }

   public boolean isFrameLinked(FrameBlockEntity be) {
      return this.linkedFrames.contains(be.getBlockPos());
   }

   public void markForRemoval() {
      this.linkedFrames.clear();
   }

   public boolean shouldBeRemoved() {
      return this.linkedFrames.isEmpty();
   }

   public AtomicDouble lastActiveTime() {
      return this.lastActiveTime;
   }

   public RenderTarget renderTarget() {
      return this.renderTarget;
   }
}
