import java.util.ArrayList;
import java.util.Scanner;

// ============================================================
//  Admin.java  —  Role B : Limited Access (Resolves Tickets)
//
//  What is this?
//    Admin can view all tickets and resolve them.
//    Admin does NOT own the ticket list — it receives it from Main.
//
//  OOP Concepts here:
//    ✦ Inheritance      — extends User → gets id, name, password, logout() for FREE
//    ✦ Polymorphism     — @Override showMenu() → Admin's own menu version
//    ✦ Encapsulation    — private fields
//    ✦ Exception Handling — try-catch for invalid ticket ID input
// ============================================================

public class Admin extends User {

    // ── Admin-specific fields ──────────────────────────────────────────────────
    private Scanner scanner;

    // ── Constructor ───────────────────────────────────────────────────────────
    public Admin(String id, String name, String password, Scanner scanner) {
        super(id, name, password);
        this.scanner = scanner;
    }

    // ── viewAllTickets() ──────────────────────────────────────────────────────
    public void viewAllTickets(ArrayList<Ticket> allTickets) {
        System.out.println();
        System.out.println("  ── All Tickets ────────────────────────────");

        if (allTickets.isEmpty()) {
            System.out.println("  No tickets raised yet.");
            return;
        }

        System.out.println("  Total: " + allTickets.size() + " ticket(s)\n");
        for (Ticket t : allTickets) {
            System.out.println(t);
            System.out.println();
        }
    }

    // ── resolveTicket() ───────────────────────────────────────────────────────
    // try-catch: if Admin types "abc" instead of a number, Integer.parseInt()
    // throws NumberFormatException. We catch it and show a friendly message.
    public void resolveTicket(ArrayList<Ticket> allTickets) {
        System.out.println();
        System.out.println("  ── Resolve Ticket ─────────────────────────");
        System.out.print("  Enter Ticket ID : ");

        try {
            int id = Integer.parseInt(scanner.nextLine().trim());

            Ticket found = null;
            for (Ticket t : allTickets) {
                if (t.getTicketId() == id) { found = t; break; }
            }

            if (found == null) {
                System.out.println("  [✗] Ticket #" + id + " not found.");
                return;
            }
            if (found.getStatus().equals("RESOLVED")) {
                System.out.println("  [!] Ticket #" + id + " is already RESOLVED.");
                return;
            }

            found.setStatus("RESOLVED");
            System.out.println("  [✓] Ticket #" + id + " marked RESOLVED.  Title: " + found.getTitle());

        } catch (NumberFormatException e) {
            System.out.println("  [!] Invalid input. Please enter a numeric Ticket ID.");
        }
    }

    // ── @Override showMenu() (Polymorphism) ───────────────────────────────────
    @Override
    public void showMenu() {
        System.out.println();
        System.out.println("  ══════════════════════════════════════════");
        System.out.println("   ADMIN MENU  |  " + getName());
        System.out.println("  ══════════════════════════════════════════");
        System.out.println("   1. View All Tickets");
        System.out.println("   2. Resolve Ticket");
        System.out.println("   3. Logout");
        System.out.println("  ══════════════════════════════════════════");
        System.out.print("   Choice : ");
    }
}
