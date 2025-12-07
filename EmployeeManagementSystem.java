package IntershipProjects;

//EmployeeManagementSystem - Multiple classes in single file for simplicity.
//You can split into separate .java files (Employee.java, EmployeeManager.java, FileUtils.java, Main.java)

import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

class Employee {
 private int id;
 private String name;
 private String department;
 private LocalDate dateOfJoining; // store as ISO date
 private double salary;

 public static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ISO_LOCAL_DATE;

 public Employee(int id, String name, String department, LocalDate dateOfJoining, double salary) {
     this.id = id;
     this.name = name;
     this.department = department;
     this.dateOfJoining = dateOfJoining;
     this.salary = salary;
 }

 public int getId() { return id; }
 public String getName() { return name; }
 public String getDepartment() { return department; }
 public LocalDate getDateOfJoining() { return dateOfJoining; }
 public double getSalary() { return salary; }

 public void setName(String name) { this.name = name; }
 public void setDepartment(String department) { this.department = department; }
 public void setDateOfJoining(LocalDate date) { this.dateOfJoining = date; }
 public void setSalary(double salary) { this.salary = salary; }

 // CSV line
 public String toCSV() {
     return id + "," + escape(name) + "," + escape(department) + "," + dateOfJoining.format(DATE_FMT) + "," + salary;
 }

 private String escape(String s) {
     if (s == null) return "";
     return s.replace(",", "\\,");
 }

 public static String unescape(String s) {
     if (s == null) return "";
     return s.replace("\\,", ",");
 }

 public static Employee fromCSV(String line) throws IllegalArgumentException {
     // naive CSV split that respects our simple escape
     List<String> parts = new ArrayList<>();
     StringBuilder cur = new StringBuilder();
     boolean esc = false;
     for (int i = 0; i < line.length(); i++) {
         char c = line.charAt(i);
         if (esc) {
             cur.append(c);
             esc = false;
         } else if (c == '\\') {
             esc = true;
         } else if (c == ',') {
             parts.add(cur.toString());
             cur.setLength(0);
         } else {
             cur.append(c);
         }
     }
     parts.add(cur.toString());

     if (parts.size() != 5) throw new IllegalArgumentException("Invalid CSV line: " + line);

     int id = Integer.parseInt(parts.get(0));
     String name = unescape(parts.get(1));
     String dept = unescape(parts.get(2));
     LocalDate doj = LocalDate.parse(parts.get(3), DATE_FMT);
     double salary = Double.parseDouble(parts.get(4));

     return new Employee(id, name, dept, doj, salary);
 }

 @Override
 public String toString() {
     return String.format("ID: %d | Name: %s | Dept: %s | DOJ: %s | Salary: %.2f",
             id, name, department, dateOfJoining.format(DATE_FMT), salary);
 }
}


class EmployeeManager {
 private final Map<Integer, Employee> employees = new LinkedHashMap<>(); // preserve insertion order
 private int nextId = 1;
 private final Path filePath;

 public EmployeeManager(String filename) {
     this.filePath = Paths.get(filename);
     loadFromFile();
 }

 // Create
 public Employee addEmployee(String name, String dept, LocalDate doj, double salary) {
     int id = nextId++;
     Employee e = new Employee(id, name, dept, doj, salary);
     employees.put(id, e);
     saveToFile();
     return e;
 }

 // Read
 public List<Employee> listAll() {
     return new ArrayList<>(employees.values());
 }

 public Employee getById(int id) {
     return employees.get(id);
 }

 // Update
 public boolean updateEmployee(int id, String name, String dept, LocalDate doj, double salary) {
     Employee e = employees.get(id);
     if (e == null) return false;
     e.setName(name);
     e.setDepartment(dept);
     e.setDateOfJoining(doj);
     e.setSalary(salary);
     saveToFile();
     return true;
 }

 // Delete
 public boolean deleteEmployee(int id) {
     Employee removed = employees.remove(id);
     if (removed == null) return false;
     saveToFile();
     return true;
 }

 // Persistence: CSV file with header
 private synchronized void saveToFile() {
     try (BufferedWriter bw = Files.newBufferedWriter(filePath)) {
         bw.write("id,name,department,dateOfJoining,salary");
         bw.newLine();
         for (Employee e : employees.values()) {
             bw.write(e.toCSV());
             bw.newLine();
         }
     } catch (IOException ex) {
         System.err.println("Failed to save to file: " + ex.getMessage());
     }
 }

