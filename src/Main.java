import expense.Expense;
import expense.ExpenseManager;
import observers.BalanceSheet;
import split.Split;
import split.SplitFactory;
import transactions.Transaction;
import user.User;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class Main{
    static void main(String[] args) {
        User riyaz = new User("Riyaz","riyaz@gmail.com");
        User rafi = new User("Rafi","rafi@gmail.com");
        User raks = new User("Rakesh","rakesh@gmail.com");

        ExpenseManager expenseManager = new ExpenseManager();
        BalanceSheet balanceSheet = new BalanceSheet();
        expenseManager.addObserver(balanceSheet);

        List<User> participants = new ArrayList<>();
        participants.add(riyaz);
        participants.add(rafi);
        participants.add(raks);

        Split equalSplit = SplitFactory.createSplit("equal");
        double dinnerAmount = 300;
        Map<String,Object> dinnerSplitDetails = new HashMap<>();
        Map<User, Double> dinnerShares = equalSplit.calculateSplit(dinnerAmount,participants, dinnerSplitDetails);
        Expense dinnerExpense = new Expense("Ate dinner in town", dinnerAmount, riyaz, participants, dinnerShares);
        expenseManager.addExpense(dinnerExpense);

        Map<String,Object> percentageSplitDetails = new HashMap<>();
        Map<User,Double> percentages  =new HashMap<>();
        percentages.put(riyaz,30.0);
        percentages.put(raks,35.0);
        percentages.put(rafi,35.0);
        percentageSplitDetails.put("percentages",percentages);
        Split percentageSplit = SplitFactory.createSplit("percentage");
        double movieTicketsAmount = 600.0;
        Map<User,Double> movieShares = percentageSplit.calculateSplit(movieTicketsAmount,participants,percentageSplitDetails);
        Expense movieExpense = new Expense("Went to a movie",movieTicketsAmount,rafi,participants,movieShares);
        expenseManager.addExpense(movieExpense);

        System.out.println("Individual balances : ");
        System.out.println("Riyaz's total balance : " + balanceSheet.getTotalBalance(riyaz));
        System.out.println("Rafi's total balance : " + balanceSheet.getTotalBalance(rafi));
        System.out.println("Raks's total balance : " + balanceSheet.getTotalBalance(raks));

        List<Transaction> simplifiedTransactions = balanceSheet.getSimplifiedTransactions();
        System.out.println(simplifiedTransactions);
        System.out.println(balanceSheet.getOptimalMinimumSettlements());
    }

}