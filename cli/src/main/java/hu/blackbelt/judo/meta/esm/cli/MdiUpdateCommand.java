package hu.blackbelt.judo.meta.esm.cli;

import org.apache.batik.transcoder.TranscoderInput;
import org.apache.batik.transcoder.TranscoderOutput;
import org.apache.batik.transcoder.image.PNGTranscoder;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.GZIPInputStream;

/**
 * Standalone command to download MDI icons from npm and pre-render PNGs.
 *
 * Usage: java -cp cli.jar hu.blackbelt.judo.meta.esm.cli.MdiUpdateCommand [outputDir]
 *
 * The outputDir defaults to "designer/icons/mdi" relative to the current directory.
 */
public class MdiUpdateCommand {

    private static final String NPM_PACKAGE = "@mdi/svg";
    private static final String NPM_REGISTRY_URL = "https://registry.npmjs.org/@mdi/svg";
    private static final int[] SIZES = {16, 24, 32};

    public static void main(String[] args) throws Exception {
        String outputDir = args.length > 0 ? args[0] : "designer/icons/mdi";
        new MdiUpdateCommand().run(Path.of(outputDir));
    }

    public void run(Path outputDir) throws Exception {
        // Check current installed version
        Path versionFile = outputDir.resolve("version.txt");
        String installedVersion = null;
        if (Files.exists(versionFile)) {
            installedVersion = Files.readString(versionFile).trim();
            System.out.println("Currently installed MDI version: " + installedVersion);
        }

        // Fetch latest version info from npm registry
        System.out.println("Fetching latest version from npm registry...");
        String registryJson = fetchUrl(NPM_REGISTRY_URL + "/latest");
        String latestVersion = extractJsonString(registryJson, "version");
        String tarballUrl = extractNestedJsonString(registryJson, "dist", "tarball");

        System.out.println("Latest MDI version: " + latestVersion);

        if (latestVersion.equals(installedVersion)) {
            System.out.println("Already up to date.");
            return;
        }

        // Download tarball
        System.out.println("Downloading @mdi/svg@" + latestVersion + "...");
        Path tempTarball = Files.createTempFile("mdi-svg-", ".tgz");
        try {
            downloadFile(tarballUrl, tempTarball);

            // Create output directories
            for (int size : SIZES) {
                Files.createDirectories(outputDir.resolve(String.valueOf(size)));
            }

            // Extract SVGs and meta.json from tarball, convert SVGs to PNGs
            System.out.println("Extracting and converting icons...");
            int count = extractAndConvert(tempTarball, outputDir);

            // Save version file
            Files.writeString(versionFile, latestVersion + "\n");

            System.out.println("Done! Converted " + count + " icons at " + Arrays.toString(SIZES) + " sizes.");
            System.out.println("Output: " + outputDir.toAbsolutePath());
        } finally {
            Files.deleteIfExists(tempTarball);
        }
    }

    private int extractAndConvert(Path tarball, Path outputDir) throws Exception {
        int count = 0;
        // tgz = gzip(tar)
        try (InputStream fis = Files.newInputStream(tarball);
             GZIPInputStream gzis = new GZIPInputStream(fis);
             TarInputStream tar = new TarInputStream(gzis)) {

            TarEntry entry;
            while ((entry = tar.getNextEntry()) != null) {
                String name = entry.getName();
                // SVG files are at package/svg/<icon-name>.svg
                if (name.endsWith(".svg") && name.contains("/svg/")) {
                    String iconName = name.substring(name.lastIndexOf('/') + 1, name.length() - 4);
                    byte[] svgBytes = tar.readEntryData();

                    // Convert to PNG at each size
                    for (int size : SIZES) {
                        Path pngPath = outputDir.resolve(String.valueOf(size)).resolve(iconName + ".png");
                        convertSvgToPng(svgBytes, pngPath, size);
                    }
                    count++;
                    if (count % 500 == 0) {
                        System.out.println("  Converted " + count + " icons...");
                    }
                } else if (name.endsWith("/meta.json")) {
                    // Save meta.json
                    byte[] data = tar.readEntryData();
                    Files.write(outputDir.resolve("meta.json"), data);
                    System.out.println("  Saved meta.json");
                }
            }
        }
        return count;
    }

    private void convertSvgToPng(byte[] svgBytes, Path outputPath, int size) throws Exception {
        PNGTranscoder transcoder = new PNGTranscoder();
        transcoder.addTranscodingHint(PNGTranscoder.KEY_WIDTH, (float) size);
        transcoder.addTranscodingHint(PNGTranscoder.KEY_HEIGHT, (float) size);

        try (InputStream svgStream = new ByteArrayInputStream(svgBytes);
             OutputStream pngStream = Files.newOutputStream(outputPath)) {
            TranscoderInput input = new TranscoderInput(svgStream);
            TranscoderOutput output = new TranscoderOutput(pngStream);
            transcoder.transcode(input, output);
        }
    }

