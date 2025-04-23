
## Changes
The `WorkableDoc` class has been split and renamed to `Resume` and `ResumeInstance`
- `Resume` is the parent class which is serializable and holds a frequency table for each lemma
- `ResumeInstance` represents an instance of the `Resume` class with associated methods from WorkableDoc.


The `DocScore` class has been split and renamed to `Corpus` and `CorpusInstance`

- `Corpus` is a parent class which is serializable and holds a set of `Resume` objects as well as the 
  lemma-tf-idf table for the entire set.
- `CorpusInstance` represents an instance of `Corpus` with its associated query/update functions

Some fundamental changes have had to be made to be able to fully implement a complete OpenNLP solution.

Each CV is first read with OCR

its text contents is then broken down into an array of sentence strings

its sentences are then tokenized and each token is labelled with its Position of Speech

tokens are then filtered by POSTag, removing stop words

remaining tokens are lemmatized

lemmatized string is then saved in a vocabulary table in the parent Resume and counted

I have had to implement TF-IDF scoring on the corpusInstance vocabulary

https://www.markdownguide.org/cheat-sheet/

## Incoming Parameters

Clients are provided with a Main Menu

- Upload a File (Resume)
  - Extra options for whether to upload one file or a full zip file
  - pick the file type here, so the correct method can be used
  - Uploading a file includes it in the current corpusInstance and it may be referenced to in future suggestions.
- Query the Language Model
  - Provide a Job Offer
  - Pick a random Job Offer

### Querying the Language Model

This implementation of the software includes a customised document parsing method, enabling the model to be queried 
with a job offer. it will respond with the most suitable Document it can find out of its corpusInstance.

It does this by tokenizing, filtering, then lemmatizing every remaining token from the provided string, and 
comparing it to the frequency of each lemma, precompiled from the index of Resumes in the existing 
corpusInstance which is then brought to a base 10 logarithm (The Term Frequency).

We then compare this value to a normalized(log 10) inverse of the count of documents that contain the token (Inverse 
Document Frequency), then multiply these values giving us a TF-IDF value for each token.

Finally, we multiply this TF-IDF score by the lemma frequency from within the Resume, giving us a distinct score per 
CV for its similarity in context to the original provided sentence.

Any tokens not found within the given Sentence are not awarded any points.


