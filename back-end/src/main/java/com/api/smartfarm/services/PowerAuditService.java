package com.api.smartfarm.services;

public interface PowerAuditService {

    public void record(String userId, String deviceId, String feedKey, String command);
}
