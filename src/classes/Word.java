package classes;

public class Word extends BasicIdClass {
  public static final String tableName = "words";
  public static final String[] columns = {"token_id", "postag_id", "lemma_id"};
  // nertag_id
  Token token;
  PartOfSpeech POS;
  Lemma lemma;
  NamedEntityTag NERTag;

  Word(Token token, PartOfSpeech POS, Lemma lemma,
       NamedEntityTag NERTag) {
    super(Word.tableName, Word.columns,
        new String[]{Integer.toString(token.getId()),
            Integer.toString(POS.getId()), Integer.toString(lemma.getId()),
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
