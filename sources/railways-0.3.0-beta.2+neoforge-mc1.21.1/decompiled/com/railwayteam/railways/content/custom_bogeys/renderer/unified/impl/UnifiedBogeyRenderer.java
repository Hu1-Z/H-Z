package com.railwayteam.railways.content.custom_bogeys.renderer.unified.impl;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.BogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.BogeyDisplayHolder;
import com.simibubi.create.content.trains.bogey.BogeyRenderer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import net.createmod.catnip.data.Couple;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.joml.Matrix4f;

@Internal
public class UnifiedBogeyRenderer implements BogeyRenderer, BogeyDisplayHolder {
   private final Couple<UnifiedBogeyRenderer.Renderer> renderers;
   @Nullable
   private final BogeyRenderer customRenderer;

   public UnifiedBogeyRenderer(BogeyDisplay.Factory factory) {
      this.renderers = Couple.createWithContext(inContraption -> UnifiedBogeyRenderer.Renderer.create(factory, inContraption));
      this.customRenderer = factory.createCustomRenderer();
   }

   @Override
   public void runWithDisplay(Consumer<BogeyDisplay> consumer) {
      consumer.accept(((UnifiedBogeyRenderer.Renderer)this.renderers.getFirst()).display);
      consumer.accept(((UnifiedBogeyRenderer.Renderer)this.renderers.getSecond()).display);
      if (this.customRenderer instanceof BogeyDisplayHolder customDisplayHolder) {
         customDisplayHolder.runWithDisplay(consumer);
      }
   }

   public void render(
      CompoundTag bogeyData,
      float wheelAngle,
      float partialTick,
      PoseStack poseStack,
      MultiBufferSource bufferSource,
      int packedLight,
      int packedOverlay,
      boolean inContraption
   ) {
      VertexConsumer buffer = bufferSource.getBuffer(RenderType.cutoutMipped());
      BlockState air = Blocks.AIR.defaultBlockState();
      UnifiedBogeyRenderer.Renderer renderer = (UnifiedBogeyRenderer.Renderer)this.renderers.get(inContraption);
      Matrix4f pose = poseStack.last().pose();

      for (RenderedElement element : renderer.allElements) {
         element.setTransform(pose);
      }

      renderer.display.update(bogeyData, wheelAngle);
      PoseStack ms = new PoseStack();

      for (RenderedElement.Single element : renderer.singleElements) {
         Matrix4f mat = element.element().pose;
         ms.last().pose().set(mat);
         ms.last().normal().set(mat);
         CachedBuffers.partial(element.model(), air).light(packedLight).overlay(packedOverlay).renderInto(ms, buffer);
      }

      for (RenderedElement.Multiple elements : renderer.multipleElements) {
         SuperByteBuffer sbb = CachedBuffers.partial(elements.model(), air);

         for (RenderedElement element : elements.elements()) {
            Matrix4f mat = element.pose;
            ms.last().pose().set(mat);
            ms.last().normal().set(mat);
            sbb.light(packedLight).overlay(packedOverlay).renderInto(ms, buffer);
         }
      }

      for (RenderedElement.Scrolling element : renderer.scrollingElements) {
         Matrix4f mat = element.element.pose;
         ms.last().pose().set(mat);
         ms.last().normal().set(mat);
         float spriteSize = element.entry.getTarget().getV1() - element.entry.getTarget().getV0();
         float scrollV = element.shiftV;
         scrollV -= Mth.floor(scrollV);
         scrollV = scrollV * spriteSize * 0.5F;
         CachedBuffers.partial(element.model, air).light(packedLight).overlay(packedOverlay).shiftUVScrolling(element.entry, scrollV).renderInto(ms, buffer);
      }

      if (this.customRenderer != null) {
         this.customRenderer.render(bogeyData, wheelAngle, partialTick, poseStack, bufferSource, packedLight, packedOverlay, inContraption);
      }
   }

   private record Renderer(
      BogeyDisplay display,
      List<RenderedElement.Single> singleElements,
      List<RenderedElement.Multiple> multipleElements,
      List<RenderedElement.Scrolling> scrollingElements,
      List<RenderedElement> allElements
   ) {
      private static UnifiedBogeyRenderer.Renderer create(BogeyDisplay.Factory factory, boolean inContraption) {
         ArrayList<RenderedElement.Single> singleElements = new ArrayList<>();
         ArrayList<RenderedElement.Multiple> multipleElements = new ArrayList<>();
         ArrayList<RenderedElement.Scrolling> scrollingElements = new ArrayList<>();
         RenderedElementProvider prov = new RenderedElementProvider(singleElements, multipleElements, scrollingElements);
         BogeyDisplay display = factory.create(prov, inContraption);
         prov.freeze();
         List<RenderedElement> allElements = new ArrayList<>();
         singleElements.forEach(s -> allElements.add(s.element()));
         multipleElements.forEach(m -> Collections.addAll(allElements, m.elements()));
         scrollingElements.forEach(s -> allElements.add(s.element));
         return new UnifiedBogeyRenderer.Renderer(display, singleElements, multipleElements, scrollingElements, allElements);
      }
   }
}
