package com.bondx.persistence; import org.springframework.data.jpa.repository.JpaRepository; import java.util.UUID; public interface BondRepository extends JpaRepository<BondEntity,UUID>{}
