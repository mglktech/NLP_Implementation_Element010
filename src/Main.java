import opennlp.tools.dictionary.serializer.Entry;
import v2.*;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.stream.Stream;

public class Main {

    public static void testRandomJobOffer(JobDescriptionsReader reader, Corpus corpus) {
        Sentence jobOffer = Tests.getRandomJobOffer(reader);
        for(String lemma : jobOffer.filteredLemmas) {
            String out = String.format("[%s]:%.2f, ",lemma, corpus.Tf_Idf(lemma));
            Ui.print(out);
        }
        Ui.println("",false);
        int topNumber=10;
        List<Map.Entry<S_Resume, Double>> topN = scoreJobOffer(jobOffer,corpus,topNumber);
        int num=0;
        Ui.println(" --- TOP "+topNumber+" --- ",false);
        for(Map.Entry<S_Resume, Double> entry: topN){
            num+=1;
            Ui.println("[#"+num+"] > "+entry.getKey().archive_name+"/"+entry.getKey().file_path+" score: "+String.format(
                    "%.2f",
                            entry.getValue()),
                    false);

            Hashtable<Object,Double> lemmaScores = new Hashtable<>();
            int tokenMatchCount = 0;
            for(String lemma : jobOffer.filteredLemmas) {
                if(entry.getKey().lemma_frequency.get(lemma) != null) {
                    tokenMatchCount++;
                    lemmaScores.put(lemma,entry.getKey().lemma_frequency.get(lemma)*corpus.Tf_Idf(lemma));
                }
            }
            List<Map.Entry<Object,Double>> sorted = Tests.sortByValue(lemmaScores);
            List<Map.Entry<Object,Double>> _topN = Tests._topN(sorted, sorted.size());

            for(Map.Entry<Object, Double> lemmaScore : _topN) {
                String out = String.format("[%s]:%.2f, ",lemmaScore.getKey(),lemmaScore.getValue());
                Ui.print(out);
            }
            Ui.println("",false);
            Ui.println(+tokenMatchCount + " tokens matched",false);

        }
        Ui.println(" --- END OF TOP "+topNumber+" --- ",false);
    }
    public static List<Map.Entry<S_Resume, Double>> scoreJobOffer(Sentence jobOffer, Corpus corpus, int max) {
        Hashtable<S_Resume,Double> resumeScores = Tests.getScores(corpus,jobOffer);
        List<Map.Entry<S_Resume, Double>> sortedEntries = Tests.sortScoresByScore(resumeScores);
        return Tests.topN(sortedEntries,max);
    }

    public static void main(String[] args) {

        Corpus corpus = Tests.loadCorpus();
        // TODO: Offer the user a menu:
        // Enter a Number, or type q to quit:
            // 1. Find a Candidate
            // 2. Upload Resume(s)
        // (1) -> Enter your Job Description (Press Enter when done):
        // (2) -> Please enter your path:
        // Accepted File Formats: .zip, .pdf, .docx, .csv
        // Switch unpacking method based on file ending
        JobDescriptionsReader reader = new JobDescriptionsReader();
        for(int i=0;i<1;i++) {
            testRandomJobOffer(reader, corpus);
        }




    }

}