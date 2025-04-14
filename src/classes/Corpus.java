package classes;
import java.io.Serializable;
import java.util.Hashtable;
/**
 * Serializable version of the CorpusInstance
 * tiny data footprint
 */
public class Corpus implements Serializable {
    protected Hashtable<String, Resume> resumes; // active table of documents
    protected Hashtable<String, Integer> lemmaFrequency; // how often the lemma comes up across all documents
    protected Hashtable<String, Integer> lemmaDocumentFrequency; // how many documents contain the lemma
    protected Hashtable<String, Double> tf_idf_scores; // the token frequency * document frequency for each lemma

    public Corpus(Hashtable<String,Resume> resumes, Hashtable<String, Integer> lemmaFrequency, Hashtable<String,
            Integer> lemmaDocumentFrequency, Hashtable<String, Double> tf_idf_scores) {
        this.resumes = resumes;
        this.lemmaFrequency = lemmaFrequency;
        this.lemmaDocumentFrequency = lemmaDocumentFrequency;
        this.tf_idf_scores = tf_idf_scores;
    }
}
