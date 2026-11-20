package altlassian;

import java.util.HashMap;
import java.util.TreeSet;

public class RunningCommodityPriceImplementation implements RunningCommodityPrice {

    public static HashMap<Integer,Integer>timeStampToPriceCache=new HashMap<>();

    public static Integer priceCache=-1;
    HashMap<Integer, StockPrice> TimeStampToStockPriceMap = new HashMap<>();
    TreeSet<StockPrice> stockSet = new TreeSet<>((stockA, stockB) -> {
        if (stockA.price != stockB.price) {
            return Integer.compare(stockA.price, stockB.price);
        }

        return Integer.compare(stockA.timestamp, stockB.timestamp);
    });

    @Override
    public void upsertCommodityPrice(int timestamp, int commodityPrice) {
        invalidateCache();
        if (TimeStampToStockPriceMap.containsKey(timestamp)) {
            StockPrice stockPrice = TimeStampToStockPriceMap.get(timestamp);
            stockSet.remove(stockPrice);
        }

        StockPrice newStockPrice= new StockPrice(timestamp, commodityPrice);
        stockSet.add(newStockPrice);
        TimeStampToStockPriceMap.put(timestamp,newStockPrice);

    }

    private void invalidateCache() {
        priceCache=-1;
    }

    @Override
    public int getMaxCommodityPrice() {
        if(priceCache>=0){
            return priceCache;
        }
        if(stockSet.isEmpty()){
            return -1;
        }
        Integer stockPriceValue= stockSet.last().price;
        priceCache=stockPriceValue;
        return priceCache;
    }
}
