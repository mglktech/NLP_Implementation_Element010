import opennlp.tools.dictionary.serializer.Entry;
import v2.*;

import java.util.*;
import java.util.stream.Stream;

public class Main {

    public static void main(String[] args) {
        Corpus corpus;
        try {
            S_Corpus _corpus = Corpus.load();
            corpus = new Corpus(_corpus);
        }
        catch(Exception e) {
            Ui.println("Error loading Corpus. A New Corpus will be created.");
            corpus =  new Corpus();
            corpus.Import("./src/archives/archive.zip");
            corpus.save();
        }
        Ui.println("Corpus has "+corpus.getWordCount()+" words.");
        // find a random job description
        // process it in the same way as the Resumes
        JobDescriptionsReader reader = new JobDescriptionsReader();
        int random = new Random().nextInt(reader.jobDescriptions.size());
        JobDescription jd = reader.jobDescriptions.get(random);
        Ui.println("Title: "+jd.job_title);
        Ui.println("Role: "+jd.role);
        Ui.println("Description: "+jd.job_description);
        Ui.println("Skills: "+jd.skills);
        Ui.println("Responsibilities: "+jd.responsibilities);
        String sentenceString = String.join(" ", jd.job_title,jd.role,jd.job_description,jd.skills,
                jd.responsibilities);
        Sentence jobOffer = new Sentence(sentenceString);
        String[] offerLemmas = jobOffer.filteredLemmas;
        Set<String> lemmaSet = new HashSet<>(Arrays.asList(offerLemmas));
        Hashtable<S_Resume,Double> resumeScores = new Hashtable<>();
        // we now have a multiplier for each lemma
        // iterate through the resume corpus to find the highest matching lemma elements

        for(String directory : corpus.getResumes().keySet()) {
            S_Resume resume = corpus.getResumes().get(directory);
            resumeScores.putIfAbsent(resume, 0.0);
            for(String lemma : lemmaSet){
                double lemmaScore = corpus.Tf_Idf(lemma);
                if(resume.lemma_frequency.containsKey(lemma)){
                    resumeScores.put(resume,
                            resumeScores.get(resume) + (lemmaScore * resume.lemma_frequency.get(lemma))); // Multiply
                    // the lemma
                    // score by the amount of times that lemma is found in the document.
                }
            }
        }
        List<Map.Entry<S_Resume, Double>> sortedEntries = resumeScores.entrySet()
                .stream()
                .sorted(Map.Entry.comparingByValue()).toList();
        int size = sortedEntries.size();
        int counter = 0;
        Ui.println("Total number of sorted entries:"+size);
        for(Map.Entry<S_Resume,Double> entry : sortedEntries) {
            counter++;
            if(counter < (size - 10)){continue;}
            Ui.println(entry.getKey().file_path+" "+String.format("%.2f",entry.getValue()));

        }





    }

}