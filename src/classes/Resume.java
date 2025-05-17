package classes;
import java.io.Serializable;
import java.util.Hashtable;
/**
 * Serializable version of ResumeInstance_old
 * Just the archive name, file path and lemmaFrequency. No document data stored here, see original document.
 */
public class Resume implements Serializable{
    protected String archive_name;
    protected String file_path; // dir
    protected Hashtable<String,Integer> lemma_frequency; //

    /**
     * Initialize a serializable Resume without a lemma_frequency table
     * @param archive_name the name of the archive
     * @param file_path the inner path to the file (within the archive)
     */
    public Resume(String archive_name,String file_path) {
        this.archive_name = archive_name;
        this.file_path = file_path;

    }

    /**
     * Initialize a serializable resume with a lemma_frequency table
     * @param archive_name the name of the archive
     * @param file_path inner path to the file (within the archive)
     * @param lemma_frequency a table of all lemmas and how often they show up in the document.
     */
    public Resume(String archive_name,String file_path, Hashtable<String,Integer> lemma_frequency) {
        this.archive_name = archive_name;
        this.file_path = file_path;
        this.lemma_frequency = lemma_frequency;
    }

    /**
     * Get the name of the archive this Resume is from
     * @return the name of the original archive
     */
    public String getArchiveName() {
        return archive_name;
    }

    /**
     * Get the internal file path of the file from within the archive.
     * @return inner file path to file
     */
    public String getFilePath() {
        return file_path;
    }

    /**
     * Get the table of lemmas and the count of how often they come up in the resume
     * @return the document's lemma frequency table
     */
    public Hashtable<String,Integer> getLemmaFrequency() {

        return lemma_frequency;
    }

    /**
     * Set the lemma frequency table after initialization
     * @param lemma_frequency the lemma frequency table to set
     */
    public void setLemmaFrequency(Hashtable<String,Integer> lemma_frequency) {
        this.lemma_frequency = lemma_frequency;
    }
}
