package com.caregrid.entity;

import com.caregrid.tenant.TenantContext;
import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@MappedSuperclass
@Getter
@Setter
public abstract class TenantScopedEntity {

    @Column(name = "tenant_id",nullable = false,updatable = false)
    private Long tenantId;
    @PrePersist
    public void stampedTenantId(){
        if(this.tenantId==null&& TenantContext.getTenantId()!=null){
            this.tenantId=TenantContext.getTenantId();
        }
    }
}
