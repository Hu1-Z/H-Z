package top.cnpcplus.lines;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.ResourceLocation;

public final class SoundArray {
   public final List<String> sounds = new ArrayList<>();
   public boolean randomPitch;

   public String first() {
      return this.playable().stream().findFirst().orElse("");
   }

   public String choose() {
      List<String> playable = this.playable();
      return playable.isEmpty() ? "" : playable.get(ThreadLocalRandom.current().nextInt(playable.size()));
   }

   private List<String> playable() {
      List<String> playable = new ArrayList<>();

      for (String sound : this.sounds) {
         if (sound != null && !sound.isBlank()) {
            String cleaned = sound.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_.\\-/:]", "");
            if (!cleaned.isEmpty()) {
               ResourceLocation id = ResourceLocation.tryParse(cleaned);
               if (id != null && !id.getPath().isEmpty()) {
                  playable.add(id.toString());
               }
            }
         }
      }

      return playable;
   }

   public float pitch() {
      return this.randomPitch ? 1.0F + (ThreadLocalRandom.current().nextFloat() - ThreadLocalRandom.current().nextFloat()) * 0.2F : 1.0F;
   }

   public ListTag save() {
      ListTag out = new ListTag();
      this.sounds.forEach(s -> out.add(StringTag.valueOf(s == null ? "" : s)));
      return out;
   }

   public void read(ListTag list) {
      this.sounds.clear();

      for (int i = 0; i < list.size(); i++) {
         this.sounds.add(list.getString(i));
      }
   }

   public void single(String sound) {
      this.sounds.clear();
      if (sound != null && !sound.isEmpty()) {
         this.sounds.add(sound);
      }
   }

   public SoundArray copy() {
      SoundArray copy = new SoundArray();
      copy.sounds.addAll(this.sounds);
      copy.randomPitch = this.randomPitch;
      return copy;
   }
}
