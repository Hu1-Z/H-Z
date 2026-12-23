package fi.dy.masa.malilib.data;

import fi.dy.masa.malilib.MaLiLib;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class DataDump {
   public static final String EMPTY_STRING = "";
   protected final int columns;
   protected DataDump.Alignment[] alignment;
   protected boolean[] columnIsNumeric;
   protected DataDump.Row title;
   protected List<DataDump.Row> headers = new ArrayList<>();
   protected List<DataDump.Row> footers = new ArrayList<>();
   protected List<DataDump.Row> lines = new ArrayList<>();
   protected int[] widths;
   protected int totalWidth;
   protected String formatStringColumns;
   protected String formatStringSingleCenter;
   protected String formatStringSingleLeft;
   protected String formatStringTitleCSV;
   protected String formatStringSingleLeftCSV;
   protected String lineSeparator;
   protected boolean useColumnSeparator = false;
   protected boolean centerTitle = false;
   protected boolean repeatTitleAtBottom = true;
   private boolean sort = true;
   private DataDump.Format format;

   public DataDump(int columns) {
      this(columns, DataDump.Format.ASCII);
   }

   public DataDump(int columns, DataDump.Format format) {
      this.columns = columns;
      this.format = format;
      this.alignment = new DataDump.Alignment[this.columns];
      this.columnIsNumeric = new boolean[this.columns];
      this.widths = new int[this.columns];
      Arrays.fill(this.alignment, DataDump.Alignment.LEFT);
      Arrays.fill(this.columnIsNumeric, false);
   }

   public DataDump setColumnProperties(int columnId, DataDump.Alignment align, boolean isNumeric) {
      this.setColumnAlignment(columnId, align);
      this.columnIsNumeric[columnId] = isNumeric;
      return this;
   }

   public DataDump setColumnAlignment(int columnId, DataDump.Alignment align) {
      if (columnId >= this.columns) {
         throw new IllegalArgumentException("setColumnAlignment(): Invalid column id '" + columnId + "', max is " + (this.columns - 1));
      }

      this.alignment[columnId] = align;
      return this;
   }

   public DataDump setColumnIsNumeric(int columnId, boolean isNumeric) {
      if (columnId >= this.columns) {
         throw new IllegalArgumentException("setColumnIsNumeric(): Invalid column id '" + columnId + "', max is " + (this.columns - 1));
      }

      this.columnIsNumeric[columnId] = isNumeric;
      return this;
   }

   public DataDump.Format getFormat() {
      return this.format;
   }

   public void setFormat(DataDump.Format format) {
      this.format = format;
   }

   public void setSort(boolean sort) {
      this.sort = sort;
   }

   public void setCenterTitle(boolean center) {
      this.centerTitle = center;
   }

   public void setRepeatTitleAtBottom(boolean repeat) {
      this.repeatTitleAtBottom = repeat;
   }

   public void setUseColumnSeparator(boolean value) {
      this.useColumnSeparator = value;
   }

   public void addTitle(String... data) {
      if (this.checkHeaderData(data)) {
         this.title = new DataDump.Row(data);
      }
   }

   public void addHeader(String... data) {
      this.headers.add(new DataDump.Row(data));
   }

   public void addHeader(int index, String... data) {
      this.headers.add(index, new DataDump.Row(data));
   }

   public void addFooter(String... data) {
      this.footers.add(new DataDump.Row(data));
   }

   public void addData(String... data) {
      if (this.checkData(data)) {
         this.lines.add(new DataDump.Row(data));
      }
   }

   private boolean checkHeaderData(String... data) {
      return data.length == 1 && this.columns != 1 ? false : this.checkData(data);
   }

   private void checkAllHeaders() {
      if (this.format == DataDump.Format.ASCII && this.columns != 1) {
         if (this.title != null) {
            this.checkHeaderLength(this.title);
         }

         int size = this.headers.size();

         for (int i = 0; i < size; i++) {
            this.checkHeaderLength(this.headers.get(i));
         }

         size = this.footers.size();

         for (int i = 0; i < size; i++) {
            this.checkHeaderLength(this.footers.get(i));
         }
      }
   }

   private void checkHeaderLength(DataDump.Row row) {
      String[] values = row.getValues();
      if (values.length == 1) {
         this.checkHeaderLength(values[0]);
      }
   }

   private void checkHeaderLength(String header) {
      int len = header.length();
      int columns = this.widths.length;
      int space = this.totalWidth + Math.max(columns - 1, 0) * 3;
      if (len > space) {
         int diff = len - space;
         this.widths[this.widths.length - 1] = this.widths[this.widths.length - 1] + diff;
         this.totalWidth += diff;
      }
   }

   private boolean checkData(String... data) {
      if (data.length != this.columns && data.length != 1) {
         throw new IllegalArgumentException("Invalid number of columns, you must add exactly " + this.columns + " columns for this type of DataDump");
      }

      int total = 0;
      boolean valid = true;

      for (int i = 0; i < data.length; i++) {
         if (data[i] == null) {
            MaLiLib.LOGGER.warn("null value at column index {} on row '{}'", i, this.rowDataToString(data));
            valid = false;
         } else if (this.format == DataDump.Format.ASCII) {
            int len = data[i].length();
            int width = this.widths[i];
            if (len > width) {
               this.widths[i] = len;
            }

            total += this.widths[i];
         }
      }

      if (this.format == DataDump.Format.ASCII && total > this.totalWidth) {
         this.totalWidth = total;
      }

      return valid;
   }

   private String rowDataToString(String... data) {
      return String.join(", ", data);
   }

   protected void generateFormatStrings() {
      if (this.format == DataDump.Format.ASCII) {
         this.generateFormatStringsASCII();
      } else if (this.format == DataDump.Format.CSV) {
         this.generateFormatStringsCSV();
      }
   }

   private String getFormattedLine(DataDump.Row row) {
      if (this.format == DataDump.Format.ASCII) {
         return this.getFormattedLineASCII(row);
      } else {
         return this.format == DataDump.Format.CSV ? this.getFormattedLineCSV(row, this.formatStringColumns) : "";
      }
   }

   private String getFormattedTitle(DataDump.Row row) {
      if (this.format == DataDump.Format.ASCII) {
         return this.getFormattedLineASCII(row);
      } else {
         return this.format == DataDump.Format.CSV ? this.getFormattedLineCSV(row, this.formatStringTitleCSV) : "";
      }
   }

   protected void generateFormatStringsASCII() {
      this.checkAllHeaders();
      String colSep = this.useColumnSeparator ? "|" : " ";
      String lineColSep = this.useColumnSeparator ? "+" : "-";
      StringBuilder sbFmt = new StringBuilder(128);
      StringBuilder sbSep = new StringBuilder(256);
      sbFmt.append(colSep);
      sbSep.append(lineColSep);

      for (int i = 0; i < this.columns; i++) {
         int width = this.widths[i];
         if (this.alignment[i] == DataDump.Alignment.LEFT) {
            sbFmt.append(String.format(" %%-%ds %s", width, colSep));
         } else {
            sbFmt.append(String.format(" %%%ds %s", width, colSep));
         }

         sbSep.append("-".repeat(Math.max(0, width + 2)));
         sbSep.append(lineColSep);
      }

      this.formatStringColumns = sbFmt.toString();
      this.lineSeparator = sbSep.toString();
      this.formatStringSingleCenter = colSep + " %%%ds%%s%%%ds " + colSep;
      this.formatStringSingleLeft = colSep + " %%-%ds " + colSep;
   }

   private String getFormattedLineASCII(DataDump.Row row) {
      Object[] values = row.getValues();
      if (values.length == 1 && this.columns > 1) {
         int space = this.totalWidth + Math.max(this.columns - 1, 0) * 3;
         boolean isCenter = false;
         String fmt;
         if (this.centerTitle) {
            String str = String.valueOf(values[0]);
            int len = str.length();
            int start = (space - len) / 2;
            if (start > 0) {
               fmt = String.format(this.formatStringSingleCenter, start, space - len - start);
               isCenter = true;
            } else {
               fmt = String.format(this.formatStringSingleLeft, space);
            }
         } else {
            fmt = String.format(this.formatStringSingleLeft, space);
         }

         return isCenter ? String.format(fmt, " ", values[0], " ") : String.format(fmt, values[0]);
      } else {
         return String.format(this.formatStringColumns, values);
      }
   }

   protected void generateFormatStringsCSV() {
      StringBuilder sbFmtTitle = new StringBuilder(128);
      StringBuilder sbFmtColumns = new StringBuilder(128);
      StringBuilder sbFmtSingleLeft = new StringBuilder(128);
      String fmtNumeric = "%s";
      String fmtString = "\"%s\"";
      sbFmtSingleLeft.append(this.columnIsNumeric[0] ? "%s" : "\"%s\"");

      for (int i = 0; i < this.columns; i++) {
         sbFmtTitle.append("\"%s\"");
         sbFmtColumns.append(this.columnIsNumeric[i] ? "%s" : "\"%s\"");
         if (i < this.columns - 1) {
            sbFmtTitle.append(",");
            sbFmtColumns.append(",");
            sbFmtSingleLeft.append(",");
         }
      }

      this.formatStringTitleCSV = sbFmtTitle.toString();
      this.formatStringColumns = sbFmtColumns.toString();
      this.lineSeparator = "";
      this.formatStringSingleCenter = "";
      this.formatStringSingleLeftCSV = sbFmtSingleLeft.toString();
   }

   private String getFormattedLineCSV(DataDump.Row row, String formatStringColumns) {
      String[] valuesStr = row.getValues();
      Object[] valuesObj = new Object[valuesStr.length];

      for (int i = 0; i < valuesObj.length; i++) {
         valuesStr[i] = valuesStr[i].replace("\"", "\"\"");
         if (this.columnIsNumeric[i] && valuesStr[i].contains(",")) {
            valuesStr[i] = "\"" + valuesStr[i] + "\"";
         }

         valuesObj[i] = valuesStr[i].trim();
      }

      return valuesObj.length == 1 && this.columns > 1
         ? String.format(this.formatStringSingleLeftCSV, valuesObj[0])
         : String.format(formatStringColumns, valuesObj);
   }

   protected List<String> getFormattedData(List<String> lines) {
      if (this.sort) {
         Collections.sort(this.lines);
      }

      if (this.format == DataDump.Format.ASCII) {
         lines.add(this.lineSeparator);
         int len = this.headers.size();
         if (len > 0) {
            for (DataDump.Row header : this.headers) {
               lines.add(this.getFormattedLine(header));
            }

            lines.add(this.lineSeparator);
         }
      }

      if (this.title != null) {
         lines.add(this.getFormattedTitle(this.title));
         if (this.format == DataDump.Format.ASCII) {
            lines.add(this.lineSeparator);
         }
      }

      for (DataDump.Row line : this.lines) {
         lines.add(this.getFormattedLine(line));
      }

      if (this.format == DataDump.Format.ASCII) {
         if (this.repeatTitleAtBottom && this.title != null) {
            lines.add(this.lineSeparator);
            lines.add(this.getFormattedLine(this.title));
         }

         lines.add(this.lineSeparator);
         int len = this.footers.size();
         if (len > 0) {
            for (DataDump.Row footer : this.footers) {
               lines.add(this.getFormattedLine(footer));
            }

            lines.add(this.lineSeparator);
         }
      }

      return lines;
   }

   public List<String> getLines() {
      List<String> lines = new ArrayList<>();
      this.generateFormatStrings();
      this.getFormattedData(lines);
      return lines;
   }

   @Deprecated
   @Nullable
   public static File dumpDataToFile(File dir, String fileNameBase, List<String> lines, DataDump.Format format) {
      Path dirPath = Paths.get(dir.toURI());
      Path out;
      if (format == DataDump.Format.CSV) {
         out = dumpDataToFile(dirPath, fileNameBase + "-csv", ".csv", lines);
      } else {
         out = dumpDataToFile(dirPath, fileNameBase, ".txt", lines);
      }

      return out != null ? out.toFile() : null;
   }

   @Deprecated
   @Nullable
   public static File dumpDataToFile(File dir, String fileNameBase, List<String> lines) {
      Path dirPath = Paths.get(dir.toURI());
      Path out = dumpDataToFile(dirPath, fileNameBase, ".txt", lines);
      return out != null ? out.toFile() : null;
   }

   @Deprecated
   @Nullable
   public static File dumpDataToFile(File dir, String fileNameBase, String fileNameExtension, List<String> lines) {
      Path dirPath = Paths.get(dir.toURI());
      Path out = dumpDataToFile(dirPath, fileNameBase, fileNameExtension, lines);
      return out != null ? out.toFile() : null;
   }

   @Nullable
   public static Path dumpDataToFile(Path dir, String fileNameBase, List<String> lines, DataDump.Format format) {
      return format == DataDump.Format.CSV ? dumpDataToFile(dir, fileNameBase + "-csv", ".csv", lines) : dumpDataToFile(dir, fileNameBase, ".txt", lines);
   }

   @Nullable
   public static Path dumpDataToFile(Path dir, String fileNameBase, List<String> lines) {
      return dumpDataToFile(dir, fileNameBase, ".txt", lines);
   }

   @Nullable
   public static Path dumpDataToFile(Path dir, String fileNameBase, String fileNameExtension, List<String> lines) {
      Path outFile = null;
      if (!Files.exists(dir)) {
         try {
            Files.createDirectory(dir);
         } catch (Exception e) {
            MaLiLib.LOGGER.error("dumpDataToFile(): Failed to create the configuration directory", e);
            return null;
         }
      }

      String fileNameBaseWithDate = fileNameBase + "_" + new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(new Date(System.currentTimeMillis()));
      String fileName = fileNameBaseWithDate + fileNameExtension;
      outFile = dir.resolve(fileName);

      for (int postFix = 1; Files.exists(outFile) && postFix < 100; postFix++) {
         fileName = fileNameBaseWithDate + "_" + postFix + fileNameExtension;
         outFile = dir.resolve(fileName);
      }

      if (Files.exists(outFile)) {
         MaLiLib.LOGGER.error("dumpDataToFile(): Failed to create data dump file '{}', one already exists", fileName);
         return null;
      }

      try {
         Files.createFile(outFile);
      } catch (IOException e) {
         MaLiLib.LOGGER.error("dumpDataToFile(): Failed to create data dump file '{}'", fileName, e);
         return null;
      }

      try {
         for (String line : lines) {
            Files.writeString(outFile, line + System.lineSeparator(), StandardOpenOption.APPEND);
         }
      } catch (Exception e) {
         MaLiLib.LOGGER.error("dumpDataToFile(): Exception while writing data dump to file '{}'", fileName, e);
      }

      return outFile;
   }

   public static void printDataToLogger(List<String> lines) {
      for (String line : lines) {
         MaLiLib.LOGGER.info(line);
      }
   }

   public enum Alignment {
      LEFT,
      RIGHT;
   }

   public enum Format {
      ASCII,
      CSV;
   }

   public static class Row implements Comparable<DataDump.Row> {
      private final String[] strings;
      private final Double[] numbers;

      public Row(String[] strings) {
         this.strings = strings;
         this.numbers = new Double[strings.length];

         for (int i = 0; i < strings.length; i++) {
            try {
               this.numbers[i] = Double.parseDouble(strings[i]);
            } catch (NumberFormatException var4) {
            }
         }
      }

      public String[] getValues() {
         return this.strings;
      }

      public int compareTo(@Nonnull DataDump.Row other) {
         for (int i = 0; i < this.strings.length; i++) {
            if (this.numbers[i] != null && other.numbers[i] != null) {
               double d1 = this.numbers[i];
               double d2 = other.numbers[i];
               if (d1 < d2) {
                  return -1;
               }

               if (d1 > d2) {
                  return 1;
               }
            } else {
               int res = this.strings[i].compareTo(other.strings[i]);
               if (res != 0) {
                  return res;
               }
            }
         }

         return 0;
      }
   }
}
