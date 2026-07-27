package main;

import edu.princeton.cs.algs4.In;

import java.util.Collection;
import java.util.TreeMap;

/**
 * An object that provides utility methods for making queries on the
 * Google NGrams dataset (or a subset thereof).
 *
 * An NGramMap stores pertinent data from a "words file" and a "counts
 * file". It is not a map in the strict sense, but it does provide additional
 * functionality.
 *
 * @author Josh Hug
 */
public class NGramMap {
    TimeSeries yearHistory = new TimeSeries();
    TreeMap<String, TimeSeries> worldHistory = new TreeMap<>();
    /**
     * Constructs an NGramMap from WORDHISTORYFILENAME and YEARHISTORYFILENAME.
     */
    public NGramMap(String wordHistoryFilename, String yearHistoryFilename) {
        In worldHistoryReader = new In(wordHistoryFilename);
        In yearHistoryReader = new In(yearHistoryFilename);
        while (!worldHistoryReader.isEmpty()) {
            String word = worldHistoryReader.readString();
            int year = worldHistoryReader.readInt();
            Double count = worldHistoryReader.readDouble();
            worldHistoryReader.readInt(); //throws away the last entry

            if (!worldHistory.containsKey(word)) {
                TimeSeries temp = new TimeSeries();
                temp.put(year, count);
                worldHistory.put(word, temp);
            } else {
                worldHistory.get(word).put(year, count);
            }
        }
        //start the yearHistory one
        while (yearHistoryReader.hasNextLine()) {
            String line = yearHistoryReader.readLine();
            String[] split = line.split(",");
            int year = Integer.parseInt(split[0]);
            Double count = Double.parseDouble(split[1]);
            yearHistory.put(year, count);

        }

    }

    /**
     * Provides the history of WORD between STARTYEAR and ENDYEAR, inclusive of both ends. The
     * returned TimeSeries should be a copy, not a link to this NGramMap's TimeSeries. In other
     * words, changes made to the object returned by this function should not also affect the
     * NGramMap. This is also known as a "defensive copy". If the word is not in the data files,
     * returns an empty TimeSeries.
     */
    public TimeSeries countHistory(String word, int startYear, int endYear) {
        TimeSeries copy = new TimeSeries();
        if (!worldHistory.containsKey(word)) {
            return copy;
        }
        TimeSeries tempts = worldHistory.get(word);
        for (int year: tempts.keySet()) {
            if (year >= startYear && year <= endYear) {
                copy.put(year, tempts.get(year));
            }
        }
        return copy;
    }

    /**
     * Provides the history of WORD. The returned TimeSeries should be a copy, not a link to this
     * NGramMap's TimeSeries. In other words, changes made to the object returned by this function
     * should not also affect the NGramMap. This is also known as a "defensive copy". If the word
     * is not in the data files, returns an empty TimeSeries.
     */
    public TimeSeries countHistory(String word) {
        TimeSeries copy = new TimeSeries();
        if (!worldHistory.containsKey(word)) {
            return copy;
        }
        TimeSeries tempts = worldHistory.get(word);
        for (int year: tempts.keySet()) {
            copy.put(year, tempts.get(year));
        }
        return copy;
    }

    /**
     * Returns a defensive copy of the total number of words recorded per year in all volumes.
     */
    public TimeSeries totalCountHistory() {
        TimeSeries copy = new TimeSeries();
        for (int year : yearHistory.keySet()) {
            copy.put(year, yearHistory.get(year));
        }
        return copy;
    }

    /**
     * Provides a TimeSeries containing the relative frequency per year of WORD between STARTYEAR
     * and ENDYEAR, inclusive of both ends. If the word is not in the data files, returns an empty
     * TimeSeries.
     */
    public TimeSeries weightHistory(String word, int startYear, int endYear) {
        //worldHistory maps word --> time series which is a map (year, count), so need to get
        //word --> count by getting the time series value within year bounds
        TimeSeries copy = new TimeSeries();
        if (!worldHistory.containsKey(word)) {
            return copy;
        } else {
            TimeSeries tempts = worldHistory.get(word);
            for (int year : tempts.keySet()) {
                Double totalWords = yearHistory.get(year);
                if (year <= endYear && year >= startYear) {
                    copy.put(year, tempts.get(year) / totalWords);
                }
            }
            return copy;
        }
    }

    /**
     * Provides a TimeSeries containing the relative frequency per year of WORD compared to all
     * words recorded in that year. If the word is not in the data files, returns an empty
     * TimeSeries.
     */
    public TimeSeries weightHistory(String word) {
        TimeSeries copy = new TimeSeries();
        if (!worldHistory.containsKey(word)) {
            return copy;
        } else {
            TimeSeries tempts = worldHistory.get(word);
            for (int year : tempts.keySet()) {
                Double totalWords = yearHistory.get(year);
                copy.put(year, tempts.get(year) / totalWords);
            }
            return copy;
        }
    }

    /**
     * Provides the summed relative frequency per year of all words in WORDS between STARTYEAR and
     * ENDYEAR, inclusive of both ends. If a word does not exist in this time frame, ignore it
     * rather than throwing an exception.
     */
    public TimeSeries summedWeightHistory(Collection<String> words, int startYear, int endYear) {
        TimeSeries copy = new TimeSeries();
        for (String word : words) {
            TimeSeries tempts = weightHistory(word, startYear, endYear);
            for (int year : tempts.keySet()) {
                if (copy.containsKey(year)) {
                    copy.put(year, copy.get(year) + tempts.get(year));
                } else {
                    copy.put(year, tempts.get(year));
                }
            }

        }
        return copy;
    }

    /**
     * Returns the summed relative frequency per year of all words in WORDS. If a word does not
     * exist in this time frame, ignore it rather than throwing an exception.
     */
    public TimeSeries summedWeightHistory(Collection<String> words) {

        TimeSeries copy = new TimeSeries();
        for (String word : words) {
            TimeSeries tempts = weightHistory(word);
            for (int year : tempts.keySet()) {
                if (copy.containsKey(year)) {
                    copy.put(year, copy.get(year) + tempts.get(year));
                } else {
                    copy.put(year, tempts.get(year));
                }
            }

        }
        return copy;
    }
}
