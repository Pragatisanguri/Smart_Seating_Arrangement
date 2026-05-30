package com.exam.seating.model;

import jakarta.persistence.*;

/**
 * JPA Entity representing a student registered for an exam.
 * Each student becomes a node in the conflict graph.
 */
@Entity
@Table(name = "students")
public class Student {

    @Id
    @Column(length = 20)
    private String id;          // e.g. "S1", "S2"

    private String name;
    private String subject;     // e.g. "Math", "Physics"
    private String branch;      // e.g. "CSE", "ECE"
    private String risk;        // "low", "medium", "high"

    public Student() {}

    public Student(String id, String name, String subject, String branch, String risk) {
        this.id = id;
        this.name = name;
        this.subject = subject;
        this.branch = branch;
        this.risk = risk;
    }

    // ── Getters & Setters ──

    public String getId()      { return id; }
    public void setId(String id) { this.id = id; }

    public String getName()    { return name; }
    public void setName(String name) { this.name = name; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getBranch()  { return branch; }
    public void setBranch(String branch) { this.branch = branch; }

    public String getRisk()    { return risk; }
    public void setRisk(String risk) { this.risk = risk; }

    // ── Builder pattern ──

    public static StudentBuilder builder() { return new StudentBuilder(); }

    public static class StudentBuilder {
        private String id, name, subject, branch, risk;

        public StudentBuilder id(String id)           { this.id = id; return this; }
        public StudentBuilder name(String name)       { this.name = name; return this; }
        public StudentBuilder subject(String subject) { this.subject = subject; return this; }
        public StudentBuilder branch(String branch)   { this.branch = branch; return this; }
        public StudentBuilder risk(String risk)       { this.risk = risk; return this; }

        public Student build() {
            return new Student(id, name, subject, branch, risk);
        }
    }
}
