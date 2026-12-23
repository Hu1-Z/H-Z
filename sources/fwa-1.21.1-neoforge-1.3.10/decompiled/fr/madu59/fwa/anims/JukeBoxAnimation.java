package fr.madu59.fwa.anims;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import fr.madu59.fwa.compat.ModCompat;
import fr.madu59.fwa.config.SettingsManager;
import fr.madu59.fwa.rendering.AnimationRenderingContext;
import fr.madu59.fwa.utils.Curves;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class JukeBoxAnimation extends Animation {
   private final ItemStack discItemStack;
   private final BakedModel model;
   private final ItemRenderer itemRenderer;

   public JukeBoxAnimation(BlockPos position, double startTick, boolean oldIsOpen, boolean newIsOpen, BlockState oldState, BlockState newState) {
      super(position, startTick, oldIsOpen, newIsOpen, oldState, newState);
      ClientLevel level = Minecraft.getInstance().level;
      ItemStack itemStack = this.getDefaultMusicDisc();
      if (level.getBlockEntity(position) instanceof JukeboxBlockEntity jukeboxBlockEntity) {
         itemStack = jukeboxBlockEntity.getTheItem();
      }

      if (itemStack.isEmpty()) {
         IntegratedServer server = Minecraft.getInstance().getSingleplayerServer();
         if (server != null) {
            ServerLevel serverLevel = server.getLevel(level.dimension());
            if (serverLevel != null && serverLevel.getChunkAt(position).getBlockEntity(position) instanceof JukeboxBlockEntity jukeboxBlockEntity) {
               itemStack = jukeboxBlockEntity.getTheItem();
            }
         }
      }

      if (itemStack.isEmpty()) {
         itemStack = this.getDefaultMusicDisc();
      }

      this.discItemStack = itemStack;
      this.itemRenderer = Minecraft.getInstance().getItemRenderer();
      this.model = this.itemRenderer.getModel(this.discItemStack, level, null, position.hashCode());
   }

   @Override
   public double getAnimDuration() {
      return 10.0 / SettingsManager.JUKEBOX_SPEED.getValue();
   }

   @Override
   public double getLifeSpan() {
      return this.hasInfiniteAnimation() ? Double.MAX_VALUE : this.getAnimDuration();
   }

   @Override
   public <T extends Enum<T>> T getCurve() {
      return (T)SettingsManager.JUKEBOX_EASING.getValue();
   }

   @Override
   public boolean isEnabled(BlockState state) {
      return SettingsManager.JUKEBOX_STATE.getValue() && !ModCompat.isAmendmentsLoaded();
   }

   @Override
   public boolean hasInfiniteAnimation() {
      return SettingsManager.JUKEBOX_INFINITE.getValue();
   }

   @Override
   public boolean hideOriginalBlock() {
      return false;
   }

   private float getDeltaY(double nowTick) {
      float progress = (float)Curves.ease(this.getProgress(nowTick), this.getCurve());
      return this.hasInfiniteAnimation() ? 3.0F * progress / 4.0F : progress;
   }

   @Override
   public void render(AnimationRenderingContext context) {
      PoseStack poseStack = context.getPoseStack();
      float scale = 0.67F;
      int light = this.getRelativeLight(Direction.UP);
      float dy = this.getDeltaY(context.getNowTick());
      dy = this.newIsOpen ? 1.0F - dy : dy;
      poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
      poseStack.scale(scale, scale, 1.0F);
      poseStack.translate(-0.71875F, 1.1875F + dy, 0.5F);
      this.itemRenderer
         .render(this.discItemStack, ItemDisplayContext.FIXED, false, poseStack, context.getBufferSource(), light, OverlayTexture.NO_OVERLAY, this.model);
   }

   private ItemStack getDefaultMusicDisc() {
      LocalPlayer player = Minecraft.getInstance().player;
      return player != null && player.getMainHandItem().get(DataComponents.JUKEBOX_PLAYABLE) != null
         ? Minecraft.getInstance().player.getMainHandItem()
         : new ItemStack(Items.MUSIC_DISC_13);
   }
}
