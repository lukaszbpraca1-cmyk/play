package pl.play.app.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pl.play.app.entity.SMS;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.play.app.entity.SMSPhishingStatus;

import java.util.List;

@Repository
public interface SMSRepository extends JpaRepository<SMS, Long> {

    /**
     * Finds IDs of SMS messages with given status
     *
     * @param status The status to filter by
     * @param limit Maximum number of IDs to return
     * @return List of SMS IDs with the specified status
     */
    @Query("SELECT s.id FROM SMS s WHERE s.phishingStatus = :status ORDER BY s.id LIMIT :limit")
    List<Long> findIdsByPhishingStatus(@Param("status") SMSPhishingStatus status, @Param("limit") int limit);

}
