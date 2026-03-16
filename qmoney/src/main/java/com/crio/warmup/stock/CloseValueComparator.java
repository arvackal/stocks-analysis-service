package com.crio.warmup.stock;

import java.util.Comparator;
import com.crio.warmup.stock.dto.TiingoCandle;

public class CloseValueComparator implements Comparator<TiingoCandle>{

    @Override
    public int compare(TiingoCandle arg0, TiingoCandle arg1) {
        // TODO Auto-generated method stub
        return Double.compare(arg0.getClose(), arg1.getClose());
    }
    
}