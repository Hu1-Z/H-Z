package fi.dy.masa.litematica.gui.widgets;

import com.mojang.blaze3d.platform.NativeImage;
import fi.dy.masa.litematica.Litematica;
import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.gui.GuiSchematicBrowserBase;
import fi.dy.masa.litematica.gui.Icons;
import fi.dy.masa.litematica.schematic.LitematicaSchematic;
import fi.dy.masa.litematica.schematic.SchematicMetadata;
import fi.dy.masa.litematica.schematic.SchematicSchema;
import fi.dy.masa.malilib.gui.interfaces.ISelectionListener;
import fi.dy.masa.malilib.gui.widgets.WidgetFileBrowserBase;
import fi.dy.masa.malilib.gui.widgets.WidgetFileBrowserBase.DirectoryEntry;
import fi.dy.masa.malilib.render.RenderUtils;
import fi.dy.masa.malilib.util.Schema;
import fi.dy.masa.malilib.util.StringUtils;
import java.io.File;
import java.io.FileFilter;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.tuple.Pair;

public class WidgetSchematicBrowser extends WidgetFileBrowserBase {
   protected static final FileFilter SCHEMATIC_FILTER = new WidgetSchematicBrowser.FileFilterSchematics();
   protected final Map<File, SchematicMetadata> cachedMetadata = new HashMap<>();
   protected final Map<File, SchematicSchema> cachedVersion = new HashMap<>();
   protected final Map<File, Pair<ResourceLocation, DynamicTexture>> cachedPreviewImages = new HashMap<>();
   protected final GuiSchematicBrowserBase parent;
   protected final int infoWidth;
   protected final int infoHeight;

   public WidgetSchematicBrowser(
      int x, int y, int width, int height, GuiSchematicBrowserBase parent, @Nullable ISelectionListener<DirectoryEntry> selectionListener
   ) {
      super(
         x,
         y,
         width,
         height,
         DataManager.getDirectoryCache(),
         parent.getBrowserContext(),
         parent.getDefaultDirectory(),
         selectionListener,
         Icons.FILE_ICON_LITEMATIC
      );
      this.title = StringUtils.translate("litematica.gui.title.schematic_browser", new Object[0]);
      this.infoWidth = 170;
      this.infoHeight = 290;
      this.parent = parent;
   }

   protected int getBrowserWidthForTotalWidth(int width) {
      return super.getBrowserWidthForTotalWidth(width) - this.infoWidth;
   }

   public void onClose() {
      super.onClose();
      this.clearPreviewImages();
   }

   protected File getRootDirectory() {
      return DataManager.getSchematicsBaseDirectory();
   }

   protected FileFilter getFileFilter() {
      return SCHEMATIC_FILTER;
   }

   protected void drawAdditionalContents(int mouseX, int mouseY, GuiGraphics drawContext) {
      this.drawSelectedSchematicInfo((DirectoryEntry)this.getLastSelectedEntry(), drawContext);
   }

