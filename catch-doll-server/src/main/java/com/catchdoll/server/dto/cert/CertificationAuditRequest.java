package com.catchdoll.server.dto.cert;

public class CertificationAuditRequest {
    private Boolean approved;
    private String remark;
    private String certificationLabel;

    public Boolean getApproved() {
        return approved;
    }

    public void setApproved(Boolean approved) {
        this.approved = approved;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getCertificationLabel() {
        return certificationLabel;
    }

    public void setCertificationLabel(String certificationLabel) {
        this.certificationLabel = certificationLabel;
    }
}
