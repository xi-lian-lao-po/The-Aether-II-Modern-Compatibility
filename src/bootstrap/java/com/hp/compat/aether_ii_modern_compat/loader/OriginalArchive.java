package com.hp.compat.aether_ii_modern_compat.loader;

import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.security.*;
import java.util.*;
import java.util.zip.*;

import static java.nio.charset.StandardCharsets.UTF_8;
import static java.nio.file.LinkOption.NOFOLLOW_LINKS;

public final class OriginalArchive implements AutoCloseable {
    public static final String NAME = "aether_ii-26.1.2-alpha.4.2-neoforge.jar";
    public static final long SIZE = 81041337L;
    public static final String SHA256 = "f4156bd72b4c85235aa81c571a54646fab264a015b9a44116fe7ccb427b3a2e4";
    private static final String ENTRY = "com/aetherteam/aetherii/AetherII.class";
    private static final Map<String, String> NESTED = Map.of(
            "META-INF/jarjar/cumulus_menus-26.1.2-2.0.15-neoforge.jar", "assets/cumulus_menus/",
            "META-INF/jarjar/nitrogen_internals-26.1.2-1.3.5-neoforge.jar", "assets/nitrogen_internals/");
    private static final Set<String> ROOTS = Set.of("assets/aether_ii", "assets/minecraft",
            "data/aether_ii", "data/c", "data/minecraft", "data/neoforge");
    public record Entry(String path, long length, long crc, String container) {}

    private final ZipFile file;
    private final Map<String, Entry> index;
    private boolean retired;
    private int readers;

    public static void verify(Path mods) throws IOException {
        try (var ignored = open(mods, false)) {
            // 定位阶段仅验证身份，资源包打开时独立建立索引。
        }
    }

    public static OriginalArchive open(Path mods, boolean client) throws IOException {
        Path dir = mods.toAbsolutePath().normalize();
        for (Path part : mods) if (part.toString().equals("..")) throw new IOException("Invalid mods path: " + mods);
        Path jar = dir.resolve(NAME);
        if (!dir.toRealPath().equals(dir) || !Files.isRegularFile(jar, NOFOLLOW_LINKS)
                || !jar.toRealPath().equals(jar) || Files.size(jar) != SIZE) {
            throw new IOException("Expected regular file mods/" + NAME + " (CF 9517609)");
        }
        boolean exact = false;
        try (var files = Files.newDirectoryStream(dir)) {
            for (Path other : files) {
                if (other.getFileName().toString().equals(NAME)) {
                    exact = true;
                } else if (Files.isRegularFile(other) && Files.size(other) == SIZE && SHA256.equals(hash(other))) {
                    throw new IOException("Duplicate archive: " + other);
                }
            }
        }
        if (!exact) throw new IOException("Incorrect archive filename: " + NAME);
        var before = Files.readAttributes(jar, BasicFileAttributes.class, NOFOLLOW_LINKS);
        ZipFile file = new ZipFile(jar.toFile());
        try {
            if (!SHA256.equals(hash(jar))) throw new IOException("SHA-256 mismatch: " + NAME);
            var after = Files.readAttributes(jar, BasicFileAttributes.class, NOFOLLOW_LINKS);
            if (!after.isRegularFile() || !Objects.equals(before.fileKey(), after.fileKey())
                    || !before.lastModifiedTime().equals(after.lastModifiedTime()) || after.size() != SIZE) {
                throw new IOException("Archive changed during verification");
            }
            return new OriginalArchive(file, client);
        } catch (Throwable failure) {
            file.close();
            throw failure;
        }
    }

    private static String hash(Path path) throws IOException {
        try (InputStream input = Files.newInputStream(path)) {
            var digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[65536];
            for (int n; (n = input.read(buffer)) >= 0;) digest.update(buffer, 0, n);
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException e) {
            throw new AssertionError(e);
        }
    }

