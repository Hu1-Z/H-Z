package com.concorddeco.client.guide;

import com.concorddeco.block.entity.AnimatedBlockEntity;
import com.concorddeco.camonet.DrapedNet;
import com.concorddeco.client.PaintedBlocks;
import com.concorddeco.client.camonet.CamoNetClient;
import com.concorddeco.client.clutter.ClutterRenderer;
import com.concorddeco.client.dugout.DugoutClient;
import com.concorddeco.client.dugout.DugoutMesher;
import com.concorddeco.client.wire.WireRenderer;
import com.concorddeco.clutter.Decal;
import com.concorddeco.dugout.DugoutLayout;
import com.concorddeco.dugout.Lining;
import com.concorddeco.init.DecoBlock;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.logging.LogUtils;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.BiConsumer;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.slf4j.Logger;

final class GuideScene {
   static final int FOREVER = 536870911;
   final Component title;
   final List<GuideScene.Element> elements;
   final int duration;
   final AABB bounds;
   final List<Integer> keyframes;

   private GuideScene(Component title, List<GuideScene.Element> elements, int duration, AABB bounds) {
      this.title = title;
      this.elements = List.copyOf(elements);
      this.duration = duration;
      this.bounds = bounds;
      this.keyframes = elements.stream().filter(e -> e instanceof GuideScene.Callout).map(e -> e.start).distinct().toList();
   }

   static GuideScene.Builder builder(Component title) {
      return new GuideScene.Builder(title);
   }

   static final class ActionBar extends GuideScene.Element {
      final Component text;

      ActionBar(Component text) {
         this.text = text;
      }

      @Override
      int exit() {
         return 10;
      }

      @Override
      void render2D(GuideScene.Frame frame) {
         float t = frame.time;
         if (this.shown(t)) {
            float alpha = this.in(t, 6.0F) * this.out(t);
            int width = frame.font.width(this.text);
            int x = (frame.left + frame.right) / 2 - width / 2;
            int y = frame.bottom - 20;
            frame.graphics.fill(x - 6, y - 4, x + width + 6, y + 12, GuideDraw.fade(-1879048192, alpha));
            GuideDraw.text(frame.graphics, frame.font, this.text, x, y, -1, alpha);
         }
      }
   }

   static final class Blocks extends GuideScene.Element {
      private static final Logger LOGGER = LogUtils.getLogger();
      final List<BlockState> states = new ArrayList<>();
      final List<Vec3> offsets = new ArrayList<>();
      final Vec3 origin;
      @Nullable
      private AnimatedBlockEntity entity;
      private boolean entityFailed;
      float dropHeight = 1.4F;
      float appear = 9.0F;
      int leave = 6;
      @Nullable
      Function<Float, Float> headTurn;
      @Nullable
      Function<Float, BlockState> stateAt;
      @Nullable
      BiConsumer<AnimatedBlockEntity, Float> entityAt;

      private Blocks(Vec3 origin) {
         this.origin = origin;
      }

      static GuideScene.Blocks of(BlockState state, Vec3 origin) {
         GuideScene.Blocks blocks = new GuideScene.Blocks(origin);
         blocks.states.add(state);
         blocks.offsets.add(Vec3.ZERO);
         return blocks;
      }

      static GuideScene.Blocks empty(Vec3 origin) {
         return new GuideScene.Blocks(origin);
      }

      static GuideScene.Blocks animated(DecoBlock definition, BlockState state, Vec3 origin) {
         GuideScene.Blocks blocks = new GuideScene.Blocks(origin);
         blocks.entity = new PreviewEntity(definition, state);
         return blocks;
      }

      static GuideScene.Blocks ownEntity(DecoBlock definition, BlockState state, Vec3 origin) {
         GuideScene.Blocks blocks = new GuideScene.Blocks(origin);
         blocks.entity = definition.newAnimatedEntity(BlockPos.ZERO, state);
         return blocks;
      }

      GuideScene.Blocks add(BlockState state, Vec3 offset) {
         this.states.add(state);
         this.offsets.add(offset);
         return this;
      }

      GuideScene.Blocks replacing(GuideScene.Blocks old, int tick) {
         old.until(tick);
         old.leave = 0;
         this.dropHeight = 0.0F;
         return this.from(tick);
      }

      @Override
      int exit() {
         return this.leave;
      }

      @Override
      Vec3 position() {
         return this.origin.add(0.5, 0.5, 0.5);
      }

      @Override
      void render3D(GuideScene.Frame frame, PoseStack pose, MultiBufferSource buffers) {
         float t = frame.time;
         if (this.shown(t)) {
            float drop = 1.0F - GuideDraw.easeOut(this.in(t, this.appear));
            float size = GuideDraw.easeOut(this.out(t));
            if (!(size <= 0.01F)) {
               pose.pushPose();
               pose.translate(this.origin.x, this.origin.y + drop * this.dropHeight, this.origin.z);
               pose.translate(0.5, 0.0, 0.5);
               pose.scale(size, size, size);
               pose.translate(-0.5, 0.0, -0.5);

               for (int i = 0; i < this.states.size(); i++) {
                  Vec3 offset = this.offsets.get(i);
                  pose.pushPose();
                  pose.translate(offset.x, offset.y, offset.z);
                  PaintedBlocks.renderSingleBlock(this.states.get(i), pose, buffers, 15728880, OverlayTexture.NO_OVERLAY);
                  pose.popPose();
               }

               if (this.entity != null && !this.entityFailed) {
                  if (this.entity instanceof PreviewEntity preview) {
                     preview.headTurn = this.headTurn == null ? Float.NaN : this.headTurn.apply(t);
                  }

                  if (this.stateAt != null) {
                     this.entity.setBlockState(this.stateAt.apply(t));
                  }

                  if (this.entityAt != null) {
                     this.entityAt.accept(this.entity, t);
                  }

                  try {
                     Minecraft.getInstance().getBlockEntityRenderDispatcher().renderItem(this.entity, pose, buffers, 15728880, OverlayTexture.NO_OVERLAY);
                  } catch (RuntimeException e) {
                     LOGGER.warn("Could not draw {} in a guide scene", this.entity.definition().name(), e);
                     this.entityFailed = true;
                  }
               }

               pose.popPose();
            }
         }
      }
   }

