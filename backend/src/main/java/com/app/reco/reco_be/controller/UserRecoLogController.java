package com.app.reco.reco_be.controller;

import com.app.reco.reco_be.dto.UserRecoPlaceLogRequest;
import com.app.reco.reco_be.entity.AppUserEntity;
import com.app.reco.reco_be.entity.PlaceEntity;
import com.app.reco.reco_be.repo.AppUserRepository;
import com.app.reco.reco_be.repo.PlaceRepository;
import com.app.reco.reco_be.service.UserRecoLogService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/user-reco-log")
public class UserRecoLogController {

    private final UserRecoLogService userRecoLogService;
    private final PlaceRepository placeRepository;
    private final AppUserRepository userRepository;

    public UserRecoLogController(UserRecoLogService userRecoLogService, PlaceRepository placeRepository, AppUserRepository userRepository) {
        this.userRecoLogService = userRecoLogService;
        this.placeRepository = placeRepository;
        this.userRepository = userRepository;
    }


    @PostMapping("/place")
    public ResponseEntity<Void> logPlaceVisit(@RequestBody UserRecoPlaceLogRequest req) {

        if (req.userId() == null) {
            return ResponseEntity.badRequest().build();
        }
        if (req.placeId() == null || req.placeId().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        //Resolve the user from the database
        AppUserEntity user = userRepository.findById(req.userId()).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        //resolve the place from the database
        PlaceEntity place = resolvePlace(req.placeId());
        if (place == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        //convert request tags to array
        String[] requestTagsArr = (req.requestTags() != null)
                ? req.requestTags().toArray(new String[0])
                : new String[0];

        userRecoLogService.recordWentToPlace(user, place, requestTagsArr);

        return ResponseEntity.ok().build();
    }


    private PlaceEntity resolvePlace(String rawId) {

        try {
            UUID asUuid = UUID.fromString(rawId);
            return placeRepository.findById(asUuid).orElse(null);
        }
        catch (IllegalArgumentException ignore) {
        }

        int colon = rawId.indexOf(':');
        if (colon > 0 && colon < rawId.length() - 1) {
            String source = rawId.substring(0, colon);
            String sourceId = rawId.substring(colon + 1);

            return placeRepository.findBySourceAndSourceId(source, sourceId).orElse(null);
        }

        return placeRepository.findBySourceAndSourceId(null, rawId).orElse(null);
    }
}
