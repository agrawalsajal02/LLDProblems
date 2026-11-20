package companiesProblem.Meesho;

public class Coupon {
    String coupon_code;
    Double percentage;
    CouponDiscountType type;
    Double maxDiscountValue;
    Double minPurchaseValue;
    Long expiry_date;

    public Coupon(String couponCode, Double percentage, CouponDiscountType couponDiscountType,
                  Double maxDiscountValue, Double minPurchaseValue, Long expiryDate) {
        this.coupon_code = couponCode;
        this.percentage=   percentage;
        this.type=couponDiscountType;
        this.maxDiscountValue = maxDiscountValue;
        this.minPurchaseValue = minPurchaseValue;
        this.expiry_date = expiryDate;
    }

    public void setCoupon(Coupon coupon) {

    }
}
