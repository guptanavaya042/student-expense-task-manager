/* Quick summary of data/expenses.csv: count, total, average and largest expense.
 * Build: gcc -o summary tools/summary.c
 * Run:   ./summary            (from the project root)
 */
#include <stdio.h>
#include <string.h>

int main(void) {
    FILE *fp = fopen("data/expenses.csv", "r");
    if (fp == NULL) {
        printf("Could not open data/expenses.csv\n");
        return 1;
    }

    char line[256], date[16], category[64], note[128];
    char largest_category[64] = "";
    double amount, total = 0.0, largest = 0.0;
    int count = 0;

    while (fgets(line, sizeof(line), fp) != NULL) {
        if (line[0] == '#' || line[0] == '\n') continue;
        note[0] = '\0';
        if (sscanf(line, "%15[^,],%63[^,],%lf,%127[^\n]", date, category, &amount, note) >= 3) {
            total += amount;
            count++;
            if (amount > largest) {
                largest = amount;
                strcpy(largest_category, category);
            }
        }
    }
    fclose(fp);

    if (count == 0) {
        printf("No expenses recorded.\n");
        return 0;
    }
    printf("Expenses recorded : %d\n", count);
    printf("Total spent       : %.2f\n", total);
    printf("Average expense   : %.2f\n", total / count);
    printf("Largest expense   : %.2f (%s)\n", largest, largest_category);
    return 0;
}
