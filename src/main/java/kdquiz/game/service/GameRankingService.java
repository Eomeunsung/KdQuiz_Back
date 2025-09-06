package kdquiz.game.service;

import jakarta.transaction.Transactional;
import kdquiz.ResponseDto;
import kdquiz.domain.Ranking;
import kdquiz.game.dto.RankDto;
import kdquiz.game.dto.RankPutDto;
import kdquiz.game.repository.ParticipantsRepositroy;
import kdquiz.game.repository.RankingRepository;
import kdquiz.quiz.repository.QuizRepository;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
@Log4j2
@Service
public class GameRankingService {
    @Autowired
    ParticipantsRepositroy participantsRepositroy;

    @Autowired
    QuizRepository quizRepository;

    @Autowired
    RankingRepository rankingRepository;


    @Transactional
    public ResponseDto<?> rank(long quizId) {
        try{
            List<Ranking> rankList = rankingRepository.findByQuizIdOrderByScoreDesc(quizId);
            if(rankList.isEmpty()){
                return ResponseDto.setFailed("R101", "순위정보 실패");
            }

            int ranks = 1;
            for(Ranking ranking : rankList){
                ranking.setRanking(ranks);
                ranks++;
                ranking = rankingRepository.save(ranking);
            }


            List<RankDto> rankDtoList = new ArrayList<>();
            for(Ranking ranking : rankList){
                RankDto rankDtos = new RankDto();
                rankDtos.setPlayId(ranking.getId());
                rankDtos.setNickname(ranking.getNickname());
                rankDtos.setScore(ranking.getScore());
                rankDtos.setRank(ranking.getRanking());
                rankDtoList.add(rankDtos);
            }
            return ResponseDto.setSuccess("R001", "순위정보", rankDtoList);
        }catch (Exception e){
            e.printStackTrace();
            return ResponseDto.setFailed("R101", "순위정보 실패");
        }
    }

    @Transactional
    public ResponseDto<?> rankPut(RankPutDto rankPutDto) {
        try{
            Long playId = rankPutDto.getPlayId();
            int score = rankPutDto.getScore();
            Optional<Ranking> rankingOptional = rankingRepository.findById(playId);
            rankingOptional.orElseThrow(()-> new IllegalArgumentException("사용자 못찾음"));
            Ranking ranking = rankingOptional.get();
            ranking.setScore(score);
            rankingRepository.save(ranking);
            return ResponseDto.setSuccess("R001", "점수 조회", score);
        }catch (Exception e){
            e.printStackTrace();
            return ResponseDto.setFailed("R101", "점수 조회 실패");
        }

    }
}
