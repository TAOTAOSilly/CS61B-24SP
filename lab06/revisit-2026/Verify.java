import java.util.*;

/**
 * 正确性校验：拿原版 BSTMap、修正版 BSTMapFixed 与 HashMap 对拍。
 * 只打印 PASS/FAIL，不做断言中断，方便一次看全。
 */
public class Verify {

    static int pass = 0, fail = 0;

    static void check(String name, boolean ok, String detail) {
        if (ok) { pass++; System.out.printf("  [PASS] %s%n", name); }
        else    { fail++; System.out.printf("  [FAIL] %s  -> %s%n", name, detail); }
    }

    /** CS61B 自带的 treeTest 场景：不同键配不同 value。 */
    static void treeTest(Map61B<String, String> b, String label) {
        b.put("d", "parmesan");
        b.put("a", "mozzarella");
        b.put("c", "swiss");
        b.put("b", "pepper jack");
        b.put("e", "gouda");
        check(label + " size==5", b.size() == 5, "size=" + b.size());
        check(label + " get(d)=parmesan", "parmesan".equals(b.get("d")), "实际=" + b.get("d"));
        check(label + " get(a)=mozzarella", "mozzarella".equals(b.get("a")), "实际=" + b.get("a"));
        check(label + " get(c)=swiss", "swiss".equals(b.get("c")), "实际=" + b.get("c"));
        check(label + " get(b)=pepper jack", "pepper jack".equals(b.get("b")), "实际=" + b.get("b"));
        check(label + " get(e)=gouda", "gouda".equals(b.get("e")), "实际=" + b.get("e"));
        b.put("b", "provolone");
        check(label + " 覆盖后 size 仍为 5", b.size() == 5, "size=" + b.size());
        check(label + " 覆盖后 get(b)=provolone", "provolone".equals(b.get("b")), "实际=" + b.get("b"));
    }

    /** 差分测试：2 万个随机键值，逐个与 HashMap 对照。 */
    static void diffTest(Map61B<String, Integer> b, String label) {
        HashMap<String, Integer> ref = new HashMap<>();
        Random r = new Random(42);
        int bad = 0;
        String firstBad = "";
        for (int i = 0; i < 20000; i++) {
            String k = "k" + r.nextInt(8000);
            int v = r.nextInt(100000);
            b.put(k, v);
            ref.put(k, v);
        }
        if (b.size() != ref.size()) { bad++; firstBad = "size " + b.size() + " vs " + ref.size(); }
        for (String k : ref.keySet()) {
            Integer got = b.get(k);
            Integer want = ref.get(k);
            if (!Objects.equals(got, want)) {
                if (bad == 0) firstBad = "key=" + k + " got=" + got + " want=" + want;
                bad++;
            }
        }
        check(label + " 2万次随机 put/get 与 HashMap 一致", bad == 0,
                bad + " 处不一致，首个: " + firstBad);
    }

    public static void main(String[] args) {
        System.out.println("== 原版 BSTMap ==");
        treeTest(new BSTMap<>(), "原始");
        diffTest(new BSTMap<>(), "原始");

        System.out.println("\n== 修正版 BSTMapFixed ==");
        treeTest(new BSTMapFixed<>(), "修正");
        diffTest(new BSTMapFixed<>(), "修正");

        System.out.printf("%n合计: PASS=%d  FAIL=%d%n", pass, fail);
    }
}
