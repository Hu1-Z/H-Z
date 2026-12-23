package org.lwjgl.util.nfd;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import javax.annotation.Nullable;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.Checks;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.system.NativeType;
import org.lwjgl.system.Struct;

public class NativeFileDialog {
   public static final int NFD_ERROR = 0;
   public static final int NFD_OKAY = 1;
   public static final int NFD_CANCEL = 2;

   protected NativeFileDialog() {
      throw new UnsupportedOperationException();
   }

   public static native void nNFD_FreePath(long var0);

   public static void NFD_FreePath(@NativeType("nfdchar_t *") ByteBuffer filePath) {
      if (Checks.CHECKS) {
         Checks.checkNT1(filePath);
      }

      nNFD_FreePath(MemoryUtil.memAddress(filePath));
   }

   public static void NFD_FreePath(@NativeType("nfdchar_t *") long filePath) {
      nNFD_FreePath(filePath);
   }

   @NativeType("nfdresult_t")
   public static native int NFD_Init();

   public static native void NFD_Quit();

   public static native int nNFD_OpenDialog(long var0, long var2, int var4, long var5);

   @NativeType("nfdresult_t")
   public static int NFD_OpenDialog(
      @NativeType("nfdchar_t **") PointerBuffer outPath,
      @Nullable @NativeType("nfdfilteritem_t const *") NFDFilterItem.Buffer filterList,
      @Nullable @NativeType("nfdchar_t const *") ByteBuffer defaultPath
   ) {
      if (Checks.CHECKS) {
         Checks.check(outPath, 1);
         Checks.checkNT1Safe(defaultPath);
         if (filterList != null) {
            Struct.validate(filterList.address(), Checks.remainingSafe(filterList), NFDFilterItem.SIZEOF, NFDFilterItem::validate);
         }
      }

      return nNFD_OpenDialog(
         MemoryUtil.memAddress(outPath), MemoryUtil.memAddressSafe(filterList), Checks.remainingSafe(filterList), MemoryUtil.memAddressSafe(defaultPath)
      );
   }

   @NativeType("nfdresult_t")
   public static int NFD_OpenDialog(
      @NativeType("nfdchar_t **") PointerBuffer outPath,
      @Nullable @NativeType("nfdfilteritem_t const *") NFDFilterItem.Buffer filterList,
      @Nullable @NativeType("nfdchar_t const *") CharSequence defaultPath
   ) {
      if (Checks.CHECKS) {
         Checks.check(outPath, 1);
         if (filterList != null) {
            Struct.validate(filterList.address(), Checks.remainingSafe(filterList), NFDFilterItem.SIZEOF, NFDFilterItem::validate);
         }
      }

      MemoryStack stack = MemoryStack.stackGet();
      int stackPointer = stack.getPointer();

      try {
         stack.nUTF8Safe(defaultPath, true);
         long defaultPathEncoded = defaultPath == null ? 0L : stack.getPointerAddress();
         return nNFD_OpenDialog(MemoryUtil.memAddress(outPath), MemoryUtil.memAddressSafe(filterList), Checks.remainingSafe(filterList), defaultPathEncoded);
      } finally {
         stack.setPointer(stackPointer);
      }
   }

   public static native int nNFD_OpenDialogMultiple(long var0, long var2, int var4, long var5);

   @NativeType("nfdresult_t")
   public static int NFD_OpenDialogMultiple(
      @NativeType("nfdpathset_t const **") PointerBuffer outPath,
      @Nullable @NativeType("nfdfilteritem_t const *") NFDFilterItem.Buffer filterList,
      @Nullable @NativeType("nfdchar_t const *") ByteBuffer defaultPath
   ) {
      if (Checks.CHECKS) {
         Checks.check(outPath, 1);
         Checks.checkNT1Safe(defaultPath);
         if (filterList != null) {
            Struct.validate(filterList.address(), Checks.remainingSafe(filterList), NFDFilterItem.SIZEOF, NFDFilterItem::validate);
         }
      }

      return nNFD_OpenDialogMultiple(
         MemoryUtil.memAddress(outPath), MemoryUtil.memAddressSafe(filterList), Checks.remainingSafe(filterList), MemoryUtil.memAddressSafe(defaultPath)
      );
   }

