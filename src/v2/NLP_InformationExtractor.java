package v2;

import opennlp.tools.chunker.Chunker;
import opennlp.tools.chunker.ChunkerME;
import opennlp.tools.chunker.ChunkerModel;
import opennlp.tools.lemmatizer.Lemmatizer;
import opennlp.tools.lemmatizer.LemmatizerME;
import opennlp.tools.lemmatizer.LemmatizerModel;
import opennlp.tools.namefind.NameFinderME;
import opennlp.tools.namefind.TokenNameFinderModel;
import opennlp.tools.postag.POSModel;
import opennlp.tools.postag.POSTagger;
import opennlp.tools.postag.POSTaggerME;
import opennlp.tools.sentdetect.SentenceDetector;
import opennlp.tools.sentdetect.SentenceDetectorME;
import opennlp.tools.sentdetect.SentenceModel;
import opennlp.tools.tokenize.Tokenizer;
import opennlp.tools.tokenize.TokenizerME;
import opennlp.tools.tokenize.TokenizerModel;
import opennlp.tools.util.Span;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class NLP_InformationExtractor {
    public Sentence[] sentences;
    private static SentenceDetector sentenceDetector;
    private static Tokenizer tokenizer;
    private static POSTagger POSTagger;
    private static Lemmatizer lemmatizer;
    private static Chunker chunker;
    private static Set<String> vocabulary;
    public NLP_InformationExtractor() {
        InitFactories();
    }
    public void Feed(String text_block) {
        // TODO:
        // consume string block
        // detect sentences
        // tokenize sentences,
        // POSTag,
        // Lemmatize
        // update vocab on word
        // Chunk
        // save all properties back to Sentence
        // return sentences
    }
    public void InitVocabulary() {
        // check for existing vocabulary file
    }
    public void InitFactories() {
        sentenceDetector = (SentenceDetectorME) NewFactoryInstance("sentence");
        tokenizer = (TokenizerME) NewFactoryInstance("token");
        POSTagger = (POSTaggerME) NewFactoryInstance("pos");
        lemmatizer = (LemmatizerME) NewFactoryInstance("lemma");
        chunker = (ChunkerME) NewFactoryInstance("chunker");

    }
    private Object NewFactoryInstance(String modelType) {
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
                case "ner" -> {
                    String[] namedEntities = {"date","location","money","organization","percentage","person","time"};
                    List<NameFinderME> output = new ArrayList<>(); // output will be an array of nameFinders
                    for(String namedEntity : namedEntities){
                        in = new FileInputStream("./src/OpenNLP_Models/en-ner-"+namedEntity+".bin");
                        model = new TokenNameFinderModel(in);
                        output.add(new NameFinderME((TokenNameFinderModel)model));
                    }
                    return output;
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
