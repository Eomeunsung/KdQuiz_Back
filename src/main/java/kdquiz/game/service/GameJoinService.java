package kdquiz.game.service;

import kdquiz.ResponseDto;
import kdquiz.domain.*;
import kdquiz.game.dto.GameJoinDto;
import kdquiz.game.dto.QuizGetPlayDto;
import kdquiz.game.repository.ParticipantsRepositroy;
import kdquiz.game.repository.RankingRepository;
import kdquiz.quiz.dto.Choice.ChoiceGetDto;
import kdquiz.quiz.dto.Option.OptionGetDto;
import kdquiz.quiz.dto.Question.QuestionGetDto;
import kdquiz.quiz.repository.ChoiceRepository;
import kdquiz.quiz.repository.QuestionRepository;
import kdquiz.quiz.repository.QuizRepository;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Log4j2
@Service
public class GameJoinService {
    private final QuizRepository quizRepository;
    private final ParticipantsRepositroy participantsRepositroy;
    private final QuestionRepository questionRepository;
    private final ChoiceRepository choiceRepository;
    private final RankingRepository rankingRepository;

    public GameJoinService(QuizRepository quizRepository, ParticipantsRepositroy participantsRepositroy, QuestionRepository questionRepository, ChoiceRepository choiceRepository, RankingRepository rankingRepository) {
        this.quizRepository = quizRepository;
        this.participantsRepositroy = participantsRepositroy;
        this.questionRepository = questionRepository;
        this.choiceRepository = choiceRepository;
        this.rankingRepository = rankingRepository;
    }


    public ResponseDto<QuizGetPlayDto> gameJoin(GameJoinDto gameJoinDto){
        try {
            Long quizId = gameJoinDto.getQuizId();
            String nickname = gameJoinDto.getNickname();
            Optional<Quiz> quizOptional = quizRepository.findById(quizId);
            quizOptional.orElseThrow(()-> new IllegalArgumentException("게임을 못 찾음"));
            Ranking ranking = new Ranking();
            ranking.setNickname(nickname);
            ranking.setRanking(0);
            ranking.setScore(0);
            ranking.setQuizId(quizId);
            ranking = rankingRepository.save(ranking);


            if (ranking == null) {
                return ResponseDto.setFailed("P102", "랭킹 저장 실패");
            }
            log.info("랭킹 아이디:  "+ranking.getId());
            Long rankingId = ranking.getId();

            Quiz quiz = quizOptional.get();
            // QuizGetDto 객체 생성 및 퀴즈 제목과 유형 설정
            QuizGetPlayDto quizGetDto = new QuizGetPlayDto();
            quizGetDto.setId(quiz.getId());
            quizGetDto.setTitle(quiz.getTitle());
            quizGetDto.setPlayId(rankingId);

            // Quiz와 관련된 Questions 목록을 가져옵니다.
            List<Question> questionList = questionRepository.findByQuiz_Id(quiz.getId());
            List<QuestionGetDto> questionDtos = new ArrayList<>();

            for (Question question : questionList) {
                QuestionGetDto questionGetDto = new QuestionGetDto();
                questionGetDto.setId(question.getId());
                questionGetDto.setContent(question.getContent());
                questionGetDto.setOrd(question.getOrd());
                questionGetDto.setType(question.getType());
                questionGetDto.setShortAnswer(question.getShortAnswer());
                questionGetDto.setFileUrl(question.getFileUrl());

                // Options 정보를 QuestionGetDto에 추가
                Options options = question.getOptions();
                OptionGetDto optionGetDto = new OptionGetDto();
                optionGetDto.setId(options.getId());
                optionGetDto.setTime(options.getTime());
                optionGetDto.setUseHint(options.getUseHint());
                optionGetDto.setHintTime(options.getHintTime());
                optionGetDto.setHintContent(options.getHintContent());
                optionGetDto.setUseAiFeedback(options.getUseAiFeedback());
                optionGetDto.setAiQuestion(options.getAiQuestion());
                optionGetDto.setCommentary(options.getCommentary());
                optionGetDto.setScore(options.getScore());

                questionGetDto.setOptions(optionGetDto);

                // Choices 목록을 가져와서 QuestionGetDto에 추가
                List<Choice> choicesList = choiceRepository.findByQuestion_Id(question.getId());
                List<ChoiceGetDto> choiceDtos = new ArrayList<>();

                for (Choice choice : choicesList) {
                    ChoiceGetDto choiceGetDto = new ChoiceGetDto();
                    choiceGetDto.setId(choice.getId());
                    choiceGetDto.setContent(choice.getContent());
                    choiceGetDto.setIsCorrect(choice.getIsCorrect());
                    choiceGetDto.setShortAnswer(choice.getShortAnswer());
                    choiceDtos.add(choiceGetDto);
                }
                questionGetDto.setChoices(choiceDtos);

                questionDtos.add(questionGetDto);
            }

            quizGetDto.setQuestions(questionDtos);
            return ResponseDto.setSuccess("P001", "게임 참가 성공", quizGetDto);
        }catch (IllegalArgumentException e) {
            return ResponseDto.setFailed("P101", e.getMessage());
        }
        catch (Exception e){
            return ResponseDto.setFailed("P101","게임 참가 실패");
        }
    }
}
