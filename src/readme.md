# 010-2 Component Design and implementation report
### SID: 2146756
### Mr Michael Kendall
### CWA ID: 443950

---

## Changes
Following on from the 010-1 Component Coursework Project Proposal, some fundamental changes have had to be made to 
be able to fully implement a complete NLP solution to this project.

The `WorkableDoc` class has been split and renamed to `Resume` and `ResumeInstance`
- `Resume` is the parent class which is serializable and holds a frequency table for each lemma
- `ResumeInstance` represents an instance of the `Resume` class with associated methods from WorkableDoc.

The `DocScore` class has been split and renamed to `Corpus` and `CorpusInstance`
- `Corpus` is a parent class which is serializable and holds a set of `Resume` objects as well as the 
  lemma-tf-idf scoring table for the entire corpus.
- `CorpusInstance` represents an instance of `Corpus` with its associated query/update functions

---

## Vocabulary

- **Token** - a string that contains a word, punctuation, number or symbol. words like `as` and `when` would be 
  valid whole tokens by themselves, and symbols and numbers would be split into `$`, `65536` and `.`.
- **Sentence** - An array of tokens of variable length representing a full sentence in the writing.
- **Resume** - An array of Sentences, in this case the Resume is our "writing" that we want to index.
- **Corpus** - An entity that holds linguistic data representing a collection of writings, sentences or tokens. In 
  this case, the Corpus holds a collection of Resume data, but may not contain the full text from each resume.
- **Lemmatization** - The process of bringing a token to its dictionary definition using its position of speech tag. 
  Lemmatized tokens will be referred to as `Lemmas`

---

## Explaining the Language Model

This implementation of the software includes a customised document parsing method, enabling the model to be queried
with a job offer, whereby it will respond with a top 10 list of the most suitable documents it can find out of its
corpus, along with their associated score.

It does this by tokenizing, filtering, then lemmatizing the file data out of each resume, and comparing it to how
often specific words appear across the entire corpus. This data is precompiled from the index of
Resumes in the existing corpus which is then brought to a base 10 logarithm for normalization. This gives us the
**Term Frequency** as a floating point value for any given lemmatized token.

We then compare this value to a normalized(log 10) inverse of the count of documents that contain the token, which
gives us the **Inverse Document Frequency**.

We then multiply the **Term Frequency** by the **Inverse Document Frequency**, values giving us a final TF-IDF
score for each lemmatized token in the corpus.

By obtaining a TF-IDF score for any and all filtered lemmatized tokens, We now have a way to effectively score each
document in the corpus based on the combination of words that the user puts in as a job offer. By running the input
through the same filter process and weighting the scoring of each CV based on the inverse popularity of that word
from within the corpus, means that CVs are not just rated based on how many words match with the given input, but
also gives higher scores to unique words, boosting the overall accuracy of the output.

The code is fully commented, feel free to browse the code comments for more information into the inner workings of this 
software.

---

## Hardware Requirements

To be able to run this software and all its dependencies, you will need a PC running a 64-bit operating system. this 
can be linux, Mac, or Windows 10/11 (with x86_64 or AArch64 based architecture), with 4gb RAM or more.

**This is NLP software that runs exclusively on the CPU**, so this program will perform better the more CPU cores / RAM 
you have available.

This program uses around 350MB of RAM on startup, and will expand to use more as it is needed.

---

## Software Requirements

This software has been successfully compiled using `openjdk-23`, which can be found at https://jdk.java.net/23/.
It has not been tested with other java development kit versions.



### Dependencies

This ZIP should contain all the binaries and packages needed, You will find a full list of dependencies and their 
download links below.



#### Apache Tika Dependencies

The following classes are required to build this project:

- `tika-app-3.1.0.jar`
- `tika-parser-nlp-package-3.1.0.jar`

Apache Tika dependencies can be obtained from here: https://tika.apache.org/download.html



#### Apache OpenNLP Dependencies
  - `opennlp-en-ud-ewt-lemmas-1.2-2.5.0.bin`
  - `opennlp-en-ud-ewt-pos-1.2-2.5.0.bin`
  - `opennlp-en-ud-ewt-sentence-1.2-2.5.0.bin`
  - `opennlp-en-ud-ewt-tokens-1.2-2.5.0.bin`

Apache OpenNLP model binaries can be obtained from here: https://opennlp.apache.org/models.html



---

