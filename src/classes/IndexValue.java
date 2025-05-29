package classes;

public class IndexValue extends BasicIdClass {
  public static final String tableName = "index";
  public static final String[] columns = {"sentence_id", "word_id",
      "sentence_order"};
  Sentence sentence;
  Word word;
  int order;

  IndexValue(Sentence sentence, Word word, int order) {
    super(IndexValue.tableName, IndexValue.columns,
        new String[]{Integer.toString(sentence.getId()), Integer.toString(word.getId()), Integer.toString(order)});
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
