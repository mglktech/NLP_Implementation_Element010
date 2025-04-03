import v2.Corpus;
import v2.Resume;

import java.io.*;
import java.util.*;

import static java.lang.Math.log10;

public class Main {
//    public static Hashtable<String, Resume> extract(String src) {
//        ZipExtractor ze = new ZipExtractor(src);
//        try {
//            ze.extract();
//            ze.writeToFile();
//        } catch (IOException e) {
//            System.out.println("Error extracting zip file " + src + ": " + e.getMessage());
//        }
//        return ze.getResumes();
//    }


//    public static void tf_idf(Hashtable<String, Resume> resumes) {
//        int outer_counter = 0;
//        int max = resumes.size();
//        Hashtable<String, Integer> tokenFrequency = new Hashtable<>();
//        Hashtable<String, Integer> tokenDocumentFrequency = new Hashtable<>();
//        for (Resume r : resumes.values()) {
//            r.getSentences(); // make sure
//            Hashtable<String, Integer> r_tokenFrequency = r.getTokenFrequency(); // inner hash table for the resumes
//            // token frequency
//            for (String token : r_tokenFrequency.keySet()) {
//                if (tokenFrequency.containsKey(token)) {
//                    tokenFrequency.put(token, tokenFrequency.get(token) + r_tokenFrequency.get(token));
//                } else {
//                    tokenFrequency.put(token, r_tokenFrequency.get(token));
//                }
//            }
//            for (String token : r_tokenFrequency.keySet()) {  // Populate the token Document Frequency
//                if (tokenDocumentFrequency.containsKey(token)) {
//                    tokenDocumentFrequency.put(token, tokenDocumentFrequency.get(token) + 1);
//                } else {
//                    tokenDocumentFrequency.put(token, 1);
//                }
//            }
//
//        }
//
//
//    }


//    public static void Initialize() {
//        Hashtable<String, Resume> resumes = extract("./src/archives/archive.zip");
//        int c = 0;
//        int max = resumes.size();
//        Hashtable<String, Integer> tokenDocumentFrequency = new Hashtable<>();
//        // count the number of documents that contain this token.
//        for (Resume r : resumes.values()) {
//            c += 1;
//            System.out.print("[" + c + "/" + max + "] Extracting information from " + r.file_path + "...                \r");
//
//            Set<String> tokenSet = r.getTokenFrequency().keySet();
//            for (String token : tokenSet) {  // Populate the token Document Frequency
//                if (tokenDocumentFrequency.containsKey(token)) {
//                    tokenDocumentFrequency.put(token, tokenDocumentFrequency.get(token) + 1);
//                } else {
//                    tokenDocumentFrequency.put(token, 1);
//                }
//            }
//
//        }
//        int filter_count = 0;
//        File f = new File("./src/temp/tf_idf.csv");
//
//        if (!f.exists()) {
//            try {
//                f.createNewFile();
//
//
//            } catch (IOException e) {
//                e.printStackTrace();
//                return;
//            }
//        }
//        try {
//            FileWriter fw = new FileWriter(f);
//            StringBuilder fileData = new StringBuilder();
//            for (String s : tokenFrequency.keySet()) {
//
//                // Frequency for
//                // TF-IDF
//
//                if (s == null) continue;
//                if (tokenDocumentFrequency.get(s) < (double) max / 100) {
//                    continue;
//                    // if the token is found in less than 1% of all documents, ignore it
//                }
//                double dampened_freq = log10((tokenFrequency.get(s)) + 1); // the Term Frequency
//                double inverseDocumentFrequency = log10(((double) max / tokenDocumentFrequency.get(s)) + 1);
//                double tf_idf = ((dampened_freq * inverseDocumentFrequency));
//                // TF-IDF rounded to two decimal places
//                filter_count += 1;
//                System.out.println(s + " > " + tf_idf);
//                String output = s + "||" + dampened_freq + "||" + inverseDocumentFrequency + "||" + tf_idf + "\r\n";
//                fileData.append(output);
//                // Token count before >10: 41218
//                // Token count >10: 7307
//                // Token count Threshold 1%:
//                // log10 the output as it encapsulates the entire corpus
//            }
//            fw.write(fileData.toString());
//            fw.flush();
//            fw.close();
//
//
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//
//
//        System.out.println("Total tokens: " + filter_count);
//
//    }

    public static void main(String[] args) {
            Corpus corpus = new Corpus();
            corpus.Import("./src/archives/archive.zip");
    }

}