package ru.liko.warbornrenewed.content.armorset;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import ru.liko.warbornrenewed.config.WarbornConfig;
import ru.liko.warbornrenewed.registry.ModDataComponents;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.util.GeckoLibUtil;

public class WarbornArmorItem extends ArmorItem implements GeoItem {
   public static final String TAG_NVG = "nvg";
   public static final String TAG_THERMAL = "thermal";
   public static final String TAG_DIGITAL = "digital";
   public static final String TAG_SIMPLE_NVG = "simple_nvg";
   public static final String TAG_GOGGLE = "goggle";
   public static final String NBT_NVG_DOWN = "nvg_down";
   public static final String NBT_HELMET_OPEN = "helmet_top_open";
   private final String itemId;
   private final ArmorVisualSpec visuals;
   private final ArmorBonesSpec bones;
   private final List<ArmorAttributeSpec> attributes;
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private final List<String> visionCapabilities = new ArrayList<>();

   public WarbornArmorItem(
      String itemId,
      Holder<ArmorMaterial> material,
      Type type,
      Properties properties,
      ArmorVisualSpec visuals,
      ArmorBonesSpec bones,
      List<ArmorAttributeSpec> attributes
   ) {
      super(material, type, properties);
      this.itemId = Objects.requireNonNull(itemId, "itemId");
      this.visuals = Objects.requireNonNull(visuals, "visuals");
      this.bones = Objects.requireNonNull(bones, "bones");
      this.attributes = List.copyOf(attributes);
   }

   public void addVisionCapability(String capability) {
      if (!this.visionCapabilities.contains(capability)) {
         this.visionCapabilities.add(capability);
      }
   }

   public boolean hasVisionCapability(String capability) {
      return this.visionCapabilities.contains(capability);
   }

