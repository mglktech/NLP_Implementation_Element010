package v2;

import org.apache.tika.config.TikaConfig;
import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.Parser;
import org.apache.tika.sax.BodyContentHandler;
import org.jetbrains.annotations.NotNull;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.xml.sax.SAXException;

import java.io.*;
import java.util.*;

// https://docs.oracle.com/javase/8/docs/api/java/util/zip/ZipFile.html'
public class Resume {
    public String archive_name;
    public String file_path; // dir
    private String file_name;
    public String file_data; // text
    private Sentence[] sentences;
    private Hashtable<String,Integer> lemmaFrequency; //
    public JSONObject encode() {
        // Encode yourself into a JSON object
        JSONObject encoded = new JSONObject();
        encoded.put("archive_name",this.archive_name);
        encoded.put("dir",this.file_path);
        encoded.put("text",this.file_data);
        return encoded;
    }
    public String getFileName() {
        return this.file_name;
    }
    public void getSentences() {
        if(this.sentences == null) {
            String[] sentences = Sentence.SentDetect(this.getText());
            List<Sentence> rtn_sentences = new ArrayList<>();
            for(String sentence : sentences) {
                rtn_sentences.add(new Sentence(sentence));
            }
            this.sentences = rtn_sentences.toArray(new Sentence[0]);
        }
    }
    public Hashtable<String,Integer> getLemmaFrequencyTable() {
        return this.getLemmaFrequencyTable(false);
    }
    public Hashtable<String,Integer> getLemmaFrequencyTable(boolean refresh) {
        if(!refresh && this.lemmaFrequency != null) {
            return this.lemmaFrequency;
        }
        this.lemmaFrequency = new Hashtable<>();
        for(Sentence sentence : this.sentences) {
            for (String f : sentence.filteredLemmas) { // Populate the Token Frequency
                if (!this.lemmaFrequency.containsKey(f)) {
                    this.lemmaFrequency.put(f, 1);
                } else {
                    this.lemmaFrequency.put(f, this.lemmaFrequency.get(f) + 1);
                }
            }
        }
        return this.lemmaFrequency;
    }
    public String getText() {
        return this.file_data;
    }
    public JSONObject toJSON() {
        return this.encode();
    }
    public static JSONArray load() throws IOException, ParseException {
        String fileName = "./src/ZipExtractorContents.json";
        File file = new File(fileName);
        Scanner reader = new Scanner(file);
        StringBuilder buffer = new StringBuilder();
        while(reader.hasNextLine()) {
            buffer.append(reader.nextLine());
        }
        JSONParser parser = new JSONParser();
        JSONArray result = (JSONArray) parser.parse(String.valueOf(buffer));
        return result;
    }
    // https://www.tutorialspoint.com/json/json_java_example.htm
    public String toJsonString() throws IOException {
        // encode; yourself into a JSON Object String representation
        StringWriter sw = new StringWriter();
        JSONObject encoded = this.encode();
        encoded.writeJSONString(sw);
        return sw.toString();
    }
    private void parse(InputStream stream) {
        // Extract the contents of the file
        // return 0 if everything went well
        // return 1 if it could not be configured
        try {
            BodyContentHandler handler = getBodyContentHandler(stream);
            this.file_data = handler.toString();
            if(file_data.isEmpty()) throw new TikaException("File Data cannot be extracted from "+this.file_path); // throw an error if the parsing failed

        }
        catch(IOException | SAXException | TikaException e) {
            System.out.println(e.getMessage());

        }
        //System.out.println(handler.toString());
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

    //    public v2.Resume(String archiveName, String filePath,Metadata meta, ParseContext context) {
//        // archiveName: Name of the originating archive the file is from
//        this.archive_name = archiveName;
//        this.file_path = filePath;
//
//    }
    public Resume(String archiveName, String filePath, InputStream fileStream) {
        this.archive_name = archiveName; // Name of the original ZIP archive
        this.file_path = filePath; // Internal file path to the document within the ZIP file
        this.parse(fileStream);
        //this.getSentences();
    }
}
