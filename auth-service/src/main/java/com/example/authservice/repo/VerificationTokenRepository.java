package com.example.authservice.repo;

import com.example.authservice.entity.VerificationTokenDocument;
import org.springframework.data.couchbase.repository.CouchbaseRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VerificationTokenRepository
        extends CouchbaseRepository<VerificationTokenDocument, String> {

    Optional<VerificationTokenDocument> findByToken(String token);
}