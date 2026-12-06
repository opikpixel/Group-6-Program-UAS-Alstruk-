import java.awt.GraphicsEnvironment;
import java.awt.HeadlessException;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.Inflater;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.UIManager;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

// ============================================================================
// MENU 1 - INPUT & TOKENISASI TEKS (MESIN KATA + HASH TABLE)
// ============================================================================
// Sesuai README       : MesinKata.start(), ekstrakSemuaKata(), menuInputDokumen()
// Sesuai Alg. Deskr.  : Nomor 1 - Algoritma Mesin Kata (Ekstraksi Token Teks)
// Struktur Data       : Mesin Abstrak & HashTable (pengganti HashMap<String, String>)
//
// Dipanggil dari parent (PlagiScanLite.java):
//   case 1 -> MesinKata.menuInputDokumen(databaseDokumen, input);
// ============================================================================
public class MesinKata {

    private static String pita;
    private static int indeks;
    private static char cc;

    // ========================================================================
    // ALGORITMA MESIN KATA (Sesuai Algoritma Deskriptif Nomor 1)
    // ========================================================================

    // Langkah 1-3: Siapkan pita huruf kecil + marka akhir '.', baca karakter pertama,
    // lalu lewati karakter pemisah di awal pita
    public static void start(String teks) {
        pita = teks.toLowerCase().replace('.', ' ') + ".";
        indeks = 0;
        cc = pita.charAt(indeks);

        while (cc != '.' && isPemisah(cc)) {
            adv();
        }
    }

    // Menggeser indeks maju satu karakter pada pita
    public static void adv() {
        indeks++;
        cc = pita.charAt(indeks);
    }

    // Mengecek karakter pemisah kata sesuai Algoritma Deskriptif Nomor 1
    public static boolean isPemisah(char c) {
        return c == ' ' || c == ',' || c == '\n' || c == '\t' || c == '!' || c == '?'
                || c == ';' || c == ':' || c == '"' || c == '(' || c == ')' || c == '\r';
    }

    // Langkah 1-5: Mengekstrak seluruh token kata hingga bertemu marka akhir '.'
    public static List<String> ekstrakSemuaKata(String teks) {
        List<String> hasil = new ArrayList<>();
        if (teks == null || teks.trim().isEmpty()) {
            return hasil;
        }

        // Langkah 1-3: Inisialisasi pita & lewati pemisah di awal
        start(teks);

        // Langkah 4: Ambil kata satu per satu sampai marka akhir '.'
        while (cc != '.') {
            StringBuilder kata = new StringBuilder();
            while (cc != '.' && !isPemisah(cc)) {
                kata.append(cc);
                adv();
            }
            if (kata.length() > 0) {
                hasil.add(kata.toString());
            }
            while (cc != '.' && isPemisah(cc)) {
                adv();
            }
        }

        // Langkah 5: Kembalikan daftar token
        return hasil;
    }

    // ========================================================================
    // PROSEDUR UTAMA MENU 1 (Sesuai README: menuInputDokumen)
    // ========================================================================
    public static void menuInputDokumen(HashTable databaseDokumen, Scanner input) {
        System.out.println();
        System.out.println("====== [1] INPUT & TOKENISASI TEKS DOKUMEN ======");
        System.out.println("1. Input Teks Langsung");
        System.out.println("2. Pilih File (.pdf, .docx, .pptx, .txt, dll.) lewat File Explorer");
        System.out.print("Pilih metode input (1/2): ");

        String pilihan = input.nextLine().trim();

        if (pilihan.equals("1")) {
            System.out.print("Masukkan nama dokumen (contoh: laporan_marcell.pdf): ");
            String namaDokumen = input.nextLine().trim();
            if (namaDokumen.isEmpty()) {
                System.out.println("Nama dokumen tidak boleh kosong.");
                return;
            }

            System.out.print("Masukkan isi teks dokumen: ");
            String teks = input.nextLine();
            if (teks.trim().isEmpty()) {
                System.out.println("Isi teks dokumen tidak boleh kosong.");
                return;
            }

            prosesSimpanDanTokenisasi(databaseDokumen, namaDokumen, teks);

        } else if (pilihan.equals("2")) {
            pilihFileExplorer(databaseDokumen, input);
        } else {
            System.out.println("Pilihan tidak valid.");
        }
    }