   static final class Builder {
      private final Component title;
      private final List<GuideScene.Element> elements = new ArrayList<>();
      private int cursor;
      @Nullable
      private AABB bounds;

      private Builder(Component title) {
         this.title = title;
      }

      int now() {
         return this.cursor;
      }

      GuideScene.Builder wait(int ticks) {
         this.cursor += ticks;
         return this;
      }

      <E extends GuideScene.Element> E add(E element) {
         this.elements.add(element);
         return element;
      }

      GuideScene.Builder frame(AABB box) {
         this.bounds = this.bounds == null ? box : this.bounds.minmax(box);
         return this;
      }

      GuideScene.Builder plate(int minX, int minZ, int width, int depth) {
         this.add(new GuideScene.Plate(minX, minZ, width, depth).from(this.cursor));
         this.frame(new AABB(minX, 0.0, minZ, minX + width, 0.0, minZ + depth));
         this.cursor += 14;
         return this;
      }

      GuideScene build() {
         int end = this.cursor;

         for (GuideScene.Element element : this.elements) {
            end = Math.max(end, element.lastTick());
         }

         AABB box = this.bounds == null ? new AABB(-1.0, 0.0, -1.0, 2.0, 1.0, 2.0) : this.bounds;
         return new GuideScene(this.title, this.elements, end + 30, box);
      }
   }

   static final class Callout extends GuideScene.Element {
      final Component text;
      @Nullable
      final Vec3 anchor;
      final int color;
      float alpha;
      float slide;

      Callout(Component text, @Nullable Vec3 anchor, int color) {
         this.text = text;
         this.anchor = anchor;
         this.color = color;
      }

      @Override
      int exit() {
         return 8;
      }

      @Override
      void render2D(GuideScene.Frame frame) {
         if (this.shown(frame.time)) {
            this.slide = GuideDraw.easeOut(this.in(frame.time, 10.0F));
            this.alpha = this.slide * this.out(frame.time);
            frame.callouts.add(this);
         }
      }
   }

   static final class Clutter extends GuideScene.Element {
      final List<Decal> decals;
      private final float[] delays;
      float spread = 50.0F;
      Function<Decal, Vec3> shift = decal -> Vec3.ZERO;

      Clutter(List<Decal> decals, long seed) {
         this.decals = List.copyOf(decals);
         this.delays = new float[decals.size()];
         Random random = new Random(seed);

         for (int i = 0; i < this.delays.length; i++) {
            this.delays[i] = random.nextFloat();
         }
      }

      @Override
      int exit() {
         return 10;
      }

      @Override
      void render3D(GuideScene.Frame frame, PoseStack pose, MultiBufferSource buffers) {
         float t = frame.time;
         if (this.shown(t)) {
            float out = this.out(t);

            for (RenderType type : new RenderType[]{ClutterRenderer.STAINS, ClutterRenderer.WEBS}) {
               VertexConsumer consumer = buffers.getBuffer(type);

               for (int i = 0; i < this.decals.size(); i++) {
                  Decal decal = this.decals.get(i);
                  if (ClutterRenderer.type(decal) == type) {
                     float fade = GuideDraw.clamp01((t - this.start - this.delays[i] * this.spread) / 6.0F) * out;
                     if (fade > 0.01F) {
                        Vec3 shift = this.shift.apply(decal);
                        ClutterRenderer.emit(
                           consumer,
                           pose,
                           decal,
                           decal.anchor().getX() + shift.x,
                           decal.anchor().getY() + shift.y,
                           decal.anchor().getZ() + shift.z,
                           15728880,
                           fade
                        );
                     }
                  }
               }
            }
         }
      }
   }

   static final class Dimension extends GuideScene.Element {
      final Vec3 from;
      final Vec3 to;
      final Vec3 offset;
      final Component label;

      Dimension(Vec3 from, Vec3 to, Vec3 offset, Component label) {
         this.from = from;
         this.to = to;
         this.offset = offset;
         this.label = label;
      }

      @Override
      void render2D(GuideScene.Frame frame) {
         float t = frame.time;
         if (this.shown(t)) {
            float alpha = this.in(t, 6.0F) * this.out(t);
            float grow = GuideDraw.easeInOut(this.in(t, 12.0F));
            GuideDraw.dimension(
               frame.graphics,
               frame.font,
               frame.project(this.from),
               frame.project(this.to),
               frame.project(this.from.add(this.offset)),
               frame.project(this.to.add(this.offset)),
               this.label,
               grow,
               alpha
            );
         }
      }
   }

   static final class Dugout extends GuideScene.Element {
      final List<Lining> linings;
      private final DugoutLayout.View view;
      private final float[] delays;
      float spread = 36.0F;
      @Nullable
      private List<List<GuideScene.Dugout.Quad>> built;

      Dugout(List<Lining> linings, DugoutLayout.View view, long seed) {
         this.linings = List.copyOf(linings);
         this.view = view;
         this.delays = new float[linings.size()];
         Random random = new Random(seed);

         for (int i = 0; i < this.delays.length; i++) {
            this.delays[i] = random.nextFloat();
         }
      }

