package dev.mobscene.admin.client;

import com.mojang.blaze3d.platform.InputConstants.Type;
import dev.mobscene.admin.ScenePackets;
import java.util.UUID;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.event.InputEvent.InteractionKeyMappingTriggered;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

@Mod(value = "mobsceneadmin", dist = Dist.CLIENT)
public final class MobSceneClient {
   private static final KeyMapping OPEN = new KeyMapping("mobsceneadmin.key.open", Type.KEYSYM, 299, "mobsceneadmin.key.category");
   private static ResourceLocation tool;
   private static MobSceneClient.LocalScene active;
   private static boolean useHeld;

   public MobSceneClient(IEventBus var1) {
      var1.addListener(var0 -> var0.register(OPEN));
      NeoForge.EVENT_BUS.addListener(MobSceneClient::tick);
      NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, MobSceneClient::use);
      NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, MobSceneClient::movement);
      NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, SceneRendering::before);
      NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, SceneRendering::after);
      NeoForge.EVENT_BUS.addListener(var0 -> {
         active = null;
         tool = null;
         useHeld = false;
         SceneRendering.reset();
      });
      ScenePackets.clientReceiver = MobSceneClient::receive;
   }

   private static boolean holdsTool(ItemStack var0) {
      return !var0.isEmpty() && BuiltInRegistries.ITEM.getKey(var0.getItem()).equals(tool);
   }

   private static void tick(Post var0) {
      Minecraft var1 = Minecraft.getInstance();
      if (!var1.options.keyUse.isDown()) {
         useHeld = false;
      }

      while (OPEN.consumeClick()) {
         if (var1.player != null && var1.screen == null) {
            cancel();
            send("open", new CompoundTag());
         }
      }

      if (active != null && (var1.screen != null || var1.player == null || var1.level == null)) {
         cancel();
      }

      SceneRendering.expire();
   }

   private static void use(InteractionKeyMappingTriggered var0) {
      Minecraft var1 = Minecraft.getInstance();
      if (var0.isUseItem()
         && var0.getHand() == InteractionHand.MAIN_HAND
         && var1.player != null
         && holdsTool(var1.player.getMainHandItem())
         && var1.hitResult instanceof EntityHitResult var2
         && var2.getEntity() instanceof Mob var3) {
         var0.setSwingHand(false);
         var0.setCanceled(true);
         if (!useHeld) {
            useHeld = true;
            CompoundTag var6 = new CompoundTag();
            var6.putUUID("mob", var3.getUUID());
            send("use", var6);
         }
      }
   }

   private static void movement(MovementInputUpdateEvent var0) {
      Minecraft var1 = Minecraft.getInstance();
      MobSceneClient.LocalScene var2 = active;
      if (var2 != null && var0.getEntity() == var1.player && var1.level != null) {
         Input var3 = var0.getInput();
         if (var3.forwardImpulse == 0.0F
            && var3.leftImpulse == 0.0F
            && !var3.jumping
            && !var1.options.keyShift.isDown()
            && holdsTool(var1.player.getMainHandItem())) {
            if (!(var1.level.getEntity(var2.entityId) instanceof Mob var4 && var4.getUUID().equals(var2.mob) && var4.isAlive())) {
               cancel();
            } else if (var2.pulse < 0) {
               double var17 = var4.getX() - var1.player.getX();
               double var7 = var4.getZ() - var1.player.getZ();
               double var9 = Math.hypot(var17, var7);
               double var11 = var9 - var2.stopDistance;
               if (var11 > 0.04 && var1.player.onGround()) {
                  double var13 = var1.player.getYRot() * (float) (Math.PI / 180.0);
                  double var15 = Math.min(0.42, var11 * 2.0) / var9;
                  var3.forwardImpulse = (float)((var7 * Math.cos(var13) - var17 * Math.sin(var13)) * var15);
                  var3.leftImpulse = (float)((var17 * Math.cos(var13) + var7 * Math.sin(var13)) * var15);
                  var3.shiftKeyDown = true;
                  var1.player.setSprinting(false);
               }
            } else if (var2.pulse >= 160) {
               active = null;
            } else {
               var3.shiftKeyDown = var2.pulse++ % 5 < 2;
            }
         } else {
            cancel();
         }
      }
   }

   private static void cancel() {
      MobSceneClient.LocalScene var0 = active;
      active = null;
      if (var0 != null && Minecraft.getInstance().getConnection() != null) {
         CompoundTag var1 = new CompoundTag();
         var1.putUUID("token", var0.token);
         send("cancel", var1);
      }
   }

   private static void receive(CompoundTag var0) {
      Minecraft var1 = Minecraft.getInstance();
      switch (var0.getString("type")) {
         case "tool":
            tool = readTool(var0);
            break;
         case "panel":
            tool = readTool(var0);
            if (var1.player != null) {
               var1.setScreen(new SceneScreen(tool));
            }
            break;
         case "pose":
            SceneRendering.pose(var0);
            break;
         case "unpose":
            SceneRendering.unpose(var0);
            break;
         case "start":
            if (var0.hasUUID("token") && var0.hasUUID("mob") && var1.player != null) {
               SceneRendering.pose(var0);
               active = new MobSceneClient.LocalScene(var0);
            }
            break;
         case "pulse":
            if (matchesActive(var0)) {
               active.pulse = 0;
            }
            break;
         case "end":
            SceneRendering.unpose(var0);
            if (matchesActive(var0)) {
               active = null;
            }
      }
   }

   private static ResourceLocation readTool(CompoundTag var0) {
      String var1 = var0.getString("item");
      return var1.isEmpty() ? null : ResourceLocation.tryParse(var1);
   }

   private static boolean matchesActive(CompoundTag var0) {
      return active != null && var0.hasUUID("token") && active.token.equals(var0.getUUID("token"));
   }

   static void send(String var0, CompoundTag var1) {
      var1.putString("action", var0);
      PacketDistributor.sendToServer(new ScenePackets.Request(var1), new CustomPacketPayload[0]);
   }

   static Component tr(String var0, Object... var1) {
      return Component.translatable("mobsceneadmin." + var0, var1);
   }

   private static final class LocalScene {
      final UUID token;
      final UUID mob;
      final int entityId;
      final double stopDistance;
      int pulse = -1;

      LocalScene(CompoundTag var1) {
         this.token = var1.getUUID("token");
         this.mob = var1.getUUID("mob");
         this.entityId = var1.getInt("entityId");
         this.stopDistance = var1.getDouble("distance");
      }
   }
}