    private static void pilihFileExplorer(HashTable databaseDokumen, Scanner input) {
        if (GraphicsEnvironment.isHeadless()) {
            inputPathManual(databaseDokumen, input);
            return;
        }

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        JFrame parentFrame = new JFrame();
        parentFrame.setAlwaysOnTop(true);
        parentFrame.setUndecorated(true);
        parentFrame.setLocationRelativeTo(null);

        try {
            JFileChooser chooser = new JFileChooser(new File("."));
            chooser.setDialogTitle("Pilih Dokumen (.pdf, .docx, .pptx, .txt, dll.)");
            chooser.setMultiSelectionEnabled(true);
            chooser.setAcceptAllFileFilterUsed(true);

            FileNameExtensionFilter filterUtama = new FileNameExtensionFilter(
                    "Semua Dokumen (*.pdf, *.docx, *.doc, *.pptx, *.ppt, *.txt, *.odt, *.odp, *.rtf)",
                    "pdf", "docx", "doc", "pptx", "ppt", "txt", "md", "csv", "odt", "odp", "rtf");
            chooser.addChoosableFileFilter(filterUtama);
            chooser.setFileFilter(filterUtama);

            System.out.println("Membuka jendela File Explorer...");
            int hasil = chooser.showOpenDialog(parentFrame);
            if (hasil != JFileChooser.APPROVE_OPTION) {
                System.out.println("Pemilihan file dibatalkan.");
                return;
            }

            for (File file : chooser.getSelectedFiles()) {
                try {
                    String teks = bacaIsiFile(file);
                    if (teks.trim().isEmpty()) {
                        System.out.println("File kosong atau tidak berisi teks yang dapat diekstrak: " + file.getName());
                        continue;
                    }
                    prosesSimpanDanTokenisasi(databaseDokumen, file.getName(), teks);
                } catch (IOException e) {
                    System.out.println("Gagal membaca file " + file.getName() + ": " + e.getMessage());
                }
            }
        } catch (HeadlessException e) {
            inputPathManual(databaseDokumen, input);
        } finally {
            parentFrame.dispose();
        }
    }

    private static void inputPathManual(HashTable databaseDokumen, Scanner input) {
        System.out.print("Masukkan path file (.pdf / .docx / .pptx / .txt): ");
        String pathStr = input.nextLine().trim().replace("\"", "");
        File file = new File(pathStr);

        if (!file.exists() || !file.isFile()) {
            System.out.println("File tidak ditemukan: " + pathStr);
            return;
        }

        try {
            String teks = bacaIsiFile(file);
            if (teks.trim().isEmpty()) {
                System.out.println("File kosong atau tidak berisi teks yang dapat diekstrak.");
                return;
            }
            prosesSimpanDanTokenisasi(databaseDokumen, file.getName(), teks);
        } catch (IOException e) {
            System.out.println("Gagal membaca file: " + e.getMessage());
        }
    }

    // ========================================================================
    // PEMBACA MULTI-FORMAT DOKUMEN (PDF, DOCX, PPTX, DOC, PPT, ODT, ODP, RTF, TXT)
    // ========================================================================
    public static String bacaIsiFile(File file) throws IOException {
        String nama = file.getName().toLowerCase();

        if (nama.endsWith(".pdf")) {
            return bacaPdf(file);
        } else if (nama.endsWith(".docx")) {
            return bacaDocx(file);
        } else if (nama.endsWith(".pptx")) {
            return bacaPptx(file);
        } else if (nama.endsWith(".xlsx")) {
            return bacaXlsx(file);
        } else if (nama.endsWith(".odt") || nama.endsWith(".odp") || nama.endsWith(".ods")) {
            return bacaOpenDocument(file);
        } else if (nama.endsWith(".rtf")) {
            return bacaRtf(file);
        } else if (nama.endsWith(".doc") || nama.endsWith(".ppt")) {
            return bacaLegacyOfficeBinary(file);
        } else {
            return bacaTeksBiasa(file);
        }
    }

    // 1. Pembaca .txt, .md, .csv, kode sumber, dan semua file berbasis teks
    private static String bacaTeksBiasa(File file) throws IOException {
        try {
            return Files.readString(file.toPath(), StandardCharsets.UTF_8);
        } catch (MalformedInputException e) {
            return Files.readString(file.toPath(), StandardCharsets.ISO_8859_1);
        }
    }

