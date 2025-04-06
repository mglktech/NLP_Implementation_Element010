import opennlp.tools.dictionary.serializer.Entry;
import v2.*;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.stream.Stream;

public class Main {

    public static void testRandomJobOffer(JobDescriptionsReader reader, Corpus corpus) {
        Sentence jobOffer = Tests.getRandomJobOffer(reader);
        Hashtable<S_Resume,Double> resumeScores = Tests.getScores(corpus,jobOffer);
        List<Map.Entry<S_Resume, Double>> sortedEntries = Tests.sortScoresByScore(resumeScores);
        int topNumber=10;
        List<Map.Entry<S_Resume, Double>> topN = Tests.topN(sortedEntries,topNumber);
        int num=0;
        Ui.println(" --- TOP "+topNumber+" --- ",false);
        for(Map.Entry<S_Resume, Double> entry: topN){
            num+=1;
            Ui.println("[#"+num+"] > "+entry.getKey().file_path+" score: "+String.format("%.2f",entry.getValue()),
                    false);
        }
        Ui.println(" --- END OF TOP "+topNumber+" --- ",false);
    }

    public static void main(String[] args) {

        Corpus corpus = Tests.loadCorpus();
        JobDescriptionsReader reader = new JobDescriptionsReader();
        for(int i=0;i<10;i++) {
            testRandomJobOffer(reader, corpus);
        }




    }

}