package com.app.reco.reco_be.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.OffsetDateTime;
import java.util.UUID;

//entity for storing user request's/suggestion's tags
@Entity
@Table(
        name = "user_reco_log",
        schema = "public",
        indexes = {
                @Index(name = "idx_user_reco_user", columnList = "user_id"),
                @Index(name = "idx_user_reco_place", columnList = "place_id"),
                @Index(name = "idx_user_reco_event", columnList = "event_id"),
                @Index(name = "idx_user_reco_created_at", columnList = "created_at")
        }
)

public class UserRecoLogEntity {

    public UserRecoLogEntity() {}

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUserEntity user; //every log belongs to a user

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_id")
    private PlaceEntity place;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id")
    private EventEntity event;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "request_tags", columnDefinition = "text[]")
    private String[] requestTags;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "suggestion_tags", columnDefinition = "text[]")
    private String[] suggestionTags;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private OffsetDateTime createdAt;

    //getters--setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public AppUserEntity getUser() { return user; }
    public void setUser(AppUserEntity user) { this.user = user; }

    public PlaceEntity getPlace() { return place; }
    public void setPlace(PlaceEntity place) { this.place = place; }

    public EventEntity getEvent() { return event; }
    public void setEvent(EventEntity event) { this.event = event; }

    public String[] getRequestTags() { return requestTags; }
    public void setRequestTags(String[] requestTags) { this.requestTags = requestTags; }

    public String[] getSuggestionTags() { return suggestionTags; }
    public void setSuggestionTags(String[] suggestionTags) { this.suggestionTags = suggestionTags; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
