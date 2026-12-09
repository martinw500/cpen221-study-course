package practice.exam.strbst;

/** A tree with a value and two subtrees, left and right. */
public final class BstNode implements StrBst {
    private final String value;
    private final StrBst left;
    private final StrBst right;
    private final int size;

    public BstNode(String value, StrBst left, StrBst right) {
        this.value = value;
        this.left = left;
        this.right = right;
        this.size = 1 + left.size() + right.size();
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public StrBst insert(String s) {
        int c = s.compareTo(value);
        if (c < 0) {
            return new BstNode(value, left.insert(s), right);   // rebuild only the path down
        }
        if (c > 0) {
            return new BstNode(value, left, right.insert(s));
        }
        return this;                      // already here: nothing changes
    }

    @Override
    public boolean contains(String s) {
        int c = s.compareTo(value);
        if (c == 0) {
            return true;
        }
        return c < 0 ? left.contains(s) : right.contains(s);   // one side only
    }

    @Override
    public int height() {
        return 1 + Math.max(left.height(), right.height());
    }

    @Override
    public int countInRange(String lo, String hi) {
        int count = 0;
        if (lo.compareTo(value) < 0) {
            count += left.countInRange(lo, hi);    // the left can only help if lo is below value
        }
        if (lo.compareTo(value) <= 0 && value.compareTo(hi) <= 0) {
            count++;
        }
        if (value.compareTo(hi) < 0) {
            count += right.countInRange(lo, hi);   // the right can only help if hi is above value
        }
        return count;
    }

    @Override
    public String kthSmallest(int k) {
        int before = left.size();         // this many values are smaller than value
        if (k <= before) {
            return left.kthSmallest(k);
        }
        if (k == before + 1) {
            return value;
        }
        return right.kthSmallest(k - before - 1);
    }

    @Override
    public boolean isBalanced() {
        return Math.abs(left.height() - right.height()) <= 1 && left.isBalanced() && right.isBalanced();
    }

    /** (value left right). Example: (kiwi (fig . .) .) */
    @Override
    public String toString() {
        return "(" + value + " " + left + " " + right + ")";
    }
}
