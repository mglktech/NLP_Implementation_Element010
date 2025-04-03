package v2;

import opennlp.tools.util.Span;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Token implements Serializable {
    private CharSequence text;
    private Span tokenSpan;
    private String posTag;
    private String lemmaTag;
    private List<String> nerTags;

    // Constructor
    public Token(String text) {
        this.setText(text);
    }
    // Setters
    public void setText(CharSequence text) {
        this.text = text;
    }
    public void setPosTag(String posTag) {
        this.posTag = posTag;
    }
    public void setTokenSpan(Span tokenSpan) {
        this.tokenSpan = tokenSpan;
    }
    public void setLemmaTag(String lemmaTag) {
        this.lemmaTag = lemmaTag;
    }
    public void addNerTag(String tag) {
        if(nerTags == null) {
            nerTags = new ArrayList<String>();
        }
        nerTags.add(tag);
    }
    // Getters
    public CharSequence getText() {
        return text;
    }
    public Span getTokenSpan() {
        return tokenSpan;
    }
    public String getPosTag() {
        return posTag;
    }
    public String getLemmaTag() {
        return lemmaTag;
    }
    public String[] getNerTags() {
        return nerTags.toArray(new String[0]);
    }
}
