package classes;

public enum NlpEnum {
  SENTENCE(0), TOKEN(1),POS(2),LEMMA(3),NER(4),
  DATE(10),LOCATION(11),MONEY(12),ORG(13),PERCENT(14),
  PERSON(15), TIME(16);
  private int value;

  NlpEnum(int value) {
    this.setValue(value);
  }

  public int getValue() {
    return value;
  }

  public void setValue(int value) {
    this.value = value;
  }
}
