import v2.Corpus;
public class Main {

    public static void main(String[] args) {
        Corpus corpus;
        try {
            corpus = Corpus.load();
        }
        catch(Exception e) {
            System.out.println("Error loading Corpus. A New Corpus will be created.");
            corpus = new Corpus();
            corpus.Import("./src/archives/archive.zip");
            corpus.save();
        }
        System.out.println("Loaded Corpus: " + corpus.toString());


    }

}