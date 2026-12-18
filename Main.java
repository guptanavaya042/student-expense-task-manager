import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

/** Console menu for the Student Expense & Task Manager. */
public class Main {
    private static final Scanner in = new Scanner(System.in);

    public static void main(String[] args) {
        Path dataDir = Path.of("data");
        ExpenseManager expenses = new ExpenseManager(dataDir);
        TaskManager tasks = new TaskManager(dataDir);

        System.out.println("=== Student Expense & Task Manager ===");
        showOverdueAlert(tasks);
        showBudgetAlert(expenses);

        boolean running = true;
        while (running) {
            printMenu();
            switch (readLine("Choose an option: ")) {
                case "1" -> addExpense(expenses);
                case "2" -> printExpenses(expenses.sortedByDate(), "All expenses (by date)");
                case "3" -> printExpenses(expenses.sortedByAmountDesc(), "All expenses (highest first)");
                case "4" -> printExpenses(expenses.search(readLine("Keyword: ")), "Search results");
                case "5" -> setBudget(expenses);
                case "6" -> monthlyReport(expenses);
                case "7" -> addTask(tasks);
                case "8" -> listTasks(tasks);
                case "9" -> completeTask(tasks);
                case "0" -> running = false;
                default -> System.out.println("Invalid option, please try again.");
            }
        }
        System.out.println("Goodbye! Your data has been saved in the data/ folder.");
    }

    private static void printMenu() {
        System.out.println("\n--- Expenses ---");
        System.out.println("1. Add expense        2. View by date      3. View by amount");
        System.out.println("4. Search expenses    5. Set monthly budget 6. Monthly report");
        System.out.println("--- Tasks ---");
        System.out.println("7. Add task           8. View tasks        9. Mark task done");
        System.out.println("0. Exit");
    }

    // ---------- expenses ----------
    private static void addExpense(ExpenseManager m) {
        LocalDate date = readDate("Date (YYYY-MM-DD, blank = today): ", true);
        if (date == null) return;
        String category = readLine("Category (e.g. Food, Travel, Books): ");
        if (category.isBlank()) { System.out.println("Category cannot be empty."); return; }
        Double amount = readAmount("Amount: ");
        if (amount == null) return;
        String note = readLine("Note (optional): ");
        m.add(new Expense(date, category, amount, note));
        System.out.println("Expense saved.");
        String alert = m.budgetAlert(YearMonth.from(date));
        if (alert != null) System.out.println(alert);
    }

    private static void printExpenses(List<Expense> list, String title) {
        System.out.println("\n" + title);
        if (list.isEmpty()) { System.out.println("  (nothing to show)"); return; }
        for (Expense e : list) System.out.println("  " + e);
    }

    private static void setBudget(ExpenseManager m) {
        Double amount = readAmount("Monthly budget: ");
        if (amount == null) return;
        m.setMonthlyBudget(amount);
        System.out.println("Budget set.");
    }

    private static void monthlyReport(ExpenseManager m) {
        String input = readLine("Month (YYYY-MM, blank = this month): ");
        YearMonth month;
        try { month = input.isBlank() ? YearMonth.now() : YearMonth.parse(input); }
        catch (DateTimeParseException e) { System.out.println("Invalid month."); return; }
        Map<String, Double> breakdown = m.breakdownFor(month);
        System.out.println("\nSpending report for " + month);
        if (breakdown.isEmpty()) { System.out.println("  No expenses recorded."); return; }
        double total = m.totalFor(month);
        for (Map.Entry<String, Double> e : breakdown.entrySet()) {
            System.out.printf(Locale.US, "  %-12s %9.2f  (%4.1f%%)%n", e.getKey(), e.getValue(), e.getValue() / total * 100);
        }
        System.out.printf(Locale.US, "  %-12s %9.2f%n", "TOTAL", total);
        if (m.getMonthlyBudget() > 0)
            System.out.printf(Locale.US, "  Budget       %9.2f%n", m.getMonthlyBudget());
        String alert = m.budgetAlert(month);
        if (alert != null) System.out.println("  " + alert);
    }

    private static void showBudgetAlert(ExpenseManager m) {
        String alert = m.budgetAlert(YearMonth.now());
        if (alert != null) System.out.println(alert);
    }

    // ---------- tasks ----------
    private static void addTask(TaskManager t) {
        String title = readLine("Task title: ");
        if (title.isBlank()) { System.out.println("Title cannot be empty."); return; }
        LocalDate due = readDate("Due date (YYYY-MM-DD): ", false);
        if (due == null) return;
        t.add(new Task(title, due, false));
        System.out.println("Task saved.");
    }

    private static void listTasks(TaskManager t) {
        List<Task> list = t.sortedByDueDate();
        System.out.println("\nTasks ([ ] pending, [x] done, [!] overdue)");
        if (list.isEmpty()) { System.out.println("  (no tasks)"); return; }
        for (int i = 0; i < list.size(); i++) System.out.println("  " + (i + 1) + ". " + list.get(i));
    }

    private static void completeTask(TaskManager t) {
        listTasks(t);
        String s = readLine("Task number to mark done: ");
        try {
            System.out.println(t.markDone(Integer.parseInt(s)) ? "Marked as done." : "No such task.");
        } catch (NumberFormatException e) {
            System.out.println("Please enter a number.");
        }
    }

    private static void showOverdueAlert(TaskManager t) {
        List<Task> late = t.overdue();
        if (late.isEmpty()) return;
        System.out.println("\n!! You have " + late.size() + " overdue task(s):");
        for (Task task : late) System.out.println("   " + task);
    }

    // ---------- input helpers ----------
    private static String readLine(String prompt) {
        System.out.print(prompt);
        return in.hasNextLine() ? in.nextLine().trim() : "0";
    }

    private static LocalDate readDate(String prompt, boolean allowBlank) {
        String s = readLine(prompt);
        if (s.isBlank() && allowBlank) return LocalDate.now();
        try { return LocalDate.parse(s); }
        catch (DateTimeParseException e) { System.out.println("Invalid date. Use YYYY-MM-DD."); return null; }
    }

    private static Double readAmount(String prompt) {
        try {
            double v = Double.parseDouble(readLine(prompt));
            if (v <= 0) { System.out.println("Amount must be greater than zero."); return null; }
            return v;
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
            return null;
        }
    }
}
