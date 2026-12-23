package top.cnpcplus.persist;

import com.google.common.io.ByteStreams;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Predicate;
import java.util.zip.GZIPInputStream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceLocation;
import noppes.npcs.CustomNpcs;
import noppes.npcs.entity.EntityNPCInterface;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class NpcDataExternalStore {
   public static final NpcDataExternalStore SPAWNER = new NpcDataExternalStore(
      "spawner", "CNPCPlusSpawnerId", "CNPCPlusSpawnerState", Set.of("SpawnerData")::contains, tag -> !tag.getList("SpawnerData", 10).isEmpty()
   );
   public static final NpcDataExternalStore INVENTORY = new NpcDataExternalStore(
      "inventory",
      "CNPCPlusInvId",
      "CNPCPlusInvState",
      Set.of("NpcInv", "DropChance", "Armor", "Weapons", "MinExp", "MaxExp", "LootMode", "TransformInv")::contains,
      tag -> !tag.getList("NpcInv", 10).isEmpty()
         || !tag.getList("DropChance", 10).isEmpty()
         || !tag.getList("Armor", 10).isEmpty()
         || !tag.getList("Weapons", 10).isEmpty()
         || tag.contains("TransformInv", 10)
   );
   public static final NpcDataExternalStore SCRIPTS = new NpcDataExternalStore(
      "scripts",
      "CNPCPlusScriptsId",
      "CNPCPlusScriptsMigration",
      Set.of("Scripts", "ScriptLanguage", "ScriptEnabled")::contains,
      tag -> !tag.getList("Scripts", 10).isEmpty()
   );
   public static final NpcDataExternalStore ADVANCED = new NpcDataExternalStore(
      "advanced",
      "CNPCPlusAdvancedId",
      "CNPCPlusAdvancedState",
      key -> Set.of(
               "NpcLines",
               "NpcKilledLines",
               "NpcInteractLines",
               "NpcAttackLines",
               "NpcKillLines",
               "NpcInteractNPCLines",
               "CNPCPlusMeleeLines",
               "CNPCPlusMeleeHitLines",
               "OrderedLines",
               "NpcIdleSound",
               "NpcAngrySound",
               "NpcHurtSound",
               "NpcDeathSound",
               "NpcStepSound",
               "DisablePitch",
               "CNPCPlusSoundArrays",
               "NPCDialogOptions",
               "BossBar",
               "BossColor",
               "CNPCPlusBossbar",
               "CNPCPlusAdvanced",
               "TransformAdvanced",
               "TransformRole"
            )
            .contains(key)
         || key.startsWith("Mercenary")
         || key.startsWith("CNPCPlusFollower"),
      tag -> !tag.isEmpty()
   );
   public static final NpcDataExternalStore MODEL = new NpcDataExternalStore(
      "model",
      "CNPCPlusModelId",
      "CNPCPlusModelState",
      key -> Set.of("NpcModelData", "TransformDisplay", "TransformJob").contains(key) || key.startsWith("Puppet") || key.startsWith("CNPCPlusPuppet"),
      tag -> !tag.isEmpty()
   );
   public static final NpcDataExternalStore RESISTANCES = new NpcDataExternalStore(
      "resistances", "CNPCPlusResistancesId", "CNPCPlusResistancesState", "Resistances"::equals, tag -> tag.contains("Resistances", 10)
   );
   private static final int VERIFIED = 2;
   private static final int CLEANED = 5;
   private static final Logger LOGGER = LoggerFactory.getLogger("cnpcplus");
   private static final List<NpcDataExternalStore> BUILTINS = List.of(SPAWNER, INVENTORY, SCRIPTS, ADVANCED, MODEL, RESISTANCES);
   private static final Map<ResourceLocation, NpcDataExternalStore> ADDONS = new LinkedHashMap<>();
   private final String logTag;
   private final String idKey;
   private final String stateKey;
   private final Predicate<String> dataKeys;
   private final Predicate<CompoundTag> probe;
   private final Map<Object, NpcDataExternalStore.State> ACTIVE = new WeakHashMap<>();

   NpcDataExternalStore(String logTag, String idKey, String stateKey, Predicate<String> dataKeys, Predicate<CompoundTag> probe) {
      this.logTag = logTag;
      this.idKey = idKey;
      this.stateKey = stateKey;
      this.dataKeys = dataKeys;
      this.probe = probe;
   }

   public static synchronized NpcDataExternalStore registerAddon(ResourceLocation id, Set<String> keys) {
      if (keys.isEmpty()) {
         throw new IllegalArgumentException("At least one addon-owned NBT key is required");
      }

      String directory = id.getNamespace() + "/" + id.getPath();

      for (String part : directory.split("/", -1)) {
         if (part.isEmpty() || part.endsWith(".")) {
            throw new IllegalArgumentException("Unsafe NBT store ID: " + id);
         }
      }

      if (ADDONS.containsKey(id)) {
         throw new IllegalStateException("NBT store already registered: " + id);
      }

      Set<String> reserved = Set.of(
         "UUID",
         "id",
         "Pos",
         "Motion",
         "Rotation",
         "Passengers",
         "Riding",
         "ForgeData",
         "ForgeCaps",
         "NeoForgeData",
         "neoforge:attachments",
         "TraderCurrency",
         "TraderSold",
         "TraderPages",
         "PageTitles",
         "FullPages"
      );

      for (String key : keys) {
         if (key.isBlank() || key.startsWith("CNPCPlus") || reserved.contains(key)) {
            throw new IllegalArgumentException("Reserved or empty NBT key: " + key);
         }

         for (NpcDataExternalStore builtin : BUILTINS) {
            if (builtin.isDataKey(key)) {
               throw new IllegalArgumentException("NBT key belongs to CNPCplus: " + key);
            }
         }

         for (NpcDataExternalStore addon : ADDONS.values()) {
            if (addon.isDataKey(key)) {
               throw new IllegalArgumentException("NBT key already registered: " + key);
            }
         }
      }

      String prefix = "CNPCPlusAddon:" + id;
      NpcDataExternalStore store = new NpcDataExternalStore("addons/" + directory, prefix + ":Id", prefix + ":State", keys::contains, tag -> !tag.isEmpty());
      ADDONS.put(id, store);
      return store;
   }

   private static synchronized List<NpcDataExternalStore> addonStores() {
      return List.copyOf(ADDONS.values());
   }

   public synchronized boolean prepareLoad(EntityNPCInterface npc, CompoundTag tag) {
      return npc != null && tag != null && npc.level() != null && !npc.level().isClientSide
         ? this.prepareLoad(npc, npc.getUUID(), tag, this.directory())
         : false;
   }

   public synchronized boolean prepareEarlyLoad(EntityNPCInterface npc, CompoundTag tag) {
      if (npc != null && tag != null && npc.level() != null && !npc.level().isClientSide) {
         UUID owner = tag.hasUUID("UUID") ? tag.getUUID("UUID") : npc.getUUID();
         return this.prepareLoad(npc, owner, tag, this.directory());
      } else {
         return false;
      }
   }

   synchronized boolean prepareLoad(Object identity, UUID owner, CompoundTag tag, File directory) {
      this.ACTIVE.remove(identity);
      UUID id = parseId(tag.getString(this.idKey));
      if (id == null) {
         id = owner;
      }

      NpcDataExternalStore.State state = this.readState(directory, id);

      try {
         if (state == null) {
            if (stateFile(directory, id).exists()) {
               throw new IOException("unreadable store; refusing overwrite");
            }

            CompoundTag data = this.extractData(tag);
            if (!this.hasData(data)) {
               return false;
            }

            NpcDataExternalStore.State migrated = new NpcDataExternalStore.State();
            migrated.id = id;
            migrated.owner = owner;
            migrated.data = data;
            this.persist(directory, migrated, 2);
            this.adopt(identity, tag, migrated);
            return false;
         } else {
            if (!this.verifyData(directory, state)) {
               throw new IOException("store verification failed");
            }

            if (!owner.equals(state.owner)) {
               state = fork(state, owner);
            }

            CompoundTag merged = state.data.copy();
            this.attachData(merged, this.extractData(tag));
            this.attachData(tag, merged);
            if (!merged.equals(state.data) || !stateFile(directory, state.id).isFile()) {
               NpcDataExternalStore.State next = new NpcDataExternalStore.State();
               next.id = state.id;
               next.owner = owner;
               next.data = merged;
               this.persist(directory, next, 2);
               state = next;
            }

            this.attachData(tag, state.data);
            this.adopt(identity, tag, state);
            return true;
         }
      } catch (Exception e) {
         this.ACTIVE.remove(identity);
         LOGGER.error("[{}] migration failed; NBT retained for {}", new Object[]{this.logTag, owner, e});
         return false;
      }
   }

   public synchronized void saveNpc(EntityNPCInterface npc, CompoundTag tag) {
      if (npc != null && tag != null && npc.level() != null && !npc.level().isClientSide) {
         this.saveNpc(npc, npc.getUUID(), tag, this.directory());
      }
   }

   synchronized void saveNpc(Object identity, UUID owner, CompoundTag tag, File directory) {
      NpcDataExternalStore.State active = this.ACTIVE.get(identity);
      UUID requested = parseId(tag.getString(this.idKey));
      UUID id = requested != null ? requested : (active != null ? active.id : owner);
      CompoundTag data = this.extractData(tag);
      NpcDataExternalStore.State state = active != null && active.id.equals(id) ? active : this.readState(directory, id);

      try {
         if (state == active && state != null && !unchanged(directory, state)) {
            state = this.readState(directory, id);
            if (state == null) {
               throw new IOException("active store changed or disappeared; NBT retained");
            }
         }

         if (state == null && stateFile(directory, id).exists()) {
            throw new IOException("unreadable store; refusing overwrite");
         }

         if (state != null && !owner.equals(state.owner)) {
            state = fork(state, owner);
            if (!this.hasData(data)) {
               this.attachData(tag, state.data);
               data = this.extractData(tag);
            }
         }

         if (!this.hasData(data)) {
            if (state == null) {
               return;
            }

            if (this.hasData(state.data) && active == null) {
               this.attachData(tag, state.data);
               LOGGER.error("[{}] in-memory data empty; external store kept for {}", this.logTag, owner);
               return;
            }
         }

         if (state != null && state.data.equals(data) && stateFile(directory, state.id).isFile()) {
            this.adopt(identity, tag, state);
            this.stripData(tag);
            return;
         }

         NpcDataExternalStore.State next = new NpcDataExternalStore.State();
         next.id = state == null ? id : state.id;
         next.owner = owner;
         next.data = data;
         this.persist(directory, next, 5);
         this.adopt(identity, tag, next);
         this.stripData(tag);
      } catch (Exception e) {
         LOGGER.error("[{}] save failed; NBT retained for {}", new Object[]{this.logTag, owner, e});
      }
   }

   private void adopt(Object identity, CompoundTag tag, NpcDataExternalStore.State state) {
      this.ACTIVE.put(identity, state);
      tag.putString(this.idKey, state.id.toString());
      tag.putInt(this.stateKey, state.migration);
   }

   private void attachData(CompoundTag tag, CompoundTag data) {
      for (String key : data.getAllKeys()) {
         if (this.isDataKey(key)) {
            tag.put(key, data.get(key).copy());
         }
      }
   }

   private CompoundTag extractData(CompoundTag tag) {
      CompoundTag data = new CompoundTag();

      for (String key : tag.getAllKeys()) {
         if (this.isDataKey(key)) {
            data.put(key, tag.get(key).copy());
         }
      }

      return data;
   }

   private void stripData(CompoundTag tag) {
      for (String key : Set.copyOf(tag.getAllKeys())) {
         if (this.isDataKey(key)) {
            tag.remove(key);
         }
      }
   }

   private boolean isDataKey(String key) {
      return !key.equals(this.idKey) && !key.equals(this.stateKey) && this.dataKeys.test(key);
   }

   private boolean hasData(CompoundTag tag) {
      return this.probe.test(tag);
   }

   private boolean verifyData(File directory, NpcDataExternalStore.State expected) {
      NpcDataExternalStore.State reread = this.readState(directory, expected.id);
      return reread != null && expected.owner.equals(reread.owner) && expected.data.equals(reread.data);
   }

   private static UUID parseId(String raw) {
      if (raw != null && !raw.isEmpty()) {
         try {
            return UUID.fromString(raw);
         } catch (IllegalArgumentException e) {
            return null;
         }
      } else {
         return null;
      }
   }

   private File directory() {
      return new File(CustomNpcs.getLevelSaveDirectory(), "data/cnpcplus/" + this.logTag);
   }

   private static File stateFile(File directory, UUID id) {
      return new File(directory, id + ".dat");
   }

   public void readPreview(CompoundTag tag, File worldDirectory) throws IOException {
      String raw = tag.getString(this.idKey);
      if (!raw.isEmpty()) {
         UUID id = parseId(raw);
         if (id != null && id.toString().equalsIgnoreCase(raw) && worldDirectory != null) {
            Path world = worldDirectory.toPath().toRealPath();
            Path directory = world.resolve("data/cnpcplus/" + this.logTag).toRealPath();
            Path file = stateFile(directory.toFile(), id).toPath().toRealPath();
            if (directory.startsWith(world) && file.getParent().equals(directory) && Files.size(file) <= 8388608L) {
               try (
                  InputStream input = Files.newInputStream(file);
                  GZIPInputStream gzip = new GZIPInputStream(ByteStreams.limit(input, 8388608L));
                  DataInputStream data = new DataInputStream(ByteStreams.limit(gzip, 8388608L));
               ) {
                  CompoundTag root = NbtIo.read(data, NbtAccounter.create(8388608L));
                  if (!root.contains("Data", 10)) {
                     throw new IOException("missing preview store Data");
                  }

                  for (String key : root.getCompound("Data").getAllKeys()) {
                     if (this.isDataKey(key) && !tag.contains(key)) {
                        tag.put(key, root.getCompound("Data").get(key).copy());
                     }
                  }
               }
            } else {
               throw new IOException("preview store outside world or too large");
            }
         } else {
            throw new IOException("invalid preview store reference");
         }
      }
   }

   private NpcDataExternalStore.State readState(File directory, UUID id) {
      File file = stateFile(directory, id);
      if (!file.isFile()) {
         return null;
      }

      try (FileInputStream input = new FileInputStream(file)) {
         CompoundTag root = NbtIo.readCompressed(input, NbtAccounter.unlimitedHeap());
         if (!root.contains("Data", 10)) {
            throw new IOException("missing Data compound");
         }

         NpcDataExternalStore.State state = new NpcDataExternalStore.State();
         state.id = id;
         state.owner = UUID.fromString(root.getString("Owner"));
         state.migration = root.getInt("MigrationState");
         state.data = root.getCompound("Data");
         state.modified = Files.getLastModifiedTime(file.toPath());
         state.length = file.length();
         return state;
      } catch (Exception e) {
         LOGGER.error("[{}] store read failed for {}", new Object[]{this.logTag, id, e});
         return null;
      }
   }

   private void writeState(File directory, NpcDataExternalStore.State state) throws IOException {
      CompoundTag root = new CompoundTag();
      root.putString("Owner", state.owner.toString());
      root.putInt("MigrationState", state.migration);
      root.put("Data", state.data.copy());
      writeCompressed(stateFile(directory, state.id), root);
   }

   private static NpcDataExternalStore.State fork(NpcDataExternalStore.State source, UUID owner) {
      NpcDataExternalStore.State copy = new NpcDataExternalStore.State();
      copy.id = UUID.randomUUID();
      copy.owner = owner;
      copy.data = source.data.copy();
      return copy;
   }

   private void persist(File directory, NpcDataExternalStore.State state, int migration) throws IOException {
      state.migration = migration;
      this.writeState(directory, state);
      if (!this.verifyData(directory, state)) {
         throw new IOException("external data verification failed");
      }

      File file = stateFile(directory, state.id);
      state.modified = Files.getLastModifiedTime(file.toPath());
      state.length = file.length();
   }

   private static boolean unchanged(File directory, NpcDataExternalStore.State state) throws IOException {
      File file = stateFile(directory, state.id);
      return file.isFile() && state.length == file.length() && state.modified != null && state.modified.equals(Files.getLastModifiedTime(file.toPath()));
   }

   public synchronized boolean makePortable(CompoundTag tag) {
      UUID id = parseId(tag.getString(this.idKey));
      return id == null ? tag.getString(this.idKey).isEmpty() : this.materialize(tag, this.directory(), id);
   }

   synchronized boolean makePortable(CompoundTag tag, File directory) {
      UUID id = parseId(tag.getString(this.idKey));
      return id == null ? tag.getString(this.idKey).isEmpty() : this.materialize(tag, directory, id);
   }

   private boolean materialize(CompoundTag tag, File directory, UUID id) {
      NpcDataExternalStore.State state = this.readState(directory, id);
      if (state != null && this.verifyData(directory, state)) {
         for (String key : state.data.getAllKeys()) {
            if (this.isDataKey(key) && !tag.contains(key)) {
               tag.put(key, state.data.get(key).copy());
            }
         }

         tag.remove(this.idKey);
         tag.remove(this.stateKey);
         return true;
      } else {
         LOGGER.error("[{}] cannot materialize clone {}; keeping inline NBT/reference", this.logTag, id);
         return false;
      }
   }

   public static boolean makeAllPortable(CompoundTag tag) {
      boolean complete = true;

      for (NpcDataExternalStore store : BUILTINS) {
         complete &= store.makePortable(tag);
      }

      for (NpcDataExternalStore store : addonStores()) {
         complete &= store.makePortable(tag);
      }

      return complete;
   }

   private static void writeCompressed(File target, CompoundTag tag) throws IOException {
      File parent = target.getParentFile();
      if (!parent.isDirectory() && !parent.mkdirs() && !parent.isDirectory()) {
         throw new IOException("cannot create " + parent);
      }

      File temp = new File(parent, target.getName() + ".tmp");

      try (FileOutputStream output = new FileOutputStream(temp)) {
         NbtIo.writeCompressed(tag, output);
      }

      try {
         Files.move(temp.toPath(), target.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
      } catch (IOException unsupported) {
         Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
      }
   }

   private static final class State {
      UUID id;
      UUID owner;
      int migration;
      CompoundTag data = new CompoundTag();
      FileTime modified;
      long length;
   }
}
