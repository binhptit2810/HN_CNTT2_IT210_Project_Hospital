 package com.attraction.hospitalproject.model;

import jakarta.persistence.*;

@Entity
@Table(name = "prescription_details")
public class PrescriptionDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "prescription_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_prescription_details_prescription"))
    private Prescription prescription;

    @ManyToOne(optional = false)
    @JoinColumn(name = "medicine_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_prescription_details_medicine"))
    private Medicine medicine;

    @Column(nullable = false)
    private Integer quantity;

    private String usageInstruction;

    public PrescriptionDetail() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Prescription getPrescription() {
        return prescription;
    }

    public void setPrescription(Prescription prescription) {
        this.prescription = prescription;
    }

    public Medicine getMedicine() {
        return medicine;
    }

    public void setMedicine(Medicine medicine) {
        this.medicine = medicine;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getUsageInstruction() {
        return usageInstruction;
    }

    public void setUsageInstruction(String usageInstruction) {
        this.usageInstruction = usageInstruction;
    }
}

