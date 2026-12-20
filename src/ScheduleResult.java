import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Bir disk zamanlama algoritmasının sonucunu tutar.
 * path: Disk kafasının sırayla uğradığı silindirler (ilk eleman başlangıç konumu).
 * jumpSteps: C-SCAN / C-LOOK'taki "başa dönüş" hareketlerinin adım indeksleri.
 */
public class ScheduleResult {
    private final String algorithmName;
    private final List<Integer> path = new ArrayList<>();
    private final Set<Integer> jumpSteps = new HashSet<>();

    public ScheduleResult(String algorithmName, int startHead) {
        this.algorithmName = algorithmName;
        path.add(startHead);
    }

    /** Kafayı yeni bir silindire götürür. */
    public void moveTo(int cylinder) {
        path.add(cylinder);
    }

    /** Kafa zaten oradaysa tekrar eklemeden uca götürür (diskin başı/sonu için). */
    public void moveToEdge(int cylinder) {
        if (last() != cylinder) {
            path.add(cylinder);
        }
    }

    /** Dairesel algoritmalardaki geri dönüş (atlama) hareketi. */
    public void jumpTo(int cylinder) {
        path.add(cylinder);
        jumpSteps.add(path.size() - 1);
    }

    public int last() {
        return path.get(path.size() - 1);
    }

    public String getAlgorithmName() {
        return algorithmName;
    }

    public List<Integer> getPath() {
        return path;
    }

    public boolean isJump(int stepIndex) {
        return jumpSteps.contains(stepIndex);
    }

    /** Adım i'deki hareket mesafesi (i >= 1). */
    public int distanceAt(int stepIndex) {
        return Math.abs(path.get(stepIndex) - path.get(stepIndex - 1));
    }

    /** Toplam kafa hareketi (silindir sayısı), dönüş hareketleri dahil. */
    public int getTotalMovement() {
        int total = 0;
        for (int i = 1; i < path.size(); i++) {
            total += distanceAt(i);
        }
        return total;
    }
}
