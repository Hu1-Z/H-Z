package com.mrcrayfish.furniture.refurbished.data.tag;

import java.util.List;
import net.minecraft.tags.TagKey;

public interface TagSupplier<T> {
   List<TagKey<T>> getTags();
}