      @Override
      int exit() {
         return 12;
      }

      private List<List<GuideScene.Dugout.Quad>> built() {
         if (this.built == null) {
            DugoutMesher.Sprites sprites = DugoutClient.sprites();
            List<List<GuideScene.Dugout.Quad>> built = new ArrayList<>();

            for (Lining lining : this.linings) {
               List<GuideScene.Dugout.Quad> quads = new ArrayList<>();
               DugoutMesher.mesh(
                  lining,
                  this.view,
                  sprites,
                  BlockPos.ZERO,
                  (xyz, uv, nx, ny, nz, rgb, light) -> quads.add(new GuideScene.Dugout.Quad(xyz, uv, nx, ny, nz, rgb))
               );
               built.add(quads);
            }

            this.built = built;
         }

         return this.built;
      }

      @Override
      void render3D(GuideScene.Frame frame, PoseStack pose, MultiBufferSource buffers) {
         float t = frame.time;
         if (this.shown(t)) {
            float out = this.out(t);
            Matrix4f matrix = pose.last().pose();
            Pose normals = pose.last();
            VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutout(InventoryMenu.BLOCK_ATLAS));
            List<List<GuideScene.Dugout.Quad>> built = this.built();

            for (int i = 0; i < built.size(); i++) {
               if (!(t - this.start < this.delays[i] * this.spread) && !(out <= this.delays[i])) {
                  for (GuideScene.Dugout.Quad quad : built.get(i)) {
                     for (int k = 0; k < 4; k++) {
                        int colour = quad.rgb[k];
                        consumer.addVertex(matrix, quad.xyz[k * 3], quad.xyz[k * 3 + 1], quad.xyz[k * 3 + 2])
                           .setColor(colour >> 16 & 0xFF, colour >> 8 & 0xFF, colour & 0xFF, 255)
                           .setUv(quad.uv[k * 2], quad.uv[k * 2 + 1])
                           .setOverlay(OverlayTexture.NO_OVERLAY)
                           .setLight(15728880)
                           .setNormal(normals, quad.nx, quad.ny, quad.nz);
                     }
                  }
               }
            }
         }
      }

