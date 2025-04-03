import org.json.simple.JSONArray;
import v2.Resume;

import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class ZipExtractor {
    // extract all the zip files related to path
    private final String path;
    private final String fileName = "ZipExtractorContents.json";
    private Hashtable<String, Resume> resumes = new Hashtable<>();
    //private Hashtable<String, InputStream> streams = new Hashtable();
    public void extract() throws IOException{
        String archiveName=this.path.substring(path.lastIndexOf("/")+1);
        ZipFile zipFile = new ZipFile(this.path);
        int lengthOfZipFile=zipFile.size();
        int counter = 0;
        Enumeration<? extends ZipEntry> entries = zipFile.entries();
        while (entries.hasMoreElements()) {
            ZipEntry entry = entries.nextElement();
            counter++;
            if (entry.isDirectory()) {
                continue;
            }
            String entryName = entry.getName();
            System.out.print("["+counter+"/"+lengthOfZipFile+"]"+" Extracting " + entryName + "\r");
            InputStream stream = zipFile.getInputStream(entry);
            Resume r = new Resume(archiveName, entryName, stream);
            stream.close();
            // TODO: Split up this extract process into multiple JSON files.
            this.resumes.put(entryName,r);

        }

    }
    public Hashtable<String, Resume> getResumes(){
        return this.resumes;
    }
    public int writeToFile() throws IOException {
        FileWriter myWriter = new FileWriter(this.fileName);
        JSONArray fileContents = new JSONArray();
        for(Resume r : this.resumes.values()) {
            fileContents.add(r.toJSON());
        }
        myWriter.write(fileContents.toJSONString());
        myWriter.close();
        return 0;
    }
    public ZipExtractor(String path) {
        // run extract as a separate entity
        String archiveName=path.substring(path.lastIndexOf("/")+1);
        this.path = path;
        // ZipExtractor ready to extract contents
        }

}
