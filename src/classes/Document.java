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
import java.sql.*;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

enum SqlEnums {
  SELECT(0),INSERT(1);
  SqlEnums(int i){}
}

enum Detector {
  SENTENCE(0),TOKEN(1),POS(2),LEMMA(3),NER_DATE(4),
  NER_LOCATION(5),NER_MONEY(6),NER_ORG(7),NER_PERCENT(8),
  NER_PERSON(9),NER_TIME(10);
  ;

  Detector(int i) {
  }
}

record r_Sentence (String[] tokens, String[] postags, String[] lemmas
                   ){

}
record _idvPrep(Sentence s, Word w, int orderVal) {
  public int[] deconstruct() {
    int sid = s.getId();
    int wid = w.getId();
    return new int[] { s.getId(),
        w.getId(),
        orderVal};
  }
}

record ParsedDocument(Document document, _idvPrep[] idvs) {}

class DocumentParser {
  private static final SentenceDetectorME sentenceDetector =
      (SentenceDetectorME) instanceOf(Detector.SENTENCE);
  private static TokenizerME tokenizer =
      (TokenizerME) instanceOf(Detector.TOKEN);
  private static POSTaggerME posTagger =
      (POSTaggerME) instanceOf(Detector.POS);
  private static LemmatizerME lemmatizer =
      (LemmatizerME) instanceOf(Detector.LEMMA);
  private static final NameFinderME[] nameFinders = {
      (NameFinderME) instanceOf(Detector.NER_DATE),
      (NameFinderME) instanceOf(Detector.NER_LOCATION),
      (NameFinderME) instanceOf(Detector.NER_MONEY),
      (NameFinderME) instanceOf(Detector.NER_ORG),
      (NameFinderME) instanceOf(Detector.NER_PERCENT),
      (NameFinderME) instanceOf(Detector.NER_PERSON),
      (NameFinderME) instanceOf(Detector.NER_TIME),
  };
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

  public static PreparedStatement insertManyIndex (Connection conn,
                                                   _idvPrep[] vals) throws SQLException {
    StringBuilder query = new StringBuilder();
    query.append("INSERT INTO "+IndexValue.tableName+"(");
    for(int i=0;i<IndexValue.columns.length;i++) {
      if(i==IndexValue.columns.length-1) {
        query.append(IndexValue.columns[i]);
        break;
      }
      query.append(IndexValue.columns[i]+", ");
    }
    query.append(") ");
    query.append("VALUES ");
    for(int d=0;d<vals.length;d++) {
      query.append("(");
      for(int i=0;i<IndexValue.columns.length;i++) {
        if(i == IndexValue.columns.length-1) {
          query.append("?");
          break;
        }
        query.append("?, ");
      }
      if(d==vals.length-1) {
        query.append(")");
        continue;
      }
      query.append("), ");
    }

    PreparedStatement stmt = conn.prepareStatement(query.toString());
    int count = 0;
    for(int i=0;i<vals.length * IndexValue.columns.length;i+=IndexValue.columns.length) {
        int[]  _values = vals[count].deconstruct();
        String[] valStr = new String[_values.length];
        for(int j=0;j<_values.length;j++) {
          valStr[j] = String.valueOf(_values[j]);
        }
        count++;
        stmt.setString(i+1, valStr[0]);
        stmt.setString(i+2, valStr[1]);
        stmt.setString(i+3, valStr[2]);
    }
    return stmt;
  }

