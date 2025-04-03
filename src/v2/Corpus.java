package v2;

import java.io.IOException;
import java.io.InputStream;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Set;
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

    private Hashtable<String, Integer> lemmaFrequency; // how often the lemma comes up across all documents
    private Hashtable<String, Integer> lemmaDocumentFrequency; // how many documents contain the lemma
    private Hashtable<String, Double> tf_idf_scores;
    private double termFrequency(double lemmaFrequency) {
        return log10(lemmaFrequency + 1);
    }
    private double inverseDocumentFrequency(double documentFrequency) {
        return log10((this.getSize() / documentFrequency) + 1);
    }
    private Hashtable<String, Resume> resumes; // active table of documents

    public Corpus() {
        // new corpus instance
    }
    /**
     * Get the amount of resumes in the corpus
     * @return The amount of resumes in the corpus
     */
    public int getSize() {return resumes.size();}

    /**
     *  Import a ZIP file containing PDFs into the corpus.
     * @param directory
     * The file directory that leads to the ZIP file
     */
    public void Import(String directory) {
        if(!directory.endsWith(".zip")) {
            System.out.println("Not a zip file");
            return;
        }
        if(this.resumes == null) {
            this.resumes = new Hashtable<>();
        }
        this.extract(directory);
        this.getTfIdfScores();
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
                System.out.print("\r["+counter+"/"+zipFile.size()+"]"+" Extracting " + entryName);
                InputStream stream = zipFile.getInputStream(entry);
                Resume r = new Resume(archiveName, entryName, stream);
                stream.close();
                this.resumes.put(entryName,r);
            }
            System.out.println(" done");

        } catch (IOException e) {
            System.out.println("Error extracting zip file " + src + ": " + e.getMessage());
        }

    }

    private void getFrequencies() {
        this.lemmaFrequency = new Hashtable<>();
        this.lemmaDocumentFrequency = new Hashtable<>();
        int counter = 0;
        for (Resume r : this.resumes.values()) {
            counter+=1;
            r.getSentences();
            System.out.print("\r["+counter+"/"+this.resumes.size()+"]"+" Extracting " + r.file_path);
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

    }
