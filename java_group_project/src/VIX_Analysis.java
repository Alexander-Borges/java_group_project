import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class VIX_Analysis {
    // create a class so that we can store it as objects in our arraylist
    static class VIXFile {

        String date;
        double value;

        // constructor that stores date and value
        VIXFile(String date, double value) {
            this.date = date;
            this.value = value;
        }
    }

    static class PatternStats {
        int streakLength;
        ArrayList<Double> day1Returns = new ArrayList<>();
        ArrayList<Double> day2Returns = new ArrayList<>();
        ArrayList<Double> day3Returns = new ArrayList<>();
        ArrayList<Double> day4Returns = new ArrayList<>();
        ArrayList<Double> day5Returns = new ArrayList<>();

        PatternStats(int streakLength) {
            this.streakLength = streakLength;
        }
    }

    // a function to read files
    public static ArrayList<VIXFile> readCSV(String filePath) throws IOException {
        ArrayList<VIXFile> files = new ArrayList<>();
        BufferedReader br = new BufferedReader(new FileReader(filePath));
        String line = br.readLine();

        while ((line = br.readLine()) != null) {
            String[] parts = line.split(",");
            String date = parts[0].trim();
            double value = Double.parseDouble(parts[1].trim());
            files.add(new VIXFile(date, value));
        }
        br.close();
        return files;
    }



}
