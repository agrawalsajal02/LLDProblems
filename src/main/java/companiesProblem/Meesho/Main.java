package companiesProblem.Meesho;

import java.io.IOException;
import java.text.ParseException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws IOException, ParseException {

        //ADD_PRODUCT P1 Tshirt 1000 50
        //ADD_PRODUCT P2 Jeans 2000 30
        //CREATE_COUPON SUMMER30 percentage 30 500 1500 2024-12-31
        //CREATE_COUPON FLAT200 flat 200 1000 2024-12-31
        //ADD_TO_CART CART1 P1 2
        //ADD_TO_CART CART1 P2 1
        //APPLY_COUPON CART1 SUMMER30
        //COMPLETE_PURCHASE user1 CART1
        CouponManagementSystem couponManagementSystem = new CouponManagementSystem();

        while (true) {
            //Scanner
            Scanner s = new Scanner(System.in);
            String name = s.nextLine();                 // Reading input from STDIN
            String []tasks = name.split(" ");
            String operation = tasks[0];

            switch (operation) {
                case "ADD_PRODUCT":
                    String productId=tasks[1];
                    String productName=tasks[2];
                    String productPrice=tasks[3];
                    String productQuantity=tasks[4];
                    couponManagementSystem.addProduct(productId,productName,productPrice,productQuantity);
                    break;
                case "CREATE_COUPON":
                    String couponId=tasks[1];
                    CouponDiscountType type=CouponDiscountType.valueOf(tasks[2].toUpperCase());
                    Coupon coupon=CouponFactory.getCoupon(type,tasks);
                    couponManagementSystem.addCoupon(coupon);
                    break;
                case "ADD_TO_CART":
                    String cartId=tasks[1];
                    String productIdValue=tasks[2];
                    String productQuantityValue=tasks[3];
                    couponManagementSystem.addCart(cartId,productIdValue,productQuantityValue);
                    break;
                case "APPLY_COUPON":
                    String cartIdValue=tasks[1];
                    String coupenId =  tasks[2];
                    couponManagementSystem.applyCouponOnCart(cartIdValue,coupenId);
                    break;
                case "COMPLETE_PURCHASE":
                    String userId=tasks[1];
                    String cartIdValues=tasks[2];
                    couponManagementSystem.completePurchase(userId,cartIdValues);
                    break;
                default:
                    System.out.println("Invalid operation");
            }
        }

    }
}
