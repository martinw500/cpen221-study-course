package practice.streams;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class PredictSmokeTest {
    private static final List<String> WORDS = List.of("red", "blue", "red", "green", "gold");

    @Test
    void predictionIsWrittenOut() throws Exception {
        String src = Files.readString(Path.of("src/main/java/practice/streams/Predict.java"));
        assertFalse(src.contains(".stream("), "type the value you predict; do not compute it");
    }

    @Test
    void filterThenLimit() {
        String truth = String.join(",", WORDS.stream().filter(w -> w.length() > 3).limit(2).toList());
        assertEquals(truth, Predict.filterThenLimit());
    }

    @Test
    void limitThenFilter() {
        String truth = String.join(",", WORDS.stream().limit(2).filter(w -> w.length() > 3).toList());
        assertEquals(truth, Predict.limitThenFilter());
    }

    @Test
    void distinctWords() {
        String truth = String.join(",", WORDS.stream().distinct().toList());
        assertEquals(truth, Predict.distinctWords());
    }

    @Test
    void sumOfLongWordLengths() {
        int truth = WORDS.stream().map(String::length).filter(len -> len > 3).reduce(0, Integer::sum);
        assertEquals(Integer.toString(truth), Predict.sumOfLongWordLengths());
    }

    @Test
    void countRed() {
        long truth = WORDS.stream().filter(w -> w.equals("red")).count();
        assertEquals(Long.toString(truth), Predict.countRed());
    }

    @Test
    void firstSorted() {
        String truth = WORDS.stream().sorted().findFirst().orElse("empty");
        assertEquals(truth, Predict.firstSorted());
    }

    @Test
    void maxWhenNoneMatch() {
        String truth = WORDS.stream()
                .filter(w -> w.length() > 10)
                .max(Comparator.naturalOrder())
                .orElse("empty");
        assertEquals(truth, Predict.maxWhenNoneMatch());
    }
}
