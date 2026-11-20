package companiesProblem.Meesho;


public class Product {

    String productId;
    String productName;
    Double productPrice;

    public Product(String productId, String productName, String productPrice) {
        this.productId = productId;
        this.productName = productName;
        this.productPrice = Double.parseDouble(productPrice);
    }
}
