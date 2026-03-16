
package com.crio.warmup.stock.portfolio;

import static java.time.temporal.ChronoUnit.DAYS;
import static java.time.temporal.ChronoUnit.SECONDS;
import java.io.IOException;
import java.net.URISyntaxException;
import com.crio.warmup.stock.dto.AnnualizedReturn;
import com.crio.warmup.stock.dto.Candle;
import com.crio.warmup.stock.dto.PortfolioTrade;
import com.crio.warmup.stock.dto.TiingoCandle;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import org.springframework.web.client.RestTemplate;

public class PortfolioManagerImpl implements PortfolioManager {

  private static String token = "6b12b042c6c85a41e51bf8b3050f51cc031e52df";
  private RestTemplate restTemplate;
  // Caution: Do not delete or modify the constructor, or else your build will break!
  // This is absolutely necessary for backward compatibility

  protected PortfolioManagerImpl(RestTemplate restTemplate) {
    this.restTemplate = restTemplate;
  }

  static Double getOpeningPriceOnStartDate(List<Candle> candles) {
    return candles.get(0).getOpen();
 }


 public static Double getClosingPriceOnEndDate(List<Candle> candles) {
    return candles.get(candles.size() - 1).getClose();
 }

  public static AnnualizedReturn calculateAnnualizedReturnPerTrade(LocalDate endDate,
      PortfolioTrade trade, Double buyPrice, Double sellPrice) {

      double totalReturn = (sellPrice - buyPrice) / buyPrice;

      double totalYears = trade.getPurchaseDate().until(endDate, ChronoUnit.DAYS) / 365.24;
      
      Double annualizedReturn = Math.pow((1 + totalReturn), (1 / totalYears)) - 1;
     System.out.println("Total Return: " + totalReturn + " Total years: " + totalYears + " Annual Returns " + annualizedReturn);
      return new AnnualizedReturn(trade.getSymbol(), annualizedReturn, totalReturn);
  }

  //TODO: CRIO_TASK_MODULE_REFACTOR
  // 1. Now we want to convert our code into a module, so we will not call it from main anymore.
  //    Copy your code from Module#3 PortfolioManagerApplication#calculateAnnualizedReturn
  //    into #calculateAnnualizedReturn function here and ensure it follows the method signature.
  // 2. Logic to read Json file and convert them into Objects will not be required further as our
  //    clients will take care of it, going forward.

  // Note:
  // Make sure to exercise the tests inside PortfolioManagerTest using command below:
  // ./gradlew test --tests PortfolioManagerTest

  //CHECKSTYLE:OFF

  public List<AnnualizedReturn> calculateAnnualizedReturn(List<PortfolioTrade> portfolioTrades,
      LocalDate endDate) {

        List<Candle> candles = new ArrayList<Candle>();
        List<AnnualizedReturn> annualizedReturns = new ArrayList<>();
    
        for(PortfolioTrade trade: portfolioTrades){
          LocalDate date = endDate;
    
          while(true){

            try{
              candles = getStockQuote(trade.getSymbol(), trade.getPurchaseDate(), date);
            }catch(JsonProcessingException e){
              System.out.println(e.toString());
            }

            if(candles != null && !candles.isEmpty())
              break;
    
            date = date.minusDays(1);
          }
    
          Double closingPriceEndDate = getClosingPriceOnEndDate(candles);
          Double openingPriceStartDate = getOpeningPriceOnStartDate(candles);
    
          AnnualizedReturn annualizedReturn = calculateAnnualizedReturnPerTrade(endDate, trade, openingPriceStartDate, closingPriceEndDate);
          annualizedReturns.add(annualizedReturn);
        }
    
        annualizedReturns.sort(Comparator.comparing(AnnualizedReturn::getAnnualizedReturn).reversed());
    
        return annualizedReturns;
  }

  private Comparator<AnnualizedReturn> getComparator() {
    return Comparator.comparing(AnnualizedReturn::getAnnualizedReturn).reversed();
  }

  //CHECKSTYLE:OFF

  // TODO: CRIO_TASK_MODULE_REFACTOR
  //  Extract the logic to call Tiingo third-party APIs to a separate function.
  //  Remember to fill out the buildUri function and use that.


  public List<Candle> getStockQuote(String symbol, LocalDate from, LocalDate to)
      throws JsonProcessingException {

    List<Candle> candles = new ArrayList<>();

    String url = "https://api.tiingo.com/tiingo/daily/";

    //LocalDate startDate = trade.getPurchaseDate();
    if (from.isAfter(to)) {
      throw new RuntimeException("Invalid Date Range: " + symbol);
    }

    String finalUrl = buildUri(symbol, to, token);
    System.out.println("Final URL: " + finalUrl);
   
    Candle[] response = restTemplate.getForObject(finalUrl, TiingoCandle[].class);
    candles = Arrays.asList(response);

    return candles;
  }

  protected String buildUri(String symbol, LocalDate startDate, String token) {
       String uriTemplate = "https://api.tiingo.com/tiingo/daily/";

       String finalUrl = uriTemplate + symbol + "/prices?startDate=" + startDate + "&endDate=" + startDate + "&token=" + token;
   
       return finalUrl;
  }

  public static String getToken() {
    return token;
  }


  public static void setToken(String token) {
    PortfolioManagerImpl.token = token;
  }
}
