package classes;

import java.io.*;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import static java.lang.Math.log10;


public class CorpusInstance extends Corpus {
   // extracts the Resumes
    // Extracts information from the resumes
    // Holds various corpora variables such as a token frequency table
    // Holds database of Resumes,
    // Holds algorithms for working out Token Frequency, Inverse Document Frequency.
    // is what links tokens to their source resumes.
    // saves and loads its own data from binary files.
    private Hashtable<String,ResumeInstance> resumeInstances;
    /**
     * Find the Term Frequency from a given counted Lemma Frequency
     * @param lemmaFrequency
     * the amount of times this lemma is found in the entire corpus
     * @return The Term Frequency for the given Lemma Frequency
     */
    private double termFrequency(double lemmaFrequency) {
        return log10(lemmaFrequency + 1);
    }

    /**
     * Calculate the Inverse Document Frequency for the given document frequency over the entire corpus.
     * @param documentFrequency
     * how many documents the lemma is contained in
     * @return
     * the IDF value for that lemma
     */
    private double inverseDocumentFrequency(double documentFrequency) {
        return log10((this.getSize() / documentFrequency) + 1);
    }


    public Hashtable<String, Resume> getResumes() {
        return this.resumes;
    }


    /**
     *
     */
    public CorpusInstance() {
        super(null,null,null,null);
    }
    public CorpusInstance(Corpus corpus) {
        // load in a corpus with an existing data structure
        super(corpus.resumes,corpus.lemmaFrequency,corpus.lemmaDocumentFrequency,corpus.tf_idf_scores);
        // create an array of resume instances for each resume in the set

    }

    /**
     * Get the amount of resumes in the corpus
     * @return The amount of resumes in the corpus
     */
    public int getSize() {
        if(this.resumes != null) {
            return this.resumes.size();
        }
        return resumeInstances.size();
    }
    public int getWordCount() {
        return lemmaDocumentFrequency.size();
    }
    /**
     *  Import a ZIP file containing PDFs into the corpus.
     * @param directory
     * The file directory that leads to the ZIP file
     */

    public void Import(String directory) {
        if(!directory.endsWith(".zip")) {
            Ui.println("Not a zip file");

        }
        this.extract(directory);
        this.getTfIdfScores();
    }

    /**
     * TF_IDF is a ranking method used to collect the meaningfulness of certain words
     * @param lemma
     * The lemmatized token
     * @return a double-precision floating-point value representing the value of the given lemma under this specific
     * corpus.
     */
    public double Tf_Idf(String lemma) {
        if(this.lemmaFrequency.get(lemma) == null) {
            return 0;
        }
        double lf = this.lemmaFrequency.get(lemma);
        double ldf = this.lemmaDocumentFrequency.get(lemma);
        double tf = termFrequency(lf);
        double idf = inverseDocumentFrequency(ldf);
        return tf * idf;
    }

