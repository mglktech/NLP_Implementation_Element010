import v2.Corpus;
import v2.S_Corpus;

public class Main {

    public static void main(String[] args) {

        try {
            S_Corpus corpus = Corpus.load();
            System.out.println("Loaded Corpus: " + corpus.toString());
        }
        catch(Exception e) {
            System.out.println("Error loading Corpus. A New Corpus will be created.");
            Corpus _corpus =  new Corpus();
            _corpus.Import("./src/archives/archive.zip");
            _corpus.save();
        }



    }

}