   protected void drawSelectedSchematicInfo(@Nullable DirectoryEntry entry, GuiGraphics drawContext) {
      int x = this.posX + this.totalWidth - this.infoWidth;
      int y = this.posY;
      int height = Math.min(this.infoHeight, this.parent.getMaxInfoHeight());
      RenderUtils.drawOutlinedBox(x, y, this.infoWidth, height, -1610612736, -6710887);
      if (entry != null) {
         Pair<SchematicSchema, SchematicMetadata> metaPair = this.getSchematicVersionAndMetadata(entry);
         if (metaPair != null) {
            SchematicMetadata meta = (SchematicMetadata)metaPair.getRight();
            SchematicSchema version = (SchematicSchema)metaPair.getLeft();
            if (meta != null) {
               RenderUtils.color(1.0F, 1.0F, 1.0F, 1.0F);
               x += 3;
               y += 3;
               int textColor = -1061109568;
               int valueColor = -1;
               String str = StringUtils.translate("litematica.gui.label.schematic_info.name", new Object[0]);
               this.drawString(drawContext, str, x, y, textColor);
               y += 12;
               this.drawString(drawContext, meta.getName(), x + 4, y, valueColor);
               y += 12;
               str = StringUtils.translate("litematica.gui.label.schematic_info.schematic_author", new Object[]{meta.getAuthor()});
               this.drawString(drawContext, str, x, y, textColor);
               y += 12;
               String strDate = DATE_FORMAT.format(new Date(meta.getTimeCreated()));
               str = StringUtils.translate("litematica.gui.label.schematic_info.time_created", new Object[]{strDate});
               this.drawString(drawContext, str, x, y, textColor);
               y += 12;
               if (meta.hasBeenModified()) {
                  strDate = DATE_FORMAT.format(new Date(meta.getTimeModified()));
                  str = StringUtils.translate("litematica.gui.label.schematic_info.time_modified", new Object[]{strDate});
                  this.drawString(drawContext, str, x, y, textColor);
                  y += 12;
               }

               str = StringUtils.translate("litematica.gui.label.schematic_info.region_count", new Object[]{meta.getRegionCount()});
               this.drawString(drawContext, str, x, y, textColor);
               y += 12;
               if (this.parent.height >= 340) {
                  str = StringUtils.translate("litematica.gui.label.schematic_info.total_volume", new Object[]{meta.getTotalVolume()});
                  this.drawString(drawContext, str, x, y, textColor);
                  y += 12;
                  if (meta.getTotalBlocks() > 0) {
                     str = StringUtils.translate("litematica.gui.label.schematic_info.total_blocks", new Object[]{meta.getTotalBlocks()});
                     this.drawString(drawContext, str, x, y, textColor);
                     y += 12;
                  }

                  str = StringUtils.translate("litematica.gui.label.schematic_info.enclosing_size", new Object[0]);
                  this.drawString(drawContext, str, x, y, textColor);
                  y += 12;
                  Vec3i areaSize = meta.getEnclosingSize();
                  String tmp = String.format("%d x %d x %d", areaSize.getX(), areaSize.getY(), areaSize.getZ());
                  this.drawString(drawContext, tmp, x + 4, y, valueColor);
                  y += 12;
               } else {
                  if (meta.getTotalBlocks() > 0) {
                     str = StringUtils.translate(
                        "litematica.gui.label.schematic_info.total_blocks_and_volume", new Object[]{meta.getTotalBlocks(), meta.getTotalVolume()}
                     );
                     this.drawString(drawContext, str, x, y, textColor);
                     y += 12;
                  } else {
                     str = StringUtils.translate("litematica.gui.label.schematic_info.total_volume", new Object[]{meta.getTotalVolume()});
                     this.drawString(drawContext, str, x, y, textColor);
                     y += 12;
                  }

                  Vec3i areaSize = meta.getEnclosingSize();
                  String tmp = String.format("%d x %d x %d", areaSize.getX(), areaSize.getY(), areaSize.getZ());
                  str = StringUtils.translate("litematica.gui.label.schematic_info.enclosing_size_value", new Object[]{tmp});
                  this.drawString(drawContext, str, x, y, textColor);
                  y += 12;
               }

               if (version != null) {
                  switch (meta.getFileType()) {
                     case LITEMATICA_SCHEMATIC:
                        str = StringUtils.translate("litematica.gui.label.schematic_info.version", new Object[]{version.litematicVersion()});
                        this.drawString(drawContext, str, x, y, textColor);
                        y += 12;
                        break;
                     case SPONGE_SCHEMATIC:
                        str = StringUtils.translate("litematica.gui.label.schematic_info.sponge_version", new Object[]{version.litematicVersion()});
                        this.drawString(drawContext, str, x, y, textColor);
                        y += 12;
                        break;
                     case VANILLA_STRUCTURE:
                        str = StringUtils.translate("litematica.gui.label.schematic_info.vanilla_version", new Object[0]);
                        this.drawString(drawContext, str, x, y, textColor);
                        y += 12;
                  }

                  Schema schema = Schema.getSchemaByDataVersion(version.minecraftDataVersion());
                  if (schema != null) {
                     if (version.minecraftDataVersion() - LitematicaSchematic.MINECRAFT_DATA_VERSION > 100) {
                        str = StringUtils.translate(
                           "litematica.gui.label.schematic_info.schema.newer", new Object[]{schema.getString(), version.minecraftDataVersion()}
                        );
                     } else {
                        str = StringUtils.translate(
                           "litematica.gui.label.schematic_info.schema", new Object[]{schema.getString(), version.minecraftDataVersion()}
                        );
                     }

                     this.drawString(drawContext, str, x, y, textColor);
                     y += 12;
                  }
               }

               Pair<ResourceLocation, DynamicTexture> pair = this.cachedPreviewImages.get(entry.getFullPath());
               if (pair != null) {
                  y += 14;
                  int iconSize = ((DynamicTexture)pair.getRight()).getPixels().getWidth();
                  boolean needsScaling = height < this.infoHeight;
                  RenderUtils.color(1.0F, 1.0F, 1.0F, 1.0F);
                  if (needsScaling) {
                     iconSize = height - y + this.posY - 6;
                  }

                  RenderUtils.drawOutlinedBox(x + 4, y, iconSize, iconSize, -1610612736, -6710887);
                  drawContext.blit((ResourceLocation)pair.getLeft(), x + 4, y, 0.0F, 0.0F, iconSize, iconSize, iconSize, iconSize);
               }
            }
         }
      }
   }

