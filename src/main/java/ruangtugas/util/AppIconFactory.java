package ruangtugas.util;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * Menghasilkan ikon aplikasi RuangTugas multi-ukuran untuk JFrame, taskbar Windows, dan SystemTray.
 */
public final class AppIconFactory {

    private AppIconFactory() {
    }

    public static List<Image> createWindowIcons() {
        int[] sizes = {16, 24, 32, 48, 64, 128};
        List<Image> icons = new ArrayList<>(sizes.length);
        for (int size : sizes) {
            icons.add(createIconImage(size));
        }
        return icons;
    }

    public static BufferedImage createIconImage(int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            float arc = size * 0.24f;
            GradientPaint bgPaint = new GradientPaint(
                0, 0, new Color(24, 39, 67),
                size, size, new Color(37, 99, 235)
            );
            g2.setPaint(bgPaint);
            g2.fill(new RoundRectangle2D.Float(1, 1, size - 2, size - 2, arc, arc));

            g2.setColor(new Color(255, 255, 255, 45));
            g2.setStroke(new BasicStroke(Math.max(1f, size / 32f)));
            g2.draw(new RoundRectangle2D.Float(1.5f, 1.5f, size - 3f, size - 3f, arc, arc));

            g2.setColor(Color.WHITE);
            Font font = new Font("Segoe UI", Font.BOLD, Math.max(8, Math.round(size * 0.44f)));
            g2.setFont(font);
            FontMetrics fm = g2.getFontMetrics();
            String text = "RT";
            int x = (size - fm.stringWidth(text)) / 2;
            int y = ((size - fm.getHeight()) / 2) + fm.getAscent();
            g2.drawString(text, x, y);
        } finally {
            g2.dispose();
        }
        return image;
    }
}
