package com.railwayteam.railways.neoforge;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.ForwardingMultimap;
import com.google.common.collect.Multimap;
import com.mojang.brigadier.CommandDispatcher;
import com.railwayteam.railways.Railways;
import com.railwayteam.railways.base.data.CRTagGen;
import com.railwayteam.railways.base.data.lang.CRLangGen;
import com.railwayteam.railways.config.neoforge.CRConfigsImpl;
import com.railwayteam.railways.content.fuel.tank.FuelTankBlock;
import com.railwayteam.railways.content.palettes.painting.PaintPitcherFluidHandler;
import com.railwayteam.railways.content.palettes.painting.PaintPitcherItem;
import com.railwayteam.railways.multiloader.Env;
import com.railwayteam.railways.registry.CRFluids;
import com.railwayteam.railways.registry.CRItems;
import com.railwayteam.railways.registry.neoforge.CRBlockEntitiesImpl;
import com.railwayteam.railways.registry.neoforge.CRBlocksImpl;
import com.railwayteam.railways.registry.neoforge.CRCreativeModeTabsImpl;
import com.railwayteam.railways.registry.neoforge.CREntityAttributesImpl;
import com.railwayteam.railways.registry.neoforge.CRMountedStorageTypesImpl;
import com.railwayteam.railways.registry.neoforge.CRParticleTypesParticleEntryImpl;
import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.api.contraption.BlockMovementChecks;
import com.simibubi.create.api.contraption.BlockMovementChecks.CheckResult;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.providers.ProviderType;
import com.tterrag.registrate.util.CreativeModeTabModifier;
import com.tterrag.registrate.util.entry.ItemEntry;
import java.lang.reflect.Field;
import java.lang.reflect.InaccessibleObjectException;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.ItemCapability;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

@Mod("railways")
@EventBusSubscriber
public class RailwaysImpl {
   static IEventBus bus;
   private static final Set<BiConsumer<CommandDispatcher<CommandSourceStack>, CommandBuildContext>> commandConsumers = new HashSet<>();

   public RailwaysImpl(IEventBus modEventBus, ModContainer modContainer) {
      bus = modEventBus;
      CRCreativeModeTabsImpl.register(bus);
      modEventBus.addListener(CREntityAttributesImpl::registerAttributes);
      Railways.init();
      CRConfigsImpl.register(modContainer);
      CRParticleTypesParticleEntryImpl.register(bus);
      modEventBus.addListener(RailwaysDataPackImpl::onBuiltinPackRegistration);
      modEventBus.addListener(RailwaysNetworking::registerPayloads);
      Env.CLIENT.runIfCurrent(() -> () -> RailwaysClientImpl.init());
      modEventBus.addListener(RailwaysImpl::registerCapabilities);
   }

   public static void registerCapabilities(RegisterCapabilitiesEvent event) {
      ItemCapability<IFluidHandlerItem, Void> cap = FluidHandler.ITEM;
      event.registerItem(cap, (stack, ctx) -> new PaintPitcherFluidHandler(stack), new ItemLike[]{(ItemLike)CRItems.EMPTY_PAINT_PITCHER.get()});

      for (ItemEntry<? extends PaintPitcherItem> entry : CRItems.FILLED_PITCHERS) {
         event.registerItem(cap, (stack, ctx) -> new PaintPitcherFluidHandler(stack), new ItemLike[]{(ItemLike)entry.get()});
      }
   }

   public static void finalizeRegistrate() {
      CreateRegistrate registrate = Railways.registrate();
      registrate.addDataGenerator(ProviderType.BLOCK_TAGS, CRTagGen::generateBlockTags);
      registrate.addDataGenerator(ProviderType.ITEM_TAGS, CRTagGen::generateItemTags);
      registrate.addDataGenerator(ProviderType.LANG, CRLangGen::generate);
      suppressRegistrateTabModifiers(registrate);
      registrate.registerEventListeners(bus);
   }

   private static void suppressRegistrateTabModifiers(CreateRegistrate registrate) {
      try {
         Field field = AbstractRegistrate.class.getDeclaredField("creativeModeTabModifiers");
         field.setAccessible(true);
         if (field.get(registrate) instanceof Multimap<?, ?> multimap) {
            multimap.clear();
         }

         field.set(registrate, new RailwaysImpl.NoOpCreativeTabMultimap());
      } catch (InaccessibleObjectException | SecurityException e) {
         throw new IllegalStateException(
            "Failed to access Registrate creative tab modifiers field. If running on Java 9+, you may need to add JVM flag: --add-opens com.tterrag.registrate/com.tterrag.registrate=ALL-UNNAMED",
            e
         );
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException("Failed to clear Registrate creative tab modifiers", e);
      }
   }

   public static void registerCommands(BiConsumer<CommandDispatcher<CommandSourceStack>, CommandBuildContext> consumer) {
      commandConsumers.add(consumer);
   }

   @SubscribeEvent
   public static void onCommandRegistration(RegisterCommandsEvent event) {
      commandConsumers.forEach(consumer -> consumer.accept(event.getDispatcher(), event.getBuildContext()));
   }

   public static void platformBasedRegistration() {
      BlockMovementChecks.registerAttachedCheck(
         (state, world, pos, direction) -> state.getBlock() instanceof FuelTankBlock && ConnectivityHandler.isConnected(world, pos, pos.relative(direction))
            ? CheckResult.SUCCESS
            : CheckResult.PASS
      );
      CRMountedStorageTypesImpl.init();
      CRBlocksImpl.init();
      CRBlockEntitiesImpl.init();
      CRFluids.register();
   }

   private static final class NoOpCreativeTabMultimap extends ForwardingMultimap<ResourceKey<CreativeModeTab>, Consumer<CreativeModeTabModifier>> {
      private final Multimap<ResourceKey<CreativeModeTab>, Consumer<CreativeModeTabModifier>> delegate = ArrayListMultimap.create();

      protected Multimap<ResourceKey<CreativeModeTab>, Consumer<CreativeModeTabModifier>> delegate() {
         return this.delegate;
      }

      public boolean put(ResourceKey<CreativeModeTab> key, Consumer<CreativeModeTabModifier> value) {
         return false;
      }

      public boolean putAll(ResourceKey<CreativeModeTab> key, Iterable<? extends Consumer<CreativeModeTabModifier>> values) {
         return false;
      }

      public boolean putAll(Multimap<? extends ResourceKey<CreativeModeTab>, ? extends Consumer<CreativeModeTabModifier>> multimap) {
         return false;
      }

      public Collection<Consumer<CreativeModeTabModifier>> replaceValues(
         ResourceKey<CreativeModeTab> key, Iterable<? extends Consumer<CreativeModeTabModifier>> values
      ) {
         Collection<Consumer<CreativeModeTabModifier>> removed = this.delegate().get(key);
         this.delegate().removeAll(key);
         return removed;
      }
   }
}
