import java.time.LocalDate;
import java.util.Locale;

/** A single spending record. */
public class Expense {
    private final LocalDate date;
    private final String category;
    private final double amount;
    private final String note;

    public Expense(LocalDate date, String category, double amount, String note) {
        this.date = date;
        this.category = category;
        this.amount = amount;
        this.note = note;
    }

    public LocalDate getDate() { return date; }
    public String getCategory() { return category; }
    public double getAmount() { return amount; }
    public String getNote() { return note; }

    /** Format: date,category,amount,note (commas in text are replaced). */
    public String toCsv() {
        return date + "," + category.replace(",", ";") + ","
                + String.format(Locale.US, "%.2f", amount) + "," + note.replace(",", ";");
    }

    public static Expense fromCsv(String line) {
        String[] p = line.split(",", 4);
        return new Expense(LocalDate.parse(p[0]), p[1], Double.parseDouble(p[2]), p.length > 3 ? p[3] : "");
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "%s | %-12s | %9.2f | %s", date, category, amount, note);
    }
}
