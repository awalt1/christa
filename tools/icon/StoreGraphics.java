// Erzeugt die Grafiken für den Store-Eintrag (ADR 0034), nur mit dem JDK:
//   - images/icon.png          512 x 512, App-Icon ohne Maske (Google rundet selbst ab)
//   - images/featureGraphic.png 1024 x 500, Banner je Sprache
// Die Formen entsprechen androidApp/src/main/res/drawable/ic_launcher_foreground.xml (Raster 108 x 108).
//
// Aufruf aus dem Projektordner:
//   java tools/icon/StoreGraphics.java
//
// Copyright (C) 2026 awalt1, GPL-3.0

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class StoreGraphics {
    static final Color BACKGROUND = new Color(0x5E35B1); // ic_launcher_background
    static final Color FOREGROUND = Color.WHITE;
    static final double MOTIF_SCALE = 0.7; // scaleX/scaleY der <group> im Vektor-Icon

    public static void main(String[] args) throws Exception {
        String base = "fastlane/metadata/android/";
        String[][] languages = {
            {"de-DE", "Kommunikationshilfe mit großen Bildkacheln", "Offline · ohne Konto · ohne Werbung"},
            {"en-US", "Communication aid with large picture tiles", "Offline · no account · no ads"},
        };
        for (String[] l : languages) {
            File dir = new File(base + l[0] + "/images");
            dir.mkdirs();
            write(icon(512), new File(dir, "icon.png"));
            write(featureGraphic(l[1], l[2]), new File(dir, "featureGraphic.png"));
        }
    }

    /** Das Icon quadratisch und vollflächig; der sichere Bereich des Adaptive Icons wird auf die Fläche gezogen. */
    static BufferedImage icon(int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = graphics(img);
        g.setColor(BACKGROUND);
        g.fillRect(0, 0, size, size);
        // Das Motiv füllt im Launcher den Bereich 18..90 (72 von 108); für den Store genauso.
        double scale = size / 72.0;
        drawMotif(g, scale, -18 * scale, -18 * scale);
        g.dispose();
        return img;
    }

    static BufferedImage featureGraphic(String tagline, String facts) {
        int w = 1024, h = 500;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = graphics(img);
        g.setColor(BACKGROUND);
        g.fillRect(0, 0, w, h);
        // Motiv links, etwa 250 px hoch: die Mitte (54, 54) des Rasters liegt bei (225, 250).
        double scale = 6.3;
        drawMotif(g, scale, 225 - 54 * scale, h / 2.0 - 54 * scale);
        g.setColor(FOREGROUND);
        int x = 420;
        g.setFont(font(Font.BOLD, 96));
        g.drawString("Christa", x, 225);
        g.setFont(font(Font.PLAIN, 34));
        drawWrapped(g, tagline, x, 285, w - x - 50, 44);
        g.setColor(new Color(255, 255, 255, 200));
        g.setFont(font(Font.PLAIN, 26));
        g.drawString(facts, x, 400);
        g.dispose();
        return img;
    }

    /** Kopf, Schultern und Schallwellen im Raster 108 x 108, wie im Vektor-Icon der App. */
    static void drawMotif(Graphics2D g, double scale, double dx, double dy) {
        AffineTransform old = g.getTransform();
        g.translate(dx, dy);
        g.scale(scale, scale);
        // Wie die <group> im Vektor-Icon: auf 70 % um die Mitte (54, 54) verkleinert.
        g.translate(54, 54);
        g.scale(MOTIF_SCALE, MOTIF_SCALE);
        g.translate(-54, -54);
        g.setColor(FOREGROUND);
        g.fill(new Ellipse2D.Double(42 - 13, 44 - 13, 26, 26));
        Path2D shoulders = new Path2D.Double();
        shoulders.moveTo(21, 82);
        shoulders.curveTo(21, 68, 31, 62, 42, 62);
        shoulders.curveTo(53, 62, 63, 68, 63, 82);
        shoulders.closePath();
        g.fill(shoulders);
        g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        wave(g, 62, 38, 50, 8);
        wave(g, 68, 32, 56, 15);
        wave(g, 74, 26, 62, 22);
        g.setTransform(old);
    }

    /** Bogen von (x, y1) nach (x, y2) mit Radius r, nach rechts gewölbt (SVG "A r,r 0 0,1"). */
    static void wave(Graphics2D g, double x, double y1, double y2, double r) {
        double half = (y2 - y1) / 2;
        double cx = x - Math.sqrt(r * r - half * half);
        double cy = (y1 + y2) / 2;
        double angle = Math.toDegrees(Math.asin(half / r));
        g.draw(new Arc2D.Double(cx - r, cy - r, 2 * r, 2 * r, -angle, 2 * angle, Arc2D.OPEN));
    }

    static void drawWrapped(Graphics2D g, String text, int x, int y, int maxWidth, int lineHeight) {
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            String test = line.length() == 0 ? word : line + " " + word;
            if (g.getFontMetrics().stringWidth(test) > maxWidth && line.length() > 0) {
                g.drawString(line.toString(), x, y);
                y += lineHeight;
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(test);
            }
        }
        g.drawString(line.toString(), x, y);
    }

    /** Roboto wie auf Android, sonst Segoe UI (Windows), sonst die Standardschrift. */
    static Font font(int style, int size) {
        for (String name : new String[] {"Roboto", "Segoe UI"}) {
            Font f = new Font(name, style, size);
            if (f.getFamily().equals(name)) return f;
        }
        return new Font(Font.SANS_SERIF, style, size);
    }

    static Graphics2D graphics(BufferedImage img) {
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        return g;
    }

    static void write(BufferedImage img, File file) throws Exception {
        ImageIO.write(img, "png", file);
        System.out.println(file + " (" + img.getWidth() + " x " + img.getHeight() + ")");
    }
}
