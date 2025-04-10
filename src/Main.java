import v2.*;

import java.util.*;
import java.util.List;

public class Main {

    public static void testRandomJobOffer(CorpusInstance corpusInstance) {
        Sentence jobOffer = Tests.getRandomJobOffer();
        for(String lemma : jobOffer.filteredLemmas) {
            String out = String.format("[%s]:%.2f, ",lemma, corpusInstance.Tf_Idf(lemma));
            Ui.print(out);
        }
        Ui.println("",false);
        int topNumber=10;
        List<Map.Entry<Resume, Double>> topN = scoreJobOffer(jobOffer, corpusInstance,topNumber);
        int num=0;
        Ui.println(" --- TOP "+topNumber+" --- ",false);
        for(Map.Entry<Resume, Double> entry: topN){
            num+=1;
            Ui.println("[#"+num+"] > "+entry.getKey().getArchiveName()+"/"+entry.getKey().getFilePath()+" score: "+String.format(
                    "%.2f",
                            entry.getValue()),
                    false);

            Hashtable<Object,Double> lemmaScores = new Hashtable<>();
            int tokenMatchCount = 0;
            for(String lemma : jobOffer.filteredLemmas) {
                if(entry.getKey().getLemmaFrequency().get(lemma) != null) {
                    tokenMatchCount++;
                    lemmaScores.put(lemma,entry.getKey().getLemmaFrequency().get(lemma)* corpusInstance.Tf_Idf(lemma));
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
    public static List<Map.Entry<Resume, Double>> scoreJobOffer(Sentence jobOffer, CorpusInstance corpusInstance, int max) {
        Hashtable<Resume,Double> resumeScores = corpusInstance.getScores(jobOffer);
        List<Map.Entry<Resume, Double>> sortedEntries = Tests.sortScoresByScore(resumeScores);
        return Tests.topN(sortedEntries,max);
    }

    public static void main(String[] args) {
        CorpusInstance corpusInstance = Tests.loadCorpus();
        String[] options = {"Find a Candidate", "Upload Resume(s)"};
        int choice = Ui.Menu(options);
        switch(choice) {
            case 1:
                //TODO: type in your job offer
                break;
            case 2:
                //TODO: Corpus Creator
                break;
        }





    }

}