  public static PreparedStatement insertMany(Connection conn,String tableName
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
    for(int d=0;d<data.length;d++) {
      query.append("( ");
      for(int i=0;i<columns.length;i++) {
        if(i == columns.length-1) {
          query.append("?");
          break;
        }
        query.append("?,");
      }
      if(d==data.length-1) {
        query.append(" )");
        break;
      }
      query.append(" ),\n");
    }

    //query.append(")");
    PreparedStatement stmt = conn.prepareStatement(query.toString());
    for(int i=0;i<data.length;i++) {

      for (int j = 0; j < columns.length; j++) {
        stmt.setString(i + 1, data[i][j]);
      }

    }
    return stmt;
  }
  /**
   * Extract the contents of an Archive into a list of Documents and their data.
   * @param archive The archive you want to extract the files from
   * @return a List of Pairs, where Left is Document and Right is the String
   * of data that Tika extracted
   */
  public static List<Pair<Document,String>> extract(Connection conn,
                                                    Archive archive) {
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

  public static String[] parse_sentences(String docData) {
    assert sentenceDetector != null;
    return sentenceDetector.sentDetect(docData);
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
    for (int i=0;i<sentences.length;i++) {

      String s_data = sentences[i];
      // parse s_data down into tokens, lemmas etc
      String[] s_data_tokens = tokenizer.tokenize(s_data);
      String[] s_data_posTags = posTagger.tag(s_data_tokens);
      String[] s_data_lemmas = lemmatizer.lemmatize(s_data_tokens,s_data_posTags);
      assert s_data_tokens.length == s_data_posTags.length;
      assert s_data_tokens.length == s_data_lemmas.length;
      Sentence s = new Sentence(document_data.getKey(),i);
      List<_idvPrep> indexValue_data = new ArrayList<>();
      for(int j=0;j<s_data_tokens.length;j++) {
        // mint potentially new tokens
        Token t = new Token(s_data_tokens[j]);
        PartOfSpeech pos = new PartOfSpeech(s_data_posTags[j]);
        Lemma l = new Lemma(s_data_lemmas[j]);
        Word w = new Word(t,pos,l,null);
//        IndexValue idv = new IndexValue(s,w,j);
        // todo: insertMany index values, they will never be matching
        _idvPrep this_idv = new _idvPrep(s,w,j);
        idvs.add(this_idv);
      }
    }
    try {
      PreparedStatement ps = insertManyIndex(conn,
          idvs.toArray(new _idvPrep[0]));
      SqlStatements.update(conn,ps.toString());
    }
    catch(SQLException e) {
      e.printStackTrace();
    }
    // Now insertMany on the index values

//    String token_statement = statementBuilder(t,data_tokens);
    return new ParsedDocument(document_data.getKey()
        ,idvs.toArray(new _idvPrep[0]));
  }
  public static void NLPSolution(Connection conn,
                                                Pair<Document,
      String> document_data) {
    // New algorithm that adds tokens one by one and links them with sentences
    String[] sentences = parse_sentences(document_data.getValue());
    // upsert all sentences with a chronological order
    for (int i=0;i<sentences.length;i++) {
      Sentence s = new Sentence(document_data.getKey(),i);
      String s_data = sentences[i];
      // parse s_data down into tokens, lemmas etc
      String[] s_data_tokens = tokenizer.tokenize(s_data);
      String[] s_data_posTags = posTagger.tag(s_data_tokens);
      String[] s_data_lemmas = lemmatizer.lemmatize(s_data_tokens,s_data_posTags);
      String[] s_data_nerTags = new String[s_data_tokens.length];
      for(NameFinderME nameFinder : nameFinders) {
        // go through each name finder and extract its type
        assert nameFinder != null;
        Span[] names = nameFinder.find(s_data_tokens);
        for (int ii=0;ii<names.length;ii++) {
          s_data_nerTags[ii] = names[ii].getType();
        }
      }
     // now fill the words
     for(int ii=0;ii<s_data_tokens.length;ii++) {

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
    }
    catch(Exception e) {
      System.out.println(e);
      return null;
    }
  }
}



interface SqlStatements {
  // Create, read, update, delete.
  //int getDatabaseId(Connection conn);
  Hashtable<String,Integer> query_cache = new Hashtable<>();
  Set<String> inserts = new HashSet<>();
  static int cacheSize() {
    return query_cache.size();
  }
  static int cacheAndQuery(Connection conn, String statement) {
    int _theId = 0;
    if(statement.isEmpty()) return _theId;
    if(query_cache.containsKey(statement)) {
      return query_cache.get(statement);
    }
    try {
      Statement s = conn.createStatement();
      s.execute(statement);
      ResultSet rs = s.getResultSet();
      if(rs.next()) {
        _theId = rs.getInt(1);
        query_cache.put(statement,_theId);
        return _theId;
      }
    }
    catch (SQLException e) {
      Ui.println("SQL Exception in "+statement);
      e.printStackTrace();
      System.exit(1);
    }


    return _theId;
  }
  String getTableName();
  String[] getData();
  String[] getColumns();
  static String QueryBuilder(Connection conn,SqlEnums command,
                                    String tableName,
                                    String[] columns, String[] data) {
    StringBuilder query = new StringBuilder();

    switch (command) {
      case SELECT:
        query.append("SELECT id FROM "+tableName+" WHERE ");
        for(int i=0;i<columns.length;i++) {
          if(i==columns.length-1) {
            query.append(columns[i]+" = ?");
            break;
          }
          query.append(columns[i]+" = ? AND ");
        }
        break;
      case INSERT:
        query.append("INSERT INTO "+tableName+"(");
        for(int i=0;i<columns.length;i++) {
          if(i==columns.length-1) {
            query.append(columns[i]);
            break;
          }
          query.append(columns[i]+", ");
        }
        query.append(") ");
        query.append("VALUES (");
        for(int i=0;i<columns.length;i++) {
          if(i == columns.length-1) {
            query.append("?");
            break;
          }
          query.append("?, ");
        }
        query.append(") RETURNING id;");
        break;
    }
    try {
      PreparedStatement ps = conn.prepareStatement(query.toString());
      for(int i=0;i<columns.length;i++) {
        ps.setString(i+1, data[i]);
      }
      return ps.toString();
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }

  }
  static void update(Connection conn, String query) {
    try {
      Statement s = conn.createStatement();
      s.executeUpdate(query);
      s.close();
    }
    catch (SQLException e) {
      Ui.println("SQL Exception in "+query);
      Ui.println(e.getMessage());
    }
  }
  static int QueryForId(Connection conn, SqlEnums command,
                        String tableName, String[] columns, String[] data) {
    // first, search the set for the object
    // if that fails, try a qeury
    try {
      String sql = QueryBuilder(conn,command,tableName,columns,data);
      Statement s = conn.createStatement();
      s.executeQuery(sql);
      if(command == SqlEnums.SELECT) {
        ResultSet rs = s.getResultSet();
        if(rs.next()) {
          return rs.getInt(1);
        }
        rs.close();
        s.close();
      }

    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
    return -1;
  }
}

abstract class BasicIdClass implements SqlStatements{
  private int id = 0;
  private static final Hashtable<String,Integer> cache = new Hashtable<>();
  private final String tableName;
  private final String[] columns;
  private final String[] data;
  private static Connection conn;
  public int getId() {
    return id;
  }
  public void setId(int id) {
    this.id = id;
  }
  public static void setConnection(Connection conn) {
    BasicIdClass.conn = conn;
  }
  public BasicIdClass(String tableName, String[] columns, String[] data) {
    this.tableName = tableName;
    this.columns = columns;
    this.data = data;
    assert conn != null;
    String selectIdQuery = SqlStatements.QueryBuilder(conn,SqlEnums.SELECT,
        tableName,
        columns,data);
    boolean verified = false;
    while(!verified) {
      this.setId(SqlStatements.cacheAndQuery(conn, selectIdQuery));
      if(this.id == 0) {
        // add them to the database
        String insertQuery = SqlStatements.QueryBuilder(conn,SqlEnums.INSERT,
            this.tableName,this.columns,this.data);
        this.setId(SqlStatements.cacheAndQuery(conn,insertQuery));
      }
      if(this.id > 0) {
        verified = true;
      }
    }


  }
  public String getTableName() {
    return this.tableName;
  }
  public String[] getColumns() {
    return this.columns;
  }
  public String[] getData() {
    return this.data;
  }


}

abstract class BasicDataClass extends BasicIdClass {
  String data;
  public static final String[] columns = {"data"};
  BasicDataClass(String tableName, String[] columns, String data) {
    super(tableName, columns, new String[] {data});
    this.data = data;
  }
}

class Token extends BasicDataClass {
  public static final String tableName = "tokens";
  Token(String data) {
    super(Token.tableName,Token.columns,data);
  }
}
class PartOfSpeech extends BasicDataClass {
  public static final String tableName = "postags";
  PartOfSpeech(String data) {
    super(PartOfSpeech.tableName, PartOfSpeech.columns,data);
  }
}
class Lemma extends BasicDataClass{
  public static final String tableName = "lemmas";
  Lemma(String data) {
    super(Lemma.tableName,Lemma.columns,data);
  }
}

class NamedEntityTag extends BasicDataClass implements SqlStatements{
  public static final String tableName = "nertags";
  NamedEntityTag(String data) {
    super(NamedEntityTag.tableName,NamedEntityTag.columns,data);
  }
}


public class Document extends BasicIdClass{
  public static final String tableName = "documents";
  public static final String[] columns = {"filepath","archive_id"};
  private final Archive archive;
  private final String path;
  private void upsert(Connection conn) {

  }
  Document(Archive archive, String path) {
    super(Document.tableName,Document.columns,new String[] {path,
        Integer.toString(archive.getId())});
    this.archive = archive;
    this.path = path;
  }
  public String getPath() {
    return path;
  }
  public Archive getArchive() {
    return archive;
  }
}


class Sentence extends BasicIdClass {
  // refer to document
  public static final String tableName = "sentences";
  public static final String[] columns = {"document_id","document_order"};
  Document document;
  int order;
  Sentence(Document document, int order) {
    super(Sentence.tableName,Sentence.columns,new String[] {Integer.toString(document.getId()),Integer.toString(order)});
    this.document = document;
    this.order = order;
  }
  public Document getDocument() {
    return document;
  }
  public int getOrder() {
    return order;
  }

}

class Word extends BasicIdClass{
  public static final String tableName = "words";
  public static final String[] columns = {"token_id","postag_id","lemma_id"};
  // nertag_id
  Token token;
  PartOfSpeech POS;
  Lemma lemma;
  NamedEntityTag NERTag;
  Word(Token token, PartOfSpeech POS, Lemma lemma,
       NamedEntityTag NERTag) {
    super(Word.tableName,Word.columns,
        new String[] {Integer.toString(token.getId()),
            Integer.toString(POS.getId()),Integer.toString(lemma.getId()),
//            Integer.toString(NERTag.getId())});
              null});
    this.token = token;
    this.POS = POS;
    this.lemma = lemma;
    this.NERTag = NERTag;
  }
  public Token getToken() {
    return token;
  }
  public PartOfSpeech getPOS() {
    return POS;
  }
  public Lemma getLemma() {
    return lemma;
  }
  public NamedEntityTag getNERTag() {
    return NERTag;
  }
}

class IndexValue extends BasicIdClass {
  public static final String tableName = "index";
  public static final String[] columns = {"sentence_id","word_id",
      "sentence_order"};
  Sentence sentence;
  Word word;
  int order;
  IndexValue(Sentence sentence, Word word, int order) {
    super(IndexValue.tableName,IndexValue.columns,
        new String[] {Integer.toString(sentence.getId()),Integer.toString(word.getId()),Integer.toString(order)});
    this.sentence = sentence;
    this.word = word;
    this.order = order;
  }
  public Sentence getSentence() {
    return sentence;
  }
  public Word getWord() {
    return word;
  }
  public int getOrder() {
    return order;
  }

}


