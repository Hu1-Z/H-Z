package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.archivers.zip;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.bzip2.BZip2CompressorInputStream;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.deflate64.Deflate64CompressorInputStream;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.xz.XZCompressorInputStream;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.compressors.zstandard.ZstdCompressorInputStream;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.BoundedArchiveInputStream;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.BoundedSeekableByteChannelInputStream;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.InputStreamStatistics;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.SeekableInMemoryByteChannel;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.io.Charsets;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.io.FilenameUtils;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.io.IOUtils;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.io.build.AbstractOrigin;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.io.build.AbstractStreamBuilder;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.io.function.IOFunction;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.io.function.IOStream;
import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.io.input.BoundedInputStream;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.Closeable;
import java.io.EOFException;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.SequenceInputStream;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;
import java.nio.channels.SeekableByteChannel;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.zip.Inflater;
import java.util.zip.ZipException;

public class ZipFile implements Closeable {
   private static final String DEFAULT_CHARSET_NAME = StandardCharsets.UTF_8.name();
   private static final EnumSet<StandardOpenOption> READ = EnumSet.of(StandardOpenOption.READ);
   private static final int HASH_SIZE = 509;
   static final int NIBLET_MASK = 15;
   static final int BYTE_SHIFT = 8;
   private static final int POS_0 = 0;
   private static final int POS_1 = 1;
   private static final int POS_2 = 2;
   private static final int POS_3 = 3;
   private static final byte[] ONE_ZERO_BYTE = new byte[1];
   private static final int CFH_LEN = 42;
   private static final long CFH_SIG = ZipLong.getValue(ZipArchiveOutputStream.CFH_SIG);
   static final int MIN_EOCD_SIZE = 22;
   private static final int MAX_EOCD_SIZE = 65557;
   private static final int CFD_LENGTH_OFFSET = 12;
   private static final int CFD_DISK_OFFSET = 6;
   private static final int CFD_LOCATOR_RELATIVE_OFFSET = 8;
   private static final int ZIP64_EOCDL_LENGTH = 20;
   private static final int ZIP64_EOCDL_LOCATOR_OFFSET = 8;
   private static final int ZIP64_EOCD_CFD_LOCATOR_OFFSET = 48;
   private static final int ZIP64_EOCD_CFD_DISK_OFFSET = 20;
   private static final int ZIP64_EOCD_CFD_LOCATOR_RELATIVE_OFFSET = 24;
   private static final long LFH_OFFSET_FOR_FILENAME_LENGTH = 26L;
   private static final Comparator<ZipArchiveEntry> offsetComparator = Comparator.comparingLong(ZipArchiveEntry::getDiskNumberStart)
      .thenComparingLong(ZipArchiveEntry::getLocalHeaderOffset);
   private final List<ZipArchiveEntry> entries = new LinkedList<>();
   private final Map<String, LinkedList<ZipArchiveEntry>> nameMap = new HashMap<>(509);
   private final Charset encoding;
   private final ZipEncoding zipEncoding;
   private final SeekableByteChannel archive;
   private final boolean useUnicodeExtraFields;
   private volatile boolean closed = true;
   private final boolean isSplitZipArchive;
   private final byte[] dwordBuf = new byte[8];
   private final byte[] wordBuf = new byte[4];
   private final byte[] cfhBuf = new byte[42];
   private final byte[] shortBuf = new byte[2];
   private final ByteBuffer dwordBbuf = ByteBuffer.wrap(this.dwordBuf);
   private final ByteBuffer wordBbuf = ByteBuffer.wrap(this.wordBuf);
   private final ByteBuffer cfhBbuf = ByteBuffer.wrap(this.cfhBuf);
   private final ByteBuffer shortBbuf = ByteBuffer.wrap(this.shortBuf);
   private final IOFunction<InputStream, InputStream> zstdInputStreamFactory;
   private long centralDirectoryStartDiskNumber;
   private long centralDirectoryStartRelativeOffset;
   private long centralDirectoryStartOffset;
   private long firstLocalFileHeaderOffset;

   public static ZipFile.Builder builder() {
      return new ZipFile.Builder();
   }

   public static void closeQuietly(ZipFile zipFile) {
      IOUtils.closeQuietly(zipFile);
   }

   private static SeekableByteChannel newReadByteChannel(Path path) throws IOException {
      return Files.newByteChannel(path, READ);
   }

