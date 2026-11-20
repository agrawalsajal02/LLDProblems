package companiesProblem.Meesho;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class CouponFactory {
    public static Coupon getCoupon(CouponDiscountType type, String[] tasks) throws ParseException {
        switch(type){
            case CouponDiscountType.FLAT -> {
//                Input Format 2: CREATE_COUPON <coupon_code> <discount_type: flat> <discount_value> <min_purchase_value> <expiry_date>
                String couponCode= tasks[1];
                Double discountValue= Double.valueOf(tasks[3]);
                Double minPurchaseValue= Double.valueOf(tasks[4]);
                SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd");
                Date d = f.parse(tasks[5]);
                Long expiryDate= d.getTime();
                return new Coupon(couponCode,
                        0.0,
                        CouponDiscountType.FLAT,
                        discountValue,
                        minPurchaseValue,
                        expiryDate );
            }

            case CouponDiscountType.PERCENTAGE -> {

                        String couponCode= tasks[1];
                        Double percentage= Double.valueOf(tasks[3]);
                        Double maxDiscountValue= Double.valueOf(tasks[4]);
                       Double minPurchaseValue= Double.valueOf(tasks[5]);

                SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd");

                Date d = f.parse(tasks[6]);
                Long expiryDate= d.getTime();

                return new Coupon(couponCode,
                        percentage,
                        CouponDiscountType.PERCENTAGE ,
                        maxDiscountValue,
                        minPurchaseValue,
                        expiryDate);
            }
        }

        throw  new IllegalArgumentException("Invalid Coupon type");
    }
}
