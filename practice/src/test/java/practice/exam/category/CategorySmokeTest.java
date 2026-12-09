package practice.exam.category;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class CategorySmokeTest {
    //  Food 2
    //  +-- Drinks 0
    //  |   +-- Tea 4
    //  |   +-- Juice 3
    //  +-- Snacks 5
    static final Category DRINKS = new Category("Drinks", 0, List.of(new Category("Tea", 4, List.of()), new Category("Juice", 3, List.of())));
    static final Category FOOD = new Category("Food", 2, List.of(DRINKS, new Category("Snacks", 5, List.of())));

    @Test
    void total() {
        assertEquals(14, FOOD.total());
    }

    @Test
    void depth() {
        assertEquals(3, FOOD.depth());
    }

    @Test
    void find() {
        assertEquals(4, FOOD.find("Tea").orElseThrow().items());
        assertTrue(FOOD.find("Bread").isEmpty());
    }

    @Test
    void leaves() {
        assertEquals(List.of("Tea", "Juice", "Snacks"), FOOD.leaves());
    }

    @Test
    void pathTo() {
        assertEquals(List.of("Food", "Drinks", "Juice"), FOOD.pathTo("Juice"));
        assertEquals(List.of(), DRINKS.pathTo("Snacks"));
    }
}
