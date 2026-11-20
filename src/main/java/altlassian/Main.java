package altlassian;

//
//interface RunningCommodityPrice {
//    void upsertCommodityPrice(int timestamp, int commodityPrice);
//    int getMaxCommodityPrice();
//}
//RunningCommodityPrice r = new RunningCommodityPrice();
//r.upsertCommodityPrice(4, 27);
//r.upsertCommodityPrice(6, 26);
//r.upsertCommodityPrice(9, 25);
//r.getMaxCommodityPrice();         // output should be 27 which is at timestamp 4
//r.upsertCommodityPrice(4, 28);    // timestamps can come out of order and there can be duplicates
//// the commodity price at timestamp 4 got updated to 28, so the max commodity price is 28
//r.getMaxCommodityPrice();         // output should be 28 from timestamp 4
//
//RunningCommodityPrice r = new RunningCommodityPrice();
//r.upsertCommodityPrice(4, 27);
//r.upsertCommodityPrice(6, 26);
//r.upsertCommodityPrice(9, 25);
//r.getMaxCommodityPrice();         // output should be 27 which is at timestamp 4
//r.upsertCommodityPrice(4, 24);    // timestamps can come out of order and there can be duplicates
//// the commodity price at timestamp 4 got updated to 24 so it is no longer the max commodity price
//r.getMaxCommodityPrice();         // output should be 26 from timestamp 6
//r.upsertCommodityPrice(6, 21);
//r.getMaxCommodityPrice();         // output should be 25 from timestamp 9

public class Main {
    static void main() {
        RunningCommodityPrice runningCommodityPrice= new RunningCommodityPriceImplementation();
        runningCommodityPrice.upsertCommodityPrice(4, 27);
        runningCommodityPrice.upsertCommodityPrice(6, 26);
        runningCommodityPrice.upsertCommodityPrice(9, 25);
        System.out.println(runningCommodityPrice.getMaxCommodityPrice());
             // output should be 27 which is at timestamp 4
        runningCommodityPrice.upsertCommodityPrice(4, 24);
        System.out.println(runningCommodityPrice.getMaxCommodityPrice());


        runningCommodityPrice.upsertCommodityPrice(6, 21);
        runningCommodityPrice.upsertCommodityPrice(6, 21);
        runningCommodityPrice.upsertCommodityPrice(6, 21);
        runningCommodityPrice.upsertCommodityPrice(6, 21);
        runningCommodityPrice.upsertCommodityPrice(6, 21);

        System.out.println(runningCommodityPrice.getMaxCommodityPrice());

    }

}
