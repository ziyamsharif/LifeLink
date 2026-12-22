package com.mycompany.emergencyblood.util;

import com.mycompany.emergencyblood.repository.BloodBankRepository;
import com.mycompany.emergencyblood.repository.UserRepository;
import com.mycompany.emergencyblood.service.DriveService;
import com.mycompany.emergencyblood.service.LocationService;
import com.mycompany.emergencyblood.service.MatchingService;
import com.mycompany.emergencyblood.service.NotificationService;
import com.mycompany.emergencyblood.service.RequestService;

// Simple shared state holder so notifications, requests, users, and inventory
// persist when switching accounts (logout -> login) during a session.
public class AppContext {
    public static final UserRepository USERS = new UserRepository();
    public static final RequestService REQUESTS = new RequestService();
    public static final DriveService DRIVES = new DriveService();
    public static final BloodBankRepository BANK = new BloodBankRepository();
    public static final NotificationService NOTIFICATIONS = new NotificationService();
    public static final LocationService LOCATIONS = new LocationService();
    public static final MatchingService MATCHING = new MatchingService();
}
