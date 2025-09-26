import classes.base.Ui;
import classes.jobs.*;
import classes.natural_language.*;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.sql.*;
import java.sql.Date;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.List;

public class Main {
  public static PostgreSQL_JDBC db;
  public static PostgreSQL_JDBC jobs_db;
  public static Tf_idf tfIdf;

  public static PostgreSQL_JDBC create_database_connection(String db_name) {
    String url = String.format("jdbc:postgresql://%s:%s/%s", "localhost", "5432", db_name);
    return new PostgreSQL_JDBC(url, "JavaApp", "0000");
    // NaturalLanguage
    // JavaApp
    // 000
  }

  public static void read_archive(Connection conn, Archive archive) {
    Ui.println("Reading " + archive.getPath() + "...");
    List<Pair<Document, String>> contents = DocumentParser.extract(conn, archive);
    Ui.println(archive.getName() + " has " + contents.size() + " records");
    int max = contents.size();
    int count = 0;
    List<Pair<Integer, IndexValue[]>> parsed_docs = new ArrayList<>();
    Ui.reprint(true);
    List<Duration> duration = new ArrayList<>();
    Duration timeTakenOfLastDocument = Duration.ZERO;
    Duration allDurations = Duration.ZERO;
    Duration avgTimeTaken = Duration.ZERO;
    Duration maxTimeTaken = Duration.ZERO;
    for (Pair<Document, String> pair : contents) {

      String bar = ProgressBar.make((double) count / max, 20);
      Ui.print(bar + " Processing Tokens from " + pair.getKey().getPath() + "..." + " (parseTime: " + timeTakenOfLastDocument.toMillis() + "ms / " + avgTimeTaken.toMillis() + "ms avg / " + maxTimeTaken.toMillis() + "ms " + "max)) / " + SqlStatements.cacheSize() + " items");
      Instant time_start = Instant.now();
      Pair<Integer,IndexValue[]> result =
          DocumentParser.prepareSentences(db.conn, pair);
      Instant time_end = Instant.now();
      timeTakenOfLastDocument = Duration.between(time_start, time_end);
      duration.add(timeTakenOfLastDocument);
      allDurations = allDurations.plus(timeTakenOfLastDocument);
      avgTimeTaken = allDurations.dividedBy(duration.size());
      if (timeTakenOfLastDocument.toMillis() > maxTimeTaken.toMillis()) {
        maxTimeTaken = timeTakenOfLastDocument;
      }
      parsed_docs.add(result);
      // the above creates a set of prepared statements to upsert all
      // necessary tokens, lemmas, postags and nertags.

      count += 1;
    }
    Ui.reprint(false);
    Ui.println("Done reading " + archive.getPath());
  }


  public static Integer[] getSentencesForDocument(int document_id) {
    List<Integer> sentence_ids = new ArrayList<>();
    try {
      String query = "SELECT id FROM sentences WHERE document_id = " + document_id + " ORDER BY id";
      Statement s = db.conn.createStatement();
      ResultSet rs = s.executeQuery(query);
      //s.close();
      while (rs.next()) {
        assert false;
        sentence_ids.add(rs.getInt("id"));
      }
      rs.close();
      s.close();
    } catch (Exception e) {
      e.printStackTrace();
    }
    return sentence_ids.toArray(new Integer[0]);
  }

  public static ResultSet getWordData(int sentence_id_min, int sentence_id_max) {

    try {
      PreparedStatement nextStatement = db.conn.prepareStatement("""
          select index.sentence_id,
          tokens.data AS token_data,
          postags.data AS postag_data,
          lemmas.data as lemma_data
          from index
          join words on index.word_id = words.id
          join tokens on words.token_id = tokens.id
          join postags on words.postag_id = postags.id
          join lemmas on words.lemma_id = lemmas.id
          where sentence_id between ? and ?;""");
      nextStatement.setInt(1, sentence_id_min);
      nextStatement.setInt(2, sentence_id_max);
      return nextStatement.executeQuery();
    } catch (Exception e) {
      e.printStackTrace();
    }
    return null;

  }
  public static int[] getUserLemmas(Connection conn) {
    Ui.println("Enter some text:");
    String userInput = Ui.input();
    Ui.println("Text inputted successfully. please wait...");
    // lemmatize the user input directly
    SentenceRecord[] sentences = DocumentParser.parse_input(userInput);
    Hashtable<String,Integer> lemmas = new Hashtable<>();
    for (SentenceRecord record : sentences) {
      for(String lemma : record.lemmas()) {
        lemmas.put(lemma, 0); // fill the first half of the table with the
        // lemma strings
      }
    }
    int[] userLemmas = new int[lemmas.size()];
    int count = 0;
    for(String lemma : lemmas.keySet()) {
      userLemmas[count] = new Lemma(conn,lemma).getId();
      count++;
    }
    return userLemmas;
    // now find the ID of each lemma
  }
  public static int getUserDefinedId() {
    int id = 0;
    while (id == 0) {
      String _id = Ui.input("Please enter a unique ID: ");
      try {
        id = Integer.parseInt(_id);
      } catch (NumberFormatException e) {
        Ui.println("Error: " + e.getMessage());
      }
    }
    return id;
  }

