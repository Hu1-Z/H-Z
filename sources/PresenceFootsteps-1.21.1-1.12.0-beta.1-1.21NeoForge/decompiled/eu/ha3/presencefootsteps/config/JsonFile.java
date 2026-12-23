package eu.ha3.presencefootsteps.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.InstanceCreator;
import eu.ha3.presencefootsteps.PresenceFootsteps;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;

public abstract class JsonFile {
   private final transient Gson gson = new GsonBuilder()
      .registerTypeAdapter(this.getClass(), (InstanceCreator)t -> this)
      .registerTypeAdapter(VolumeOption.class, new VolumeOption.Adapter(this))
      .setPrettyPrinting()
      .create();
   private transient Path file;

   JsonFile() {
   }

   public JsonFile(Path file) {
      this.file = file;
   }

   public final void load() {
      if (Files.isReadable(this.file)) {
         try (Reader reader = Files.newBufferedReader(this.file)) {
            this.load(reader);
         } catch (Exception e) {
            PresenceFootsteps.logger.error("Invalid config", e);
         }
      }

      this.save();
   }

   public final void load(Reader reader) {
      this.gson.fromJson(reader, this.getClass());
   }

   public final void save() {
      try {
         Files.createDirectories(this.file.getParent());

         try (BufferedWriter writer = Files.newBufferedWriter(this.file)) {
            this.gson.toJson(this, writer);
         }
      } catch (IOException e) {
         e.printStackTrace();
      }
   }
}
