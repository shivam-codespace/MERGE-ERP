package in.merge_erp.app.enums;

import java.math.BigDecimal;

public enum Grade {
    A_PLUS("A+", 90, 100),
    A("A", 80, 89),
    B_PLUS("B+", 70, 79),
    B("B", 60, 69),
    C("C", 50, 59),
    D("D", 40, 49),
    F("F", 0, 39);
    
    private final String displayName;
    private final int minPercentage;
    private final int maxPercentage;
    
    Grade(String displayName, int minPercentage, int maxPercentage) {
        this.displayName = displayName;
        this.minPercentage = minPercentage;
        this.maxPercentage = maxPercentage;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public int getMinPercentage() {
        return minPercentage;
    }
    
    public int getMaxPercentage() {
        return maxPercentage;
    }
    
    public static Grade fromPercentage(BigDecimal percentage) {
        int percent = percentage.intValue();
        for (Grade grade : values()) {
            if (percent >= grade.minPercentage && percent <= grade.maxPercentage) {
                return grade;
            }
        }
        return F;
    }
}
