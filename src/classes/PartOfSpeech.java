package classes;

public class PartOfSpeech extends BasicDataClass {
  public static final String tableName = "postags";

  PartOfSpeech(String data) {
    super(PartOfSpeech.tableName, PartOfSpeech.columns, data);
  }
}
