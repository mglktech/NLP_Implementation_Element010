import classes.base.Ui;
import classes.natural_language.DocumentParser;
import classes.natural_language.SentenceRecord;
import org.apache.tika.exception.TikaException;
import org.xml.sax.SAXException;

import java.io.*;

public class NounAnalysis {
  // input a document,
  // read its text, use natural_language classes
  // pull all the nouns from the text
  // Give DocumentParser an InputStream to decode via DocumentParser
  // .parseContent
  public static String documentText;
  public static SentenceRecord[] sentenceRecords;

  public static String formatMarkdown(SentenceRecord[] sentenceRecords) {
    StringBuilder markdown = new StringBuilder();
    for (SentenceRecord sr : sentenceRecords) {
      String[] tokens = sr.tokens();
      String[] posTags = sr.posTags();
      String[] lemmas = sr.lemmas();
      for(int i=0;i<sr.posTags().length;i++) {
        if(posTags[i].equals("NOUN")) {
          markdown.append(String.format("<span style='color:red;'>%s</span>",
              tokens[i]));
        }
        else {
          markdown.append(String.format("%s",tokens[i]));
        }
        markdown.append(" ");
      }
      markdown.append("""
          
          
          """);
    }
    return markdown.toString();
  }


  public static void perform(String dir) throws IOException, TikaException, SAXException {
      InputStream is = new FileInputStream(dir);
      documentText = DocumentParser.parseContent(is);
      sentenceRecords = DocumentParser.parse_input(documentText);
      // we now have a complete list of all the document's sentences and
    // their tokens and vectors attached.
    // we want to iterate sentenceRecords and pull all POStag nouns
    /*
    1,ADJ
2,NOUN >> YES
3,ADP
4,PUNCT
5,CCONJ
6,DET
7,PROPN
8,VERB
9,PRON
10,SYM
11,NUM
12,PART
13,ADV
14,AUX
15,SCONJ
16,PROPN+PART
17,NOUN+PART
18,X
19,INTJ
20,PRON+AUX
21,AUX+PART
22,NOUN+AUX
23,VERB+PRON
24,PRON+PART
25,PRON+VERB
26,ADV+AUX

     */
    // let's just show the nouns for now.
    for(SentenceRecord sr : sentenceRecords) {
      // for each sentence
      for(int i=0;i<sr.posTags().length;i++) {
        String ptag =  sr.posTags()[i];
        String token = sr.tokens()[i];
        if(ptag.equals("NOUN")) {

          Ui.print(Ui.Fansi.BACKGROUND_RED + token + Ui.Fansi.RESET+" ");
        }
        else {
          Ui.print(token+" ");
        }

      }
      Ui.println("",false);
    }

  }
  public static void main(String[] args) {
    // perform noun analysis on a file using its directory
    // get directory from user
    String dir = Ui.input("Enter directory of file: ");
    try {
      InputStream is = new FileInputStream(dir);
      documentText = DocumentParser.parseContent(is);
      sentenceRecords = DocumentParser.parse_input(documentText);
      File md = new File("./_nouns.md");
      FileOutputStream fos = new FileOutputStream(md);
      String markdown = formatMarkdown(sentenceRecords);
      fos.write(markdown.getBytes());
      fos.close();
    }
    catch (Exception e) {
      e.printStackTrace();
    }



  }
}
