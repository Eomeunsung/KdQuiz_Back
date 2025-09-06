package kdquiz.game.service;

import kdquiz.ResponseDto;
import kdquiz.domain.Participant;
import kdquiz.game.dto.GameNicknameDto;
import kdquiz.game.repository.ParticipantsRepositroy;
import kdquiz.quiz.repository.QuizRepository;
import kdquiz.websocket.exception.BadRequestException;
import kdquiz.websocket.exception.NotFoundWaitRoomException;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
@Log4j2
@Service
public class GameNicknameService {
    @Autowired
    QuizRepository quizRepository;

    @Autowired
    ParticipantsRepositroy participantsRepositroy;

    public ResponseDto<?> nickNameCreate(GameNicknameDto gameNicknameDto) {
        try {
            log.info("닉넴임 "+gameNicknameDto.getNickname());
            String nickname = gameNicknameDto.getNickname();
            return ResponseDto.setSuccess("P001", "닉넴임 생성 성공", nickname);
        }
        catch (Exception e){
            return ResponseDto.setFailed("P101","닉넴임 생성 실패");
        }
    }

    public boolean isJoinRomm(Long quizId, Long userId){
        Optional<Participant> participant = participantsRepositroy.findByQuizIdAndId(quizId, userId);
        participant.orElseThrow(NotFoundWaitRoomException::new);
        if(!participant.isEmpty()){
            return true;
        }
        throw new BadRequestException();
    }
}
