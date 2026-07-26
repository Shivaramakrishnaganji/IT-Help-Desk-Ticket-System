import java.util.ArrayList;
import java.util.Scanner;

// ============================================================
//  Employee.java  —  Role A : Full Access (Raises Tickets)
//
//  What is this?
//    An Employee can raise tickets and view their own tickets.
//
//  OOP Concepts here:
//    ✦ Inheritance   — extends User → gets id, name, password, logout() for FREE
//    ✦ Polymorphism  — @Override showMenu() → Employee's own menu version
//    ✦ Encapsulation — private fields
// ============================================================

public class Employee extends User {

    // ── Employee-specific fields ──────────────────────────────────────────────
    private ArrayList<Ticket> myTickets;
    private Scanner scanner;

    // ── Constructor ───────────────────────────────────────────────────────────
    // super() calls User's constructor to set id, name, password.
    // Then we set Employee-specific fields.
    public Employee(String id, String name, String password, Scanner scanner) {
        super(id, name, password);
        this.myTickets = new ArrayList<>();
        this.scanner   = scanner;
    }

    // ── Getter ────────────────────────────────────────────────────────────────
    public ArrayList<Ticket> getMyTickets() { return myTickets; }

    // ── raiseTicket() ─────────────────────────────────────────────────────────
    public void raiseTicket() {
        System.out.println();
        System.out.println("  ── Raise New Ticket ───────────────────────");
        System.out.print("  Title       : ");
        String title = scanner.nextLine().trim();

        if (title.isEmpty()) {
            System.out.println("  [!] Title cannot be empty.");
            return;
        }

        System.out.print("  Description : ");
        String desc = scanner.nextLine().trim();

        Ticket ticket = new Ticket(title, desc, getName());
        myTickets.add(ticket);

        System.out.println();
        System.out.println("  [✓] Ticket raised!  ID: " + ticket.getTicketId() + "  Status: " + ticket.getStatus());
    }

    // ── viewTickets() ─────────────────────────────────────────────────────────
    public void viewTickets() {
        System.out.println();
        System.out.println("  ── My Tickets ─────────────────────────────");

        if (myTickets.isEmpty()) {
            System.out.println("  No tickets yet. Raise one first.");
            return;
        }

        System.out.println("  Total: " + myTickets.size() + " ticket(s)\n");
        for (Ticket t : myTickets) {
            System.out.println(t);
            System.out.println();
        }
    }

    // ── @Override showMenu() (Polymorphism) ───────────────────────────────────
    @Override
    public void showMenu() {
        System.out.println();
        System.out.println("  ══════════════════════════════════════════");
        System.out.println("   EMPLOYEE MENU  |  " + getName());
        System.out.println("  ══════════════════════════════════════════");
        System.out.println("   1. Raise Ticket");
        System.out.println("   2. View My Tickets");
        System.out.println("   3. Logout");
        System.out.println("  ══════════════════════════════════════════");
        System.out.print("   Choice : ");
    }
}
