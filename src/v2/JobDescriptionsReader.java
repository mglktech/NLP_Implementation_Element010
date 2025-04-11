package v2;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;

import java.io.FileReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

public class JobDescriptionsReader
{
    private String dir = "./src/archives/job_descriptions.csv";
    public List<JobDescription> jobDescriptions = new ArrayList<>();
    public static JobDescription getRandomJobDescription() {
        String dir = "./src/archives/job_descriptions.csv";
        JobDescription output = null;
        try {
            Reader r = new FileReader(dir);
            Iterable<CSVRecord> records = CSVFormat.EXCEL.parse(r);
            int max = 10000;
            int randomIndex = new Random().nextInt(max);
            int count=0;
            for (CSVRecord record : records) {
                if(count == randomIndex) {
                    // get the array for this row, create a new JobDescription from it
                    output = new JobDescription(record.values());
                    // then break from the loop
                    break;
                }
                count++;
            }

        }
        catch(Exception e) {
            e.printStackTrace();
        }
        return output;
    }

    public void readFile() {
        try {
            Reader r = new FileReader(dir);
            //BufferedReader br = new BufferedReader(new FileReader(dir));
            // https://commons.apache.org/proper/commons-csv/apidocs/index.html
            Iterable<CSVRecord> records = CSVFormat.EXCEL.parse(r);
            //long size = StreamSupport.stream(records.spliterator(), false).count();
            int count=0;
            Ui.reprint(true);
            for (CSVRecord record : records) {
                count+=1;
                Ui.print("Reading Job Offers... ("+count+")");
                String[] data = record.values();
                jobDescriptions.add(new JobDescription(data));
            }
            Ui.reprint(false);
//            String[] headers = br.readLine().split(","); // the first line is the headers
//            String line = br.readLine();
//            while (line != null) {
//
//                String[] data = line.split(",");
//                jobDescriptions.add(new JobDescription(data));
//                line = br.readLine();
//            }
        }
        catch(Exception e) {
            e.printStackTrace();
        }
    }
    public JobDescriptionsReader() {
        readFile();
    }
}