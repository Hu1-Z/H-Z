package com.sk89q.worldedit.registry.state;

import java.util.List;
import javax.annotation.Nullable;

public interface Property<T> {
   String getName();

   List<T> getValues();

   @Nullable
   T getValueFor(String string) throws IllegalArgumentException;
}