   private static SeekableByteChannel openZipChannel(Path path, long maxNumberOfDisks, OpenOption[] openOptions) throws IOException {
      FileChannel channel = FileChannel.open(path, StandardOpenOption.READ);

      try {
         boolean is64 = positionAtEndOfCentralDirectoryRecord(channel);
         long numberOfDisks;
         if (is64) {
            channel.position(channel.position() + 4L + 4L + 8L);
            ByteBuffer buf = ByteBuffer.allocate(4);
            buf.order(ByteOrder.LITTLE_ENDIAN);
            com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.IOUtils.readFully(channel, buf);
            ((Buffer)buf).flip();
            numberOfDisks = buf.getInt() & 4294967295L;
         } else {
            channel.position(channel.position() + 4L);
            ByteBuffer buf = ByteBuffer.allocate(2);
            buf.order(ByteOrder.LITTLE_ENDIAN);
            com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.IOUtils.readFully(channel, buf);
            ((Buffer)buf).flip();
            numberOfDisks = (buf.getShort() & '\uffff') + 1;
         }

         if (numberOfDisks > Math.min(maxNumberOfDisks, 2147483647L)) {
            throw new IOException("Too many disks for zip archive, max=" + Math.min(maxNumberOfDisks, 2147483647L) + " actual=" + numberOfDisks);
         }

         if (numberOfDisks <= 1L) {
            return channel;
         }

         channel.close();
         Path parent = path.getParent();
         String basename = FilenameUtils.removeExtension(Objects.toString(path.getFileName(), null));
         return ZipSplitReadOnlySeekableByteChannel.forPaths(IntStream.range(0, (int)numberOfDisks).mapToObj(i -> {
            if (i == numberOfDisks - 1L) {
               return path;
            }

            Path lowercase = parent.resolve(String.format("%s.z%02d", basename, i + 1));
            if (Files.exists(lowercase)) {
               return lowercase;
            }

            Path uppercase = parent.resolve(String.format("%s.Z%02d", basename, i + 1));
            return Files.exists(uppercase) ? uppercase : lowercase;
         }).collect(Collectors.toList()), openOptions);
      } catch (Throwable ex) {
         IOUtils.closeQuietly(channel);
         throw ex;
      }
   }

   private static boolean positionAtEndOfCentralDirectoryRecord(SeekableByteChannel channel) throws IOException {
      boolean found = tryToLocateSignature(channel, 22L, 65557L, ZipArchiveOutputStream.EOCD_SIG);
      if (!found) {
         throw new ZipException("Archive is not a ZIP archive");
      }

      boolean found64 = false;
      long position = channel.position();
      if (position > 20L) {
         ByteBuffer wordBuf = ByteBuffer.allocate(4);
         channel.position(channel.position() - 20L);
         ((Buffer)wordBuf).rewind();
         com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.IOUtils.readFully(channel, wordBuf);
         ((Buffer)wordBuf).flip();
         found64 = wordBuf.equals(ByteBuffer.wrap(ZipArchiveOutputStream.ZIP64_EOCD_LOC_SIG));
         if (!found64) {
            channel.position(position);
         } else {
            channel.position(channel.position() - 4L);
         }
      }

      return found64;
   }

   static int toPlatform(int versionMadeBy) {
      return versionMadeBy >> 8 & 15;
   }

   private static boolean tryToLocateSignature(SeekableByteChannel channel, long minDistanceFromEnd, long maxDistanceFromEnd, byte[] sig) throws IOException {
      ByteBuffer wordBuf = ByteBuffer.allocate(4);
      boolean found = false;
      long off = channel.size() - minDistanceFromEnd;
      long stopSearching = Math.max(0L, channel.size() - maxDistanceFromEnd);
      if (off >= 0L) {
         for (; off >= stopSearching; off--) {
            channel.position(off);

            try {
               ((Buffer)wordBuf).rewind();
               com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.IOUtils.readFully(channel, wordBuf);
               ((Buffer)wordBuf).flip();
            } catch (EOFException ex) {
               break;
            }

            int curr = wordBuf.get();
            if (curr == sig[0]) {
               int var14 = wordBuf.get();
               if (var14 == sig[1]) {
                  var14 = wordBuf.get();
                  if (var14 == sig[2]) {
                     var14 = wordBuf.get();
                     if (var14 == sig[3]) {
                        found = true;
                        break;
                     }
                  }
               }
            }
         }
      }

      if (found) {
         channel.position(off);
      }

      return found;
   }

   @Deprecated
   public ZipFile(File file) throws IOException {
      this(file, DEFAULT_CHARSET_NAME);
   }

   @Deprecated
   public ZipFile(File file, String encoding) throws IOException {
      this(file.toPath(), encoding, true);
   }

   @Deprecated
   public ZipFile(File file, String encoding, boolean useUnicodeExtraFields) throws IOException {
      this(file.toPath(), encoding, useUnicodeExtraFields, false);
   }

   @Deprecated
   public ZipFile(File file, String encoding, boolean useUnicodeExtraFields, boolean ignoreLocalFileHeader) throws IOException {
      this(newReadByteChannel(file.toPath()), file.getAbsolutePath(), encoding, useUnicodeExtraFields, true, ignoreLocalFileHeader);
   }

   @Deprecated
   public ZipFile(Path path) throws IOException {
      this(path, DEFAULT_CHARSET_NAME);
   }

   @Deprecated
   public ZipFile(Path path, String encoding) throws IOException {
      this(path, encoding, true);
   }

   @Deprecated
   public ZipFile(Path path, String encoding, boolean useUnicodeExtraFields) throws IOException {
      this(path, encoding, useUnicodeExtraFields, false);
   }

   @Deprecated
   public ZipFile(Path path, String encoding, boolean useUnicodeExtraFields, boolean ignoreLocalFileHeader) throws IOException {
      this(newReadByteChannel(path), path.toAbsolutePath().toString(), encoding, useUnicodeExtraFields, true, ignoreLocalFileHeader);
   }

