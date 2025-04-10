package v2;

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
    public Hashtable<String,Integer> getLemmaFrequency(boolean refresh) {
        if(!refresh && this.getLemmaFrequency() != null) {
            return this.getLemmaFrequency();
        }
        this.setLemmaFrequency(new Hashtable<>());
        for(Sentence sentence : this.sentences) {
            for (String f : sentence.filteredLemmas) { // Populate the Token Frequency
                if (!this.getLemmaFrequency().containsKey(f)) {
                    this.getLemmaFrequency().put(f, 1);
                } else {
                    this.getLemmaFrequency().put(f, this.getLemmaFrequency().get(f) + 1);
                }
            }
        }
        return this.getLemmaFrequency();
    }
    public String getText() {
        return this.file_data;
    }
    private void parse(InputStream stream) {
        // Extract the contents of the file
        // return 0 if everything went well
        // return 1 if it could not be configured
        try {
            BodyContentHandler handler = getBodyContentHandler(stream);
            //Ui.println(handler.toString());
            this.file_data = handler.toString();
            if(this.file_data.isEmpty()) throw new TikaException(" < File Data cannot be extracted with these " +
                    "settings");
            // throw an error if the parsing failed

        }
        catch(IOException | SAXException | TikaException e) {
            Ui.println(e.getMessage(),false);
        }

    }

    private static @NotNull BodyContentHandler getBodyContentHandler(InputStream stream) throws TikaException, IOException, SAXException {
        TikaConfig config = new TikaConfig("src/tika-config.xml");
        ParseContext context = new ParseContext();
        Metadata metadata = new Metadata();
        BufferedInputStream buffer = new BufferedInputStream(stream);
        Parser p = new AutoDetectParser(config); // we must use the parser selection from the config to avoid sdout being filled with errors
        BodyContentHandler handler = new BodyContentHandler();
        p.parse(buffer,handler, metadata,context);
        return handler;
    }

    //    public v2.ResumeInstance(String archiveName, String filePath,Metadata meta, ParseContext context) {
//        // archiveName: Name of the originating archive the file is from
//        this.archive_name = archiveName;
//        this.file_path = filePath;
//
//    }
    public ResumeInstance(Resume res) {
        super(res.archive_name, res.file_path);
        this.setLemmaFrequency(res.lemma_frequency);
    }
    public ResumeInstance(String archiveName, String filePath, InputStream fileStream) {
        super(archiveName,filePath);
        this.parse(fileStream);
        //this.setLemmaFrequency(this.lemmaFrequency);
        //this.getSentences();
    }
}
