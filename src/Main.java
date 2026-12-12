import dao.ApplicationDAO;
import dao.CompanyDAO;
import dao.JobDAO;
import dao.StudentDAO;
import model.Application;
import model.Company;
import model.Job;
import model.Student;
import util.DBConnection;

import java.sql.Connection;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Connection con = DBConnection.getConnection();
        if (con == null) {
            System.out.println("Connection failed! Exiting.");
            return;
        }
        System.out.println("Database connected successfully!");

        StudentDAO studentDAO = new StudentDAO();
        CompanyDAO companyDAO = new CompanyDAO();
        JobDAO jobDAO = new JobDAO();
        ApplicationDAO applicationDAO = new ApplicationDAO();

        try (Scanner sc = new Scanner(System.in)) {
            while (true) {
                System.out.println("\n=== Smart Placement System ===");
                System.out.println("1. Student Register");
                System.out.println("2. Student Login");
                System.out.println("3. Company Register");
                System.out.println("4. Company Login");
                System.out.println("5. View All Jobs");
                System.out.println("6. Post a Job (by Company ID)");
                System.out.println("7. Apply for a Job");
                System.out.println("8. View Applications by Student ID");
                System.out.println("9. View Applications by Job ID");
                System.out.println("10. Update Application Status");
                System.out.println("0. Exit");
                System.out.print("Choose an option: ");

                String choice = sc.nextLine().trim();

                switch (choice) {
                    case "1" -> {
                        System.out.print("Name: ");
                        String name = sc.nextLine();
                        System.out.print("Email: ");
                        String email = sc.nextLine();
                        System.out.print("Password: ");
                        String password = sc.nextLine();
                        System.out.print("Skills: ");
                        String skills = sc.nextLine();
                        System.out.print("Resume link/summary: ");
                        String resume = sc.nextLine();

                        Student s = new Student(0, name, email, password, skills, resume);
                        System.out.println(studentDAO.registerStudent(s)
                                ? "Student registered!"
                                : "Registration failed.");
                    }
                    case "2" -> {
                        System.out.print("Email: ");
                        String email = sc.nextLine();
                        System.out.print("Password: ");
                        String password = sc.nextLine();

                        Student s = studentDAO.loginStudent(email, password);
                        if (s != null) {
                            System.out.println("Welcome, " + s.getName() + " (ID: " + s.getId()
                                    + ", Skills: " + s.getSkills() + ")");
                        } else {
                            System.out.println("Invalid student credentials.");
                        }
                    }
                    case "3" -> {
                        System.out.print("Company Name: ");
                        String name = sc.nextLine();
                        System.out.print("Email: ");
                        String email = sc.nextLine();
                        System.out.print("Password: ");
                        String password = sc.nextLine();
                        System.out.print("Industry: ");
                        String industry = sc.nextLine();
                        System.out.print("Location: ");
                        String location = sc.nextLine();

                        Company c = new Company(0, name, email, password, industry, location);
                        System.out.println(companyDAO.registerCompany(c)
                                ? "Company registered!"
                                : "Registration failed.");
                    }
                    case "4" -> {
                        System.out.print("Email: ");
                        String email = sc.nextLine();
                        System.out.print("Password: ");
                        String password = sc.nextLine();

                        Company c = companyDAO.loginCompany(email, password);
                        if (c != null) {
                            System.out.println("Welcome, " + c.getName() + " (ID: " + c.getId()
                                    + ", Industry: " + c.getIndustry() + ")");
                        } else {
                            System.out.println("Invalid company credentials.");
                        }
                    }
                    case "5" -> {
                        List<Job> jobs = jobDAO.getAllJobs();
                        if (jobs.isEmpty()) {
                            System.out.println("No jobs found.");
                        } else {
                            for (Job j : jobs) {
                                System.out.println("Job ID: " + j.getId()
                                        + " | Company ID: " + j.getCompanyId()
                                        + " | Title: " + j.getTitle()
                                        + " | Salary: " + j.getSalary()
                                        + " | Location: " + j.getLocation()
                                        + " | Desc: " + j.getDescription());
                            }
                        }
                    }
                    case "6" -> {
                        int companyId = readInt(sc, "Company ID: ");
                        System.out.print("Job Title: ");
                        String title = sc.nextLine();
                        System.out.print("Description: ");
                        String description = sc.nextLine();
                        System.out.print("Salary: ");
                        String salary = sc.nextLine();
                        System.out.print("Location: ");
                        String location = sc.nextLine();

                        Job j = new Job(0, companyId, title, description, salary, location);
                        System.out.println(jobDAO.addJob(j)
                                ? "Job posted!"
                                : "Failed to post job (check if Company ID exists).");
                    }
                    case "7" -> {
                        int studentId = readInt(sc, "Student ID: ");
                        int jobId = readInt(sc, "Job ID: ");
                        System.out.print("Initial Status (e.g., Applied): ");
                        String status = sc.nextLine().trim();
                        if (status.isEmpty()) {
                            status = "Applied";
                        }

                        Application app = new Application(0, studentId, jobId, status);
                        System.out.println(applicationDAO.applyJob(app)
                                ? "Application submitted!"
                                : "Failed to apply (check Student ID and Job ID).");
                    }
                    case "8" -> {
                        int studentId = readInt(sc, "Student ID: ");
                        List<Application> apps = applicationDAO.getApplicationsByStudent(studentId);
                        printApplications(apps);
                    }
                    case "9" -> {
                        int jobId = readInt(sc, "Job ID: ");
                        List<Application> apps = applicationDAO.getApplicationsByJob(jobId);
                        printApplications(apps);
                    }
                    case "10" -> {
                        int appId = readInt(sc, "Application ID: ");
                        System.out.print("New Status (e.g., Shortlisted, Rejected, Selected): ");
                        String status = sc.nextLine().trim();
                        System.out.println(applicationDAO.updateStatus(appId, status)
                                ? "Status updated!"
                                : "Failed to update status.");
                    }
                    case "0" -> {
                        System.out.println("Exiting...");
                        return;
                    }
                    default -> System.out.println("Invalid choice. Try again.");
                }
            }
        }
    }

    private static int readInt(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static void printApplications(List<Application> apps) {
        if (apps.isEmpty()) {
            System.out.println("No applications found.");
            return;
        }
        for (Application a : apps) {
            System.out.println("App ID: " + a.getId()
                    + " | Student ID: " + a.getStudentId()
                    + " | Job ID: " + a.getJobId()
                    + " | Status: " + a.getStatus());
        }
    }
}