package classes;

public class Sentence extends BasicIdClass {
  // refer to document
  public static final String tableName = "sentences";
  public static final String[] columns = {"document_id", "document_order"};
  Document document;
  int order;

  Sentence(Document document, int order) {
    super(Sentence.tableName, Sentence.columns, new String[]{Integer.toString(document.getId()), Integer.toString(order)});
    this.document = document;
    this.order = order;
  }

  public Document getDocument() {
    return document;
  }

  public int getOrder() {
    return order;
  }

}
