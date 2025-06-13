package classes;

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
import opennlp.tools.util.Span;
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
  static <T> boolean isAllEqual(T[] array) {
    if (array == null || array.length == 0) {
      return false;
    }
    for (int i = 1; i < array.length; i++) {
      if (!Objects.equals(array[0], array[i])) {
        return false;
      }
    }
    return true;
  }

  public static PreparedStatement insertMany(Connection conn,String tableName
      , String[] columns, List<String[]> values) {

    StringBuilder query = new StringBuilder("INSERT INTO " + tableName + " (");
    for (int i = 0; i < columns.length; i++) {
      if (i == columns.length - 1) {
        query.append(columns[i]);
        break;
      }
      query.append(columns[i] + ", ");
    }
    query.append(") VALUES (");

    for (int i = 0; i < values.size(); i++) {
      query.append("(");
      for (int j = 0; j < values.get(i).length; j++) {
        if (j == columns.length - 1) {
          query.append("?");
          break;
        }
        query.append("?, ");
      }
      if (i == values.size() - 1) {
        query.append(")");
        continue;
      }
      query.append("), ");
    }

    try {
      PreparedStatement ps = conn.prepareStatement(query.toString());
      int count = 0;
      for (int i = 0; i < values.size() * columns.length; i += columns.length) {
        String[] _values = values.get(count);
        count++;
        for(int j = 0; j < _values.length; j++) {
          ps.setString(i + j + 1, _values[j]);
        }
      }

      return ps;
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  public static PreparedStatement insertManyIndex(Connection conn,
                                                  _idvPrep[] vals) throws SQLException {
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
      int[] _values = vals[count].deconstruct();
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

  public static PreparedStatement insertMany(Connection conn, String tableName
      , String[] columns, String[][] data) throws SQLException {
    // This insert statement prepares bulk insert statements for the database
    StringBuilder query = new StringBuilder();
    //query.append("INSERT INTO "+tableName+" ");
//    query.append("INSERT INTO "+tableName+"(");
//    for(int i=0;i<columns.length;i++) {
//      if(i==columns.length-1) {
//        query.append(columns[i]);
//        break;
//      }
//      query.append(columns[i]+", ");
//    }
//    query.append(") ");
    query.append("VALUES ");
    for (int d = 0; d < data.length; d++) {
      query.append("( ");
      for (int i = 0; i < columns.length; i++) {
        if (i == columns.length - 1) {
          query.append("?");
          break;
        }
        query.append("?,");
      }
      if (d == data.length - 1) {
        query.append(" )");
        break;
      }
      query.append(" ),\n");
    }

    //query.append(")");
    PreparedStatement stmt = conn.prepareStatement(query.toString());
    for (int i = 0; i < data.length; i++) {

      for (int j = 0; j < columns.length; j++) {
        stmt.setString(i + 1, data[i][j]);
      }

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

  public static ParsedDocument prepareSentences(Connection conn,
                                                Pair<Document,
                                                    String> document_data) {

    // first look for the document and see if its already in the table

    // We must deposit the tokens, lemmas, postags, and nertags
    // from each Word from each Sentence from the Document data,
    // before being able to refer to them to create and deposit
    // the words, sentences, indexes, and document.
    // 1. parse data string into sentences
    String[] sentences = parse_sentences(document_data.getValue());
    //List<r_Sentence> sentenceRecords = new ArrayList<>();
    List<_idvPrep> idvs = new ArrayList<>();
    for (int i = 0; i < sentences.length; i++) {

      String s_data = sentences[i];
      // parse s_data down into tokens, lemmas etc
      String[] s_data_tokens = tokenizer.tokenize(s_data);
      String[] s_data_posTags = posTagger.tag(s_data_tokens);
      String[] s_data_lemmas = lemmatizer.lemmatize(s_data_tokens, s_data_posTags);
      assert s_data_tokens.length == s_data_posTags.length;
      assert s_data_tokens.length == s_data_lemmas.length;
      Sentence s = new Sentence(conn,document_data.getKey().getId(), i);
      List<_idvPrep> indexValue_data = new ArrayList<>();
      for (int j = 0; j < s_data_tokens.length; j++) {
        // mint potentially new tokens
        Token t = new Token(conn,s_data_tokens[j]);
        PartOfSpeech pos = new PartOfSpeech(conn,s_data_posTags[j]);
        Lemma l = new Lemma(conn,s_data_lemmas[j]);
        Word w = new Word(conn,t.getId(), pos.getId(), l.getId(), 0);
//        IndexValue idv = new IndexValue(s,w,j);
        // todo: insertMany index values, they will never be matching
        _idvPrep this_idv = new _idvPrep(s, w, j);
        idvs.add(this_idv);
      }
    }
    try {
      PreparedStatement ps = insertManyIndex(conn,
          idvs.toArray(new _idvPrep[0]));
      SqlStatements.update(conn, ps.toString());
    } catch (SQLException e) {
      e.printStackTrace();
    }
    // Now insertMany on the index values

//    String token_statement = statementBuilder(t,data_tokens);
    return new ParsedDocument(document_data.getKey()
        , idvs.toArray(new _idvPrep[0]));
  }

  public static void NLPSolution(Connection conn,
                                 Pair<Document,
                                     String> document_data) {
    // New algorithm that adds tokens one by one and links them with sentences
    String[] sentences = parse_sentences(document_data.getValue());
    // upsert all sentences with a chronological order
    for (int i = 0; i < sentences.length; i++) {
      Sentence s = new Sentence(conn,document_data.getKey().getId(), i);
      String s_data = sentences[i];
      // parse s_data down into tokens, lemmas etc
      String[] s_data_tokens = tokenizer.tokenize(s_data);
      String[] s_data_posTags = posTagger.tag(s_data_tokens);
      String[] s_data_lemmas = lemmatizer.lemmatize(s_data_tokens, s_data_posTags);
      String[] s_data_nerTags = new String[s_data_tokens.length];
      for (NameFinderME nameFinder : nameFinders) {
        // go through each name finder and extract its type
        assert nameFinder != null;
        Span[] names = nameFinder.find(s_data_tokens);
        for (int ii = 0; ii < names.length; ii++) {
          s_data_nerTags[ii] = names[ii].getType();
        }
      }
      // now fill the words
      for (int ii = 0; ii < s_data_tokens.length; ii++) {

        //Token t = new Token(conn,StringEscape(s_data_tokens[ii]));
        //Token t = new Token(conn,s_data_tokens[ii]);
        //PartOfSpeech p = new PartOfSpeech(conn,s_data_posTags[ii]);
        //Lemma l = new Lemma(conn,StringEscape(s_data_lemmas[ii]));
        //NamedEntityTag net = new NamedEntityTag(conn,s_data_nerTags[ii]);
        //Word w = new Word(conn,t,p,l,net);
        //IndexValue iv = new IndexValue(conn,s,w,ii);
      }
    }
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
