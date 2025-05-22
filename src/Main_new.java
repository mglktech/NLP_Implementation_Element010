//import classes.*;
//import org.apache.tika.config.TikaConfig;
//import org.apache.tika.exception.TikaException;
//import org.apache.tika.metadata.Metadata;
//import org.apache.tika.parser.AutoDetectParser;
//import org.apache.tika.parser.ParseContext;
//import org.apache.tika.parser.Parser;
//import org.apache.tika.sax.BodyContentHandler;
//import org.xml.sax.SAXException;
//
//import java.io.*;
//import java.sql.Time;
//import java.time.Instant;
//import java.util.*;
//import java.util.zip.ZipEntry;
//import java.util.zip.ZipFile;
//
//public class Main_new {
//
//
//    public static void set_warning_log() {
//        File logs = new File("./logs.txt");
//      try {
//          logs.createNewFile();
//          System.setErr(new PrintStream(logs));
//      } catch (Exception e) {
//          throw new RuntimeException(e);
//      }
//    }
//
//    public static List<String> getSources(String[] dirs) {
//        Collection<Thread> tbuf = new ArrayList<>();
//        Collection<Directory> directories = new ArrayList<>();
//        List<String> sources = new ArrayList<>();
//        for (String dir : dirs) {
//            Directory d = new Directory(dir);
//            directories.add(d);
//            Thread t = new Thread(d);
//            t.start();
//            tbuf.add(t);
//        }
//        while(!tbuf.isEmpty()) {
//            tbuf.removeIf(t -> !t.isAlive());
//        }
//        for(Directory d : directories) {
//            for(Pair<String,Long> f : d.files) {
//                sources.add(f.getKey());
//            }
//        }
//        return sources;
//    }
//    public static List<Pair<Thread,DocumentScanner>> startThreads(List<String> sources) {
//        int max =  Runtime.getRuntime().availableProcessors();
//        if(max > 1) {
//            max = (int) max / 2;
//        }
//        List<Pair<Thread,DocumentScanner>> scanners = new ArrayList<>();
//        for(int i = 0; i < max; i++) {
//            DocumentScanner ds = new DocumentScanner(i);
//            ds.setSource(sources.get(i));
//            Thread t = new Thread(ds);
//            t.start();
//            Pair<Thread,DocumentScanner> tds = new Pair<>(t, ds);
//            scanners.add(tds);
//        }
//        return scanners;
//    }
//
//    public static void main(String[] args) {
//        set_warning_log();
//        String[] dirs = {
//            //"C:/Users/mrmic",
//            "Z:/",
//        };
//        List<String> sources = getSources(dirs);
//        List<Document> documents = new ArrayList<>();
//        List<Document> results = new ArrayList<>();
//        List<Pair<Thread,DocumentScanner>> scanners = startThreads(sources);
//        // the starting iterator on scanners will be the same as the amount
//        // of threads this runtime has
//        int iteration = 0;
//        iteration += Runtime.getRuntime().availableProcessors();
//        boolean finished = false;
//        Ui.reprint(true);
//        String buffer = "";
//        while(!finished) {
//            String inner_buffer = "Iteration:" + iteration;
//            if(!inner_buffer.equals(buffer)) {
//                buffer = inner_buffer;
//                Ui.print(buffer);
//            }
//
//            for(Pair<Thread,DocumentScanner> tds : scanners) {
//                Thread t = tds.getKey();
//                DocumentScanner ds = tds.getValue();
//                if(iteration == sources.size()) {
//                    ds.status = SysEnum.HALT;
//                    finished = true;
//                    break;
//                }
//                if(ds.level == NlpEnum.NER) {
//                    results.add(ds.result);
//                    ds.setSource(sources.get(iteration));
//                    iteration+=1;
//                    continue;
//                }
//                if(ds.getSource() == null) {
//                    ds.setSource(sources.get(iteration));
//                    iteration+=1;
//                    continue;
//                }
//
//            }
//
//        }
//        for(Document d : results) {
//            if(d.getFileData().isEmpty()) {
//                Ui.println(d.getSrc() + " is empty");
//            }
//            else {
//                Ui.println(d.getSrc() + " has "+d.getSentences().length+" sentences");
//            }
//        }
//
//        // Start up as many Document Scanners as there are threads available
//        // they should all use their own instance of NlpTools
//
//    }
//
//
//}