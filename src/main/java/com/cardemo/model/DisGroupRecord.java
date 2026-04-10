package com.cardemo.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.io.Serializable;
import java.util.Objects;

/**
 * Java translation of CVTRA02Y.cpy - Disclosure group (RECLN 50).
 */
@Entity
@Table(name = "DIS_GROUP")
@IdClass(DisGroupRecord.DisGroupKey.class)
public class DisGroupRecord {

    @Id
    @Column(name = "DIS_ACCT_GROUP_ID", length = 10)
    private String disAcctGroupId = "";

    @Id
    @Column(name = "DIS_TRAN_TYPE_CD", length = 2)
    private String disTranTypeCd = "";

    @Id
    @Column(name = "DIS_TRAN_CAT_CD")
    private int disTranCatCd;

    @Column(name = "DIS_INT_RATE", precision = 6, scale = 2)
    private BigDecimal disIntRate = BigDecimal.ZERO;

    public DisGroupRecord() {}

    public String getDisAcctGroupId() { return disAcctGroupId; }
    public void setDisAcctGroupId(String v) { this.disAcctGroupId = v != null ? v : ""; }
    public String getDisTranTypeCd() { return disTranTypeCd; }
    public void setDisTranTypeCd(String v) { this.disTranTypeCd = v != null ? v : ""; }
    public int getDisTranCatCd() { return disTranCatCd; }
    public void setDisTranCatCd(int v) { this.disTranCatCd = v; }
    public BigDecimal getDisIntRate() { return disIntRate; }
    public void setDisIntRate(BigDecimal v) { this.disIntRate = v != null ? v : BigDecimal.ZERO; }

    public static class DisGroupKey implements Serializable {
        private String disAcctGroupId;
        private String disTranTypeCd;
        private int disTranCatCd;
        public DisGroupKey() {}
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            DisGroupKey k = (DisGroupKey) o;
            return Objects.equals(disAcctGroupId, k.disAcctGroupId)
                && Objects.equals(disTranTypeCd, k.disTranTypeCd)
                && disTranCatCd == k.disTranCatCd;
        }
        @Override
        public int hashCode() {
            return Objects.hash(disAcctGroupId, disTranTypeCd, disTranCatCd);
        }
    }
}
