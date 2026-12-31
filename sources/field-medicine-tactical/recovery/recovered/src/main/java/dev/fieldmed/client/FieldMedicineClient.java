package dev.fieldmed.client;

import com.mojang.blaze3d.platform.InputConstants.Type;
import com.mojang.logging.LogUtils;
import dev.fieldmed.FieldMedicine;
import dev.fieldmed.HealthNetwork;
import dev.fieldmed.StoveBlock;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import tailorworks.betterbloodoverlay_1_20_1.BloodSurfaces;
import tailorworks.betterbloodoverlay_1_20_1.BloodTypeRegistry;
import tailorworks.betterbloodoverlay_1_20_1.BloodVisuals;

@Mod(
   value = "fieldmed",
   dist = {Dist.CLIENT}
)
public final class FieldMedicineClient {
   static final KeyMapping OPEN = new KeyMapping("fieldmed.key.health", Type.KEYSYM, 72, "fieldmed.key.category");
   private static CompoundTag status = new CompoundTag();
   private static int toeFlash;
   private static int veinWarning;
   private static int healingTicks;
   private static CameraType previousCamera;
   private static int outcomeTicks;
   private static boolean girl;
   private static float previousPitch;
   private static float lastShakeYaw;
   private static float lastShakePitch;
   private static boolean ownsPronePose;

