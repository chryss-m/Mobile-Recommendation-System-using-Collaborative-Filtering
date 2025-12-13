package com.app.reco.reco_be.repo;

import com.app.reco.reco_be.entity.UserRecoLogEntity;
import com.app.reco.reco_be.entity.AppUserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.UUID;

public interface UserRecoLogRepository extends JpaRepository<UserRecoLogEntity, UUID> {

    List<UserRecoLogEntity> findByUser(AppUserEntity user);

    List<UserRecoLogEntity> findByUserAndPlaceIsNotNull(AppUserEntity user);


    @Query("""
           select distinct l.place.id
           from UserRecoLogEntity l
           where l.user.id = :userId
             and l.place is not null
           """)
    List<UUID> findVisitedPlaceIdsByUserId(@Param("userId") UUID userId);
}
