package utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * Simple Excel helper for reading a random user row and generating a fresh 10-digit mobile number.
 */
public class ExcelUtils {

    private static final Random RANDOM = new Random();

    /**
     * Generates a fresh 10-digit mobile number starting with 9 (e.g., 9847261935).
     */
    public static String generateRandomMobileNumber() {
        long nineDigits = 100_000_000L + (long) (RANDOM.nextDouble() * 900_000_000L);
        return "9" + nineDigits;
    }

    /**
     * Reads 1 random data row (skipping header row 0) from the given Excel file and sheet.
     * Returns a map of ColumnName -> CellValue.
     */
    public static Map<String, String> getRandomRow(String filePath, String sheetName) throws IOException {
        DataFormatter formatter = new DataFormatter();

        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheet(sheetName);
            int totalDataRows = sheet.getLastRowNum(); // row 0 is header, data is rows 1..totalDataRows
            if (totalDataRows < 1) {
                throw new IllegalStateException("No data rows found in sheet: " + sheetName);
            }

            int randomRowIndex = 1 + RANDOM.nextInt(totalDataRows);
            Row headerRow = sheet.getRow(0);
            Row dataRow = sheet.getRow(randomRowIndex);

            Map<String, String> rowData = new HashMap<>();
            for (int col = 0; col < headerRow.getLastCellNum(); col++) {
                String key = formatter.formatCellValue(headerRow.getCell(col)).trim();
                String value = formatter.formatCellValue(dataRow.getCell(col)).trim();
                rowData.put(key, value);
            }
            return rowData;
        }
    }

    /**
     * One-time generator to create the 50-user registrationData.xlsx file.
     */
    public static void main(String[] args) throws IOException {
        String filePath = "src/test/resources/testData/registrationData.xlsx";
        File file = new File(filePath);
        file.getParentFile().mkdirs();

        String[] headers = {
                "FullName", "Email", "City", "InterestedProduct", "PAN",
                "FirstName", "LastName", "Pincode", "ResidenceType",
                "EmploymentType", "NetMonthlyIncome", "CompanyName",
                "LoanAmount", "LoanPurpose", "ValidPrefillPAN", "InvalidFormatValidPAN", "OTP",
                "Address", "Gender"
        };
        String[] firstNames = {
                "Abhi", "Rahul", "Priya", "Ananya", "Rohan", "Sneha", "Vikram", "Neha", "Amit", "Pooja",
                "Arjun", "Kavita", "Suresh", "Divya", "Karan", "Meera", "Nikhil", "Ritu", "Deepak", "Swati",
                "Manish", "Anjali", "Gaurav", "Shreya", "Tarun"
        };
        String[] lastNames = {
                "Kumar", "Sharma", "Verma", "Gupta", "Singh", "Patel", "Mehta", "Joshi", "Nair", "Reddy"
        };
        String[] cities = {
                "Noida", "Mumbai", "Pune", "Hyderabad", "Chennai", "Kolkata", "Jaipur", "Ahmedabad", "Lucknow", "Chandigarh"
        };
        String[] pincodes = {
                "201301", "400001", "411001", "500001", "600001", "700001", "302001", "380001", "226001", "160001"
        };
        String[] residenceTypes = {"Personal", "Rental", "Parental", "Others"};
        String[] employmentTypes = {"Salaried", "Self Employed Professional"};
        String[] monthlyIncomes = {"50000", "65000", "75000", "85000", "100000", "120000"};
        String[] companies = {
                "Tata Consultancy Services", "Infosys Limited", "Wipro Limited",
                "HCL Technologies", "Tech Mahindra", "Accenture India"
        };
        String[] loanAmounts = {"100000", "150000", "200000", "300000", "500000"};
        String[] loanPurposes = {
                "Delayed Salary",
                "Education Fees and Supplies",
                "Emergency Medical Expenses",
                "Others",
                "Utility Bills and Rent Payments"
        };
        String[] products = {
                "Personal Loan", "Home Loan", "Loan Against Property", "Business Loan",
                "Credit Card", "Vehicle Loan", "Education Loan", "Wealth"
        };

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Users");

            Row headerRow = sheet.createRow(0);
            for (int c = 0; c < headers.length; c++) {
                headerRow.createCell(c).setCellValue(headers[c]);
            }

            for (int i = 0; i < 50; i++) {
                String fn = firstNames[i % firstNames.length];
                String ln = lastNames[(i * 3) % lastNames.length];
                String fullName = fn + " " + ln;
                String email = fn.toLowerCase() + "." + ln.toLowerCase() + (i + 1) + "@gmail.com";
                String city = cities[i % cities.length];
                String product = products[i % products.length];
                String pan = "ABCDE" + (1000 + i) + "F";
                String pincode = pincodes[i % pincodes.length];
                String residenceType = residenceTypes[i % residenceTypes.length];
                String employmentType = employmentTypes[i % employmentTypes.length];
                String income = monthlyIncomes[i % monthlyIncomes.length];
                String company = companies[i % companies.length];
                String loanAmount = loanAmounts[i % loanAmounts.length];
                String loanPurpose = loanPurposes[i % loanPurposes.length];

                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(fullName);
                row.createCell(1).setCellValue(email);
                row.createCell(2).setCellValue(city);
                row.createCell(3).setCellValue(product);
                row.createCell(4).setCellValue(pan);
                row.createCell(5).setCellValue(fn);
                row.createCell(6).setCellValue(ln);
                row.createCell(7).setCellValue(pincode);
                row.createCell(8).setCellValue(residenceType);
                row.createCell(9).setCellValue(employmentType);
                row.createCell(10).setCellValue(income);
                row.createCell(11).setCellValue(company);
                row.createCell(12).setCellValue(loanAmount);
                row.createCell(13).setCellValue(loanPurpose);
                row.createCell(14).setCellValue("BMWPM9773R");
                row.createCell(15).setCellValue("ABCPK1234F");
                row.createCell(16).setCellValue("888888");
                row.createCell(17).setCellValue("House No. " + (101 + i) + ", MG Road, " + city);
                row.createCell(18).setCellValue(i % 2 == 0 ? "Male" : "Female");
            }

            for (int c = 0; c < headers.length; c++) {
                sheet.autoSizeColumn(c);
            }

            try (FileOutputStream fos = new FileOutputStream(file)) {
                workbook.write(fos);
            }
        }
        System.out.println("Created " + filePath + " with 50 user rows.");
    }
}
