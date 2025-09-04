package pl.play.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.play.app.entity.PhishingUrl;

@Repository
public interface PhishingUrlRepository extends JpaRepository<PhishingUrl, Long> {
    boolean existsByUrl(String url);
    boolean existsByDomain(String domain);
}
