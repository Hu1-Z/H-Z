package net.mcreator.createstuffadditions.init;

import javax.annotation.Nullable;
import net.mcreator.createstuffadditions.CreateSaMod;
import net.mcreator.createstuffadditions.world.inventory.BrassDroneGUIMenu;
import net.mcreator.createstuffadditions.world.inventory.VaultModuleGUIMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@EventBusSubscriber(bus = Bus.MOD)
public class CreateSaModMenus {
   public static final DeferredRegister<MenuType<?>> REGISTRY = DeferredRegister.create(Registries.MENU, "create_sa");
   public static final DeferredHolder<MenuType<?>, MenuType<BrassDroneGUIMenu>> BRASS_DRONE_GUI = REGISTRY.register(
      "brass_drone_gui", () -> IMenuTypeExtension.create(BrassDroneGUIMenu::new)
   );
   public static final DeferredHolder<MenuType<?>, MenuType<VaultModuleGUIMenu>> VAULT_MODULE_GUI = REGISTRY.register(
      "vault_module_gui", () -> IMenuTypeExtension.create(VaultModuleGUIMenu::new)
   );

   public static void setText(String boxname, String value, @Nullable ServerPlayer player) {
      if (player != null) {
         PacketDistributor.sendToPlayer(player, new CreateSaModMenus.GuiSyncMessage(boxname, value), new CustomPacketPayload[0]);
      } else {
         PacketDistributor.sendToAllPlayers(new CreateSaModMenus.GuiSyncMessage(boxname, value), new CustomPacketPayload[0]);
      }
   }

   @SubscribeEvent
   public static void init(FMLCommonSetupEvent event) {
      CreateSaMod.addNetworkMessage(
         CreateSaModMenus.GuiSyncMessage.TYPE, CreateSaModMenus.GuiSyncMessage.STREAM_CODEC, CreateSaModMenus.GuiSyncMessage::handleData
      );
   }

   public record GuiSyncMessage(String editbox, String value) implements CustomPacketPayload {
      public static final Type<CreateSaModMenus.GuiSyncMessage> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("create_sa", "gui_sync"));
      public static final StreamCodec<RegistryFriendlyByteBuf, CreateSaModMenus.GuiSyncMessage> STREAM_CODEC = StreamCodec.of((buffer, message) -> {
         ComponentSerialization.TRUSTED_STREAM_CODEC.encode(buffer, Component.literal(message.editbox));
         ComponentSerialization.TRUSTED_STREAM_CODEC.encode(buffer, Component.literal(message.value));
      }, buffer -> {
         String editbox = ((Component)ComponentSerialization.TRUSTED_STREAM_CODEC.decode(buffer)).getString();
         String value = ((Component)ComponentSerialization.TRUSTED_STREAM_CODEC.decode(buffer)).getString();
         return new CreateSaModMenus.GuiSyncMessage(editbox, value);
      });

      public Type<CreateSaModMenus.GuiSyncMessage> type() {
         return TYPE;
      }

      public static void handleData(CreateSaModMenus.GuiSyncMessage message, IPayloadContext context) {
         if (context.flow() == PacketFlow.CLIENTBOUND) {
            context.enqueueWork(() -> CreateSaModScreens.handleTextBoxMessage(message)).exceptionally(e -> {
               context.connection().disconnect(Component.literal(e.getMessage()));
               return null;
            });
         }
      }
   }
}
