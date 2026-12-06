// Shahina
package service;
//strategy 1: no discount
public class NoDiscountPricing implements PricingStrategy {
    @Override
    public double applyDiscount(double baseCost, long nights) {
        return baseCost;
    }
}
