package practice.recursion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class ItemSmokeTest {
    //  home
    //  +-- notes.txt 40
    //  +-- cpen221
    //  |   +-- lab1.java 300
    //  |   +-- mp1
    //  |       +-- Main.java 900
    //  +-- photo.jpg 2000
    static final Item MP1 = new Folder("mp1", List.of(new Doc("Main.java", 900)));
    static final Item CPEN = new Folder("cpen221", List.of(new Doc("lab1.java", 300), MP1));
    static final Item HOME = new Folder("home", List.of(new Doc("notes.txt", 40), CPEN, new Doc("photo.jpg", 2000)));

    @Test
    void totalSizeAddsEveryDoc() {
        assertEquals(3240, HOME.totalSize(), "40 + 300 + 900 + 2000");
        assertEquals(1200, CPEN.totalSize());
    }

    @Test
    void pathToMain() {
        assertEquals(List.of("home", "cpen221", "mp1", "Main.java"), HOME.pathTo("Main.java"));
    }

    @Test
    void exampleNamesAreUnique() {
        assertTrue(HOME.namesUnique());
    }
}
