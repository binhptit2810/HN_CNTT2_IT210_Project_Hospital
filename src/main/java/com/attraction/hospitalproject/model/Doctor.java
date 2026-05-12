package com.attraction.hospitalproject.model;


import jakarta.persistence.*;

@Entity
@Table(name = "doctors")
public class Doctor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String fullName;
    private String specialty;

    @ManyToOne
    @JoinColumn(name = "specialty_id", foreignKey = @ForeignKey(name = "fk_doctor_specialty"))
    private Specialty specialtyEntity;

    @OneToOne(optional = false)
    @JoinColumn(name = "user_id", unique = true, nullable = false, foreignKey = @ForeignKey(name = "fk_doctor_user"))
    private User user;
    public Doctor(){

    }

    public Doctor( String fullName, String specialty, User user) {
        this.fullName = fullName;
        this.specialty = specialty;
        this.user = user;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    public Specialty getSpecialtyEntity() {
        return specialtyEntity;
    }

    public void setSpecialtyEntity(Specialty specialtyEntity) {
        this.specialtyEntity = specialtyEntity;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
