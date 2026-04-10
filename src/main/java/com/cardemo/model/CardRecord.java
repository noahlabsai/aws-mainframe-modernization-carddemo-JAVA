package com.cardemo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.Objects;

/**
 * Java translation of CVACT02Y.cpy - Card entity (RECLN 150).
 * Maps exactly to the COBOL CARD-RECORD data structure.
 */
@Entity
@Table(name = "CARD")
public class CardRecord {

    /** CARD-NUM PIC X(16) */
    @Id
    @Column(name = "CARD_NUM", length = 16, nullable = false)
    @NotNull
    @Size(max = 16)
    private String cardNum = "";

    /** CARD-ACCT-ID PIC 9(11) */
    @Column(name = "CARD_ACCT_ID", nullable = false)
    private long cardAcctId;

    /** CARD-CVV-CD PIC 9(03) */
    @Column(name = "CARD_CVV_CD")
    private int cardCvvCd;

    /** CARD-EMBOSSED-NAME PIC X(50) */
    @Column(name = "CARD_EMBOSSED_NAME", length = 50)
    @Size(max = 50)
    private String cardEmbossedName = "";

    /** CARD-EXPIRAION-DATE PIC X(10) - preserving original COBOL spelling */
    @Column(name = "CARD_EXPIRAION_DATE", length = 10)
    @Size(max = 10)
    private String cardExpiraionDate = "";

    /** CARD-ACTIVE-STATUS PIC X(01) */
    @Column(name = "CARD_ACTIVE_STATUS", length = 1)
    @Size(max = 1)
    private String cardActiveStatus = "";

    // FILLER PIC X(59) - not mapped, padding only

    public CardRecord() {}

    // --- Getters and Setters ---

    public String getCardNum() { return cardNum; }
    public void setCardNum(String cardNum) {
        this.cardNum = cardNum != null ? cardNum : "";
    }

    public long getCardAcctId() { return cardAcctId; }
    public void setCardAcctId(long cardAcctId) { this.cardAcctId = cardAcctId; }

    public int getCardCvvCd() { return cardCvvCd; }
    public void setCardCvvCd(int cardCvvCd) { this.cardCvvCd = cardCvvCd; }

    public String getCardEmbossedName() { return cardEmbossedName; }
    public void setCardEmbossedName(String cardEmbossedName) {
        this.cardEmbossedName = cardEmbossedName != null ? cardEmbossedName : "";
    }

    public String getCardExpiraionDate() { return cardExpiraionDate; }
    public void setCardExpiraionDate(String cardExpiraionDate) {
        this.cardExpiraionDate = cardExpiraionDate != null ? cardExpiraionDate : "";
    }

    public String getCardActiveStatus() { return cardActiveStatus; }
    public void setCardActiveStatus(String cardActiveStatus) {
        this.cardActiveStatus = cardActiveStatus != null ? cardActiveStatus : "";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CardRecord that = (CardRecord) o;
        return Objects.equals(cardNum, that.cardNum);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cardNum);
    }

    @Override
    public String toString() {
        return "CardRecord{" +
                "cardNum='" + cardNum + '\'' +
                ", cardAcctId=" + cardAcctId +
                ", cardCvvCd=" + cardCvvCd +
                ", cardEmbossedName='" + cardEmbossedName + '\'' +
                ", cardExpiraionDate='" + cardExpiraionDate + '\'' +
                ", cardActiveStatus='" + cardActiveStatus + '\'' +
                '}';
    }
}
