import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class MainFile {
    public static void main(String[] args) throws IOException {
    // read both files and store them in a arraylist separately
    ArrayList<VIX_Analysis.VIXFile> spxData = VIX_Analysis.readCSV("/Users/alexborges/IdeaProjects/java_group_project/src/spx_data.csv");
    ArrayList<VIX_Analysis.VIXFile> vixData = VIX_Analysis.readCSV("/Users/alexborges/IdeaProjects/java_group_project/src/vix_data.csv");


    System.out.println("\nVIX Data: ");
    for (VIX_Analysis.VIXFile record : vixData) {
        System.out.println("Date: " + record.date + " | Value: " + record.value);
    }

    //For loop to checks for date alignment at each index
    for(int i = 0; i < spxData.size(); i++) {
        if(!spxData.get(i).date.equals(vixData.get(i).date)) {
            System.out.println("Data mismatch at index " + i + ": " + spxData.get(i).date + " vs " + vixData.get(i).date);
        }
    }

    // Signal List
    ArrayList<Integer> signalList = new ArrayList<>();
    // Looping thru the data to calculate directions and build the signals
    for(int i = 1; i < spxData.size(); i++){
        boolean spxUP = spxData.get(i).value > spxData.get(i-1).value;
        boolean vixUP = vixData.get(i).value > vixData.get(i-1).value;

        boolean spxDown = spxData.get(i).value < spxData.get(i-1).value;
        boolean vixDown = vixData.get(i).value < vixData.get(i-1).value;

        if(spxUP && vixUP){
            signalList.add(1);
        } else if(spxDown && vixDown){
            signalList.add(0);
        } else{
            signalList.add(-1);
        }
    }


    // Identifying Streaks(1,2,3,4 days)
    int currentStreak = 0;
    int currentDownStreak = 0;

    Map<Integer, VIX_Analysis.PatternStats> predictiveMap = new HashMap<>();
    for(int k = 1; k <= 4; k++){
        predictiveMap.put(k, new VIX_Analysis.PatternStats(k));
    }

    System.out.println("\n--- Detecting Streaks");
    for (int i = 0; i < signalList.size();i++){
        if(signalList.get(i) == 1){
            currentStreak++;
            currentDownStreak = 0; // Reset downstreak because we hit an UP signal

            //Print out if we hit a streak of 1,2,3, or 4 days
            if(currentStreak >=1 && currentStreak <=4){
                if(i + 1 < spxData.size()){
                    System.out.println("Data: " + spxData.get(i + 1).date + " | Hit a consecutive UP streak of: " + currentStreak);
                }
            }
        } else{
            // The consecutive upstreak has been broken
            // checking for predictive forward data before resetting
            if(currentStreak >= 1 && currentStreak <= 4){
                VIX_Analysis.PatternStats stats = predictiveMap.get(currentStreak);

                // loop to calculate relative percentage returns 1-5 days into the future
                for(int horizon = 1; horizon <= 5; horizon++){
                    if(i + horizon < spxData.size()){
                        double initialvalue = spxData.get(i).value;
                        double futureValue = spxData.get(i + horizon).value;
                        double forwardReturn = ((futureValue - initialvalue) / initialvalue) * 100;


                        if(horizon == 1) stats.day1Returns.add(forwardReturn);
                        else if(horizon == 2) stats.day2Returns.add(forwardReturn);
                        else if(horizon == 3) stats.day3Returns.add(forwardReturn);
                        else if(horizon == 4) stats.day4Returns.add(forwardReturn);
                        else if(horizon == 5) stats.day5Returns.add(forwardReturn);
                    }
                }
            }
            // Handle the down signal tacking or complete reset
            if(signalList.get(i) == 0){
                // streak is broken beacause signal is 0 or -1, resets counter to 0
                currentDownStreak++;
                currentStreak = 0; // Reset Up streak because we hit a down streak
            } else {
                currentStreak = 0;
                currentDownStreak = 0;
            }
        }
    }
    System.out.println("\n--- Final Predictive Metrics Analysis");
    // Loop thru each treak length (1 to 4) stored in our map
    for(int length = 1; length <= 4; length++){
        VIX_Analysis.PatternStats stats = predictiveMap.get(length);
        System.out.println("\n================");
        System.out.println("Metrics for a " + length + "-Day Consecutve UP streak: ");
        System.out.println("\n================");

        // flor loop that evaluates each horizon day(1 to 5) individually
        for(int horizon = 1; horizon <= 5; horizon++){
            ArrayList<Double> currentHorizonReturn;

            if(horizon == 1) currentHorizonReturn = stats.day1Returns;
            else if(horizon == 2) currentHorizonReturn = stats.day2Returns;
            else if(horizon == 3) currentHorizonReturn = stats.day3Returns;
            else if(horizon == 4) currentHorizonReturn = stats.day4Returns;
            else currentHorizonReturn = stats.day5Returns;

            int totalOccurences = currentHorizonReturn.size();

            if(totalOccurences == 0){
                System.out.println("Day" + horizon + "Horizon: No data recorded.");
                continue;
            }
            double sum = 0;
            int positiveDays = 0;

            for(double fReturn :  currentHorizonReturn){
                sum += fReturn;
                if(fReturn > 0){
                    positiveDays++;
                }
            }
            double averageReturn = sum / totalOccurences;
            double winRate = ((double) positiveDays / (double) totalOccurences) * 100;

            System.out.printf("Day %d Horizon -> Average Return: %.3f%% | Win Rate: %.1f%% (Based on %d occurences)\n",
                    horizon, averageReturn, winRate, totalOccurences);
        }
    }
}
}
