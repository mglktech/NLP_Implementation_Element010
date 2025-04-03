package v2;
import java.io.Serializable;
import java.util.Hashtable;
/**
 * Serializable version of Resume
 * Just the archive name, file path and lemmaFrequency
 */
public class S_Resume implements Serializable{
    public String archive_name;
    public String file_path; // dir
    public Hashtable<String,Integer> lemma_frequency; //

    /**
     * Initialize a Serializable Resume
     * @param resume
     * The resume you want to serialize
     */
    public S_Resume(Resume resume) {
        this.archive_name = resume.archive_name; // Name of the original ZIP archive
        this.file_path = resume.file_path; // Internal file path to the document within the ZIP file
        this.lemma_frequency = resume.getLemmaFrequencyTable();
    }
}
