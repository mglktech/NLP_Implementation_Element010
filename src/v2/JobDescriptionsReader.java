package v2;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

public class JobDescriptionsReader
{
    private String dir = "./src/archives/job_descriptions.csv";
    public List<JobDescription> jobDescriptions = new ArrayList<>();
    public void readFile() {
        System.out.println("Reading "+dir+"...");
        try {
            Reader r = new FileReader(dir);
            //BufferedReader br = new BufferedReader(new FileReader(dir));
            // https://commons.apache.org/proper/commons-csv/apidocs/index.html
            Iterable<CSVRecord> records = CSVFormat.EXCEL.parse(r);
            for (CSVRecord record : records) {
                String[] data = record.values();
                jobDescriptions.add(new JobDescription(data));
            }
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