package classes;
import java.io.Serializable;
import java.util.Hashtable;
/**
 * Serializable version of ResumeInstance
 * Just the archive name, file path and lemmaFrequency
 */
public class Resume implements Serializable{
    protected String archive_name;
    protected String file_path; // dir
    protected Hashtable<String,Integer> lemma_frequency; //

    public Resume(String archive_name,String file_path) {
        this.archive_name = archive_name;
        this.file_path = file_path;

    }
    public Resume(String archive_name,String file_path, Hashtable<String,Integer> lemma_frequency) {
        this.archive_name = archive_name;
        this.file_path = file_path;
        this.lemma_frequency = lemma_frequency;
    }
    public String getArchiveName() {
        return archive_name;
    }
    public String getFilePath() {
        return file_path;
    }
    public Hashtable<String,Integer> getLemmaFrequency() {

        return lemma_frequency;
    }
    public void setLemmaFrequency(Hashtable<String,Integer> lemma_frequency) {
        this.lemma_frequency = lemma_frequency;
    }
}