    // 2. Pembaca .docx (Microsoft Word OpenXML)
    private static String bacaDocx(File file) throws IOException {
        try (ZipFile zipFile = new ZipFile(file)) {
            ZipEntry entry = zipFile.getEntry("word/document.xml");
            if (entry == null) {
                throw new IOException("Struktur file .docx tidak valid.");
            }
            return ekstrakTeksXml(zipFile, entry, "p", "t");
        }
    }

    // 3. Pembaca .pptx (Microsoft PowerPoint OpenXML - membaca semua slide berurutan)
    private static String bacaPptx(File file) throws IOException {
        StringBuilder hasil = new StringBuilder();
        try (ZipFile zipFile = new ZipFile(file)) {
            List<ZipEntry> slideEntries = new ArrayList<>();
            Enumeration<? extends ZipEntry> entries = zipFile.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                String entryName = entry.getName();
                if (entryName.startsWith("ppt/slides/slide") && entryName.endsWith(".xml")) {
                    slideEntries.add(entry);
                }
            }

            if (slideEntries.isEmpty()) {
                throw new IOException("Slide tidak ditemukan di dalam file .pptx.");
            }

            slideEntries.sort(Comparator.comparingInt(e -> ekstrakNomorUrut(e.getName())));

            for (ZipEntry slide : slideEntries) {
                String teksSlide = ekstrakTeksXml(zipFile, slide, "p", "t");
                if (!teksSlide.trim().isEmpty()) {
                    hasil.append(teksSlide).append(" ");
                }
            }
        }
        return hasil.toString();
    }

    // 4. Pembaca .xlsx (Microsoft Excel OpenXML)
    private static String bacaXlsx(File file) throws IOException {
        StringBuilder hasil = new StringBuilder();
        try (ZipFile zipFile = new ZipFile(file)) {
            ZipEntry sharedStrings = zipFile.getEntry("xl/sharedStrings.xml");
            if (sharedStrings != null) {
                hasil.append(ekstrakTeksXml(zipFile, sharedStrings, "si", "t")).append(" ");
            }
            Enumeration<? extends ZipEntry> entries = zipFile.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                if (entry.getName().startsWith("xl/worksheets/sheet") && entry.getName().endsWith(".xml")) {
                    hasil.append(ekstrakTeksXml(zipFile, entry, "c", "t")).append(" ");
                }
            }
        }
        return hasil.toString();
    }

    // 5. Pembaca .odt / .odp / .ods (OpenDocument)
    private static String bacaOpenDocument(File file) throws IOException {
        try (ZipFile zipFile = new ZipFile(file)) {
            ZipEntry content = zipFile.getEntry("content.xml");
            if (content == null) {
                throw new IOException("Struktur file OpenDocument tidak valid.");
            }
            return ekstrakTeksXml(zipFile, content, "p", null);
        }
    }

    private static String ekstrakTeksXml(ZipFile zipFile, ZipEntry entry, String tagParagraf, String tagTeks) throws IOException {
        StringBuilder hasil = new StringBuilder();
        try (InputStream is = zipFile.getInputStream(entry)) {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            Document doc = factory.newDocumentBuilder().parse(is);
            NodeList paragraf = doc.getElementsByTagNameNS("*", tagParagraf);

            for (int i = 0; i < paragraf.getLength(); i++) {
                Element p = (Element) paragraf.item(i);
                if (tagTeks != null) {
                    NodeList runTeks = p.getElementsByTagNameNS("*", tagTeks);
                    for (int j = 0; j < runTeks.getLength(); j++) {
                        hasil.append(runTeks.item(j).getTextContent());
                    }
                } else {
                    hasil.append(p.getTextContent());
                }
                hasil.append(" ");
            }
        } catch (Exception e) {
            throw new IOException("Gagal memproses XML dokumen: " + e.getMessage());
        }
        return hasil.toString();
    }

    private static int ekstrakNomorUrut(String namaEntry) {
        Matcher m = Pattern.compile("(\\d+)\\.xml$").matcher(namaEntry);
        return m.find() ? Integer.parseInt(m.group(1)) : 0;
    }

    // 6. Pembaca .rtf (Rich Text Format)
    private static String bacaRtf(File file) throws IOException {
        String raw = bacaTeksBiasa(file);
        String bersih = raw.replaceAll("\\\\par[d]?\\b|\\\\line\\b|\\\\tab\\b", " ");
        bersih = bersih.replaceAll("\\{\\\\\\*\\\\[a-zA-Z]+[^\\}]*\\}", " ");
        bersih = bersih.replaceAll("\\\\[a-zA-Z]+-?\\d*\\s?", "");
        bersih = bersih.replaceAll("[\\{\\}]", " ");
        return bersih;
    }

    // 7. Pembaca .doc / .ppt lama (OLE2 Binary)
    private static String bacaLegacyOfficeBinary(File file) throws IOException {
        byte[] data = Files.readAllBytes(file.toPath());
        StringBuilder hasil = new StringBuilder();
        StringBuilder buffer = new StringBuilder();

        // Ekstrak teks UTF-16LE (format standar penyimpanan teks Word/PowerPoint 97-2003)
        for (int i = 0; i + 1 < data.length; i += 2) {
            int low = data[i] & 0xFF;
            int high = data[i + 1] & 0xFF;
            char ch = (char) ((high << 8) | low);
            if ((ch >= 0x20 && ch <= 0x7E) || (ch >= 0xA0 && ch <= 0x024F) || ch == '\n' || ch == '\r' || ch == '\t') {
                buffer.append(ch);
            } else {
                if (buffer.length() >= 4) {
                    String segmen = buffer.toString().trim();
                    if (!isMetadataOffice(segmen)) {
                        hasil.append(segmen).append(" ");
                    }
                }
                buffer.setLength(0);
            }
        }
        if (buffer.length() >= 4 && !isMetadataOffice(buffer.toString().trim())) {
            hasil.append(buffer.toString().trim()).append(" ");
        }

        // Cadangan ASCII jika teks disimpan 1-byte
        if (hasil.toString().trim().isEmpty()) {
            buffer.setLength(0);
            for (byte b : data) {
                int c = b & 0xFF;
                if ((c >= 0x20 && c <= 0x7E) || c == '\n' || c == '\r' || c == '\t') {
                    buffer.append((char) c);
                } else {
                    if (buffer.length() >= 4 && !isMetadataOffice(buffer.toString().trim())) {
                        hasil.append(buffer.toString().trim()).append(" ");
                    }
                    buffer.setLength(0);
                }
            }
        }
        return hasil.toString();
    }

    private static boolean isMetadataOffice(String s) {
        return s.startsWith("Root Entry") || s.startsWith("WordDocument")
                || s.startsWith("PowerPoint Document") || s.startsWith("SummaryInformation")
                || s.startsWith("DocumentSummaryInformation") || s.startsWith("Microsoft Office");
    }

    // 8. Pembaca .pdf (Pure Java: FlateDecode + ToUnicode CMap + BT/ET Text Operators)
    private static String bacaPdf(File file) throws IOException {
        byte[] pdfBytes = Files.readAllBytes(file.toPath());
        List<String> streams = ekstrakDanDekompresiStreamPdf(pdfBytes);

        // Tahap A: Kumpulkan tabel pemetaan karakter ToUnicode CMap bila ada
        Map<String, String> toUnicodeMap = new HashMap<>();
        for (String s : streams) {
            if (s.contains("beginbfchar") || s.contains("beginbfrange")) {
                parseToUnicodeCMap(s, toUnicodeMap);
            }
        }

        // Tahap B: Ekstrak seluruh teks di dalam blok BT ... ET
        StringBuilder hasil = new StringBuilder();
        for (String s : streams) {
            if (s.contains("BT") && s.contains("ET")) {
                String teksBlok = ekstrakTeksDariContentStream(s, toUnicodeMap);
                if (!teksBlok.trim().isEmpty()) {
                    hasil.append(teksBlok).append(" ");
                }
            }
        }

        String teksAkhir = hasil.toString().trim();
        if (teksAkhir.isEmpty()) {
            throw new IOException("Teks tidak ditemukan di PDF (kemungkinan PDF hasil scan gambar atau terenkripsi).");
        }
        return teksAkhir;
    }

    private static List<String> ekstrakDanDekompresiStreamPdf(byte[] pdfBytes) {
        List<String> hasilStreams = new ArrayList<>();
        String rawLatin1 = new String(pdfBytes, StandardCharsets.ISO_8859_1);
        int pos = 0;

        while (pos < rawLatin1.length()) {
            int streamIdx = rawLatin1.indexOf("stream", pos);
            if (streamIdx == -1) {
                break;
            }

            if (streamIdx > 0 && Character.isLetterOrDigit(rawLatin1.charAt(streamIdx - 1))) {
                pos = streamIdx + 6;
                continue;
            }

            int dataStart = streamIdx + 6;
            if (dataStart < pdfBytes.length && pdfBytes[dataStart] == '\r') {
                dataStart++;
            }
            if (dataStart < pdfBytes.length && pdfBytes[dataStart] == '\n') {
                dataStart++;
            } else {
                pos = streamIdx + 6;
                continue;
            }

            int endStreamIdx = rawLatin1.indexOf("endstream", dataStart);
            if (endStreamIdx == -1) {
                break;
            }

            int dataEnd = endStreamIdx;
            if (dataEnd > dataStart && pdfBytes[dataEnd - 1] == '\n') {
                dataEnd--;
            }
            if (dataEnd > dataStart && pdfBytes[dataEnd - 1] == '\r') {
                dataEnd--;
            }

            if (dataEnd > dataStart) {
                int len = dataEnd - dataStart;
                byte[] chunk = new byte[len];
                System.arraycopy(pdfBytes, dataStart, chunk, 0, len);

                byte[] decompressed = cobaInflate(chunk);
                hasilStreams.add(new String(decompressed, StandardCharsets.ISO_8859_1));
            }

            pos = endStreamIdx + 9;
        }
        return hasilStreams;
    }

    private static byte[] cobaInflate(byte[] compressed) {
        Inflater inflater = new Inflater();
        inflater.setInput(compressed);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        try {
            while (!inflater.finished()) {
                int count = inflater.inflate(buffer);
                if (count == 0) {
                    if (inflater.needsInput() || inflater.needsDictionary()) {
                        break;
                    }
                }
                out.write(buffer, 0, count);
            }
            byte[] res = out.toByteArray();
            return res.length > 0 ? res : compressed;
        } catch (Exception e) {
            return compressed;
        } finally {
            inflater.end();
        }
    }

    private static void parseToUnicodeCMap(String cmap, Map<String, String> map) {
        Matcher bfCharMatcher = Pattern.compile("beginbfchar(.*?)endbfchar", Pattern.DOTALL).matcher(cmap);
        while (bfCharMatcher.find()) {
            String block = bfCharMatcher.group(1);
            Matcher pair = Pattern.compile("<([0-9A-Fa-f]+)>\\s*<([0-9A-Fa-f]+)>").matcher(block);
            while (pair.find()) {
                String src = pair.group(1).toUpperCase();
                String dst = decodeHexUtf16(pair.group(2));
                map.put(src, dst);
            }
        }

        Matcher bfRangeMatcher = Pattern.compile("beginbfrange(.*?)endbfrange", Pattern.DOTALL).matcher(cmap);
        while (bfRangeMatcher.find()) {
            String block = bfRangeMatcher.group(1);
            Matcher range = Pattern.compile("<([0-9A-Fa-f]+)>\\s*<([0-9A-Fa-f]+)>\\s*(?:<([0-9A-Fa-f]+)>|\\[(.*?)\\])", Pattern.DOTALL).matcher(block);
            while (range.find()) {
                String startHex = range.group(1).toUpperCase();
                String endHex = range.group(2).toUpperCase();
                int hexLen = startHex.length();
                int startCode = Integer.parseInt(startHex, 16);
                int endCode = Integer.parseInt(endHex, 16);

                if (range.group(3) != null) {
                    int dstCode = Integer.parseInt(range.group(3).toUpperCase(), 16);
                    for (int code = startCode; code <= endCode && (code - startCode) <= 512; code++) {
                        String srcKey = String.format("%0" + hexLen + "X", code);
                        map.put(srcKey, String.valueOf((char) (dstCode + (code - startCode))));
                    }
                } else if (range.group(4) != null) {
                    Matcher arrItem = Pattern.compile("<([0-9A-Fa-f]+)>").matcher(range.group(4));
                    int code = startCode;
                    while (arrItem.find() && code <= endCode) {
                        String srcKey = String.format("%0" + hexLen + "X", code);
                        map.put(srcKey, decodeHexUtf16(arrItem.group(1)));
                        code++;
                    }
                }
            }
        }
    }

    private static String decodeHexUtf16(String hex) {
        if (hex.length() % 2 != 0) {
            hex = "0" + hex;
        }
        byte[] bytes = new byte[hex.length() / 2];
        for (int i = 0; i < bytes.length; i++) {
            bytes[i] = (byte) Integer.parseInt(hex.substring(i * 2, i * 2 + 2), 16);
        }
        if (bytes.length >= 2) {
            return new String(bytes, StandardCharsets.UTF_16BE);
        }
        return new String(bytes, StandardCharsets.ISO_8859_1);
    }

    private static String ekstrakTeksDariContentStream(String content, Map<String, String> toUnicodeMap) {
        StringBuilder sb = new StringBuilder();
        int i = 0;
        int n = content.length();
        boolean dalamBT = false;

        while (i < n) {
            char c = content.charAt(i);

            if (c == '%') {
                while (i < n && content.charAt(i) != '\n' && content.charAt(i) != '\r') {
                    i++;
                }
                continue;
            }

            if (c == '(' && dalamBT) {
                int[] nextPos = new int[1];
                String str = bacaLiteralStringPdf(content, i, nextPos);
                sb.append(str);
                i = nextPos[0];
                continue;
            }

            if (c == '<' && dalamBT) {
                if (i + 1 < n && content.charAt(i + 1) == '<') {
                    i += 2;
                    continue;
                }
                int close = content.indexOf('>', i + 1);
                if (close != -1) {
                    String hex = content.substring(i + 1, close).replaceAll("\\s+", "");
                    sb.append(decodeHexStringPdf(hex, toUnicodeMap));
                    i = close + 1;
                    continue;
                }
            }

            if (c == '[' && dalamBT) {
                int[] nextPos = new int[1];
                String arrText = bacaArrayTJPdf(content, i, nextPos, toUnicodeMap);
                sb.append(arrText);
                i = nextPos[0];
                continue;
            }

            if (Character.isLetter(c) || c == '\'' || c == '"' || c == '*') {
                int start = i;
                while (i < n && (Character.isLetterOrDigit(content.charAt(i)) || content.charAt(i) == '*' || content.charAt(i) == '\'' || content.charAt(i) == '"')) {
                    i++;
                }
                String op = content.substring(start, i);
                if (op.equals("BT")) {
                    dalamBT = true;
                } else if (op.equals("ET")) {
                    dalamBT = false;
                    sb.append(' ');
                } else if (dalamBT && (op.equals("Td") || op.equals("TD") || op.equals("Tm") || op.equals("T*") || op.equals("'") || op.equals("\""))) {
                    sb.append(' ');
                }
                continue;
            }

            i++;
        }
        return sb.toString();
    }

    private static String bacaLiteralStringPdf(String s, int startParen, int[] nextPos) {
        StringBuilder out = new StringBuilder();
        int i = startParen + 1;
        int depth = 1;
        int n = s.length();

        while (i < n && depth > 0) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < n) {
                char esc = s.charAt(i + 1);
                if (esc == 'n') {
                    out.append('\n');
                    i += 2;
                } else if (esc == 'r') {
                    out.append('\r');
                    i += 2;
                } else if (esc == 't') {
                    out.append('\t');
                    i += 2;
                } else if (esc == 'b') {
                    out.append('\b');
                    i += 2;
                } else if (esc == 'f') {
                    out.append('\f');
                    i += 2;
                } else if (esc == '(' || esc == ')' || esc == '\\') {
                    out.append(esc);
                    i += 2;
                } else if (esc >= '0' && esc <= '7') {
                    int octEnd = i + 2;
                    while (octEnd < n && octEnd < i + 4 && s.charAt(octEnd) >= '0' && s.charAt(octEnd) <= '7') {
                        octEnd++;
                    }
                    int val = Integer.parseInt(s.substring(i + 1, octEnd), 8);
                    out.append((char) val);
                    i = octEnd;
                } else if (esc == '\r' || esc == '\n') {
                    i += 2;
                    if (esc == '\r' && i < n && s.charAt(i) == '\n') {
                        i++;
                    }
                } else {
                    out.append(esc);
                    i += 2;
                }
            } else if (c == '(') {
                depth++;
                out.append('(');
                i++;
            } else if (c == ')') {
                depth--;
                if (depth > 0) {
                    out.append(')');
                }
                i++;
            } else {
                out.append(c);
                i++;
            }
        }
        nextPos[0] = i;
        return out.toString();
    }

    private static String bacaArrayTJPdf(String s, int startBracket, int[] nextPos, Map<String, String> toUnicodeMap) {
        StringBuilder out = new StringBuilder();
        int i = startBracket + 1;
        int n = s.length();

        while (i < n && s.charAt(i) != ']') {
            char c = s.charAt(i);
            if (c == '(') {
                int[] innerNext = new int[1];
                out.append(bacaLiteralStringPdf(s, i, innerNext));
                i = innerNext[0];
            } else if (c == '<') {
                int close = s.indexOf('>', i + 1);
                if (close != -1) {
                    String hex = s.substring(i + 1, close).replaceAll("\\s+", "");
                    out.append(decodeHexStringPdf(hex, toUnicodeMap));
                    i = close + 1;
                } else {
                    i++;
                }
            } else if (c == '-' || Character.isDigit(c)) {
                int numStart = i;
                if (c == '-') {
                    i++;
                }
                while (i < n && (Character.isDigit(s.charAt(i)) || s.charAt(i) == '.')) {
                    i++;
                }
                try {
                    double kerning = Double.parseDouble(s.substring(numStart, i));
                    if (kerning < -120.0) {
                        out.append(' ');
                    }
                } catch (NumberFormatException ignored) {
                }
            } else {
                i++;
            }
        }
        nextPos[0] = (i < n) ? i + 1 : n;
        return out.toString();
    }

    private static String decodeHexStringPdf(String hex, Map<String, String> toUnicodeMap) {
        if (hex.isEmpty()) {
            return "";
        }
        if (hex.length() % 2 != 0) {
            hex = hex + "0";
        }
        String upper = hex.toUpperCase();

        if (!toUnicodeMap.isEmpty()) {
            if (upper.length() % 4 == 0) {
                StringBuilder mapped = new StringBuilder();
                boolean allMapped = true;
                for (int i = 0; i < upper.length(); i += 4) {
                    String code = upper.substring(i, i + 4);
                    String ch = toUnicodeMap.get(code);
                    if (ch != null) {
                        mapped.append(ch);
                    } else {
                        allMapped = false;
                        break;
                    }
                }
                if (allMapped) {
                    return mapped.toString();
                }
            }
            StringBuilder mapped1 = new StringBuilder();
            boolean anyMapped = false;
            for (int i = 0; i < upper.length(); i += 2) {
                String code = upper.substring(i, i + 2);
                String ch = toUnicodeMap.get(code);
                if (ch != null) {
                    mapped1.append(ch);
                    anyMapped = true;
                } else {
                    mapped1.append((char) Integer.parseInt(code, 16));
                }
            }
            if (anyMapped) {
                return mapped1.toString();
            }
        }

        byte[] bytes = new byte[upper.length() / 2];
        for (int i = 0; i < bytes.length; i++) {
            bytes[i] = (byte) Integer.parseInt(upper.substring(i * 2, i * 2 + 2), 16);
        }
        if (bytes.length >= 2 && (bytes[0] & 0xFF) == 0xFE && (bytes[1] & 0xFF) == 0xFF) {
            return new String(bytes, 2, bytes.length - 2, StandardCharsets.UTF_16BE);
        }
        if (bytes.length >= 4 && bytes.length % 2 == 0 && bytes[0] == 0x00 && bytes[2] == 0x00) {
            return new String(bytes, StandardCharsets.UTF_16BE);
        }

        return new String(bytes, StandardCharsets.ISO_8859_1);
    }

    private static void prosesSimpanDanTokenisasi(HashTable databaseDokumen, String namaDokumen, String teks) {
        databaseDokumen.put(namaDokumen, teks);
        List<String> tokenKata = ekstrakSemuaKata(teks);

        System.out.println("\nDokumen disimpan ke HashTable : " + namaDokumen);
        System.out.println("Total dokumen tersimpan      : " + databaseDokumen.size());
        System.out.println("Jumlah token kata            : " + tokenKata.size());
        System.out.println("Hasil tokenisasi             : " + tokenKata);
    }

    // Entry point testing mandiri Menu 1 di Terminal VS Code
    public static void main(String[] args) {
        HashTable databaseDokumen = new HashTable();
        Scanner input = new Scanner(System.in);
        String ulang;

        do {
            menuInputDokumen(databaseDokumen, input);
            System.out.print("\nInput dokumen lagi? (y/n): ");
            ulang = input.nextLine().trim();
        } while (ulang.equalsIgnoreCase("y"));

        System.out.println("Dokumen tersimpan di HashTable: " + databaseDokumen.keySet());
        input.close();
        System.exit(0);
    }
}

