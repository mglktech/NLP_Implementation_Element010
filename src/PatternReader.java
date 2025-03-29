import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Scanner;
public class PatternReader {
    // Used for building jz_skill_patterns.jsonl into a useable component in OpenNLP
    String fileName = "./src/jz_skill_patterns.jsonl";
    File f = new File(fileName);
    public PatternReader() throws FileNotFoundException, ParseException {
        Scanner sc  = new Scanner(f);
        JSONParser parser = new JSONParser();
        JSONArray jsonArray = new JSONArray();
        while (sc.hasNextLine()) {
            JSONObject obj = (JSONObject) parser.parse(sc.nextLine());
            jsonArray.add(obj);
        }
        sc.close();
        for(int i = 0; i < jsonArray.size(); i++) {
            JSONObject obj = (JSONObject) jsonArray.get(i);
            System.out.println(obj.toJSONString());
        }

    }
}
