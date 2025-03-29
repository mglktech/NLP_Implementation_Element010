package v2;
import opennlp.tools.chunker.Chunker;
import opennlp.tools.chunker.ChunkerME;
import opennlp.tools.chunker.ChunkerModel;
import opennlp.tools.doccat.DoccatModel;
import opennlp.tools.lemmatizer.Lemmatizer;
import opennlp.tools.lemmatizer.LemmatizerME;
import opennlp.tools.lemmatizer.LemmatizerModel;
import opennlp.tools.postag.POSModel;
import opennlp.tools.postag.POSTagger;
import opennlp.tools.postag.POSTaggerME;
import opennlp.tools.tokenize.Tokenizer;
import opennlp.tools.tokenize.TokenizerME;
import opennlp.tools.tokenize.TokenizerModel;
import opennlp.tools.util.Sequence;
import opennlp.tools.util.Span;
import org.apache.poi.ss.formula.functions.T;
import org.json.simple.JSONObject;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Hashtable;

public class SkillSentence implements Serializable {

    public String[] tokens;
    public Span[] tokenPositions;
    public String[] posTags;
    public String[] lemmas;
    public String[] chunks;
    private static Tokenizer tokenizer;
    private static POSTagger POS_Tagger;
    private static Lemmatizer lemmatizer;
    private static Chunker chunker;

    public void TokenizerInstance() {
        if (tokenizer == null) {
            try {
                InputStream in = new FileInputStream("./src/OpenNLP_Models/opennlp-en-ud-ewt-tokens-1.2-2.5.0.bin");
                TokenizerModel model = new TokenizerModel(in);
                tokenizer = new TokenizerME(model);
            } catch (Exception e) {
                System.out.println("Something went wrong with the Tokenizer:");
                e.printStackTrace();
            }
        }
    }
    public void POS_TaggerInstance() {
        if (POS_Tagger == null) {
            try {
                InputStream in = new FileInputStream("./src/OpenNLP_Models/opennlp-en-ud-ewt-pos-1.2-2.5.0.bin");
                POSModel model = new POSModel(in);
                POS_Tagger = new POSTaggerME(model);
            } catch (Exception e) {
                System.out.println("Something went wrong with the POS_Tagger:");
                e.printStackTrace();
            }
        }
    }
    public void ChunkerInstance() {
        if (chunker == null) {
            try {
                InputStream in = new FileInputStream("./src/OpenNLP_Models/en-chunker.bin");
                ChunkerModel model = new ChunkerModel(in);
                chunker = new ChunkerME(model);
            } catch (Exception e) {
                System.out.println("Something went wrong with the Chunker:");
                e.printStackTrace();
            }
        }
    }
    public void LemmatizerInstance() {
        if (lemmatizer == null) {
            try {
                InputStream in = new FileInputStream("./src/OpenNLP_Models/opennlp-en-ud-ewt-lemmas-1.2-2.5.0.bin");
                LemmatizerModel model = new LemmatizerModel(in);
                lemmatizer = new LemmatizerME(model);
            } catch (Exception e) {
                System.out.println("Something went wrong with the Lemmatizer:");
                e.printStackTrace();
            }
        }
    }

    public void tokenize(String sentence) {
        String[] tokens = tokenizer.tokenize(sentence); // prefetch
        Span[] tokenPositions = tokenizer.tokenizePos(sentence);
        this.tokens = tokens;
        this.tokenPositions = tokenPositions;
        //this.posTags = POS_Tagger.tag(tokens);
        //this.lemmas = lemmatizer.lemmatize(this.tokens,this.posTags);
        }
    public SkillSentence(String sentence) {
        TokenizerInstance();
        this.tokenize(sentence);
    }
    public void POSTag() {
        POS_TaggerInstance();
        this.posTags = POS_Tagger.tag(this.tokens);
    }
    public void Lemmatize() {
        LemmatizerInstance();
        this.lemmas = lemmatizer.lemmatize(this.tokens,this.posTags);
    }
    public void Chunk() {
        ChunkerInstance();
        this.chunks = chunker.chunk(this.tokens,this.lemmas);
    }
    }