   public FieldMedicineClient(IEventBus var1) {
      KitClient.register(var1);
      var1.addListener((net.neoforged.neoforge.client.event.RegisterMenuScreensEvent var0) -> var0.register(StoveBlock.MENU.get(), StoveScreen::new));
      var1.addListener((net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent var0) -> var0.register(OPEN));
      var1.addListener((net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent var0) -> var0.registerReloadListener((ResourceManagerReloadListener)var0x -> BloodVision.reload()));
      NeoForge.EVENT_BUS.addListener(BloodVision::render);
      NeoForge.EVENT_BUS.addListener(HealthHud::render);
      NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Pre var0) -> {
         if (var0.getName().equals(VanillaGuiLayers.PLAYER_HEALTH) && status.getBoolean("frost")) {
            var0.setCanceled(true);
         }
      });
      NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ScreenEvent.Render.Post var0) -> HealthHud.renderToe(var0.getGuiGraphics()));
      NeoForge.EVENT_BUS.addListener(FieldMedicineClient::tick);
      NeoForge.EVENT_BUS.addListener(FieldMedicineClient::motion);
      NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut var0) -> {
         status = new CompoundTag();
         lastShakeYaw = 0.0F;
         lastShakePitch = 0.0F;
         ownsPronePose = false;
         toeFlash = 0;
         veinWarning = 0;
         endScene(Minecraft.getInstance());
         outcomeTicks = 0;
      });
      NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, HealingVillagerPose::before);
      NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, HealingVillagerPose::after);
      HealthNetwork.clientReceiver = FieldMedicineClient::receive;
      FieldMedicine.clientSprintBlocked = var0 -> Minecraft.getInstance().player == var0
            && !var0.isCreative()
            && !var0.isSpectator()
            && status.getBoolean("sprintBlocked");
   }

   public static int displayedAir(Player var0, int var1) {
      if (Minecraft.getInstance().player == var0 && status.getBoolean("lungs")) {
         int var2 = var0.getMaxAirSupply();
         return Math.min(var1, Math.min(var2 - 1, status.getInt("air") * var2 / 300));
      } else {
         return var1;
      }
   }

   public static boolean painSuppressed() {
      return status.getBoolean("painRelief");
   }

   public static boolean concussionImmune() {
      return status.getBoolean("concussionImmune");
   }

   private static void stopConcussion() {
      if (ModList.get().isLoaded("explosionoverhaul")) {
         try {
            Class.forName("com.vinlanx.explosionoverhaul.client.ConcussionAudioEffect").getMethod("stopAll").invoke(null);
         } catch (LinkageError | ReflectiveOperationException var1) {
            LogUtils.getLogger().warn("Could not stop Explosion Overhaul concussion", var1);
         }
      }
   }

   static CompoundTag condition() {
      return status;
   }

   static boolean hasStatus() {
      return status.contains("blood");
   }

   static void unlock(int var0) {
      PacketDistributor.sendToServer(new HealthNetwork.Unlock(var0), new CustomPacketPayload[0]);
   }

   static String outcome() {
      if (outcomeTicks <= 0) {
         return null;
      } else {
         return outcomeTicks > 60 ? "fieldmed.scene.pregnant" : (girl ? "fieldmed.scene.girl" : "fieldmed.scene.boy");
      }
   }

   private static void endScene(Minecraft var0) {
      healingTicks = 0;
      if (previousCamera != null) {
         var0.options.setCameraType(previousCamera);
         if (var0.player != null) {
            var0.player.setXRot(previousPitch);
         }

         previousCamera = null;
      }
   }

   static void select(int var0) {
      PacketDistributor.sendToServer(new HealthNetwork.Select(var0), new CustomPacketPayload[0]);
   }

   static int toeFlash() {
      return toeFlash;
   }

   static boolean showVeinWarning() {
      return veinWarning > 0;
   }

   private static void receive(CompoundTag var0) {
      Minecraft var1 = Minecraft.getInstance();
      if (var0.contains("bagMinutes")) {
         var1.setScreen(new KitSettings(var0));
      } else if (var0.contains("thermalRules")) {
         if (var1.screen instanceof ThermalScreen var2) {
            var2.receive(var0);
         }
      } else if (var0.getBoolean("wrongPassword")) {
         if (var1.screen instanceof RealisticAccessScreen var5) {
            var5.reject();
         }
      } else if (var0.contains("sceneGirl")) {
         outcomeTicks = 120;
         girl = var0.getBoolean("sceneGirl");
      } else if (var0.contains("healingScene")) {
         int var6 = var0.getInt("healingScene");
         if (var1.player != null && var6 > 0) {
            if (previousCamera == null) {
               previousPitch = var1.player.getXRot();
               previousCamera = var1.options.getCameraType();
            }

            var1.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            if (var1.screen instanceof HealthScreen) {
               var1.setScreen(null);
            }

            healingTicks = var6 + 10;
         } else {
            endScene(var1);
         }
      } else if (var0.getBoolean("stopConcussion")) {
         stopConcussion();
      } else if (var0.getBoolean("chestSound")) {
         var1.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvent.createVariableRangeEvent(FieldMedicine.id("chest_break")), 1.0F, 1.0F));
      } else if (var0.getBoolean("veinWarning")) {
         veinWarning = 85;
      } else if (var0.getBoolean("toeFlash")) {
         if (toeFlash != 100) {
            for (int var7 = 0; var7 < 10; var7++) {
               var1.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.GHAST_SCREAM, 0.83F + (float)var7 * 0.045F, 1.0F));
            }
         }

         toeFlash = 100;
      } else if (var0.getBoolean("drip")) {
         ClientLevel var8 = Minecraft.getInstance().level;
         if (var8 != null && BloodVisuals.groundPools()) {
            Vec3 var3 = new Vec3(var0.getDouble("x"), var0.getDouble("y") - 0.004, var0.getDouble("z"));
            float var4 = (0.3F + 0.2F * (float)var0.getInt("intensity")) * BloodVisuals.bloodAmount();
            if (var4 > 0.01F) {
               BloodSurfaces.impact(var8, var3, Direction.UP, new Vec3(0.0, -1.0, 0.0), var4, BloodTypeRegistry.RED);
            }
         }
      } else {
         status = var0;
      }
   }

   private static void tick(Post var0) {
      if (toeFlash > 0) {
         toeFlash--;
      }

      if (outcomeTicks > 0) {
         outcomeTicks--;
      }

      if (veinWarning > 0) {
         veinWarning--;
      }

      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;

      while (OPEN.consumeClick()) {
         if (var2 != null && var1.screen == null && healingTicks == 0 && hasStatus()) {
            var1.setScreen(new HealthScreen());
         }
      }

      if (var2 != null) {
         if (healingTicks > 0) {
            var2.setXRot(48.0F);
            var2.setSprinting(false);
            var1.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            if (--healingTicks == 0 || !var2.isAlive()) {
               endScene(var1);
            }
         }

         boolean var3 = !var2.isCreative() && !var2.isSpectator() && var2.isAlive();
         if (!var3) {
            lastShakeYaw = 0.0F;
            lastShakePitch = 0.0F;
         }

         float var4 = var3 && healingTicks == 0 && var1.screen == null ? status.getFloat("shake") : 0.0F;
         float var5 = (float)var2.tickCount;
         float var6 = Mth.sin(var5 * 1.41F) * var4;
         float var7 = Mth.sin(var5 * 1.12F + 1.4F) * var4 * 0.75F;
         var2.setYRot(var2.getYRot() + var6 - lastShakeYaw);
         var2.setXRot(Mth.clamp(var2.getXRot() + var7 - lastShakePitch, -90.0F, 90.0F));
         lastShakeYaw = var6;
         lastShakePitch = var7;
         boolean var8 = var3 && status.getBoolean("faint");
         if (var8 && var2.getForcedPose() == null) {
            var2.setForcedPose(Pose.SWIMMING);
            ownsPronePose = true;
         } else if (!var8 && ownsPronePose) {
            if (var2.getForcedPose() == Pose.SWIMMING) {
               var2.setForcedPose(null);
            }

            ownsPronePose = false;
         }

         if (var3 && status.getBoolean("sprintBlocked")) {
            var2.setSprinting(false);
         }
      }
   }

   private static void motion(MovementInputUpdateEvent var0) {
      boolean var1 = healingTicks > 0;
      if (var1 || status.getBoolean("faint") && !var0.getEntity().isCreative() && !var0.getEntity().isSpectator()) {
         Input var2 = var0.getInput();
         var2.forwardImpulse = 0.0F;
         var2.leftImpulse = 0.0F;
         var2.up = var2.down = var2.left = var2.right = var2.jumping = false;
         if (var1) {
            var2.shiftKeyDown = true;
         }
      }
   }
}
