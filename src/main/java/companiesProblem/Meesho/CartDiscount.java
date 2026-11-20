package companiesProblem.Meesho;

import java.util.Map;

public class CartDiscount {
    public static void applyDiscountOnCart(Cart cart, Coupon coupon, Map<String, Product> products) {
        Map<String, Integer> productQuantityMap = cart.productQuantityMap;

        Double finalAmount = 0.0;
        for (Map.Entry<String, Integer> entry : productQuantityMap.entrySet()) {
            String productId = entry.getKey();
            Integer productQuantity = entry.getValue();
            Double productPrice = products.get(productId).productPrice;
            finalAmount += productQuantity * productPrice;
        }

        if (finalAmount < coupon.minPurchaseValue) {
            System.out.println("Mini purchase value");
            return;
        }

        Double discountAmmout = 0.0;
        if (coupon.type.equals(CouponDiscountType.FLAT)) {
            discountAmmout = coupon.maxDiscountValue;
        }

        if (coupon.type.equals(CouponDiscountType.PERCENTAGE)) {
            discountAmmout = finalAmount * coupon.percentage;
        }

        Double discount = Math.min(discountAmmout, coupon.maxDiscountValue);

        cart.setCoupon(coupon);
        System.out.println("Original Amount: " + finalAmount);
        System.out.println("Discount Applied: " + discount);

        System.out.println("Final Amount: " + (finalAmount - discount));

    }
}
