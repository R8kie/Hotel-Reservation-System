//Shahina
package service;
public interface PricingStrategy {
    //returns the cost after the discount has been applied
    double applyDiscount(double baseCost, long nights);
}