// ============================================================================
// STRUKTUR DATA HASH TABLE (Pengganti HashMap<String, String> untuk databaseDokumen)
// ============================================================================
// Implementasi : Array of Buckets + Separate Chaining (Linked List)
// Fungsi Hash  : Polynomial Rolling Hash (basis 31)
// ============================================================================
class HashTable {

    private static class HashNode {
        String key;
        String value;
        HashNode next;

        HashNode(String key, String value) {
            this.key = key;
            this.value = value;
            this.next = null;
        }
    }

    private HashNode[] buckets;
    private int kapasitas;
    private int jumlahElemen;
    private static final double MAX_LOAD_FACTOR = 0.75;

    public HashTable() {
        this(17);
    }

    public HashTable(int kapasitasAwal) {
        this.kapasitas = kapasitasAwal;
        this.buckets = new HashNode[kapasitasAwal];
        this.jumlahElemen = 0;
    }

    // Menghitung indeks bucket menggunakan Polynomial Rolling Hash
    public int hitungIndeksHash(String key) {
        int hash = 0;
        for (int i = 0; i < key.length(); i++) {
            hash = 31 * hash + key.charAt(i);
        }
        return (hash & 0x7fffffff) % kapasitas;
    }

    // Menyimpan atau memperbarui pasangan (namaDokumen, isiTeks)
    public void put(String key, String value) {
        if (key == null || key.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama dokumen tidak boleh kosong.");
        }

        int indeks = hitungIndeksHash(key);
        HashNode head = buckets[indeks];

        HashNode curr = head;
        while (curr != null) {
            if (curr.key.equals(key)) {
                curr.value = value;
                return;
            }
            curr = curr.next;
        }

        HashNode nodeBaru = new HashNode(key, value);
        nodeBaru.next = head;
        buckets[indeks] = nodeBaru;
        jumlahElemen++;

        if ((double) jumlahElemen / kapasitas > MAX_LOAD_FACTOR) {
            rehash();
        }
    }

