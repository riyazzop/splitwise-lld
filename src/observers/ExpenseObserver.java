package observers;

import expense.Expense;

public interface ExpenseObserver {
    public void onExpenseAdded(Expense expense);
    public void onExpenseUpdated(Expense expense);
}
