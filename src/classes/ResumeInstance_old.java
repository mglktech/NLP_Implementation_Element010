package classes;
// Requires tika-app-3.1.0.jar
import org.apache.tika.config.TikaConfig;
import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.Parser;
import org.apache.tika.sax.BodyContentHandler;
import org.xml.sax.SAXException;
import java.io.*;
import java.util.*;

// https://docs.oracle.com/javase/8/docs/api/java/util/zip/ZipFile.html'
public class ResumeInstance_old extends Resume{

    public String file_data; // text
    private Sentence_old[] sentences;

    /**
     * Populate this resume instances sentences from its file_data (if not already done)
     */
    public void getSentences() {
        if(this.sentences == null) {
            String[] sentences = Sentence_old.SentDetect(this.file_data);
            List<Sentence_old> rtn_sentences = new ArrayList<>();
            for(String sentence : sentences) {
                rtn_sentences.add(new Sentence_old(sentence));
            }
            this.sentences = rtn_sentences.toArray(new Sentence_old[0]);
        }
    }

    /**
     * Update this resume instances' lemma_frequency from its' sentences
     */
    public void updateLemmaFrequencyTable() {
        Hashtable<String,Integer> lfTable = new Hashtable<>();
        for(Sentence_old sentence : this.sentences) {
            // for each sentence in this resume instance
            for (String f : sentence.filteredLemmas) {
                // for each token in the sentences filtered lemmas
                if(!lfTable.containsKey(f)) {
                    // if the current table does not contain the token
                    lfTable.put(f, 1);
                    // put in this token and set its frequency counter to 1
                }
                else {
                    lfTable.put(f, lfTable.get(f) + 1);
                    // put in place of this token an increment of +1
                }
            }
        }
        this.setLemmaFrequency(lfTable); // pass it back to the Corpus
    }

    /**
     * Extract the contents of the given InputStream into the file_data of this resumeInstance. Specifically for .txt
     * files.
     * @param stream the InputStream you would like to extract data from
     */
    private void parseTxt(InputStream stream) {
        try {
            StringBuilder sb = new StringBuilder();
            Scanner sc = new Scanner(stream);
            while (sc.hasNext()) {
                sb.append(sc.next());
            }
            sc.close();
            this.file_data = sb.toString();
        }
        catch(Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Extract the contents of the input stream into this ResumeInstance_old's file_data. Uses Apache Tika with a custom
     * config to extract text from .pdf, .doc and .docx files.
     * @param stream The input stream of the file you want to parse
     */
    private void parse(InputStream stream) {
        // Extract the contents of the file
        // return 0 if everything went well
        // return 1 if it could not be configured
        try {

            BodyContentHandler handler = getBodyContentHandler(stream);
            //Ui.println(handler.toString());
            if(handler.toString().isEmpty()) return;
            this.file_data = handler.toString();

            // throw an error if the parsing failed

        }
        catch(IOException | SAXException | TikaException e) {
            // failed to parse
        }

    }

    /**
     * Returns a Handler for the contents of a file, given its input stream
     * @param stream the input stream of the file
     * @return a BodyContentHandler for the contents of the file body
     * @throws TikaException if the file cannot be parsed by Apache Tika
     * @throws IOException if the file cannot be read
     * @throws SAXException if there is a problem with the tika-config.
     */
    private static BodyContentHandler getBodyContentHandler(InputStream stream) throws TikaException,
            IOException, SAXException {
        TikaConfig config = new TikaConfig("src/tika-config.xml");
        ParseContext context = new ParseContext();
        Metadata metadata = new Metadata();
        BufferedInputStream buffer = new BufferedInputStream(stream);
        Parser p = new AutoDetectParser(config); // we must use the parser selection from the config to avoid sdout being filled with errors
        BodyContentHandler handler = new BodyContentHandler();
        p.parse(buffer,handler, metadata,context);
        return handler;
    }

    /**
     * Returns a serializable Resume of this resume instance.
     * @return Resume of this ResumeInstance_old
     */
    public Resume serialize() {
        // serialize yourself into a resume flat format
        return new Resume(this.archive_name,this.file_path,this.lemma_frequency);
    }

    /**
     * Loads an instance of a given Resume so that it can be configured.
     * @param res The resume you would like to create an instance of
     */
    public ResumeInstance_old(Resume res) {
        super(res.archive_name, res.file_path);
        this.setLemmaFrequency(res.lemma_frequency);
        if(this.lemma_frequency == null) {
            this.updateLemmaFrequencyTable();
        }


    }

    /**
     * Create a ResumeInstance_old directly from an InputStream, parsing the InputStream upon initialization.
     * @param archiveName The name of the archive the original document is from
     * @param filePath The inner path to the document from within the archive
     * @param fileStream an InputStream of that file so it can be parsed.
     */
    public ResumeInstance_old(String archiveName, String filePath, InputStream fileStream) {
        super(archiveName,filePath);
        if(filePath.endsWith(".txt")) {
            this.parseTxt(fileStream);
            return;
        }
        this.parse(fileStream);
        //this.updateLemmaFrequencyTable();
        //this.getSentences();
    }
}
