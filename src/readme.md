Some fundamental changes have had to be made to be able to fully implement a complete OpenNLP solution.

Each CV is first read with OCR

its text contents is then broken down into an array of sentence strings

its sentences are then tokenized and each token is labelled with its Position of Speech

tokens are then filtered by POSTag, removing stop words

remaining tokens are lemmatized

lemmatized string is then saved in a vocabulary table in the parent Resume and counted

I have had to implement TF-IDF scoring on the corpus vocabulary