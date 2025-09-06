package kdquiz.game.service;

import kdquiz.ResponseDto;
import kdquiz.domain.Choice;
import kdquiz.domain.Options;
import kdquiz.domain.Question;
import kdquiz.domain.Quiz;
import kdquiz.game.dto.QuizGetPlayDto;
import kdquiz.game.repository.RankingRepository;
import kdquiz.quiz.dto.Choice.ChoiceGetDto;
import kdquiz.quiz.dto.Option.OptionGetDto;
import kdquiz.quiz.dto.Question.QuestionGetDto;
import kdquiz.quiz.dto.Quiz.QuizGetDto;
import kdquiz.quiz.repository.ChoiceRepository;
import kdquiz.quiz.repository.QuestionRepository;
import kdquiz.quiz.repository.QuizRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class GameGetService {
    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final ChoiceRepository choiceRepository;
    private final RankingRepository rankingRepository;

    public GameGetService(QuizRepository quizRepository, QuestionRepository questionRepository, ChoiceRepository choiceRepository, RankingRepository rankingRepository) {
        this.quizRepository = quizRepository;
        this.questionRepository = questionRepository;
        this.choiceRepository = choiceRepository;
        this.rankingRepository = rankingRepository;
    }

    @Transactional
    public ResponseDto<QuizGetDto> quizGet(Long quizId){
        Optional<Quiz> quizOptional = quizRepository.findById(quizId);
        quizOptional.orElseThrow(()->new IllegalArgumentException("퀴즈 못 찾음"));
        try{
            Quiz quiz = quizOptional.get();
            // QuizGetDto 객체 생성 및 퀴즈 제목과 유형 설정
            QuizGetDto quizGetDto = new QuizGetDto();
            quizGetDto.setId(quiz.getId());
            quizGetDto.setTitle(quiz.getTitle());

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
            return ResponseDto.setSuccess("P001", "퀴즈 조회 성공", quizGetDto);
        }
        catch (Exception e){
            return ResponseDto.setFailed("P101","퀴즈 조회 실패");
        }
    }
}
