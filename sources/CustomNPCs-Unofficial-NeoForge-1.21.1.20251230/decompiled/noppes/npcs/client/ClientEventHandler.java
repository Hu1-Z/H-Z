package noppes.npcs.client;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ScreenEvent.Init.Post;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;
import noppes.npcs.CustomNpcs;
import noppes.npcs.blocks.tiles.TileBuilder;
import noppes.npcs.client.gui.player.tabs.InventoryTabFactions;
import noppes.npcs.client.gui.player.tabs.InventoryTabQuests;
import noppes.npcs.client.gui.player.tabs.InventoryTabVanilla;
import noppes.npcs.client.renderer.MarkRenderer;
import noppes.npcs.controllers.data.MarkData;
import noppes.npcs.packets.Packets;
import noppes.npcs.packets.server.SPacketPlayerSoundPlays;
import noppes.npcs.schematics.SchematicWrapper;
import noppes.npcs.shared.common.util.LogWriter;

public class ClientEventHandler {
   private VertexBuffer cache = null;

   public static void onRenderTick(PoseStack matrixStack, BlockPos rpos, BlockEntity te) {
      MultiBufferSource buffer = Minecraft.getInstance().renderBuffers().bufferSource();
      LocalPlayer player = Minecraft.getInstance().player;
      if (rpos != null && rpos != BlockPos.ZERO && !(rpos.distSqr(player.blockPosition()) > 1000000.0)) {
         TileBuilder tile = (TileBuilder)te;
         SchematicWrapper schem = tile.getSchematic();
         if (schem != null) {
            matrixStack.pushPose();
            matrixStack.translate(1.0F, tile.yOffest, 1.0F);
            if (!TileBuilder.Compiled) {
               BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();

               try {
                  for (int i = 0; i < schem.size && i < 25000; i++) {
                     BlockState state = schem.schema.getBlockState(i);
                     if (state.getRenderShape() != RenderShape.INVISIBLE && state.getRenderShape() == RenderShape.MODEL) {
                        int posX = i % schem.schema.getWidth();
                        int posZ = (i - posX) / schem.schema.getWidth() % schem.schema.getLength();
                        int posY = ((i - posX) / schem.schema.getWidth() - posZ) / schem.schema.getLength();
                        BlockPos pos = schem.rotatePos(posX, posY, posZ, tile.rotation);
                        matrixStack.pushPose();
                        matrixStack.translate(pos.getX(), pos.getY(), pos.getZ());
                        state = schem.rotationState(state, tile.rotation);

                        try {
                           BakedModel ibakedmodel = dispatcher.getBlockModel(state);
                           BufferBuilder builder = (BufferBuilder)buffer.getBuffer(ItemBlockRenderTypes.getRenderType(state, false));
                           dispatcher.getModelRenderer()
                              .renderModel(matrixStack.last(), builder, state, ibakedmodel, 1.0F, 1.0F, 1.0F, 15728880, OverlayTexture.NO_OVERLAY);
                        } catch (Exception e) {
                           e.printStackTrace();
                        } finally {
                           matrixStack.popPose();
                        }
                     }
                  }
               } catch (Exception e) {
                  LogWriter.error("Error preview builder block", e);
               } finally {
                  ;
               }
            }

            if (tile.rotation % 2 == 0) {
               drawSelectionBox(matrixStack, buffer, new BlockPos(schem.schema.getWidth(), schem.schema.getHeight(), schem.schema.getLength()));
            } else {
               drawSelectionBox(matrixStack, buffer, new BlockPos(schem.schema.getLength(), schem.schema.getHeight(), schem.schema.getWidth()));
            }

            matrixStack.popPose();
         }
      }
   }

   public static void post(LivingEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
      MarkData data = MarkData.get(entity);
      Player player = Minecraft.getInstance().player;

      for (MarkData.Mark m : data.marks) {
         if (m.getType() != 0 && m.availability.isAvailable(player)) {
            MarkRenderer.render(entity, poseStack, buffer, packedLight, m);
            break;
         }
      }
   }

   @SubscribeEvent
   public void playSound(PlaySoundEvent event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc != null && mc.level != null && mc.getConnection() != null && event != null && event.getSound() != null) {
         SoundInstance sound = event.getSound();
         Packets.sendServer(new SPacketPlayerSoundPlays(sound.getLocation().toString(), sound.getSource().getName(), sound.isLooping()));
      }
   }

   @OnlyIn(Dist.CLIENT)
   @SubscribeEvent(priority = EventPriority.LOWEST)
   public void guiPostInit(Post event) {
      if (event.getScreen() instanceof InventoryScreen screen && CustomNpcs.InventoryGuiEnabled) {
         event.addListener(new InventoryTabVanilla().init(screen));
         event.addListener(new InventoryTabFactions().init(screen));
         event.addListener(new InventoryTabQuests().init(screen));
      }
   }

   public static void drawSelectionBox(PoseStack matrixStack, MultiBufferSource buffer, BlockPos pos) {
      matrixStack.pushPose();
      AABB bb = new AABB(BlockPos.ZERO.getCenter(), pos.getCenter());
      matrixStack.translate(0.001F, 0.001F, 0.001F);
      LevelRenderer.renderLineBox(matrixStack, buffer.getBuffer(RenderType.lines()), bb, 1.0F, 0.0F, 0.0F, 1.0F);
      matrixStack.popPose();
   }
}
