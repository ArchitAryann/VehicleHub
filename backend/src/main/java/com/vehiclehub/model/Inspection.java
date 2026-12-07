package com.vehiclehub.model;

import com.vehiclehub.model.enums.InspectionType;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "inspections",
       uniqueConstraints = @UniqueConstraint(name = "uk_inspections_booking_type", columnNames = {"booking_id", "inspection_type"}),
       indexes = @Index(name = "idx_inspections_vehicle", columnList = "vehicle_id"))
public class Inspection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false, foreignKey = @ForeignKey(name = "fk_inspections_booking"))
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false, foreignKey = @ForeignKey(name = "fk_inspections_vehicle"))
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inspector_id", nullable = false, foreignKey = @ForeignKey(name = "fk_inspections_inspector"))
    private User inspector;

    @Enumerated(EnumType.STRING)
    @Column(name = "inspection_type", nullable = false, length = 20)
    private InspectionType inspectionType;

    @Column(name = "fuel_level", nullable = false, length = 40)
    private String fuelLevel;

    @Column(name = "odometer_reading", nullable = false)
    private Integer odometerReading;

    @Column(name = "exterior_condition", nullable = false, length = 255)
    private String exteriorCondition;

    @Column(name = "interior_condition", nullable = false, length = 255)
    private String interiorCondition;

    @Column(name = "damage_notes", length = 500)
    private String damageNotes;

    @Column(name = "extra_charges", nullable = false, precision = 10, scale = 2)
    private BigDecimal extraCharges = BigDecimal.ZERO;

    @Column(name = "inspected_at", nullable = false, updatable = false)
    private Instant inspectedAt;

    @PrePersist
    protected void onCreate() {
        this.inspectedAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Booking getBooking() { return booking; }
    public void setBooking(Booking booking) { this.booking = booking; }
    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }
    public User getInspector() { return inspector; }
    public void setInspector(User inspector) { this.inspector = inspector; }
    public InspectionType getInspectionType() { return inspectionType; }
    public void setInspectionType(InspectionType inspectionType) { this.inspectionType = inspectionType; }
    public String getFuelLevel() { return fuelLevel; }
    public void setFuelLevel(String fuelLevel) { this.fuelLevel = fuelLevel; }
    public Integer getOdometerReading() { return odometerReading; }
    public void setOdometerReading(Integer odometerReading) { this.odometerReading = odometerReading; }
    public String getExteriorCondition() { return exteriorCondition; }
    public void setExteriorCondition(String exteriorCondition) { this.exteriorCondition = exteriorCondition; }
    public String getInteriorCondition() { return interiorCondition; }
    public void setInteriorCondition(String interiorCondition) { this.interiorCondition = interiorCondition; }
    public String getDamageNotes() { return damageNotes; }
    public void setDamageNotes(String damageNotes) { this.damageNotes = damageNotes; }
    public BigDecimal getExtraCharges() { return extraCharges; }
    public void setExtraCharges(BigDecimal extraCharges) { this.extraCharges = extraCharges; }
    public Instant getInspectedAt() { return inspectedAt; }
    public void setInspectedAt(Instant inspectedAt) { this.inspectedAt = inspectedAt; }
}
