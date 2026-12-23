package ru.liko.warbornrenewed.packs;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import ru.liko.warbornrenewed.platform.Services;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.util.GeckoLibUtil;

public class CustomPackArmorItem extends ArmorItem implements GeoItem {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private static final ResourceLocation FALLBACK_MODEL = ResourceLocation.parse("warbornrenewed:geo/default_armor.geo.json");
   private static final ResourceLocation FALLBACK_TEXTURE = ResourceLocation.parse("warbornrenewed:textures/armor/default.png");
   private static final ResourceLocation FALLBACK_ANIMATION = ResourceLocation.parse("warbornrenewed:animations/default.animation.json");

   public CustomPackArmorItem(Holder<ArmorMaterial> material, Type type, Properties properties) {
      super(material, type, properties);
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   public void registerControllers(ControllerRegistrar controllers) {
   }

   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      consumer.accept(new IClientItemExtensions() {
         private GeoArmorRenderer<CustomPackArmorItem> renderer;

         public HumanoidModel<?> getHumanoidArmorModel(LivingEntity livingEntity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> defaultModel) {
            if (this.renderer == null) {
               this.renderer = new CustomPackArmorItem.PackRenderer();
            }

            this.renderer.prepForRender(livingEntity, stack, slot, defaultModel);
            return this.renderer;
         }
      });
   }

   public Component getName(ItemStack stack) {
      String id = Services.ITEM_DATA.getArmorPackId(stack);
      if (id != null && !id.isEmpty()) {
         ArmorDef def = WarbornPackManager.getArmorDef(id);
         if (def != null) {
            String translationKey = "item.warbornrenewed.pack." + id.replace(":", ".");
            return Component.translatableWithFallback(translationKey, def.getDisplayName("en_us"));
         }
      }

      return super.getName(stack);
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag isAdvanced) {
      String id = Services.ITEM_DATA.getArmorPackId(stack);
      ArmorDef def = null;
      if (id != null && !id.isEmpty()) {
         def = WarbornPackManager.getArmorDef(id);
         if (def != null) {
            tooltipComponents.add(Component.translatable("tooltip.warbornrenewed.pack_id", new Object[]{id}).withStyle(ChatFormatting.DARK_GRAY));
         }
      }

      String materialName;
      if (def != null && def.getMaterial() != null && !def.getMaterial().isEmpty()) {
         materialName = def.getMaterial();
      } else {
         materialName = this.getMaterial()
            .unwrapKey()
            .<ResourceLocation>map(ResourceKey::location)
            .orElse(ResourceLocation.parse("warbornrenewed:unknown"))
            .getPath();
      }

      String materialKey = "material.warbornrenewed." + materialName;
      Component materialDisplayName = Component.translatable(materialKey).withStyle(ChatFormatting.GOLD);
      tooltipComponents.add(Component.translatable("tooltip.warbornrenewed.material", new Object[]{materialDisplayName}).withStyle(ChatFormatting.GRAY));
      super.appendHoverText(stack, context, tooltipComponents, isAdvanced);
   }

   public int getDefense(ItemStack stack) {
      String id = Services.ITEM_DATA.getArmorPackId(stack);
      if (id != null && !id.isEmpty()) {
         ArmorDef def = WarbornPackManager.getArmorDef(id);
         if (def != null) {
            return def.getDefense();
         }
      }

      return this.getDefense();
   }

   public float getToughness(ItemStack stack) {
      String id = Services.ITEM_DATA.getArmorPackId(stack);
      if (id != null && !id.isEmpty()) {
         ArmorDef def = WarbornPackManager.getArmorDef(id);
         if (def != null) {
            return def.getToughness();
         }
      }

      return this.getToughness();
   }

   public int getMaxDamage(ItemStack stack) {
      String id = Services.ITEM_DATA.getArmorPackId(stack);
      if (id != null && !id.isEmpty()) {
         ArmorDef def = WarbornPackManager.getArmorDef(id);
         if (def != null && def.getDurability() > 0) {
            return def.getDurability();
         }
      }

      return super.getMaxDamage(stack);
   }

   private static class PackModel extends GeoModel<CustomPackArmorItem> {
      public CustomPackArmorItem.PackRenderer renderer;

      private ArmorDef getDefFromStack() {
         if (this.renderer == null) {
            return null;
         } else {
            ItemStack stack = this.renderer.getCurrentStack();
            if (stack != null && !stack.isEmpty()) {
               String packId = Services.ITEM_DATA.getArmorPackId(stack);
               return packId != null && !packId.isEmpty() ? WarbornPackManager.getArmorDef(packId) : null;
            } else {
               return null;
            }
         }
      }

      private ResourceLocation buildResource(String raw, String requiredPrefix, String requiredSuffix) {
         ResourceLocation loc = ResourceLocation.parse(raw);
         String path = loc.getPath();
         if (!path.startsWith(requiredPrefix)) {
            path = requiredPrefix + path;
         }

         if (!path.endsWith(requiredSuffix)) {
            path = path + requiredSuffix;
         }

         return ResourceLocation.fromNamespaceAndPath(loc.getNamespace(), path);
      }

      public ResourceLocation getModelResource(CustomPackArmorItem animatable) {
         ArmorDef def = this.getDefFromStack();
         if (def != null && def.getModelId() != null) {
            try {
               return this.buildResource(def.getModelId(), "geo/", ".geo.json");
            } catch (Exception var4) {
            }
         }

         return CustomPackArmorItem.FALLBACK_MODEL;
      }

      public ResourceLocation getTextureResource(CustomPackArmorItem animatable) {
         ArmorDef def = this.getDefFromStack();
         if (def != null) {
            try {
               if (def.getTextureId() != null && !def.getTextureId().isEmpty()) {
                  return this.buildResource(def.getTextureId(), "textures/", ".png");
               }

               if (def.getModelId() != null) {
                  return this.buildResource(def.getModelId(), "textures/", ".png");
               }
            } catch (Exception var4) {
            }
         }

         return CustomPackArmorItem.FALLBACK_TEXTURE;
      }

      public ResourceLocation getAnimationResource(CustomPackArmorItem animatable) {
         ArmorDef def = this.getDefFromStack();
         if (def != null) {
            try {
               if (def.getAnimationId() != null && !def.getAnimationId().isEmpty()) {
                  return this.buildResource(def.getAnimationId(), "animations/", ".animation.json");
               }
            } catch (Exception var4) {
            }
         }

         return CustomPackArmorItem.FALLBACK_ANIMATION;
      }
   }

   private static class PackRenderer extends GeoArmorRenderer<CustomPackArmorItem> {
      public PackRenderer() {
         super(new CustomPackArmorItem.PackModel());
         ((CustomPackArmorItem.PackModel)this.getGeoModel()).renderer = this;
      }

      public ItemStack getCurrentStack() {
         return this.currentStack;
      }
   }
}
