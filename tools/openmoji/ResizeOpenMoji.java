// Copyright (C) 2026 awalt1
// SPDX-License-Identifier: GPL-3.0-or-later

import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import javax.imageio.ImageIO;

/**
 * Verkleinert die OpenMoji-Farbgrafiken (PNG 618x618) direkt aus dem Release-ZIP.
 *
 * Es werden nur die Hexcodes aus der Liste übernommen (erzeugt von build-index.mjs).
 * Die Transparenz bleibt erhalten. Verkleinert wird stufenweise (halbieren, dann bikubisch auf das Ziel),
 * mit vormultipliziertem Alpha, damit an den Rändern keine dunklen Säume entstehen.
 *
 * Aufruf (Java 11 oder neuer, wenig Speicher genügt):
 *   java -Xmx512m ResizeOpenMoji.java <openmoji-618x618-color.zip> <hexcodes.txt> <Zielordner> <Kantenlänge>
 */
public class ResizeOpenMoji {

    public static void main(String[] args) throws IOException {
        if (args.length != 4) {
            System.err.println("Aufruf: java ResizeOpenMoji.java <zip> <hexcodes.txt> <Zielordner> <Kantenlänge>");
            System.exit(1);
        }
        Path zipPath = Path.of(args[0]);
        Set<String> wanted = new HashSet<>();
        for (String line : Files.readAllLines(Path.of(args[1]), StandardCharsets.UTF_8)) {
            if (!line.isBlank()) wanted.add(line.trim());
        }
        Path outDir = Path.of(args[2]);
        int size = Integer.parseInt(args[3]);
        Files.createDirectories(outDir);

        Set<String> done = new HashSet<>();
        long totalBytes = 0;
        try (ZipFile zip = new ZipFile(zipPath.toFile())) {
            var entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                String name = Path.of(entry.getName()).getFileName().toString();
                if (entry.isDirectory() || !name.endsWith(".png")) continue;
                String hexcode = name.substring(0, name.length() - 4);
                if (!wanted.contains(hexcode)) continue;

                BufferedImage source;
                try (InputStream in = zip.getInputStream(entry)) {
                    source = ImageIO.read(in);
                }
                if (source == null) {
                    System.err.println("Nicht lesbar: " + name);
                    continue;
                }
                BufferedImage scaled = toArgb(resize(source, size));
                Path target = outDir.resolve(hexcode + ".png");
                ImageIO.write(scaled, "png", target.toFile());
                totalBytes += Files.size(target);
                done.add(hexcode);
            }
        }

        Set<String> missing = new HashSet<>(wanted);
        missing.removeAll(done);
        System.out.printf("%d Grafiken geschrieben, zusammen %.1f MB.%n", done.size(), totalBytes / 1_000_000.0);
        if (!missing.isEmpty()) {
            System.out.println("Ohne Grafik im ZIP: " + missing);
        }
    }

    /** Halbiert, solange das Bild mindestens doppelt so groß wie das Ziel ist, und skaliert dann bikubisch. */
    static BufferedImage resize(BufferedImage source, int size) {
        BufferedImage current = copy(source, source.getWidth(), source.getHeight());
        while (current.getWidth() / 2 >= size && current.getHeight() / 2 >= size) {
            current = copy(current, current.getWidth() / 2, current.getHeight() / 2);
        }
        if (current.getWidth() != size || current.getHeight() != size) {
            current = copy(current, size, size);
        }
        return current;
    }

    /** Zeichnet das Bild in ein neues, vormultipliziertes ARGB-Bild der angegebenen Größe. */
    static BufferedImage copy(BufferedImage source, int width, int height) {
        BufferedImage target = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB_PRE);
        Graphics2D g = target.createGraphics();
        try {
            g.setComposite(AlphaComposite.Src);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.drawImage(source, 0, 0, width, height, null);
        } finally {
            g.dispose();
        }
        return target;
    }

    /** Wandelt in nicht vormultipliziertes ARGB um, so wie PNG es speichert. */
    static BufferedImage toArgb(BufferedImage source) {
        BufferedImage target = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = target.createGraphics();
        try {
            g.setComposite(AlphaComposite.Src);
            g.drawImage(source, 0, 0, null);
        } finally {
            g.dispose();
        }
        return target;
    }
}
