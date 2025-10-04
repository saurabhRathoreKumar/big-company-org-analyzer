package com.bigcompany.util;

import com.bigcompany.exception.InvalidSalaryException;
import com.bigcompany.exception.NotSufficientDataException;
import com.bigcompany.model.Employee;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CsvFileReaderTest {

    @Test
    void testReadValidCsv() throws Exception {
        String csv = "Id,firstName,lastName,salary,managerId\n" +
                "1,Alice,Smith,90000,\n" +
                "2,Bob,Johnson,40000,1\n";
        String fileName = "test_employees.csv";
        writeResourceFile(fileName, csv);

        Map<String, Employee> map = CsvFileReader.read(fileName);
        assertEquals(2, map.size());
        assertEquals("Alice", map.get("1").getFirstName());
        assertEquals("Bob", map.get("2").getFirstName());
        assertEquals("1", map.get("2").getManagerId());
    }

    @Test
    void testReadSkipsHeader() throws Exception {
        String csv = "Id,firstName,lastName,salary,managerId\n2,Bob,Johnson,40000,1";
        String fileName = "test_header.csv";
        writeResourceFile(fileName, csv);

        Map<String, Employee> map = CsvFileReader.read(fileName);
        assertEquals(1, map.size());
        assertEquals("Bob", map.get("2").getFirstName());
    }

    @Test
    void testReadEmptyFile() throws Exception {
        String fileName = "empty.csv";
        writeResourceFile(fileName, "");
        Map<String, Employee> map = CsvFileReader.read(fileName);
        assertTrue(map.isEmpty());
    }

    @Test
    void testInvalidSalaryThrows() throws Exception {
        String csv = "1,Alice,Smith,notanumber,";
        String fileName = "invalid_salary.csv";
        writeResourceFile(fileName, csv);

        assertThrows(InvalidSalaryException.class, () -> CsvFileReader.read(fileName));
    }

    @Test
    void testNotSufficientDataThrows() throws Exception {
        String csv = "1,Alice";
        String fileName = "insufficient.csv";
        writeResourceFile(fileName, csv);

        assertThrows(NotSufficientDataException.class, () -> CsvFileReader.read(fileName));
    }

    @Test
    void testFileNotFoundThrows() {
        assertThrows(FileNotFoundException.class, () -> CsvFileReader.read("no_such_file.csv"));
    }

    // Helper to write test resource files to classpath
    private void writeResourceFile(String fileName, String content) throws IOException {
        File file = new File(getClass().getClassLoader().getResource("").getPath(), fileName);
        try (FileWriter fw = new FileWriter(file)) {
            fw.write(content);
        }
    }
}
