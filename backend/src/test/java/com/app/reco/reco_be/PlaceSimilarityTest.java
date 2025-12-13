package com.app.reco.reco_be;

import com.app.reco.reco_be.util.PlaceSimilarity;
import org.junit.jupiter.api.Test;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class PlaceSimilarityTest {

    @Test
    void j_similarity_1() {
        UUID u1 = UUID.randomUUID();
        UUID u2 = UUID.randomUUID();

        Set<UUID> a = Set.of(u1, u2);
        Set<UUID> b = Set.of(u1, u2);

        double sim = PlaceSimilarity.jaccard(a, b);

        assertThat(sim).isEqualTo(1.0);
    }

    @Test
    void j_similarity_2() {
        UUID u1 = UUID.randomUUID();
        UUID u2 = UUID.randomUUID();
        UUID u3 = UUID.randomUUID();

        Set<UUID> a = Set.of(u1);
        Set<UUID> b = Set.of(u2, u3);

        double sim = PlaceSimilarity.jaccard(a, b);

        assertThat(sim).isEqualTo(0.0);
    }

    @Test
    void j_similarity_3() {
        UUID u1 = UUID.randomUUID();
        UUID u2 = UUID.randomUUID();
        UUID u3 = UUID.randomUUID();

        Set<UUID> a = Set.of(u1, u2);
        Set<UUID> b = Set.of(u1, u3);

        double sim = PlaceSimilarity.jaccard(a, b);

        assertThat(sim).isEqualTo(1.0 / 3.0);
    }

    @Test
    void j_similarity_4() {
        UUID u1 = UUID.randomUUID();

        Set<UUID> a = Set.of(u1);
        Set<UUID> empty = Set.of();

        assertThat(PlaceSimilarity.jaccard(null, a)).isEqualTo(0.0);
        assertThat(PlaceSimilarity.jaccard(a, null)).isEqualTo(0.0);
        assertThat(PlaceSimilarity.jaccard(empty, a)).isEqualTo(0.0);
        assertThat(PlaceSimilarity.jaccard(a, empty)).isEqualTo(0.0);
    }
}
