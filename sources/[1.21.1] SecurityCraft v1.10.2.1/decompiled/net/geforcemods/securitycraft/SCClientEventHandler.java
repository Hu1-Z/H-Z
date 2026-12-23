package net.geforcemods.securitycraft;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.geforcemods.securitycraft.blockentities.BlockChangeDetectorBlockEntity;
import net.geforcemods.securitycraft.blockentities.SecurityCameraBlockEntity;
import net.geforcemods.securitycraft.blocks.SecurityCameraBlock;
import net.geforcemods.securitycraft.entity.camera.CameraClientChunkCacheExtension;
import net.geforcemods.securitycraft.entity.camera.CameraViewAreaExtension;
import net.geforcemods.securitycraft.entity.camera.FrameFeedHandler;
import net.geforcemods.securitycraft.items.CameraMonitorItem;
import net.geforcemods.securitycraft.misc.BlockEntityTracker;
import net.geforcemods.securitycraft.misc.CameraRedstoneModuleState;
import net.geforcemods.securitycraft.misc.KeyBindings;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.TooltipProvider;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.event.InputEvent.InteractionKeyMappingTriggered;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.level.ChunkEvent.Unload;
import net.neoforged.neoforge.registries.DeferredHolder;

@EventBusSubscriber(modid = "securitycraft", value = Dist.CLIENT)
public class SCClientEventHandler {
   public static final ResourceLocation BACKGROUND_SPRITE = SecurityCraft.resLoc("hud/camera/background");
   public static final ResourceLocation LIVE_SPRITE = SecurityCraft.resLoc("hud/camera/live");
   public static final ResourceLocation NIGHT_VISION_INACTIVE_SPRITE = SecurityCraft.resLoc("hud/camera/night_vision_inactive");
   public static final ResourceLocation REDSTONE_MODULE_NOT_PRESENT_SPRITE = SecurityCraft.resLoc("hud/camera/redstone_module_not_present");
   public static final ResourceLocation REDSTONE_MODULE_PRESENT_SPRITE = SecurityCraft.resLoc("hud/camera/redstone_module_present");
   public static final ResourceLocation NIGHT_VISION = SecurityCraft.mcResLoc("textures/mob_effect/night_vision.png");
   public static final ItemStack REDSTONE = new ItemStack(Items.REDSTONE);
   private static final Component REDSTONE_NOTE = Utils.localize("gui.securitycraft:camera.toggleRedstoneNote");
   private static final Component SMART_MODULE_NOTE = Utils.localize("gui.securitycraft:camera.smartModuleNote");
   private static final SCClientEventHandler.CameraKeyInfoEntry[] CAMERA_KEY_INFO_LIST = new SCClientEventHandler.CameraKeyInfoEntry[]{
      new SCClientEventHandler.CameraKeyInfoEntry(
         () -> true,
         options -> Utils.localize(
            "gui.securitycraft:camera.lookAround",
            options.keyUp.getTranslatedKeyMessage(),
            options.keyLeft.getTranslatedKeyMessage(),
            options.keyDown.getTranslatedKeyMessage(),
            options.keyRight.getTranslatedKeyMessage()
         ),
         $ -> true
      ),
      new SCClientEventHandler.CameraKeyInfoEntry(
         () -> true, options -> Utils.localize("gui.securitycraft:camera.exit", options.keyShift.getTranslatedKeyMessage()), $ -> true
      ),
      new SCClientEventHandler.CameraKeyInfoEntry(
         () -> true,
         $ -> Utils.localize(
            "gui.securitycraft:camera.zoom", KeyBindings.cameraZoomIn.getTranslatedKeyMessage(), KeyBindings.cameraZoomOut.getTranslatedKeyMessage()
         ),
         $ -> true
      ),
      new SCClientEventHandler.CameraKeyInfoEntry(
         ConfigHandler.SERVER.allowCameraNightVision::get,
         $ -> Utils.localize("gui.securitycraft:camera.activateNightVision", KeyBindings.cameraActivateNightVision.getTranslatedKeyMessage()),
         $ -> true
      ),
      new SCClientEventHandler.CameraKeyInfoEntry(
         () -> true,
         $ -> Utils.localize("gui.securitycraft:camera.toggleRedstone", KeyBindings.cameraEmitRedstone.getTranslatedKeyMessage()),
         be -> be.isModuleEnabled(ModuleType.REDSTONE)
      ),
      new SCClientEventHandler.CameraKeyInfoEntry(() -> true, $ -> REDSTONE_NOTE, be -> be.isModuleEnabled(ModuleType.REDSTONE)),
      new SCClientEventHandler.CameraKeyInfoEntry(
         () -> true,
         $ -> Utils.localize("gui.securitycraft:camera.setDefaultViewingDirection", KeyBindings.setDefaultViewingDirection.getTranslatedKeyMessage()),
         be -> be.isModuleEnabled(ModuleType.SMART)
      ),
      new SCClientEventHandler.CameraKeyInfoEntry(() -> true, $ -> SMART_MODULE_NOTE, be -> be.isModuleEnabled(ModuleType.SMART))
   };
   private static final List<DeferredHolder<DataComponentType<?>, ? extends DataComponentType<? extends TooltipProvider>>> COMPONENTS_WITH_GLOBAL_TOOLTIP = List.of(
      SCContent.OWNER_DATA, SCContent.NOTES
   );
   private static float cameraInfoMessageTime;

