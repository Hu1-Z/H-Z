package net.mcreator.createstuffadditions.item;

import com.google.common.collect.Iterables;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.mcreator.createstuffadditions.client.model.Modelandesite_jetpack;
import net.mcreator.createstuffadditions.init.CreateSaModItems;
import net.mcreator.createstuffadditions.network.CreateSaModVariables;
import net.mcreator.createstuffadditions.procedures.AndesitePropelerBodyTickEventProcedure;
import net.mcreator.createstuffadditions.procedures.LocalizationHandlerProcedure;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.ArmorMaterial.Layer;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(bus = Bus.MOD)
public abstract class AndesiteJetpackItem extends ArmorItem {
   public static Holder<ArmorMaterial> ARMOR_MATERIAL = null;

   @SubscribeEvent
   public static void registerArmorMaterial(RegisterEvent event) {
      event.register(
         Registries.ARMOR_MATERIAL,
         registerHelper -> {
            ArmorMaterial armorMaterial = new ArmorMaterial(
               (Map)Util.make(new EnumMap(Type.class), map -> {
                  map.put(Type.BOOTS, 2);
                  map.put(Type.LEGGINGS, 5);
                  map.put(Type.CHESTPLATE, 6);
                  map.put(Type.HELMET, 2);
                  map.put(Type.BODY, 6);
               }),
               9,
               DeferredHolder.create(Registries.SOUND_EVENT, ResourceLocation.parse("item.armor.equip_netherite")),
               () -> Ingredient.of(new ItemStack[]{new ItemStack(Items.IRON_INGOT), new ItemStack(Blocks.ANDESITE)}),
               List.of(new Layer(ResourceLocation.parse("create_sa:invisible"))),
               0.0F,
               0.0F
            );
            registerHelper.register(ResourceLocation.parse("create_sa:andesite_jetpack"), armorMaterial);
            ARMOR_MATERIAL = BuiltInRegistries.ARMOR_MATERIAL.wrapAsHolder(armorMaterial);
         }
      );
   }

   @SubscribeEvent
   public static void registerItemExtensions(RegisterClientExtensionsEvent event) {
      event.registerItem(
         new IClientItemExtensions() {
            @OnlyIn(Dist.CLIENT)
            public HumanoidModel getHumanoidArmorModel(LivingEntity living, ItemStack stack, EquipmentSlot slot, HumanoidModel defaultModel) {
               HumanoidModel armorModel = new HumanoidModel(
                  new ModelPart(
                     Collections.emptyList(),
                     Map.of(
                        "body",
                        (new Modelandesite_jetpack(Minecraft.getInstance().getEntityModels().bakeLayer(Modelandesite_jetpack.LAYER_LOCATION))).body,
                        "left_arm",
                        (new Modelandesite_jetpack(Minecraft.getInstance().getEntityModels().bakeLayer(Modelandesite_jetpack.LAYER_LOCATION))).leftarm,
                        "right_arm",
                        (new Modelandesite_jetpack(Minecraft.getInstance().getEntityModels().bakeLayer(Modelandesite_jetpack.LAYER_LOCATION))).rightarm,
                        "head",
                        new ModelPart(Collections.emptyList(), Collections.emptyMap()),
                        "hat",
                        new ModelPart(Collections.emptyList(), Collections.emptyMap()),
                        "right_leg",
                        new ModelPart(Collections.emptyList(), Collections.emptyMap()),
                        "left_leg",
                        new ModelPart(Collections.emptyList(), Collections.emptyMap())
                     )
                  )
               );
               armorModel.crouching = living.isShiftKeyDown();
               armorModel.riding = defaultModel.riding;
               armorModel.young = living.isBaby();
               return armorModel;
            }
         },
         new Item[]{(Item)CreateSaModItems.ANDESITE_JETPACK_CHESTPLATE.get()}
      );
   }

   public AndesiteJetpackItem(Type type, Properties properties) {
      super(ARMOR_MATERIAL, type, properties);
   }

   public static class Chestplate extends AndesiteJetpackItem {
      public Chestplate() {
         super(Type.CHESTPLATE, new Properties().stacksTo(1));
      }

      public boolean isBarVisible(ItemStack stack) {
         return true;
      }

      @OnlyIn(Dist.CLIENT)
      public int getBarWidth(ItemStack stack) {
         Entity entity = Minecraft.getInstance().player != null ? Minecraft.getInstance().player : null;
         IFluidHandlerItem handler = (IFluidHandlerItem)stack.getCapability(FluidHandler.ITEM);
         if (handler == null) {
            return 0;
         }

         int amount = Math.round(handler.getFluidInTank(0).getAmount() * 0.1F);
         float capacity = 1600.0F;
         if (entity != null) {
            capacity = (float)Math.round(CreateSaModVariables.MapVariables.get(entity.level()).gadgetCapacity);
         }

         int width = (int)(amount / capacity * 13.0F);
         return Math.min(width, 13);
      }

