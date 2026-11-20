package altlassian;

public interface RunningCommodityPrice {
    void upsertCommodityPrice(int timestamp, int commodityPrice);
    int getMaxCommodityPrice();
}
