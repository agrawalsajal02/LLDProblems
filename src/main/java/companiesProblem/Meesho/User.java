package companiesProblem.Meesho;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class User {
    String name;
    Set<Coupon> coupenSet;
    List<Cart> cartList;

    public User(String name) {
        this.name = name;
        this.coupenSet = new HashSet<>();
        this.cartList =  new ArrayList<>();
    }

    public void addCoupon(Coupon coupon) {
        coupenSet.add(coupon);
    }

    public void addCart(Cart cart) {
        cartList.add(cart);
    }
}
