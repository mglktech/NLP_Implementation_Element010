import v2.*;

import java.util.*;

public class Tests
{
    public static Sentence getRandomJobOffer(JobDescriptionsReader reader) {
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
    public static List<Map.Entry<S_Resume, Double>> sortScoresByScore(Hashtable<S_Resume, Double> scores) {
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
    public static List<Map.Entry<S_Resume, Double>> topN(List<Map.Entry<S_Resume, Double>>sortedEntries, int n) {
        int size = sortedEntries.size();
        return sortedEntries.subList(size - n, size).reversed();
    }

    /**
     * This function will return a hash table of each serialized resume, and it's associated total lemma score.
     * @param corpus
     * The corpus we want to use (containing the resumes, and functions for retrieving the lemma scores
     * @param sentence
     * The Job Offer that we want to try and match with a resume
     * @return A Hashtable of serialized resumes with their associated total lemma scores
     */
    /*
    Iterate through the key set of all resumes in the corpus,
     *  Iterate through each lemma in the given Sentence,
     *      Get the tf-idf score of the lemma from the corpus,
     *      If this resume has a frequency for this lemma,
     *        Multiply the lemma score by the lemma frequency,
     *        Add this value back to ResumeScore under this resume.
     */
    public static Hashtable<S_Resume,Double> getScores(Corpus corpus, Sentence sentence) {
        Hashtable<S_Resume, Double> resumeScores = new Hashtable<>();
        String[] offerLemmas = sentence.filteredLemmas;
        Ui.println(String.format("%d total lemmas in sentence",offerLemmas.length));
        //Set<String> lemmaSet = new HashSet<>(Arrays.asList(offerLemmas));
        // for each lemma in sentence.filteredlemmas
        for(String lemma : offerLemmas) {
            for (String directory : corpus.getResumes().keySet()) {
                S_Resume resume = corpus.getResumes().get(directory);
                resumeScores.putIfAbsent(resume, 0.0);
                if (resume.lemma_frequency.containsKey(lemma)) {
                    // multiply its tf-idf by its lemma frequency in the CV
                    // add it to the score
                    double previousScore = resumeScores.get(resume);
                    double additionalScore = resume.lemma_frequency.get(lemma) * corpus.Tf_Idf(lemma);
                    resumeScores.put(resume,previousScore + additionalScore);
                }
            }
        }
//        for (String directory : corpus.getResumes().keySet()) {
//            S_Resume resume = corpus.getResumes().get(directory);
//            resumeScores.putIfAbsent(resume, 0.0);
//            for (String lemma : lemmaSet) {
//                double lemmaScore = corpus.Tf_Idf(lemma);
//                if (resume.lemma_frequency.containsKey(lemma)) {
//                    resumeScores.put(resume,
//                            resumeScores.get(resume) + (lemmaScore * resume.lemma_frequency.get(lemma))); // Multiply
//                    // the lemma
//                    // score by the amount of times that lemma is found in the document.
//                }
//            }
//
//        }
        return resumeScores;
    }
    public static Corpus loadCorpus() {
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
        return corpus;
    }
}
