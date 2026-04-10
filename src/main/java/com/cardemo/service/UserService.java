package com.cardemo.service;

import com.cardemo.common.CardDemoException;
import com.cardemo.model.SecUserData;
import com.cardemo.repository.SecUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Translates COUSR00C-03C (User List/Add/Update/Delete) logic.
 */
@Service
@Transactional
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final SecUserRepository secUserRepository;

    public UserService(SecUserRepository secUserRepository) {
        this.secUserRepository = secUserRepository;
    }

    public Optional<SecUserData> findById(String userId) {
        return secUserRepository.findById(userId);
    }

    public List<SecUserData> findAll() {
        return secUserRepository.findAll();
    }

    public List<SecUserData> findByType(String userType) {
        return secUserRepository.findBySecUsrType(userType);
    }

    /** COUSR01C - Add user */
    public SecUserData createUser(SecUserData user) {
        if (secUserRepository.existsById(user.getSecUsrId())) {
            throw new CardDemoException("DUPL", "USRSERV",
                    "User already exists: " + user.getSecUsrId());
        }
        log.info("Creating user: {}", user.getSecUsrId());
        return secUserRepository.save(user);
    }

    /** COUSR02C - Update user */
    public SecUserData updateUser(SecUserData user) {
        if (!secUserRepository.existsById(user.getSecUsrId())) {
            throw new CardDemoException("NFND", "USRSERV",
                    "User not found: " + user.getSecUsrId());
        }
        log.info("Updating user: {}", user.getSecUsrId());
        return secUserRepository.save(user);
    }

    /** COUSR03C - Delete user */
    public void deleteUser(String userId) {
        if (!secUserRepository.existsById(userId)) {
            throw new CardDemoException("NFND", "USRSERV",
                    "User not found for delete: " + userId);
        }
        log.info("Deleting user: {}", userId);
        secUserRepository.deleteById(userId);
    }
}
