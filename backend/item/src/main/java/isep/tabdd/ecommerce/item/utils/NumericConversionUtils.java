package isep.tabdd.ecommerce.item.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class NumericConversionUtils {

    /**
     * Converts a BigDecimal to an integer representation with a specified number of decimal places.
     *
     * @param value         The BigDecimal value to be converted.
     * @param decimalPlaces The number of decimal places to use in the conversion.
     * @return The integer representation of the value, with the specified number of decimal places.
     */
    public static int bigDecimalToInt(BigDecimal value, int decimalPlaces) {
        BigDecimal scaleFactor = BigDecimal.TEN.pow(decimalPlaces);
        BigDecimal scaledValue = value.multiply(scaleFactor).setScale(0, RoundingMode.HALF_UP);
        return scaledValue.intValue();
    }

    /**
     * Converts an integer to a BigDecimal representation with a specified number of decimal places.
     *
     * @param value         The integer value to be converted.
     * @param decimalPlaces The number of decimal places to use in the conversion.
     * @return The BigDecimal representation of the value, with the specified number of decimal places.
     */
    public static BigDecimal intToBigDecimal(int value, int decimalPlaces) {
        BigDecimal scaleFactor = BigDecimal.TEN.pow(decimalPlaces);
        return BigDecimal.valueOf(value).divide(scaleFactor, decimalPlaces, RoundingMode.HALF_UP);
    }

}