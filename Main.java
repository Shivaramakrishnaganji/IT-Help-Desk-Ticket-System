import java.util.ArrayList;
import java.util.Scanner;

// ============================================================
//  Main.java  —  Entry Point
//
//  What does this do?
//    1. Creates Employee and Admin objects
//    2. Owns the shared ticket list
//    3. Handles login and routes to the right session
//
//  OOP Concepts here:
//    ✦ Polymorphism — User emp = new Employee(...)
//                     User adm = new Admin(...)
//                     loginUser() works for BOTH because parameter type is User
// ============================================================

public class Main {

    // Shared ticket list — Employee adds, Admin resolves, both use the same list.
    static ArrayList<Ticket> allTickets = new ArrayList<>();

    // One Scanner for the whole program — never create more than one.
    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        // ── Create Objects (Polymorphism) ─────────────────────────────────────
        // Variable type = User (parent).   Actual object = Employee / Admin (child).
        User emp = new Employee("E101", "Shiva",  "1234",      scanner);
        User adm = new Admin   ("A101", "Ramesh", "admin123",  scanner);

        printBanner();

        // ── Main Menu Loop ────────────────────────────────────────────────────
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("  ══════════════════════════════════════════");
            System.out.println("   MINI TICKET SYSTEM");
            System.out.println("  ══════════════════════════════════════════");
            System.out.println("   1. Employee Login");
            System.out.println("   2. Admin Login");
            System.out.println("   3. Exit");
            System.out.println("  ══════════════════════════════════════════");
            System.out.print("   Choice : ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    User loggedEmp = loginUser(emp);
                    if (loggedEmp != null) runEmployeeSession((Employee) loggedEmp);
                    break;

                case "2":
                    User loggedAdm = loginUser(adm);
                    if (loggedAdm != null) runAdminSession((Admin) loggedAdm);
                    break;

                case "3":
                    running = false;
                    System.out.println("  Goodbye!");
                    break;

                default:
                    System.out.println("  [!] Please enter 1, 2, or 3.");
            }
        }

        scanner.close();
    }

    // ── loginUser() ───────────────────────────────────────────────────────────
    // Parameter type is User — works for both Employee and Admin (Polymorphism).
    // Returns the User object if login succeeds, null if it fails.
    private static User loginUser(User user) {
        System.out.println();
        System.out.println("  ── Login ──────────────────────────────────");
        System.out.print("  ID       : ");
        String inputId  = scanner.nextLine().trim();

        System.out.print("  Password : ");
        String inputPwd = scanner.nextLine().trim();

        if (user.getId().equals(inputId) && user.getPassword().equals(inputPwd)) {
            System.out.println("  [✓] Welcome, " + user.getName() + "!");
            return user;
        }

        System.out.println("  [✗] Invalid credentials. Please try again.");
        return null;
    }

    // ── runEmployeeSession() ──────────────────────────────────────────────────
    private static void runEmployeeSession(Employee emp) {
        int prevCount = emp.getMyTickets().size();
        boolean active = true;

        while (active) {
            emp.showMenu();   // calls Employee's @Override showMenu()
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    emp.raiseTicket();
                    // sync new ticket to shared list
                    if (emp.getMyTickets().size() > prevCount) {
                        allTickets.add(emp.getMyTickets().get(emp.getMyTickets().size() - 1));
                        prevCount = emp.getMyTickets().size();
                    }
                    break;
                case "2": emp.viewTickets(); break;
                case "3":
                    active = false;
                    emp.logout();   // inherited from User
                    break;
                default: System.out.println("  [!] Enter 1, 2, or 3.");
            }
        }
    }

    // ── runAdminSession() ─────────────────────────────────────────────────────
    private static void runAdminSession(Admin adm) {
        boolean active = true;

        while (active) {
            adm.showMenu();   // calls Admin's @Override showMenu()
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1": adm.viewAllTickets(allTickets); break;
                case "2": adm.resolveTicket(allTickets);  break;
                case "3":
                    active = false;
                    adm.logout();   // inherited from User
                    break;
                default: System.out.println("  [!] Enter 1, 2, or 3.");
            }
        }
    }

    // ── printBanner() ─────────────────────────────────────────────────────────
    private static void printBanner() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════╗");
        System.out.println("  ║     MINI TICKET MANAGEMENT SYSTEM        ║");
        System.out.println("  ╠══════════════════════════════════════════╣");
        System.out.println("  ║  Employee : Shiva  (E101) pwd=1234       ║");
        System.out.println("  ║  Admin    : Ramesh (A101) pwd=admin123   ║");
        System.out.println("  ╚══════════════════════════════════════════╝");
    }
}
