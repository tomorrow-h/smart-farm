package com.api.smartfarm.repositories;

import com.api.smartfarm.entities.DeviceFeed;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;
import org.springframework.data.jpa.repository.Query;

public interface DeviceFeedRepository extends JpaRepository<DeviceFeed, String> {
    List<DeviceFeed> findByDeviceIdOrderByAdafruitFeedKeyAsc(String deviceId);

    @Query("select distinct f.adafruitGroupKey from DeviceFeed f")
    List<String> findDistinctGroupKeys();

    Optional<DeviceFeed> findByAdafruitGroupKeyAndAdafruitFeedKey(
            String adafruitGroupKey, String adafruitFeedKey);
}