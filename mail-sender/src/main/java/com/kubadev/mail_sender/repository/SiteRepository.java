package com.kubadev.mail_sender.repository;

import com.kubadev.mail_sender.model.Site;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SiteRepository extends JpaRepository<Site, Long> {

    Optional<Site> findBySiteId(String site);

}
