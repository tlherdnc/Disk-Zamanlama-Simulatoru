import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Disk zamanlama algoritmaları.
 * requests : İstek kuyruğu (silindir numaraları, geliş sırasıyla)
 * head     : Disk kafasının başlangıç konumu
 * diskSize : Toplam silindir sayısı (silindirler 0 .. diskSize-1)
 * up       : true ise kafa önce büyük silindirlere doğru hareket eder
 */
public final class DiskSchedulingAlgorithms {

    public static final String[] NAMES = {"FCFS", "SSTF", "SCAN", "C-SCAN", "LOOK", "C-LOOK"};

    private DiskSchedulingAlgorithms() {
    }

    public static ScheduleResult run(String name, List<Integer> requests, int head, int diskSize, boolean up) {
        switch (name) {
            case "FCFS":   return fcfs(requests, head);
            case "SSTF":   return sstf(requests, head);
            case "SCAN":   return scan(requests, head, diskSize, up);
            case "C-SCAN": return cscan(requests, head, diskSize, up);
            case "LOOK":   return look(requests, head, up);
            case "C-LOOK": return clook(requests, head, up);
            default: throw new IllegalArgumentException("Bilinmeyen algoritma: " + name);
        }
    }

    /** First Come First Served: İstekler geliş sırasıyla karşılanır. */
    public static ScheduleResult fcfs(List<Integer> requests, int head) {
        ScheduleResult r = new ScheduleResult("FCFS", head);
        for (int req : requests) {
            r.moveTo(req);
        }
        return r;
    }

    /** Shortest Seek Time First: Her adımda kafaya en yakın istek seçilir. */
    public static ScheduleResult sstf(List<Integer> requests, int head) {
        ScheduleResult r = new ScheduleResult("SSTF", head);
        List<Integer> pending = new ArrayList<>(requests);
        int current = head;
        while (!pending.isEmpty()) {
            int bestIndex = 0;
            for (int i = 1; i < pending.size(); i++) {
                if (Math.abs(pending.get(i) - current) < Math.abs(pending.get(bestIndex) - current)) {
                    bestIndex = i;
                }
            }
            current = pending.remove(bestIndex);
            r.moveTo(current);
        }
        return r;
    }

    /** SCAN (asansör): Kafa diskin ucuna kadar gider, sonra yön değiştirir. */
    public static ScheduleResult scan(List<Integer> requests, int head, int diskSize, boolean up) {
        ScheduleResult r = new ScheduleResult("SCAN", head);
        List<Integer> lower = lowerThan(requests, head);   // büyükten küçüğe sıralı
        List<Integer> upper = atLeast(requests, head);     // küçükten büyüğe sıralı
        if (up) {
            upper.forEach(r::moveTo);
            if (!lower.isEmpty()) {
                r.moveToEdge(diskSize - 1);
                lower.forEach(r::moveTo);
            }
        } else {
            lower.forEach(r::moveTo);
            if (!upper.isEmpty()) {
                r.moveToEdge(0);
                upper.forEach(r::moveTo);
            }
        }
        return r;
    }

    /** C-SCAN: Kafa tek yönde hizmet verir; uca ulaşınca diğer uca atlar. */
    public static ScheduleResult cscan(List<Integer> requests, int head, int diskSize, boolean up) {
        ScheduleResult r = new ScheduleResult("C-SCAN", head);
        List<Integer> lower = lowerThan(requests, head);
        List<Integer> upper = atLeast(requests, head);
        if (up) {
            upper.forEach(r::moveTo);
            if (!lower.isEmpty()) {
                r.moveToEdge(diskSize - 1);
                r.jumpTo(0);
                Collections.reverse(lower);              // küçükten büyüğe
                lower.forEach(r::moveTo);
            }
        } else {
            lower.forEach(r::moveTo);
            if (!upper.isEmpty()) {
                r.moveToEdge(0);
                r.jumpTo(diskSize - 1);
                Collections.reverse(upper);              // büyükten küçüğe
                upper.forEach(r::moveTo);
            }
        }
        return r;
    }

    /** LOOK: SCAN gibidir ama diskin ucuna değil, son isteğe kadar gider. */
    public static ScheduleResult look(List<Integer> requests, int head, boolean up) {
        ScheduleResult r = new ScheduleResult("LOOK", head);
        List<Integer> lower = lowerThan(requests, head);
        List<Integer> upper = atLeast(requests, head);
        if (up) {
            upper.forEach(r::moveTo);
            lower.forEach(r::moveTo);
        } else {
            lower.forEach(r::moveTo);
            upper.forEach(r::moveTo);
        }
        return r;
    }

    /** C-LOOK: C-SCAN gibidir ama uca gitmeden en uzaktaki isteğe atlar. */
    public static ScheduleResult clook(List<Integer> requests, int head, boolean up) {
        ScheduleResult r = new ScheduleResult("C-LOOK", head);
        List<Integer> lower = lowerThan(requests, head);
        List<Integer> upper = atLeast(requests, head);
        // Gidilen yönde hiç istek yoksa atlamaya gerek yok: kafa doğrudan geri döner.
        if (up && upper.isEmpty()) {
            lower.forEach(r::moveTo);
            return r;
        }
        if (!up && lower.isEmpty()) {
            upper.forEach(r::moveTo);
            return r;
        }
        if (up) {
            upper.forEach(r::moveTo);
            if (!lower.isEmpty()) {
                Collections.reverse(lower);              // küçükten büyüğe
                r.jumpTo(lower.get(0));
                lower.subList(1, lower.size()).forEach(r::moveTo);
            }
        } else {
            lower.forEach(r::moveTo);
            if (!upper.isEmpty()) {
                Collections.reverse(upper);              // büyükten küçüğe
                r.jumpTo(upper.get(0));
                upper.subList(1, upper.size()).forEach(r::moveTo);
            }
        }
        return r;
    }

    /** Kafadan küçük istekler, kafaya en yakından başlayarak (büyükten küçüğe). */
    private static List<Integer> lowerThan(List<Integer> requests, int head) {
        List<Integer> list = new ArrayList<>();
        for (int req : requests) {
            if (req < head) {
                list.add(req);
            }
        }
        list.sort(Collections.reverseOrder());
        return list;
    }

    /** Kafaya eşit veya büyük istekler, küçükten büyüğe. */
    private static List<Integer> atLeast(List<Integer> requests, int head) {
        List<Integer> list = new ArrayList<>();
        for (int req : requests) {
            if (req >= head) {
                list.add(req);
            }
        }
        Collections.sort(list);
        return list;
    }
}
