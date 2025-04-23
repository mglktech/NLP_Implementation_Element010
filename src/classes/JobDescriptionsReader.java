package classes;
import java.io.*;
import java.util.List;
import java.util.Random;

public class JobDescriptionsReader
{
//    private String dir = "./src/archives/job_descriptions.csv";
//    public List<JobDescription> jobDescriptions = new ArrayList<>();

//    public static void write(List<JobDescription> records) {
//        try {
//            File file = new File("./job_descriptions.dat");
//            FileOutputStream fos = new FileOutputStream(file);
//            ObjectOutputStream oos = new ObjectOutputStream(fos);
//            oos.writeObject(records);
//            oos.close();
//
//        }
//        catch(Exception e) {
//            e.printStackTrace();
//        }
//
//    }
//    public static List<JobDescription> parseTenK(String dir) {
//        List<JobDescription> tenK = new ArrayList<>();
//        try {
//            Reader r = new FileReader(dir);
//            Iterable<CSVRecord> records = CSVFormat.EXCEL.parse(r);
//            int max = 10000;
//            int count=0;
//            for (CSVRecord record : records) {
//                if(tenK.size() > max) {
//                    break;
//                }
//                tenK.add(new JobDescription(record.values()));
//                count++;
//            }
//
//        }
//        catch(Exception e) {
//            e.printStackTrace();
//        }
//        return tenK;
//    }
    public static JobDescription getRandomJobDescription() {
        String dir = "./data/job_descriptions.dat";
        JobDescription output = null;
        try {
            FileInputStream fis = new FileInputStream(dir);
            ObjectInputStream ois = new ObjectInputStream(fis);
            List<JobDescription> jobDescriptions = (List<JobDescription>) ois.readObject();
            int randomIndex = new Random().nextInt(jobDescriptions.size());
            output = jobDescriptions.get(randomIndex);
        }
        catch(Exception e) {
            e.printStackTrace();
        }
        return output;
    }

    /**
     * Reads Job Descriptions from JobDescriptions File.
     */
    public JobDescriptionsReader() {

    }
}