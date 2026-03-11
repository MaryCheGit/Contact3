package com.example.contact_manager.dao;

import com.example.contact_manager.model.Contact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface ContactRepository extends JpaRepository<Contact, Long> {
    
    @Modifying
    @Transactional
    @Query("UPDATE Contact c SET c.phoneNumber = :phoneNumber WHERE c.id = :id")
    int updatePhoneNumber(@Param("id") Long id, @Param("phoneNumber") String phoneNumber);
    
    @Modifying
    @Transactional
    @Query("UPDATE Contact c SET c.email = :email WHERE c.id = :id")
    int updateEmail(@Param("id") Long id, @Param("email") String email);
    
}