   @NativeType("nfdresult_t")
   public static int NFD_OpenDialogMultiple(
      @NativeType("nfdpathset_t const **") PointerBuffer outPath,
      @Nullable @NativeType("nfdfilteritem_t const *") NFDFilterItem.Buffer filterList,
      @Nullable @NativeType("nfdchar_t const *") CharSequence defaultPath
   ) {
      if (Checks.CHECKS) {
         Checks.check(outPath, 1);
         if (filterList != null) {
            Struct.validate(filterList.address(), Checks.remainingSafe(filterList), NFDFilterItem.SIZEOF, NFDFilterItem::validate);
         }
      }

      MemoryStack stack = MemoryStack.stackGet();
      int stackPointer = stack.getPointer();

      try {
         stack.nUTF8Safe(defaultPath, true);
         long defaultPathEncoded = defaultPath == null ? 0L : stack.getPointerAddress();
         return nNFD_OpenDialogMultiple(
            MemoryUtil.memAddress(outPath), MemoryUtil.memAddressSafe(filterList), Checks.remainingSafe(filterList), defaultPathEncoded
         );
      } finally {
         stack.setPointer(stackPointer);
      }
   }

   public static native int nNFD_SaveDialog(long var0, long var2, int var4, long var5, long var7);

   @NativeType("nfdresult_t")
   public static int NFD_SaveDialog(
      @NativeType("nfdchar_t **") PointerBuffer outPath,
      @Nullable @NativeType("nfdfilteritem_t const *") NFDFilterItem.Buffer filterList,
      @Nullable @NativeType("nfdchar_t const *") ByteBuffer defaultPath,
      @Nullable @NativeType("nfdchar_t const *") ByteBuffer defaultName
   ) {
      if (Checks.CHECKS) {
         Checks.check(outPath, 1);
         Checks.checkNT1Safe(defaultPath);
         Checks.checkNT1Safe(defaultName);
         if (filterList != null) {
            Struct.validate(filterList.address(), Checks.remainingSafe(filterList), NFDFilterItem.SIZEOF, NFDFilterItem::validate);
         }
      }

      return nNFD_SaveDialog(
         MemoryUtil.memAddress(outPath),
         MemoryUtil.memAddressSafe(filterList),
         Checks.remainingSafe(filterList),
         MemoryUtil.memAddressSafe(defaultPath),
         MemoryUtil.memAddressSafe(defaultName)
      );
   }

   @NativeType("nfdresult_t")
   public static int NFD_SaveDialog(
      @NativeType("nfdchar_t **") PointerBuffer outPath,
      @Nullable @NativeType("nfdfilteritem_t const *") NFDFilterItem.Buffer filterList,
      @Nullable @NativeType("nfdchar_t const *") CharSequence defaultPath,
      @Nullable @NativeType("nfdchar_t const *") CharSequence defaultName
   ) {
      if (Checks.CHECKS) {
         Checks.check(outPath, 1);
         if (filterList != null) {
            Struct.validate(filterList.address(), Checks.remainingSafe(filterList), NFDFilterItem.SIZEOF, NFDFilterItem::validate);
         }
      }

      MemoryStack stack = MemoryStack.stackGet();
      int stackPointer = stack.getPointer();

      try {
         stack.nUTF8Safe(defaultPath, true);
         long defaultPathEncoded = defaultPath == null ? 0L : stack.getPointerAddress();
         stack.nUTF8Safe(defaultName, true);
         long defaultNameEncoded = defaultName == null ? 0L : stack.getPointerAddress();
         return nNFD_SaveDialog(
            MemoryUtil.memAddress(outPath), MemoryUtil.memAddressSafe(filterList), Checks.remainingSafe(filterList), defaultPathEncoded, defaultNameEncoded
         );
      } finally {
         stack.setPointer(stackPointer);
      }
   }

   public static native int nNFD_PickFolder(long var0, long var2);

   @NativeType("nfdresult_t")
   public static int NFD_PickFolder(@NativeType("nfdchar_t **") PointerBuffer outPath, @Nullable @NativeType("nfdchar_t const *") ByteBuffer defaultPath) {
      if (Checks.CHECKS) {
         Checks.check(outPath, 1);
         Checks.checkNT1Safe(defaultPath);
      }

      return nNFD_PickFolder(MemoryUtil.memAddress(outPath), MemoryUtil.memAddressSafe(defaultPath));
   }

