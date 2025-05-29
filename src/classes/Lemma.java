package classes;

public class Lemma extends BasicDataClass {
  public static final String tableName = "lemmas";

  Lemma(String data) {
    super(Lemma.tableName, Lemma.columns, data);
  }
}
