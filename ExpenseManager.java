import java.nio.file.Path;
import java.time.YearMonth;
import java.util.*;

/** Stores expenses, handles searching/sorting and budget checks. */
public class ExpenseManager {
    private final Path expenseFile;
    private final Path budgetFile;
    private final List<Expense> expenses = new ArrayList<>();
    private double monthlyBudget;

    public ExpenseManager(Path dataDir) {
        this.expenseFile = dataDir.resolve("expenses.csv");
        this.budgetFile = dataDir.resolve("budget.txt");
        for (String line : FileStorage.readLines(expenseFile)) {
            try { expenses.add(Expense.fromCsv(line)); }
            catch (RuntimeException e) { System.out.println("Skipping bad expense line: " + line); }
        }
        List<String> b = FileStorage.readLines(budgetFile);
        if (!b.isEmpty()) {
            try { monthlyBudget = Double.parseDouble(b.get(0).trim()); } catch (NumberFormatException ignored) { }
        }
    }

    public void add(Expense e) { expenses.add(e); save(); }

    public List<Expense> all() { return new ArrayList<>(expenses); }

    public List<Expense> sortedByDate() {
        List<Expense> list = all();
        list.sort(Comparator.comparing(Expense::getDate));
        return list;
    }

    public List<Expense> sortedByAmountDesc() {
        List<Expense> list = all();
        list.sort(Comparator.comparingDouble(Expense::getAmount).reversed());
        return list;
    }

    /** Case-insensitive search in category and note. */
    public List<Expense> search(String keyword) {
        String k = keyword.toLowerCase();
        List<Expense> result = new ArrayList<>();
        for (Expense e : expenses) {
            if (e.getCategory().toLowerCase().contains(k) || e.getNote().toLowerCase().contains(k)) result.add(e);
        }
        return result;
    }

    public double totalFor(YearMonth month) {
        double total = 0;
        for (Expense e : expenses) if (YearMonth.from(e.getDate()).equals(month)) total += e.getAmount();
        return total;
    }

    /** Category -> total spent in the given month, sorted by category name. */
    public Map<String, Double> breakdownFor(YearMonth month) {
        Map<String, Double> map = new TreeMap<>();
        for (Expense e : expenses) {
            if (YearMonth.from(e.getDate()).equals(month)) map.merge(e.getCategory(), e.getAmount(), Double::sum);
        }
        return map;
    }

    public double getMonthlyBudget() { return monthlyBudget; }

    public void setMonthlyBudget(double amount) {
        monthlyBudget = amount;
        FileStorage.writeLines(budgetFile, List.of(String.format(Locale.US, "%.2f", amount)));
    }

    /** Returns a warning message, or null when within budget / no budget set. */
    public String budgetAlert(YearMonth month) {
        if (monthlyBudget <= 0) return null;
        double spent = totalFor(month);
        if (spent > monthlyBudget)
            return String.format(Locale.US, "ALERT: over budget by %.2f (spent %.2f of %.2f)", spent - monthlyBudget, spent, monthlyBudget);
        if (spent >= 0.8 * monthlyBudget)
            return String.format(Locale.US, "WARNING: %.0f%% of monthly budget used", spent / monthlyBudget * 100);
        return null;
    }

    private void save() {
        List<String> lines = new ArrayList<>();
        lines.add("# date,category,amount,note");
        for (Expense e : expenses) lines.add(e.toCsv());
        FileStorage.writeLines(expenseFile, lines);
    }
}
