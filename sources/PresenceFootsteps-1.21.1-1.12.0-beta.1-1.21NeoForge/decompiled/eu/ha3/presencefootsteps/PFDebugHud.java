package eu.ha3.presencefootsteps;

import eu.ha3.presencefootsteps.api.DerivedBlock;
import eu.ha3.presencefootsteps.sound.SoundEngine;
import eu.ha3.presencefootsteps.sound.generator.Locomotion;
import eu.ha3.presencefootsteps.world.PrimitiveLookup;
import eu.ha3.presencefootsteps.world.SoundsKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biome.Precipitation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.IModInfo;

public class PFDebugHud {
   private final SoundEngine engine;
   private final List<String> list = new ArrayList<>();

   public PFDebugHud(SoundEngine engine) {
      this.engine = engine;
   }

   public void render(HitResult blockHit, HitResult fluidHit, List<String> finalList) {
      if (this.engine != null && this.engine.getConfig() != null) {
         Minecraft client = Minecraft.getInstance();
         this.list.add("");
         String version = ModList.get()
            .getModContainerById("presencefootsteps")
            .<IModInfo>map(ModContainer::getModInfo)
            .map(info -> info.getVersion().toString())
            .orElse("unknown");
         this.list.add(ChatFormatting.UNDERLINE + "Presence Footsteps " + version);
         PFConfig config = this.engine.getConfig();
         this.list.add(String.format("Enabled: %s, Multiplayer: %s, Running: %s", config.getEnabled(), config.getEnabledMP(), this.engine.isRunning(client)));
         this.list
            .add(String.format("Volume: Global[G: %s%%, W: %s%%, F: %s%%]", config.getGlobalVolume(), config.wetSoundsVolume, config.foliageSoundsVolume));
         this.list
            .add(
               String.format(
                  "Entities[H: %s%%, P: %s%%], Players[U: %s%%, T: %s%% ]",
                  config.hostileEntitiesVolume,
                  config.passiveEntitiesVolume,
                  config.clientPlayerVolume,
                  config.otherPlayerVolume
               )
            );
         this.list
            .add(
               String.format(
                  "Stepping Mode: %s, Targeting Mode: %s, Footwear: %s",
                  config.getLocomotion() == Locomotion.NONE
                     ? String.format("AUTO (%sDETECTED %s%s)", ChatFormatting.BOLD, Locomotion.forPlayer(client.player, Locomotion.NONE), ChatFormatting.RESET)
                     : config.getLocomotion(),
                  config.getEntitySelector(),
                  config.getEnabledFootwear()
               )
            );
         this.list
            .add(
               String.format(
                  "Data Loaded: B%s P%s G%s",
                  this.engine.getIsolator().blocks().getSubstrates().size(),
                  this.engine.getIsolator().primitives().getSubstrates().size(),
                  this.engine.getIsolator().golems().getSubstrates().size()
               )
            );
         this.list.add(String.format("Has Resource Pack: %s%s", this.engine.hasData() ? ChatFormatting.GREEN : ChatFormatting.RED, this.engine.hasData()));
         insertAt(this.list, finalList, "Targeted Block: ", -1);
         if (blockHit.getType() == Type.BLOCK) {
            BlockPos pos = ((BlockHitResult)blockHit).getBlockPos();
            BlockState state = client.level.getBlockState(pos);
            this.list.add("");
            this.list.add(ChatFormatting.UNDERLINE + "Targeted Block Sounds Like");
            BlockState base = DerivedBlock.getBaseOf(state);
            if (!base.isAir()) {
               this.list.add(BuiltInRegistries.BLOCK.getKey(base.getBlock()).toString());
            }

            this.list.add(String.format(Locale.ENGLISH, "Primitive Key: %s", PrimitiveLookup.getKey(state.getSoundType())));
            BlockPos above = pos.above();
            boolean hasRain = client.level.isRaining() && ((Biome)client.level.getBiome(above).value()).getPrecipitationAt(above) == Precipitation.RAIN;
            boolean hasLava = client.level.getBlockState(above).getFluidState().is(FluidTags.LAVA);
            boolean hasWater = client.level.isRainingAt(above)
               || state.getFluidState().is(FluidTags.WATER)
               || client.level.getBlockState(above).getFluidState().is(FluidTags.WATER);
            this.list
               .add(
                  "Surface Condition: "
                     + (
                        hasLava
                           ? ChatFormatting.RED + "LAVA"
                           : (hasWater ? ChatFormatting.BLUE + "WET" : (hasRain ? ChatFormatting.GRAY + "SHELTERED" : ChatFormatting.GRAY + "DRY"))
                     )
               );
            this.renderSoundList("Step Sounds[B]", this.engine.getIsolator().blocks().getAssociations(state), this.list);
            this.renderSoundList("Step Sounds[P]", this.engine.getIsolator().primitives().getAssociations(state.getSoundType().getStepSound()), this.list);
            this.list.add("");
            insertAt(this.list, finalList, "Targeted Block: ", 1);
         }

         if (client.hitResult instanceof EntityHitResult ehr && ehr.getEntity() != null) {
            this.list.add(String.format("Targeted Entity Step Mode: %s", this.engine.getIsolator().locomotions().lookup(ehr.getEntity())));
            this.renderSoundList("Step Sounds[G]", this.engine.getIsolator().golems().getAssociations(ehr.getEntity().getType()), this.list);
            insertAt(this.list, finalList, "Targeted Entity", 3);
         }
      }
   }

   private static void insertAt(List<String> values, List<String> destination, String target, int offset) {
      int i = 0;

      while (i < destination.size() && !destination.get(i).contains(target)) {
         i++;
      }

      destination.addAll(Mth.clamp(i + offset, 0, destination.size()), values);
      values.clear();
   }

   private void renderSoundList(String title, Map<String, SoundsKey> sounds, List<String> list) {
      if (!sounds.isEmpty()) {
         StringBuilder combined = new StringBuilder(ChatFormatting.UNDERLINE + title + ChatFormatting.RESET + ": [ ");
         boolean first = true;

         for (Entry<String, SoundsKey> e : sounds.entrySet()) {
            if (!first) {
               combined.append(" / ");
            }

            first = false;
            if (!e.getKey().isEmpty()) {
               combined.append(e.getKey()).append(':');
            }

            combined.append(e.getValue().raw());
         }

         combined.append(" ]");
         list.add(combined.toString());
         if (list.isEmpty()) {
            if (sounds.isEmpty()) {
               list.add(SoundsKey.UNASSIGNED.raw());
            } else {
               sounds.forEach((k, v) -> list.add((k.isEmpty() ? "default" : k) + ": " + v.raw()));
            }
         }
      }
   }
}
