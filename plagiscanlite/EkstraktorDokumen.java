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
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.Inflater;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

public class EkstraktorDokumen {

    public static String bacaIsiFile(File file) throws IOException {
        if (file == null || !file.exists() || !file.isFile()) {
            throw new IOException("File tidak ditemukan atau tidak valid.");
        }
        String nama = file.getName().toLowerCase();
        if (nama.endsWith(".pdf")) {
            return bacaPdf(file);
        } else if (nama.endsWith(".docx")) {
            return bacaDocx(file);
        } else if (nama.endsWith(".pptx")) {
            return bacaPptx(file);
        } else {
            return bacaTeksBiasa(file);
        }
    }

    private static String bacaTeksBiasa(File file) throws IOException {
        try {
            return Files.readString(file.toPath(), StandardCharsets.UTF_8);
        } catch (MalformedInputException e) {
            return Files.readString(file.toPath(), StandardCharsets.ISO_8859_1);
        }
    }

    private static String bacaDocx(File file) throws IOException {
        try (ZipFile zipFile = new ZipFile(file)) {
            ZipEntry entry = zipFile.getEntry("word/document.xml");
            if (entry == null) {
                throw new IOException("Struktur file .docx tidak valid.");
            }
            return ekstrakTeksXml(zipFile, entry, "p", "t");
        }
    }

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
                    hasil.append(teksSlide).append("\n");
                }
            }
        }
        return hasil.toString().replaceAll("[ \\t]+", " ").trim();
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
                NodeList runTeks = p.getElementsByTagNameNS("*", tagTeks);
                StringBuilder baris = new StringBuilder();
                for (int j = 0; j < runTeks.getLength(); j++) {
                    baris.append(runTeks.item(j).getTextContent());
                }
                if (baris.length() > 0) {
                    hasil.append(baris).append("\n");
                }
            }
        } catch (Exception e) {
            throw new IOException("Gagal memproses XML dokumen: " + e.getMessage());
        }
        return hasil.toString().trim();
    }

    private static int ekstrakNomorUrut(String namaEntry) {
        Matcher m = Pattern.compile("(\\d+)\\.xml$").matcher(namaEntry);
        return m.find() ? Integer.parseInt(m.group(1)) : 0;
    }

    private static String bacaPdf(File file) throws IOException {
        byte[] pdfBytes = Files.readAllBytes(file.toPath());
        List<String> streams = ekstrakDanDekompresiStreamPdf(pdfBytes);

        Map<String, String> toUnicodeMap = new HashMap<>();
        for (String s : streams) {
            if (s.contains("beginbfchar") || s.contains("beginbfrange")) {
                parseToUnicodeCMap(s, toUnicodeMap);
            }
        }

        StringBuilder hasil = new StringBuilder();
        for (String s : streams) {
            if (s.contains("BT") && s.contains("ET")) {
                String teksBlok = ekstrakTeksDariContentStream(s, toUnicodeMap);
                if (!teksBlok.trim().isEmpty()) {
                    hasil.append(teksBlok).append(" ");
                }
            }
        }

        String teksAkhir = hasil.toString().replaceAll("\\s+", " ").trim();
        if (teksAkhir.isEmpty()) {
            throw new IOException("Teks tidak ditemukan di PDF (kemungkinan scan gambar atau terenkripsi).");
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
            Matcher pair = Pattern.compile("<([0-9A-Fa-f]+)>\\s*<([0-9A-Fa-f]+)>").matcher(bfCharMatcher.group(1));
            while (pair.find()) {
                map.put(pair.group(1).toUpperCase(), decodeHexUtf16(pair.group(2)));
            }
        }

        Matcher bfRangeMatcher = Pattern.compile("beginbfrange(.*?)endbfrange", Pattern.DOTALL).matcher(cmap);
        while (bfRangeMatcher.find()) {
            Matcher range = Pattern.compile("<([0-9A-Fa-f]+)>\\s*<([0-9A-Fa-f]+)>\\s*(?:<([0-9A-Fa-f]+)>|\\[(.*?)\\])", Pattern.DOTALL).matcher(bfRangeMatcher.group(1));
            while (range.find()) {
                String startHex = range.group(1).toUpperCase();
                String endHex = range.group(2).toUpperCase();
                int hexLen = startHex.length();
                int startCode = Integer.parseInt(startHex, 16);
                int endCode = Integer.parseInt(endHex, 16);
                if (range.group(3) != null) {
                    int dstCode = Integer.parseInt(range.group(3).toUpperCase(), 16);
                    for (int code = startCode; code <= endCode && (code - startCode) <= 512; code++) {
                        map.put(String.format("%0" + hexLen + "X", code), String.valueOf((char) (dstCode + (code - startCode))));
                    }
                } else if (range.group(4) != null) {
                    Matcher arrItem = Pattern.compile("<([0-9A-Fa-f]+)>").matcher(range.group(4));
                    int code = startCode;
                    while (arrItem.find() && code <= endCode) {
                        map.put(String.format("%0" + hexLen + "X", code), decodeHexUtf16(arrItem.group(1)));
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
                sb.append(bacaLiteralStringPdf(content, i, nextPos));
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
                sb.append(bacaArrayTJPdf(content, i, nextPos, toUnicodeMap));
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
                    out.append((char) Integer.parseInt(s.substring(i + 1, octEnd), 8));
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
                    if (kerning < -75.0) {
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
}