   private SCClientEventHandler() {
   }

   @SubscribeEvent
   public static void onClientTickPost(Post event) {
      if (cameraInfoMessageTime >= 0.0F) {
         cameraInfoMessageTime--;
      }
   }

   @SubscribeEvent
   public static void onRenderLevelStage(RenderLevelStageEvent event) {
      if (event.getStage() == Stage.AFTER_TRIPWIRE_BLOCKS) {
         Vec3 camPos = event.getCamera().getPosition();
         PoseStack pose = event.getPoseStack();
         Minecraft mc = Minecraft.getInstance();
         Level level = mc.level;
         VertexConsumer consumer = mc.renderBuffers().bufferSource().getBuffer(ClientHandler.OVERLAY_LINES);

         for (BlockPos bcdPos : BlockEntityTracker.BLOCK_CHANGE_DETECTOR.getTrackedBlockEntities(level)) {
            if (level.getBlockEntity(bcdPos) instanceof BlockChangeDetectorBlockEntity bcd && bcd.isShowingHighlights() && bcd.isOwnedBy(mc.player)) {
               int packedColor = bcd.getColor();
               float r = ARGB32.red(packedColor) / 255.0F;
               float g = ARGB32.green(packedColor) / 255.0F;
               float b = ARGB32.blue(packedColor) / 255.0F;

               for (BlockChangeDetectorBlockEntity.ChangeEntry changeEntry : bcd.getFilteredEntries()) {
                  BlockPos pos = changeEntry.pos();
                  pose.pushPose();
                  pose.translate(pos.getX() - camPos.x, pos.getY() - camPos.y, pos.getZ() - camPos.z);
                  LevelRenderer.renderLineBox(pose, consumer, 0.0, 0.0, 0.0, 1.0, 1.0, 1.0, r, g, b, 1.0F);
                  pose.popPose();
               }
            }
         }

         mc.renderBuffers().bufferSource().endBatch();
      }
   }

