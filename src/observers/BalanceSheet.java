package observers;

import expense.Expense;
import transactions.Transaction;
import user.User;
import user.UserPair;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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
            if (!entry.getKey().equals(payer)){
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
    public List<Transaction> getSimplifiedTransactions(){
        Map<User,Double> netBalances = new HashMap<>();
        for (Map.Entry<UserPair,Double> entry : balances.entrySet()){
            UserPair pair = entry.getKey();
            Double amount = entry.getValue();
            User debtor = pair.getUser1();
            User creditor = pair.getUser2();
            netBalances.put(debtor, netBalances.getOrDefault(debtor, 0.0) - amount);
            netBalances.put(creditor, netBalances.getOrDefault(creditor, 0.0) + amount);
        }
        List<User> creditors = new ArrayList<>();
        List<User> debitors = new ArrayList<>();
        for (Map.Entry<User,Double> entry : netBalances.entrySet()){
            User user = entry.getKey();
            Double amount = entry.getValue();
            if (amount < 0){
                debitors.add(user);
            }
            else if(amount > 0){
                creditors.add(user);
            }
        }
        List<Transaction> transactions  = new ArrayList<>();
        int creditorIndex = 0;
        int debitorIndex = 0;
        while(creditorIndex < creditors.size() && debitorIndex < debitors.size()){
            User debtor = debitors.get(debitorIndex);
            User creditor = creditors.get(creditorIndex);
            double creditorBalance = netBalances.get(creditor);
            double debitorBalance = netBalances.get(debtor);
            double transferAmount = Math.min(creditorBalance,Math.abs(debitorBalance));
            transactions.add(new Transaction(debtor,creditor,transferAmount));
            netBalances.put(debtor,debitorBalance + transferAmount);
            netBalances.put(creditor,creditorBalance - transferAmount);
            if(Math.abs(netBalances.get(debtor)) < 0.001){
                debitorIndex++;
            }
            else if(Math.abs(netBalances.get(creditor)) < 0.001){
                creditorIndex++;
            }

        }
        return transactions;
    }

    public int getOptimalMinimumSettlements(){
        Map<User,Double> netBalances = new HashMap<>();
        for (Map.Entry<UserPair, Double> entry : balances.entrySet()){
            UserPair pair = entry.getKey();
            double amount = entry.getValue();
            User debtor = pair.getUser1();
            User creditor = pair.getUser2();
            netBalances.put(debtor, netBalances.getOrDefault(debtor,0.0) - amount);
            netBalances.put(creditor, netBalances.getOrDefault(creditor,0.0) + amount);

        }
        List<Double> creditList = new ArrayList<>();
        List<User> allUsers = new ArrayList<>();
        for (Map.Entry<User,Double> entry : netBalances.entrySet()){
            if(Math.abs(entry.getValue()) > 0.001){
                allUsers.add(entry.getKey());
                creditList.add(entry.getValue());
            }
        }
        int n  = creditList.size();
        return subOptimalDfs(0, creditList, n);
    }

    private int subOptimalDfs(int currentUserIndex, List<Double> creditList, int n) {
        while (currentUserIndex < n && creditList.get(currentUserIndex) == 0){
            currentUserIndex++;
        }
        if(currentUserIndex == n) return  0;
        int cost = Integer.MAX_VALUE;
        for (int nextIndex = currentUserIndex + 1; nextIndex < n; nextIndex++) {
            if (creditList.get(currentUserIndex) * creditList.get(nextIndex) < 0){
                creditList.set(nextIndex, creditList.get(nextIndex) + creditList.get(currentUserIndex));
                cost = Math.min(cost, 1 + subOptimalDfs(currentUserIndex + 1,creditList,n));
                creditList.set(nextIndex, creditList.get(nextIndex) - creditList.get(currentUserIndex));
            }
        }
        return cost;
    }


}