    /**
     * Extract the contents of a ZIP file
     * @param src
     * Source of the zip extraction process
     * Creates a ResumeInstance, which extracts the text from the file stream.
     */
    private void extract(String src) {
        String archiveName=src.substring(src.lastIndexOf("/")+1);
        if(resumeInstances == null) {
            resumeInstances = new Hashtable<>();
        }
        try {
            ZipFile zipFile = new ZipFile(src);
            int counter = 0;
            Enumeration<? extends ZipEntry> entries = zipFile.entries();
            Ui.reprint(true);
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                counter++;
                if (entry.isDirectory()) {
                    continue;
                }
                String entryName = entry.getName();
                Ui.print("\r["+counter+"/"+zipFile.size()+"]"+" Extracting " + entryName);
                InputStream stream = zipFile.getInputStream(entry);
                ResumeInstance r = new ResumeInstance(archiveName, entryName, stream);
                // Extract the useful contents from that resume instance
                stream.close();
                this.resumeInstances.put(entryName,r);
            }
            zipFile.close();
            Ui.reprint(false);
            Ui.println("Extraction process completed.");

        } catch (IOException e) {
            Ui.println("Error extracting zip file " + src + ": " + e.getMessage());
        }

    }

    /**
     * Refresh the lemma frequency across the entire corpus
     */
    private void getFrequencies() {
        this.lemmaFrequency = new Hashtable<>();
        this.lemmaDocumentFrequency = new Hashtable<>();
        int counter = 0;
        Ui.reprint(true);
        for (ResumeInstance r : this.resumeInstances.values()) {
            counter+=1;
            Ui.print("Tokenizing " + r.file_path,counter,this.resumeInstances.size());
            r.getSentences();
            r.updateLemmaFrequencyTable();
            Hashtable<String,Integer> lemmaFreq = r.getLemmaFrequency();
            Set<String> tokenSet = lemmaFreq.keySet();
            for (String token : tokenSet) {
                // populate the corpus lemma frequency
                if(this.lemmaFrequency.containsKey(token)) {
                    this.lemmaFrequency.put(token, this.lemmaFrequency.get(token)+1);
                }
                else {
                    this.lemmaFrequency.put(token, 1);
                }
                // Populate the corpus lemma Document Frequency
                if (this.lemmaDocumentFrequency.containsKey(token)) {
                    this.lemmaDocumentFrequency.put(token, this.lemmaDocumentFrequency.get(token) + 1);
                }
                else {
                    this.lemmaDocumentFrequency.put(token, 1);
                }
            }

        }
        Ui.reprint(false);

    }


    /**
     * Calculate the TF-IDF score table tf_idf_scores.
     */
    private void getTfIdfScores() {
        this.tf_idf_scores = new Hashtable<>();
        this.getFrequencies(); // get a fresh set of frequencies for this.
        for(String lemma : this.lemmaFrequency.keySet()) {
            double lf = this.lemmaFrequency.get(lemma);
            double ldf = this.lemmaDocumentFrequency.get(lemma);
            double tf = termFrequency(lf);
            double idf = inverseDocumentFrequency(ldf);
            double tf_idf = tf * idf;
            this.tf_idf_scores.put(lemma, tf_idf);
        }
    }
    /**
     * Save the file
     */
    public Corpus serialize() {
        if(this.resumes == null) { // serialize the resumes before returning a corpus object
            this.resumes = new Hashtable<>();
            Ui.reprint(true);
            for(ResumeInstance r : this.resumeInstances.values()) {
                this.resumes.put(r.file_path, r.serialize());
            }
        }

        return new Corpus(this.resumes,this.lemmaFrequency,this.lemmaDocumentFrequency,this.tf_idf_scores);
    }
    public void save(String file_dir) {
        File file;
        String directorySubstring = file_dir.substring(0, file_dir.lastIndexOf('/'));
        Ui.println("Saving to " + file_dir);
        File _dir = new File(directorySubstring);
        if (!_dir.exists()){
            _dir.mkdirs();
        }
        try {
            file = new File(file_dir);
            FileOutputStream fos = new FileOutputStream(file);
            ObjectOutputStream oos = new ObjectOutputStream(fos);
            oos.writeObject(this.serialize());
            oos.close();
        }
        catch(Exception e) {
            e.printStackTrace();
        }

    }

    /**
     * This function will return a hash table of each serialized resume, and it's associated total lemma score.
     * @param sentence
     * The Job Offer that we want to try and match with a resume
     * @return A Hashtable of serialized resumes with their associated total lemma scores
     */
    /*
    Iterate through each lemma in the given Sentence,

     *      Iterate through the key set of all resumes in the corpusInstance,
     *      Get the tf-idf score of the lemma from the corpusInstance,
     *      If this resume has a frequency for this lemma,
     *        Multiply the lemma score by the lemma frequency,
     *        Add this value back to ResumeScore under this resume.
     */
    public Hashtable<Resume,Double> getScores(Sentence sentence) {
        Hashtable<Resume, Double> resumeScores = new Hashtable<>();
        String[] offerLemmas = sentence.filteredLemmas;
        Ui.println(String.format(" %d total lemmas in sentence",offerLemmas.length));
        //Set<String> lemmaSet = new HashSet<>(Arrays.asList(offerLemmas));
        // for each lemma in sentence.filteredlemmas
        for(String lemma : offerLemmas) { // for each filtered lemma in the provided sentence
            for (String directory : this.getResumes().keySet()) { // For each Resume in the CorpusInstance
                Resume resume = this.getResumes().get(directory);
                resumeScores.putIfAbsent(resume, 0.0);
                if (resume.getLemmaFrequency().containsKey(lemma)) {
                    // multiply its tf-idf by its lemma frequency in the CV
                    // add it to the score
                    double previousScore = resumeScores.get(resume);
                    // We take the TF-IDF score for the given lemma
                    // Multiply that by the amount of times that lemma comes up in the CV
                    double additionalScore = resume.getLemmaFrequency().get(lemma) * this.Tf_Idf(lemma);
                    // and add this to the existing resumeScore for this resume
                    resumeScores.put(resume, previousScore + additionalScore);
                }
            }

        }
    return resumeScores;
    }

    /**
     * Load an existing instance of the class
     * @return an existing instance of the class from /src/bin/corpus.dat
     */
    public static CorpusInstance load(String directory) throws IOException, ClassNotFoundException {
            Ui.println("Loading Corpus...");
            Instant before = Instant.now();
            FileInputStream fis = new FileInputStream(directory);
            ObjectInputStream ois = new ObjectInputStream(fis);
            Corpus c = (Corpus) ois.readObject();
            CorpusInstance ci = new CorpusInstance(c);
            Instant after = Instant.now();
            Ui.println("Loaded Corpus in "+ Duration.between(before, after).toMillis()+" ms");
            return ci;


    }
    public static CorpusInstance loadCorpus(String directory) {
        CorpusInstance corpusInstance;
        try {
            corpusInstance = CorpusInstance.load(directory);
        }
        catch(Exception e) {
            e.printStackTrace();
            Ui.println("Error loading Corpus. A New Corpus will be created.");
            // we need to build a corpus to create a corpus instance
            corpusInstance = new CorpusInstance();
            directory = Ui.input("Please enter a file path");
            // todo: ensure this input is a proper zip file?
            corpusInstance.Import(directory);
            corpusInstance.save("./src/bin/corpus.bin");
        }
        Ui.println("Corpus has "+ corpusInstance.getWordCount()+" tokens.");
        return corpusInstance;
    }
    public static List<Map.Entry<Resume, Double>> sortedByValue(Hashtable<Resume, Double> scores) {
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
    }
