package split;

public class SplitFactory {
    public static Split createSplit(String type){
        switch (type){
            case "equal":
                return new EqualSplit();
            case "percentage":
                return new PercentageSplit();
            default:
                throw  new IllegalArgumentException("Unknown split type : "+type);
        }
    }
}
