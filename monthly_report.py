"""Print a monthly spending report with text bars from data/expenses.csv.

Usage: python tools/monthly_report.py [YYYY-MM]
"""
import csv
import sys
from collections import defaultdict
from datetime import date
from pathlib import Path

DATA = Path(__file__).resolve().parent.parent / "data" / "expenses.csv"


def main():
    month = sys.argv[1] if len(sys.argv) > 1 else date.today().strftime("%Y-%m")
    totals = defaultdict(float)
    with open(DATA, newline="") as f:
        for row in csv.reader(line for line in f if not line.startswith("#")):
            if len(row) >= 3 and row[0].startswith(month):
                totals[row[1]] += float(row[2])
    if not totals:
        print(f"No expenses found for {month}.")
        return
    grand = sum(totals.values())
    print(f"Spending report for {month}\n")
    for category, amount in sorted(totals.items(), key=lambda kv: -kv[1]):
        bar = "#" * round(amount / grand * 30)
        print(f"{category:<14}{amount:>9.2f}  {bar}")
    print(f"{'TOTAL':<14}{grand:>9.2f}")


if __name__ == "__main__":
    main()
