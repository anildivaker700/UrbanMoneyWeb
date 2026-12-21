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
                "Address", "Gender",
                "Salutation", "MaritalStatus", "FatherFirstName", "FatherLastName",
                "AddressCategory", "EducationalQualification", "EmployerType",
                "WorkExpMonths", "OfficeEmail", "RmSearchName", "RmMobile",
                "RmBranch", "RmEmployeeCode", "TenureMonths",
                "AddressLine2", "EmployerIndustry", "CompanyType", "TataLoanPurpose", "TataPincode",
                "MotherFirstName", "MotherLastName",
                "AadharNumber", "AddressType", "WorkExpYears",
                "ModeOfSalary", "Locality", "ShortAddress", "BhanixLoanAmount",
                "BusinessTurnover", "PropertyOwnership", "BusinessType", "GstNumber"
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
        String[] salutations = {"Mr", "Mrs", "Miss"};
        String[] maritalStatuses = {"Married", "Single", "Divorced", "Widowed"};
        String[] fatherFirstNames = {"Rajesh", "Suresh", "Ramesh", "Mahesh", "Dinesh"};
        String[] addressCategories = {"Self Owned", "Rented", "Parental"};
        String[] eduQualifications = {"Graduate", "Post Graduate", "Professional", "Under Graduate", "Others"};
        String[] employerTypes = {
                "Private Limited", "Public Limited", "Government",
                "Multinational Corporation", "Foreign Company NRI"
        };
        String[] workExpMonths = {"24", "36", "48", "60"};
        String[] tenureMonths = {"24", "36", "48", "60"};
        String[] addressLine2s = {"Near City Mall", "Sector 18", "Cyber Hub", "Phase 2", "Near Metro Station"};
        String[] employerIndustries = {"Bank", "BFSI", "Finance", "Healthcare", "Telecom"};
        String[] companyTypes = {"Private Limited", "Public Limited Company", "Partnership", "Proprietorship", "Trust"};
        String[] tataLoanPurposes = {"Home Renovation", "Education Purpose", "Marriage", "Medical Expense", "Vacation"};
        String[] motherFirstNames = {"Sunita", "Anita", "Kavita", "Rekha", "Meena"};
        String[] addressTypes = {"PERMANENT", "PRESENT"};
        String[] workExpYears = {"2", "3", "4", "5"};
        String[] modesOfSalary = {"Bank Transfer", "Cash", "Cheque"};
        String[] localities = {"Indira Nagar", "Sector 62", "Gomti Nagar", "MG Road", "Civil Lines"};
        String[] bhanixLoanAmounts = {"100000", "150000", "200000", "250000"};
        String[] businessTurnovers = {"1Cr & above", "50 - 1Cr", "25-50 Lac", "10-25 Lac", "5-10 Lac"};
        String[] propertyOwnerships = {"Owned", "Rented"};
        String[] businessTypes = {"Limited Liability Partnership", "Partnership/LLP", "Private Limited", "Proprietorship"};
        String[] gstNumbers = {"09BMWPM9773R1Z5", "27BMWPM9773R1Z5", "07BMWPM9773R1Z5", "29BMWPM9773R1Z5"};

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
                String officeEmail = fn.toLowerCase() + "." + ln.toLowerCase() + (i + 1) + "@tcs.com";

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
                row.createCell(19).setCellValue(salutations[i % salutations.length]);
                row.createCell(20).setCellValue(maritalStatuses[i % maritalStatuses.length]);
                row.createCell(21).setCellValue(fatherFirstNames[i % fatherFirstNames.length]);
                row.createCell(22).setCellValue(ln);
                row.createCell(23).setCellValue(addressCategories[i % addressCategories.length]);
                row.createCell(24).setCellValue(eduQualifications[i % eduQualifications.length]);
                row.createCell(25).setCellValue(employerTypes[i % employerTypes.length]);
                row.createCell(26).setCellValue(workExpMonths[i % workExpMonths.length]);
                row.createCell(27).setCellValue(officeEmail);
                row.createCell(28).setCellValue("Amit Kumar Vishwakarma");
                row.createCell(29).setCellValue("9892286291");
                row.createCell(30).setCellValue("Navi Mumbai");
                row.createCell(31).setCellValue("70057652");
                row.createCell(32).setCellValue(tenureMonths[i % tenureMonths.length]);
                row.createCell(33).setCellValue(addressLine2s[i % addressLine2s.length]);
                row.createCell(34).setCellValue(employerIndustries[i % employerIndustries.length]);
                row.createCell(35).setCellValue(companyTypes[i % companyTypes.length]);
                row.createCell(36).setCellValue(tataLoanPurposes[i % tataLoanPurposes.length]);
                row.createCell(37).setCellValue("122001");
                row.createCell(38).setCellValue(motherFirstNames[i % motherFirstNames.length]);
                row.createCell(39).setCellValue(ln);
                row.createCell(40).setCellValue("234567890" + String.format("%03d", 100 + i));
                row.createCell(41).setCellValue(addressTypes[i % addressTypes.length]);
                row.createCell(42).setCellValue(workExpYears[i % workExpYears.length]);
                row.createCell(43).setCellValue(modesOfSalary[i % modesOfSalary.length]);
                row.createCell(44).setCellValue(localities[i % localities.length]);
                row.createCell(45).setCellValue("H.No. " + (101 + i) + ", Sector 15");
                row.createCell(46).setCellValue(bhanixLoanAmounts[i % bhanixLoanAmounts.length]);
                row.createCell(47).setCellValue(businessTurnovers[i % businessTurnovers.length]);
                row.createCell(48).setCellValue(propertyOwnerships[i % propertyOwnerships.length]);
                row.createCell(49).setCellValue(businessTypes[i % businessTypes.length]);
                row.createCell(50).setCellValue(gstNumbers[i % gstNumbers.length]);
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
