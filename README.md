# Student Expense & Task Manager

A console, menu-driven application that helps a student **track daily expenses, stay within a monthly budget and keep academic deadlines under control**. Written in Java using object-oriented design, with data saved to plain CSV/text files so nothing is lost between runs.

## Features
**Expenses**
- Add expenses with date, category, amount and note
- View expenses **sorted by date** or **by amount (highest first)**
- **Search** by category or note keyword
- Set a **monthly budget** and get warnings at 80% and alerts when exceeded
- **Monthly report** with category totals and percentages

**Tasks**
- Add tasks with due dates, view them sorted by deadline
- Mark tasks as done
- **Overdue alerts** shown automatically when the program starts

**General**
- Persistent storage in `data/` (CSV and text files)
- Input validation for dates, amounts and menu choices

## Technologies
| Language | Used for |
|----------|----------|
| Java | Main application (OOP, collections, file I/O, `java.time`) |
| Python | `tools/monthly_report.py` — text-bar spending report |
| C | `tools/summary.c` — fast summary of the expense file |

## Project Structure
```
student-expense-task-manager/
├── src/
│   ├── Main.java            # menu and user input
│   ├── Expense.java         # expense model
│   ├── Task.java            # task model
│   ├── ExpenseManager.java  # sorting, searching, budget logic
│   ├── TaskManager.java     # task logic and overdue detection
│   └── FileStorage.java     # reading/writing files
├── tools/
│   ├── monthly_report.py
│   └── summary.c
├── data/                    # sample data (expenses.csv, tasks.csv, budget.txt)
└── README.md
```

## OOP Concepts Used
- **Encapsulation** – private fields with getters in `Expense` and `Task`
- **Abstraction / separation of concerns** – models, managers, storage and UI are separate classes
- **Collections & algorithms** – `ArrayList`, `TreeMap`, comparator-based sorting, keyword search

## How to Run
Requires JDK 17 or later.
```bash
git clone https://github.com/guptanavaya042/student-expense-task-manager.git
cd student-expense-task-manager
mkdir out
javac -d out src/*.java
java -cp out Main
```
Run from the project root so the program finds the `data/` folder.

### Optional tools
```bash
python tools/monthly_report.py 2026-12     # Python report
gcc -o summary tools/summary.c && ./summary # C summary
```

## Sample Session
```
=== Student Expense & Task Manager ===
--- Expenses ---
1. Add expense        2. View by date      3. View by amount
...
Choose an option: 6
Month (YYYY-MM, blank = this month): 2026-12

Spending report for 2026-12
  Books           450.00  (41.1%)
  Entertainment   200.00  (18.3%)
  ...
```

## What I Learned
- Designing a program with several cooperating classes
- Reading and writing files safely and handling bad input
- Implementing sorting and searching with comparators

## Future Improvements
- Graphical interface (JavaFX) or a web front end
- Recurring expenses and task reminders
- Unit tests with JUnit

## Author
**Navaya Gupta** — B.Tech CSE, SRM Institute of Science and Technology
