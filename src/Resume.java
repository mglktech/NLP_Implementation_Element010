import org.apache.tika.config.TikaConfig;
import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.Parser;
import org.apache.tika.sax.BodyContentHandler;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.xml.sax.SAXException;

import java.io.*;
import java.util.Hashtable;
import java.util.Scanner;

// https://docs.oracle.com/javase/8/docs/api/java/util/zip/ZipFile.html'
public class Resume {
    private String archive_name;
    private String file_path; // dir
    private String file_name;
    private String file_data; // text


    public JSONObject encode() {
        // Encode yourself into a JSON object
        JSONObject encoded = new JSONObject();
        encoded.put("archive_name",this.archive_name);
        encoded.put("dir",this.file_path);
        encoded.put("text",this.file_data);
        return encoded;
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
    private int _parse(InputStream stream) throws IOException, SAXException, TikaException {
        // Extract the contents of the file
        // return 0 if everything went well
        // return 1 if it could not be configured
        TikaConfig config = new TikaConfig("src/tika-config.xml");
        ParseContext context = new ParseContext();
        Metadata metadata = new Metadata();
        BufferedInputStream buffer = new BufferedInputStream(stream);
        Parser p = new AutoDetectParser(config); // we must use the parser selection from the config to avoid sdout being filled with errors
        BodyContentHandler handler = new BodyContentHandler();
        try {
            p.parse(buffer,handler, metadata,context);
            //System.out.println(this.file_path +" parsed successfully");
            this.file_data = handler.toString();
            if(file_data.isEmpty()) throw new TikaException("File Data cannot be extracted from "+this.file_path); // throw an error if the parsing failed
            return 0;
        }
        catch(IOException | SAXException | TikaException e) {
            System.out.println(e.getMessage());
            return 1;
        }
        //System.out.println(handler.toString());
    }
//    public Resume(String archiveName, String filePath,Metadata meta, ParseContext context) {
//        // archiveName: Name of the originating archive the file is from
//        this.archive_name = archiveName;
//        this.file_path = filePath;
//
//    }
    public Resume(String archiveName, String filePath, InputStream fileStream) {
        this.archive_name = archiveName; // Name of the original ZIP archive
        this.file_path = filePath; // Internal file path to the document within the ZIP file
        try {
            this._parse(fileStream);
        }
        catch(IOException | SAXException | TikaException e) {
            e.printStackTrace();
        }
    }
}
