import java.util.*;

/** 单一实现、独立 JVM。用法: java Bench3 <orig|fixed|tree|hash> <N> [random|sorted] [rounds] */
public class Bench3 {

    static class JavaMapAdapter implements Map61B<String, Integer> {
        private final java.util.Map<String, Integer> m;
        JavaMapAdapter(java.util.Map<String, Integer> m) { this.m = m; }
        public void put(String k, Integer v) { m.put(k, v); }
        public Integer get(String k) { return m.get(k); }
        public boolean containsKey(String k) { return m.containsKey(k); }
        public int size() { return m.size(); }
        public void clear() { m.clear(); }
        public Set<String> keySet() { return m.keySet(); }
        public Integer remove(String k) { return m.remove(k); }
        public Iterator<String> iterator() { return m.keySet().iterator(); }
    }

    static String[] randomKeys(int n, int len, long seed) {
        Random r = new Random(seed);
        String[] a = new String[n];
        char[] c = new char[len];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < len; j++) c[j] = (char) ('a' + r.nextInt(26));
            a[i] = new String(c);
        }
        return a;
    }

    static String[] sortedKeys(int n) {
        String[] a = new String[n];
        for (int i = 0; i < n; i++) a[i] = String.format("k%07d", i);
        return a;
    }

    static long putMs(Map61B<String, Integer> m, String[] keys) {
        long t = System.nanoTime();
        for (int i = 0; i < keys.length; i++) m.put(keys[i], i);
        return (System.nanoTime() - t) / 1_000_000L;
    }

    static long getMs(Map61B<String, Integer> m, String[] keys) {
        long t = System.nanoTime();
        long sink = 0;
        for (int i = 0; i < keys.length; i++) if (m.get(keys[i]) != null) sink++;
        long d = System.nanoTime() - t;
        if (sink == -1) System.out.print("");
        return d / 1_000_000L;
    }

    public static void main(String[] args) {
        String which = args[0];
        int n = Integer.parseInt(args[1]);
        String mode = args.length > 2 ? args[2] : "random";
        int rounds = args.length > 3 ? Integer.parseInt(args[3]) : 7;

        String[] keys = mode.equals("sorted") ? sortedKeys(n) : randomKeys(n, 10, 20250804L);
        String[] warm = randomKeys(Math.max(1000, n / 10), 10, 99L);

        for (int i = 0; i < 3; i++) {
            Map61B<String, Integer> w = make(which);
            putMs(w, warm);
            getMs(w, warm);
        }

        long[] p = new long[rounds];
        long[] g = new long[rounds];
        for (int r = 0; r < rounds; r++) {
            Map61B<String, Integer> m = make(which);
            try {
                p[r] = putMs(m, keys);
                g[r] = getMs(m, keys);
            } catch (Throwable e) {
                System.out.println(which + " StackOverflowError");
                return;
            }
        }
        Arrays.sort(p);
        Arrays.sort(g);
        System.out.println(which + " put=" + p[rounds / 2] + " get=" + g[rounds / 2]);
    }

    static Map61B<String, Integer> make(String which) {
        switch (which) {
            case "orig":  return new BSTMap<>();
            case "fixed": return new BSTMapFixed<>();
            case "tree":  return new JavaMapAdapter(new TreeMap<>());
            case "hash":  return new JavaMapAdapter(new HashMap<>());
            default: throw new IllegalArgumentException(which);
        }
    }
}
