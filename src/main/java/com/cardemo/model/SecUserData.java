package com.cardemo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.Objects;

/**
 * Java translation of CSUSR01Y.cpy - Security user data (RECLN 80).
 */
@Entity
@Table(name = "SEC_USER")
public class SecUserData {

    /** SEC-USR-ID PIC X(08) */
    @Id
    @Column(name = "SEC_USR_ID", length = 8, nullable = false)
    @NotNull @Size(max = 8)
    private String secUsrId = "";

    /** SEC-USR-FNAME PIC X(20) */
    @Column(name = "SEC_USR_FNAME", length = 20)
    @Size(max = 20)
    private String secUsrFname = "";

    /** SEC-USR-LNAME PIC X(20) */
    @Column(name = "SEC_USR_LNAME", length = 20)
    @Size(max = 20)
    private String secUsrLname = "";

    /** SEC-USR-PWD PIC X(08) */
    @Column(name = "SEC_USR_PWD", length = 8)
    @Size(max = 8)
    private String secUsrPwd = "";

    /** SEC-USR-TYPE PIC X(01) */
    @Column(name = "SEC_USR_TYPE", length = 1)
    @Size(max = 1)
    private String secUsrType = "";

    public SecUserData() {}

    public String getSecUsrId() { return secUsrId; }
    public void setSecUsrId(String v) { this.secUsrId = v != null ? v : ""; }
    public String getSecUsrFname() { return secUsrFname; }
    public void setSecUsrFname(String v) { this.secUsrFname = v != null ? v : ""; }
    public String getSecUsrLname() { return secUsrLname; }
    public void setSecUsrLname(String v) { this.secUsrLname = v != null ? v : ""; }
    public String getSecUsrPwd() { return secUsrPwd; }
    public void setSecUsrPwd(String v) { this.secUsrPwd = v != null ? v : ""; }
    public String getSecUsrType() { return secUsrType; }
    public void setSecUsrType(String v) { this.secUsrType = v != null ? v : ""; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return Objects.equals(secUsrId, ((SecUserData) o).secUsrId);
    }

    @Override
    public int hashCode() { return Objects.hash(secUsrId); }
}
