//Shahina
package service;
//formula: total = (nights x rate - discount) + tax
//discount rule comes from PricingStrategy given in constructor
public class PriceCalculator {
    public static final double TAX_RATE = 0.10;   // 10% tax
    private final PricingStrategy strategy;

    public PriceCalculator(PricingStrategy strategy) {
        this.strategy = strategy;
    }

    public double calculateTotal(double pricePerNight, long nights) {
        if (pricePerNight < 0 || nights <= 0) {
            throw new IllegalArgumentException("Price must be >= 0 and nights must be > 0.");
        }
        double base = pricePerNight * nights;
        double discounted = strategy.applyDiscount(base, nights);
        double withTax = discounted * (1 + TAX_RATE);
        return Math.round(withTax * 100.0) / 100.0;   // round to 2 decimals
    }
}
