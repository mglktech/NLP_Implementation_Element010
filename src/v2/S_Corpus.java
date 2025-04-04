package v2;
import java.io.Serializable;
import java.util.Hashtable;
/**
 * Serializable version of the Corpus
 * tiny data footprint
 */
public class S_Corpus implements Serializable {
    public Hashtable<String, S_Resume> resumes; // active table of documents
    public Hashtable<String, Integer> lemmaFrequency; // how often the lemma comes up across all documents
    public Hashtable<String, Integer> lemmaDocumentFrequency; // how many documents contain the lemma
    public Hashtable<String, Double> tf_idf_scores;

   public S_Corpus(Hashtable<String, S_Resume> resumes, Hashtable<String, Integer> lemmaFrequency, Hashtable<String,
           Integer> lemmaDocumentFrequency, Hashtable<String, Double> tf_idf_scores) {
       this.resumes = resumes;
       this.lemmaFrequency = lemmaFrequency;
       this.lemmaDocumentFrequency = lemmaDocumentFrequency;
       this.tf_idf_scores = tf_idf_scores;
   }
    }
