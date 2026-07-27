package main;

import browser.NgordnetQuery;
import browser.NgordnetQueryHandler;

import java.util.List;

public class HistoryTextHandler extends NgordnetQueryHandler {
    NGramMap map;
    public HistoryTextHandler(NGramMap map) {
        this.map = map;
    }
    @Override
    public String handle(NgordnetQuery q) {
        List<String> words = q.words();
        String response = "";
        int startYear = q.startYear();
        int endYear = q.endYear();
        for (String word: words) {
            TimeSeries tempts = map.weightHistory(word, startYear, endYear);
            response += word + ": ";
            response += tempts.toString();
            response += "\n";
        }
        return response;
    }
}
