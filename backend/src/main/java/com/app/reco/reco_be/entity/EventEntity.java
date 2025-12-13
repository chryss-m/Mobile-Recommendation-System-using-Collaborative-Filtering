package com.app.reco.reco_be.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

//entity representing an event, extending base location entity
@Entity
@Table(
        name = "event",
        schema = "public",
        uniqueConstraints = @UniqueConstraint(name = "uk_event_source_source_id", columnNames = {"source", "source_id"}),
        indexes = {
                @Index(name = "idx_event_valid_until", columnList = "valid_until"),
                @Index(name = "idx_event_starts_at", columnList = "starts_at"),
                @Index(name = "idx_event_lat_lon", columnList = "lat, lon")
        }
)

public class EventEntity extends BaseLocationEntity {

    @Column(name = "starts_at")
    private OffsetDateTime startsAt;

    @Column(name = "ends_at")
    private OffsetDateTime endsAt;

    public EventEntity() {
        super();
    }

    public OffsetDateTime getStartsAt() { return startsAt; }
    public void setStartsAt(OffsetDateTime startsAt) { this.startsAt = startsAt; }

    public OffsetDateTime getEndsAt() { return endsAt; }
    public void setEndsAt(OffsetDateTime endsAt) { this.endsAt = endsAt; }
}
