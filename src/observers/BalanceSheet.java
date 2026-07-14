package observers;

import expense.Expense;
import user.User;
import user.UserPair;

import java.util.HashMap;
import java.util.Map;

public class BalanceSheet implements ExpenseObserver{
    Map<UserPair,Double> balances = new HashMap<>();

    @Override
    public void onExpenseAdded(Expense expense) {
        updateBalances(expense);
    }

    @Override
    public void onExpenseUpdated(Expense expense) {
        updateBalances(expense);
    }
    public void updateBalances(Expense expense){
        User payer = expense.getPayer();
        Map<User,Double> shares = expense.getShares();
        for (Map.Entry<User,Double> entry : shares.entrySet()){
            if (!entry.equals(payer)){
                User participant = entry.getKey();
                Double amount = entry.getValue();
                UserPair pair = new UserPair(payer,participant);
                Double currentBalance = balances.getOrDefault(pair,0.0);
                balances.put(pair,amount + currentBalance);
            }
        }
    }
    public Double getBalance(User user1, User user2){
        UserPair pair1 = new UserPair(user1,user2);
        UserPair pair2 = new UserPair(user2, user1);
        Double balance1 = balances.getOrDefault(pair1,0.0);
        Double balance2 = balances.getOrDefault(pair2,0.0);
        return Math.abs(balance1-balance2);
    }
    public Double getTotalBalance(User user){
        double total = 0.0;
        for (Map.Entry<UserPair,Double> entry : balances.entrySet()){
            UserPair pair = entry.getKey();
            Double amount = entry.getValue();
            if (pair.getUser1().equals(user)){
                total-=amount;
            } else if (pair.getUser2().equals(user)) {
                total += amount;
            }
        }
        return total;
    }

}
