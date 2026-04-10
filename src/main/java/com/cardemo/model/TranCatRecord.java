package com.cardemo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.util.Objects;

/**
 * Java translation of CVTRA04Y.cpy - Transaction category type (RECLN 60).
 */
@Entity
@Table(name = "TRAN_CAT")
@IdClass(TranCatRecord.TranCatRecKey.class)
public class TranCatRecord {

    @Id
    @Column(name = "TRAN_TYPE_CD", length = 2)
    @Size(max = 2)
    private String tranTypeCd = "";

    @Id
    @Column(name = "TRAN_CAT_CD")
    private int tranCatCd;

    @Column(name = "TRAN_CAT_TYPE_DESC", length = 50)
    @Size(max = 50)
    private String tranCatTypeDesc = "";

    public TranCatRecord() {}

    public String getTranTypeCd() { return tranTypeCd; }
    public void setTranTypeCd(String v) { this.tranTypeCd = v != null ? v : ""; }
    public int getTranCatCd() { return tranCatCd; }
    public void setTranCatCd(int v) { this.tranCatCd = v; }
    public String getTranCatTypeDesc() { return tranCatTypeDesc; }
    public void setTranCatTypeDesc(String v) { this.tranCatTypeDesc = v != null ? v : ""; }

    public static class TranCatRecKey implements Serializable {
        private String tranTypeCd;
        private int tranCatCd;
        public TranCatRecKey() {}
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            TranCatRecKey k = (TranCatRecKey) o;
            return Objects.equals(tranTypeCd, k.tranTypeCd) && tranCatCd == k.tranCatCd;
        }
        @Override
        public int hashCode() { return Objects.hash(tranTypeCd, tranCatCd); }
    }
}
