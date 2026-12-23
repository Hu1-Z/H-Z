package frontline.combat.fcp;

import com.mojang.logging.LogUtils;
import frontline.combat.fcp.client.VehicleInventoryKeyHandler;
import frontline.combat.fcp.client.screen.FCPConfigScreen;
import frontline.combat.fcp.init.ModBlockEntities;
import frontline.combat.fcp.init.ModBlocks;
import frontline.combat.fcp.init.ModEntities;
import frontline.combat.fcp.init.ModItems;
import frontline.combat.fcp.init.ModMenus;
import frontline.combat.fcp.init.ModParticleTypes;
import frontline.combat.fcp.init.ModSounds;
import frontline.combat.fcp.init.ModTabs;
import frontline.combat.fcp.network.FCPNetwork;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteractSpecific;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

@Mod("fcp")
public class FCP {
   public static final String MODID = "fcp";
   private static final Logger LOGGER = LogUtils.getLogger();

   public FCP(IEventBus modEventBus, ModContainer container) {
      container.registerConfig(Type.COMMON, FCPConfig.SPEC);
      ModEntities.register(modEventBus);
      ModBlocks.REGISTRY.register(modEventBus);
      ModBlockEntities.REGISTRY.register(modEventBus);
      ModItems.REGISTRY.register(modEventBus);
      ModParticleTypes.PARTICLE_TYPES.register(modEventBus);
      ModSounds.REGISTRY.register(modEventBus);
      ModTabs.TABS.register(modEventBus);
      ModMenus.MENUS.register(modEventBus);
      modEventBus.addListener(FCPNetwork::register);
      modEventBus.addListener(this::clientSetup);
      NeoForge.EVENT_BUS.addListener(this::onItemTooltip);
   }

   public static void runOnClient(Supplier<Runnable> task) {
      if (FMLEnvironment.dist == Dist.CLIENT) {
         task.get().run();
      }
   }

   @Nullable
   public static CompoundTag blockEntityData(ItemStack stack) {
      CustomData data = (CustomData)stack.get(DataComponents.BLOCK_ENTITY_DATA);
      return data == null ? null : data.copyTag();
   }

   private void clientSetup(FMLClientSetupEvent event) {
      event.enqueueWork(() -> runOnClient(() -> () -> {
         VehicleInventoryKeyHandler.register();
         FCPConfigScreen.registerConfigScreen();
      }));
   }

   private void onItemTooltip(ItemTooltipEvent event) {
      if (event.getItemStack().getItem() instanceof BlockItem) {
         CompoundTag tag = blockEntityData(event.getItemStack());
         if (tag != null && tag.contains("EntityType")) {
            String entityType = tag.getString("EntityType");
            if (entityType.startsWith("fcp:vdv_")) {
               event.getToolTip().add(Component.translatable("tooltip.fcp.usage_restriction").withStyle(ChatFormatting.RED));
            }
         }
      }
   }

   public static void cancelInteraction(PlayerInteractEvent event, InteractionResult result) {
      if (event instanceof EntityInteract e) {
         e.setCanceled(true);
         e.setCancellationResult(result);
      } else if (event instanceof EntityInteractSpecific e) {
         e.setCanceled(true);
         e.setCancellationResult(result);
      }
   }

   public static ResourceLocation loc(String path) {
      return ResourceLocation.fromNamespaceAndPath("fcp", path);
   }
}
