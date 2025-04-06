package v2;
// v2.Corpus@6ccfce5a
import org.apache.poi.ss.formula.functions.T;

import java.io.*;
import java.time.Duration;
import java.time.Instant;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Set;
import java.util.Timer;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import static java.lang.Math.log10;


public class Corpus {
   // extracts the Resumes
    // Extracts information from the resumes
    // Holds various corpora variables such as a token frequency table
    // Holds database of Resumes,
    // Holds algorithms for working out Token Frequency, Inverse Document Frequency.
    // is what links tokens to their source resumes.
    // saves and loads its own data from binary files.
    private Hashtable<String, Resume> resumes; // active table of documents
    private Hashtable<String, S_Resume> S_resumes;
    private Hashtable<String, Integer> lemmaFrequency; // how often the lemma comes up across all documents
    private Hashtable<String, Integer> lemmaDocumentFrequency; // how many documents contain the lemma
    private Hashtable<String, Double> tf_idf_scores;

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


    public Hashtable<String, S_Resume> getResumes() {
        return this.S_resumes;
    }
    /**
     * Load an existing serialized corpus
     * @param corpus
     * the existing serialized corpus structure
     */
    public Corpus(S_Corpus corpus) {
        // load in a corpus with an existing data structure
        this.S_resumes = corpus.resumes;
        this.lemmaFrequency = corpus.lemmaFrequency;
        this.lemmaDocumentFrequency = corpus.lemmaDocumentFrequency;
        this.tf_idf_scores = corpus.tf_idf_scores;

    }
    public Corpus() {
        // new corpus instance
    }
    /**
     * Get the amount of resumes in the corpus
     * @return The amount of resumes in the corpus
     */
    public int getSize() {return S_resumes.size();}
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
            return;
        }
        if(this.resumes == null) {
            this.resumes = new Hashtable<>();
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
     * Creates a Resume, which extracts the text from the file stream.
     */
    private void extract(String src) {
        String archiveName=src.substring(src.lastIndexOf("/")+1);
        try {
            ZipFile zipFile = new ZipFile(src);
            int counter = 0;
            Enumeration<? extends ZipEntry> entries = zipFile.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                counter++;
                if (entry.isDirectory()) {
                    continue;
                }
                String entryName = entry.getName();
                Ui.print("\r["+counter+"/"+zipFile.size()+"]"+" Extracting " + entryName);
                InputStream stream = zipFile.getInputStream(entry);
                Resume r = new Resume(archiveName, entryName, stream);
                stream.close();
                this.resumes.put(entryName,r);
            }
            Ui.println(" done");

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
        for (Resume r : this.resumes.values()) {
            counter+=1;
            Ui.print("Tokenizing " + r.file_path,counter,this.resumes.size());
            r.getSentences();
            Hashtable<String,Integer> lemmaFreq = r.getLemmaFrequencyTable();
            Set<String> tokenSet = lemmaFreq.keySet();
            for(String token : tokenSet) {
                int rtf = lemmaFreq.get(token); // resume token frequency
                if(this.lemmaFrequency.containsKey(token)) {
                    this.lemmaFrequency.put(token, ( this.lemmaFrequency.get(token) + rtf));

                }
                else {
                    this.lemmaFrequency.put(token, rtf);
                }
            }
            for (String token : tokenSet) {  // Populate the token Document Frequency
                if (this.lemmaDocumentFrequency.containsKey(token)) {
                    this.lemmaDocumentFrequency.put(token, this.lemmaDocumentFrequency.get(token) + 1);
                } else {
                    this.lemmaDocumentFrequency.put(token, 1);
                }
            }

        }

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
    public S_Corpus serialize() {
        Hashtable<String, S_Resume> resumes = new Hashtable<>();
        for(String dir : this.resumes.keySet()) {
            resumes.put(dir,this.resumes.get(dir).serialize()); // put it in the resumes
        }
        return new S_Corpus(resumes,this.lemmaFrequency,this.lemmaDocumentFrequency,this.tf_idf_scores);
    }
    public void save() {
        try {
            File directory = new File("./src/bin/");
            if (! directory.exists()){
                directory.mkdirs();
                // If you require it to make the entire directory path including parents,
                // use directory.mkdirs(); here instead.
            }

            File file = new File("./src/bin/corpus.dat");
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
     * Load an existing instance of the class
     * @return an existing instance of the class from /src/bin/corpus.dat
     */
    public static S_Corpus load() throws IOException, ClassNotFoundException {
            Ui.println("Loading Corpus...");
            Instant before = Instant.now();
            FileInputStream fis = new FileInputStream("./src/bin/corpus.dat");
            ObjectInputStream ois = new ObjectInputStream(fis);
            S_Corpus c = (S_Corpus) ois.readObject();
            Instant after = Instant.now();
            Ui.println("Loaded Corpus in "+ Duration.between(before, after).toMillis()+" ms");
            return c;


    }
    }
