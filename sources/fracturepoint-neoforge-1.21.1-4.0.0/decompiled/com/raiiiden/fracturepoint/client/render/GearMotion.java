package com.raiiiden.fracturepoint.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.raiiiden.fracturepoint.gear.BulletHoles;
import com.raiiiden.fracturepoint.gear.HelmetAccessories;
import com.raiiiden.fracturepoint.item.FsbShieldItem;
import com.raiiiden.packengine.client.PackEngineRig;
import com.raiiiden.packengine.common.item.PackEngineItem;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public final class GearMotion {
   private static final float REACH = 13.0F;
   private static final float RAISE = 9.0F;
   private static final float JOLT = 7.0F;
   private static final float NUDGE = 8.0F;
   private static final Map<Player, GearMotion.State> STATES = new WeakHashMap<>();
   private static final ResourceLocation LAMP_HAND = ResourceLocation.fromNamespaceAndPath("packengine", "fracturepoint_lamp_hand");
   private static ItemStack lampRig = ItemStack.EMPTY;
   private static int lampStart = -1000;

   private GearMotion() {
   }

   public static void tick() {
      ClientLevel level = Minecraft.getInstance().level;
      if (level == null) {
         STATES.clear();
      } else {
         for (Player player : level.players()) {
            GearMotion.State state = STATES.computeIfAbsent(player, key -> new GearMotion.State());
            ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
            boolean lamp = !helmet.isEmpty() && HelmetAccessories.lampSlot(helmet) != null;
            boolean helmetLight = lamp && HelmetAccessories.lightOn(helmet);
            ItemStack shield = FsbShieldItem.carried(player);
            boolean carrying = !shield.isEmpty();
            boolean shieldLight = carrying && FsbShieldItem.lightOn(shield);
            int holes = carrying ? BulletHoles.read(shield).size() : 0;
            if (state.seen) {
               if (lamp && helmetLight != state.helmetLight) {
                  state.reach = player.tickCount;
                  if (player == Minecraft.getInstance().player) {
                     startLampRig(player);
                  }
               }

               if (carrying && !state.carrying) {
                  state.raise = player.tickCount;
               }

               if (carrying && state.carrying && shieldLight != state.shieldLight) {
                  state.nudge = player.tickCount;
               }

               if (carrying && state.carrying && holes > state.holes) {
                  state.jolt = player.tickCount;
               }
            }

            state.seen = true;
            state.helmetLight = helmetLight;
            state.shieldLight = shieldLight;
            state.carrying = carrying;
            state.holes = holes;
            state.sprintO = state.sprint;
            state.sprint = Mth.approach(state.sprint, player.isSprinting() && !player.isCrouching() ? 1.0F : 0.0F, 0.2F);
         }
      }
   }

   private static float elapsed(LivingEntity entity, int start, float partialTick) {
      return entity.tickCount - start + partialTick;
   }

   private static GearMotion.State state(LivingEntity entity) {
      return entity instanceof Player player ? STATES.get(player) : null;
   }

   public static float raise(LivingEntity entity, float partialTick) {
      GearMotion.State state = state(entity);
      if (state == null) {
         return 1.0F;
      }

      float t = Mth.clamp(elapsed(entity, state.raise, partialTick) / 9.0F, 0.0F, 1.0F);
      return 1.0F - (1.0F - t) * (1.0F - t) * (1.0F - t);
   }

   private static float knock(float elapsed, float length) {
      float t = elapsed / length;
      if (t <= 0.0F || t >= 1.0F) {
         return 0.0F;
      }

      if (t < 0.18F) {
         return t / 0.18F;
      }

      float out = 1.0F - (t - 0.18F) / 0.82F;
      return out * out;
   }

   public static float jolt(LivingEntity entity, float partialTick) {
      GearMotion.State state = state(entity);
      return state == null ? 0.0F : knock(elapsed(entity, state.jolt, partialTick), 7.0F);
   }

   public static float nudge(LivingEntity entity, float partialTick) {
      GearMotion.State state = state(entity);
      return state == null ? 0.0F : knock(elapsed(entity, state.nudge, partialTick), 8.0F);
   }

   public static float sprint(LivingEntity entity, float partialTick) {
      GearMotion.State state = state(entity);
      return state == null ? 0.0F : Mth.lerp(partialTick, state.sprintO, state.sprint);
   }

   public static float reach(LivingEntity entity, float partialTick) {
      GearMotion.State state = state(entity);
      if (state == null) {
         return 0.0F;
      } else {
         float t = elapsed(entity, state.reach, partialTick) / 13.0F;
         if (!(t <= 0.0F) && !(t >= 1.0F)) {
            float up = t < 0.3F ? t / 0.3F : (t < 0.55F ? 1.0F : 1.0F - (t - 0.55F) / 0.45F);
            return up * up * (3.0F - 2.0F * up);
         } else {
            return 0.0F;
         }
      }
   }

   public static HumanoidArm reachArm(LivingEntity entity) {
      return !FsbShieldItem.carried(entity).isEmpty() ? entity.getMainArm() : entity.getMainArm().getOpposite();
   }

   public static void poseReach(LivingEntity entity, HumanoidModel<?> model, float partialTick) {
      float r = reach(entity, partialTick);
      if (!(r <= 0.0F)) {
         boolean left = reachArm(entity) == HumanoidArm.LEFT;
         float side = left ? 1.0F : -1.0F;
         ModelPart arm = left ? model.leftArm : model.rightArm;
         arm.xRot = Mth.lerp(r, arm.xRot, -2.9F + model.head.xRot * 0.5F);
         arm.yRot = Mth.lerp(r, arm.yRot, model.head.yRot * 0.6F);
         arm.zRot = Mth.lerp(r, arm.zRot, side * 0.2F);
         if (model instanceof PlayerModel<?> player) {
            (left ? player.leftSleeve : player.rightSleeve).copyFrom(arm);
         }
      }
   }

   private static void startLampRig(Player player) {
      Item item = (Item)BuiltInRegistries.ITEM.get(LAMP_HAND);
      lampRig = ItemStack.EMPTY;
      if (item instanceof PackEngineItem) {
         ItemStack rig = PackEngineRig.stack(item, "fracturepoint_lamp");
         String clip = reachArm(player) == HumanoidArm.RIGHT ? "lamp_right" : "lamp_left";
         if (PackEngineRig.play(rig, clip, 0)) {
            lampRig = rig;
            lampStart = player.tickCount;
         }
      }
   }

   public static void renderReach(PoseStack poseStack, MultiBufferSource buffers, int light, float partialTick) {
      Minecraft minecraft = Minecraft.getInstance();
      LocalPlayer player = minecraft.player;
      if (player != null && !lampRig.isEmpty()) {
         if (elapsed(player, lampStart, partialTick) >= 13.0F) {
            lampRig = ItemStack.EMPTY;
         } else if (!player.isInvisible()) {
            poseStack.pushPose();
            poseStack.translate(0.56F, -0.52F, -0.72F);
            minecraft.getItemRenderer()
               .renderStatic(
                  player,
                  lampRig,
                  ItemDisplayContext.FIRST_PERSON_RIGHT_HAND,
                  false,
                  poseStack,
                  buffers,
                  player.level(),
                  light,
                  OverlayTexture.NO_OVERLAY,
                  player.getId()
               );
            poseStack.popPose();
         }
      }
   }

   private static final class State {
      boolean seen;
      boolean helmetLight;
      boolean shieldLight;
      boolean carrying;
      int holes;
      int reach = -1000;
      int raise = -1000;
      int jolt = -1000;
      int nudge = -1000;
      float sprint;
      float sprintO;
   }
}