   @NotNull
   public Holder<SoundEvent> getEquipSound() {
      return Holder.direct(SoundEvents.EMPTY);
   }

   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      consumer.accept(new IClientItemExtensions() {
         private WarbornArmorRenderer renderer;

         public HumanoidModel<?> getHumanoidArmorModel(LivingEntity livingEntity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> defaultModel) {
            if (this.renderer == null) {
               this.renderer = new WarbornArmorRenderer(WarbornArmorItem.this.visuals, WarbornArmorItem.this.bones);
            }

            this.renderer.prepForRender(livingEntity, stack, slot, defaultModel);
            return this.renderer;
         }
      });
   }

   public void registerControllers(ControllerRegistrar controllers) {
      if (this.getType() == Type.HELMET && this.visuals.animation() != null) {
         controllers.add(new AnimationController(this, "nvg_toggle", 0, state -> {
            ItemStack stack = (ItemStack)state.getData(DataTickets.ITEMSTACK);
            Entity rawEntity = (Entity)state.getData(DataTickets.ENTITY);
            if (rawEntity instanceof LivingEntity entity && !(entity instanceof ArmorStand)) {
               boolean nvgDown = isNVGDown(stack);
               String animationName = nvgDown ? "nvg_down" : "nvg_up";
               state.setAnimation(RawAnimation.begin().thenPlayAndHold(animationName));
               return PlayState.CONTINUE;
            } else {
               return PlayState.STOP;
            }
         }));
      }
   }

   public void setNVGUp(ItemStack stack, boolean up) {
      setNVGDown(stack, !up);
   }

   public boolean isNVGUp(ItemStack stack) {
      return !isNVGDown(stack);
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag isAdvanced) {
      ResourceLocation matLoc = this.getMaterial()
         .unwrapKey()
         .<ResourceLocation>map(ResourceKey::location)
         .orElse(ResourceLocation.parse("warbornrenewed:unknown"));
      String materialName = matLoc.getPath();
      String materialKey = "material.warbornrenewed." + materialName;
      Component materialDisplayName = Component.translatable(materialKey).withStyle(ChatFormatting.GOLD);
      tooltipComponents.add(Component.empty());
      tooltipComponents.add(Component.translatable("tooltip.warbornrenewed.material", new Object[]{materialDisplayName}).withStyle(ChatFormatting.GRAY));
      if (!this.attributes.isEmpty()) {
         tooltipComponents.add(Component.empty());
         tooltipComponents.add(Component.translatable("tooltip.warbornrenewed.attributes").withStyle(ChatFormatting.AQUA));

         for (ArmorAttributeSpec spec : this.attributes) {
            double val = spec.value();
            String descId = spec.attribute().getDescriptionId();
            ChatFormatting valColor = val > 0.0 ? ChatFormatting.GREEN : ChatFormatting.RED;
            if (descId.contains("protection_class")) {
               String valStr = String.valueOf((int)val);
               valColor = ChatFormatting.GOLD;
               tooltipComponents.add(
                  Component.literal("  ")
                     .append(
                        Component.translatable("tooltip.warbornrenewed.protection_class", new Object[]{Component.literal(valStr).withStyle(valColor)})
                           .withStyle(ChatFormatting.GRAY)
                     )
               );
            } else {
               String valStr;
               if (Math.abs(val) <= 2.0) {
                  valStr = String.format("%+.0f%%", val * 100.0);
               } else {
                  valStr = String.format("%+.1f", val);
               }

               tooltipComponents.add(
                  Component.literal("  ")
                     .append(Component.translatable(descId).withStyle(ChatFormatting.GRAY))
                     .append(": ")
                     .append(Component.literal(valStr).withStyle(valColor))
               );
            }
         }
      }

      if (this.getType() == Type.HELMET && this.hasAnyVisionCapability()) {
         tooltipComponents.add(Component.empty());
         tooltipComponents.add(
            Component.translatable("tooltip.warbornrenewed.vision_capabilities").withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.BOLD})
         );
         if (this.hasVisionCapability("nvg")) {
            tooltipComponents.add(Component.literal("  ► ").append(Component.translatable("tooltip.warbornrenewed.vision.nvg")).withStyle(ChatFormatting.GREEN));
         }

         if (this.hasVisionCapability("thermal")) {
            tooltipComponents.add(
               Component.literal("  ► ").append(Component.translatable("tooltip.warbornrenewed.vision.thermal")).withStyle(ChatFormatting.LIGHT_PURPLE)
            );
         }

         if (this.hasVisionCapability("nvg")) {
            boolean nvgDown = isNVGDown(stack);
            Component statusKey = nvgDown
               ? Component.translatable("tooltip.warbornrenewed.nvg.down").withStyle(ChatFormatting.GREEN)
               : Component.translatable("tooltip.warbornrenewed.nvg.up").withStyle(ChatFormatting.RED);
            tooltipComponents.add(Component.translatable("tooltip.warbornrenewed.nvg.status", new Object[]{statusKey}).withStyle(ChatFormatting.GRAY));
         }
      }
   }

   public boolean hasAnyVisionCapability() {
      return !this.visionCapabilities.isEmpty();
   }

   public static boolean isNVGDown(ItemStack stack) {
      Boolean value = (Boolean)stack.get((DataComponentType)ModDataComponents.NVG_DOWN.get());
      return value != null && value;
   }

   public static void toggleNVG(ItemStack stack) {
      boolean current = isNVGDown(stack);
      setNVGDown(stack, !current);
   }

   public static void setNVGDown(ItemStack stack, boolean down) {
      stack.set((DataComponentType)ModDataComponents.NVG_DOWN.get(), down);
   }

   public static boolean isHelmetOpen(ItemStack stack) {
      Boolean value = (Boolean)stack.get((DataComponentType)ModDataComponents.HELMET_OPEN.get());
      return value != null && value;
   }

   public static void toggleHelmet(ItemStack stack) {
      boolean current = isHelmetOpen(stack);
      setHelmetOpen(stack, !current);
   }

   public static void setHelmetOpen(ItemStack stack, boolean open) {
      stack.set((DataComponentType)ModDataComponents.HELMET_OPEN.get(), open);
   }

   public String getItemId() {
      return this.itemId;
   }

   public ArmorVisualSpec getVisuals() {
      return this.visuals;
   }

   @Nullable
   public ResourceLocation getNvgShader() {
      return this.visuals.nvgShader();
   }

   public ArmorBonesSpec getBones() {
      return this.bones;
   }

   public boolean isDamageable(ItemStack stack) {
      return (Boolean)WarbornConfig.COMMON.armorIsDamageable.get();
   }

   public void cycleVariant(ItemStack stack) {
      if (!this.visuals.variants().isEmpty()) {
         List<String> keys = new ArrayList<>(this.visuals.variants().keySet());
         Collections.sort(keys);
         List<String> allVariants = new ArrayList<>();
         allVariants.add("");
         allVariants.addAll(keys);
      }
   }

   public String getVariant(ItemStack stack) {
      String variant = (String)stack.get((DataComponentType)ModDataComponents.ARMOR_VARIANT.get());
      return variant != null ? variant : "";
   }
}
