package com.shipping.erp.repository;

import com.shipping.erp.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    List<Customer> findByStatus(String status);

    List<Customer> findByCountry(String country);

    Optional<Customer> findByEmail(String email);

    Optional<Customer> findByCompanyName(String companyName);

    @Query("SELECT c FROM Customer c WHERE c.companyName LIKE %:keyword% OR c.contactPerson LIKE %:keyword%")
    List<Customer> searchByKeyword(@Param("keyword") String keyword);

    @Query("SELECT c FROM Customer c WHERE c.status = 'active' ORDER BY c.companyName")
    List<Customer> findAllActiveCustomers();

}
