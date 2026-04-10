package com.cardemo.cpy;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.Objects;

/**
 * Java translation of CVACT02Y.cpy
 * Data-structure for card entity (RECLN 150)
 * 01 CARD-RECORD
 */
@Entity
@Table(name = "CARD")
public class CVACT02Y {

    /** 05 CARD-NUM PIC X(16) */
    @Id
    @Column(name = "CARD_NUM", length = 16, nullable = false)
    @NotNull @Size(max = 16)
    private String cardNum = "";

    /** 05 CARD-ACCT-ID PIC 9(11) */
    @Column(name = "CARD_ACCT_ID", nullable = false)
    private long cardAcctId;

    /** 05 CARD-CVV-CD PIC 9(03) */
    @Column(name = "CARD_CVV_CD")
    private int cardCvvCd;

    /** 05 CARD-EMBOSSED-NAME PIC X(50) */
    @Column(name = "CARD_EMBOSSED_NAME", length = 50)
    @Size(max = 50)
    private String cardEmbossedName = "";

    /** 05 CARD-EXPIRAION-DATE PIC X(10) */
    @Column(name = "CARD_EXPIRAION_DATE", length = 10)
    @Size(max = 10)
    private String cardExpiraionDate = "";

    /** 05 CARD-ACTIVE-STATUS PIC X(01) */
    @Column(name = "CARD_ACTIVE_STATUS", length = 1)
    @Size(max = 1)
    private String cardActiveStatus = "";

    /** 05 FILLER PIC X(59) - not mapped */

    public CVACT02Y() {}

    // --- Getters and Setters ---
    public String getCardNum() { return cardNum; }
    public void setCardNum(String v) { this.cardNum = v != null ? v : ""; }

    public long getCardAcctId() { return cardAcctId; }
    public void setCardAcctId(long v) { this.cardAcctId = v; }

    public int getCardCvvCd() { return cardCvvCd; }
    public void setCardCvvCd(int v) { this.cardCvvCd = v; }

    public String getCardEmbossedName() { return cardEmbossedName; }
    public void setCardEmbossedName(String v) { this.cardEmbossedName = v != null ? v : ""; }

    public String getCardExpiraionDate() { return cardExpiraionDate; }
    public void setCardExpiraionDate(String v) { this.cardExpiraionDate = v != null ? v : ""; }

    public String getCardActiveStatus() { return cardActiveStatus; }
    public void setCardActiveStatus(String v) { this.cardActiveStatus = v != null ? v : ""; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CVACT02Y that)) return false;
        return Objects.equals(cardNum, that.cardNum);
    }

    @Override
    public int hashCode() { return Objects.hash(cardNum); }

    @Override
    public String toString() {
        return "CVACT02Y{cardNum='" + cardNum + "', acctId=" + cardAcctId + "}";
    }
}
