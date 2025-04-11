import opennlp.tools.dictionary.serializer.Entry;
import v2.*;

import java.util.*;

public class Tests
{
    public static Sentence getRandomJobOffer() {
        JobDescriptionsReader reader = new JobDescriptionsReader();
        int random = new Random().nextInt(reader.jobDescriptions.size());
        JobDescription jd = reader.jobDescriptions.get(random);
        jd.print();
        String sentenceString = String.join(" ", jd.job_title,jd.role,jd.job_description,jd.skills,
                jd.responsibilities);
        return new Sentence(sentenceString);

    }

    public static List<Map.Entry<Resume, Double>> sortedByValue(Hashtable<Resume, Double> scores) {
        return scores.entrySet()
                .stream()
                .sorted(Map.Entry.comparingByValue()).toList();

    }
    public static List<Map.Entry<Object, Double>> sortByValue(Hashtable<Object, Double> scores) {
        return scores.entrySet()
                .stream()
                .sorted(Map.Entry.comparingByValue()).toList();

    }
    public static List<Map.Entry<Object, Double>> topN(List<Map.Entry<Resume, Double>> _entries, int max)
    {
        List<Map.Entry<Object, Double>> entries = new ArrayList<>();
        for (Map.Entry<Resume, Double> entry : _entries) {
            Object key = entry.getKey();
            Double value = entry.getValue();
            Map.Entry<Object, Double> _entry = new AbstractMap.SimpleEntry<>(key, value);
            entries.add(_entry);
        }
        int size = entries.size();
        return entries.subList(size - max, size).reversed();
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