 private synchronized void loadFromFile() {
     if (!Files.exists(filePath)) return;
     try (BufferedReader br = Files.newBufferedReader(filePath)) {
         String header = br.readLine(); // skip header if present
         String line;
         int maxId = 0;
         while ((line = br.readLine()) != null) {
             if (line.trim().isEmpty()) continue;
             try {
                 Employee e = Employee.fromCSV(line);
                 employees.put(e.getId(), e);
                 if (e.getId() > maxId) maxId = e.getId();
             } catch (Exception ex) {
                 System.err.println("Skipping invalid line: " + line);
             }
         }
         nextId = maxId + 1;
     } catch (IOException ex) {
         System.err.println("Failed to load from file: " + ex.getMessage());
     }
 }
}

public class EmployeeManagementSystem {
 private static final Scanner scanner = new Scanner(System.in);
 private static final EmployeeManager manager = new EmployeeManager("employees.csv");

 public static void main(String[] args) {
     System.out.println("Employee Management System (console)");
     boolean running = true;
     while (running) {
         printMenu();
         String choice = scanner.nextLine().trim();
         switch (choice) {
             case "1": create(); break;
             case "2": list(); break;
             case "3": view(); break;
             case "4": update(); break;
             case "5": delete(); break;
             case "6": running = false; break;
             default: System.out.println("Invalid option. Try again.");
         }
     }
     System.out.println("Goodbye!");
 }

 private static void printMenu() {
     System.out.println();
     System.out.println("1. Add employee");
     System.out.println("2. List all employees");
     System.out.println("3. View employee by ID");
     System.out.println("4. Update employee");
     System.out.println("5. Delete employee");
     System.out.println("6. Exit");
     System.out.print("Choose option: ");
 }

 private static void create() {
     try {
         System.out.print("Name: ");
         String name = scanner.nextLine().trim();
         System.out.print("Department: ");
         String dept = scanner.nextLine().trim();
         System.out.print("Date of Joining (YYYY-MM-DD): ");
         LocalDate doj = LocalDate.parse(scanner.nextLine().trim(), Employee.DATE_FMT);
         System.out.print("Salary: ");
         double sal = Double.parseDouble(scanner.nextLine().trim());
         Employee e = manager.addEmployee(name, dept, doj, sal);
         System.out.println("Added: " + e);
     } catch (Exception ex) {
         System.out.println("Error adding employee: " + ex.getMessage());
     }
 }

 private static void list() {
     List<Employee> all = manager.listAll();
     if (all.isEmpty()) {
         System.out.println("No employees found.");
         return;
     }
     all.forEach(System.out::println);
 }

 private static void view() {
     try {
         System.out.print("Enter ID: ");
         int id = Integer.parseInt(scanner.nextLine().trim());
         Employee e = manager.getById(id);
         if (e == null) System.out.println("Employee not found.");
         else System.out.println(e);
     } catch (NumberFormatException ex) {
         System.out.println("Invalid ID.");
     }
 }

 private static void update() {
     try {
         System.out.print("Enter ID to update: ");
         int id = Integer.parseInt(scanner.nextLine().trim());
         Employee existing = manager.getById(id);
         if (existing == null) { System.out.println("Employee not found."); return; }

         System.out.println("Leave blank to keep current value.");
         System.out.print("Name (" + existing.getName() + "): ");
         String name = scanner.nextLine().trim();
         if (name.isEmpty()) name = existing.getName();

         System.out.print("Department (" + existing.getDepartment() + "): ");
         String dept = scanner.nextLine().trim();
         if (dept.isEmpty()) dept = existing.getDepartment();

         System.out.print("Date of Joining (" + existing.getDateOfJoining().format(Employee.DATE_FMT) + "): ");
         String dojStr = scanner.nextLine().trim();
         LocalDate doj = dojStr.isEmpty() ? existing.getDateOfJoining() : LocalDate.parse(dojStr, Employee.DATE_FMT);

         System.out.print("Salary (" + existing.getSalary() + "): ");
         String salStr = scanner.nextLine().trim();
         double sal = salStr.isEmpty() ? existing.getSalary() : Double.parseDouble(salStr);

         boolean ok = manager.updateEmployee(id, name, dept, doj, sal);
         System.out.println(ok ? "Updated successfully." : "Update failed.");
     } catch (Exception ex) {
         System.out.println("Error updating employee: " + ex.getMessage());
     }
 }

 private static void delete() {
     try {
         System.out.print("Enter ID to delete: ");
         int id = Integer.parseInt(scanner.nextLine().trim());
         boolean ok = manager.deleteEmployee(id);
         System.out.println(ok ? "Deleted." : "Employee not found.");
     } catch (NumberFormatException ex) {
         System.out.println("Invalid ID.");
     }
 }
}

