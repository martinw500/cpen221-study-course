package practice.adts;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

public final class TagSet {

    // Rep invariant: tags is not null; every element is non-null, non-empty,
    //   lowercase, and equal to its own trim().
    // Abstraction function: AF(this) = the set of strings in tags.
    // Safety from rep exposure: tags is private and final, built from a copy in the
    //   constructor, and tags() returns a new list.
    private final TreeSet<String> tags;   // TreeSet: no duplicates, kept in alphabetical order

    public TagSet(List<String> tags) {
        if (tags == null) {
            throw new IllegalArgumentException("tags is null");
        }
        this.tags = new TreeSet<>();
        for (String tag : tags) {
            this.tags.add(normalize(tag));
        }
        checkRep();
    }

    private TagSet(TreeSet<String> tags, String extra) {
        this.tags = new TreeSet<>(tags);
        this.tags.add(normalize(extra));
        checkRep();
    }

    private static String normalize(String tag) {
        if (tag == null || tag.trim().isEmpty()) {
            throw new IllegalArgumentException("bad tag: " + tag);
        }
        return tag.trim().toLowerCase();
    }

    public int size() {
        return tags.size();
    }

    public boolean contains(String tag) {
        return tags.contains(tag.trim().toLowerCase());
    }

    public List<String> tags() {
        return new ArrayList<>(tags);
    }

    public TagSet with(String tag) {
        return new TagSet(tags, tag);
    }

    public void checkRep() {
        if (tags == null) {
            throw new IllegalStateException("tags is null");
        }
        for (String tag : tags) {
            if (tag == null || tag.isEmpty() || !tag.equals(tag.trim())
                    || !tag.equals(tag.toLowerCase())) {
                throw new IllegalStateException("bad tag in rep: " + tag);
            }
        }
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TagSet)) {
            return false;   // TagSet is final, so instanceof cannot match a subclass
        }
        return tags.equals(((TagSet) other).tags);
    }

    @Override
    public int hashCode() {
        return tags.hashCode();
    }
}
