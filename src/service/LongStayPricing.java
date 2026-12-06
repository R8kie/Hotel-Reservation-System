/** Shahina 
Strategy 2: 10% off when staying 7 nights or more */
package service;

public class LongStayPricing implements PricingStrategy {
    public static final int MIN_NIGHTS = 7;
    public static final double DISCOUNT = 0.10;

    @Override
    public double applyDiscount(double baseCost, long nights) {
        return nights >= MIN_NIGHTS ? baseCost * (1 - DISCOUNT) : baseCost;
    }
}
