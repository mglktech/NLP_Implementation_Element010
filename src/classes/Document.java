package classes;


import opennlp.tools.lemmatizer.LemmatizerME;
import opennlp.tools.lemmatizer.LemmatizerModel;
import opennlp.tools.namefind.NameFinderME;
import opennlp.tools.namefind.TokenNameFinderModel;
import opennlp.tools.postag.POSModel;
import opennlp.tools.postag.POSTaggerME;
import opennlp.tools.sentdetect.SentenceDetectorME;
import opennlp.tools.sentdetect.SentenceModel;
import opennlp.tools.tokenize.TokenizerME;
import opennlp.tools.tokenize.TokenizerModel;
import org.apache.tika.config.TikaConfig;
import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.Parser;
import org.apache.tika.sax.BodyContentHandler;
import org.xml.sax.SAXException;

import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;



enum Detector {
  SENTENCE(0),TOKEN(1),POS(2),LEMMA(3),NER_DATE(4),
  NER_LOCATION(5),NER_MONEY(6),NER_ORG(7),NER_PERCENT(8),
  NER_PERSON(9),NER_TIME(10);
  ;

  Detector(int i) {
  }
}
class DocumentParser {
  private static final SentenceDetectorME sentenceDetector =
      (SentenceDetectorME) instanceOf(Detector.SENTENCE);
  private static TokenizerME tokenizer =
      (TokenizerME) instanceOf(Detector.TOKEN);
  private static POSTaggerME posTagger =
      (POSTaggerME) instanceOf(Detector.POS);
  private static LemmatizerME lemmatizer =
      (LemmatizerME) instanceOf(Detector.LEMMA);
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
   * Extract the contents of an Archive into a list of Documents and their data.
   * @param archive The archive you want to extract the files from
   * @return a List of Pairs, where Left is Document and Right is the String
   * of data that Tika extracted
   */
  public List<Pair<Document,String>> extract(Archive archive) {
    // scan the archive, returning a Document and its contents for each file
    List<Pair<Document,String>> documents = new ArrayList<>();
    // Try and extract the contents of the given path
    try {
      ZipFile zip = new ZipFile(archive.getPath());
      Enumeration<? extends ZipEntry> entries = zip.entries();
      while(entries.hasMoreElements()) {
        ZipEntry entry = entries.nextElement();
        if (entry.isDirectory()) {
          continue;
        }
        Document d = new Document(archive,entry.toString());
        InputStream stream = zip.getInputStream(entry);
        BodyContentHandler handler =
            DocumentParser.getBodyContentHandler(stream);
        if(handler.toString().isEmpty()) continue;
        String DocumentContent = handler.toString();
        documents.add(new Pair<>(d,DocumentContent));
      }
      zip.close();
    }
    catch (Exception e) {
      e.printStackTrace();
    }
    // open the archive and scan its contents
    return documents;
  }
  private static Object instanceOf(Detector detector) {
    InputStream in;
    try {
      return switch (detector) {
        case SENTENCE:
          in = new FileInputStream("./src/OpenNLP_Models/opennlp-en-ud-ewt-sentence-1.2-2.5.0.bin");
          yield new SentenceDetectorME(new SentenceModel(in));
        case TOKEN:
          in = new FileInputStream("./src/OpenNLP_Models/opennlp-en-ud-ewt-tokens-1.2-2.5.0.bin");
          yield new TokenizerME(new TokenizerModel(in));
        case POS:
          in = new FileInputStream("./src/OpenNLP_Models/opennlp-en-ud-ewt-pos-1.2-2.5.0.bin");
          yield new POSTaggerME(new POSModel(in));
        case LEMMA:
          in = new FileInputStream("./src/OpenNLP_Models/opennlp-en-ud-ewt-lemmas-1.2-2.5.0.bin");
          yield new LemmatizerME(new LemmatizerModel(in));
        case NER_DATE:
          in = new FileInputStream("./src/OpenNLP_Models/en-ner-date.bin");
          yield new NameFinderME(new TokenNameFinderModel(in));
        case NER_LOCATION:
          in = new FileInputStream("./src/OpenNLP_Models/en-ner-location.bin");
          yield new NameFinderME(new TokenNameFinderModel(in));
        case NER_MONEY:
          in = new FileInputStream("./src/OpenNLP_Models/en-ner-money.bin");
          yield new NameFinderME(new TokenNameFinderModel(in));
        case NER_ORG:
          in = new FileInputStream("./src/OpenNLP_Models/en-ner-organization" +
              ".bin");
          yield new NameFinderME(new TokenNameFinderModel(in));
        case NER_PERCENT:
          in = new FileInputStream("./src/OpenNLP_Models/en-ner-percent.bin");
          yield new NameFinderME(new TokenNameFinderModel(in));
        case NER_PERSON:
          in = new FileInputStream("./src/OpenNLP_Models/en-ner-person.bin");
          yield new NameFinderME(new TokenNameFinderModel(in));
        case NER_TIME:
          in = new FileInputStream("./src/OpenNLP_Models/en-ner-time.bin");
          yield new NameFinderME(new TokenNameFinderModel(in));
      };
    }
    catch(Exception e) {
      System.out.println(e);
      return null;
    }
  }
}



