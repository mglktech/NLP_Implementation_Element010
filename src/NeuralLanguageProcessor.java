import java.io.FileInputStream;
import java.io.FileNotFoundException;

public class NeuralLanguageProcessor {
    private String partOfSpeechModelPath="./src/OpenNLP_Models/opennlp-en-ud-ewt-pos-1.2-2.5.0.bin";
    private String sentenceModelPath="./src/OpenNLP_Models/opennlp-en-ud-ewt-sentence-1.2-2.5.0.bin";
    private String lemmasModelPath="./src/OpenNLP_Models/opennlp-en-ud-ewt-lemmas-1.2-2.5.0.bin";
    private String langDetectorModelPath = "./src/OpenNLP_Models/langdetect-183.bin";
    private String tokenizerModelPath = "./src/OpenNLP_Models/opennlp-en-ud-ewt-tokens-1.2-2.5.0.bin";
    public FileInputStream getStream(String fileName) throws FileNotFoundException {
        return new FileInputStream(fileName);
    }


    // init Name Finder
    // init Categoriser
    // init POS Tagger
    // init Lemmatizer
    // init Chunker

}
