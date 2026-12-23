package net.mehvahdjukaar.supplementaries.common.items;

import java.util.List;
import java.util.function.Supplier;
import net.mehvahdjukaar.moonlight.api.block.IColored;
import net.mehvahdjukaar.moonlight.api.client.LoomItemRenderer;
import net.mehvahdjukaar.moonlight.api.item.ILoomItem;
import net.mehvahdjukaar.moonlight.api.item.IThirdPersonAnimationProvider;
import net.mehvahdjukaar.supplementaries.client.renderers.FlagLoomRenderer;
import net.mehvahdjukaar.supplementaries.common.block.blocks.FlagBlock;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.block.Block;

public class FlagItem extends BlockItem implements IColored, ILoomItem, IThirdPersonAnimationProvider {
   public FlagItem(Block block, Properties properties) {
      super(block, properties);
   }

   public DyeColor getColor() {
      return ((FlagBlock)this.getBlock()).getColor();
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
      super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
      BannerItem.appendHoverTextFromBannerBlockEntityTag(stack, tooltipComponents);
   }

   public DyeColor getLoomBaseColor(ItemStack stack) {
      return this.getColor();
   }

   public ResourceLocation getLoomSlotIcon() {
      return ModTextures.FLAG_ICON;
   }

   public Supplier<LoomItemRenderer> getLoomRenderer() {
      return () -> FlagLoomRenderer.INSTANCE;
   }

   public <T extends LivingEntity> boolean poseRightArm(ItemStack stack, HumanoidModel<T> model, T entity, HumanoidArm mainHand) {
      holdPoleUp(model.rightArm, entity, 1);
      return true;
   }

   public <T extends LivingEntity> boolean poseLeftArm(ItemStack stack, HumanoidModel<T> model, T entity, HumanoidArm mainHand) {
      holdPoleUp(model.leftArm, entity, -1);
      return true;
   }

   private static void holdPoleUp(ModelPart arm, LivingEntity entity, int dir) {
      arm.xRot = -1.3F;
      arm.yRot = 0.0F;
      float partialTicks = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
      AnimationUtils.bobModelPart(arm, entity.tickCount + partialTicks, -dir);
   }
}
