package practice.recursion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class ItemGradeTest {
    static final Item HOME = ItemSmokeTest.HOME;

    @Test
    void emptyFolderAndLoneDoc() {
        Item empty = new Folder("empty", List.of());
        assertEquals(0, empty.totalSize());
        assertEquals(List.of("empty"), empty.pathTo("empty"), "the path to yourself is just you");
        assertEquals(List.of(), empty.pathTo("x"));
        assertTrue(empty.namesUnique());
        Item doc = new Doc("a.txt", 7);
        assertEquals(7, doc.totalSize());
        assertEquals(List.of("a.txt"), doc.pathTo("a.txt"));
        assertEquals(List.of(), doc.pathTo("b.txt"));
        assertTrue(doc.namesUnique());
    }

    @Test
    void pathEdges() {
        assertEquals(List.of("home"), HOME.pathTo("home"), "the root itself");
        assertEquals(List.of("home", "photo.jpg"), HOME.pathTo("photo.jpg"), "found in the last child");
        assertEquals(List.of("home", "cpen221", "mp1"), HOME.pathTo("mp1"), "a folder can be the target");
        assertEquals(List.of(), HOME.pathTo("missing.txt"), "not found: empty list, not null");
    }

    @Test
    void duplicateInsideOneFolder() {
        Item f = new Folder("f", List.of(new Doc("x", 1), new Doc("x", 2)));
        assertFalse(f.namesUnique());
    }

    @Test
    void duplicateAcrossTwoBranches() {
        Item a = new Folder("a", List.of(new Doc("readme", 1)));
        Item b = new Folder("b", List.of(new Doc("readme", 1)));
        Item root = new Folder("root", List.of(a, b));
        assertTrue(a.namesUnique() && b.namesUnique(), "each child is fine on its own");
        assertFalse(root.namesUnique(), "the rule is global: readme appears twice under root");
    }

    @Test
    void rootNameRepeatedDeepDown() {
        Item root = new Folder("src", List.of(new Folder("main", List.of(new Folder("src", List.of())))));
        assertFalse(root.namesUnique(), "the root's own name counts");
    }

    @Test
    void sizesAddUpPastIntRange() {
        Item big = new Folder("big", List.of(new Doc("a", 3_000_000_000L), new Doc("b", 3_000_000_000L)));
        assertEquals(6_000_000_000L, big.totalSize(), "use long, not int");
    }
}
