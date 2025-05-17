package classes;

// Requires tika-parser-nlp-package-3.1.0.jar
import opennlp.tools.lemmatizer.LemmatizerME;
import opennlp.tools.lemmatizer.LemmatizerModel;
import opennlp.tools.postag.POSModel;
import opennlp.tools.postag.POSTaggerME;
import opennlp.tools.sentdetect.SentenceDetectorME;
import opennlp.tools.sentdetect.SentenceModel;
import opennlp.tools.tokenize.TokenizerME;
import opennlp.tools.tokenize.TokenizerModel;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.*;

public class Sentence_old {
    public String[] tokens;
    public String[] filteredLemmas;
    public String[] posTags;
    public String[] lemmas;
    private static SentenceDetectorME sentenceDetector;
    private static TokenizerME tokenizer;
    private static POSTaggerME posTagger;
    private static LemmatizerME lemmatizer;

    /**
     * Takes a large block of text and breaks it down into a set of Sentence_old Strings
     * The Tokenizer is not built to handle large blocks of data at once, splitting an entire Resume into an array of
     * its sentences provides the tokenizer with smaller chunks without losing much of the document's context structure.
     * @param text A string representation of the document you would like to split into sentences
     * @return An array of Sentence_old strings for the given document.
     */
    public static String[] SentDetect(String text) {
        Sentence_old.checkInstances();
        return Sentence_old.sentenceDetector.sentDetect(text);
    }

    /**
     * Each Detector has a singleton instance in the static class
     * checkInstances ensures each detector instance is initialized
     */
    private static void checkInstances() {
        if(Sentence_old.sentenceDetector == null){
            Sentence_old.sentenceDetector =
                (SentenceDetectorME) newDetectorInstance("sentence");
        }
        if(Sentence_old.tokenizer == null){
            Sentence_old.tokenizer =
                (TokenizerME) newDetectorInstance("token");
        }
        if(Sentence_old.posTagger == null){
            Sentence_old.posTagger =
                (POSTaggerME) newDetectorInstance("posTagger");
        }
        if(Sentence_old.lemmatizer == null){
            Sentence_old.lemmatizer =
                (LemmatizerME) newDetectorInstance("lemmatizer");
        }

    }

    /**
     * Construct a Sentence_old instance,
     * Tokenizes the given sentence string into .tokens,
     * Tags Parts of Speech for each token into .posTags,
     * Lemmatizes each token using its posTag into .lemmas,
     * Filters lemmatized tokens into .filteredLemmas.
     * @param sentence The sentence text provided from SentDetect
     */
    public Sentence_old(String sentence){
        // if, when instantiated, any of the detectors are not loaded:
        // Load an instance of that detector.
        Sentence_old.checkInstances();
        this.tokens = Sentence_old.tokenizer.tokenize(sentence); // prefetch
        this.posTags = Sentence_old.posTagger.tag(this.tokens);
        this.lemmas = Sentence_old.lemmatizer.lemmatize(this.tokens, this.posTags);
        this.filteredLemmas = this.filter();
    }

    /**
     * Return only the lemmatized Nouns, Verbs, Adjectives and Adverbs of the tokens into the .filteredLemmas,
     * Also dispose of any lemmas that are only one character in size.
     * Filters out pronouns, preposition, conjunction, interjections, numbers, dates, emails, money, percentages and
     * times. For the scope of this project these factors are not yet important.
     * @return A String array of Filtered Lemmas
     */
    public String[] filter() {
        String[] filter_terms = new String[]{"NOUN", "VERB", "ADJ", "ADV"}; // look out for these filter terms in the
        // POS tags
        List<String> filtered_tokens = new ArrayList<>();
        for(int i=0;i<this.tokens.length;i++) {
            if(Arrays.asList(filter_terms).contains(this.posTags[i])) {
                if(this.lemmas[i].length() == 1) {
                    continue;
                    // ignore any lemmas that are just one character long
                }
                filtered_tokens.add(this.lemmas[i]);
            }
        }
        return filtered_tokens.toArray(new String[0]);


    }

    /**
     * Return a new Maximum Entropy Detector from the given ModelType
     * @param modelType sentence, token, posTagger, or lemmatizer
     * @return a new Detector instance for the given modelType
     */
    private static Object newDetectorInstance(String modelType) {
        InputStream in;
        Object model;
        try {
            switch (modelType) {
                case "sentence" -> {
                    in = new FileInputStream("./src/OpenNLP_Models/opennlp-en-ud-ewt-sentence-1.2-2.5.0.bin");
                    model = new SentenceModel(in);
                    return new SentenceDetectorME((SentenceModel) model);
                }
                case "token" -> {
                    in = new FileInputStream("./src/OpenNLP_Models/opennlp-en-ud-ewt-tokens-1.2-2.5.0.bin");
                    model = new TokenizerModel(in);
                    return new TokenizerME((TokenizerModel)model);
                }
                case "posTagger" -> {
                    in = new FileInputStream("./src/OpenNLP_Models/opennlp-en-ud-ewt-pos-1.2-2.5.0.bin");
                    model = new POSModel(in);
                    return new POSTaggerME((POSModel)model);
                }
                case "lemmatizer" -> {
                    in = new FileInputStream("./src/OpenNLP_Models/opennlp-en-ud-ewt-lemmas-1.2-2.5.0.bin");
                    model = new LemmatizerModel(in);
                    return new LemmatizerME((LemmatizerModel) model);
                }
                default -> {
                    return null;
                }
            }
        }
        catch(Exception e) {
            Ui.println("Error instantiating " + modelType);
            return null;
        }

    }

}
