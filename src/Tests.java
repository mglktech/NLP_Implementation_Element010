import v2.*;

import java.util.*;

public class Tests
{
    public static Sentence getRandomJobOffer() {
        JobDescriptionsReader reader = new JobDescriptionsReader();
        int random = new Random().nextInt(reader.jobDescriptions.size());
        JobDescription jd = reader.jobDescriptions.get(random);
        Tests.printJobDescription(jd);
        String sentenceString = String.join(" ", jd.job_title,jd.role,jd.job_description,jd.skills,
                jd.responsibilities);
        return new Sentence(sentenceString);

    }
    public static void printJobDescription(JobDescription jd) {
        Ui.println(" --- Job Description ---",false);
        Ui.println("Job Title: "+jd.job_title,false);
        Ui.println("Role: "+jd.role,false);
        Ui.println("Job Description: "+jd.job_description,false);
        Ui.println("Skills: "+jd.skills,false);
        Ui.println("Responsibilities: "+jd.responsibilities,false);
        Ui.println(" --- End Job Description --- ",false);

    }
    public static List<Map.Entry<Resume, Double>> sortScoresByScore(Hashtable<Resume, Double> scores) {
        return scores.entrySet()
                .stream()
                .sorted(Map.Entry.comparingByValue()).toList();

    }
    public static List<Map.Entry<Object, Double>> sortByValue(Hashtable<Object, Double> scores) {
        return scores.entrySet()
                .stream()
                .sorted(Map.Entry.comparingByValue()).toList();

    }
    public static List<Map.Entry<Object, Double>> _topN(List<Map.Entry<Object, Double>>sortedEntries, int n) {
        int size = sortedEntries.size();
        return sortedEntries.subList(size - n, size).reversed();
    }
    public static List<Map.Entry<Resume, Double>> topN(List<Map.Entry<Resume, Double>>sortedEntries, int n) {
        int size = sortedEntries.size();
        return sortedEntries.subList(size - n, size).reversed();
    }


    public static CorpusInstance loadCorpus() {
        CorpusInstance corpusInstance;
        try {
            corpusInstance = CorpusInstance.load("./src/bin/corpus.dat");
        }
        catch(Exception e) {
            Ui.println("Error loading CorpusInstance. A New CorpusInstance will be created.");
            // we need to build a corpus to create a corpus instance
            corpusInstance = new CorpusInstance();
            corpusInstance.Import("./src/archives/archive.zip");
            corpusInstance.save("./src/bin/corpus.dat");
        }
        Ui.println("CorpusInstance has "+ corpusInstance.getWordCount()+" words.");
        return corpusInstance;
    }
}
