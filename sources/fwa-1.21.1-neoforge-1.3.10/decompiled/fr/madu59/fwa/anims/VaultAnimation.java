package fr.madu59.fwa.anims;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import fr.madu59.fwa.compat.ModCompat;
import fr.madu59.fwa.config.SettingsManager;
import fr.madu59.fwa.rendering.AnimationRenderingContext;
import fr.madu59.fwa.utils.Curves;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.vault.VaultBlockEntity;
import net.minecraft.world.level.block.entity.vault.VaultState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;

public class VaultAnimation extends Animation {
   private final Direction facing = (Direction)this.defaultState.getValue(BlockStateProperties.HORIZONTAL_FACING);
   private final ItemStack keyItemStack;

   public VaultAnimation(BlockPos position, double startTick, boolean oldIsOpen, boolean newIsOpen, BlockState oldState, BlockState newState) {
      super(position, startTick, oldIsOpen, newIsOpen, oldState, newState);
      ItemStack defaultKeyStack = new ItemStack(Items.TRIAL_KEY);
      ItemStack itemStack = defaultKeyStack;
      if (Minecraft.getInstance().level.getBlockEntity(position) instanceof VaultBlockEntity vaultBlockEntity) {
         itemStack = vaultBlockEntity.getConfig().keyItem();
      }

      if (ItemStack.isSameItem(itemStack, defaultKeyStack) || itemStack.isEmpty()) {
         IntegratedServer server = Minecraft.getInstance().getSingleplayerServer();
         if (server != null) {
            ServerLevel serverLevel = server.getLevel(Minecraft.getInstance().level.dimension());
            if (serverLevel != null && serverLevel.getChunkAt(position).getBlockEntity(position) instanceof VaultBlockEntity vaultBlockEntity) {
               itemStack = vaultBlockEntity.getConfig().keyItem();
            }
         }
      }

      if (ItemStack.isSameItem(itemStack, defaultKeyStack) || itemStack.isEmpty()) {
         itemStack = ModCompat.getVaultKeyItem(newState.getBlock());
         if (ItemStack.isSameItem(itemStack, defaultKeyStack) || itemStack.isEmpty()) {
            itemStack = this.defaultState.getValue(BlockStateProperties.OMINOUS) ? new ItemStack(Items.OMINOUS_TRIAL_KEY) : new ItemStack(Items.TRIAL_KEY);
         }
      }

      this.keyItemStack = itemStack;
   }

   @Override
   public double getAnimDuration() {
      return 10.0;
   }

   @Override
   public double getLifeSpan() {
      return this.newIsOpen ? Double.MAX_VALUE : this.getAnimDuration();
   }

   @Override
   public <T extends Enum<T>> T getCurve() {
      return (T)SettingsManager.VAULT_EASING.getValue();
   }

   @Override
   public boolean isEnabled(BlockState state) {
      return SettingsManager.VAULT_STATE.getValue();
   }

   @Override
   public boolean hideOriginalBlock() {
      return false;
   }

   @Override
   public void updateBoundingBox() {
      this.boundingBox = new AABB(this.position.getCenter().add(-1.5, -1.5, -1.5), this.position.getCenter().add(1.5, 1.5, 1.5));
   }

   @Override
   public BlockState getDefaultState(BlockState state) {
      return (BlockState)state.setValue(BlockStateProperties.VAULT_STATE, VaultState.UNLOCKING);
   }

   private float getDistance(double nowTick) {
      float max = 0.1875F;
      float min = -0.1875F;
      float progress = (float)Curves.ease(this.getProgress(nowTick), this.getCurve());
      return this.oldIsOpen ? min + (max - min) * progress : max - (max - min) * progress;
   }

   private float getRotation(double nowTick) {
      double progress = Math.clamp((nowTick - (this.startTick + 2.0)) / this.getAnimDuration(), 0.0, 1.0);
      float max = 180.0F;
      float min = 900.0F;
      return this.oldIsOpen ? 180.0F : max - (max - min) * (float)Curves.ease(progress, Curves.Classic.EASE_IN_OUT_CUBIC);
   }

   @Override
   public void render(AnimationRenderingContext context) {
      PoseStack poseStack = context.getPoseStack();
      float scale = 1.0F;
      int light = this.getRelativeLight(this.facing);
      poseStack.translate(0.5F, 0.5F, 0.5F);
      float angle = this.facing.toYRot();
      poseStack.mulPose(Axis.YP.rotationDegrees(-angle));
      poseStack.scale(scale, scale, 1.0F);
      poseStack.translate(0.0F, 0.0F, 0.6F + this.getDistance(context.getNowTick()));
      poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F + this.getRotation(context.getNowTick())));
      poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
      poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
      ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
      BakedModel model = itemRenderer.getModel(this.keyItemStack, Minecraft.getInstance().level, null, this.position.hashCode());
      itemRenderer.render(this.keyItemStack, ItemDisplayContext.FIXED, false, poseStack, context.getBufferSource(), light, OverlayTexture.NO_OVERLAY, model);
   }
}
