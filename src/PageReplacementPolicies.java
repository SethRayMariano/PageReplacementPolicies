import java.util.*;

public class PageReplacementPolicies {

    public static void main(String[] args) {
        int frameSize;
        int[] fifo = new int[2];
        int[] lru = new int[2];
        int[] optimal = new int[2];
        Map<Integer, int[]> fifoResults = new HashMap<>();
        Map<Integer, int[]> lruResults = new HashMap<>();
        Map<Integer, int[]> optimalResults = new HashMap<>();
        int[] referenceString = referenceString(15, 20, 0, 6);
        System.out.println("Reference String: " + Arrays.toString(referenceString));

        for (int i = 3; i <= 5; i++) {
            frameSize = i;
            System.out.println("\nFrame Size: " + frameSize);
            System.out.println(
                    "------------------------------------------------------------------------------------------------------------");
            System.out.printf("%-15s %-13s %-11s %-15s %-15s%n", "Algorithm", "Page Faults", "Page Hits",
                    "Failure Rate", "Success Rate");

            fifo = fifo(referenceString, frameSize);
            lru = lru(referenceString, frameSize);
            optimal = optimal(referenceString, frameSize);
            fifoResults.put(frameSize, fifo);
            lruResults.put(frameSize, lru);
            optimalResults.put(frameSize, optimal);

            stats("FIFO", fifo, referenceString.length);
            stats("LRU", lru, referenceString.length);
            stats("Optimal", optimal, referenceString.length);
        }

        System.out.println(
                "------------------------------------------------------------------------------------------------------------");
        System.out.println("Summary:");
        for (int i = 3; i <= 5; i++) {
            frameSize = i;
            int[] f = fifoResults.get(frameSize);
            int[] l = lruResults.get(frameSize);
            int[] o = optimalResults.get(frameSize);

            double fSuccess = (f[1] * 100.0) / referenceString.length;
            double lSuccess = (l[1] * 100.0) / referenceString.length;
            double oSuccess = (o[1] * 100.0) / referenceString.length;

            // Find best and worst based on success rate
            double max = Math.max(fSuccess, Math.max(lSuccess, oSuccess));
            double min = Math.min(fSuccess, Math.min(lSuccess, oSuccess));

            System.out.printf("Frame Size %d: ", frameSize);

            if (fSuccess == max)
                System.out.printf("BEST  -> FIFO    (%.1f%%) Success Rate%n", fSuccess);
            else if (lSuccess == max)
                System.out.printf("BEST  -> LRU     (%.1f%%) Success Rate%n", lSuccess);
            else if (oSuccess == max)
                System.out.printf("BEST  -> Optimal (%.1f%%) Success Rate%n", oSuccess);

            System.out.print("              ");
            if (fSuccess == min)
                System.out.printf("WORST -> FIFO    (%.1f%%) Success Rate%n", fSuccess);
            else if (lSuccess == min)
                System.out.printf("WORST -> LRU     (%.1f%%) Success Rate%n", lSuccess);
            else if (oSuccess == min)
                System.out.printf("WORST -> Optimal (%.1f%%) Success Rate%n", oSuccess);
        }
        System.out.println(
                "------------------------------------------------------------------------------------------------------------");
    }

    // Function that counts the hits and faults of each algorithm and prints the name, faults, hits, failure rate and success rate.
    private static void stats(String name, int[] result, int totalRefs) {
        int faults = result[0];
        int hits = result[1];
        double failureRate = (faults * 100.0) / totalRefs;
        double successRate = (hits * 100.0) / totalRefs;

        System.out.printf("%-15s %-13d %-11d %-15s %-15s%n", name, faults, hits, String.format("%.2f%%", failureRate),
                String.format("%.2f%%", successRate));
    }

    // A function that generates a random reference string of both array length and number of pages within specified ranges.
    public static int[] referenceString(int minLength, int maxLength, int minPage, int maxPage) {
        Random rand = new Random();
        int length = rand.nextInt(maxLength - minLength + 1) + minLength;
        int[] refString = new int[length];
        for (int i = 0; i < length; i++) {
            refString[i] = rand.nextInt(maxPage - minPage + 1) + minPage;
        }
        return refString;
    }

    // A FIFO algorithm that takes a reference string and frame size and use it to return a number of page faults and hits.
    public static int[] fifo(int[] ref, int frameSize) {
        Set<Integer> frames = new HashSet<>();
        Queue<Integer> queue = new LinkedList<>();

        int faults = 0, hits = 0;

        for (int page : ref) {
            if (frames.contains(page)) {
                hits++;
            } else {
                faults++;
                if (frames.size() == frameSize) {
                    int removed = queue.poll();
                    frames.remove(removed);
                }
                frames.add(page);
                queue.add(page);
            }
        }

        return new int[] { faults, hits };
    }

    // A LRU algorithm that takes a reference string and frame size and use it to return a number of page faults and hits.
    public static int[] lru(int[] ref, int frameSize) {
        Set<Integer> frames = new HashSet<>();
        Map<Integer, Integer> recentUse = new HashMap<>();

        int faults = 0, hits = 0;

        for (int i = 0; i < ref.length; i++) {
            int page = ref[i];

            if (frames.contains(page)) {
                hits++;
            } else {
                faults++;
                if (frames.size() == frameSize) {
                    // Code that find least recently used page.
                    int lruPage = -1, lruTime = Integer.MAX_VALUE;
                    for (int p : frames) {
                        int lastUsed = recentUse.getOrDefault(p, -1);
                        if (lastUsed < lruTime) {
                            lruTime = lastUsed;
                            lruPage = p;
                        }
                    }
                    frames.remove(lruPage);
                }
                frames.add(page);
            }
            recentUse.put(page, i);
        }

        return new int[] { faults, hits };
    }

    // An Optimal algorithm that takes a reference string and frame size and use it to return a number of page faults and hits.
    public static int[] optimal(int[] ref, int frameSize) {
        Set<Integer> frames = new HashSet<>();
        int faults = 0, hits = 0;

        for (int i = 0; i < ref.length; i++) {
            int page = ref[i];

            if (frames.contains(page)) {
                hits++;
            } else {
                faults++;
                if (frames.size() == frameSize) {
                    int pageToRemove = -1;
                    int farthest = i;

                    for (int p : frames) {
                        int j;
                        for (j = i + 1; j < ref.length; j++) {
                            if (ref[j] == p)
                                break;
                        }
                        if (j > farthest) {
                            farthest = j;
                            pageToRemove = p;
                        }
                    }

                    frames.remove(pageToRemove);
                }
                frames.add(page);
            }
        }

        return new int[] { faults, hits };
    }
}