  public static Post process_findJobPostingById(Connection conn) {
    int id = getUserDefinedId();
    return new Post(conn, id);
  }

  public static void findCVById() {
    int id = getUserDefinedId();
    try {

      Integer[] sentences = getSentencesForDocument(id);
      if (sentences.length == 0) {
        Ui.println("No sentence data found for document " + id);
        return;
      }
      int min = sentences[0];
      int max = sentences[sentences.length - 1];
      ResultSet wordData = getWordData(min, max);

      int lastSentenceId = 0;
      while (wordData.next()) {
        if (lastSentenceId < wordData.getInt("sentence_id")) {
          lastSentenceId = wordData.getInt("sentence_id");
          System.out.print("\n");
        }
        System.out.print(wordData.getString("token_data") + " ");
      }
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  public static void findJobDescriptionById(Connection conn) {
    int id = getUserDefinedId();
    String[] cols = JobDescription.find(conn, id);
    assert cols != null;
    JobDescription.print(cols);

  }

  public static void apply_latest_patch() {
    // read the job descriptions from zip and put them into the database.

//      JobDescription.create_table();
//      JobDescription.extract_csv("./src/archives/job_descriptions.csv");
//      Ui.println("Completed!");


  }

  /**
   * Reads jobs from the natural language database, converts them into
   * synchronized database objects for "jobs" database
   */
  public static void parse_jobs() {
    db = create_database_connection("NaturalLanguage");
    jobs_db = create_database_connection("jobs");
    int total_jobs = 0;
    try {
      db.connect();
      jobs_db.connect();
      PreparedStatement ps = db.conn.prepareStatement("""
          SELECT COUNT(*) FROM job_descriptions""");
      ResultSet rs = ps.executeQuery();
      rs.next();
      total_jobs = rs.getInt(1);
    } catch (Exception e) {
      e.printStackTrace();
    }
    Ui.reprint(true);
    for (int i = 1; i < total_jobs; i++) {
      String pgbar = ProgressBar.make(i, total_jobs);
      Ui.print("Job " + (i + 1) + " of " + total_jobs + " > " + pgbar);
      String[] column_data = JobDescription.find(db.conn, i);
      assert column_data != null;
      Connection conn = jobs_db.conn;
      int[] minmax = Experience.toMinMax(column_data[0]);
      //Experience xp = new Experience(conn,minmax[0],minmax[1]);
      Qualification quali = new Qualification(conn, column_data[1]);
      int[] salaryMinMax = Salary.toMinMax(column_data[2]);
      //Salary salary = new Salary(conn,'$',salaryMinMax[0],salaryMinMax[1]);
      Country c = new Country(conn, column_data[4]);
      //Coordinate co = new Coordinate(conn,Double.parseDouble(column_data[5])
      // ,Double.parseDouble(column_data[6]));
      City city = new City(conn, c.getId(), column_data[3]);
      //City cit = new City(conn,column_data[3]);
      //Location loc = new Location(conn,city.getId(),c.getId(),co.getId());
      WorkType wt = new WorkType(conn, column_data[7]);
      //int company_size = Integer.parseInt(column_data[8]);
      Date post_date = Date.valueOf(column_data[9]);
      Preference post_pref = new Preference(conn, column_data[10]);
      Title title = new Title(conn, column_data[11]);
      Portal p = new Portal(conn, column_data[13]);
      String job_description = column_data[14];
      String benefits = column_data[15];
      String skills = column_data[16];
      String responsibilities = column_data[17];
      Role role = new Role(conn, title.getId(), column_data[12], skills, responsibilities, job_description);
      String company_name = column_data[18];
      String company_profile = column_data[19];
      Company company = new Company(conn, company_name);
//      Job job = new Job(conn,title.getId(),role.getId(),skills,responsibilities,
//          job_description);
      assert post_date != null;

      Post post = new Post(conn, post_date, post_pref.getId(), minmax[0], minmax[1], quali.getId(), salaryMinMax[0], salaryMinMax[1], city.getId(), wt.getId(), role.getId(), p.getId(), company.getId());
      //Ui.println(Arrays.toString(post.getColumn_data()));

      if (!company_profile.isEmpty()) {
        try {
          JSONParser parser = new JSONParser();
          JSONObject result = (JSONObject) parser.parse(company_profile);
          //Ui.println(result.toString());
          Industry ind = new Industry(conn, result.get("Industry").toString());
          Sector sect = new Sector(conn, result.get("Sector").toString());
          String ticker = result.get("Ticker").toString();
          String CEO = result.get("CEO").toString();
          //City company_city = new City(conn,result.get("City").toString());
          Profile CompanyProfile = new Profile(conn, company.getId(), sect.getId(), ind.getId(), c.getId(), result.get("State").toString(), result.get("Zip").toString(), result.get("Website").toString(), ticker, CEO);
        } catch (ParseException e) {
          // just don't parse that data then.
        }
      }

    }

    //new Experience(column_data[0]);
  }
  public static int getUserSelection(String[] selection) {
    int chosenSelection = -1;
    while(chosenSelection == -1) {
      chosenSelection = Ui.Menu(selection);
      if(chosenSelection == 0) {
        return 0;
      }
    }
    return chosenSelection;
  }
  public static void menu_Options() {
    Ui.println("Options Menu");
    String[] options = {
        "find Document by id",
        "find Job Post by id",
        "explain last search",
        "interface properties"
    };
    int userSelection =  Ui.Menu(options);
    switch(userSelection) {
      case 0:
        break;
      case 1:
        findCVById();
        break;
      case 2:
        Post jobPost = process_findJobPostingById(jobs_db.conn);
        r_Post p = jobPost.initialize(jobs_db.conn);
        p.print();
        break;
      case 3:
        Hashtable<Integer,Hashtable<Integer,Double>> lastUserScore =
            Tf_idf.getLastUserScore();
        int pos_counter = 1;

        for (int d_key : Tf_idf.topN_ids) {
          Document d = new Document(db.conn,d_key);
          StringBuilder sb = new StringBuilder(String.format("#%d: [%d] %s: ",
              pos_counter,d_key,d.getPath()));
          pos_counter+=1;
          for(int lem_key : lastUserScore.get(d_key).keySet()) {
            Lemma lemma = new Lemma(db.conn,lem_key);
            sb.append(String.format(" [%s]: %f",lemma.getData(),
                lastUserScore.get(d_key).get(lem_key)));

          }
          Ui.println(sb.toString());

        }



    }


  }
  /**
   * The main function, runs the entire program
   *
   * @param args Unused arguments that can be passed while running the main function
   */


  public static void main(String[] args) throws SQLException {
    db = create_database_connection("NaturalLanguage");
    jobs_db = create_database_connection("jobs");
    //parse_jobs();
    try {
      db.connect();
      jobs_db.connect();
      Tf_idf.initialize(db.conn);
    } catch (Exception e) {
      e.printStackTrace();
      System.exit(-1);
    }

    String[] options = {"Search for Candidates", "Upload Documents",
        "Options"};
    while (true) {
      int choice = Ui.Menu(options);
      switch (choice) {
        case 1:
          int[] userLemmaIds = getUserLemmas(db.conn);
          Hashtable<Integer, Double> document_scores =
              Tf_idf.score(userLemmaIds);
          List<Map.Entry<Integer, Double>> sorted = Tf_idf.sortedByValue(document_scores);
          List<Map.Entry<Integer, Double>> topTen = Tf_idf.topN(sorted,10);
          int i = 0;
          for(Map.Entry<Integer,Double> entry : topTen) {
            Document d = new Document(db.conn,entry.getKey());
            Ui.println(String.format("#%d: [%d] %s > %f",i,d.getId(),
                    d.getPath(),
                    entry.getValue()),
                false);
            i+=1;
          }
          break;
        case 2:
          //todo: Upload Documents
          break;
        case 3:
          menu_Options();
          break;
        default:
          throw new IllegalStateException("Unexpected value: " + choice);
      }
    }
  }

}