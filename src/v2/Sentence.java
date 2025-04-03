package v2;

import opennlp.tools.chunker.ChunkerME;
import opennlp.tools.chunker.ChunkerModel;
import opennlp.tools.langdetect.LanguageDetectorME;
import opennlp.tools.langdetect.LanguageDetectorModel;
import opennlp.tools.languagemodel.LanguageModel;
import opennlp.tools.lemmatizer.LemmatizerME;
import opennlp.tools.lemmatizer.LemmatizerModel;
import opennlp.tools.namefind.NameFinderME;
import opennlp.tools.namefind.TokenNameFinderModel;
import opennlp.tools.postag.POSModel;
import opennlp.tools.postag.POSTaggerME;
import opennlp.tools.sentdetect.SentenceDetectorME;
import opennlp.tools.sentdetect.SentenceModel;
import opennlp.tools.tokenize.TokenizerME;
import opennlp.tools.tokenize.TokenizerModel;
import opennlp.tools.util.Span;

import java.io.FileInputStream;
import java.io.InputStream;
import java.io.Serializable;
import java.util.*;

public class Sentence  implements Serializable {
    public String[] tokens;
    public String[] filteredLemmas;
    public Span[] tokenPositions;
    public String[] posTags;
    public String[] lemmas;
    public Hashtable<String,Span[]> ner;
    public Token[] _tokens;
    private static SentenceDetectorME sentenceDetector;
    private static TokenizerME tokenizer;
    private static POSTaggerME posTagger;
    private static LemmatizerME lemmatizer;
    private static Hashtable<String,NameFinderME> nameFinders;

    public static String[] SentDetect(String text) {
        Sentence.checkInstances();
        return Sentence.sentenceDetector.sentDetect(text);
    }
    private static void checkInstances() {
        if(Sentence.sentenceDetector == null){
            Sentence.sentenceDetector = (SentenceDetectorME) NewFactoryInstance("sentence");
        }
        if(Sentence.tokenizer == null){
            Sentence.tokenizer = (TokenizerME) NewFactoryInstance("token");
        }
        if(Sentence.posTagger == null){
            Sentence.posTagger = (POSTaggerME) NewFactoryInstance("posTagger");
        }
        if(Sentence.lemmatizer == null){
            Sentence.lemmatizer = (LemmatizerME) NewFactoryInstance("lemmatizer");
        }
        if(Sentence.nameFinders == null) {
            Sentence.nameFinders = (Hashtable<String,NameFinderME>) NewFactoryInstance("ner");
        }
    }
    public Sentence(String sentence){
        // if, when instantiated, any of the detectors are not loaded:
        // Load an instance of that detector.
        Sentence.checkInstances();
        this.Tokenize(sentence);
        this.filter();
    }
    public void Tokenize(String sentence) {
        Sentence.checkInstances();
        this.tokens = Sentence.tokenizer.tokenize(sentence); // prefetch
        this.tokenPositions = Sentence.tokenizer.tokenizePos(sentence);
        this.posTags = Sentence.posTagger.tag(this.tokens);
        this.lemmas = Sentence.lemmatizer.lemmatize(this.tokens, this.posTags);
        this.filteredLemmas = this.filter();
        List<Token> _tokens = new ArrayList<>();
        for(int i=0;i<this.tokens.length;i++){
            _tokens.add(new Token(this.tokens[i]));
            _tokens.get(i).setTokenSpan(this.tokenPositions[i]);
            _tokens.get(i).setPosTag(this.posTags[i]);
            _tokens.get(i).setLemmaTag(this.lemmas[i]);
        }
        this._tokens = _tokens.toArray(new Token[0]);


    }
    public String[] filter() {
        // filter tokens, wittle out all pronouns, preposition, conjunction, and interjections.
        // also remove all numbers, dates, emails, money, percentages and times
        // Save only the Nouns, Verbs, Adjectives, and Adverbs.
        // using POSTagger
        // filter NOUN, VERB, PROPN, ADJ, ADV.
        // lemmatize results
        String[] filter_terms = new String[]{"NOUN", "VERB", "ADJ", "ADV"};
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

    private static Object NewFactoryInstance(String modelType) {
        InputStream in;
        Object model;
        try {
            switch (modelType) {
                case "language" -> {
                    in = new FileInputStream("./src/OpenNLP_Models/langdetect-183.bin");
                    model = new LanguageDetectorModel(in);
                    return new LanguageDetectorME((LanguageDetectorModel) model);
                }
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
                case "ner" -> {
                    String[] namedEntities = {"date","location","money","organization","percentage","person","time"};
                    Hashtable<String, NameFinderME> output = new Hashtable<>(); // output will be an array of
                    // nameFinders
                    for(String namedEntity : namedEntities){
                        in = new FileInputStream("./src/OpenNLP_Models/en-ner-"+namedEntity+".bin");
                        model = new TokenNameFinderModel(in);
                        output.put(namedEntity,new NameFinderME((TokenNameFinderModel)model));
                    }
                    return output;
                }
                case "ner-custom" -> {
                    String[] namedEntities = {"date","location","money","organization","percentage","person","time"};
                    Hashtable<String, NameFinderME> output = new Hashtable<>(); // output will be an array of nameFinders
                    for(String namedEntity : namedEntities){
                        if(output.get(namedEntity) == null) {
                            in = new FileInputStream("./src/OpenNLP_Models/en-ner-"+namedEntity+".bin");
                            model = new TokenNameFinderModel(in);
                            output.put(namedEntity,new NameFinderME((TokenNameFinderModel)model));
                        }

                    }
                    return output;
                }
                case "ner-date" -> {
                    //List<NameFinderME> output = new ArrayList<>(); // output will be an array of nameFinders
                    in = new FileInputStream("./src/OpenNLP_Models/en-ner-date.bin");
                    model = new TokenNameFinderModel(in);
                    return new NameFinderME((TokenNameFinderModel)model);
                }
                case "ner-time" -> {
                    in = new FileInputStream("./src/OpenNLP_Models/en-ner-time.bin");
                    model = new TokenNameFinderModel(in);
                    return new NameFinderME((TokenNameFinderModel)model);
                }
                case "ner-money" -> {
                    in = new FileInputStream("./src/OpenNLP_Models/en-ner-money.bin");
                    model = new TokenNameFinderModel(in);
                    return new NameFinderME((TokenNameFinderModel)model);
                }
                case "ner-percentage" -> {
                    in = new FileInputStream("./src/OpenNLP_Models/en-ner-percentage.bin");
                    model = new TokenNameFinderModel(in);
                    return new NameFinderME((TokenNameFinderModel)model);
                }
                case "lemmatizer" -> {
                    in = new FileInputStream("./src/OpenNLP_Models/opennlp-en-ud-ewt-lemmas-1.2-2.5.0.bin");
                    model = new LemmatizerModel(in);
                    return new LemmatizerME((LemmatizerModel) model);
                }
                case "chunker" -> {
                    in = new FileInputStream("./src/OpenNLP_Models/en-chunker.bin");
                    model = new ChunkerModel(in);
                    return new ChunkerME((ChunkerModel) model);
                }
                default -> {
                    return null;
                }
            }
        }
        catch(Exception e) {
            e.printStackTrace();
            return null;
        }

    }

}
