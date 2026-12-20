import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.util.List;

/**
 * Disk kafasının hareketini çizen grafik.
 * Yatay eksen silindir numarası, dikey eksen zaman (adım) olarak gösterilir.
 */
public class HeadMovementPanel extends JPanel {

    private static final Color LINE = new Color(37, 99, 235);
    private static final Color JUMP = new Color(148, 163, 184);
    private static final Color START = new Color(234, 88, 12);
    private static final Color CURRENT = new Color(220, 38, 38);
    private static final Color GRID = new Color(226, 232, 240);
    private static final Color TEXT = new Color(51, 65, 85);

    private ScheduleResult result;
    private int diskSize = 200;
    private int visibleSteps = 0;   // animasyonda gösterilen adım sayısı

    public HeadMovementPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(800, 420));
    }

    public void setResult(ScheduleResult result, int diskSize) {
        this.result = result;
        this.diskSize = diskSize;
        this.visibleSteps = result.getPath().size() - 1;
        repaint();
    }

    public void setVisibleSteps(int steps) {
        this.visibleSteps = steps;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int left = 50, right = 30, top = 52, bottom = 24;
        int w = getWidth() - left - right;
        int h = getHeight() - top - bottom;

        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        g2.setColor(TEXT);
        String title = result == null ? "Disk kafası hareketi"
                : "Disk kafası hareketi – " + result.getAlgorithmName();
        g2.drawString(title, left, 20);

        // Silindir ekseni (üstte) ve dikey ızgara çizgileri
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        FontMetrics fm = g2.getFontMetrics();
        int maxCyl = diskSize - 1;
        int step = niceStep(maxCyl / 10.0);
        for (int cyl = 0; cyl <= maxCyl; cyl += step) {
            // Son etiket ile çok yakınsa ara etiketi atla
            if (cyl != 0 && maxCyl - cyl < step * 0.4) {
                continue;
            }
            drawTick(g2, fm, cyl, left, top, w, h);
        }
        drawTick(g2, fm, maxCyl, left, top, w, h);
        g2.setColor(TEXT);
        g2.drawLine(left, top, left + w, top);

        if (result == null) {
            return;
        }

        List<Integer> path = result.getPath();
        int steps = path.size() - 1;
        double rowH = steps == 0 ? 0 : (double) (h - 10) / steps;

        // Adım numaraları (sol eksen)
        for (int i = 0; i <= steps; i++) {
            int y = (int) Math.round(top + 10 + i * rowH);
            g2.setColor(new Color(148, 163, 184));
            String s = String.valueOf(i);
            g2.drawString(s, left - 12 - fm.stringWidth(s), y + 4);
        }

        // Hareket çizgileri
        Stroke solid = new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
        Stroke dashed = new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                10f, new float[]{6f, 6f}, 0f);
        for (int i = 1; i <= visibleSteps; i++) {
            int x1 = xFor(path.get(i - 1), left, w);
            int y1 = (int) Math.round(top + 10 + (i - 1) * rowH);
            int x2 = xFor(path.get(i), left, w);
            int y2 = (int) Math.round(top + 10 + i * rowH);
            boolean jump = result.isJump(i);
            g2.setStroke(jump ? dashed : solid);
            g2.setColor(jump ? JUMP : LINE);
            g2.drawLine(x1, y1, x2, y2);
        }
        g2.setStroke(new BasicStroke(1f));

        // Noktalar ve silindir etiketleri
        for (int i = 0; i <= visibleSteps; i++) {
            int x = xFor(path.get(i), left, w);
            int y = (int) Math.round(top + 10 + i * rowH);
            Color c = i == 0 ? START : (i == visibleSteps && visibleSteps < steps ? CURRENT : LINE);
            int r = i == 0 || c == CURRENT ? 6 : 4;
            g2.setColor(Color.WHITE);
            g2.fillOval(x - r - 1, y - r - 1, 2 * r + 2, 2 * r + 2);
            g2.setColor(c);
            g2.fillOval(x - r, y - r, 2 * r, 2 * r);

            String label = String.valueOf(path.get(i));
            g2.setColor(TEXT);
            int lx = x + 9;
            if (lx + fm.stringWidth(label) > left + w + right - 2) {
                lx = x - 9 - fm.stringWidth(label);
            }
            g2.drawString(label, lx, y - 5);
        }
    }

    private void drawTick(Graphics2D g2, FontMetrics fm, int cyl, int left, int top, int w, int h) {
        int x = xFor(cyl, left, w);
        g2.setColor(GRID);
        g2.drawLine(x, top, x, top + h);
        g2.setColor(TEXT);
        String label = String.valueOf(cyl);
        g2.drawString(label, x - fm.stringWidth(label) / 2, top - 8);
    }

    /** Eksen için 1, 2, 5, 10, 20, 25, 50 ... gibi okunaklı bir aralık seçer. */
    private static int niceStep(double raw) {
        if (raw <= 1) {
            return 1;
        }
        double magnitude = Math.pow(10, Math.floor(Math.log10(raw)));
        double[] options = {1, 2, 2.5, 5, 10};
        for (double o : options) {
            if (o * magnitude >= raw) {
                return (int) Math.max(1, Math.round(o * magnitude));
            }
        }
        return (int) Math.round(10 * magnitude);
    }

    private int xFor(int cylinder, int left, int width) {
        return left + (int) Math.round((double) cylinder / Math.max(1, diskSize - 1) * width);
    }
}