   @Deprecated
   public ZipFile(SeekableByteChannel channel) throws IOException {
      this(channel, "a SeekableByteChannel", DEFAULT_CHARSET_NAME, true);
   }

   @Deprecated
   public ZipFile(SeekableByteChannel channel, String encoding) throws IOException {
      this(channel, "a SeekableByteChannel", encoding, true);
   }

   private ZipFile(
      SeekableByteChannel channel,
      String channelDescription,
      Charset encoding,
      boolean useUnicodeExtraFields,
      boolean closeOnError,
      boolean ignoreLocalFileHeader,
      IOFunction<InputStream, InputStream> zstdInputStream
   ) throws IOException {
      this.isSplitZipArchive = channel instanceof ZipSplitReadOnlySeekableByteChannel;
      this.encoding = Charsets.toCharset(encoding, ZipFile.Builder.DEFAULT_CHARSET);
      this.zipEncoding = ZipEncodingHelper.getZipEncoding(encoding);
      this.useUnicodeExtraFields = useUnicodeExtraFields;
      this.archive = channel;
      this.zstdInputStreamFactory = zstdInputStream;
      boolean success = false;

      try {
         Map<ZipArchiveEntry, ZipFile.NameAndComment> entriesWithoutUTF8Flag = this.populateFromCentralDirectory();
         if (!ignoreLocalFileHeader) {
            this.resolveLocalFileHeaderData(entriesWithoutUTF8Flag);
         }

         this.fillNameMap();
         success = true;
      } catch (IOException e) {
         throw new IOException("Error reading Zip content from " + channelDescription, e);
      } finally {
         this.closed = !success;
         if (!success && closeOnError) {
            IOUtils.closeQuietly(this.archive);
         }
      }
   }

   @Deprecated
   public ZipFile(SeekableByteChannel channel, String channelDescription, String encoding, boolean useUnicodeExtraFields) throws IOException {
      this(channel, channelDescription, encoding, useUnicodeExtraFields, false, false);
   }

   @Deprecated
   public ZipFile(SeekableByteChannel channel, String channelDescription, String encoding, boolean useUnicodeExtraFields, boolean ignoreLocalFileHeader) throws IOException {
      this(channel, channelDescription, encoding, useUnicodeExtraFields, false, ignoreLocalFileHeader);
   }

   private ZipFile(
      SeekableByteChannel channel,
      String channelDescription,
      String encoding,
      boolean useUnicodeExtraFields,
      boolean closeOnError,
      boolean ignoreLocalFileHeader
   ) throws IOException {
      this(channel, channelDescription, Charsets.toCharset(encoding), useUnicodeExtraFields, closeOnError, ignoreLocalFileHeader, null);
   }

   @Deprecated
   public ZipFile(String name) throws IOException {
      this(new File(name).toPath(), DEFAULT_CHARSET_NAME);
   }

   @Deprecated
   public ZipFile(String name, String encoding) throws IOException {
      this(new File(name).toPath(), encoding, true);
   }

   public boolean canReadEntryData(ZipArchiveEntry entry) {
      return ZipUtil.canHandleEntryData(entry);
   }

   @Override
   public void close() throws IOException {
      this.closed = true;
      this.archive.close();
   }

   public void copyRawEntries(ZipArchiveOutputStream target, ZipArchiveEntryPredicate predicate) throws IOException {
      Enumeration<ZipArchiveEntry> src = this.getEntriesInPhysicalOrder();

      while (src.hasMoreElements()) {
         ZipArchiveEntry entry = src.nextElement();
         if (predicate.test(entry)) {
            target.addRawArchiveEntry(entry, this.getRawInputStream(entry));
         }
      }
   }

   private BoundedArchiveInputStream createBoundedInputStream(long start, long remaining) {
      if (start >= 0L && remaining >= 0L && start + remaining >= start) {
         return this.archive instanceof FileChannel
            ? new ZipFile.BoundedFileChannelInputStream(start, remaining, (FileChannel)this.archive)
            : new BoundedSeekableByteChannelInputStream(start, remaining, this.archive);
      } else {
         throw new IllegalArgumentException("Corrupted archive, stream boundaries are out of range");
      }
   }

   InputStream createZstdInputStream(InputStream in) throws IOException {
      return this.zstdInputStreamFactory != null ? this.zstdInputStreamFactory.apply(in) : new ZstdCompressorInputStream(in);
   }

   private void fillNameMap() {
      this.entries.forEach(ze -> {
         String name = ze.getName();
         LinkedList<ZipArchiveEntry> entriesOfThatName = this.nameMap.computeIfAbsent(name, k -> new LinkedList<>());
         entriesOfThatName.addLast(ze);
      });
   }

   @Override
   protected void finalize() throws Throwable {
      try {
         if (!this.closed) {
            this.close();
         }
      } finally {
         super.finalize();
      }
   }

