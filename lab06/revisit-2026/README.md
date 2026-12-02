# lab06 · BSTMap：一次迟到的验收

> finished BSTMap, more efficient than the built-in treeMap and HashMap.
>
> —— commit `c746ac0`，2025-08-04 12:21

2026-12-02，一年零四个月之后，把这棵 BST 翻出来重新验了一遍。

---

## 一、那个 bug

`putHelper` 把 `node.value = value` 写在了 `if / else` **外面**，导致递归回溯时，路径上每一个祖先节点的值都被覆盖一遍。

```java
private BSTNode putHelper(BSTNode node, K key, V value){
    if (node == null) {
        size ++;
        node = new BSTNode(key, value);
    } else {
        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = putHelper(node.left, key, value);
        } else if (cmp > 0) {
            node.right = putHelper(node.right, key, value);
        }
        node.value = value;      // ← 无条件执行
    }
    return root;
}
```

后果：`put("d", "parmesan")` 之后再 `put("a", "mozzarella")`，`get("d")` 会返回 `"mozzarella"`。

修正只需把它挪进 `cmp == 0` 的分支：

```java
if (cmp < 0)      node.left  = putHelper(node.left,  key, value);
else if (cmp > 0) node.right = putHelper(node.right, key, value);
else              node.value = value;   // 只有键相等才覆盖
```

当年没发现，是因为 CS61B 的 `sanityClearTest` 每插一个只检查刚插的那个键，`sanitySizeTest` 的 value 全填 `1`——而唯一能抓住它的 `treeTest` 恰好没跑。`InsertRandomSpeedTest` 只测时间，不校验返回值。

## 二、正确性

| 检查项 | 原版 | 修正版 |
| --- | --- | --- |
| CS61B `treeTest` 场景（5 个键配不同值） | FAIL：d、a、c 被覆盖 | PASS |
| 2 万次随机 put/get 与 `HashMap` 对拍 | FAIL：3922 处不一致 | PASS |
| 重复键覆盖、size 计数 | PASS | PASS |

## 三、速度：20 万随机键

| 实现 | put | get |
| --- | ---: | ---: |
| 原版 `BSTMap` | 157 ms | 123 ms |
| 修正版 `BSTMapFixed` | 140 ms | 122 ms |
| `java.util.TreeMap` | 124 ms | 100 ms |
| `java.util.HashMap` | 25 ms | 3 ms |

3 个独立 JVM 进程，各取 7 轮中位数，再取中位数。10 字符随机小写串，JDK 17.0.11。

> 注意：把四个实现放在**同一个 JVM** 里连续测，JIT 会把调用点变成多态，结论会翻转——第一次这样跑时 `BSTMap` 看起来比 `TreeMap` 还快。分开进程才是真相。

## 四、有序插入

| 递增值数量 | 原版 put / get | 修正版 put / get | `TreeMap` |
| --- | ---: | ---: | ---: |
| 5,000 | 152 / 108 ms | 143 / 111 ms | 4 / 2 ms |
| 10,000 | 807 / 556 ms | 715 / 582 ms | 5 / 2 ms |
| 20,000 | StackOverflowError | StackOverflowError | 25 / 14 ms |

不平衡的 BST 遇到顺序键会退化成链表，递归深度等于节点数。lab07 的红黑树才是解决这一段的那一课。

## 五、结论

- 相对 `ULLMap` 那个无序链表，确实快约 **50 倍**（5000 键：50 ms → 1 ms），从 O(n) 到 O(log n)。
- 相对 `TreeMap` 慢 **13% / 22%**，相对 `HashMap` 慢 **5.6 倍 / 40 倍**。
- 当年为什么会觉得更快：原版测试用 `%.2f` 只打印到百分之一秒，N 小时四个实现都是 `0.00 sec`；而且它把链表排在第一个，反差全被那 0.13 秒放大。

## 六、怎么复现

```bash
cd lab06/revisit-2026

javac -encoding UTF-8 -d out \
  BSTMapFixed.java Verify.java Bench3.java \
  ../src/BSTMap.java ../src/Map61B.java ../src/ULLMap.java

java -cp out Verify
java -cp out Bench3 fixed 200000 random 7
java -cp out Bench3 orig  10000 sorted 3
```

`BSTMap验收报告.html` 是这一整套数据、源码和当年时间线的可视化版本，浏览器直接打开即可。

---

原始文件未作任何修改。
