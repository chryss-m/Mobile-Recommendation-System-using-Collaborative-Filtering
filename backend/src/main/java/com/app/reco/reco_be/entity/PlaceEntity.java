package com.app.reco.reco_be.entity;

import jakarta.persistence.*;


//entity representing a place, extending base location entity
@Entity
@Table(
        name = "place",
        schema = "public",
        uniqueConstraints = @UniqueConstraint(name = "uk_place_source_source_id", columnNames = {"source", "source_id"}),
        indexes = {
                @Index(name = "idx_place_valid_until", columnList = "valid_until"),
                @Index(name = "idx_place_lat_lon", columnList = "lat, lon")
        }
)
public class PlaceEntity extends BaseLocationEntity {

    public PlaceEntity() {
        super();
    }
}
