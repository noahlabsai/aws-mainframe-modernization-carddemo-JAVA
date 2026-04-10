package com.cardemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * CardDemo Java Application - Full translation of AWS Mainframe
 * Modernization CardDemo COBOL application.
 *
 * Original COBOL programs translated:
 *   Online (CICS): COSGN00C, COMEN01C, COADM01C, COACTUPC, COACTVWC,
 *                   COCRDLIC, COCRDSLC, COCRDUPC, COTRN00C, COTRN01C,
 *                   COTRN02C, COUSR00C-03C, CORPT00C, COBIL00C
 *   Batch:         CBACT01C-04C, CBTRN01C-03C, CBCUS01C, CBSTM03A/B
 */
@SpringBootApplication
@EnableScheduling
public class CardDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(CardDemoApplication.class, args);
    }
}
