package v2;

import opennlp.tools.util.Span;

import java.io.Serializable;

public class Sentence implements Serializable {
    public String[] tokens;
    public Span[] tokenPositions;
    public String[] posTags;
    public String[] lemmas;
    public String[] chunks;
    public Sentence(){}

}
