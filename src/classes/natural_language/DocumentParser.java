package classes.natural_language;

import classes.jobs.SqlStatements;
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
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

enum Detector {
  SENTENCE(0), TOKEN(1), POS(2), LEMMA(3), NER_DATE(4),
  NER_LOCATION(5), NER_MONEY(6), NER_ORG(7), NER_PERCENT(8),
  NER_PERSON(9), NER_TIME(10);

  Detector(int i) {
  }
}


public class DocumentParser {
  private static final SentenceDetectorME sentenceDetector =
      (SentenceDetectorME) instanceOf(Detector.SENTENCE);
  public static final NameFinderME[] nameFinders = {
      (NameFinderME) instanceOf(Detector.NER_DATE),
      (NameFinderME) instanceOf(Detector.NER_LOCATION),
      (NameFinderME) instanceOf(Detector.NER_MONEY),
      (NameFinderME) instanceOf(Detector.NER_ORG),
      (NameFinderME) instanceOf(Detector.NER_PERCENT),
      (NameFinderME) instanceOf(Detector.NER_PERSON),
      (NameFinderME) instanceOf(Detector.NER_TIME),
  };
  private static final TokenizerME tokenizer =
      (TokenizerME) instanceOf(Detector.TOKEN);
  private static final POSTaggerME posTagger =
      (POSTaggerME) instanceOf(Detector.POS);
  private static final LemmatizerME lemmatizer =
      (LemmatizerME) instanceOf(Detector.LEMMA);

  private static BodyContentHandler getBodyContentHandler(InputStream stream) throws TikaException,
      IOException, SAXException {
    TikaConfig config = new TikaConfig("src/tika-config.xml");
    ParseContext context = new ParseContext();
    Metadata metadata = new Metadata();
    BufferedInputStream buffer = new BufferedInputStream(stream);
    Parser p = new AutoDetectParser(config); // we must use the parser selection from the config to avoid sdout being filled with errors
    BodyContentHandler handler = new BodyContentHandler();
    p.parse(buffer, handler, metadata, context);
    return handler;
  }

  // https://www.baeldung.com/java-array-check-all-equal#:~:text=In%20the%20isAllEqual()%20method,%3B%20otherwise%2C%20it%20returns%20true.
//  static <T> boolean isAllEqual(T[] array) {
//    if (array == null || array.length == 0) {
//      return false;
//    }
//    for (int i = 1; i < array.length; i++) {
//      if (!Objects.equals(array[0], array[i])) {
//        return false;
//      }
//    }
//    return true;
//  }
  public static PreparedStatement insertManyIndex(Connection conn,
                                                  IndexValue[] vals) throws SQLException {
    // todo: use String.format() in appendages to query
    StringBuilder query = new StringBuilder();
    query.append("INSERT INTO " + IndexValue.tableName + "(");
    for (int i = 0; i < IndexValue.columns.length; i++) {
      if (i == IndexValue.columns.length - 1) {
        query.append(IndexValue.columns[i]);
        break;
      }
      query.append(IndexValue.columns[i] + ", ");
    }
    query.append(") ");
    query.append("VALUES ");
    for (int d = 0; d < vals.length; d++) {
      query.append("(");
      for (int i = 0; i < IndexValue.columns.length; i++) {
        if (i == IndexValue.columns.length - 1) {
          query.append("?");
          break;
        }
        query.append("?, ");
      }
      if (d == vals.length - 1) {
        query.append(")");
        continue;
      }
      query.append("), ");
    }

    PreparedStatement stmt = conn.prepareStatement(query.toString());
    int count = 0;
    for (int i = 0; i < vals.length * IndexValue.columns.length; i += IndexValue.columns.length) {
      //int[] _values = vals[count].deconstruct();
      int[] _values = new int[IndexValue.columns.length];
      _values[0] = vals[count].sentence_id;
      _values[1] = vals[count].word_id;
      _values[2] = vals[count].order;
      String[] valStr = new String[_values.length];
      for (int j = 0; j < _values.length; j++) {
        valStr[j] = String.valueOf(_values[j]);
      }
      count++;
      stmt.setString(i + 1, valStr[0]);
      stmt.setString(i + 2, valStr[1]);
      stmt.setString(i + 3, valStr[2]);
    }
    return stmt;
  }

  /**
   * Extract the contents of an Archive into a list of Documents and their data.
   *
   * @param archive The archive you want to extract the files from
   * @return a List of Pairs, where Left is Document and Right is the String
   * of data that Tika extracted
   */
  public static List<Pair<Document, String>> extract(Connection conn,
                                                     Archive archive) {
    // scan the archive, returning a Document and its contents for each file
    List<Pair<Document, String>> documents = new ArrayList<>();
    // Try and extract the contents of the given path
    try {
      ZipFile zip = new ZipFile(archive.getPath());
      Enumeration<? extends ZipEntry> entries = zip.entries();
      while (entries.hasMoreElements()) {
        ZipEntry entry = entries.nextElement();
        if (entry.isDirectory()) {
          continue;
        }
        Document d = new Document(conn,archive.getId(), entry.toString());
        InputStream stream = zip.getInputStream(entry);
        BodyContentHandler handler =
            DocumentParser.getBodyContentHandler(stream);
        if (handler.toString().isEmpty()) continue;
        String DocumentContent = handler.toString();
        documents.add(new Pair<>(d, DocumentContent));
      }
      zip.close();
    } catch (Exception e) {
      e.printStackTrace();
    }
    // open the archive and scan its contents
    return documents;
  }

