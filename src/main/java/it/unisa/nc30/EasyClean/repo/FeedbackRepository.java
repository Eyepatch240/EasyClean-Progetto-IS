package it.unisa.nc30.EasyClean.repo;

import it.unisa.nc30.EasyClean.model.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Integer> {
}