    private OriginalArchive(ZipFile file, boolean client) throws IOException {
        this.file = file;
        if (file.getEntry(ENTRY) == null || !NESTED.keySet().stream().allMatch(n -> file.getEntry(n) != null))
            throw new IOException("Missing original entry point or embedded libraries");
        try (var stream = file.getInputStream(file.getEntry("META-INF/neoforge.mods.toml"))) {
            String meta = new String(stream.readNBytes(65536), UTF_8);
            if (!meta.contains("modId = \"aether_ii\"") || !meta.contains("version = \"1.0-alpha.4.2\""))
                throw new IOException("Unexpected original module metadata");
        }
        Map<String, Entry> items = new TreeMap<>();
        String prefix = client ? "assets/" : "data/";
        for (var it = file.entries(); it.hasMoreElements();) {
            var entry = it.nextElement();
            String n = entry.getName();
            if (entry.isDirectory() || !n.startsWith(prefix)) continue;
            int slash = n.indexOf('/', prefix.length());
            if (slash < 0 || !ROOTS.contains(n.substring(0, slash))) throw new IOException("Unlisted path: " + n);
            add(items, new Entry(n, entry.getSize(), entry.getCrc(), null));
        }
        if (client) for (String name : NESTED.keySet()) scanNested(name, items, null);
        index = Collections.unmodifiableMap(items);
    }

    private static void add(Map<String, Entry> items, Entry entry) throws IOException {
        String name = entry.path();
        if (!name.matches("[a-z0-9_./-]+") || name.contains("//") || name.contains("/../") || name.contains("/./")
                || name.endsWith("/..") || name.endsWith("/.") || entry.length < 0 || entry.crc < 0
                || items.putIfAbsent(name, entry) != null) throw new IOException("Invalid resource: " + name);
    }

    private byte[] scanNested(String name, Map<String, Entry> entries, String wanted) throws IOException {
        var jar = file.getEntry(name);
        if (jar.getSize() > 2 << 20) throw new IOException("Oversized nested archive: " + name);
        try (var zip = new ZipInputStream(file.getInputStream(jar))) {
            int budget = 16 << 20;
            byte[] buffer = new byte[8192];
            for (ZipEntry e; (e = zip.getNextEntry()) != null;) {
                String path = e.getName();
                var out = path.equals(wanted) ? new ByteArrayOutputStream() : null;
                int size = 0;
                for (int n; (n = zip.read(buffer)) >= 0;) {
                    if ((budget -= n) < 0 || (size += n) > 1 << 20) throw new IOException("Oversized entry: " + path);
                    if (out != null) out.write(buffer, 0, n);
                }
                if (out != null) return out.toByteArray();
                if (entries != null && !e.isDirectory() && path.startsWith(NESTED.get(name)))
                    add(entries, new Entry(path, size, e.getCrc(), name));
            }
        }
        if (wanted != null) throw new FileNotFoundException(wanted);
        return null;
    }

    public Map<String, Entry> entries() { return index; }

    // 每次打开都持有当前代的独立流。资源重载只退役旧代，音频读完后释放最后一个句柄。
    public InputStream stream(String path) throws IOException {
        Entry entry = index.get(path);
        if (entry == null) throw new FileNotFoundException(path);
        synchronized (this) {
            if (retired) throw new IOException("Archive closed");
            readers++;
        }
        try {
            InputStream raw = entry.container == null ? file.getInputStream(file.getEntry(path))
                    : new ByteArrayInputStream(scanNested(entry.container, null, path));
            return new FilterInputStream(raw) {
                private boolean done;

                @Override
                public synchronized void close() throws IOException {
                    if (!done) {
                        done = true;
                        try { super.close(); } finally { release(); }
                    }
                }
            };
        } catch (Throwable failure) {
            release();
            throw failure;
        }
    }

    private synchronized void release() throws IOException {
        if (--readers == 0 && retired) file.close();
    }

    @Override
    public synchronized void close() throws IOException {
        if (!retired) {
            retired = true;
            if (readers == 0) file.close();
        }
    }
}
