package net.mcreator.createstuffadditions.item;

import com.google.common.collect.Iterables;
import com.simibubi.create.foundation.item.render.SimpleCustomRenderer;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.mcreator.createstuffadditions.client.model.Modelnetherite_jetpack;
import net.mcreator.createstuffadditions.init.CreateSaModItems;
import net.mcreator.createstuffadditions.item.renderer.SteamBarItemRenderer;
import net.mcreator.createstuffadditions.network.CreateSaModVariables;
import net.mcreator.createstuffadditions.procedures.LocalizationHandlerProcedure;
import net.mcreator.createstuffadditions.procedures.NetheriteJetpackChestplateTickEventProcedure;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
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
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(bus = Bus.MOD)
public abstract class NetheriteJetpackItem extends ArmorItem {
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
                  map.put(Type.CHESTPLATE, 8);
                  map.put(Type.HELMET, 2);
                  map.put(Type.BODY, 8);
               }),
               9,
               DeferredHolder.create(Registries.SOUND_EVENT, ResourceLocation.parse("item.armor.equip_netherite")),
               () -> Ingredient.of(new ItemStack[]{new ItemStack(Items.NETHERITE_INGOT)}),
               List.of(new Layer(ResourceLocation.parse("create_sa:invisible"))),
               3.0F,
               0.1F
            );
            registerHelper.register(ResourceLocation.parse("create_sa:netherite_jetpack"), armorMaterial);
            ARMOR_MATERIAL = BuiltInRegistries.ARMOR_MATERIAL.wrapAsHolder(armorMaterial);
         }
      );
   }

   @OnlyIn(Dist.CLIENT)
   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      final Item self = this;
      consumer.accept(
         new IClientItemExtensions() {
            private final IClientItemExtensions renderer = SimpleCustomRenderer.create(self, new SteamBarItemRenderer());

            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity living, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> defaultModel) {
               Modelnetherite_jetpack model = new Modelnetherite_jetpack(
                  Minecraft.getInstance().getEntityModels().bakeLayer(Modelnetherite_jetpack.LAYER_LOCATION)
               );
               HumanoidModel<?> armorModel = new HumanoidModel(
                  new ModelPart(
                     Collections.emptyList(),
                     Map.of(
                        "body",
                        model.body,
                        "left_arm",
                        model.leftarm,
                        "right_arm",
                        model.rightarm,
                        "head",
                        new ModelPart(Collections.emptyList(), Map.of()),
                        "hat",
                        new ModelPart(Collections.emptyList(), Map.of()),
                        "right_leg",
                        new ModelPart(Collections.emptyList(), Map.of()),
                        "left_leg",
                        new ModelPart(Collections.emptyList(), Map.of())
                     )
                  )
               );
               armorModel.crouching = living.isShiftKeyDown();
               armorModel.riding = defaultModel.riding;
               armorModel.young = living.isBaby();
               return armorModel;
            }

            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
               return this.renderer.getCustomRenderer();
            }
         }
      );
   }

   public NetheriteJetpackItem(Type type, Properties properties) {
      super(ARMOR_MATERIAL, type, properties);
   }

   public static class Chestplate extends NetheriteJetpackItem {
      public Chestplate() {
         super(Type.CHESTPLATE, new Properties().stacksTo(1).fireResistant());
      }

      public boolean canElytraFly(ItemStack stack, LivingEntity entity) {
         ItemStack relativeStack = new ItemStack((ItemLike)CreateSaModItems.BRASS_JETPACK_CHESTPLATE.get());
         relativeStack.applyComponents(stack.getComponents());
         return entity.isInLava()
               && ((CustomData)stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("tagFuel") > 0.0
               && ((CustomData)stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("tagWater") > 0.0
            || relativeStack.canElytraFly(entity);
      }

      public boolean elytraFlightTick(ItemStack stack, LivingEntity entity, int flightTicks) {
         if (!entity.level().isClientSide) {
            int nextFlightTick = flightTicks + 1;
            if (nextFlightTick % 10 == 0) {
               entity.gameEvent(GameEvent.ELYTRA_GLIDE);
            }
         }

         return true;
      }

      public boolean makesPiglinsNeutral(ItemStack stack, LivingEntity wearer) {
         return true;
      }

      public boolean isBarVisible(ItemStack stack) {
         return false;
      }

      public int getBarColor(ItemStack stack) {
         return 16777215;
      }

      @OnlyIn(Dist.CLIENT)
      public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> list, TooltipFlag flag) {
         Level world = context.level();
         IFluidHandlerItem handler = (IFluidHandlerItem)stack.getCapability(FluidHandler.ITEM);
         int fuel = 0;
         int water = 0;
         if (handler != null) {
            fuel = Math.round(handler.getFluidInTank(0).getAmount() * 0.1F);
            water = Math.round(handler.getFluidInTank(1).getAmount() * 0.1F);
         }

         int max = world != null ? (int)Math.round(CreateSaModVariables.MapVariables.get(world).gadgetCapacity) : 1600;
         if (Screen.hasShiftDown()) {
            list.add(Component.translatable("item_desc.holdshift"));
            list.add(Component.translatable("item_desc.holdctrl"));
            list.add(Component.literal(Component.translatable("item_desc.fuel").getString() + " §8" + fuel + "/" + max));
            list.add(Component.literal(Component.translatable("item_desc.water").getString() + " §8" + water + "/" + max));
            list.add(Component.literal(" "));
            list.addAll(LocalizationHandlerProcedure.execute(Component.translatable("item_desc.brass_jetpack.desc").getString(), 0));
         } else if (Screen.hasControlDown()) {
            list.add(Component.translatable("item_desc.holdshift"));
            list.add(Component.literal(Component.translatable("item_desc.holdctrl").getString().replace("§7", "§f")));
            list.add(Component.literal(Component.translatable("item_desc.fuel").getString() + " §8" + fuel + "/" + max));
            list.add(Component.literal(Component.translatable("item_desc.water").getString() + " §8" + water + "/" + max));
            list.add(Component.literal(" "));
            list.add(Component.literal(Component.translatable("item_desc.jetpack.spaceinair").getString()));
            list.addAll(
               LocalizationHandlerProcedure.execute(
                  Component.translatable("item_desc.jetpack.desc2")
                     .getString()
                     .replace("%", Math.round(CreateSaModVariables.MapVariables.get(world).netheriteJetpackMaxHeight) + ""),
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
            list.add(Component.literal(Component.translatable("item_desc.water").getString() + " §8" + water + "/" + max));
         }

         super.appendHoverText(stack, context, list, flag);
      }

      public boolean isEnchantable(ItemStack stack) {
         return true;
      }

      public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, Layer layer, boolean innerModel) {
         return ResourceLocation.parse("create_sa:textures/entities/netherite_jetpack.png");
      }

      protected void playSound(Player player, SoundEvent soundEvent) {
         player.playSound(soundEvent, 0.8F, 0.8F + player.level().getRandom().nextFloat() * 0.1F);
      }

      public void inventoryTick(ItemStack itemstack, Level world, Entity entity, int slot, boolean selected) {
         super.inventoryTick(itemstack, world, entity, slot, selected);
         if (entity instanceof Player player && Iterables.contains(player.getArmorSlots(), itemstack)) {
            NetheriteJetpackChestplateTickEventProcedure.execute(world, entity.getX(), entity.getY(), entity.getZ(), entity, itemstack);
         }
      }
   }
}
