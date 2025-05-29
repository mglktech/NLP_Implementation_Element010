package classes;

public class Token extends BasicDataClass {
  public static final String tableName = "tokens";

  Token(String data) {
    super(Token.tableName, Token.columns, data);
  }
}