    private String fetchUrl(String urlStr) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
        conn.setRequestProperty("Accept", "application/json");
        conn.setConnectTimeout(30000);
        conn.setReadTimeout(30000);
        try (InputStream is = conn.getInputStream()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } finally {
            conn.disconnect();
        }
    }

    private void downloadFile(String urlStr, Path dest) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
        conn.setConnectTimeout(30000);
        conn.setReadTimeout(60000);
        try (InputStream is = conn.getInputStream()) {
            Files.copy(is, dest, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            conn.disconnect();
        }
    }

    /** Simple JSON string extraction - finds "key":"value" */
    static String extractJsonString(String json, String key) {
        String pattern = "\"" + key + "\"";
        int idx = json.indexOf(pattern);
        if (idx < 0) return null;
        idx = json.indexOf("\"", idx + pattern.length());
        if (idx < 0) return null;
        int end = json.indexOf("\"", idx + 1);
        if (end < 0) return null;
        return json.substring(idx + 1, end);
    }

    /** Extract nested JSON value: finds "outer":{"inner":"value"} */
    static String extractNestedJsonString(String json, String outerKey, String innerKey) {
        String outerPattern = "\"" + outerKey + "\"";
        int idx = json.indexOf(outerPattern);
        if (idx < 0) return null;
        int braceStart = json.indexOf("{", idx + outerPattern.length());
        if (braceStart < 0) return null;
        // Find matching closing brace
        int depth = 1;
        int pos = braceStart + 1;
        while (pos < json.length() && depth > 0) {
            if (json.charAt(pos) == '{') depth++;
            else if (json.charAt(pos) == '}') depth--;
            pos++;
        }
        String inner = json.substring(braceStart, pos);
        return extractJsonString(inner, innerKey);
    }

    /**
     * Minimal tar reader for reading entries from a tar stream.
     * Only supports reading file entries (type '0' or NUL).
     */
    static class TarInputStream implements Closeable {
        private final InputStream in;
        private int remaining = 0;

        TarInputStream(InputStream in) {
            this.in = in;
        }

        TarEntry getNextEntry() throws IOException {
            // Skip remaining bytes of previous entry + padding
            skipRemaining();

            byte[] header = new byte[512];
            int read = readFully(header);
            if (read < 512) return null;

            // Check for empty header (end of archive)
            boolean allZero = true;
            for (int i = 0; i < 512; i++) {
                if (header[i] != 0) { allZero = false; break; }
            }
            if (allZero) return null;

            String name = extractString(header, 0, 100);
            int size = parseOctal(header, 124, 12);
            char type = (char) header[156];

            // Prefix for USTAR
            String prefix = extractString(header, 345, 155);
            if (!prefix.isEmpty()) {
                name = prefix + "/" + name;
            }

            remaining = size;
            return new TarEntry(name, size, type);
        }

        byte[] readEntryData() throws IOException {
            byte[] data = new byte[remaining];
            int offset = 0;
            while (offset < remaining) {
                int r = in.read(data, offset, remaining - offset);
                if (r < 0) break;
                offset += r;
            }
            remaining = 0;
            // Skip padding to 512-byte boundary
            int pad = (512 - (data.length % 512)) % 512;
            in.skipNBytes(pad);
            return data;
        }

        private void skipRemaining() throws IOException {
            if (remaining > 0) {
                in.skipNBytes(remaining);
                int pad = (512 - (remaining % 512)) % 512;
                in.skipNBytes(pad);
                remaining = 0;
            }
        }

        private int readFully(byte[] buf) throws IOException {
            int offset = 0;
            while (offset < buf.length) {
                int r = in.read(buf, offset, buf.length - offset);
                if (r < 0) return offset;
                offset += r;
            }
            return offset;
        }

        private String extractString(byte[] buf, int offset, int len) {
            int end = offset;
            while (end < offset + len && buf[end] != 0) end++;
            return new String(buf, offset, end - offset, StandardCharsets.UTF_8).trim();
        }

        private int parseOctal(byte[] buf, int offset, int len) {
            String s = extractString(buf, offset, len).trim();
            if (s.isEmpty()) return 0;
            return Integer.parseInt(s, 8);
        }

        @Override
        public void close() throws IOException {
            in.close();
        }
    }

    static class TarEntry {
        final String name;
        final int size;
        final char type;

        TarEntry(String name, int size, char type) {
            this.name = name;
            this.size = size;
            this.type = type;
        }

        String getName() { return name; }
    }
}