   public InputStream getContentBeforeFirstLocalFileHeader() {
      return this.firstLocalFileHeaderOffset == 0L ? null : this.createBoundedInputStream(0L, this.firstLocalFileHeaderOffset);
   }

   private long getDataOffset(ZipArchiveEntry ze) throws IOException {
      long s = ze.getDataOffset();
      if (s == -1L) {
         this.setDataOffset(ze);
         return ze.getDataOffset();
      } else {
         return s;
      }
   }

   public String getEncoding() {
      return this.encoding.name();
   }

   public Enumeration<ZipArchiveEntry> getEntries() {
      return Collections.enumeration(this.entries);
   }

   public Iterable<ZipArchiveEntry> getEntries(String name) {
      return this.nameMap.getOrDefault(name, ZipArchiveEntry.EMPTY_LINKED_LIST);
   }

   public Enumeration<ZipArchiveEntry> getEntriesInPhysicalOrder() {
      ZipArchiveEntry[] allEntries = this.entries.toArray(ZipArchiveEntry.EMPTY_ARRAY);
      return Collections.enumeration(Arrays.asList(this.sortByOffset(allEntries)));
   }

   public Iterable<ZipArchiveEntry> getEntriesInPhysicalOrder(String name) {
      LinkedList<ZipArchiveEntry> linkedList = this.nameMap.getOrDefault(name, ZipArchiveEntry.EMPTY_LINKED_LIST);
      return Arrays.asList(this.sortByOffset(linkedList.toArray(ZipArchiveEntry.EMPTY_ARRAY)));
   }

   public ZipArchiveEntry getEntry(String name) {
      LinkedList<ZipArchiveEntry> entries = this.nameMap.get(name);
      return entries != null ? entries.getFirst() : null;
   }

   public long getFirstLocalFileHeaderOffset() {
      return this.firstLocalFileHeaderOffset;
   }

   public InputStream getInputStream(ZipArchiveEntry entry) throws IOException {
      if (!(entry instanceof ZipFile.Entry)) {
         return null;
      }

      ZipUtil.checkRequestedFeatures(entry);
      InputStream is = new BufferedInputStream(this.getRawInputStream(entry));
      switch (ZipMethod.getMethodByCode(entry.getMethod())) {
         case STORED:
            return new ZipFile.StoredStatisticsStream(is);
         case UNSHRINKING:
            return new UnshrinkingInputStream(is);
         case IMPLODING:
            try {
               return new ExplodingInputStream(
                  entry.getGeneralPurposeBit().getSlidingDictionarySize(), entry.getGeneralPurposeBit().getNumberOfShannonFanoTrees(), is
               );
            } catch (IllegalArgumentException ex) {
               throw new IOException("bad IMPLODE data", ex);
            }
         case DEFLATED:
            final Inflater inflater = new Inflater(true);
            return new InflaterInputStreamWithStatistics(new SequenceInputStream(is, new ByteArrayInputStream(ONE_ZERO_BYTE)), inflater) {
               @Override
               public void close() throws IOException {
                  try {
                     super.close();
                  } finally {
                     inflater.end();
                  }
               }
            };
         case BZIP2:
            return new BZip2CompressorInputStream(is);
         case ENHANCED_DEFLATED:
            return new Deflate64CompressorInputStream(is);
         case ZSTD:
         case ZSTD_DEPRECATED:
            return this.createZstdInputStream(is);
         case XZ:
            return new XZCompressorInputStream(is);
         case AES_ENCRYPTED:
         case EXPANDING_LEVEL_1:
         case EXPANDING_LEVEL_2:
         case EXPANDING_LEVEL_3:
         case EXPANDING_LEVEL_4:
         case JPEG:
         case LZMA:
         case PKWARE_IMPLODING:
         case PPMD:
         case TOKENIZATION:
         case UNKNOWN:
         case WAVPACK:
         default:
            throw new UnsupportedZipFeatureException(ZipMethod.getMethodByCode(entry.getMethod()), entry);
      }
   }

   public InputStream getRawInputStream(ZipArchiveEntry entry) throws IOException {
      if (!(entry instanceof ZipFile.Entry)) {
         return null;
      }

      long start = this.getDataOffset(entry);
      return start == -1L ? null : this.createBoundedInputStream(start, entry.getCompressedSize());
   }

   public String getUnixSymlink(ZipArchiveEntry entry) throws IOException {
      if (entry != null && entry.isUnixSymlink()) {
         InputStream in = this.getInputStream(entry);

         String var3;
         try {
            var3 = this.zipEncoding.decode(IOUtils.toByteArray(in));
         } catch (Throwable var6) {
            if (in != null) {
               try {
                  in.close();
               } catch (Throwable var5) {
                  var6.addSuppressed(var5);
               }
            }

            throw var6;
         }

         if (in != null) {
            in.close();
         }

         return var3;
      } else {
         return null;
      }
   }

