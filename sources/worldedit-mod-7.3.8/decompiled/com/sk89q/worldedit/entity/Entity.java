package com.sk89q.worldedit.entity;

import com.sk89q.worldedit.extension.platform.Locatable;
import com.sk89q.worldedit.util.Faceted;
import javax.annotation.Nullable;

public interface Entity extends Faceted, Locatable {
   @Nullable
   BaseEntity getState();

   boolean remove();
}
