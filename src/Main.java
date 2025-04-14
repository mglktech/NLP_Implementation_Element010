import classes.*;

import java.io.IOException;
import java.util.*;
import java.util.List;

public class Main {
    public static CorpusInstance corpusLoader() {
        String[] options = {"Load an existing Corpus", "Create a New Corpus"};
        int option = Ui.Menu(options);
        CorpusInstance ci = null;
        switch(option) {
            case 1:
                // Load an existing corpus
                // enter the path to a corpus binary
                // load the corpus binary at this path
                boolean valid = false;
                while(!valid) {
                    String path = Ui.input("Enter Corpus Directory Path: ");
                    try {
                        ci = CorpusInstance.load(path);
                        valid = true;
                    }
                    catch(Exception e) {
                        Ui.println("Invalid corpus directory path. try again.");
                    }
                }

                // Does a corpus exist at this location?



                break;
            case 2:
                // create a new corpus, go to go tp corpus menu where u can import data
                ci = new CorpusInstance();
                // it won't have any data in it, the user must be directed to import some data
                break;
            default:
                Ui.println("Invalid option");
                corpusLoader(); // re-run the corpus menu
        }
        return ci;

    }
    public static List<Map.Entry<Object, Double>> scoreJobOffer(Sentence jobOffer, CorpusInstance corpusInstance,
                                                             int max) {
        Hashtable<Resume, Double> resumeScores = new Hashtable<>();
        List<Map.Entry<Resume, Double>> entries = CorpusInstance.sortedByValue(resumeScores);
        return CorpusInstance.topN(CorpusInstance.sortedByValue(corpusInstance.getScores(jobOffer)),10);
    }
    public static void main(String[] args) {
        CorpusInstance ci = corpusLoader();
        //CorpusInstance corpusInstance = CorpusInstance.loadCorpus("./src/bin/corpus.bin");
        String[] options = {"Find a Candidate", "Upload Resume(s)","Find a Candidate for a Random Job Offer",};
        while(true) {
            int choice = Ui.Menu(options);
            Sentence jobOffer;
            List<Map.Entry<Object, Double>> scores;
            switch(choice) {
                case 1:
                    //TODO: type in your job offer
                    String jobOfferStr = Ui.input("Enter Job Offer");
                    jobOffer = new Sentence(jobOfferStr);
                    // Tokenize the given string immediately
                    if(jobOffer.filteredLemmas.length == 0) {
                        Ui.println("No tokens could be found for that string.");
                        break;
                    }

                    scores = scoreJobOffer(jobOffer, ci, 10);
                    for(Map.Entry<Object, Double> entry: scores) {
                        Resume r = (Resume) entry.getKey();
                        String entryStr = String.format("[%s]: %.2f",r.getFilePath(),entry.getValue());
                        Ui.println(entryStr);
                    }
                    break;
                case 2:
                    //TODO: CorpusInstance Creator
                    // 1. Load an existing Corpus
                    // 2. Create New Corpus
                    break;
                case 3:
                    JobDescription jd = JobDescriptionsReader.getRandomJobDescription();
                    jd.print();
                    String jdStr = String.join(" ", jd.job_title,jd.role,jd.job_description,jd.skills,
                            jd.responsibilities);
                    jobOffer = new Sentence(jdStr);
                    scores = scoreJobOffer(jobOffer, ci, 10);
                    for(Map.Entry<Object, Double> entry: scores) {
                        Resume r = (Resume) entry.getKey();
                        String entryStr = String.format("[%s]: %.2f",r.getFilePath(),entry.getValue());
                        Ui.println(entryStr);
                    }

                    break;
            }
        }


    }

}