   private Map<ZipArchiveEntry, ZipFile.NameAndComment> populateFromCentralDirectory() throws IOException {
      HashMap<ZipArchiveEntry, ZipFile.NameAndComment> noUTF8Flag = new HashMap<>();
      this.positionAtCentralDirectory();
      this.centralDirectoryStartOffset = this.archive.position();
      ((Buffer)this.wordBbuf).rewind();
      com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.IOUtils.readFully(this.archive, this.wordBbuf);
      long sig = ZipLong.getValue(this.wordBuf);
      if (sig != CFH_SIG && this.startsWithLocalFileHeader()) {
         throw new IOException("Central directory is empty, can't expand corrupt archive.");
      }

      while (sig == CFH_SIG) {
         this.readCentralDirectoryEntry(noUTF8Flag);
         ((Buffer)this.wordBbuf).rewind();
         com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.IOUtils.readFully(this.archive, this.wordBbuf);
         sig = ZipLong.getValue(this.wordBuf);
      }

      return noUTF8Flag;
   }

   private void positionAtCentralDirectory() throws IOException {
      boolean is64 = positionAtEndOfCentralDirectoryRecord(this.archive);
      if (!is64) {
         this.positionAtCentralDirectory32();
      } else {
         this.positionAtCentralDirectory64();
      }
   }

   private void positionAtCentralDirectory32() throws IOException {
      long endOfCentralDirectoryRecordOffset = this.archive.position();
      if (this.isSplitZipArchive) {
         this.skipBytes(6);
         ((Buffer)this.shortBbuf).rewind();
         com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.IOUtils.readFully(this.archive, this.shortBbuf);
         this.centralDirectoryStartDiskNumber = ZipShort.getValue(this.shortBuf);
         this.skipBytes(8);
         ((Buffer)this.wordBbuf).rewind();
         com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.IOUtils.readFully(this.archive, this.wordBbuf);
         this.centralDirectoryStartRelativeOffset = ZipLong.getValue(this.wordBuf);
         ((ZipSplitReadOnlySeekableByteChannel)this.archive).position(this.centralDirectoryStartDiskNumber, this.centralDirectoryStartRelativeOffset);
      } else {
         this.skipBytes(12);
         ((Buffer)this.wordBbuf).rewind();
         com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.IOUtils.readFully(this.archive, this.wordBbuf);
         long centralDirectoryLength = ZipLong.getValue(this.wordBuf);
         ((Buffer)this.wordBbuf).rewind();
         com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.IOUtils.readFully(this.archive, this.wordBbuf);
         this.centralDirectoryStartDiskNumber = 0L;
         this.centralDirectoryStartRelativeOffset = ZipLong.getValue(this.wordBuf);
         this.firstLocalFileHeaderOffset = Long.max(endOfCentralDirectoryRecordOffset - centralDirectoryLength - this.centralDirectoryStartRelativeOffset, 0L);
         this.archive.position(this.centralDirectoryStartRelativeOffset + this.firstLocalFileHeaderOffset);
      }
   }

   private void positionAtCentralDirectory64() throws IOException {
      this.skipBytes(4);
      if (this.isSplitZipArchive) {
         ((Buffer)this.wordBbuf).rewind();
         com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.IOUtils.readFully(this.archive, this.wordBbuf);
         long diskNumberOfEOCD = ZipLong.getValue(this.wordBuf);
         ((Buffer)this.dwordBbuf).rewind();
         com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.IOUtils.readFully(this.archive, this.dwordBbuf);
         long relativeOffsetOfEOCD = ZipEightByteInteger.getLongValue(this.dwordBuf);
         ((ZipSplitReadOnlySeekableByteChannel)this.archive).position(diskNumberOfEOCD, relativeOffsetOfEOCD);
      } else {
         this.skipBytes(4);
         ((Buffer)this.dwordBbuf).rewind();
         com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.IOUtils.readFully(this.archive, this.dwordBbuf);
         this.archive.position(ZipEightByteInteger.getLongValue(this.dwordBuf));
      }

      ((Buffer)this.wordBbuf).rewind();
      com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.IOUtils.readFully(this.archive, this.wordBbuf);
      if (!Arrays.equals(this.wordBuf, ZipArchiveOutputStream.ZIP64_EOCD_SIG)) {
         throw new ZipException("Archive's ZIP64 end of central directory locator is corrupt.");
      }

      if (this.isSplitZipArchive) {
         this.skipBytes(16);
         ((Buffer)this.wordBbuf).rewind();
         com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.IOUtils.readFully(this.archive, this.wordBbuf);
         this.centralDirectoryStartDiskNumber = ZipLong.getValue(this.wordBuf);
         this.skipBytes(24);
         ((Buffer)this.dwordBbuf).rewind();
         com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.IOUtils.readFully(this.archive, this.dwordBbuf);
         this.centralDirectoryStartRelativeOffset = ZipEightByteInteger.getLongValue(this.dwordBuf);
         ((ZipSplitReadOnlySeekableByteChannel)this.archive).position(this.centralDirectoryStartDiskNumber, this.centralDirectoryStartRelativeOffset);
      } else {
         this.skipBytes(44);
         ((Buffer)this.dwordBbuf).rewind();
         com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.IOUtils.readFully(this.archive, this.dwordBbuf);
         this.centralDirectoryStartDiskNumber = 0L;
         this.centralDirectoryStartRelativeOffset = ZipEightByteInteger.getLongValue(this.dwordBuf);
         this.archive.position(this.centralDirectoryStartRelativeOffset);
      }
   }

