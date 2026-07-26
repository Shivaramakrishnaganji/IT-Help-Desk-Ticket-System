// ============================================================
//  Ticket.java  —  Data Class (POJO)
//
//  What is this?
//    A "blueprint" for one support ticket.
//    Every ticket raised in the system is ONE object of this class.
//
//  OOP Concepts here:
//    ✦ Class & Object    — Ticket is the blueprint, new Ticket(...) is the object
//    ✦ Encapsulation     — private fields, accessed via getters/setters only
//    ✦ Constructor       — sets up the ticket when it is created
//    ✦ toString()        — controls how a ticket prints on screen
// ============================================================

public class Ticket {

    // ── Static counter — shared by ALL Ticket objects ─────────────────────────
    // Every new ticket gets a unique ID: 1001, 1002, 1003 ...
    private static int idCounter = 1001;

    // ── Fields (Encapsulation) ────────────────────────────────────────────────
    // private = only code inside this class can access these directly.
    private int    ticketId;
    private String title;
    private String description;
    private String raisedBy;
    private String status;

    // ── Constructor ───────────────────────────────────────────────────────────
    // Called when you write: new Ticket(title, description, name)
    // ticketId and status are set automatically — caller does not touch them.
    public Ticket(String title, String description, String raisedBy) {
        this.ticketId    = idCounter++;   // 1001, then 1002, then 1003 ...
        this.title       = title;
        this.description = description;
        this.raisedBy    = raisedBy;
        this.status      = "OPEN";        // every ticket always starts OPEN
    }

    // ── Getters ───────────────────────────────────────────────────────────────
    public int    getTicketId()    { return ticketId;    }
    public String getTitle()       { return title;       }
    public String getDescription() { return description; }
    public String getRaisedBy()    { return raisedBy;    }
    public String getStatus()      { return status;      }

    // ── Setter ────────────────────────────────────────────────────────────────
    // Only status can change after creation. Admin uses this to resolve tickets.
    public void setStatus(String status) { this.status = status; }

    // ── toString() ────────────────────────────────────────────────────────────
    // System.out.println(ticket) calls this automatically.
    @Override
    public String toString() {
        return  "  ┌───────────────────────────────────────" +
                "\n  │  Ticket ID  : " + ticketId           +
                "\n  │  Title      : " + title              +
                "\n  │  Desc       : " + description        +
                "\n  │  Raised By  : " + raisedBy           +
                "\n  │  Status     : " + status             +
                "\n  └───────────────────────────────────────";
    }
}
