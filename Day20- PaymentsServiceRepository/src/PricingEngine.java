public class PricingEngine {

    public double calculatePrice(double price, double discount) {

        if (price < 0 || discount < 0 || discount > 100) {
            throw new IllegalArgumentException("Invalid input");
        }

        return price - (price * discount / 100);
    }

    public double calculateFestiveDiscount(double price) {

        double discount = 20;

        return price - (price * discount / 100);
    }

    public static void main(String[] args) {

        PricingEngine engine = new PricingEngine();

        double finalPrice = engine.calculatePrice(1000, 10);

        System.out.println("Final Price: " + finalPrice);
    }
}