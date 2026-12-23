package dev.arena.client;

import dev.arena.ArenaPackets;
import dev.arena.FieldArena;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = "fieldarena", dist = Dist.CLIENT)
public final class ArenaClient {
   private static CompoundTag hud;

   public ArenaClient(IEventBus var1) {
      var1.addListener((net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers var0) -> var0.registerBlockEntityRenderer(FieldArena.FLAG_ENTITY.get(), FlagRenderer::new));
      ArenaPackets.clientReceiver = ArenaClient::receive;
      NeoForge.EVENT_BUS.addListener(ArenaClient::draw);
      NeoForge.EVENT_BUS.addListener(ArenaClient::wall);
      NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut var0) -> hud = null);
   }

   private static void receive(CompoundTag var0) {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.level != null && var1.level.dimension().location().toString().equals(var0.getString("dimension"))) {
         switch (var0.getString("kind")) {
            case "edit":
            case "menu":
            case "choose":
               var1.setScreen(new ArenaScreen(var0));
               break;
            case "invalid":
               if (var1.screen instanceof ArenaScreen var6) {
                  var6.invalid();
               }
               break;
            case "edge":
               drawWall(var1, var0);
               break;
            case "started":
               if (var1.screen instanceof ArenaScreen) {
                  var1.setScreen(null);
               }
               break;
            case "hud":
               hud = var0;
               break;
            case "clear":
            case "close":
               hud = null;
               if (var1.screen instanceof ArenaScreen var4 && (var4.choosing() || var0.getString("kind").equals("close"))) {
                  var1.setScreen(null);
               }
         }
      }
   }

   private static void wall(Post var0) {
      Minecraft var1 = Minecraft.getInstance();
      if (hud != null && var1.player != null && var1.level != null && var1.player.tickCount % 10 == 0) {
         drawWall(var1, hud);
      }
   }

   private static void drawWall(Minecraft var0, CompoundTag var1) {
      if (var0.player != null && var0.level != null) {
         BlockPos var2 = BlockPos.of(var1.getLong("center"));
         double var3 = var0.player.getX() - var2.getX() - 0.5;
         double var5 = var0.player.getZ() - var2.getZ() - 0.5;
         int var7 = var1.getInt("radius");
         if (!(Math.abs(Math.hypot(var3, var5) - var7) > 18.0)) {
            double var8 = Math.atan2(var5, var3);
            BlockParticleOption var10 = new BlockParticleOption(ParticleTypes.BLOCK_MARKER, Blocks.BARRIER.defaultBlockState());

            for (byte var11 = -12; var11 <= 12; var11 += 2) {
               double var12 = var8 + (double)var11 / var7;

               for (byte var14 = 0; var14 <= 2; var14 += 2) {
                  var0.level
                     .addParticle(
                        var10,
                        var2.getX() + 0.5 + var7 * Math.cos(var12),
                        var0.player.getBlockY() + 0.5 + var14,
                        var2.getZ() + 0.5 + var7 * Math.sin(var12),
                        0.0,
                        0.0,
                        0.0
                     );
               }
            }
         }
      }
   }

   private static int color(int var0) {
      return var0 == 1 ? -36238 : (var0 == 2 ? -8934145 : -1118482);
   }

   private static void draw(net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Post var0) {
      if (hud != null && var0.getName().equals(VanillaGuiLayers.HOTBAR)) {
         Minecraft var1 = Minecraft.getInstance();
         if (var1.player != null && !var1.options.hideGui) {
            GuiGraphics var2 = var0.getGuiGraphics();
            Font var3 = var1.font;
            ListTag var4 = hud.getList("players", 10);
            ListTag var5 = hud.getList("flags", 10);
            int var6 = var2.guiHeight();
            int var7 = Math.max(2, (var6 - 110) / 11);
            int var8 = Math.max(1, (var4.size() + var7 - 1) / var7);
            int var9 = var1.player.tickCount / 100 % var8 * var7;
            int var10 = Math.min(var4.size(), var9 + var7);
            int var11 = 30 + 11 * (var10 - var9);
            int var12 = (var6 - var11) / 2;
            var2.fill(4, var12, 143, var12 + var11, -1341123040);
            int var13 = (hud.getInt("ticks") + 19) / 20;
            var2.drawString(var3, "§c" + hud.getInt("red") + " §f: §9" + hud.getInt("blue"), 9, var12 + 5, -1);
            String var14 = String.format("%d:%02d", var13 / 60, var13 % 60);
            var2.drawString(var3, var14, 138 - var3.width(var14), var12 + 5, -1);
            var2.drawString(var3, "Игрок", 9, var12 + 17, -5390638);
            var2.drawString(var3, "У / С", 109, var12 + 17, -5390638);

            for (int var15 = var9; var15 < var10; var15++) {
               CompoundTag var16 = var4.getCompound(var15);
               int var17 = var12 + 28 + (var15 - var9) * 11;
               var2.drawString(var3, var3.plainSubstrByWidth(var16.getString("name"), 86), 9, var17, color(var16.getInt("team")));
               String var18 = var16.getInt("kills") + " / " + var16.getInt("deaths");
               var2.drawString(var3, var18, 138 - var3.width(var18), var17, -1);
            }

            int var19 = (var2.guiWidth() - var5.size() * 25) / 2;

            for (int var20 = 0; var20 < var5.size(); var20++) {
               CompoundTag var21 = var5.getCompound(var20);
               int var22 = var19 + var20 * 25;
               var2.fill(var22, 6, var22 + 23, 27, -1156573664);
               var2.drawCenteredString(var3, var21.getString("label"), var22 + 11, 12, color(var21.getInt("owner")));
               var2.fill(var22, 25, var22 + var21.getInt("progress") * 23 / 100, 27, color(var21.getInt("challenger")));
            }
         }
      }
   }
}
