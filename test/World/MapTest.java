package test.World;

import org.junit.jupiter.api.Test;

import src.World.Map;
import src.World.MapReader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for {@link Map} and {@link MapReader}.
 *
 * @author memolokote
 * @version 0.1
 */
public class MapTest {

    @Test
    void getTileUsesXAsColumnAndYAsRow() {
        Map map = WorldTest.mapOf(
                "abc",
                "def"
        );

        assertEquals('a', map.getTile(0, 0));
        assertEquals('c', map.getTile(2, 0));
        assertEquals('d', map.getTile(0, 1));
        assertEquals('f', map.getTile(2, 1));
    }

    @Test
    void widthAndHeightMatchTheTiles() {
        Map map = WorldTest.mapOf(
                "#####",
                "#...#",
                "#####"
        );

        assertEquals(5, map.getWidth());
        assertEquals(3, map.getHeight());
    }

    @Test
    void mapReaderLoadsEveryLineAsARow() throws IOException {
        Path file = Files.createTempFile("map", ".txt");
        Files.writeString(file, "####\n#..#\n####\n");

        try {
            Map map = MapReader.read(file.toString());

            assertEquals(3, map.getHeight());
            assertEquals(4, map.getWidth());
            assertEquals('#', map.getTile(0, 1));
            assertEquals('.', map.getTile(1, 1));
        } finally {
            Files.deleteIfExists(file);
        }
    }

    @Test
    void mapReaderFailsWhenTheFileDoesNotExist() {
        assertThrows(IOException.class,
                () -> MapReader.read("this/file/does/not/exist.txt"));
    }
}