      public int getBarColor(ItemStack stack) {
         return 16099696;
      }

      @OnlyIn(Dist.CLIENT)
      public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> list, TooltipFlag flag) {
         Level world = context.level();
         IFluidHandlerItem handler = (IFluidHandlerItem)stack.getCapability(FluidHandler.ITEM);
         int fuel = 0;
         if (handler != null) {
            fuel = Math.round(handler.getFluidInTank(0).getAmount() * 0.1F);
         }

         int max = world != null ? (int)Math.round(CreateSaModVariables.MapVariables.get(world).gadgetCapacity) : 1600;
         if (Screen.hasShiftDown()) {
            list.add(Component.literal(Component.translatable("item_desc.holdshift").getString().replace("§7", "§f")));
            list.add(Component.translatable("item_desc.holdctrl"));
            list.add(Component.literal(Component.translatable("item_desc.fuel").getString() + " §8" + fuel + "/" + max));
            list.add(Component.literal(" "));
            list.addAll(LocalizationHandlerProcedure.execute(Component.translatable("item_desc.andesite_jetpack.desc").getString(), 0));
         } else if (Screen.hasControlDown()) {
            list.add(Component.translatable("item_desc.holdshift"));
            list.add(Component.literal(Component.translatable("item_desc.holdctrl").getString().replace("§7", "§f")));
            list.add(Component.literal(Component.translatable("item_desc.fuel").getString() + " §8" + fuel + "/" + max));
            list.add(Component.literal(" "));
            list.add(Component.literal(Component.translatable("item_desc.jetpack.spaceinair").getString()));
            list.addAll(
               LocalizationHandlerProcedure.execute(
                  Component.translatable("item_desc.jetpack.desc2")
                     .getString()
                     .replace("%", Math.round(CreateSaModVariables.MapVariables.get(world).andesiteJetpackMaxHeight) + ""),
                  1
               )
            );
            list.add(Component.literal(Component.translatable("item_desc.jetpack.spacesneak").getString()));
            list.addAll(LocalizationHandlerProcedure.execute(Component.translatable("item_desc.jetpack.desc3").getString(), 1));
            list.add(Component.literal(Component.translatable("item_desc.jetpack.spacewater").getString()));
            list.addAll(LocalizationHandlerProcedure.execute(Component.translatable("item_desc.jetpack.desc4").getString(), 1));
         } else {
            list.add(Component.translatable("item_desc.holdshift"));
            list.add(Component.translatable("item_desc.holdctrl"));
            list.add(Component.literal(Component.translatable("item_desc.fuel").getString() + " §8" + fuel + "/" + max));
         }

         super.appendHoverText(stack, context, list, flag);
      }

      public boolean isEnchantable(ItemStack stack) {
         return true;
      }

      public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, Layer layer, boolean innerModel) {
         double tagRotate = 0.0;
         tagRotate = ((CustomData)stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("tagRotate");
         if (tagRotate == 2.0) {
            return ResourceLocation.parse("create_sa:textures/entities/andesite_jetpack/andesite_jetpack_2.png");
         } else if (tagRotate == 3.0) {
            return ResourceLocation.parse("create_sa:textures/entities/andesite_jetpack/andesite_jetpack_3.png");
         } else if (tagRotate == 4.0) {
            return ResourceLocation.parse("create_sa:textures/entities/andesite_jetpack/andesite_jetpack_4.png");
         } else if (tagRotate == 5.0) {
            return ResourceLocation.parse("create_sa:textures/entities/andesite_jetpack/andesite_jetpack_5.png");
         } else if (tagRotate == 6.0) {
            return ResourceLocation.parse("create_sa:textures/entities/andesite_jetpack/andesite_jetpack_6.png");
         } else if (tagRotate == 7.0) {
            return ResourceLocation.parse("create_sa:textures/entities/andesite_jetpack/andesite_jetpack_7.png");
         } else {
            return tagRotate == 8.0
               ? ResourceLocation.parse("create_sa:textures/entities/andesite_jetpack/andesite_jetpack_8.png")
               : ResourceLocation.parse("create_sa:textures/entities/andesite_jetpack/andesite_jetpack_1.png");
         }
      }

      protected void playSound(Player player, SoundEvent soundEvent) {
         player.playSound(soundEvent, 0.8F, 0.8F + player.level().getRandom().nextFloat() * 0.1F);
      }

      public void inventoryTick(ItemStack itemstack, Level world, Entity entity, int slot, boolean selected) {
         super.inventoryTick(itemstack, world, entity, slot, selected);
         if (entity instanceof Player player && Iterables.contains(player.getArmorSlots(), itemstack)) {
            AndesitePropelerBodyTickEventProcedure.execute(world, entity.getX(), entity.getY(), entity.getZ(), entity, itemstack);
         }
      }
   }
}
