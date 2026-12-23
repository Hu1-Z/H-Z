package com.github.rinorsi.cadeditor.client;

import com.github.rinorsi.cadeditor.PlatformUtil;
import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.Unpooled;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.FriendlyByteBuf;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class Vault {
   private static final Logger LOGGER = LogManager.getLogger();
   private static final int CURRENT_VERSION = 0;
   private static final Path VAULT_FILE_OLD = PlatformUtil.getConfigDir().resolve("ibeeditor-clipboard.dat");
   private static final Path VAULT_FILE_LEGACY = PlatformUtil.getConfigDir().resolve("ibeeditor-vault.dat");
   private static final Path VAULT_FILE = PlatformUtil.getConfigDir().resolve("cadeditor-vault.dat");
   private static final FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
   private static Vault INSTANCE;
   private int version = 0;
   private List<CompoundTag> items = new ArrayList<>();
   private List<CompoundTag> entities = new ArrayList<>();

   private Vault() {
   }

   public List<CompoundTag> getItems() {
      return this.items;
   }

   public List<CompoundTag> getEntities() {
      return this.entities;
   }

   public boolean saveItem(CompoundTag tag) {
      if (this.items.contains(tag)) {
         return false;
      }

      this.items.add(tag);
      save();
      return true;
   }

   public boolean saveEntity(CompoundTag tag) {
      if (this.entities.contains(tag)) {
         return false;
      }

      this.entities.add(tag);
      save();
      return true;
   }

   public void clear() {
      this.items.clear();
      this.entities.clear();
   }

   public static void load() {
      if (Files.exists(VAULT_FILE)) {
         loadFromFile(VAULT_FILE);
      } else if (Files.exists(VAULT_FILE_LEGACY)) {
         LOGGER.info("检测到旧保险库文件，正在迁移");
         loadFromFile(VAULT_FILE_LEGACY);
         save();

         try {
            Files.deleteIfExists(VAULT_FILE_LEGACY);
         } catch (IOException e) {
            LOGGER.error("删除旧保险库文件时出错", e);
         }
      } else if (Files.exists(VAULT_FILE_OLD)) {
         LOGGER.info("检测到旧剪贴板文件，正在转换为保险库文件");
         loadFromFile(VAULT_FILE_OLD);

         try {
            Files.delete(VAULT_FILE_OLD);
         } catch (IOException e) {
            LOGGER.error("删除旧剪贴板文件时出错", e);
         }

         INSTANCE.version = 0;
         save();
      } else {
         LOGGER.info("生成空保险库");
         INSTANCE = new Vault();
         save();
      }
   }

   private static void loadFromFile(Path path) {
      INSTANCE = new Vault();

      try (InputStream is = Files.newInputStream(path)) {
         buffer.clear();
         readIntoBuffer(is);
         buffer.readerIndex(0);
         INSTANCE.version = readVersion();
         int itemCount = readSize("items");
         IntStream.range(0, itemCount).forEach(i -> INSTANCE.items.add(safeReadNbt()));
         int entityCount = readSize("entities");
         IntStream.range(0, entityCount).forEach(i -> INSTANCE.entities.add(safeReadNbt()));
         LOGGER.info("保险库已加载");
      } catch (Vault.VaultFileFormatException e) {
         LOGGER.warn("保险库文件格式无效：{}", e.getMessage());
      } catch (IOException e) {
         LOGGER.error("加载保险库时出错", e);
      } finally {
         buffer.clear();
      }
   }

   private static void readIntoBuffer(InputStream is) throws IOException {
      byte[] chunk = new byte[8192];

      int read;
      while ((read = is.read(chunk)) != -1) {
         buffer.writeBytes(chunk, 0, read);
      }
   }

   private static int readVersion() throws Vault.VaultFileFormatException {
      if (buffer.readableBytes() < 4) {
         throw new Vault.VaultFileFormatException("缺少版本头");
      } else {
         int version = buffer.readInt();
         if (version >= 0 && version <= 0) {
            return version;
         } else {
            throw new Vault.VaultFileFormatException("不支持的版本：" + version);
         }
      }
   }

   private static int readSize(String label) throws Vault.VaultFileFormatException {
      if (buffer.readableBytes() < 4) {
         throw new Vault.VaultFileFormatException(label + " 数量缺失");
      } else {
         int size = buffer.readInt();
         if (size < 0) {
            throw new Vault.VaultFileFormatException(label + " 数量为负数：" + size);
         } else {
            return size;
         }
      }
   }

   private static CompoundTag safeReadNbt() {
      int i = buffer.readerIndex();

      try {
         CompoundTag result = buffer.readNbt();
         if (result != null && !result.isEmpty()) {
            return result;
         } else {
            throw new RuntimeException("Tag is empty, this must be an error");
         }
      } catch (Exception e) {
         buffer.readerIndex(i);
         byte b0 = buffer.readByte();
         if (b0 != 10) {
            throw e;
         }

         buffer.readerIndex(i);

         try {
            return NbtIo.read(new ByteBufInputStream(buffer));
         } catch (IOException e0) {
            throw new RuntimeException(e0);
         }
      }
   }

   public static void save() {
      try (OutputStream os = Files.newOutputStream(VAULT_FILE)) {
         buffer.clear();
         buffer.writeInt(INSTANCE.version);
         buffer.writeInt(INSTANCE.items.size());
         INSTANCE.items.forEach(buffer::writeNbt);
         buffer.writeInt(INSTANCE.entities.size());
         INSTANCE.entities.forEach(buffer::writeNbt);
         buffer.readerIndex(0);
         buffer.readBytes(os, buffer.readableBytes());
         LOGGER.info("保险库已保存");
      } catch (IOException e) {
         LOGGER.error("保存保险库时出错", e);
      } finally {
         buffer.clear();
      }
   }

   public static Vault getInstance() {
      return INSTANCE;
   }

   private static final class VaultFileFormatException extends IOException {
      private static final long serialVersionUID = 1L;

      private VaultFileFormatException(String message) {
         super(message);
      }
   }
}