## Before Starting
Make sure you have at least one ZIP archive available that contains a bunch of CV's. These can be `.doc`,`.docx`,`.
pdf`, or `.txt`. Remove any duplicate writings from the ZIP file before you try to import it into a corpus.

## Using the Software

When starting the software, you will be given a menu with two options:

1. Load an Existing Corpus
2. Create a New Corpus

Enter a Number to choose an option, or use `q` to quit at any time.

---

### Load an Existing Corpus

This function lets you resume the use of an existing corpus instead of creating a new one every time you run the 
program. Corpora are stored in binary format, you can find an example corpus at `./data/corpus.dat` if you do not 
want to create your own, but we would recommend you create a new corpus if this is your first time using the software.

From here you will be asked for the path to your existing corpus, from which it will be loaded, and you will be 
taken to the next menu automatically.

### Create a New Corpus

It's time to start fresh and build a Corpus of your own! From here you will be asked to provide a path to save the 
corpus to, then you will be required to import a ZIP file containing your "writings" from which you would like to 
build this new corpus from.

Once your "writings" are successfully parsed and tokenized, you will be taken to the next menu automatically.

---

## Main Menu

The Main Menu offers 3 options:
1. Find a Candidate
2. Upload Resumes
3. Find a Candidate for a Random Job Offer

---

### 1. Find a Candidate
This option allows you to type in an offer for a job. We would recommend you put as much detail into the job offer 
as possible so that the software has lots of tensors to work from.

Once you have published your job offer, you should receive a list of the top 10 most recommended documents, highest 
scoring first. Each line contains both the name of the archive the file is from, the local path to the file, and its 
actual score.

`#position, [achive_name.zip][/path/to/file.pdf]: score`

```
#1: [archive.zip][data/data/CONSULTANT/26167298.pdf]: 81.61
#2: [archive.zip][data/data/DIGITAL-MEDIA/80679862.pdf]: 79.84
#3: [archive.zip][data/data/PUBLIC-RELATIONS/25413261.pdf]: 74.46
#4: [archive.zip][data/data/DIGITAL-MEDIA/16536141.pdf]: 72.51
#5: [archive.zip][data/data/BUSINESS-DEVELOPMENT/12230301.pdf]: 72.34
#6: [archive.zip][data/data/SALES/15765660.pdf]: 71.15
#7: [archive.zip][data/data/PUBLIC-RELATIONS/19497420.pdf]: 70.76
#8: [archive.zip][data/data/ARTS/16887936.pdf]: 70.63
#9: [archive.zip][data/data/DIGITAL-MEDIA/29002596.pdf]: 70.40
#10: [archive.zip][data/data/INFORMATION-TECHNOLOGY/37242217.pdf]: 69.10
```
You can open the ZIP file and check the Resume from there, you will likely find it to be highly relevant to your 
search terms.


You will then be returned to the Main Menu

---

### 2. Upload Resumes
This function allows you to add to an existing corpus with more data. Provide the path to a zip file and watch as 
your writings get parsed and tokenized automatically into the currently loaded corpus. This corpus is then saved 
immediately after.

---

### 3. Find a Candidate for a Random Job Offer
This was initially a debugging tool that the author has decided to include as part of this build just to demonstrate 
the capability of its algorithm. Requires `./data/job_descriptions.dat` which is included in the package.

---
## Future Expansion
This software's accuracy could be greatly expanded with the implementation of Named Entity Recognition, as it would 
allow for further parsing and chunking of the tokens, enabling the decipherment of far greater contexts in each of 
the processed writings. 

Named Entity Recognition was initially implemented into this project, but was later removed for computational 
efficiency. (Running NER on all imported documents brings up the time to parse by a factor of two)

---

## References
Thanks to Future Mojo for his playlist on NLP (https://www.youtube.com/playlist?list=PLw3N0OFSAYSEC_XokEcX8uzJmEZSoNGuS)
It is with this resource that I was able to gain a much more in-depth understanding of what goes on under the hood. 
It was with this playlist that I learned how to implement the TF-IDF algorithm.

Other references used:

- https://docs.oracle.com/javase/8/docs/api/java/util/zip/ZipFile.html
- https://tika.apache.org/3.1.0/api/index.html
- https://opennlp.sourceforge.net/models-1.5/
- https://www.butte.edu/departments/cas/tipsheets/grammar/parts_of_speech.html
- https://www.geeksforgeeks.org/tesseract-ocr-with-java-with-examples/
- https://opennlp.apache.org/docs/1.8.0/manual/opennlp.html