   private void readCentralDirectoryEntry(Map<ZipArchiveEntry, ZipFile.NameAndComment> noUTF8Flag) throws IOException {
      ((Buffer)this.cfhBbuf).rewind();
      com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.IOUtils.readFully(this.archive, this.cfhBbuf);
      int off = 0;
      ZipFile.Entry ze = new ZipFile.Entry();
      int versionMadeBy = ZipShort.getValue(this.cfhBuf, off);
      off += 2;
      ze.setVersionMadeBy(versionMadeBy);
      ze.setPlatform(toPlatform(versionMadeBy));
      ze.setVersionRequired(ZipShort.getValue(this.cfhBuf, off));
      off += 2;
      GeneralPurposeBit gpFlag = GeneralPurposeBit.parse(this.cfhBuf, off);
      boolean hasUTF8Flag = gpFlag.usesUTF8ForNames();
      ZipEncoding entryEncoding = hasUTF8Flag ? ZipEncodingHelper.ZIP_ENCODING_UTF_8 : this.zipEncoding;
      if (hasUTF8Flag) {
         ze.setNameSource(ZipArchiveEntry.NameSource.NAME_WITH_EFS_FLAG);
      }

      ze.setGeneralPurposeBit(gpFlag);
      ze.setRawFlag(ZipShort.getValue(this.cfhBuf, off));
      off += 2;
      ze.setMethod(ZipShort.getValue(this.cfhBuf, off));
      off += 2;
      long time = ZipUtil.dosToJavaTime(ZipLong.getValue(this.cfhBuf, off));
      ze.setTime(time);
      off += 4;
      ze.setCrc(ZipLong.getValue(this.cfhBuf, off));
      off += 4;
      long size = ZipLong.getValue(this.cfhBuf, off);
      if (size < 0L) {
         throw new IOException("broken archive, entry with negative compressed size");
      }

      ze.setCompressedSize(size);
      off += 4;
      size = ZipLong.getValue(this.cfhBuf, off);
      if (size < 0L) {
         throw new IOException("broken archive, entry with negative size");
      }

      ze.setSize(size);
      off += 4;
      int fileNameLen = ZipShort.getValue(this.cfhBuf, off);
      off += 2;
      if (fileNameLen < 0) {
         throw new IOException("broken archive, entry with negative fileNameLen");
      }

      int extraLen = ZipShort.getValue(this.cfhBuf, off);
      off += 2;
      if (extraLen < 0) {
         throw new IOException("broken archive, entry with negative extraLen");
      }

      int commentLen = ZipShort.getValue(this.cfhBuf, off);
      off += 2;
      if (commentLen < 0) {
         throw new IOException("broken archive, entry with negative commentLen");
      }

      ze.setDiskNumberStart(ZipShort.getValue(this.cfhBuf, off));
      off += 2;
      ze.setInternalAttributes(ZipShort.getValue(this.cfhBuf, off));
      off += 2;
      ze.setExternalAttributes(ZipLong.getValue(this.cfhBuf, off));
      off += 4;
      byte[] fileName = com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.IOUtils.readRange(
         this.archive, fileNameLen
      );
      if (fileName.length < fileNameLen) {
         throw new EOFException();
      }

      ze.setName(entryEncoding.decode(fileName), fileName);
      ze.setLocalHeaderOffset(ZipLong.getValue(this.cfhBuf, off) + this.firstLocalFileHeaderOffset);
      this.entries.add(ze);
      byte[] cdExtraData = com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.IOUtils.readRange(
         this.archive, extraLen
      );
      if (cdExtraData.length < extraLen) {
         throw new EOFException();
      }

      try {
         ze.setCentralDirectoryExtra(cdExtraData);
      } catch (RuntimeException e) {
         throw ZipUtil.newZipException("Invalid extra data in entry " + ze.getName(), e);
      }

      this.setSizesAndOffsetFromZip64Extra(ze);
      this.sanityCheckLFHOffset(ze);
      byte[] comment = com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.IOUtils.readRange(
         this.archive, commentLen
      );
      if (comment.length < commentLen) {
         throw new EOFException();
      }

      ze.setComment(entryEncoding.decode(comment));
      if (!hasUTF8Flag && this.useUnicodeExtraFields) {
         noUTF8Flag.put(ze, new ZipFile.NameAndComment(fileName, comment));
      }

      ze.setStreamContiguous(true);
   }

   private void resolveLocalFileHeaderData(Map<ZipArchiveEntry, ZipFile.NameAndComment> entriesWithoutUTF8Flag) throws IOException {
      for (ZipArchiveEntry zipArchiveEntry : this.entries) {
         ZipFile.Entry ze = (ZipFile.Entry)zipArchiveEntry;
         int[] lens = this.setDataOffset(ze);
         int fileNameLen = lens[0];
         int extraFieldLen = lens[1];
         this.skipBytes(fileNameLen);
         byte[] localExtraData = com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.IOUtils.readRange(
            this.archive, extraFieldLen
         );
         if (localExtraData.length < extraFieldLen) {
            throw new EOFException();
         }

         try {
            ze.setExtra(localExtraData);
         } catch (RuntimeException e) {
            throw ZipUtil.newZipException("Invalid extra data in entry " + ze.getName(), e);
         }

         if (entriesWithoutUTF8Flag.containsKey(ze)) {
            ZipFile.NameAndComment nc = entriesWithoutUTF8Flag.get(ze);
            ZipUtil.setNameAndCommentFromExtraFields(ze, nc.name, nc.comment);
         }
      }
   }

