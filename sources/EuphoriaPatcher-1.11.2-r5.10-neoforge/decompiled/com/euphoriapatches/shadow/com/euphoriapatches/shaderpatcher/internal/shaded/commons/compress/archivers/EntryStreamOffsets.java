package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.archivers;

public interface EntryStreamOffsets {
   long OFFSET_UNKNOWN = -1L;

   long getDataOffset();

   boolean isStreamContiguous();
}
