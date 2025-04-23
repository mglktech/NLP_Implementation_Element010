import classes.*;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.List;

public class Main {
    public static CorpusInstance ci;
    public static void zipImporter() {
        boolean validated = false;
        while(!validated) {
            String zipDir = Ui.input("Please enter a zip file path");
            try {
                // open the zip file
                ci.Import(zipDir);
                ci.serialize();
                ci.save();
                validated = true;
            }
            catch (IOException e) {
                Ui.println("Error: " + e.getMessage());
            }
    }


    }
    private static void corpusLoader() {
        String[] options = {"Load an existing Corpus", "Create a New Corpus"};
        int option = Ui.Menu(options);
        Main.ci = null;
        switch(option) {
            case 1:
                // Load an existing corpus
                // enter the path to a corpus binary
                // load the corpus binary at this path
                boolean valid = false;
                while(!valid) {
                    String path = Ui.input("Enter path to load corpus from");
                    try {
                        Main.ci = CorpusInstance.load(path);
                        valid = true;
                    }
                    catch(Exception e) {
                        Ui.println("Corpus could not be loaded at this path. try again.");
                    }
                }
                // Does a corpus exist at this location?
                break;
            case 2:
                // create a new corpus, go to go tp corpus menu where u can import data
                String path = Ui.input("Enter path to save corpus to");
                Main.ci = new CorpusInstance(path);
                // by this stage they have to import files into the corpus to continue.
                Ui.println("You must provide a ZIP file to import into the new corpus.");
                // validate the ZIP file exists
                zipImporter();

                // it won't have any data in it, the user must be directed to import some data
                break;
            default:
                Ui.println("Invalid option");
                corpusLoader(); // re-run the corpus menu
        }

    }
    public static List<Map.Entry<Object, Double>> scoreJobOffer(Sentence jobOffer, CorpusInstance corpusInstance,
                                                             int max) {
        //Hashtable<Resume, Double> resumeScores = new Hashtable<>();
        //List<Map.Entry<Resume, Double>> entries = CorpusInstance.sortedByValue(resumeScores);
        return CorpusInstance.topN(CorpusInstance.sortedByValue(corpusInstance.getScores(jobOffer)),max);
    }
    public static void main(String[] args) {
        corpusLoader();
        // ensure the loaded corpusInstance has data, if it doesnt, require the user to import data here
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
                    zipImporter();
                    break;
                case 3:
                    JobDescription jd = JobDescriptionsReader.getRandomJobDescription();
                    jd.print();
                    String jdStr = String.join(" ", jd.job_title,jd.role,jd.job_description,jd.skills,
                            jd.responsibilities);
                    jobOffer = new Sentence(jdStr);
                    scores = scoreJobOffer(jobOffer, ci, 10);
                    int count = 0;
                    Ui.println(" - RESULTS - ",false);
                    for(Map.Entry<Object, Double> entry: scores) {
                        count+=1;
                        Resume r = (Resume) entry.getKey();
                        String entryStr = String.format("#%d > [%s][%s]: %.2f",count,r.getArchiveName(),
                                r.getFilePath(),
                                entry.getValue());
                        Ui.println(entryStr,false);
                    }
                    Ui.println(" - End of Results - ",false);

                    break;
            }
        }


    }

}