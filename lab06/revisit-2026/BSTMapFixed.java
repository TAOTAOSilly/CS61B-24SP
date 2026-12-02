import java.util.Iterator;
import java.util.Set;

/**
 * BSTMap 的修正版。
 * 与原版的唯一区别：
 *   1. 只有 cmp == 0 时才覆盖 value（原版把 node.value = value 写在了 if/else 外面）
 *   2. 递归直接返回子树根节点，去掉了每层都执行的 root = node
 * 其余结构、风格、方法签名保持原样。
 */
public class BSTMapFixed<K extends Comparable<K>, V> implements Map61B<K, V> {

    private class BSTNode {
        K key;
        V value;
        BSTNode left;
        BSTNode right;

        BSTNode(K k, V v) {
            this.key = k;
            this.value = v;
            left = null;
            right = null;
        }
    }

    private BSTNode root;
    private int size;

    public BSTMapFixed() {
        root = null;
        size = 0;
    }

    @Override
    public void put(K key, V value) {
        root = putHelper(root, key, value);
    }

    private BSTNode putHelper(BSTNode node, K key, V value) {
        if (node == null) {
            size++;
            return new BSTNode(key, value);
        }
        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = putHelper(node.left, key, value);
        } else if (cmp > 0) {
            node.right = putHelper(node.right, key, value);
        } else {
            node.value = value;   // 只有键相等时才覆盖
        }
        return node;
    }

    @Override
    public V get(K key) {
        BSTNode n = findHelper(root, key);
        return n == null ? null : n.value;
    }

    private BSTNode findHelper(BSTNode node, K key) {
        if (node == null) {
            return null;
        }
        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            return findHelper(node.left, key);
        } else if (cmp > 0) {
            return findHelper(node.right, key);
        }
        return node;
    }

    @Override
    public boolean containsKey(K key) {
        return findHelper(root, key) != null;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    @Override
    public Set<K> keySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Iterator<K> iterator() {
        throw new UnsupportedOperationException();
    }
}
