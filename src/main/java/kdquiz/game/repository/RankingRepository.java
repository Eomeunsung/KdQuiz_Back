package kdquiz.game.repository;

import kdquiz.domain.Participant;
import kdquiz.domain.Ranking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;


public interface RankingRepository  extends JpaRepository<Ranking, Long> {
    Optional<Ranking> findByNicknameAndQuizId(String playId, Long quizId);
    List<Ranking> findByQuizIdOrderByScoreDesc(Long quizId);
    Optional<Ranking> findById(Long id);

}
