package com.app.reco.reco_be.service;

import com.app.reco.reco_be.entity.AppUserEntity;
import com.app.reco.reco_be.entity.EventEntity;
import com.app.reco.reco_be.entity.PlaceEntity;
import com.app.reco.reco_be.entity.UserRecoLogEntity;
import com.app.reco.reco_be.repo.UserRecoLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserRecoLogService {

    private final UserRecoLogRepository userRecoLogRepository;

    public UserRecoLogService(UserRecoLogRepository userRecoLogRepository) {
        this.userRecoLogRepository = userRecoLogRepository;
    }

    @Transactional
    public UserRecoLogEntity recordWentToPlace(
            AppUserEntity user,
            PlaceEntity place,
            String[] requestTags) {

        UserRecoLogEntity log = new UserRecoLogEntity();
        log.setUser(user);
        log.setPlace(place);
        log.setEvent(null);
        log.setRequestTags(requestTags != null ? requestTags : new String[0]);
        log.setSuggestionTags(place.getTags() != null ? place.getTags() : new String[0]);

        return userRecoLogRepository.save(log);
    }

    @Transactional
    public UserRecoLogEntity recordWentToEvent(
            AppUserEntity user,
            EventEntity event,
            String[] requestTags) {

        UserRecoLogEntity log = new UserRecoLogEntity();
        log.setUser(user);
        log.setPlace(null);
        log.setEvent(event);
        log.setRequestTags(requestTags != null ? requestTags : new String[0]);
        log.setSuggestionTags(event.getTags() != null ? event.getTags() : new String[0]);

        return userRecoLogRepository.save(log);
    }
}
