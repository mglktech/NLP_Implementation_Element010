import v2.*;

import java.util.*;
import java.util.List;

public class Main {

    public static List<Map.Entry<Object, Double>> scoreJobOffer(Sentence jobOffer, CorpusInstance corpusInstance,
                                                             int max) {
        Hashtable<Resume, Double> resumeScores = new Hashtable<>();
        List<Map.Entry<Resume, Double>> entries = Tests.sortedByValue(resumeScores);
        return Tests.topN(Tests.sortedByValue(corpusInstance.getScores(jobOffer)),10);
    }
    public static void main(String[] args) {
        CorpusInstance corpusInstance = Tests.loadCorpus();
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

                    scores = scoreJobOffer(jobOffer, corpusInstance, 10);
                    for(Map.Entry<Object, Double> entry: scores) {
                        Resume r = (Resume) entry.getKey();
                        String entryStr = String.format("[%s]: %.2f",r.getFilePath(),entry.getValue());
                        Ui.println(entryStr);
                    }
                    break;
                case 2:
                    //TODO: Corpus Creator
                    break;
                case 3:
                    JobDescription jd = JobDescriptionsReader.getRandomJobDescription();
                    jd.print();
                    String jdStr = String.join(" ", jd.job_title,jd.role,jd.job_description,jd.skills,
                            jd.responsibilities);
                    jobOffer = new Sentence(jdStr);
                    scores = scoreJobOffer(jobOffer, corpusInstance, 10);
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