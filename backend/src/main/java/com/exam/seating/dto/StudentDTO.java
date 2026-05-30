package com.exam.seating.dto;

/**
 * DTO for transferring student data between layers.
 */
public class StudentDTO {
    private String id;
    private String name;
    private String subject;
    private String branch;
    private String risk;
    private Integer colorId;

    public StudentDTO() {}

    public StudentDTO(String id, String name, String subject, String branch, String risk, Integer colorId) {
        this.id = id;
        this.name = name;
        this.subject = subject;
        this.branch = branch;
        this.risk = risk;
        this.colorId = colorId;
    }

    public String getId()        { return id; }
    public void setId(String id) { this.id = id; }

    public String getName()          { return name; }
    public void setName(String name) { this.name = name; }

    public String getSubject()             { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getBranch()            { return branch; }
    public void setBranch(String branch) { this.branch = branch; }

    public String getRisk()          { return risk; }
    public void setRisk(String risk) { this.risk = risk; }

    public Integer getColorId()              { return colorId; }
    public void setColorId(Integer colorId)  { this.colorId = colorId; }

    public static StudentDTOBuilder builder() { return new StudentDTOBuilder(); }

    public static class StudentDTOBuilder {
        private String id, name, subject, branch, risk;
        private Integer colorId;

        public StudentDTOBuilder id(String id)           { this.id = id; return this; }
        public StudentDTOBuilder name(String name)       { this.name = name; return this; }
        public StudentDTOBuilder subject(String subject) { this.subject = subject; return this; }
        public StudentDTOBuilder branch(String branch)   { this.branch = branch; return this; }
        public StudentDTOBuilder risk(String risk)       { this.risk = risk; return this; }
        public StudentDTOBuilder colorId(Integer colorId){ this.colorId = colorId; return this; }

        public StudentDTO build() {
            return new StudentDTO(id, name, subject, branch, risk, colorId);
        }
    }
}
