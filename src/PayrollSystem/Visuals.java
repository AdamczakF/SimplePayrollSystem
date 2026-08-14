package PayrollSystem;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.math.RoundingMode;

public class Visuals {
    public static final String RESET  = "\u001B[0m";
    public static final String RED    = "\u001B[31m";
    public static final String GREEN  = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BOLD = "\u001B[1m";
    public static final String ITALIC = "\u001B[3m";

    public static String currencyFormat(Number value)
    {
        if(value == null)
        {
            value = 0;
        }
        DecimalFormat formatter = new DecimalFormat("#,##0.00");
        formatter.setRoundingMode(RoundingMode.HALF_UP);
        return formatter.format(value);
    }
}