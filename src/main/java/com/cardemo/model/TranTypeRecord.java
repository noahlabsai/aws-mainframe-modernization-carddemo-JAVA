package com.cardemo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import java.util.Objects;

/**
 * Java translation of CVTRA03Y.cpy - Transaction type (RECLN 60).
 */
@Entity
@Table(name = "TRAN_TYPE")
public class TranTypeRecord {

    @Id
    @Column(name = "TRAN_TYPE", length = 2, nullable = false)
    @Size(max = 2)
    private String tranType = "";

    @Column(name = "TRAN_TYPE_DESC", length = 50)
    @Size(max = 50)
    private String tranTypeDesc = "";

    public TranTypeRecord() {}

    public String getTranType() { return tranType; }
    public void setTranType(String v) { this.tranType = v != null ? v : ""; }
    public String getTranTypeDesc() { return tranTypeDesc; }
    public void setTranTypeDesc(String v) { this.tranTypeDesc = v != null ? v : ""; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return Objects.equals(tranType, ((TranTypeRecord) o).tranType);
    }

    @Override
    public int hashCode() { return Objects.hash(tranType); }
}