   @NativeType("nfdresult_t")
   public static int NFD_PickFolder(@NativeType("nfdchar_t **") PointerBuffer outPath, @Nullable @NativeType("nfdchar_t const *") CharSequence defaultPath) {
      if (Checks.CHECKS) {
         Checks.check(outPath, 1);
      }

      MemoryStack stack = MemoryStack.stackGet();
      int stackPointer = stack.getPointer();

      try {
         stack.nUTF8Safe(defaultPath, true);
         long defaultPathEncoded = defaultPath == null ? 0L : stack.getPointerAddress();
         return nNFD_PickFolder(MemoryUtil.memAddress(outPath), defaultPathEncoded);
      } finally {
         stack.setPointer(stackPointer);
      }
   }

   public static native long nNFD_GetError();

   @Nullable
   @NativeType("char const *")
   public static String NFD_GetError() {
      long __result = nNFD_GetError();
      return MemoryUtil.memUTF8Safe(__result);
   }

   public static native void NFD_ClearError();

   public static native int nNFD_PathSet_GetCount(long var0, long var2);

   @NativeType("nfdresult_t")
   public static int NFD_PathSet_GetCount(@NativeType("nfdpathset_t const *") long pathSet, @NativeType("nfdpathsetsize_t *") IntBuffer count) {
      if (Checks.CHECKS) {
         Checks.check(pathSet);
         Checks.check(count, 1);
      }

      return nNFD_PathSet_GetCount(pathSet, MemoryUtil.memAddress(count));
   }

   public static native int nNFD_PathSet_GetPath(long var0, int var2, long var3);

   @NativeType("nfdresult_t")
   public static int NFD_PathSet_GetPath(
      @NativeType("nfdpathset_t const *") long pathSet, @NativeType("nfdpathsetsize_t") int index, @NativeType("nfdchar_t **") PointerBuffer outPath
   ) {
      if (Checks.CHECKS) {
         Checks.check(pathSet);
         Checks.check(outPath, 1);
      }

      return nNFD_PathSet_GetPath(pathSet, index, MemoryUtil.memAddress(outPath));
   }

   public static native void nNFD_PathSet_FreePath(long var0);

   public static void NFD_PathSet_FreePath(@NativeType("nfdchar_t *") ByteBuffer filePath) {
      if (Checks.CHECKS) {
         Checks.checkNT1(filePath);
      }

      nNFD_PathSet_FreePath(MemoryUtil.memAddress(filePath));
   }

   public static void NFD_PathSet_FreePath(@NativeType("nfdchar_t *") long filePath) {
      nNFD_PathSet_FreePath(filePath);
   }

   public static native int nNFD_PathSet_GetEnum(long var0, long var2);

   @NativeType("nfdresult_t")
   public static int NFD_PathSet_GetEnum(@NativeType("nfdpathset_t const *") long pathSet, @NativeType("nfdpathsetenum_t *") NFDPathSetEnum outEnumerator) {
      if (Checks.CHECKS) {
         Checks.check(pathSet);
      }

      return nNFD_PathSet_GetEnum(pathSet, outEnumerator.address());
   }

   public static native void nNFD_PathSet_FreeEnum(long var0);

   public static void NFD_PathSet_FreeEnum(@NativeType("nfdpathsetenum_t *") NFDPathSetEnum enumerator) {
      nNFD_PathSet_FreeEnum(enumerator.address());
   }

   public static native int nNFD_PathSet_EnumNext(long var0, long var2);

   @NativeType("nfdresult_t")
   public static int NFD_PathSet_EnumNext(@NativeType("nfdpathsetenum_t *") NFDPathSetEnum enumerator, @NativeType("nfdchar_t **") PointerBuffer outPath) {
      if (Checks.CHECKS) {
         Checks.check(outPath, 1);
      }

      return nNFD_PathSet_EnumNext(enumerator.address(), MemoryUtil.memAddress(outPath));
   }

   public static native void nNFD_PathSet_Free(long var0);

   public static void NFD_PathSet_Free(@NativeType("nfdpathset_t const *") long pathSet) {
      if (Checks.CHECKS) {
         Checks.check(pathSet);
      }

      nNFD_PathSet_Free(pathSet);
   }

   public static native int nNFD_PathSet_GetCount(long var0, int[] var2);

   @NativeType("nfdresult_t")
   public static int NFD_PathSet_GetCount(@NativeType("nfdpathset_t const *") long pathSet, @NativeType("nfdpathsetsize_t *") int[] count) {
      if (Checks.CHECKS) {
         Checks.check(pathSet);
         Checks.check(count, 1);
      }

      return nNFD_PathSet_GetCount(pathSet, count);
   }

   static {
      LibNFD.initialize();
   }
}
