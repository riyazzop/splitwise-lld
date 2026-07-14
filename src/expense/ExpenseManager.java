package expense;

import observers.ExpenseObserver;
import observers.ExpenseSubject;

import java.util.ArrayList;
import java.util.List;

public class ExpenseManager implements ExpenseSubject {
    private List<ExpenseObserver> observers = new ArrayList<>();
    private List<Expense> expenses = new ArrayList<>();
    @Override
    public void addObserver(ExpenseObserver observer){
        observers.add(observer);
    }

    @Override
    public void removeObserver(ExpenseObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyExpenseUpdated(Expense expense) {
        for (ExpenseObserver observer : observers){
            observer.onExpenseUpdated(expense);
        }
    }

    @Override
    public void notifyExpenseAdded(Expense expense) {
        for (ExpenseObserver observer : observers){
            observer.onExpenseAdded(expense);
        }
    }
    public void addExpense(Expense expense){
        expenses.add(expense);
        notifyExpenseAdded(expense);
    }
    public  void updateExpense(Expense expense){
        for (int i = 0; i < expenses.size(); i++){
            if(expenses.get(i).getId().equals(expense.getId())){
                expenses.set(i,expense);
                notifyExpenseUpdated(expense);
                return;
            }
        }
        throw new IllegalArgumentException("Expense with ID : "+expense.getId() + " not found");

    }
    public  List<Expense> getExpenses(){
        return expenses;
    }

}
