package classes;

import opennlp.tools.util.Span;

public class _Sentence {
  // to be a sentence, a class must have:
  private final String data;
  private String[] tokens;
  private String[] posTags;
  private String[] lemmas;
  private Span[] nerTags;
  public _Sentence(String data) {
    this.data = data;
  }

  public String getData() {
    return data;
  }

  public String[] getTokens() {
    return tokens;
  }

  public void setTokens(String[] tokens) {
    this.tokens = tokens;
  }

  public String[] getPosTags() {
    return posTags;
  }

  public void setPosTags(String[] posTags) {
    this.posTags = posTags;
  }

  public String[] getLemmas() {
    return lemmas;
  }

  public void setLemmas(String[] lemmas) {
    this.lemmas = lemmas;
  }

  public Span[] getNerTags() {
    return nerTags;
  }

  public void setNerTags(Span[] nerTags) {
    this.nerTags = nerTags;
  }
}
