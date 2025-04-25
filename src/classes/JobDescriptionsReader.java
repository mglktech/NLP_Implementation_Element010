package classes;
import java.io.*;
import java.util.List;
import java.util.Random;

public class JobDescriptionsReader
{
    /**
     * Finds a random job description from the precompiled job_descriptions data file
     * @return a random Job Description from ./data/job_descriptions.dat
     */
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
}