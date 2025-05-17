package classes;

public enum SysEnum {
  HALT(0), RUNNING(1), WAITING(2);
  private int value;
  SysEnum(int value) {
    this.value = value;
  }
  public int getValue() {
    return value;
  }
}
