package classes;

public abstract class BasicDataClass extends BasicIdClass {
  public static final String[] columns = {"data"};
  String data;

  BasicDataClass(String tableName, String[] columns, String data) {
    super(tableName, columns, new String[]{data});
    this.data = data;
  }
}
