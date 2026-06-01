package com.catchdoll.server.dto.cert;

public class CertificationApplyCreateRequest {
    private Long goodsId;
    private Integer certificationType;
    private String inspectionVideoUrl;
    private String inspectionRequirements;

    public Long getGoodsId() {
        return goodsId;
    }

    public void setGoodsId(Long goodsId) {
        this.goodsId = goodsId;
    }

    public Integer getCertificationType() {
        return certificationType;
    }

    public void setCertificationType(Integer certificationType) {
        this.certificationType = certificationType;
    }

    public String getInspectionVideoUrl() {
        return inspectionVideoUrl;
    }

    public void setInspectionVideoUrl(String inspectionVideoUrl) {
        this.inspectionVideoUrl = inspectionVideoUrl;
    }

    public String getInspectionRequirements() {
        return inspectionRequirements;
    }

    public void setInspectionRequirements(String inspectionRequirements) {
        this.inspectionRequirements = inspectionRequirements;
    }
}
