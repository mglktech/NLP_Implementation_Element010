package classes.jobs;

import classes.base.Ui;

import java.sql.Date;

public record r_Post(int id,Date postDate,
                     Preference preference,
                     Range experience,
                     Qualification qualification,
                     Range salary,
                     City city,
                     WorkType wt,
                     Role role,
                     Portal portal,
                     Company company){
  public void print() {
    Ui.println(String.format("Post ID: %s",this.id));
    Ui.println(String.format("Post Date: %s",postDate));
    Ui.println(String.format("Preference: %s",preference.getData()));
    Ui.println(String.format("Experience Range: %s years",
        experience.toString()));
    Ui.println(String.format("Qualification: %s",
        qualification.getData()));
    Ui.println(String.format("Salary: %s",
        salary.toString()));
    Ui.println(String.format("City: %s",city.getName()));
    Ui.println(String.format("Country: %s",city.getCountryName()));
    Ui.println(String.format("Work Type: %s",wt.getData()));
    Ui.println(String.format("Title: %s",role.getTitleName()));
    Ui.println(String.format("Role: %s",role.getName()));
    Ui.println(String.format("Skills: %s",role.getSkills()));
    Ui.println(String.format("Description: %s",role.getDescription()));
    Ui.println(String.format("Responsibilities: %s",role.getResponsibilities()));
    Ui.println(String.format("Portal: %s",portal.toString()));
    Ui.println(String.format("Company: %s",company.toString()));

  }
};
