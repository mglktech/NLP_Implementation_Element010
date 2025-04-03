package v2;

import opennlp.tools.util.Span;

import java.io.Serializable;

public record _Token(String text, Span tokenSpan, String posTag, String lemma, String[] nerTags) implements Serializable {}
