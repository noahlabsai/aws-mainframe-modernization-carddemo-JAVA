package com.cardemo.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.io.Serializable;
import java.util.Objects;

/**
 * Java translation of CVTRA01Y.cpy - Transaction category balance (RECLN 50).
 */
@Entity
@Table(name = "TRAN_CAT_BAL")
@IdClass(TranCatBalRecord.TranCatKey.class)
public class TranCatBalRecord {

    @Id
    @Column(name = "TRANCAT_ACCT_ID")
    private long trancatAcctId;

    @Id
    @Column(name = "TRANCAT_TYPE_CD", length = 2)
    private String trancatTypeCd = "";

    @Id
    @Column(name = "TRANCAT_CD")
    private int trancatCd;

    @Column(name = "TRAN_CAT_BAL", precision = 11, scale = 2)
    private BigDecimal tranCatBal = BigDecimal.ZERO;

    public TranCatBalRecord() {}

    public long getTrancatAcctId() { return trancatAcctId; }
    public void setTrancatAcctId(long v) { this.trancatAcctId = v; }
    public String getTrancatTypeCd() { return trancatTypeCd; }
    public void setTrancatTypeCd(String v) { this.trancatTypeCd = v != null ? v : ""; }
    public int getTrancatCd() { return trancatCd; }
    public void setTrancatCd(int v) { this.trancatCd = v; }
    public BigDecimal getTranCatBal() { return tranCatBal; }
    public void setTranCatBal(BigDecimal v) { this.tranCatBal = v != null ? v : BigDecimal.ZERO; }

    public static class TranCatKey implements Serializable {
        private long trancatAcctId;
        private String trancatTypeCd;
        private int trancatCd;

        public TranCatKey() {}

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            TranCatKey k = (TranCatKey) o;
            return trancatAcctId == k.trancatAcctId
                && Objects.equals(trancatTypeCd, k.trancatTypeCd)
                && trancatCd == k.trancatCd;
        }

        @Override
        public int hashCode() {
            return Objects.hash(trancatAcctId, trancatTypeCd, trancatCd);
        }
    }
}
