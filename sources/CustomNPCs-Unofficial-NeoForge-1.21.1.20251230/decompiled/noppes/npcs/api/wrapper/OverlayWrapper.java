package noppes.npcs.api.wrapper;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Collection;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import noppes.npcs.api.item.IItemStack;
import noppes.npcs.api.overlay.ILabel;
import noppes.npcs.api.overlay.IOverlay;
import noppes.npcs.api.overlay.IOverlayComponent;
import noppes.npcs.api.overlay.IRenderItemOverlay;
import noppes.npcs.api.overlay.ITexturedRect;

public class OverlayWrapper implements IOverlay {
   private final Int2ObjectOpenHashMap<IOverlayComponent> components;
   private int id;
   private int linkSide = 5;

   public OverlayWrapper(int id) {
      this.id = id;
      this.components = new Int2ObjectOpenHashMap();
   }

   @Override
   public Collection<IOverlayComponent> getComponents() {
      return this.components.values();
   }

   @Override
   public ILabel addLabel(int id, String text, int x, int y) {
      ILabel label = new OverlayLabelWrapper(id, x, y, text);
      this.components.put(id, label);
      return label;
   }

   @Override
   public ITexturedRect addTexturedRect(int id, String texture, int x, int y, int width, int height) {
      ITexturedRect rect = new OverlayTexturedRectWrapper(id, x, y, texture, width, height);
      this.components.put(id, rect);
      return rect;
   }

   @Override
   public ITexturedRect addTexturedRectCrop(int id, String texture, int x, int y, int width, int height, int textureX, int textureY) {
      ITexturedRect rect = new OverlayTexturedRectWrapper(id, x, y, texture, width, height, textureX, textureY);
      this.components.put(id, rect);
      return rect;
   }

   @Override
   public ITexturedRect addTexturedRectCrop(
      int id, String texture, int x, int y, int width, int height, int textureX, int textureY, int textureMaxX, int textureMaxY
   ) {
      ITexturedRect rect = new OverlayTexturedRectWrapper(id, x, y, texture, width, height, textureX, textureY, textureMaxX, textureMaxY);
      this.components.put(id, rect);
      return rect;
   }

   @Override
   public IOverlayComponent getComponent(int id) {
      return (IOverlayComponent)this.components.get(id);
   }

   @Override
   public IRenderItemOverlay addRenderItem(int id, int x, int y, IItemStack item) {
      IRenderItemOverlay itemOverlay = new OverlayRenderItemWrapper(id, x, y, item);
      this.components.put(id, itemOverlay);
      return itemOverlay;
   }

   @Override
   public void removeComponent(int id) {
      this.components.remove(id);
   }

   @Override
   public void clear() {
      this.components.clear();
   }

   @Override
   public int getId() {
      return this.id;
   }

   @Override
   public void setLinkSide(int side) {
      this.linkSide = Math.min(9, Math.max(1, side));
   }

   @Override
   public int getLinkSide() {
      return this.linkSide;
   }

   @Override
   public void fromNbt(CompoundTag tagCompound) {
      this.id = tagCompound.getInt("id");
      this.linkSide = tagCompound.getInt("linkSide");
      this.components.clear();
      ListTag list = tagCompound.getList("components", 10);

      for (int i = 0; i < list.size(); i++) {
         CompoundTag compound = list.getCompound(i);
         int type = compound.getInt("type");
         IOverlayComponent component = null;
         switch (type) {
            case 0:
               component = new OverlayLabelWrapper(0, 0, 0, "");
               break;
            case 1:
               component = new OverlayTexturedRectWrapper(0, 0, 0, "", 0, 0);
               break;
            case 2:
               component = new OverlayRenderItemWrapper(0, 0, 0, null);
               break;
            default:
               continue;
         }

         component.fromNbt(compound);
         this.components.put(component.getId(), component);
      }
   }

   @Override
   public CompoundTag toNbt() {
      CompoundTag compound = new CompoundTag();
      compound.putInt("id", this.id);
      compound.putInt("linkSide", this.linkSide);
      ListTag list = new ListTag();
      ObjectIterator var3 = this.components.values().iterator();

      while (var3.hasNext()) {
         IOverlayComponent component = (IOverlayComponent)var3.next();
         CompoundTag comp = new CompoundTag();
         component.toNbt(comp);
         list.add(comp);
      }

      compound.put("components", list);
      return compound;
   }
}