  public static String parseContent(InputStream stream) throws TikaException, IOException, SAXException {
    BodyContentHandler handler =
        DocumentParser.getBodyContentHandler(stream);
    return handler.toString();

  }

  public static String[] parse_sentences(String docData) {
    assert sentenceDetector != null;
    return sentenceDetector.sentDetect(docData);
  }
  public static SentenceRecord[] parse_input(String docData) {
    // fully parse the inputted string into a set of sentence records

    assert tokenizer != null;
    assert posTagger != null;
    assert lemmatizer != null;
    String[] sentences = parse_sentences(docData);
    SentenceRecord[] records = new SentenceRecord[sentences.length];
    for (int i = 0; i < sentences.length; i++) {
      String[] tokens = tokenizer.tokenize(sentences[i]);
      String[] posTags = posTagger.tag(tokens);
      String[] lemmas = lemmatizer.lemmatize(tokens,posTags);
      records[i] = new SentenceRecord(tokens, posTags, lemmas);
    }
    return records;
    }

  public static Pair<Integer,IndexValue[]> prepareSentences(Connection conn,
                                                Pair<Document,
                                                    String> document_data) {

    // first look for the document and see if its already in the table

    // We must deposit the tokens, lemmas, postags, and nertags
    // from each Word from each Sentence from the Document data,
    // before being able to refer to them to create and deposit
    // the words, sentences, indexes, and document.

    // todo: I don't want the program to be responsible for making this chain
    //  of insert statements, if for any reason it crashes in the middle of
    //  this process, we would have fragmented data in the form of partially
    //  tokenized documents. Solution is to move all of this logic on to the
    //  database using a Transaction.

    // 1. parse data string into sentences
    String[] sentences = parse_sentences(document_data.getValue());
    //List<r_Sentence> sentenceRecords = new ArrayList<>();
    List<IndexValue> indexes = new ArrayList<>();
    for (int i = 0; i < sentences.length; i++) {

      String s_data = sentences[i];
      // parse s_data down into tokens, lemmas etc
      assert tokenizer != null;
      String[] s_data_tokens = tokenizer.tokenize(s_data);
      assert posTagger != null;
      String[] s_data_posTags = posTagger.tag(s_data_tokens);
      assert lemmatizer != null;
      String[] s_data_lemmas = lemmatizer.lemmatize(s_data_tokens, s_data_posTags);
      assert s_data_tokens.length == s_data_posTags.length;
      assert s_data_tokens.length == s_data_lemmas.length;
      Sentence s = new Sentence(conn,document_data.getKey().getId(), i);
      for (int j = 0; j < s_data_tokens.length; j++) {
        // mint potentially new tokens
        Token t = new Token(conn,s_data_tokens[j]);
        PartOfSpeech pos = new PartOfSpeech(conn,s_data_posTags[j]);
        Lemma l = new Lemma(conn,s_data_lemmas[j]);
        Word w = new Word(conn,t.getId(), pos.getId(), l.getId(), 0);
        IndexValue idv = new IndexValue(conn,s.getId(),w.getId(),j);
        indexes.add(idv);
      }
    }
    try {
      // todo -> This prepared statement inserts All index values from the
      //  document at once. Test its necessity and feasibility in plpgsql.
      PreparedStatement ps = insertManyIndex(conn,
          indexes.toArray(new IndexValue[0]));
      SqlStatements.update(conn, ps.toString());
    } catch (SQLException e) {
      e.printStackTrace();
    }
    // Now insertMany on the index values

//    String token_statement = statementBuilder(t,data_tokens);
    return new Pair<>(document_data.getKey().getId()
        , indexes.toArray(new IndexValue[0]));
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
          in = new FileInputStream("./src/OpenNLP_Models/en-ner-percentage" +
              ".bin");
          yield new NameFinderME(new TokenNameFinderModel(in));
        case NER_PERSON:
          in = new FileInputStream("./src/OpenNLP_Models/en-ner-person.bin");
          yield new NameFinderME(new TokenNameFinderModel(in));
        case NER_TIME:
          in = new FileInputStream("./src/OpenNLP_Models/en-ner-time.bin");
          yield new NameFinderME(new TokenNameFinderModel(in));
      };
    } catch (Exception e) {
      System.out.println(e);
      return null;
    }
  }
}
