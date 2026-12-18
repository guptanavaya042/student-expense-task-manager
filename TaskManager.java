import java.nio.file.Path;
import java.util.*;

/** Stores tasks and reports overdue items. */
public class TaskManager {
    private final Path taskFile;
    private final List<Task> tasks = new ArrayList<>();

    public TaskManager(Path dataDir) {
        this.taskFile = dataDir.resolve("tasks.csv");
        for (String line : FileStorage.readLines(taskFile)) {
            try { tasks.add(Task.fromCsv(line)); }
            catch (RuntimeException e) { System.out.println("Skipping bad task line: " + line); }
        }
    }

    public void add(Task t) { tasks.add(t); save(); }

    /** Tasks sorted by due date (earliest first). */
    public List<Task> sortedByDueDate() {
        List<Task> list = new ArrayList<>(tasks);
        list.sort(Comparator.comparing(Task::getDueDate));
        return list;
    }

    public List<Task> overdue() {
        List<Task> list = new ArrayList<>();
        for (Task t : sortedByDueDate()) if (t.isOverdue()) list.add(t);
        return list;
    }

    /** Marks the task at the given position in the sorted list as done. */
    public boolean markDone(int position) {
        List<Task> sorted = sortedByDueDate();
        if (position < 1 || position > sorted.size()) return false;
        sorted.get(position - 1).markDone();
        save();
        return true;
    }

    private void save() {
        List<String> lines = new ArrayList<>();
        lines.add("# dueDate,done,title");
        for (Task t : tasks) lines.add(t.toCsv());
        FileStorage.writeLines(taskFile, lines);
    }
}
