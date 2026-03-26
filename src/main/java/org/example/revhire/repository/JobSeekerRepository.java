package org.example.revhire.repository;
import org.example.revhire.model.JobSeeker;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
@Repository
public interface JobSeekerRepository extends JpaRepository<JobSeeker, Long> {
}
