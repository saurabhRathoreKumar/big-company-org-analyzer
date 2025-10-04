package com.bigcompany.util;

import com.bigcompany.exception.InvalidSalaryException;
import com.bigcompany.exception.NotSufficientDataException;
import com.bigcompany.model.Employee;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import static com.bigcompany.constant.AppCommonConstants.RESOURCE_NOT_FOUND;

public class CsvFileReader {

    private static final Logger logger = LoggerFactory.getLogger(CsvFileReader.class);

    /**
     * Reads the CSV file from the given file path and returns a map of Employee objects.
     * The key is the employee ID, and the value is the corresponding Employee object.
     *
     * @param filePath The path to the CSV file.
     * @return A map of Employee objects.
     * @throws FileNotFoundException If the file is not found at the specified path.
     */
    public static Map<String, Employee> read(String filePath) throws FileNotFoundException {

        InputStream fileInputStream = CsvFileReader.class.getClassLoader().getResourceAsStream(filePath);

        if (Objects.isNull(fileInputStream)) {
            logger.info("File not found: {}", filePath);
            throw new FileNotFoundException(RESOURCE_NOT_FOUND);
        }
        logger.info("Reading CSV file from: {}", filePath);

        Map<String, Employee> employeeMap = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(fileInputStream))) {
            employeeMap = getEmployeeMap(reader);
        } catch (IOException e) {
            logger.info("Error reading CSV: {}", e.getMessage());
        }
        return employeeMap;
    }

    /**
     * Reads employee data from a BufferedReader and returns a map of Employee objects.
     * The key is the employee ID, and the value is the corresponding Employee object.
     *
     * @param bufferedReader The BufferedReader to read employee data from.
     * @return A map of Employee objects.
     * @throws IOException If an I/O error occurs while reading the data.
     * @throws InvalidSalaryException If the salary is not in a valid number format.
     */
    private static Map<String, Employee> getEmployeeMap(BufferedReader bufferedReader) throws IOException, InvalidSalaryException {

        Map<String, Employee> employeeMap = new HashMap<>();

        String line = bufferedReader.readLine();

        if(line == null || line.isEmpty()) {
            logger.info("CSV file is empty.");
            return employeeMap;
        }

        if(line.contains("Id") || line.contains("firstName") || line.contains("lastName")
                || line.contains("managerId") || line.contains("salary")) {
            logger.info("Skipping header line: {}", line);
            line = bufferedReader.readLine();
        }
        while (line != null && !line.isEmpty()) {
            Employee emp = extractEmployeeData(line);
            employeeMap.put(emp.getId(), emp);
            line = bufferedReader.readLine();
        }

        // Link subordinates
        for (Employee e : employeeMap.values()) {
            if (e.getManagerId() != null && employeeMap.containsKey(e.getManagerId())) {
                employeeMap.get(e.getManagerId()).getSubordinates().add(e);
            }
        }

        return employeeMap;
    }

    /**
     * Extracts employee data from a CSV line and returns an Employee object.
     *
     * @param line The CSV line containing employee data.
     * @return An Employee object with the extracted data.
     * @throws NotSufficientDataException If the line does not contain sufficient data.
     * @throws InvalidSalaryException If the salary is not in a valid number format.
     */
    private static Employee extractEmployeeData(String line) throws InvalidSalaryException {
        String[] employeeInfos = line.split("\\s*,\\s*");
        if (employeeInfos.length < 4) {
            logger.info("Not sufficient data in line: {}", line);
            throw new NotSufficientDataException("Exception: Not sufficient data in line " + line);
        }
        String id = employeeInfos[0].trim();
        String firstName = employeeInfos[1].trim();
        String lastName = employeeInfos[2].trim();
        double salary;
        try {
            salary = Double.parseDouble(employeeInfos[3]);
        } catch (NumberFormatException ex) {
            logger.info("Invalid salary format in line: {}", line);
            throw new InvalidSalaryException("Exception: Salary is not in the number format" + line, ex);
        }

        String managerId = null;
        if (employeeInfos.length >= 5) {
            managerId = employeeInfos[4].trim();
        }

        return new Employee(id, firstName, lastName, managerId, salary);
    }
}
