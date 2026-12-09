package practice.exam.category;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class CategoryGradeTest {
    static Category c(String name, int items, Category... subs) {
        return new Category(name, items, List.of(subs));
    }

    //  Shop 1
    //  +-- Home 0
    //  |   +-- Lamps 6
    //  +-- Toys 2
    //  |   +-- Games 0
    //  |   |   +-- Cards 3
    //  |   |   +-- Sale 9
    //  |   +-- Kites 4
    //  +-- Sale 7            (a second "Sale", later in search order)
    //  +-- Books 0
    //      +-- Kids 5
    //          +-- Comics 8
    //              +-- Manga 10
    static final Category GAMES = c("Games", 0, c("Cards", 3), c("Sale", 9));
    static final Category SHOP = c("Shop", 1,
            c("Home", 0, c("Lamps", 6)),
            c("Toys", 2, GAMES, c("Kites", 4)),
            c("Sale", 7),
            c("Books", 0, c("Kids", 5, c("Comics", 8, c("Manga", 10)))));

    // ---- total ----

    @Test
    void totalOfOneCategory() {
        assertEquals(0, c("Empty", 0).total());
        assertEquals(12, c("Lone", 12).total());
    }

    @Test
    void totalAddsEveryLevel() {
        assertEquals(55, SHOP.total());
        assertEquals(12, GAMES.total());
    }

    // ---- depth ----

    @Test
    void depthOfOneCategory() {
        assertEquals(1, c("Lone", 3).depth());
    }

    @Test
    void depthFollowsTheLongestPath() {
        assertEquals(5, SHOP.depth(), "Shop, Books, Kids, Comics, Manga: under the LAST subcategory");
        assertEquals(3, c("A", 0, c("B", 0, c("C", 0)), c("D", 0)).depth(), "under the first subcategory");
    }

    // ---- find ----

    @Test
    void findThisCategoryAndMissing() {
        assertSame(SHOP, SHOP.find("Shop").orElseThrow());
        assertTrue(SHOP.find("Garden").isEmpty());
        assertTrue(SHOP.find("shop").isEmpty(), "names are compared exactly");
    }

    @Test
    void findDeepDown() {
        assertEquals(10, SHOP.find("Manga").orElseThrow().items());
        assertSame(GAMES, SHOP.find("Games").orElseThrow());
    }

    @Test
    void findReturnsTheFirstInSearchOrder() {
        assertEquals(9, SHOP.find("Sale").orElseThrow().items(),
                "the Sale under Toys/Games comes before the Sale directly under Shop in search order");
    }

    // ---- leaves ----

    @Test
    void leavesOfOneCategory() {
        assertEquals(List.of("Lone"), c("Lone", 3).leaves());
    }

    @Test
    void leavesLeftToRight() {
        assertEquals(List.of("Lamps", "Cards", "Sale", "Kites", "Sale", "Manga"), SHOP.leaves());
        assertEquals(List.of("Cards", "Sale"), GAMES.leaves());
    }

    @Test
    void leavesIsANewList() {
        List<String> first = SHOP.leaves();
        first.add("Intruder");
        assertEquals(6, SHOP.leaves().size(), "changing the returned list does not change the next answer");
    }

    // ---- pathTo ----

    @Test
    void pathToSelfAndMissing() {
        assertEquals(List.of("Shop"), SHOP.pathTo("Shop"));
        assertEquals(List.of(), SHOP.pathTo("Garden"));
        assertEquals(List.of("Lone"), c("Lone", 1).pathTo("Lone"));
        assertEquals(List.of(), c("Lone", 1).pathTo("Other"));
    }

    @Test
    void pathToDeepInTheLastBranch() {
        assertEquals(List.of("Shop", "Books", "Kids", "Comics", "Manga"), SHOP.pathTo("Manga"));
        assertEquals(List.of("Shop", "Home", "Lamps"), SHOP.pathTo("Lamps"));
    }

    @Test
    void pathToTheFirstMatch() {
        assertEquals(List.of("Shop", "Toys", "Games", "Sale"), SHOP.pathTo("Sale"));
    }

    @Test
    void pathToIsANewListEachTime() {
        List<String> p = SHOP.pathTo("Kites");
        p.add("Intruder");
        assertEquals(List.of("Shop", "Toys", "Kites"), SHOP.pathTo("Kites"));
    }
}