   private void sanityCheckLFHOffset(ZipArchiveEntry entry) throws IOException {
      if (entry.getDiskNumberStart() < 0L) {
         throw new IOException("broken archive, entry with negative disk number");
      }

      if (entry.getLocalHeaderOffset() < 0L) {
         throw new IOException("broken archive, entry with negative local file header offset");
      }

      if (this.isSplitZipArchive) {
         if (entry.getDiskNumberStart() > this.centralDirectoryStartDiskNumber) {
            throw new IOException("local file header for " + entry.getName() + " starts on a later disk than central directory");
         }

         if (entry.getDiskNumberStart() == this.centralDirectoryStartDiskNumber && entry.getLocalHeaderOffset() > this.centralDirectoryStartRelativeOffset) {
            throw new IOException("local file header for " + entry.getName() + " starts after central directory");
         }
      } else if (entry.getLocalHeaderOffset() > this.centralDirectoryStartOffset) {
         throw new IOException("local file header for " + entry.getName() + " starts after central directory");
      }
   }

   private int[] setDataOffset(ZipArchiveEntry entry) throws IOException {
      long offset = entry.getLocalHeaderOffset();
      if (this.isSplitZipArchive) {
         ((ZipSplitReadOnlySeekableByteChannel)this.archive).position(entry.getDiskNumberStart(), offset + 26L);
         offset = this.archive.position() - 26L;
      } else {
         this.archive.position(offset + 26L);
      }

      ((Buffer)this.wordBbuf).rewind();
      com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.IOUtils.readFully(this.archive, this.wordBbuf);
      ((Buffer)this.wordBbuf).flip();
      this.wordBbuf.get(this.shortBuf);
      int fileNameLen = ZipShort.getValue(this.shortBuf);
      this.wordBbuf.get(this.shortBuf);
      int extraFieldLen = ZipShort.getValue(this.shortBuf);
      entry.setDataOffset(offset + 26L + 2L + 2L + fileNameLen + extraFieldLen);
      if (entry.getDataOffset() + entry.getCompressedSize() > this.centralDirectoryStartOffset) {
         throw new IOException("data for " + entry.getName() + " overlaps with central directory.");
      } else {
         return new int[]{fileNameLen, extraFieldLen};
      }
   }

   private void setSizesAndOffsetFromZip64Extra(ZipArchiveEntry entry) throws IOException {
      ZipExtraField extra = entry.getExtraField(Zip64ExtendedInformationExtraField.HEADER_ID);
      if (extra != null && !(extra instanceof Zip64ExtendedInformationExtraField)) {
         throw new ZipException("archive contains unparseable zip64 extra field");
      }

      Zip64ExtendedInformationExtraField z64 = (Zip64ExtendedInformationExtraField)extra;
      if (z64 != null) {
         boolean hasUncompressedSize = entry.getSize() == 4294967295L;
         boolean hasCompressedSize = entry.getCompressedSize() == 4294967295L;
         boolean hasRelativeHeaderOffset = entry.getLocalHeaderOffset() == 4294967295L;
         boolean hasDiskStart = entry.getDiskNumberStart() == 65535L;
         z64.reparseCentralDirectoryData(hasUncompressedSize, hasCompressedSize, hasRelativeHeaderOffset, hasDiskStart);
         if (hasUncompressedSize) {
            long size = z64.getSize().getLongValue();
            if (size < 0L) {
               throw new IOException("broken archive, entry with negative size");
            }

            entry.setSize(size);
         } else if (hasCompressedSize) {
            z64.setSize(new ZipEightByteInteger(entry.getSize()));
         }

         if (hasCompressedSize) {
            long size = z64.getCompressedSize().getLongValue();
            if (size < 0L) {
               throw new IOException("broken archive, entry with negative compressed size");
            }

            entry.setCompressedSize(size);
         } else if (hasUncompressedSize) {
            z64.setCompressedSize(new ZipEightByteInteger(entry.getCompressedSize()));
         }

         if (hasRelativeHeaderOffset) {
            entry.setLocalHeaderOffset(z64.getRelativeHeaderOffset().getLongValue());
         }

         if (hasDiskStart) {
            entry.setDiskNumberStart(z64.getDiskStartNumber().getValue());
         }
      }
   }

   private void skipBytes(int count) throws IOException {
      long currentPosition = this.archive.position();
      long newPosition = currentPosition + count;
      if (newPosition > this.archive.size()) {
         throw new EOFException();
      }

      this.archive.position(newPosition);
   }

