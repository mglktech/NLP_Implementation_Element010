package classes.natural_language;

import java.io.Serializable;

public class Pair<L, R> implements Serializable {
  private final L key;
  private final R value;

  public Pair(L key, R value) {
    this.key = key;
    this.value = value;
  }

  public L getKey() {
    return key;
  }

  public R getValue() {
    return value;
  }
}
