package split;

import user.User;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EqualSplit implements  Split {
    @Override
    public Map<User, Double> calculateSplit(double amount, List<User> participants, Map<String, Object> splitDetails) {
        Map<User,Double> splits = new HashMap<>();
        double splitAmount = amount / participants.size();
        for (User user : participants){
            splits.put(user,splitAmount);
        }
        return  splits;
    }
}
