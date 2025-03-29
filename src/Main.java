import opennlp.tools.tokenize.Tokenizer;
import opennlp.tools.tokenize.TokenizerME;
import opennlp.tools.tokenize.TokenizerModel;
import opennlp.tools.util.Span;
import v2.JobDescription;
import v2.JobDescriptionsReader;
import v2.SkillSentence;
import java.io.*;
import java.util.*;


//public class Main {
//    public static void main(String[] args) {
//        Detector detector = new DefaultDetector();
//        Metadata metadata = new Metadata();
//        File f  = new File("C:/Users/mrmic/OneDrive/Documents/Requirements.docx");
//        try {
//            InputStream is = new BufferedInputStream(new FileInputStream(f));
//            System.out.println(is);
//            MediaType mediaType = detector.detect(is, metadata);
//            String str = mediaType.toString();
//            System.out.println(str);
//            AutoDetectParser p = new AutoDetectParser();
//            ParseContext context = new ParseContext();
//            BodyContentHandler handler = new BodyContentHandler();
//            p.parse(is,handler, metadata, context);
//            System.out.println(handler.toString());
//        } catch(Exception e) {
//            e.printStackTrace();
//        }
//
//
//
//    }
//}

// public static  void main(String[] args) throws IOException, ParseException {
//        //extract("src/archives/archive.zip");
//        JSONArray Resumes = Resume.load();
//        System.out.println(Resumes.size());
//        PatternReader pr = new PatternReader();
//        try (InputStream modelIn = new FileInputStream("./src/langModel.bin")) {
//             TokenizerModel model = new TokenizerModel(modelIn);
//             SimpleTokenizer stokenizer = SimpleTokenizer.INSTANCE;
//             TokenizerME tokenizer = new TokenizerME(model);
//             JSONObject one = (JSONObject) Resumes.getFirst();
//             String text = (String) one.get("text");
//             String[] tokens = stokenizer.tokenize(text);
//             System.out.println(Arrays.toString(tokens));
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
//    }

public class Main {
    public static void extract(String src) {
        Hashtable<String,Resume> resumes = new Hashtable();
        ZipExtractor ze = new ZipExtractor(src);
        try {
            ze.extract();
            ze.writeToFile();
        }
        catch(IOException e) {
            System.out.println("Error extracting zip file "+src+": "+e.getMessage());
        }
    }
    public static void TokenizeSkillset(JobDescriptionsReader reader) throws IOException{
        TokenizeSkillset(reader,reader.jobDescriptions.size());
    }
    public static void TokenizeSkillset(JobDescriptionsReader reader, int limit) throws IOException{
        int counter = 0;
        int startingPos = 1;
        int endPos;
        List<SkillSentence> SkillSentences = new ArrayList<>();
        for(JobDescription jobDescription : reader.jobDescriptions) {
            counter+=1;
            if(counter > limit) {break;}
            endPos = counter;
            System.out.print("Adding Skills... ("+counter+"/"+limit+"["+Math.round(((double)counter / (double)limit)*100)+"%]) \r");
            //skill_data.append(jobDescription.skills + "\n");
            //skillset.addTokens(tokens);
            // Save the sentences to a file and write to it every 1000 sentences.
            SkillSentence s = new SkillSentence(jobDescription.skills);
            SkillSentences.add(s);
            if(counter % 10000 == 0 || counter == limit) {
                // Save sentences.json
                // sentences_1.bin
                // sentences_2.bin each 100mb big?
                File file = new File("./src/temp/key_skill_sentences_"+startingPos+"-"+endPos+".bin");
                if(file.exists()) {
                    SkillSentences = new ArrayList<>();
                    startingPos = endPos;
                    continue;
                }
                //FileWriter fw = new FileWriter(file);
                FileOutputStream fos = new FileOutputStream(file);
                ObjectOutputStream oos = new ObjectOutputStream(fos);
                oos.writeObject(SkillSentences);
                oos.flush();
                oos.close();
                fos.close();
                SkillSentences = new ArrayList<>();
                startingPos = endPos;

            }
        } // save / load skillset.java
        System.out.println("\nDone!");



    }
    public static List<SkillSentence> loadTokenizedSkillset() throws IOException, ClassNotFoundException {
        return loadTokenizedSkillset(-1);
    }
    public static List<SkillSentence> loadTokenizedSkillset(int count) throws IOException, ClassNotFoundException {
        List<SkillSentence> final_sentences = new ArrayList<SkillSentence>();
        File folder = new File("./src/temp/");
        File[] listOfFiles = folder.listFiles();
        int c = 0;
        for(File file : listOfFiles) {
            if(c >= count && count != -1) continue;
            List<SkillSentence> sentences;
            System.out.print("Reading "+file.getName()+" \r");
            FileInputStream fis = new FileInputStream(file);
            ObjectInputStream ois = new ObjectInputStream(fis);
            sentences = (ArrayList<SkillSentence>) ois.readObject();
            final_sentences.addAll(sentences);
            c+=1;
        }
        System.out.println("all Sentences: "+final_sentences.size());
        return final_sentences;
    }
    public static void main(String[] args) throws IOException, ClassNotFoundException {
        TokenizeSkillset(new JobDescriptionsReader(),1000);
        List<SkillSentence> skillSentences = loadTokenizedSkillset();
        for(int i=0;i<skillSentences.size();i++) {
            System.out.print("Part of Speech Tagging... ("+i+"/"+skillSentences.size()+") \r");
            skillSentences.get(i).POSTag();
            skillSentences.get(i).Lemmatize();
            skillSentences.get(i).Chunk();
        }
        SkillSentence s = skillSentences.get(1);
        for(int i=0; i<s.tokens.length;i++) {
            System.out.print(s.tokens[i] + " : ");
            System.out.print(s.posTags[i] + " | ");
            System.out.print(s.chunks[i] + " | ");
            System.out.println(s.lemmas[i]);
        }



    }

}