import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

/**
 * Tüm algoritmaların toplam kafa hareketini yatay çubuk grafikle karşılaştırır.
 * En az hareket eden algoritma yeşil, seçili algoritma koyu mavi gösterilir.
 */
public class ComparisonPanel extends JPanel {

    private static final Color BAR = new Color(147, 197, 253);
    private static final Color SELECTED = new Color(37, 99, 235);
    private static final Color BEST = new Color(22, 163, 74);
    private static final Color TEXT = new Color(51, 65, 85);

    private List<ScheduleResult> results = new ArrayList<>();
    private String selected = "";

    public ComparisonPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(800, 210));
    }

    public void setResults(List<ScheduleResult> results, String selected) {
        this.results = results;
        this.selected = selected;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        g2.setColor(TEXT);
        g2.drawString("Algoritma karşılaştırması – toplam kafa hareketi (silindir)", 16, 22);
        if (results.isEmpty()) {
            return;
        }

        int max = 1, min = Integer.MAX_VALUE;
        for (ScheduleResult r : results) {
            max = Math.max(max, r.getTotalMovement());
            min = Math.min(min, r.getTotalMovement());
        }

        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        FontMetrics fm = g2.getFontMetrics();
        int labelW = 70, top = 38, rightPad = 60;
        int barArea = getWidth() - 16 - labelW - rightPad;
        int rowH = (getHeight() - top - 10) / results.size();
        int barH = Math.max(8, rowH - 8);

        for (int i = 0; i < results.size(); i++) {
            ScheduleResult r = results.get(i);
            int y = top + i * rowH;
            int total = r.getTotalMovement();
            int len = (int) Math.round((double) total / max * barArea);

            Color c = total == min ? BEST : (r.getAlgorithmName().equals(selected) ? SELECTED : BAR);
            g2.setColor(TEXT);
            g2.setFont(new Font("SansSerif",
                    r.getAlgorithmName().equals(selected) ? Font.BOLD : Font.PLAIN, 12));
            g2.drawString(r.getAlgorithmName(), 16, y + barH / 2 + fm.getAscent() / 2 - 1);

            g2.setColor(c);
            g2.fillRoundRect(16 + labelW, y, Math.max(len, 2), barH, 6, 6);

            g2.setColor(TEXT);
            g2.drawString(String.valueOf(total), 16 + labelW + len + 8, y + barH / 2 + fm.getAscent() / 2 - 1);
        }
    }
}
