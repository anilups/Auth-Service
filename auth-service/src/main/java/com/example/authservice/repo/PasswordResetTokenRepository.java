package com.example.authservice.repo;

import com.example.authservice.entity.PasswordResetTokenDocument;
import org.springframework.data.couchbase.repository.CouchbaseRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PasswordResetTokenRepository
        extends CouchbaseRepository<PasswordResetTokenDocument, String> {

    Optional<PasswordResetTokenDocument> findByToken(String token);
}
