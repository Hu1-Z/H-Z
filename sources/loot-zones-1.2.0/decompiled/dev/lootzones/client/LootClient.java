package dev.lootzones.client;

import com.mojang.blaze3d.platform.InputConstants.Type;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.lootzones.LootPackets;
import dev.lootzones.Zone;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.InputEvent.InteractionKeyMappingTriggered;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

@Mod(value = "lootzones", dist = Dist.CLIENT)
public final class LootClient {
   private static final KeyMapping MENU = new KeyMapping("key.lootzones.menu", Type.KEYSYM, 296, "key.categories.lootzones");
   static BlockPos a;
   static BlockPos b;
   private static String dimension;
   private static boolean selecting;
   private static int page;
   static boolean show;
   static long[] markers = new long[0];
   static long presetRevision;
   static ListTag names;
   static ListTag areas = new ListTag();

   public LootClient(IEventBus var1) {
      var1.addListener(var0 -> var0.register(MENU));
      NeoForge.EVENT_BUS.addListener(var0 -> {
         Minecraft var1x = Minecraft.getInstance();
         if (var1x.level != null && var1x.player != null) {
            String var2 = var1x.level.dimension().location().toString();
            if (!var2.equals(dimension)) {
               show = false;
               areas.clear();
               markers = new long[0];
               dimension = var2;
               reset();
            }

            if (show && var1x.player.tickCount % 40 == 0 && !var1x.isPaused()) {
               send("markers", new CompoundTag());
            }

            while (MENU.consumeClick()) {
               if (var1x.screen == null) {
                  selecting = false;
                  send("list", new CompoundTag());
               }
            }

            if (selecting && var1x.player.tickCount % 10 == 0) {
               String var3 = "ЛКМ • A   ПКМ • B   " + MENU.getTranslatedKeyMessage().getString() + " • Меню";
               var1x.player.displayClientMessage(Component.literal(var3 + "   " + description()), true);
            }
         }
      });
      NeoForge.EVENT_BUS.addListener(var0 -> {
         dimension = null;
         reset();
      });
      NeoForge.EVENT_BUS.addListener(LootClient::click);
      NeoForge.EVENT_BUS.addListener(LootClient::frame);
      LootPackets.clientReceiver = LootClient::receive;
   }

   static void reset() {
      b = null;
      a = null;
      page = 0;
      selecting = false;
   }

   static void select() {
      selecting = true;
      Minecraft.getInstance().setScreen(null);
   }

   private static void click(InteractionKeyMappingTriggered var0) {
      Minecraft var1 = Minecraft.getInstance();
      if (selecting && var1.player != null && (var0.isAttack() || var0.isUseItem())) {
         var0.setCanceled(true);
         var0.setSwingHand(false);
         if (var1.player.pick(128.0, 1.0F, false) instanceof BlockHitResult var2 && var2.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
            if (var0.isAttack()) {
               a = var2.getBlockPos();
            } else {
               b = var2.getBlockPos();
            }
         }
      }
   }

   static BlockPos first() {
      return a.getY() == b.getY() ? a.above() : a;
   }

   static BlockPos second() {
      return a.getY() == b.getY() ? b.above() : b;
   }

   static String description() {
      if (a != null && b != null) {
         return first().toShortString() + "  →  " + second().toShortString();
      } else {
         return a == null && b == null ? "Выберите два угла" : (a == null ? "Выберите A" : "Выберите B");
      }
   }

   private static void frame(RenderLevelStageEvent var0) {
      if (var0.getStage() == Stage.AFTER_BLOCK_ENTITIES && (show || a != null || b != null)) {
         PoseStack var1 = var0.getPoseStack();
         Vec3 var2 = var0.getCamera().getPosition();
         BufferSource var3 = Minecraft.getInstance().renderBuffers().bufferSource();
         VertexConsumer var4 = var3.getBuffer(RenderType.lines());
         var1.pushPose();
         var1.translate(-var2.x, -var2.y, -var2.z);
         if (a != null) {
            LevelRenderer.renderLineBox(var1, var4, new AABB(a).inflate(0.01), 0.1F, 1.0F, 0.75F, 1.0F);
         }

         if (b != null) {
            LevelRenderer.renderLineBox(var1, var4, new AABB(b).inflate(0.01), 1.0F, 0.4F, 0.3F, 1.0F);
         }

         if (a != null && b != null) {
            AABB var5 = new AABB(first()).minmax(new AABB(second()));
            LevelRenderer.renderLineBox(var1, var4, var5.inflate(0.004), 1.0F, 0.74F, 0.23F, 1.0F);
         }

         if (show) {
            for (long var8 : markers) {
               LevelRenderer.renderLineBox(var1, var4, new AABB(BlockPos.of(var8)).inflate(0.025), 0.1F, 1.0F, 0.55F, 1.0F);
            }

            for (int var11 = 0; var11 < areas.size(); var11++) {
               CompoundTag var12 = areas.getCompound(var11);
               AABB var13 = new AABB(BlockPos.of(var12.getLong("a"))).minmax(new AABB(BlockPos.of(var12.getLong("b"))));
               LevelRenderer.renderLineBox(var1, var4, var13.inflate(0.01), 0.22F, 0.7F, 1.0F, 0.9F);
            }
         }

         var1.popPose();
         var3.endBatch(RenderType.lines());
      }
   }

   static void send(String var0, CompoundTag var1) {
      var1.putLong("presetRevision", presetRevision);
      var1.putString("action", var0);
      var1.putString("dimension", dimension);
      PacketDistributor.sendToServer(new LootPackets.Request(var1), new CustomPacketPayload[0]);
   }

   private static void receive(CompoundTag var0) {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.level != null && var0.getString("dimension").equals(dimension)) {
         if (var1.screen instanceof ZoneScreen var2) {
            page = var2.page;
         }

         if (var0.contains("markers")) {
            markers = var0.getLongArray("markers");
         } else {
            if (var0.contains("zones")) {
               areas = var0.getList("zones", 10);
               presetRevision = var0.getLong("presetRevision");
               names = var0.getList("names", 8);
               var1.setScreen(new ZoneScreen(var0.getList("zones", 10), page));
            } else {
               Zone var4 = Zone.read(var0, var1.level.registryAccess());
               if (var4 != null) {
                  var1.setScreen(new ChestScreen(var4));
               }
            }
         }
      }
   }

   static Component tr(String var0, Object... var1) {
      return Component.translatable("lootzones." + var0, var1);
   }
}