      private record Quad(float[] xyz, float[] uv, float nx, float ny, float nz, int[] rgb) {
      }
   }

   abstract static class Element {
      int start;
      int end = 536870911;

      <E extends GuideScene.Element> E from(int tick) {
         this.start = tick;
         return (E)this;
      }

      <E extends GuideScene.Element> E until(int tick) {
         this.end = tick;
         return (E)this;
      }

      <E extends GuideScene.Element> E lasting(int ticks) {
         this.end = this.start + ticks;
         return (E)this;
      }

      int exit() {
         return 6;
      }

      boolean shown(float time) {
         return time >= this.start && time < this.end + this.exit();
      }

      float in(float time, float ticks) {
         return GuideDraw.clamp01((time - this.start) / ticks);
      }

      float out(float time) {
         return this.end >= 536870911 ? 1.0F : 1.0F - GuideDraw.clamp01((time - this.end) / this.exit());
      }

      int lastTick() {
         return this.end >= 536870911 ? this.start : this.end + this.exit();
      }

      @Nullable
      Vec3 position() {
         return null;
      }

      void renderUnder(GuideScene.Frame frame) {
      }

      void render3D(GuideScene.Frame frame, PoseStack pose, MultiBufferSource buffers) {
      }

      void render2D(GuideScene.Frame frame) {
      }
   }

   static final class FloatingItem extends GuideScene.Element {
      final ItemStack stack;
      final Vec3 position;
      final float size;
      boolean spin = true;
      float facing;

      FloatingItem(ItemStack stack, Vec3 position, float size) {
         this.stack = stack;
         this.position = position;
         this.size = size;
      }

      @Override
      Vec3 position() {
         return this.position;
      }

      @Override
      void render3D(GuideScene.Frame frame, PoseStack pose, MultiBufferSource buffers) {
         float t = frame.time;
         if (this.shown(t)) {
            float scale = this.size * GuideDraw.easeOutBack(this.in(t, 10.0F)) * GuideDraw.easeOut(this.out(t));
            if (!(scale <= 0.01F)) {
               pose.pushPose();
               pose.translate(this.position.x, this.position.y + Mth.sin(t * 0.12F) * 0.05F, this.position.z);
               pose.mulPose(Axis.YP.rotationDegrees(this.spin ? t * 3.0F : this.facing));
               pose.scale(scale, scale, scale);
               Minecraft.getInstance()
                  .getItemRenderer()
                  .renderStatic(this.stack, ItemDisplayContext.FIXED, 15728880, OverlayTexture.NO_OVERLAY, pose, buffers, Minecraft.getInstance().level, 0);
               pose.popPose();
            }
         }
      }
   }

   static final class FloatingText extends GuideScene.Element {
      final Component text;
      final Vec3 anchor;
      final int color;
      float rise = 0.8F;

      FloatingText(Component text, Vec3 anchor, int color) {
         this.text = text;
         this.anchor = anchor;
         this.color = color;
      }

      @Override
      void render2D(GuideScene.Frame frame) {
         float t = frame.time;
         if (this.shown(t)) {
            float progress = this.end >= 536870911 ? 0.0F : GuideDraw.clamp01((t - this.start) / (this.end - this.start));
            Vector3f point = frame.project(this.anchor.add(0.0, progress * this.rise, 0.0));
            float alpha = this.in(t, 5.0F) * this.out(t);
            PoseStack pose = frame.graphics.pose();
            pose.pushPose();
            pose.translate(point.x, point.y, 0.0F);
            pose.scale(1.5F, 1.5F, 1.0F);
            int width = frame.font.width(this.text);
            GuideDraw.text(frame.graphics, frame.font, this.text, -width / 2, -4, this.color, alpha);
            pose.popPose();
         }
      }
   }

   static final class Frame {
      final GuiGraphics graphics;
      final Font font;
      final float time;
      final Matrix4f view;
      final float pixelsPerBlock;
      final int left;
      final int top;
      final int right;
      final int bottom;
      final List<GuideScene.Callout> callouts = new ArrayList<>();
      int popupWidth = 200;
      List<GuideScene.Element> elements = List.of();

      Frame(GuiGraphics graphics, Font font, float time, Matrix4f view, float pixelsPerBlock, int left, int top, int right, int bottom) {
         this.graphics = graphics;
         this.font = font;
         this.time = time;
         this.view = view;
         this.pixelsPerBlock = pixelsPerBlock;
         this.left = left;
         this.top = top;
         this.right = right;
         this.bottom = bottom;
      }

      Vector3f project(Vec3 point) {
         return this.view.transformPosition((float)point.x, (float)point.y, (float)point.z, new Vector3f());
      }
   }

   static final class Input extends GuideScene.Element {
      final Vec3 anchor;
      final GuideScene.Input.Kind kind;
      final ItemStack held;

      Input(Vec3 anchor, GuideScene.Input.Kind kind, ItemStack held) {
         this.anchor = anchor;
         this.kind = kind;
         this.held = held;
      }

      @Override
      void render2D(GuideScene.Frame frame) {
         float t = frame.time;
         if (this.shown(t)) {
            GuiGraphics g = frame.graphics;
            float alpha = this.in(t, 6.0F) * this.out(t);
            Vector3f point = frame.project(this.anchor);
            float age = t - this.start;
            float cycle = (age - 8.0F) % 30.0F;
            boolean holding = (this.kind == GuideScene.Input.Kind.HOLD_RIGHT || this.kind == GuideScene.Input.Kind.HOLD_LEFT) && age > 8.0F;
            float press = holding ? 1.0F : (age < 8.0F ? 0.0F : (cycle < 6.0F ? 1.0F - cycle / 6.0F : 0.0F));
            if (age > 8.0F && this.kind != GuideScene.Input.Kind.SCROLL) {
               float ripple = GuideDraw.clamp01(cycle / 14.0F);
               GuideDraw.ring(g, point.x, point.y, 3.0F + ripple * 12.0F, 1.0F, GuideDraw.fade(-7275, alpha * (1.0F - ripple)));
            }

            GuideDraw.ring(g, point.x, point.y, 2.5F, 1.0F, GuideDraw.fade(-854017, alpha));
            int x = Math.round(point.x) + 16;
            int y = Math.round(point.y) - 40 + Math.round((1.0F - GuideDraw.easeOut(this.in(t, 8.0F))) * 8.0F);
            GuideDraw.line(g, point.x, point.y, x - 3, y + 24, 1.0F, GuideDraw.fade(-854017, alpha * 0.7F));
            int width = 21 + (this.held.isEmpty() ? 0 : 20) + (this.kind == GuideScene.Input.Kind.SHIFT_RIGHT_CLICK ? frame.font.width("Shift") + 12 : 0);
            g.fill(x - 3, y - 3, x + width - 3, y + 24, GuideDraw.fade(-367904151, alpha));
            GuideDraw.frame(g, x - 3, y - 3, x + width - 3, y + 24, GuideDraw.fade(-655953665, alpha));
            GuideDraw.cornerMarks(g, x - 3, y - 3, x + width - 3, y + 24, GuideDraw.fade(-854017, alpha * 0.5F));
            int cx = x;
            if (this.kind == GuideScene.Input.Kind.SHIFT_RIGHT_CLICK) {
               GuideDraw.keyCap(g, frame.font, "Shift", cx, y + 4, age > 6.0F, alpha);
               cx += frame.font.width("Shift") + 12;
            }
            int button = switch (this.kind) {
               case LEFT_CLICK, HOLD_LEFT -> 0;
               case SCROLL -> -1;
               default -> 1;
            };
            int wheel = this.kind == GuideScene.Input.Kind.SCROLL ? (Mth.sin(age * 0.35F) > 0.0F ? 1 : -1) : 0;
            GuideDraw.mouse(g, cx, y + 1, button, press, wheel, alpha);
            cx += 18;
            if (!this.held.isEmpty() && alpha > 0.3F) {
               g.renderItem(this.held, cx, y + 3);
            }
         }
      }

      enum Kind {
         RIGHT_CLICK,
         SHIFT_RIGHT_CLICK,
         HOLD_RIGHT,
         LEFT_CLICK,
         HOLD_LEFT,
         SCROLL;
      }
   }

   static final class Marker extends GuideScene.Element {
      final Component label;
      final Vec3 anchor;
      final int color;

      Marker(Component label, Vec3 anchor, int color) {
         this.label = label;
         this.anchor = anchor;
         this.color = color;
      }

      @Override
      void render2D(GuideScene.Frame frame) {
         float t = frame.time;
         if (this.shown(t)) {
            float alpha = this.in(t, 6.0F) * this.out(t);
            Vector3f point = frame.project(this.anchor);
            int x = Math.round(point.x);
            int y = Math.round(point.y);
            float bounce = (1.0F - GuideDraw.easeOutBack(this.in(t, 10.0F))) * 10.0F;
            int top = y - 24 - Math.round(bounce);
            GuideDraw.line(frame.graphics, x, y, x, top + 12, 1.0F, GuideDraw.fade(this.color, alpha));
            GuideDraw.ring(frame.graphics, x, y, 3.0F + 1.5F * Mth.sin(t * 0.3F), 1.0F, GuideDraw.fade(this.color, alpha));
            int width = frame.font.width(this.label) + 8;
            frame.graphics.fill(x - width / 2, top, x + width / 2, top + 12, GuideDraw.fade(-367904151, alpha));
            GuideDraw.frame(frame.graphics, x - width / 2, top, x + width / 2, top + 12, GuideDraw.fade(this.color, alpha));
            GuideDraw.text(frame.graphics, frame.font, this.label, x - width / 2 + 4, top + 2, this.color, alpha);
         }
      }
   }

   static final class Net extends GuideScene.Element {
      final DrapedNet net;

      Net(DrapedNet net) {
         this.net = net;
      }

      @Override
      void render3D(GuideScene.Frame frame, PoseStack pose, MultiBufferSource buffers) {
         if (this.shown(frame.time) && this.out(frame.time) > 0.5F) {
            CamoNetClient.renderInGuide(this.net, pose, buffers);
         }
      }
   }

   static final class Outline extends GuideScene.Element {
      final AABB box;
      final int color;
      boolean pulse = true;

      Outline(AABB box, int color) {
         this.box = box;
         this.color = color;
      }

      @Override
      void render2D(GuideScene.Frame frame) {
         float t = frame.time;
         if (this.shown(t)) {
            float alpha = this.in(t, 6.0F) * this.out(t) * (this.pulse ? 0.75F + 0.25F * Mth.sin(t * 0.25F) : 1.0F);
            Vector3f[] c = new Vector3f[8];

            for (int i = 0; i < 8; i++) {
               c[i] = frame.project(
                  new Vec3(
                     (i & 1) == 0 ? this.box.minX : this.box.maxX, (i & 2) == 0 ? this.box.minY : this.box.maxY, (i & 4) == 0 ? this.box.minZ : this.box.maxZ
                  )
               );
            }

            int[][] edges = new int[][]{{0, 1}, {2, 3}, {4, 5}, {6, 7}, {0, 2}, {1, 3}, {4, 6}, {5, 7}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};
            int color = GuideDraw.fade(this.color, alpha);

            for (int[] edge : edges) {
               GuideDraw.dashed(frame.graphics, c[edge[0]].x, c[edge[0]].y, c[edge[1]].x, c[edge[1]].y, 1.0F, 3.0F, 0.0F, color);
            }
         }
      }
   }

   @FunctionalInterface
   interface Painter {
      void paint(GuiGraphics var1, Font var2, int var3, int var4, float var5, float var6);
   }

   static final class Path extends GuideScene.Element {
      final List<Vec3> points;
      final int color;
      boolean head = true;
      boolean dashed = true;
      float grow = 14.0F;

      Path(int color, Vec3... points) {
         this.points = List.of(points);
         this.color = color;
      }

      @Override
      void render2D(GuideScene.Frame frame) {
         float t = frame.time;
         if (this.shown(t) && this.points.size() >= 2) {
            float alpha = this.in(t, 4.0F) * this.out(t);
            int color = GuideDraw.fade(this.color, alpha);
            List<Vector3f> screen = this.points.stream().map(frame::project).toList();
            float total = 0.0F;

            for (int i = 1; i < screen.size(); i++) {
               total += screen.get(i).distance((Vector3fc)screen.get(i - 1));
            }

            float left = total * GuideDraw.easeInOut(this.in(t, this.grow));
            float phase = -t * 1.5F;
            Vector3f last = screen.get(0);
            Vector3f before = last;

            for (int i = 1; i < screen.size() && left > 0.0F; i++) {
               Vector3f a = screen.get(i - 1);
               Vector3f b = screen.get(i);
               float length = a.distance(b);
               float part = Math.min(1.0F, left / Math.max(length, 0.001F));
               float x = Mth.lerp(part, a.x, b.x);
               float y = Mth.lerp(part, a.y, b.y);
               if (this.dashed) {
                  GuideDraw.dashed(frame.graphics, a.x, a.y, x, y, 1.5F, 5.0F, phase, color);
               } else {
                  GuideDraw.line(frame.graphics, a.x, a.y, x, y, 1.5F, color);
               }

               phase += length;
               left -= length;
               before = a;
               last = new Vector3f(x, y, 0.0F);
            }

            if (this.head) {
               GuideDraw.arrowHead(frame.graphics, before.x, before.y, last.x, last.y, 7.0F, color);
            }
         }
      }
   }

   static final class Plate extends GuideScene.Element {
      private static final double THICKNESS = 0.12;
      final int minX;
      final int minZ;
      final int width;
      final int depth;

      Plate(int minX, int minZ, int width, int depth) {
         this.minX = minX;
         this.minZ = minZ;
         this.width = width;
         this.depth = depth;
      }

      @Override
      void renderUnder(GuideScene.Frame frame) {
         float t = frame.time;
         if (this.shown(t)) {
            GuiGraphics g = frame.graphics;
            float grow = GuideDraw.easeOut(this.in(t, 14.0F));
            float grid = GuideDraw.clamp01((t - this.start - 6.0F) / 10.0F);
            double cx = this.minX + this.width / 2.0;
            double cz = this.minZ + this.depth / 2.0;
            double x1 = Mth.lerp(grow, cx, this.minX);
            double x2 = Mth.lerp(grow, cx, this.minX + this.width);
            double z1 = Mth.lerp(grow, cz, this.minZ);
            double z2 = Mth.lerp(grow, cz, this.minZ + this.depth);
            Vector3f[] top = new Vector3f[]{
               frame.project(new Vec3(x1, 0.0, z1)),
               frame.project(new Vec3(x2, 0.0, z1)),
               frame.project(new Vec3(x2, 0.0, z2)),
               frame.project(new Vec3(x1, 0.0, z2))
            };
            Vector3f[] bottom = new Vector3f[]{
               frame.project(new Vec3(x1, -0.12, z1)),
               frame.project(new Vec3(x2, -0.12, z1)),
               frame.project(new Vec3(x2, -0.12, z2)),
               frame.project(new Vec3(x1, -0.12, z2))
            };

            for (int i = 0; i < 4; i++) {
               int j = (i + 1) % 4;
               GuideDraw.polygon(g, new Vector3f[]{top[i], top[j], bottom[j], bottom[i]}, 570425344);
            }

            GuideDraw.polygon(g, top, 486539263);
            int faint = GuideDraw.fade(1358954495, grid);

            for (int x = this.minX + 1; x < this.minX + this.width; x++) {
               if (x > x1 && x < x2) {
                  Vector3f a = frame.project(new Vec3(x, 0.0, z1));
                  Vector3f b = frame.project(new Vec3(x, 0.0, z2));
                  GuideDraw.line(g, a.x, a.y, b.x, b.y, 1.0F, faint);
               }
            }

            for (int z = this.minZ + 1; z < this.minZ + this.depth; z++) {
               if (z > z1 && z < z2) {
                  Vector3f a = frame.project(new Vec3(x1, 0.0, z));
                  Vector3f b = frame.project(new Vec3(x2, 0.0, z));
                  GuideDraw.line(g, a.x, a.y, b.x, b.y, 1.0F, faint);
               }
            }

            int ink = GuideDraw.fade(-854017, 0.9F);
            int soft = GuideDraw.fade(-854017, 0.35F);

            for (int i = 0; i < 4; i++) {
               int j = (i + 1) % 4;
               GuideDraw.line(g, top[i].x, top[i].y, top[j].x, top[j].y, 1.5F, ink);
               GuideDraw.line(g, bottom[i].x, bottom[i].y, bottom[j].x, bottom[j].y, 1.0F, soft);
               GuideDraw.line(g, top[i].x, top[i].y, bottom[i].x, bottom[i].y, 1.0F, soft);
            }
         }
      }
   }

   static class Popup extends GuideScene.Element {
      @Nullable
      final Vec3 anchor;
      final Component title;
      final ItemStack icon;
      final int width;
      final int height;
      @Nullable
      final GuideScene.Painter painter;
      int accent = -854017;

      Popup(@Nullable Vec3 anchor, Component title, ItemStack icon, int width, int height, @Nullable GuideScene.Painter painter) {
         this.anchor = anchor;
         this.title = title;
         this.icon = icon;
         this.width = width;
         this.height = height;
         this.painter = painter;
      }

      int boxWidth() {
         int title = Minecraft.getInstance().font.width(this.title) + (this.icon.isEmpty() ? 16 : 32);
         return Math.max(this.width + 12, title);
      }

      int boxHeight() {
         return this.height + 28;
      }

      float openness(float time) {
         if (time < this.start) {
            return 0.0F;
         }

         float closing = this.end >= 536870911 ? 1.0F : 1.0F - GuideDraw.clamp01((time - this.end) / 12.0F);
         return GuideDraw.easeInOut(this.in(time, 12.0F)) * GuideDraw.easeInOut(closing);
      }

      float fit(GuideScene.Frame frame) {
         return Math.min(1.0F, Math.min((frame.bottom - frame.top - 12.0F) / this.boxHeight(), (float)frame.popupWidth / this.boxWidth()));
      }

      void paint(GuideScene.Frame frame, int x, int y, float age, float alpha) {
         if (this.painter != null) {
            this.painter.paint(frame.graphics, frame.font, x, y, age, alpha);
         }
      }

      @Override
      void render2D(GuideScene.Frame frame) {
         float t = frame.time;
         if (this.shown(t)) {
            GuiGraphics g = frame.graphics;
            float pop = GuideDraw.easeOutBack(this.in(t, 9.0F));
            float alpha = GuideDraw.clamp01(this.in(t, 5.0F)) * this.out(t);
            int boxWidth = this.boxWidth();
            int boxHeight = this.boxHeight();
            float fit = this.fit(frame);
            float x = frame.left + 10.0F;
            float y = (frame.top + frame.bottom) / 2.0F - boxHeight * fit / 2.0F;
            if (this.anchor != null) {
               Vector3f point = frame.project(this.anchor);
               float fromX = x + boxWidth * fit;
               float fromY = y + boxHeight * fit / 2.0F;
               GuideDraw.line(g, fromX, fromY, point.x, point.y, 1.0F, GuideDraw.fade(this.accent, alpha * 0.6F));
               GuideDraw.ring(g, point.x, point.y, 2.5F, 1.0F, GuideDraw.fade(this.accent, alpha));
            }

            PoseStack pose = g.pose();
            pose.pushPose();
            pose.translate(x, y, 0.0F);
            pose.scale(fit, fit, 1.0F);
            float grow = 0.85F + 0.15F * pop;
            pose.translate(boxWidth / 2.0F, boxHeight / 2.0F, 0.0F);
            pose.scale(grow, grow, 1.0F);
            pose.translate(-boxWidth / 2.0F, -boxHeight / 2.0F, 0.0F);
            g.fill(2, 2, boxWidth + 2, boxHeight + 2, GuideDraw.fade(1073741824, alpha));
            GuideDraw.panel(g, 0, 0, boxWidth, boxHeight, this.accent, alpha);
            g.fill(3, 19, boxWidth - 1, 20, GuideDraw.fade(1627389951, alpha));
            if (!this.icon.isEmpty() && alpha > 0.4F) {
               pose.pushPose();
               pose.translate(5.0F, 2.0F, 0.0F);
               pose.scale(0.9F, 0.9F, 1.0F);
               g.renderItem(this.icon, 0, 0);
               pose.popPose();
            }

            GuideDraw.text(g, frame.font, this.title, this.icon.isEmpty() ? 8 : 24, 6, -854017, alpha);
            this.paint(frame, 6, 23, t - this.start, alpha);
            pose.popPose();
         }
      }
   }

   static final class Scope extends GuideScene.Popup {
      static final int MONOCULAR_SIZE = 104;
      static final int READOUT_WIDTH = 82;
      static final int BINOCULAR_WIDTH = 168;
      static final int BINOCULAR_HEIGHT = 92;
      static final double RANGE_SCALE = 40.0;
      final GuideScene.Scope.Optic optic;
      final Vec3 eye;
      final Function<Float, Float> bearing;
      Function<Float, Float> magnification = time -> 4.0F;
      Function<Float, List<Component>> readouts = time -> List.of();
      float field = 12.0F;
      float pitch = 4.0F;
      double lookHeight = Double.NaN;

      Scope(GuideScene.Scope.Optic optic, @Nullable Vec3 anchor, Component title, ItemStack icon, Vec3 eye, Function<Float, Float> bearing) {
         super(anchor, title, icon, optic == GuideScene.Scope.Optic.MONOCULAR ? 186 : 168, optic == GuideScene.Scope.Optic.MONOCULAR ? 104 : 106, null);
         this.optic = optic;
         this.eye = eye;
         this.bearing = bearing;
      }

      @Override
      void paint(GuideScene.Frame frame, int x, int y, float age, float alpha) {
         GuiGraphics g = frame.graphics;
         int viewWidth = this.optic == GuideScene.Scope.Optic.MONOCULAR ? 104 : 168;
         int viewHeight = this.optic == GuideScene.Scope.Optic.MONOCULAR ? 104 : 92;
         float time = frame.time;
         float bearing = this.bearing.apply(time);
         float power = this.magnification.apply(time);
         g.fillGradient(x, y, x + viewWidth, y + viewHeight, GuideDraw.fade(-7359271, alpha), GuideDraw.fade(-2759698, alpha));
         PoseStack pose = g.pose();
         Matrix4f screen = pose.last().pose();
         Vector3f corner1 = screen.transformPosition(x, y, 0.0F, new Vector3f());
         Vector3f corner2 = screen.transformPosition(x + viewWidth, y + viewHeight, 0.0F, new Vector3f());
         g.enableScissor(Math.round(corner1.x), Math.round(corner1.y), Math.round(corner2.x), Math.round(corner2.y));
         double yaw = Math.toRadians(bearing);
         Vec3 forward = new Vec3(Math.sin(yaw), 0.0, -Math.cos(yaw));
         Vec3 look = this.eye.add(forward.scale(6.0));
         if (!Double.isNaN(this.lookHeight)) {
            look = new Vec3(look.x, this.lookHeight, look.z);
         }

         float pixels = viewWidth / (this.field / power);
         Matrix4f view = new Matrix4f()
            .translate(x + viewWidth / 2.0F, y + viewHeight / 2.0F, 5000.0F)
            .scale(pixels, -pixels, pixels)
            .rotateX((float)Math.toRadians(this.pitch))
            .rotateY((float)yaw)
            .translate((float)(-look.x), (float)(-look.y), (float)(-look.z));
         Vector3f[] ground = new Vector3f[4];
         double far = 60.0;
         double[][] spots = new double[][]{{-far, -far}, {far, -far}, {far, far}, {-far, far}};

         for (int i = 0; i < 4; i++) {
            ground[i] = view.transformPosition((float)(this.eye.x + spots[i][0]), 0.0F, (float)(this.eye.z + spots[i][1]), new Vector3f());
         }

         GuideDraw.polygon(g, ground, GuideDraw.fade(-9532580, alpha));
         if (alpha > 0.4F) {
            pose.pushPose();
            pose.translate(x + viewWidth / 2.0F, y + viewHeight / 2.0F, 5000.0F);
            pose.scale(pixels, -pixels, pixels);
            pose.mulPose(Axis.XP.rotationDegrees(this.pitch));
            pose.mulPose(Axis.YP.rotation((float)yaw));
            pose.translate(-look.x, -look.y, -look.z);
            Lighting.setupFor3DItems();

            for (GuideScene.Element element : frame.elements) {
               Vec3 position = element.position();
               if (position != null && position.subtract(this.eye).dot(forward) > 1.0) {
                  element.render3D(frame, pose, g.bufferSource());
               }
            }

            g.flush();
            pose.popPose();
            RenderSystem.clear(256, Minecraft.ON_OSX);
         }

         g.disableScissor();
         if (this.optic == GuideScene.Scope.Optic.MONOCULAR) {
            this.monocular(frame, x, y, viewWidth, bearing, alpha);
            List<Component> lines = this.readouts.apply(time);

            for (int i = 0; i < lines.size(); i++) {
               GuideDraw.text(g, frame.font, lines.get(i), x + viewWidth + 7, y + 4 + i * 12, i % 2 == 0 ? -5256986 : -854017, alpha);
            }
         } else {
            this.binocular(frame, x, y, viewWidth, viewHeight, bearing, power, alpha);
            List<Component> lines = this.readouts.apply(time);
            int lx = x;

            for (Component line : lines) {
               GuideDraw.text(g, frame.font, line, lx, y + viewHeight + 4, -854017, alpha);
               lx += frame.font.width(line) + 10;
            }
         }
      }

      private void monocular(GuideScene.Frame frame, int x, int y, int size, float bearing, float alpha) {
         GuiGraphics g = frame.graphics;
         int black = GuideDraw.fade(-16381683, alpha);
         int radius = size / 2 - 2;
         int cx = x + size / 2;
         int cy = y + size / 2;

         for (int row = y; row < y + size; row++) {
            int dy = row - cy;
            if (Math.abs(dy) > radius) {
               g.fill(x, row, x + size, row + 1, black);
            } else {
               int half = (int)Math.sqrt(radius * radius - dy * dy);
               g.fill(x, row, cx - half, row + 1, black);
               g.fill(cx + half + 1, row, x + size, row + 1, black);
            }
         }

         int ink = GuideDraw.fade(-535817192, alpha);
         g.fill(x + 8, cy, cx - 4, cy + 1, ink);
         g.fill(cx + 5, cy, x + size - 8, cy + 1, ink);
         g.fill(cx, cy + 5, cx + 1, y + size - 8, ink);
         g.fill(cx, y + 24, cx + 1, cy - 4, ink);

         for (int i = -4; i <= 4; i++) {
            if (i != 0) {
               g.fill(cx + i * 9, cy - (i % 2 == 0 ? 3 : 1), cx + i * 9 + 1, cy + (i % 2 == 0 ? 4 : 2), ink);
            }
         }

         GuideDraw.ring(g, cx + 0.5F, cy + 0.5F, 4.0F, 1.0F, ink);
         g.fill(cx - 34, y + 9, cx + 35, y + 20, GuideDraw.fade(-1728053248, alpha));

         for (int mark = -40; mark <= 40; mark += 5) {
            float value = Mth.floor(bearing / 5.0F) * 5.0F + mark;
            float px = cx + (value - bearing) * 1.6F;
            if (!(Math.abs(px - cx) > 33.0F)) {
               boolean major = Math.floorMod((int)value, 15) == 0;
               g.fill(Math.round(px), y + 18 - (major ? 5 : 2), Math.round(px) + 1, y + 19, GuideDraw.fade(-1511176, alpha));
            }
         }

         g.fill(cx, y + 8, cx + 1, y + 21, GuideDraw.fade(-7275, alpha));
         GuideDraw.ring(g, cx + 0.5F, cy + 0.5F, radius, 1.5F, GuideDraw.fade(-16381683, alpha));
      }

      private void binocular(GuideScene.Frame frame, int x, int y, int width, int height, float bearing, float power, float alpha) {
         GuiGraphics g = frame.graphics;
         int black = GuideDraw.fade(-16381683, alpha);
         int radius = height / 2 - 3;
         int midY = y + height / 2;
         int left = x + width / 2 - radius + 12;
         int right = x + width / 2 + radius - 12;

         for (int row = y; row < y + height; row++) {
            int dy = row - midY;
            if (Math.abs(dy) > radius) {
               g.fill(x, row, x + width, row + 1, black);
            } else {
               int half = (int)Math.sqrt(radius * radius - dy * dy);
               g.fill(x, row, left - half, row + 1, black);
               if (right - half > left + half + 1) {
                  g.fill(left + half + 1, row, right - half, row + 1, black);
               }

               g.fill(right + half + 1, row, x + width, row + 1, black);
            }
         }

         int ink = GuideDraw.fade(-804252648, alpha);
         int cx = x + width / 2;
         g.fill(cx - 30, midY, cx + 31, midY + 1, ink);
         g.fill(cx, midY - 22, cx + 1, midY + 23, ink);

         for (int i = -3; i <= 3; i++) {
            if (i != 0) {
               g.fill(cx + i * 10, midY - 3, cx + i * 10 + 1, midY + 1, ink);
            }
         }

         for (int i = 1; i <= 3; i++) {
            g.fill(cx - 3, midY + i * 6, cx + 4, midY + i * 6 + 1, ink);
         }

         Component zoom = Component.literal("×" + Math.round(power));
         Component azimuth = Component.literal(Math.round(Mth.positiveModulo(bearing, 360.0F)) + "°");
         GuideDraw.text(g, frame.font, zoom, x + width - 6 - frame.font.width(zoom), y + height - 11, -7275, alpha);
         GuideDraw.text(g, frame.font, azimuth, x + 6, y + height - 11, -854017, alpha);
      }

      enum Optic {
         MONOCULAR,
         BINOCULAR;
      }
   }

   static final class Strand extends GuideScene.Element {
      final Vec3 from;
      final Vec3 to;
      final int pattern;
      float grow = 10.0F;

      Strand(Vec3 from, Vec3 to, int pattern) {
         this.from = from;
         this.to = to;
         this.pattern = pattern;
      }

      @Override
      int exit() {
         return 4;
      }

      @Override
      Vec3 position() {
         return this.from.add(this.to).scale(0.5);
      }

      @Override
      void render3D(GuideScene.Frame frame, PoseStack pose, MultiBufferSource buffers) {
         float t = frame.time;
         if (this.shown(t)) {
            float shown = GuideDraw.easeOut(this.in(t, this.grow)) * this.out(t);
            if (shown > 0.01F) {
               WireRenderer.strand(pose, buffers.getBuffer(WireRenderer.renderType(this.pattern)), this.from, this.to, point -> 15728880, shown);
            }
         }
      }
   }
}