   public void clearSchematicMetadataCache() {
      this.clearPreviewImages();
      this.cachedMetadata.clear();
      this.cachedPreviewImages.clear();
      this.cachedVersion.clear();
   }

   @Deprecated
   @Nullable
   protected SchematicMetadata getSchematicMetadata(DirectoryEntry entry) {
      File file = new File(entry.getDirectory(), entry.getName());
      SchematicMetadata meta = this.cachedMetadata.get(file);
      if (meta == null && !this.cachedMetadata.containsKey(file)) {
         if (entry.getName().endsWith(".litematic")) {
            meta = LitematicaSchematic.readMetadataFromFile(entry.getDirectory(), entry.getName());
            if (meta != null) {
               this.createPreviewImage(file, meta);
            }
         }

         this.cachedMetadata.put(file, meta);
      }

      return meta;
   }

   @Nullable
   protected Pair<SchematicSchema, SchematicMetadata> getSchematicVersionAndMetadata(DirectoryEntry entry) {
      File file = new File(entry.getDirectory(), entry.getName());
      SchematicMetadata meta = this.cachedMetadata.get(file);
      SchematicSchema version = this.cachedVersion.get(file);
      if (meta == null && !this.cachedMetadata.containsKey(file)) {
         Pair<SchematicSchema, SchematicMetadata> pair = LitematicaSchematic.readMetadataAndVersionFromFile(entry.getDirectory(), entry.getName());
         if (pair != null) {
            meta = (SchematicMetadata)pair.getRight();
            version = (SchematicSchema)pair.getLeft();
            if (entry.getName().endsWith(".litematic")) {
               this.createPreviewImage(file, meta);
            }

            this.cachedMetadata.put(file, meta);
            this.cachedVersion.put(file, version);
         }
      }

      return Pair.of(version, meta);
   }

   private void clearPreviewImages() {
      for (Pair<ResourceLocation, DynamicTexture> pair : this.cachedPreviewImages.values()) {
         this.mc.getTextureManager().release((ResourceLocation)pair.getLeft());
      }
   }

   private void createPreviewImage(File file, SchematicMetadata meta) {
      int[] previewImageData = meta.getPreviewImagePixelData();
      if (previewImageData != null && previewImageData.length > 0) {
         int size = (int)Math.sqrt(previewImageData.length);
         if (size * size == previewImageData.length) {
            try {
               NativeImage image = new NativeImage(size, size, false);
               DynamicTexture tex = new DynamicTexture(image);
               ResourceLocation rl = ResourceLocation.fromNamespaceAndPath("litematica", DigestUtils.sha1Hex(file.getAbsolutePath()));
               this.mc.getTextureManager().register(rl, tex);
               int y = 0;
               int i = 0;

               while (y < size) {
                  for (int x = 0; x < size; x++) {
                     int val = previewImageData[i++];
                     val = val & -16711936 | (val & 0xFF0000) >> 16 | (val & 0xFF) << 16;
                     image.setPixelRGBA(x, y, val);
                  }

                  y++;
               }

               tex.upload();
               this.cachedPreviewImages.put(file, Pair.of(rl, tex));
            } catch (Exception e) {
               Litematica.LOGGER.warn("Failed to create a preview image", e);
            }
         }
      }
   }

   public static class FileFilterSchematics implements FileFilter {
      @Override
      public boolean accept(File pathName) {
         String name = pathName.getName();
         return name.endsWith(".litematic") || name.endsWith(".schem") || name.endsWith(".schematic") || name.endsWith(".nbt");
      }
   }
}
