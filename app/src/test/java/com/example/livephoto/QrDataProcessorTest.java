// Файл: app/src/test/java/com/example/livephoto/QrDataProcessorTest.java
package com.example.livephoto;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Юнит-тесты для класса QrDataProcessor.
 * Эти тесты проверяют логику обработки данных из QR-кода в изоляции.
 */
public class QrDataProcessorTest {

    private QrDataProcessor processor;

    @Before
    public void setUp() {
        // Выполняется перед каждым тестом
        processor = new QrDataProcessor();
    }

    @Test
    public void process_withValidPath_returnsTrimmedPath() {
        String input = " /internal/storage/video1.mp4 ";
        String expected = "/internal/storage/video1.mp4";
        String actual = processor.process(input);
        assertEquals("Процессор должен удалять пробелы в начале и в конце", expected, actual);
    }

    @Test
    public void process_withCleanPath_returnsSamePath() {
        String input = "path/to/video.mp4";
        String expected = "path/to/video.mp4";
        String actual = processor.process(input);
        assertEquals("Процессор не должен изменять корректный путь", expected, actual);
    }

    @Test
    public void process_withNullInput_returnsNull() {
        String actual = processor.process(null);
        assertNull("Процессор должен возвращать null для null-ввода", actual);
    }

    @Test
    public void process_withEmptyInput_returnsNull() {
        String actual = processor.process("");
        assertNull("Процессор должен возвращать null для пустой строки", actual);
    }

    @Test
    public void process_withWhitespaceInput_returnsNull() {
        String actual = processor.process("   ");
        assertNull("Процессор должен возвращать null для строки из пробелов", actual);
    }
}