package classes;

import java.io.Serializable;

// https://www.kaggle.com/datasets/ravindrasinghrana/job-description-dataset?resource=download
// The following class is a copy of the descriptions for each column in the dataset, copied directly from the Data Card.
// This is the work of Ravender Singh Rana used under the License CC0: Public Domain
public class JobDescription implements Serializable {
    public String job_id; // A unique identifier for each job posting.
    public String experience; // The required or preferred years of experience for the job.
    public String qualifications; // The educational qualifications needed for the job.
    public String salary_range; // The range of salaries or compensation offered for the position.
    public String location; // The city or area where the job is located.
    public String country; // The country where the job is located.
    public String latitude; // The latitude coordinate of the job location.
    public String longitude; // The longitude coordinate of the job location.
    public String work_type; // The type of employment (e.g., full-time, part-time, contract).
    public String company_size; // The approximate size or scale of the hiring company.
    public String job_posting_date; // The date when the job posting was made public.
    public String preference; // Special preferences or requirements for applicants (e.g., Only Male or Only Female, or Both)
    public String contact_person; // The name of the contact person or recruiter for the job.
    public String contact; // Contact information for job inquiries.
    public String job_title; // The job title or position being advertised.
    public String role; // The role or category of the job (e.g., software developer, marketing manager).
    public String job_portal; // The platform or website where the job was posted.
    public String job_description; // A detailed description of the job responsibilities and requirements.
    public String benefits; // Information about benefits offered with the job (e.g., health insurance, retirement plans).
    public String skills; // The skills or qualifications required for the job.
    public String responsibilities; // Specific responsibilities and duties associated with the job.
    public String company_name; // The name of the hiring company.
    public String company_profile; // A brief overview of the company's background and mission.
    // we probably won't be using all of these in our final dataset, just wanted a good base class

    /**
     * The following class is a copy of the descriptions for each column in the dataset, copied directly from the
     * Data Card at https://www.kaggle.com/datasets/ravindrasinghrana/job-description-dataset. This is the work of
     * Ravender Singh Rana used under the License CC0: Public Domain
     * @param data The raw string set provided by the CSV parser
     */
    public JobDescription(String[] data) {
        this.job_id = data[0];
        this.experience = data[1];
        this.qualifications = data[2];
        this.salary_range = data[3];
        this.location = data[4];
        this.country = data[5];
        this.latitude = data[6];
        this.longitude = data[7];
        this.work_type = data[8];
        this.company_size = data[9];
        this.job_posting_date = data[10];
        this.preference = data[11];
        this.contact_person = data[12];
        this.contact = data[13];
        this.job_title = data[14];
        this.role = data[15];
        this.job_portal = data[16];
        this.job_description = data[17];
        this.benefits = data[18];
        this.skills = data[19];
        this.responsibilities = data[20];
        this.company_name = data[21];
        this.company_profile = data[22];
        // System.out.println("Job ID: " + this.job_id + " created.");
    }

    /**
     * Print out the job description nicely.
     */
    public void print() {
        Ui.println(" --- Job Description ---",false);
        Ui.println("Job Title: "+this.job_title,false);
        Ui.println("Role: "+this.role,false);
        Ui.println("Job Description: "+this.job_description,false);
        Ui.println("Skills: "+this.skills,false);
        Ui.println("Responsibilities: "+this.responsibilities,false);
        Ui.println(" --- End Job Description --- ",false);
    }
}
