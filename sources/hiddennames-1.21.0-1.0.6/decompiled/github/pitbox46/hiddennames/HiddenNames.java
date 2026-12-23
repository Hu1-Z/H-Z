package github.pitbox46.hiddennames;

import github.pitbox46.hiddennames.commands.AnimationArgument;
import github.pitbox46.hiddennames.commands.ModCommands;
import github.pitbox46.hiddennames.data.Animation;
import github.pitbox46.hiddennames.data.Animations;
import github.pitbox46.hiddennames.network.BlocksHidePacket;
import github.pitbox46.hiddennames.network.ClientPayloadHandler;
import github.pitbox46.hiddennames.network.NameDataSyncPacket;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.commands.synchronization.ArgumentTypeInfos;
import net.minecraft.commands.synchronization.SingletonArgumentInfo;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Team;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.MainThreadPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegistryBuilder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Nullable;

@Mod("hiddennames")
public class HiddenNames {
   public static final String MODID = "hiddennames";
   private static final Logger LOGGER = LogManager.getLogger();
   public static JsonData JSON;
   public static final ResourceKey<Registry<Animation>> ANIMATION_REGISTRY_KEY = ResourceKey.createRegistryKey(
      ResourceLocation.fromNamespaceAndPath("hiddennames", "animations")
   );
   public static final Registry<Animation> ANIMATION_REGISTRY = new RegistryBuilder(ANIMATION_REGISTRY_KEY)
      .sync(true)
      .defaultKey(ResourceLocation.fromNamespaceAndPath("hiddennames", "null"))
      .create();
   public static final DeferredRegister<ArgumentTypeInfo<?, ?>> ARG_TYPE_INFO_REG = DeferredRegister.create(Registries.COMMAND_ARGUMENT_TYPE, "hiddennames");
   public static final Supplier<ArgumentTypeInfo<AnimationArgument, SingletonArgumentInfo<AnimationArgument>.Template>> ANIMATION_ARG = ARG_TYPE_INFO_REG.register(
      "animation_arg",
      () -> ArgumentTypeInfos.registerByClass(AnimationArgument.class, SingletonArgumentInfo.contextFree(AnimationArgument::animationArgument))
   );

   public HiddenNames(IEventBus modEventBus, ModContainer container) {
      container.registerConfig(Type.SERVER, Config.SERVER_CONFIG);
      container.registerConfig(Type.CLIENT, Config.CLIENT_CONFIG);
      NeoForge.EVENT_BUS.register(this);
      NeoForge.EVENT_BUS.register(ServerEvents.class);
      container.getEventBus().addListener(event -> ClientEvents.onClientSetup(event, container));
      container.getEventBus().addListener(this::registerPackets);
      container.getEventBus().addListener(this::registerRegistries);
      ARG_TYPE_INFO_REG.register(container.getEventBus());
      Animations.ANIMATIONS.register(container.getEventBus());
   }

   public void registerRegistries(NewRegistryEvent event) {
      event.register(ANIMATION_REGISTRY);
   }

   public void registerPackets(RegisterPayloadHandlersEvent event) {
      PayloadRegistrar registrar = event.registrar("hiddennames");
      registrar.playToClient(BlocksHidePacket.TYPE, BlocksHidePacket.CODEC, new MainThreadPayloadHandler(ClientPayloadHandler::handle));
      registrar.playToClient(NameDataSyncPacket.TYPE, NameDataSyncPacket.CODEC, new MainThreadPayloadHandler(ClientPayloadHandler::handle));
   }

   @SubscribeEvent
   public void onRegisterCommands(RegisterCommandsEvent event) {
      ModCommands.register(event.getDispatcher(), event.getBuildContext());
   }

   public static MutableComponent getCorrectedName(Component name, @Nullable Team team) {
      MutableComponent nameCopy = name.copy();
      ChatFormatting color;
      if ((Boolean)Config.TEAM_OVERRIDE.get() && team != null && (color = team.getColor()) != ChatFormatting.RESET) {
         nameCopy = nameCopy.withColor(color.getColor());
      }

      return nameCopy;
   }

   public static Component getFullNameplate(Component name, @Nullable Team team) {
      if (team instanceof PlayerTeam playerTeam) {
         ChatFormatting chatformatting = team.getColor();
         MutableComponent prefix = playerTeam.getPlayerPrefix().copy();
         MutableComponent suffix = playerTeam.getPlayerSuffix().copy();
         if (chatformatting != ChatFormatting.RESET) {
            prefix.withStyle(chatformatting);
            suffix.withStyle(chatformatting);
         }

         return Component.empty().append(prefix).append(name).append(suffix);
      } else {
         return name;
      }
   }
}
