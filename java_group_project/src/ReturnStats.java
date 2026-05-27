import java.util.ArrayList;

public class ReturnStats {
    public static double calculateAverage(ArrayList<Double> returnsList) {
        if (returnsList.isEmpty()) {
            return 0;
        }
        double sum = 0;
        for (double ret : returnsList) { // goes through the whole list
            sum += ret; // adds up all to sum
        }
        return sum / returnsList.size();
    }

    public static double calculatePositivePercentage(ArrayList<Double> returnsList) {
        if (returnsList.isEmpty()) {
            return 0;
        }
        int positiveCount = 0;
        for (double ret : returnsList) {
            if (ret > 0) {
                positiveCount++;
            }
        }
        return ((double) positiveCount / returnsList.size()) * 100;
    }
}
