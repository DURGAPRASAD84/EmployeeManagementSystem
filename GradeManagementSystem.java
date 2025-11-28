package IntershipProjects;

import java.util.Scanner;

public class GradeManagementSystem {
   public static void main(String [] args) {
       Scanner sc = new Scanner(System.in);
       System.out.println("Enter Student Name");
       String name = sc.nextLine();
       System.out.println("Enter number of subjects");
       int subjects = sc.nextInt();
       int[] marks = new int[subjects];
       int sum = 0;
       for (int i = 0; i < subjects; i++) {
           System.out.print("Enter Subject " + (i + 1) + " marks: ");
           marks[i] = sc.nextInt();
           sum =sum+ marks[i];
       }
       double avg = (double) sum / subjects;
       String grade = "";
       if (avg >= 90) {
           grade = "A+";
       } else if (avg >= 80) {
           grade = "A";
       } else if (avg >= 60) {
           grade = "B";
       } else if (avg >= 40) {
           grade = "C";
       } else if (avg >= 35) {
           grade = "E";
       } else {
           grade = "Fail";
       }
       System.out.println("\n----- STUDENT RESULT -----");
       System.out.println("Student Name: " + name);
       System.out.println("Total Marks Scored: " + sum);
       System.out.println("Average Marks: " + avg);
       System.out.println("Grade: " + grade);
   }
}
