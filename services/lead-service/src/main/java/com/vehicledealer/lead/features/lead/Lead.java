package com.vehicledealer.lead.features.lead;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "leads", indexes = {
    @Index(name = "idx_lead_status", columnList = "status"),
    @Index(name = "idx_lead_created_at", columnList = "created_at"),
    @Index(name = "idx_lead_assigned_to", columnList = "assigned_to_id")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Lead {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String tenantId;
    
    @Column(nullable = false)
    private String firstName;
    
    @Column(nullable = false)
    private String lastName;
    
    @Column(unique = true, nullable = false)
    private String email;
    
    @Column(nullable = false)
    private String phone;
    
    @Column(name = "alternative_phone")
    private String alternativePhone;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private LeadStatus status = LeadStatus.NEW;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private LeadSource source = LeadSource.WEBSITE;
    
    @Column(columnDefinition = "TEXT")
    private String notes;
    

    @Column(name = "interested_vehicle_type")
    private String interestedVehicleType;
    
    @Column(name = "budget_min")
    private BigDecimal budgetMin;
    
    @Column(name = "budget_max")
    private BigDecimal budgetMax;
    
    @Column(name = "financing_needed")
    @Builder.Default
    private Boolean financingNeeded = false;

    @Column(name = "score")
    @Builder.Default
    private Integer score = 0;
    
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private LeadQualification qualification = LeadQualification.UNQUALIFIED;

    @Enumerated(EnumType.STRING)
    @Column(name = "temperature")
    @Builder.Default
    private LeadTemperature temperature = LeadTemperature.COLD;
    

    @Column(name = "assigned_to_id")
    private String assignedToId;
    
    @Column(name = "vehicle_id")
    private String vehicleId;
    

    @Column(name = "last_contact_date")
    private LocalDateTime lastContactDate;
    
    @Column(name = "next_followup_date")
    private LocalDateTime nextFollowupDate;
    
    @Column(name = "conversion_date")
    private LocalDateTime conversionDate;
    
    @ElementCollection
    @CollectionTable(name = "lead_tags", joinColumns = @JoinColumn(name = "lead_id"))
    @Column(name = "tag")
    @Builder.Default
    private Set<String> tags = new HashSet<>();
    

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @Column(name = "created_by")
    private String createdBy;
    
    @Column(name = "updated_by")
    private String updatedBy;
    
    @Version
    private Long version;
    

    public enum LeadStatus {
        NEW,
        CONTACTED,
        QUALIFIED,
        PROPOSAL_SENT,
        NEGOTIATION,
        WON,
        LOST,
        ARCHIVED
    }
    
    public enum LeadSource {
        WEBSITE,
        PHONE,
        EMAIL,
        WHATSAPP,
        FACEBOOK,
        INSTAGRAM,
        GOOGLE_ADS,
        REFERRAL,
        WALK_IN,
        OTHER
    }
    
    public enum LeadQualification {
        UNQUALIFIED,
        WORKING,
        QUALIFIED,
        HIGHLY_QUALIFIED
    }

    public enum LeadTemperature {
        COLD,
        WARM,
        HOT
    }
    

    public boolean isActive() {
        return status != LeadStatus.WON 
            && status != LeadStatus.LOST 
            && status != LeadStatus.ARCHIVED;
    }
    
    public boolean needsFollowup() {
        return nextFollowupDate != null 
            && nextFollowupDate.isBefore(LocalDateTime.now())
            && isActive();
    }
    
    public void addTag(String tag) {
        if (tags == null) {
            tags = new HashSet<>();
        }
        tags.add(tag.toLowerCase());
    }
    
    public void removeTag(String tag) {
        if (tags != null) {
            tags.remove(tag.toLowerCase());
        }
    }
}