interface SqlStatements {
  // Create, read, update, delete.
  String upsert();
  String getDatabaseId();
}
abstract class BasicIdClass {
  private int id;
  public void setId(int id) {
    this.id = id;
  }
  public int getId() {
    return id;
  }
}
abstract class BasicDataClass extends BasicIdClass {
  String data;
  BasicDataClass(String data) {
    this.data = data;
  }
}
class Token extends BasicDataClass implements SqlStatements {
  Token(String data) {
    super(data);
  }
  @Override
  public String upsert() {
    return String.format("INSERT IGNORE INTO Tokens VALUES ('%s')", data);
  }
  @Override
  public String getDatabaseId() {
    return String.format("SELECT tokenid FROM Tokens WHERE tokendata = '%s'",
        data);
  }
}
class PartOfSpeech extends BasicDataClass implements SqlStatements {
  PartOfSpeech(String data) {
    super(data);
  }

  @Override
  public String upsert() {
    return String.format("INSERT IGNORE INTO postags VALUES ('%s')", data);
  }

  @Override
  public String getDatabaseId() {
    return String.format("SELECT postagid FROM postags WHERE postagdata = '%s'",
        data);
  }
}
class Lemma extends BasicDataClass implements SqlStatements{
  Lemma(String data) {
    super(data);
  }

  @Override
  public String upsert() {
    return String.format("INSERT IGNORE INTO lemmas VALUES ('%s')", data);
  }

  @Override
  public String getDatabaseId() {
    return String.format("SELECT lemmaid FROM lemmas WHERE lemmadata = '%s'",
        data);
  }
}

class NamedEntityTag extends BasicDataClass implements SqlStatements{
  NamedEntityTag(String data) {
    super(data);
  }
  @Override
  public String upsert() {
    return String.format("INSERT IGNORE INTO nertags VALUES ('%s')", data);
  }

  @Override
  public String getDatabaseId() {
    return String.format("SELECT nertagid FROM nertags WHERE nertagdata = '%s'", data);
  }
}

class Archive extends BasicIdClass implements SqlStatements  {
  private final String name;
  private final String path;
  public Archive(String name, String path) {
    this.name = name;
    this.path = path;
  }
  public String getName() {
    return name;
  }
  public String getPath() {
    return path;
  }
  @Override
  public String upsert() {
    return String.format("INSERT IGNORE INTO archives VALUES ('%s,%s')", name,
        path);
  }

  @Override
  public String getDatabaseId() {
    return String.format("SELECT archiveid FROM archives WHERE archivePath = " +
        "'%s'", path);
  }
}

public class Document extends BasicIdClass implements SqlStatements {
  private final Archive archive;
  private final String path;
  Document(Archive archive, String path) {
    this.archive = archive;
    this.path = path;
  }

  @Override
  public String upsert() {
    return String.format("INSERT IGNORE INTO documents VALUES('%s,%s')",
        archive.getId(),path);
  }

  @Override
  public String getDatabaseId() {
    return String.format("SELECT documentid FROM documents WHERE " +
        "documentarchiveid = " +
        "'%s' AND documentfilepath = '%s'",archive.getId(),path);
  }
}

class Sentence extends BasicIdClass implements SqlStatements{
  // refer to document
  Document document;
  int order;
  Sentence(Document document, int order) {
    this.document = document;
    this.order = order;
  }

  @Override
  public String upsert() {
    return String.format("INSERT INTO sentences VALUES('%d',%d)",
        document.getId(),order);
  }

  @Override
  public String getDatabaseId() {
    return String.format("SELECT sentenceid FROM sentences WHERE " +
        "sentencedocumentid = '%s' AND sentenceorder = '%s'",document.getId(),order);
  }

  // perform NLP on the sentence
}

class Word extends BasicIdClass implements SqlStatements{
  Token token;
  PartOfSpeech POS;
  Lemma lemma;
  NamedEntityTag NERTag;
  Word(Token token, PartOfSpeech POS, Lemma lemma, NamedEntityTag NERTag) {
    this.token = token;
    this.POS = POS;
    this.lemma = lemma;
    this.NERTag = NERTag;
  }

  @Override
  public String upsert() {
    return String.format("INSERT IGNORE INTO words VALUES('%d','%d','%d'," +
        "'%d')", token.getId(),POS.getId(),lemma.getId(),NERTag.getId());
  }

  @Override
  public String getDatabaseId() {
    return String.format("SELECT wordid FROM words WHERE wordtokenid = '%d' " +
        "AND wordpostagid = '%d' AND wordlemmaid = '%d' AND wordnertagid = " +
        "'%d",token.getId(),POS.getId(),lemma.getId(),NERTag.getId());
  }
}

class IndexValue extends BasicIdClass implements SqlStatements {
  Sentence sentence;
  Word word;
  int order;
  IndexValue(Sentence sentence, Word word, int order) {
    this.sentence = sentence;
    this.word = word;
    this.order = order;
  }

  @Override
  public String upsert() {
    return String.format("INSERT IGNORE INTO index VALUES(%d,%d,%d)",sentence.getId(),word.getId(),order);
  }

  @Override
  public String getDatabaseId() {
    return String.format("Select indexid FROM index WHERE indexsentenceid = " +
        "'%d' AND indexwordid = '%d' AND indexorder = '%d'", sentence.getId(),word.getId(),order);
  }
}


