package dev.lopyluna.dndesires.register;

import com.google.gson.JsonObject;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.AllSoundEvents.ConfiguredSoundEvent;
import com.simibubi.create.AllSoundEvents.SoundEntry;
import com.simibubi.create.AllSoundEvents.SoundEntryBuilder;
import dev.lopyluna.dndesires.DnDesires;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jetbrains.annotations.NotNull;

public class DesiresSoundEvents {
   public static final Map<ResourceLocation, SoundEntry> ALL = new HashMap<>();
   public static final SoundEntry FLUID_HATCH = create("fluid_hatch")
      .subtitle("Fluid Hatch opens")
      .playExisting(SoundEvents.COPPER_DOOR_OPEN, 0.25F, 0.7F)
      .playExisting(SoundEvents.COPPER_PLACE, 0.75F, 1.15F)
      .category(SoundSource.BLOCKS)
      .build();

   private static DesiresSoundEvents.DnDesiresSoundEntryBuilder create(String name) {
      return create(DnDesires.loc(name));
   }

   public static DesiresSoundEvents.DnDesiresSoundEntryBuilder create(ResourceLocation id) {
      return new DesiresSoundEvents.DnDesiresSoundEntryBuilder(id);
   }

   public static void prepare() {
      for (SoundEntry entry : ALL.values()) {
         entry.prepare();
      }
   }

   public static void register(RegisterEvent event) {
      event.register(Registries.SOUND_EVENT, helper -> ALL.values().forEach(entry -> entry.register(helper)));
   }

   public static void provideLang(BiConsumer<String, String> consumer) {
      for (SoundEntry entry : ALL.values()) {
         if (entry.hasSubtitle()) {
            consumer.accept(entry.getSubtitleKey(), entry.getSubtitle());
         }
      }
   }

   public static DesiresSoundEvents.SoundEntryProvider provider(DataGenerator generator) {
      return new DesiresSoundEvents.SoundEntryProvider(generator);
   }

   public static class DnDesiresSoundEntryBuilder extends SoundEntryBuilder {
      public DnDesiresSoundEntryBuilder(ResourceLocation id) {
         super(id);
      }

      public DesiresSoundEvents.DnDesiresSoundEntryBuilder subtitle(String subtitle) {
         this.subtitle = subtitle;
         return this;
      }

      public DesiresSoundEvents.DnDesiresSoundEntryBuilder attenuationDistance(int distance) {
         this.attenuationDistance = distance;
         return this;
      }

      public DesiresSoundEvents.DnDesiresSoundEntryBuilder noSubtitle() {
         this.subtitle = null;
         return this;
      }

      public DesiresSoundEvents.DnDesiresSoundEntryBuilder category(SoundSource category) {
         this.category = category;
         return this;
      }

      public DesiresSoundEvents.DnDesiresSoundEntryBuilder addVariant(String name) {
         return this.addVariant(DnDesires.loc(name));
      }

      public DesiresSoundEvents.DnDesiresSoundEntryBuilder addVariant(ResourceLocation id) {
         this.variants.add(id);
         return this;
      }

      public DesiresSoundEvents.DnDesiresSoundEntryBuilder playExisting(Supplier<SoundEvent> event, float volume, float pitch) {
         this.wrappedEvents.add(new ConfiguredSoundEvent(event, volume, pitch));
         return this;
      }

      public DesiresSoundEvents.DnDesiresSoundEntryBuilder playExisting(SoundEvent event, float volume, float pitch) {
         return this.playExisting(() -> event, volume, pitch);
      }

      public DesiresSoundEvents.DnDesiresSoundEntryBuilder playExisting(SoundEvent event) {
         return this.playExisting(event, 1.0F, 1.0F);
      }

      public DesiresSoundEvents.DnDesiresSoundEntryBuilder playExisting(Holder<SoundEvent> event) {
         return this.playExisting(event::value, 1.0F, 1.0F);
      }

      public SoundEntry build() {
         SoundEntry entry = super.build();
         DesiresSoundEvents.ALL.put(entry.getId(), entry);
         AllSoundEvents.ALL.remove(entry.getId());
         return entry;
      }
   }

   public static class SoundEntryProvider implements DataProvider {
      private final PackOutput output;

      public SoundEntryProvider(DataGenerator generator) {
         this.output = generator.getPackOutput();
      }

      @NotNull
      public CompletableFuture<?> run(@NotNull CachedOutput cache) {
         return this.generate(this.output.getOutputFolder(), cache);
      }

      @NotNull
      public String getName() {
         return "DnDesires's Custom Sounds";
      }

      public CompletableFuture<?> generate(Path path, CachedOutput cache) {
         path = path.resolve("assets/dndesires");
         JsonObject json = new JsonObject();
         DesiresSoundEvents.ALL.entrySet().stream().sorted(Entry.comparingByKey()).forEach(entry -> entry.getValue().write(json));
         return DataProvider.saveStable(cache, json, path.resolve("sounds.json"));
      }
   }
}