    // Mengambil isi teks dokumen berdasarkan nama file
    public String get(String key) {
        if (key == null) {
            return null;
        }

        int indeks = hitungIndeksHash(key);
        HashNode curr = buckets[indeks];

        while (curr != null) {
            if (curr.key.equals(key)) {
                return curr.value;
            }
            curr = curr.next;
        }
        return null;
    }

    // Mengecek keberadaan nama dokumen
    public boolean containsKey(String key) {
        return get(key) != null;
    }

    // Menghapus dokumen berdasarkan nama file
    public String remove(String key) {
        if (key == null) {
            return null;
        }

        int indeks = hitungIndeksHash(key);
        HashNode curr = buckets[indeks];
        HashNode prev = null;

        while (curr != null) {
            if (curr.key.equals(key)) {
                if (prev == null) {
                    buckets[indeks] = curr.next;
                } else {
                    prev.next = curr.next;
                }
                jumlahElemen--;
                return curr.value;
            }
            prev = curr;
            curr = curr.next;
        }
        return null;
    }

    // Mengembalikan seluruh key nama dokumen (dipakai Menu 2, 3, 4, 5)
    public Set<String> keySet() {
        Set<String> daftarKey = new LinkedHashSet<>();
        for (int i = 0; i < kapasitas; i++) {
            HashNode curr = buckets[i];
            while (curr != null) {
                daftarKey.add(curr.key);
                curr = curr.next;
            }
        }
        return daftarKey;
    }

    public int size() {
        return jumlahElemen;
    }

    public boolean isEmpty() {
        return jumlahElemen == 0;
    }

    private void rehash() {
        HashNode[] bucketsLama = buckets;
        int kapasitasLama = kapasitas;

        kapasitas = kapasitasLama * 2 + 1;
        buckets = new HashNode[kapasitas];
        jumlahElemen = 0;

        for (int i = 0; i < kapasitasLama; i++) {
            HashNode curr = bucketsLama[i];
            while (curr != null) {
                put(curr.key, curr.value);
                curr = curr.next;
            }
        }
    }
}
