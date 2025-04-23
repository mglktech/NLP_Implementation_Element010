package classes;
// Requires tika-app-3.1.0.jar
import org.apache.tika.config.TikaConfig;
import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.Parser;
import org.apache.tika.sax.BodyContentHandler;
import org.jetbrains.annotations.NotNull;
import org.xml.sax.SAXException;
import java.io.*;
import java.util.*;

// https://docs.oracle.com/javase/8/docs/api/java/util/zip/ZipFile.html'
public class ResumeInstance extends Resume{

    public String file_data; // text
    private Sentence[] sentences;
    public void getSentences() {
        if(this.sentences == null) {
            String[] sentences = Sentence.SentDetect(this.file_data);
            List<Sentence> rtn_sentences = new ArrayList<>();
            for(String sentence : sentences) {
                rtn_sentences.add(new Sentence(sentence));
            }
            this.sentences = rtn_sentences.toArray(new Sentence[0]);
        }
    }
    public void updateLemmaFrequencyTable() {
        Hashtable<String,Integer> lfTable = this.getLemmaFrequency(); // collect any existing table
        if(lfTable == null) {
            // if one does not exist, make a new one
            lfTable = new Hashtable<>();
        }
        for(Sentence sentence : this.sentences) {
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
    private static @NotNull BodyContentHandler getBodyContentHandler(InputStream stream) throws TikaException,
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
    public Resume serialize() {
        // serialize yourself into a resume flat format
        return new Resume(this.archive_name,this.file_path,this.lemma_frequency);
    }
    public ResumeInstance(Resume res) {
        super(res.archive_name, res.file_path);
        this.setLemmaFrequency(res.lemma_frequency);
        if(this.lemma_frequency == null) {
            this.updateLemmaFrequencyTable();
        }


    }
    public ResumeInstance(String archiveName, String filePath, InputStream fileStream) {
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
