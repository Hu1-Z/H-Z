package dev.lootchest.admin.client;

import com.mojang.blaze3d.platform.InputConstants.Type;
import dev.lootchest.admin.LootPackets;
import dev.lootchest.admin.LootRule;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

@Mod(value = "lootchestadmin", dist = Dist.CLIENT)
public final class LootClient {
   private static final KeyMapping OPEN = new KeyMapping("lootchestadmin.key.open", Type.KEYSYM, 75, "lootchestadmin.key.category");
   private static final KeyMapping SOUNDPAD = new KeyMapping("lootchestadmin.key.soundpad", Type.KEYSYM, 298, "lootchestadmin.key.category");
   private static BlockPos picked;

   public LootClient(IEventBus var1) {
      var1.addListener(var0 -> {
         var0.register(OPEN);
         var0.register(SOUNDPAD);
      });
      NeoForge.EVENT_BUS.addListener(LootClient::tick);
      NeoForge.EVENT_BUS
         .addListener(
            EventPriority.LOWEST,
            var0 -> {
               Minecraft var1x = Minecraft.getInstance();
               if (var0.isPickBlock()
                  && var1x.player != null
                  && var1x.player.isCreative()
                  && var1x.player.hasPermissions(2)
                  && var1x.hitResult instanceof BlockHitResult var2) {
                  picked = var2.getBlockPos();
               }
            }
         );
      NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, SoundPadTargeting::mouse);
      NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, SoundPadTargeting::useItem);
      NeoForge.EVENT_BUS.addListener(var0 -> {
         SoundPadAudio.reset();
         SoundPadTargeting.reset();
      });
      LootPackets.clientReceiver = LootClient::receive;
   }

   private static void tick(Post var0) {
      Minecraft var1 = Minecraft.getInstance();
      SoundPadAudio.tick();
      if (picked != null) {
         if (var1.player != null && var1.level != null) {
            CompoundTag var2 = new CompoundTag();
            var2.putLong("pos", picked.asLong());
            var2.putInt("slot", var1.player.getInventory().selected);
            send("copy", var2);
         }

         picked = null;
      }

      while (OPEN.consumeClick()) {
         if (var1.player != null && var1.screen == null) {
            send("open_panel", new CompoundTag());
         }
      }

      while (SOUNDPAD.consumeClick()) {
         if (var1.player != null && var1.screen == null) {
            send("sound_open", new CompoundTag());
         }
      }
   }

   private static void receive(CompoundTag var0) {
      Minecraft var1 = Minecraft.getInstance();
      String var2 = var0.getString("screen");
      if (var2.equals("sound_state")) {
         SoundPadTargeting.setState(var0.getString("tool"), var0.getBoolean("armed"));
      } else if (var1.player != null && var1.level != null) {
         switch (var2) {
            case "loot_presets":
               if (var1.screen instanceof PresetScreen var10) {
                  var10.receive(var0);
               }
               break;
            case "panel":
               var1.setScreen(new PanelScreen(var0.getString("item").isEmpty() ? null : ResourceLocation.tryParse(var0.getString("item"))));
               break;
            case "chest":
               LootRule.read(var0, var1.level.registryAccess()).ifPresent(var2x -> var1.setScreen(new ChestScreen(var0, var2x)));
               break;
            case "soundpad":
               ItemStack var9 = var1.player.getMainHandItem();
               String var13 = var0.getString("tool");
               SoundPadTargeting.setState(var13, var0.contains("armed") || var0.getBoolean("removeMode"));
               if (!var9.isEmpty() && BuiltInRegistries.ITEM.getKey(var9.getItem()).toString().equals(var13)) {
                  var1.setScreen(new SoundPadScreen(var0));
               }
               break;
            case "sound_saved":
               if (var1.screen instanceof SoundPadScreen var8) {
                  var8.saved();
               }
               break;
            case "sound_stopped":
               if (var1.screen instanceof SoundPadScreen var7) {
                  var7.stopped();
               }
               break;
            case "sound_armed":
               if (var1.screen instanceof SoundPadScreen) {
                  var1.setScreen(null);
               }
               break;
            case "sound_play":
               SoundPadAudio.play(var0);
               break;
            case "sound_loop":
               SoundPadAudio.loop(var0);
               break;
            case "sound_stop":
               if (var0.hasUUID("owner")) {
                  SoundPadAudio.stop(var0.getUUID("owner"));
               }
               break;
            case "saved":
               if (var1.screen instanceof ChestScreen var5 && var0.hasUUID("token") && var5.token.equals(var0.getUUID("token"))) {
                  var1.setScreen(null);
               }
         }
      }
   }

   static void send(String var0, CompoundTag var1) {
      var1.putString("action", var0);
      PacketDistributor.sendToServer(new LootPackets.Request(var1), new CustomPacketPayload[0]);
   }

   static Component tr(String var0, Object... var1) {
      return Component.translatable("lootchestadmin." + var0, var1);
   }
}
