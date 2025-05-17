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
    private String path;
    private Hashtable<String, ResumeInstance_old> resumeInstances;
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

    /**
     * Get a table of resumes and their associated root paths
     * @return a hashtable of root paths and their associated resumes
     */
    public Hashtable<String, Resume> getResumes() {
        return this.resumes;
    }


    /**
     * Create a Brand New corpus instance with no data except its save path.
     * @param path the path the corpus will save to
     */
    public CorpusInstance(String path) {
        super(null,null,null,null);
        this.path = path;
    }

    /**
     * Create a Corpus Instance out of an existing serialized Corpus binary
     * @param corpus The corpus you would like to create an instance of
     * @param path The path the corpus will save to
     */
    public CorpusInstance(Corpus corpus, String path) {
        // load in a corpus with an existing data structure
        super(corpus.resumes,corpus.lemmaFrequency,corpus.lemmaDocumentFrequency,corpus.tf_idf_scores);
        this.path = path;
        this.resumeInstances = new Hashtable<>();
        for(Resume r : corpus.resumes.values()) {
            this.resumeInstances.put(r.file_path,new ResumeInstance_old(r));
        }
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
    /**
     *  Import a ZIP file containing PDFs into the corpus.
     * @param directory
     * The file directory that leads to the ZIP file
     */

    public void Import(String directory) throws IOException {
        ResumeInstance_old[] additionalInstances = this.extract(directory);
        if(this.resumeInstances.isEmpty()) {
            throw new IOException("No resumes could be extracted from the given directory.");
        }

        this.getTfIdfScores(additionalInstances);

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
     * Creates a ResumeInstance_old, which extracts the text from the file stream.
     */
    private ResumeInstance_old[] extract(String src) {
        String archiveName=src.substring(src.lastIndexOf("/")+1);
        if(resumeInstances == null) {
            resumeInstances = new Hashtable<>();
        }
        List<ResumeInstance_old> resumes = new ArrayList<>();
        try {
            ZipFile zipFile = new ZipFile(src);
            int counter = 0;
            int successful = 0;
            Enumeration<? extends ZipEntry> entries = zipFile.entries();
            Ui.reprint(true);
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                counter++;
                if (entry.isDirectory()) {
                    continue;
                }
                String entryName = entry.getName();
                String pgBar = ProgressBar.make((double) counter / zipFile.size(), 20);
                Ui.print("Extracting " + entryName,counter,zipFile.size(),20);
                InputStream stream = zipFile.getInputStream(entry);
                ResumeInstance_old r = new ResumeInstance_old(archiveName, entryName, stream);
                // Extract the useful contents from that resume instance
                stream.close();
                if(r.file_data != null) {
                    resumes.add(r);
                    this.resumeInstances.put(entryName,r);
                    successful+=1;
                }
            }
            zipFile.close();
            Ui.reprint(false);
            Ui.println("Extraction process completed, "+successful+" out of "+counter+" files extracted");
            //this.save(this.path);

        } catch (IOException e) {
            Ui.println("Error extracting zip file " + src + ": " + e.getMessage());
        }
        return resumes.toArray(new ResumeInstance_old[0]);

    }

    /**
     * Go through the given Resume instances and count the amount of times each lemma comes up. Also add 1 to the
     * lemma Document frequency if a lemma turns up in a specific document
     * @param instances The Resume Instances you would like to get the Lemma frequencies from
     */
    private void getFrequencies(ResumeInstance_old[] instances) {
      // todo: get the frequencies synchronously
        if(this.lemmaFrequency == null) {
            this.lemmaFrequency = new Hashtable<>();
        }
        if(this.lemmaDocumentFrequency == null) {
            this.lemmaDocumentFrequency = new Hashtable<>();
        }
        int counter = 0;
        Ui.reprint(true);
        for (ResumeInstance_old r : instances) {
            counter+=1;
            if(r.getLemmaFrequency() == null) {
                r.getSentences();
                r.updateLemmaFrequencyTable();
            }
            Ui.print("Tokenizing " + r.file_path,counter,instances.length,20);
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

    }   // add the instance frequencies to the existing frequencies

    /**
     * Multiply the Lemma Frequency by the inverse document frequency to get the TF-IDF score for each lemma in the
     * array
     */
    private void getTfIdfScores(ResumeInstance_old[] additionalInstances) {
        this.tf_idf_scores = new Hashtable<>();
        this.getFrequencies(additionalInstances); // get a fresh set of frequencies for this.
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
     * Refresh serialized resumes
     */
    public Corpus serialize() {
         // serialize the resumes before returning a corpus object
        this.resumes = new Hashtable<>();
        for(ResumeInstance_old r : this.resumeInstances.values()) {
            this.resumes.put(r.file_path, r.serialize());

        }

        return new Corpus(this.resumes,this.lemmaFrequency,this.lemmaDocumentFrequency,this.tf_idf_scores);
    }

    /**
     * Save the corpus to its own path
     */
    public void save() {
        if(this.path == null) throw new RuntimeException("Path is Null");
        this.save(this.path);
    }

    /**
     * Save the corpus to a given path
     * @param file_dir The full directory path to save to
     */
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
            Ui.println("Saved to " + file_dir);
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
    Iterate through each lemma in the given Sentence_old,

     *      Iterate through the key set of all resumes in the corpusInstance,
     *      Get the tf-idf score of the lemma from the corpusInstance,
     *      If this resume has a frequency for this lemma,
     *        Multiply the lemma score by the lemma frequency,
     *        Add this value back to ResumeScore under this resume.
     */
    public Hashtable<Resume,Double> getScores(Sentence_old sentence) {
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
                    double additionalScore = this.Tf_Idf(lemma);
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
            CorpusInstance ci = new CorpusInstance(c,directory);
            Instant after = Instant.now();
            Ui.println("Loaded Corpus in "+ Duration.between(before, after).toMillis()+" ms");
            return ci;


    }

    /**
     * Sort each value of the given hashtable by its Score value
     * @param scores The hashtable of scores you would like to sort
     * @return a sorted list of resumes, comparing by score value
     */
    public static List<Map.Entry<Resume, Double>> sortedByValue(Hashtable<Resume, Double> scores) {
        return scores.entrySet()
                .stream()
                .sorted(Map.Entry.comparingByValue()).toList();

    }

    /**
     * Return the top number of resumes from a given list
     * @param _entries Entries you would like to prune the Top N of
     * @param max the 'N' in topN, the number of objects to return
     * @return A pruned list of objects N items long.
     */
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
        int offset = size - max;
        if (max < 0) {offset = 0;}
        List<Map.Entry<Object, Double>> FinalEntries = entries.subList(offset, size);
        Collections.reverse(FinalEntries);
        //return entries.subList(offset, size).reversed();
        return FinalEntries;
    }
    }
