package noppes.npcs.api.overlay;

import java.util.Collection;
import net.minecraft.nbt.CompoundTag;
import noppes.npcs.api.item.IItemStack;

public interface IOverlay {
   int getId();

   void setLinkSide(int var1);

   int getLinkSide();

   ILabel addLabel(int var1, String var2, int var3, int var4);

   ITexturedRect addTexturedRect(int var1, String var2, int var3, int var4, int var5, int var6);

   ITexturedRect addTexturedRectCrop(int var1, String var2, int var3, int var4, int var5, int var6, int var7, int var8);

   ITexturedRect addTexturedRectCrop(int var1, String var2, int var3, int var4, int var5, int var6, int var7, int var8, int var9, int var10);

   IOverlayComponent getComponent(int var1);

   IRenderItemOverlay addRenderItem(int var1, int var2, int var3, IItemStack var4);

   Collection<IOverlayComponent> getComponents();

   void removeComponent(int var1);

   void clear();

   CompoundTag toNbt();

   void fromNbt(CompoundTag var1);
}
