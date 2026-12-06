package pkg123vcf;

/**
 * @author Milad Eidi
 */

public class NumericAction {

    String action;
    double number;
    int comparisonScenario;
    String numericActionName;

    public NumericAction() {
    }

    public void setNumericActionName(String numericActionName) {
        this.numericActionName = numericActionName;
    }

    public String getNumericActionName() {
        return numericActionName;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
        preprocess();
    }

    public double getNumber() {
        return number;
    }

    public void setNumber(double number) {
        this.number = number;
    }

    private void preprocess() {
        switch (action) {
            case "=":
                comparisonScenario = 1;
                break;
            case ">":
                comparisonScenario = 2;
                break;
            case "<":
                comparisonScenario = 3;
                break;
            case "=<":
            case "<=":
                comparisonScenario = 4;
                break;
            case "=>":
            case ">=":
                comparisonScenario = 5;
                break;
            default:
                comparisonScenario = -1;
                break;
        }
    }

    public boolean doCompare(Double variantValue) {
        if (variantValue == 0.123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789) {
            return true;
        }
        switch (comparisonScenario) {
            case 1:
                return variantValue == number;
            case 2:
                return variantValue > number;
            case 3:
                return variantValue < number;
            case 4:
                return variantValue <= number;
            case 5:
                return variantValue >= number;
            default:
                break;
        }
        return true;
    }
}
