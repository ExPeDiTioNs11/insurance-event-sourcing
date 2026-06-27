package com.alimert.insurance.readmodel

import org.springframework.data.jpa.repository.JpaRepository

interface PolicyViewRepository : JpaRepository<PolicyView, String>

interface ClaimViewRepository : JpaRepository<ClaimView, String> {
    fun findByPolicyId(policyId: String): List<ClaimView>
}
