package classes;


import opennlp.tools.lemmatizer.LemmatizerME;
import opennlp.tools.postag.POSTaggerME;
import opennlp.tools.sentdetect.SentenceDetectorME;
import opennlp.tools.tokenize.TokenizerME;
import org.apache.tika.config.TikaConfig;
import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.Parser;
import org.apache.tika.sax.BodyContentHandler;
import org.xml.sax.SAXException;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

class Archive {
  private String name;
  private String path;
  public Archive(String name, String path) {
    this.name = name;
    this.path = path;
  }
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

  public List<Pair<Document,String>> extract() {
    // scan the archive, returning a Document and its contents for each file
    List<Pair<Document,String>> documents = new ArrayList<>();
    this.name = this.path.substring(this.path.lastIndexOf("/")+1);
    // Try and extract the contents of the given path
    try {
      ZipFile zipFile = new ZipFile(this.path);
      Enumeration<? extends ZipEntry> entries = zipFile.entries();
      while(entries.hasMoreElements()) {
        ZipEntry entry = entries.nextElement();
        if (entry.isDirectory()) {
          continue;
        }
        Document d = new Document(this,entry.toString());
        InputStream stream = zipFile.getInputStream(entry);
        BodyContentHandler handler = getBodyContentHandler(stream);
        if(handler.toString().isEmpty()) continue;
        String DocumentContent = handler.toString();
        documents.add(new Pair<>(d,DocumentContent));
      }
      zipFile.close();
    }
    catch (Exception e) {
      e.printStackTrace();
    }
    // open the archive and scan its contents
    return documents;
  }
}


class DocumentParser {
  private static SentenceDetectorME sentenceDetector;
  private static TokenizerME tokenizer;
  private static POSTaggerME posTagger;
  private static LemmatizerME lemmatizer;

}

public class Document {
  private Archive archive;
  private String path;
  Document(Archive archive, String path) {
    this.archive = archive;
    this.path = path;
  }
  public static void Parse(String data) {

  }
  // use Apache tika to extract the contents of the Document
}

class Sentence {
  // refer to document
  Document document;
  int order;
  Sentence(Document document, int order) {
    this.document = document;
    this.order = order;
  }
  // perform NLP on the sentence
}

abstract class BasicDataClass {
  String data;
  BasicDataClass(String data) {
    this.data = data;
  }
}
class Token extends BasicDataClass {
  Token(String data) {
    super(data);
  }
}
class PartOfSpeech extends BasicDataClass{

  PartOfSpeech(String data) {
    super(data);
  }
}
class Lemma extends BasicDataClass{
  Lemma(String data) {
    super(data);
  }
}
class NamedEntityTag extends BasicDataClass{
  NamedEntityTag(String data) {
    super(data);
  }
}

class Word {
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

}

class IndexValue {
  Sentence sentence;
  Word word;
  int order;
  IndexValue(Sentence sentence, Word word, int order) {
    this.sentence = sentence;
    this.word = word;
    this.order = order;
  }
}


