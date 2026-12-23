package com.raiiiden.doomsday_decoration.neoforge;

import com.raiiiden.doomsday_decoration.DoomsdayDecorationMod;
import com.raiiiden.doomsday_decoration.Platform;
import com.raiiiden.doomsday_decoration.config.BreakRules;
import com.raiiiden.doomsday_decoration.config.DoomsdayDecorationConfig;
import com.raiiiden.doomsday_decoration.registry.ModRegistry;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTab.Builder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.ModConfigSpec.EnumValue;
import net.neoforged.neoforge.event.level.BlockEvent.BreakEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries.Keys;

@Mod("doomsday_decoration")
public final class DoomsdayDecorationNeoForge {
   public DoomsdayDecorationNeoForge(IEventBus modBus, ModContainer container) {
      DoomsdayDecorationMod.platform = new Platform() {
         @Override
         public Builder tabBuilder() {
            return CreativeModeTab.builder().withSearchBar();
         }

         @Override
         public BlockEntityType<?> blockEntityType(BiFunction<BlockPos, BlockState, ? extends BlockEntity> factory, Block block) {
            return net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(factory::apply, new Block[]{block}).build(null);
         }
      };
      registerConfig(container);
      modBus.addListener(DoomsdayDecorationNeoForge::register);
      NeoForge.EVENT_BUS.addListener(DoomsdayDecorationNeoForge::onBlockBreak);
   }

   private static void registerConfig(ModContainer container) {
      net.neoforged.neoforge.common.ModConfigSpec.Builder builder = new net.neoforged.neoforge.common.ModConfigSpec.Builder();
      EnumValue<DoomsdayDecorationConfig.BlockBreakMode> mode = builder.comment(DoomsdayDecorationConfig.BLOCK_BREAK_MODE_COMMENT.toArray(String[]::new))
         .defineEnum("blockBreakMode", DoomsdayDecorationConfig.BLOCK_BREAK_MODE_DEFAULT);
      container.registerConfig(Type.COMMON, builder.build());
      DoomsdayDecorationConfig.BLOCK_BREAK_MODE = mode;
   }

   private static void register(RegisterEvent event) {
      for (ModRegistry<?> registry : DoomsdayDecorationMod.registries()) {
         registerInto(event, registry);
      }

      event.register(
         Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS,
         helper -> helper.register(ResourceLocation.fromNamespaceAndPath("doomsday_decoration", "block_drop_control"), BlockDropControlLootModifier.CODEC)
      );
   }

   private static <T> void registerInto(RegisterEvent event, ModRegistry<T> registry) {
      event.register(registry.key(), helper -> registry.registerAll(helper::register));
   }

   private static void onBlockBreak(BreakEvent event) {
      if (BreakRules.isUnbreakable(event.getState())) {
         event.setCanceled(true);
      }
   }
}
