package com.cardemo.service;

import com.cardemo.common.*;
import com.cardemo.cpy.COCOM01Y;
import com.cardemo.model.SecUserData;
import com.cardemo.repository.SecUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Java translation of COSGN00C.CBL - Signon screen logic.
 * Translates all PROCEDURE DIVISION paragraphs exactly.
 */
@Service
public class SignonService {

    private static final Logger log = LoggerFactory.getLogger(SignonService.class);
    private static final String PGM_NAME = "COSGN00C";
    private static final String TRAN_ID = "CC00";

    private final SecUserRepository secUserRepository;

    public SignonService(SecUserRepository secUserRepository) {
        this.secUserRepository = secUserRepository;
    }

    /**
     * Result of sign-on attempt - replaces COBOL screen output + COMMAREA.
     */
    public static class SignonResult {
        private boolean success;
        private String message = "";
        private String nextProgram = "";
        private COCOM01Y commArea;

        public boolean isSuccess() { return success; }
        public void setSuccess(boolean v) { this.success = v; }
        public String getMessage() { return message; }
        public void setMessage(String v) { this.message = v; }
        public String getNextProgram() { return nextProgram; }
        public void setNextProgram(String v) { this.nextProgram = v; }
        public COCOM01Y getCommArea() { return commArea; }
        public void setCommArea(COCOM01Y v) { this.commArea = v; }
    }

    /**
     * PROCESS-ENTER-KEY paragraph translation.
     * Validates user ID and password, reads security file.
     */
    public SignonResult processSignOn(String userId, String password) {
        SignonResult result = new SignonResult();
        COCOM01Y commArea = new COCOM01Y();
        result.setCommArea(commArea);

        // Validate inputs - exact COBOL logic
        if (userId == null || userId.trim().isEmpty()) {
            result.setSuccess(false);
            result.setMessage("Please enter User ID ...");
            return result;
        }

        if (password == null || password.trim().isEmpty()) {
            result.setSuccess(false);
            result.setMessage("Please enter Password ...");
            return result;
        }

        // MOVE FUNCTION UPPER-CASE
        String upperUserId = userId.toUpperCase().trim();
        String upperPassword = password.toUpperCase().trim();

        // READ-USER-SEC-FILE paragraph
        return readUserSecFile(upperUserId, upperPassword, commArea);
    }

    /**
     * READ-USER-SEC-FILE paragraph translation.
     * EXEC CICS READ DATASET(WS-USRSEC-FILE) ...
     */
    private SignonResult readUserSecFile(String userId, String password,
                                         COCOM01Y commArea) {
        SignonResult result = new SignonResult();
        result.setCommArea(commArea);

        try {
            Optional<SecUserData> userOpt = secUserRepository.findBySecUsrId(userId);

            if (userOpt.isPresent()) {
                // WHEN 0 (record found)
                SecUserData user = userOpt.get();

                if (user.getSecUsrPwd().trim().equals(password)) {
                    // Password matches
                    commArea.setCdemoFromTranid(TRAN_ID);
                    commArea.setCdemoFromProgram(PGM_NAME);
                    commArea.setCdemoUserId(userId);
                    commArea.setCdemoUserType(user.getSecUsrType());
                    commArea.setCdemoPgmReenter(false);

                    // CDEMO-USRTYP-ADMIN check
                    if ("A".equals(user.getSecUsrType().trim())) {
                        result.setNextProgram("COADM01C");
                    } else {
                        result.setNextProgram("COMEN01C");
                    }

                    result.setSuccess(true);
                    result.setMessage("");
                    log.info("User {} signed on successfully", userId);
                } else {
                    // Wrong password
                    result.setSuccess(false);
                    result.setMessage("Wrong Password. Try again ...");
                    log.warn("Failed sign-on attempt for user {}", userId);
                }
            } else {
                // WHEN 13 (record not found)
                result.setSuccess(false);
                result.setMessage("User not found. Try again ...");
                log.warn("Sign-on attempt for non-existent user {}", userId);
            }
        } catch (Exception e) {
            // WHEN OTHER
            result.setSuccess(false);
            result.setMessage("Unable to verify the User ...");
            log.error("Error reading user security file for {}", userId, e);
        }

        return result;
    }
}