   private ZipArchiveEntry[] sortByOffset(ZipArchiveEntry[] allEntries) {
      Arrays.sort(allEntries, offsetComparator);
      return allEntries;
   }

   private boolean startsWithLocalFileHeader() throws IOException {
      this.archive.position(this.firstLocalFileHeaderOffset);
      ((Buffer)this.wordBbuf).rewind();
      com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress.utils.IOUtils.readFully(this.archive, this.wordBbuf);
      return Arrays.equals(this.wordBuf, ZipArchiveOutputStream.LFH_SIG);
   }

   public IOStream<? extends ZipArchiveEntry> stream() {
      return IOStream.adapt(this.entries.stream());
   }

   private static final class BoundedFileChannelInputStream extends BoundedArchiveInputStream {
      private final FileChannel archive;

      BoundedFileChannelInputStream(long start, long remaining, FileChannel archive) {
         super(start, remaining);
         this.archive = archive;
      }

      @Override
      protected int read(long pos, ByteBuffer buf) throws IOException {
         int read = this.archive.read(buf, pos);
         ((Buffer)buf).flip();
         return read;
      }
   }

   public static class Builder extends AbstractStreamBuilder<ZipFile, ZipFile.Builder> {
      static final Charset DEFAULT_CHARSET = StandardCharsets.UTF_8;
      private SeekableByteChannel seekableByteChannel;
      private boolean useUnicodeExtraFields = true;
      private boolean ignoreLocalFileHeader;
      private long maxNumberOfDisks = 1L;
      private IOFunction<InputStream, InputStream> zstdInputStreamFactory;

      public Builder() {
         this.setCharset(DEFAULT_CHARSET);
         this.setCharsetDefault(DEFAULT_CHARSET);
      }

      public ZipFile get() throws IOException {
         SeekableByteChannel actualChannel;
         String actualDescription;
         if (this.seekableByteChannel != null) {
            actualChannel = this.seekableByteChannel;
            actualDescription = actualChannel.getClass().getSimpleName();
         } else if (this.checkOrigin() instanceof AbstractOrigin.ByteArrayOrigin) {
            actualChannel = new SeekableInMemoryByteChannel(this.checkOrigin().getByteArray());
            actualDescription = actualChannel.getClass().getSimpleName();
         } else {
            OpenOption[] openOptions = this.getOpenOptions();
            if (openOptions.length == 0) {
               openOptions = new OpenOption[]{StandardOpenOption.READ};
            }

            Path path = this.getPath();
            actualChannel = ZipFile.openZipChannel(path, this.maxNumberOfDisks, openOptions);
            actualDescription = path.toString();
         }

         boolean closeOnError = this.seekableByteChannel != null;
         return new ZipFile(
            actualChannel,
            actualDescription,
            this.getCharset(),
            this.useUnicodeExtraFields,
            closeOnError,
            this.ignoreLocalFileHeader,
            this.zstdInputStreamFactory
         );
      }

      public ZipFile.Builder setIgnoreLocalFileHeader(boolean ignoreLocalFileHeader) {
         this.ignoreLocalFileHeader = ignoreLocalFileHeader;
         return this;
      }

      public ZipFile.Builder setMaxNumberOfDisks(long maxNumberOfDisks) {
         this.maxNumberOfDisks = maxNumberOfDisks;
         return this;
      }

      public ZipFile.Builder setSeekableByteChannel(SeekableByteChannel seekableByteChannel) {
         this.seekableByteChannel = seekableByteChannel;
         return this;
      }

      public ZipFile.Builder setUseUnicodeExtraFields(boolean useUnicodeExtraFields) {
         this.useUnicodeExtraFields = useUnicodeExtraFields;
         return this;
      }

      public ZipFile.Builder setZstdInputStreamFactory(IOFunction<InputStream, InputStream> zstdInpStreamFactory) {
         this.zstdInputStreamFactory = zstdInpStreamFactory;
         return this;
      }
   }

   private static final class Entry extends ZipArchiveEntry {
      private Entry() {
      }

      @Override
      public boolean equals(Object other) {
         if (!super.equals(other)) {
            return false;
         }

         ZipFile.Entry otherEntry = (ZipFile.Entry)other;
         return this.getLocalHeaderOffset() == otherEntry.getLocalHeaderOffset()
            && super.getDataOffset() == otherEntry.getDataOffset()
            && super.getDiskNumberStart() == otherEntry.getDiskNumberStart();
      }

      @Override
      public int hashCode() {
         return 3 * super.hashCode() + (int)this.getLocalHeaderOffset() + (int)(this.getLocalHeaderOffset() >> 32);
      }
   }

   private static final class NameAndComment {
      private final byte[] name;
      private final byte[] comment;

      private NameAndComment(byte[] name, byte[] comment) {
         this.name = name;
         this.comment = comment;
      }
   }

   private static final class StoredStatisticsStream extends BoundedInputStream implements InputStreamStatistics {
      StoredStatisticsStream(InputStream in) {
         super(in);
      }

      @Override
      public long getCompressedCount() {
         return super.getCount();
      }

      @Override
      public long getUncompressedCount() {
         return this.getCompressedCount();
      }
   }
}
