package com.mrcrayfish.framework;

import com.mrcrayfish.framework.api.registry.BlockRegistryEntry;
import com.mrcrayfish.framework.api.registry.FrameworkRegistry;
import com.mrcrayfish.framework.entity.sync.DataHolder;
import com.mrcrayfish.framework.entity.sync.DataHolderSerializer;
import com.mrcrayfish.framework.event.NeoForgeEvents;
import com.mrcrayfish.framework.platform.Services;
import com.mrcrayfish.framework.platform.network.NeoForgeNetwork;
import com.mrcrayfish.framework.registry.VanillaRegistryProxy;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.network.ConfigurationTask;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.event.RegisterConfigurationTasksEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.registries.RegistryBuilder;
import net.neoforged.neoforge.registries.NeoForgeRegistries.Keys;

@Mod("framework")
public class FrameworkNeoForge {
   public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(Keys.ATTACHMENT_TYPES, "framework");
   public static final Supplier<AttachmentType<DataHolder>> DATA_HOLDER = ATTACHMENT_TYPES.register(
      "data_holder", () -> AttachmentType.builder(DataHolder::new).serialize(new DataHolderSerializer()).build()
   );

   public FrameworkNeoForge(IEventBus bus) {
      bus.addListener(this::onCommonSetup);
      bus.addListener(this::onLoadComplete);
      bus.addListener(this::onRegister);
      bus.addListener(this::onRegisterPayloadHandler);
      bus.addListener(this::onRegisterGameConfigurations);
      bus.addListener(this::onRegisterNewRegistry);
      FrameworkSetup.run();
      NeoForge.EVENT_BUS.register(new NeoForgeEvents());
      ATTACHMENT_TYPES.register(bus);
   }

   private void onCommonSetup(FMLCommonSetupEvent event) {
      event.enqueueWork(FrameworkSetup::init);
   }

   private void onRegister(RegisterEvent event) {
      Registration.get(event.getRegistryKey()).forEach(entry -> entry.register(event::register));
      if (event.getRegistryKey().equals(Registries.ITEM)) {
         Registration.get(Registries.BLOCK).forEach(entry -> {
            if (entry instanceof BlockRegistryEntry<?, ?> blockEntry) {
               blockEntry.item().ifPresent(item -> event.register(Registries.ITEM, entry.getId(), () -> item));
            }
         });
      }
   }

   private void onLoadComplete(FMLLoadCompleteEvent event) {
      FrameworkData.setLoaded();
   }

   private void onRegisterPayloadHandler(RegisterPayloadHandlersEvent event) {
      NeoForgeNetwork.ALL_NETWORKS.forEach(network -> {
         PayloadRegistrar registrar = event.registrar(network.getId().getNamespace());
         network.registerPayloads(registrar);
      });
   }

   private void onRegisterGameConfigurations(RegisterConfigurationTasksEvent event) {
      NeoForgeNetwork.ALL_NETWORKS
         .forEach(network -> network.getTasks().forEach(f -> event.register((ConfigurationTask)f.apply(network, event.getListener()))));
   }

   private void onRegisterNewRegistry(NewRegistryEvent event) {
      Services.REGISTRATION.getRegistryObjects(FrameworkRegistry.class).forEach(registry -> {
         Constants.LOG.debug("Registering custom registry: {}", registry.getKey().location());
         RegistryBuilder<?> builder = new RegistryBuilder(registry.getKey()).sync(registry.shouldSync());
         registry.setProxy(VanillaRegistryProxy.wrap(event.create(builder)));
      });
   }
}