   @SubscribeEvent
   public static void renderHandEvent(RenderHandEvent event) {
      if (ClientHandler.isPlayerMountedOnCamera()) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onClickInput(InteractionKeyMappingTriggered event) {
      if (ClientHandler.isPlayerMountedOnCamera()) {
         Minecraft mc = Minecraft.getInstance();
         InteractionHand hand = event.getHand();
         if (mc.player.getItemInHand(hand).is((Item)SCContent.CAMERA_MONITOR.get()) && event.isUseItem()) {
            ((CameraMonitorItem)SCContent.CAMERA_MONITOR.get()).use(mc.level, mc.player, hand);
         }

         event.setCanceled(true);
         event.setSwingHand(false);
      }
   }

   @SubscribeEvent
   public static void onChunkUnload(Unload event) {
      if (event.getLevel().isClientSide()) {
         ChunkPos pos = event.getChunk().getPos();
         CameraViewAreaExtension.onChunkUnload(pos.x, pos.z);
      }
   }

   @SubscribeEvent
   public static void onLevelUnload(net.neoforged.neoforge.event.level.LevelEvent.Unload event) {
      FrameFeedHandler.removeAllFeeds();
      CameraClientChunkCacheExtension.clear();
      CameraViewAreaExtension.clear();
   }

   @SubscribeEvent
   public static void onItemTooltip(ItemTooltipEvent event) {
      ItemStack stack = event.getItemStack();
      TooltipContext ctx = event.getContext();
      List<Component> tooltip = event.getToolTip();
      TooltipFlag flag = event.getFlags();
      int nextIndex = 0;

      for (int i = 0; i < COMPONENTS_WITH_GLOBAL_TOOLTIP.size(); i++) {
         TooltipProvider tooltipProvider = (TooltipProvider)stack.get((Supplier)COMPONENTS_WITH_GLOBAL_TOOLTIP.get(i));
         if (tooltipProvider != null) {
            int index = nextIndex++ + 1;
            tooltipProvider.addToTooltip(ctx, line -> {
               if (index >= tooltip.size()) {
                  tooltip.add(line);
               } else {
                  tooltip.add(index, line);
               }
            }, flag);
         }
      }
   }

   public static void cameraOverlay(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
      Minecraft mc = Minecraft.getInstance();
      Level level = mc.level;
      BlockPos pos = mc.cameraEntity.blockPosition();
      Window window = mc.getWindow();
      int scaledWidth = window.getGuiScaledWidth();
      int scaledHeight = window.getGuiScaledHeight();
      if (!mc.options.hideGui && !mc.getDebugOverlay().showDebugScreen()) {
         if (level.getBlockEntity(pos) instanceof SecurityCameraBlockEntity be) {
            Font var24 = Minecraft.getInstance().font;
            Options options = Minecraft.getInstance().options;
            BlockState state = level.getBlockState(pos);
            long dayTime = Minecraft.getInstance().level.getDayTime();
            int hours24 = (int)((float)dayTime / 1000.0F + 6.0F) % 24;
            int hours = hours24 % 12;
            int minutes = (int)((float)dayTime / 16.666666F % 60.0F);
            String time = String.format("%02d:%02d %s", hours < 1 ? 12 : hours, minutes, hours24 < 12 ? "AM" : "PM");
            int timeY = 25;
            if (be.hasCustomName()) {
               Component cameraName = be.getCustomName();
               guiGraphics.drawString(var24, cameraName, scaledWidth - var24.width(cameraName) - 8, 25, 16777215, true);
               timeY += 10;
            }

            guiGraphics.drawString(var24, time, scaledWidth - var24.width(time) - 4, timeY, 16777215, true);
            if (cameraInfoMessageTime >= 0.0F) {
               float fadeOutPartialTick = Math.max(cameraInfoMessageTime + 1.0F - deltaTracker.getGameTimeDeltaPartialTick(false), 1.0F);
               int alpha = (int)Math.ceil(255.0F * Math.min(20.0F, fadeOutPartialTick) / 20.0F);
               int heightOffset = 10;

               for (int i = CAMERA_KEY_INFO_LIST.length - 1; i >= 0; i--) {
                  SCClientEventHandler.CameraKeyInfoEntry entry = CAMERA_KEY_INFO_LIST[i];
                  if (entry.enabled().get()) {
                     entry.drawString(options, guiGraphics, var24, scaledWidth, scaledHeight, heightOffset, be, alpha);
                     heightOffset += 10;
                  }
               }
            }

            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            guiGraphics.blitSprite(BACKGROUND_SPRITE, 5, 0, 90, 20);
            guiGraphics.blitSprite(LIVE_SPRITE, window.getGuiScaledWidth() - 70, 5, 65, 16);
            if (!mc.player.hasEffect(MobEffects.NIGHT_VISION)) {
               guiGraphics.blitSprite(NIGHT_VISION_INACTIVE_SPRITE, 28, 4, 16, 9);
            } else {
               guiGraphics.blit(NIGHT_VISION, 27, -1, 0.0F, 0.0F, 18, 18, 18, 18);
            }

            if (state.getSignal(level, pos, (Direction)state.getValue(SecurityCameraBlock.FACING)) == 0) {
               if (!be.isModuleEnabled(ModuleType.REDSTONE)) {
                  CameraRedstoneModuleState.NOT_INSTALLED.render(guiGraphics, 12, 2);
               } else {
                  CameraRedstoneModuleState.DEACTIVATED.render(guiGraphics, 12, 2);
               }
            } else {
               CameraRedstoneModuleState.ACTIVATED.render(guiGraphics, 12, 2);
            }
         }
      }
   }

   public static void resetCameraInfoMessageTime() {
      cameraInfoMessageTime = 200.0F;
   }

   public record CameraKeyInfoEntry(Supplier<Boolean> enabled, Function<Options, Component> text, Predicate<SecurityCameraBlockEntity> whiteText) {
      public void drawString(
         Options options, GuiGraphics guiGraphics, Font font, int scaledWidth, int scaledHeight, int heightOffset, SecurityCameraBlockEntity be, int alpha
      ) {
         Component text = this.text().apply(options);
         int textColor = this.whiteText().test(be) ? 16777215 : 16724855;
         guiGraphics.drawString(font, text, scaledWidth - font.width(text) - 8, scaledHeight - heightOffset, textColor + (alpha << 24), true);
      }
   }
}
