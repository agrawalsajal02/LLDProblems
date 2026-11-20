package companiesProblem.Meesho;

import java.util.HashMap;
import java.util.Map;

public class Cart {
    String cartId;
    Map<String,Integer> productQuantityMap;
    Coupon coupon;

    public Cart(String cartId) {
        this.cartId=cartId;
        productQuantityMap=new HashMap<>();
    }

    public void addProduct(String productIdValue, Integer productQuantityValue) {
        Integer quantity = productQuantityMap.get(productIdValue);
        if(quantity==null){
            productQuantityMap.put(productIdValue,productQuantityValue);
        }else{
            productQuantityMap.put(productIdValue,quantity+productQuantityValue);
        }
    }

    public void setCoupon(Coupon coupon) {
        this.coupon = coupon;
    }
}
