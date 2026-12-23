package com.concorddeco.client.handheld;

import com.concorddeco.block.HandheldDecoItem;
import com.concorddeco.client.anim.Wave;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import java.util.Map;
import java.util.WeakHashMap;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class HandheldItemRenderer extends BlockEntityWithoutLevelRenderer {
   private static final float SIGN_GRIP = 0.375F;
   private static final float SIGN_SCALE = 0.6F;
   private static final float SIGN_SCALE_FIRST_PERSON = 0.42F;
   private static final float CLOTH_TOP = 0.04F;
   private static final float CLOTH_ASPECT = 1.6315789F;
   private static final float FOLDED = 0.12F;
   private static final int PLEATS = 4;
   private static final float PLEAT_SOFTNESS = 0.45F;
   private static final int CLOTH_COLUMNS = 24;
   private static final int CLOTH_ROWS = 6;
   private static final float CLOTH_GAP = 0.001F;
   private static final float CLOTH_U = 7.75F;
   private static final float CLOTH_V = 4.75F;
   @Nullable
   private static LivingEntity holder;
   private final HandheldDecoItem.Kind kind;
   private final Map<BakedModel, Vector3f> grips = new WeakHashMap<>();

   public HandheldItemRenderer(HandheldDecoItem.Kind kind) {
      super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
      this.kind = kind;
   }

   public static void setHolder(@Nullable LivingEntity entity) {
      holder = entity;
   }

   public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
      Minecraft minecraft = Minecraft.getInstance();
      BakedModel model = minecraft.getItemRenderer().getItemModelShaper().getItemModel(stack);
      if (model instanceof HandheldModel handheld) {
         model = handheld.original();
      }

      boolean firstPerson = context.firstPerson();
      HumanoidArm arm = context != ItemDisplayContext.FIRST_PERSON_LEFT_HAND && context != ItemDisplayContext.THIRD_PERSON_LEFT_HAND
         ? HumanoidArm.RIGHT
         : HumanoidArm.LEFT;
      float partialTick = HandheldPose.partialTick();
      LivingEntity entity = holder;
      pose.pushPose();
      pose.translate(0.5F, 0.5F, 0.5F);
      if (!firstPerson) {
         if (entity instanceof Player && isPosed(entity, arm)) {
            this.undoArm(pose, HandheldPose.base(this.kind, entity, arm, partialTick));
         }

         pose.mulPose(Axis.XP.rotationDegrees(90.0F));
      }

      if (this.kind == HandheldDecoItem.Kind.SIGN) {
         this.renderSign(model, stack, pose, buffers, light, overlay, firstPerson, entity, arm, partialTick);
      } else {
         this.renderFlag(model, pose, buffers, light, overlay, firstPerson, entity, arm, partialTick);
      }

      pose.popPose();
   }

   private static boolean isPosed(LivingEntity entity, HumanoidArm arm) {
      if (!entity.isUsingItem()) {
         return true;
      }

      HumanoidArm used = entity.getUsedItemHand() == InteractionHand.MAIN_HAND ? entity.getMainArm() : entity.getMainArm().getOpposite();
      return used == arm;
   }

   private void undoArm(PoseStack pose, Vector3f base) {
      Quaternionf hand = new Quaternionf().rotationX((float) (-Math.PI / 2)).rotateY((float) Math.PI);
      Quaternionf arm = new Quaternionf().rotationZYX(base.z, base.y, base.x);
      pose.mulPose(new Quaternionf(hand).invert().mul(arm.invert()).mul(hand));
   }

   private void renderSign(
      BakedModel model,
      ItemStack stack,
      PoseStack pose,
      MultiBufferSource buffers,
      int light,
      int overlay,
      boolean firstPerson,
      @Nullable LivingEntity entity,
      HumanoidArm arm,
      float partialTick
   ) {
      float scale = firstPerson ? 0.42F : 0.6F;
      Vector3f grip = this.grips.computeIfAbsent(model, HandheldItemRenderer::footOf);
      if (entity != null) {
         Vector3f tilt = HandheldPose.signTilt(entity, arm, partialTick, firstPerson);
         pose.mulPose(Axis.ZP.rotationDegrees(tilt.y));
         pose.mulPose(Axis.XP.rotationDegrees(tilt.x));
      }

      if (firstPerson) {
         pose.mulPose(Axis.YP.rotationDegrees(180.0F));
      }

      pose.scale(scale, scale, scale);
      pose.translate(-grip.x, -grip.y - 0.375F, -grip.z);
      RenderType type = ItemBlockRenderTypes.getRenderType(stack, true);
      VertexConsumer consumer = ItemRenderer.getFoilBufferDirect(buffers, type, true, stack.hasFoil());
      Minecraft.getInstance().getItemRenderer().renderModelLists(model, stack, light, overlay, pose, consumer);
   }

   private static Vector3f footOf(BakedModel model) {
      RandomSource random = RandomSource.create(42L);
      int stride = DefaultVertexFormat.BLOCK.getVertexSize() / 4;
      float lowest = Float.MAX_VALUE;
      float x = 0.0F;
      float z = 0.0F;
      int count = 0;

      for (int pass = 0; pass < 2; pass++) {
         for (Direction side : sidesAndNone()) {
            for (BakedQuad quad : model.getQuads(null, side, random, ModelData.EMPTY, null)) {
               int[] data = quad.getVertices();

               for (int vertex = 0; vertex < 4; vertex++) {
                  float y = Float.intBitsToFloat(data[vertex * stride + 1]);
                  if (pass == 0) {
                     lowest = Math.min(lowest, y);
                  } else if (y < lowest + 0.1F) {
                     x += Float.intBitsToFloat(data[vertex * stride]);
                     z += Float.intBitsToFloat(data[vertex * stride + 2]);
                     count++;
                  }
               }
            }
         }
      }

      return count == 0 ? new Vector3f(0.5F, 0.0F, 0.5F) : new Vector3f(x / count, lowest, z / count);
   }

   private static Direction[] sidesAndNone() {
      Direction[] sides = new Direction[7];
      System.arraycopy(Direction.values(), 0, sides, 0, 6);
      return sides;
   }

   private void renderFlag(
      BakedModel model,
      PoseStack pose,
      MultiBufferSource buffers,
      int light,
      int overlay,
      boolean firstPerson,
      @Nullable LivingEntity entity,
      HumanoidArm arm,
      float partialTick
   ) {
      float shown = entity == null ? 0.0F : HandheldPose.shown(entity, arm, partialTick);
      float time = entity == null ? 0.0F : entity.tickCount + partialTick;
      Vector3f motion = entity == null ? new Vector3f() : HandheldPose.clothMotion(entity, partialTick);
      float span = !firstPerson && entity != null ? HandheldPose.FLAG_SPAN : 0.8F;
      float height = span / 1.6315789F;
      float width = span * (0.12F + 0.88F * shown);
      float away = arm == HumanoidArm.RIGHT ? -1.0F : 1.0F;
      float pleat = span / 8.0F;
      float pleatWidth = width / 8.0F;
      float depth = Mth.sqrt(Math.max(0.0F, pleat * pleat - pleatWidth * pleatWidth)) * 0.45F;
      float scale = firstPerson ? 0.35F : 1.0F;
      float trail = Mth.clamp(motion.x * 2.2F, -0.3F, 0.45F) * scale;
      float drift = Mth.clamp(-motion.y * 1.2F, -0.2F, 0.2F) * scale;
      float flutter = (0.006F + 0.03F * shown + Math.abs(motion.x) * 0.12F + motion.z * 0.08F) * scale;
      Vector3f[][] points = new Vector3f[7][25];

      for (int row = 0; row <= 6; row++) {
         float v = row / 6.0F;

         for (int column = 0; column <= 24; column++) {
            float t = column / 24.0F;
            float free = Mth.lerp(shown, Math.min(1.0F, t + v), Mth.sin((float) Math.PI * t) * (1.0F - v) + v);
            float wave = Wave.sine(time - t * 6.0F - v * 2.0F, 15.0F) * 0.7F + Wave.gust(time + t * 4.0F, 20.0F, 7) * 0.3F;
            float hang = v * (0.6F + 0.4F * v) * (1.0F - 0.6F * shown);
            float x = away * width * t + drift * hang;
            float y = 0.04F - height * v;
            float z = depth * Mth.sin((float) (Math.PI * 8) * t) + flutter * free * wave + trail * hang;
            points[row][column] = new Vector3f(x, y, z);
         }
      }

      TextureAtlasSprite cloth = model.getParticleIcon(ModelData.EMPTY);
      VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutout(InventoryMenu.BLOCK_ATLAS));
      Pose last = pose.last();
      float frontFacing = firstPerson ? 1.0F : away;
      boolean flipped = away == -frontFacing;
      clothSide(consumer, last, cloth, points, frontFacing, flipped, 0.0F, light, overlay);
      clothSide(consumer, last, cloth, points, -frontFacing, flipped, 4.75F, light, overlay);
   }

   private static void clothSide(
      VertexConsumer consumer, Pose pose, TextureAtlasSprite sprite, Vector3f[][] points, float facing, boolean flipped, float v0, int light, int overlay
   ) {
      float run = points[0][24].x - points[0][0].x;
      boolean forwards = run * facing > 0.0F;
      Vector3f normal = new Vector3f();

      for (int row = 0; row < 6; row++) {
         for (int step = 0; step < 24; step++) {
            int a = forwards ? step : 24 - step;
            int b = forwards ? a + 1 : a - 1;
            clothVertex(consumer, pose, sprite, points, row, a, facing, flipped, v0, normal, light, overlay);
            clothVertex(consumer, pose, sprite, points, row + 1, a, facing, flipped, v0, normal, light, overlay);
            clothVertex(consumer, pose, sprite, points, row + 1, b, facing, flipped, v0, normal, light, overlay);
            clothVertex(consumer, pose, sprite, points, row, b, facing, flipped, v0, normal, light, overlay);
         }
      }
   }

   private static void clothVertex(
      VertexConsumer consumer,
      Pose pose,
      TextureAtlasSprite sprite,
      Vector3f[][] points,
      int row,
      int column,
      float facing,
      boolean flipped,
      float v0,
      Vector3f normal,
      int light,
      int overlay
   ) {
      Vector3f point = points[row][column];
      float t = column / 24.0F;
      float u = (flipped ? 1.0F - t : t) * 7.75F;
      if (v0 > 0.0F) {
         u = 7.75F - u;
      }

      float v = v0 + row / 6.0F * 4.75F;
      Vector3f across = new Vector3f(points[row][Math.min(column + 1, 24)]).sub(points[row][Math.max(column - 1, 0)]);
      Vector3f down = new Vector3f(points[Math.min(row + 1, 6)][column]).sub(points[Math.max(row - 1, 0)][column]);
      across.cross(down, normal);
      if (normal.lengthSquared() < 1.0E-12F) {
         normal.set(0.0F, 0.0F, 1.0F);
      }

      normal.normalize();
      if (normal.z * facing < 0.0F) {
         normal.negate();
      }

      float lift = facing * 0.001F;
      consumer.addVertex(pose.pose(), point.x, point.y, point.z + lift)
         .setColor(255, 255, 255, 255)
         .setUv(sprite.getU(u), sprite.getV(v))
         .setOverlay(overlay)
         .setLight(light)
         .setNormal(pose, normal.x, normal.y, normal.z);
   }
}
