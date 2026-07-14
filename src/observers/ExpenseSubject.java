package observers;

import expense.Expense;

public interface ExpenseSubject{
    void addObserver(ExpenseObserver observer);
    void removeObserver(ExpenseObserver observer);
    void notifyExpenseUpdated(Expense expense);
    void notifyExpenseAdded(Expense expense);
}