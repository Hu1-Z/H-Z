package dev.lopyluna.dndesires;

import com.mojang.logging.LogUtils;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.item.KineticStats;
import com.simibubi.create.foundation.item.TooltipModifier;
import com.simibubi.create.foundation.item.ItemDescription.Modifier;
import dev.lopyluna.dndesires.compat.LoadedMods;
import dev.lopyluna.dndesires.compat.sable.DesiresSable;
import dev.lopyluna.dndesires.content.blocks.kinetics.stirling_engine.StirlingEngineBlock;
import dev.lopyluna.dndesires.content.utils.DnDesiresRegistry;
import dev.lopyluna.dndesires.register.DesiresAttributeTypes;
import dev.lopyluna.dndesires.register.DesiresBETypes;
import dev.lopyluna.dndesires.register.DesiresBlocks;
import dev.lopyluna.dndesires.register.DesiresConfigs;
import dev.lopyluna.dndesires.register.DesiresCreativeTabs;
import dev.lopyluna.dndesires.register.DesiresFanProcessingTypes;
import dev.lopyluna.dndesires.register.DesiresFluids;
import dev.lopyluna.dndesires.register.DesiresItems;
import dev.lopyluna.dndesires.register.DesiresLangPartial;
import dev.lopyluna.dndesires.register.DesiresPackets;
import dev.lopyluna.dndesires.register.DesiresRecipeTypes;
import dev.lopyluna.dndesires.register.DesiresSoundEvents;
import dev.lopyluna.dndesires.register.DesiresStoneTypes;
import dev.lopyluna.dndesires.register.DesiresTags;
import net.createmod.catnip.lang.LangBuilder;
import net.createmod.catnip.lang.FontHelper.Palette;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.yeoxuhang.capix.api.CapixApi;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

@Mod("dndesires")
public class DnDesires {
   public static final String NAME = "DnDesires";
   public static final String MOD_ID = "dndesires";
   public static final Logger LOGGER = LogUtils.getLogger();
   public static DnDesiresRegistry REGISTER = new DnDesiresRegistry("dndesires");
   public static CreateRegistrate REG = CreateRegistrate.create("dndesires");

   public DnDesires(IEventBus modEventBus, ModContainer modContainer) {
      REGISTER.register(modEventBus);
      DesiresCreativeTabs.register();
      ModLoadingContext context = ModLoadingContext.get();
      REG.registerEventListeners(modEventBus);
      REG.defaultCreativeTab(DesiresCreativeTabs.BASE_TAB, "base_tab");
      DesiresSoundEvents.prepare();
      DesiresLangPartial.addTranslations();
      DesiresTags.init();
      DesiresItems.register();
      DesiresBlocks.register();
      DesiresBETypes.register();
      DesiresFluids.register();
      DesiresStoneTypes.register(REG);
      DesiresRecipeTypes.register(modEventBus);
      DesiresPackets.register();
      DesiresConfigs.register(context, modContainer);
      modEventBus.addListener(DesiresCreativeTabs::addCreative);
      modEventBus.addListener(DnDesires::init);
      modEventBus.addListener(DnDesires::onRegister);
      modEventBus.addListener(EventPriority.HIGHEST, DesiresDatagen::gatherDataHighPriority);
      modEventBus.addListener(EventPriority.LOWEST, DesiresDatagen::gatherData);
      modEventBus.addListener(DesiresSoundEvents::register);
      if (ModList.get().isLoaded("capix")) {
         CapixApi.registerCape(
            "dndesires",
            "DnDesires 1mil downloads",
            "https://github.com/LopyLuna/Obelisb/blob/1.21/dndesire_one_mil_cape.png?raw=true",
            "https://raw.githubusercontent.com/LopyLuna/LunaResources/refs/heads/main/dndesires1mil.txt"
         );
      }

      if (ModList.get().isLoaded("sable")) {
         LoadedMods.SABLE = true;
         DesiresSable.init(modEventBus, modContainer);
      }
   }

   public static void init(FMLCommonSetupEvent event) {
      DesiresFluids.registerFluidInteractions();
   }

   public static void onRegister(RegisterEvent event) {
      DesiresFanProcessingTypes.init();
      DesiresAttributeTypes.init();
   }

   public static LangBuilder lang() {
      return new LangBuilder("dndesires");
   }

   public static ResourceLocation loc(String loc) {
      return ResourceLocation.fromNamespaceAndPath("dndesires", loc);
   }

   public static ResourceLocation emptyLoc() {
      return ResourceLocation.fromNamespaceAndPath("dndesires", "empty");
   }

   @Nullable
   public static KineticStats create(Item item) {
      return !(
            item instanceof BlockItem blockItem
               && blockItem.getBlock() instanceof Block block
               && (block instanceof IRotate || block instanceof StirlingEngineBlock)
         )
         ? null
         : new KineticStats(block);
   }

   static {
      REG.setTooltipModifierFactory(item -> new Modifier(item, Palette.STANDARD_CREATE).andThen(TooltipModifier.mapNull(create(item))));
   }
}
