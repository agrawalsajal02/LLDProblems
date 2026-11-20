package companiesProblem.Meesho;


import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

public class CouponManagementSystem {
    Map<String, User> users;
    Map<String, Product> products;
    Map<String, Double> productQuantityMap;
    Map<String, Coupon> coupons;
    Map<String, Cart> cartMap;

    public CouponManagementSystem() {
        this.users = new HashMap<>();
        this.products = new HashMap<>();
        this.productQuantityMap = new HashMap<>();
        this.coupons = new HashMap<>();
        this.cartMap = new HashMap<>();
    }

    public void addProduct(String productId, String productName, String productPrice, String productQuantity) {
        Product product = new Product(productId, productName, productPrice);
        products.put(productId, product);
        productQuantityMap.put(productId, Double.valueOf(productQuantity));
        System.out.println("Product added successfully");
    }

    public void addCoupon(Coupon coupon) {
        coupons.put(coupon.coupon_code, coupon);
        System.out.println("Coupon created successfully");
    }

    public void addCart(String cartId, String productIdValue, String productQuantityValue) {
        if (!products.containsKey(productIdValue)) {
            System.out.println("Product not found");
            return;
        }
        Cart cart = cartMap.getOrDefault(cartId, new Cart(cartId));
        cart.addProduct(productIdValue, Integer.valueOf(productQuantityValue));
        cartMap.put(cartId,cart);
        System.out.println("Products added to cart");
    }

    public void applyCouponOnCart(String cartId, String couponId) {
        if(!cartMap.containsKey(cartId)){
            System.out.println("Cart not found");
            return;
        }

        Cart cart = cartMap.get(cartId);
        Coupon coupon = coupons.get(couponId);

        Long expiryDate = coupon.expiry_date;
        Long epochMilli = Instant.now().toEpochMilli();

        if(expiryDate<epochMilli){
            System.out.println("Coupon expired");
            return;
        }


        CartDiscount.applyDiscountOnCart(cart,coupon,products);
    }

    public void completePurchase(String userId, String cartIdValues) {

        Cart cart = cartMap.get(cartIdValues);
        User user = users.computeIfAbsent(userId,k->new User(userId));

        if(cart.coupon!=null){
            user.addCoupon(cart.coupon);
        }

        user.addCart(cart);
        cartMap.remove(cartIdValues);
        System.out.println("Order placed successfully");

    }
}
