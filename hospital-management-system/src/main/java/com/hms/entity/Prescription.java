
package com.hms.entity;

import java.time.LocalDate;

import jakarta.persistence.*;

@Entity
@Table(name = "prescriptions")
public class Prescription {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String doctorName;

	@Column(nullable = false)
	private String patientName;

	@Column(nullable = false)
	private String medicineName;

	@Column(nullable = false)
	private String dosage;

	@Column(nullable = false)
	private String frequency;

	@Column(nullable = false)
	private String duration;

	@Column(length = 1000)
	private String instructions;

	@Column(nullable = false)
	private LocalDate prescribedDate;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "appointment_id", nullable = false)
	private Appointment appointment;

	public Prescription() {
	}

	public Long getId() {
		return id;
	}

	public String getDoctorName() {
		return doctorName;
	}

	public void setDoctorName(String doctorName) {
		this.doctorName = doctorName;
	}

	public String getPatientName() {
		return patientName;
	}

	public void setPatientName(String patientName) {
		this.patientName = patientName;
	}

	public String getMedicineName() {
		return medicineName;
	}

	public void setMedicineName(String medicineName) {
		this.medicineName = medicineName;
	}

	public String getDosage() {
		return dosage;
	}

	public void setDosage(String dosage) {
		this.dosage = dosage;
	}

	public String getFrequency() {
		return frequency;
	}

	public void setFrequency(String frequency) {
		this.frequency = frequency;
	}

	public String getDuration() {
		return duration;
	}

	public void setDuration(String duration) {
		this.duration = duration;
	}

	public String getInstructions() {
		return instructions;
	}

	public void setInstructions(String instructions) {
		this.instructions = instructions;
	}

	public LocalDate getPrescribedDate() {
		return prescribedDate;
	}

	public void setPrescribedDate(LocalDate prescribedDate) {
		this.prescribedDate = prescribedDate;
	}

	public Appointment getAppointment() {
		return appointment;
	}

	public void setAppointment(Appointment appointment) {
		this.appointment = appointment;
	}
}
