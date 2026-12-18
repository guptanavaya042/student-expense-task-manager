import java.time.LocalDate;

/** An academic task or deadline. */
public class Task {
    private final String title;
    private final LocalDate dueDate;
    private boolean done;

    public Task(String title, LocalDate dueDate, boolean done) {
        this.title = title;
        this.dueDate = dueDate;
        this.done = done;
    }

    public String getTitle() { return title; }
    public LocalDate getDueDate() { return dueDate; }
    public boolean isDone() { return done; }
    public void markDone() { this.done = true; }

    public boolean isOverdue() {
        return !done && dueDate.isBefore(LocalDate.now());
    }

    /** Format: dueDate,done,title */
    public String toCsv() {
        return dueDate + "," + done + "," + title.replace(",", ";");
    }

    public static Task fromCsv(String line) {
        String[] p = line.split(",", 3);
        return new Task(p[2], LocalDate.parse(p[0]), Boolean.parseBoolean(p[1]));
    }

    @Override
    public String toString() {
        String status = done ? "[x]" : (isOverdue() ? "[!]" : "[ ]");
        return status + " " + dueDate + " | " + title;
    }
}
