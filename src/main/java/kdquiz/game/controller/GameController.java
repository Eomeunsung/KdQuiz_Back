package kdquiz.game.controller;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import kdquiz.ResponseDto;
import kdquiz.game.dto.*;
import kdquiz.game.service.*;
import kdquiz.quiz.dto.Quiz.QuizGetDto;
import kdquiz.quiz.repository.QuizRepository;
import kdquiz.usersecurity.UserDetailsImpl;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/game")
@Log4j2
public class GameController {
//    @Autowired
//    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private GameCreateService gameCreateService;

    @Autowired
    private  GameDeleteService gameDelteService;

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    GameNicknameService gameNicknameService;

    @Autowired
    GamePlaySerivce gamePlaySerivce;

    @Autowired
    GameRankingService gameRankingService;

    @Autowired
    GameListGetService gameListGetService;

    @Autowired
    GameJoinService gameJoinService;

    @Autowired
    GameGetService gameGetService;


    @Operation(summary = "구현 NO!! 게임 핀 생성")
    @ApiResponses({
            @ApiResponse(responseCode = "G002", description = "게임 생성 성공"),
            @ApiResponse(responseCode = "G102", description = "사용자가 없음"),
            @ApiResponse(responseCode = "G202", description = "게임 생성 실패")
    })
    @MessageMapping("/createRoom")
    @SendTo("/topic/rooms")
    @GetMapping("/{quizId}")
    public ResponseEntity<ResponseDto<GameCreateDto>> gameGet(@PathVariable Long quizId, @AuthenticationPrincipal UserDetailsImpl userDetails){
        ResponseDto<GameCreateDto> responseDto = gameCreateService.GameGet(quizId, userDetails.getUsers());
        return new ResponseEntity<>(responseDto, HttpStatus.OK);

    }


    @Operation(summary = "닉넴임 생성")
    @PostMapping("/nickname/")
    public ResponseEntity<ResponseDto<Void>> nickName(@RequestBody GameNicknameDto gameNicknameDto){
        log.info("닉넴임~~~ "+gameNicknameDto.getNickname());
        ResponseDto<Void> responseDto = (ResponseDto<Void>) gameNicknameService.nickNameCreate(gameNicknameDto);
        return new ResponseEntity<>(responseDto, HttpStatus.OK);
    }

    @Operation(summary = "게임 참가")
    @PostMapping("/gameJoin/")
    public ResponseEntity<ResponseDto<QuizGetPlayDto>> gameJoin(@RequestBody GameJoinDto gameJoinDto){
        ResponseDto<QuizGetPlayDto> responseDto = gameJoinService.gameJoin(gameJoinDto);
        return new ResponseEntity<>(responseDto, HttpStatus.OK);
    }

    @Operation(summary = "토큰 없이 퀴즈 조회")
    @GetMapping("/gameQuiz/{quizId}")
    public ResponseEntity<ResponseDto<QuizGetDto>> quizGet(@PathVariable Long quizId){
        ResponseDto<QuizGetDto> responseDto = gameGetService.quizGet(quizId);
        return new ResponseEntity<>(responseDto, HttpStatus.OK);
    }

    @Operation(summary = "구현 NO!!게임 종료")
    @ApiResponses({
            @ApiResponse(responseCode = "G001", description = "게임 종료 성공"),
            @ApiResponse(responseCode = "G101", description = "게임 종료 실패")
    })
    @DeleteMapping("/{quizId}")
    public ResponseEntity<ResponseDto<Void>> gameDelete(@PathVariable Long quizId, @AuthenticationPrincipal UserDetailsImpl userDetails){
        ResponseDto<Void> responseDto = (ResponseDto<Void>) gameDelteService.GameDelete(quizId, userDetails.getUsers());
        return new ResponseEntity<>(responseDto, HttpStatus.OK);
    }

    @Operation(summary = " 구현 NO!! 정답 제출")
    @ApiResponses({
            @ApiResponse(responseCode = "A001", description = "정답"),
            @ApiResponse(responseCode = "A101", description = "오답")
    })
    @PostMapping("/answer/")
    public ResponseEntity<ResponseDto<Void>> answer(@RequestParam long questionId, @RequestParam long playerId, @RequestParam String answer){
        ResponseDto<Void> responseDto = (ResponseDto<Void>) gamePlaySerivce.Answer(questionId, playerId, answer);
        return new ResponseEntity<>(responseDto, HttpStatus.OK);
    }

    @Operation(summary = " 랭킹 조회")
    @GetMapping("/ranking/{quizId}")
    public ResponseEntity<ResponseDto<Void>> ranking(@PathVariable Long quizId){
        ResponseDto<Void> responseDto = (ResponseDto<Void>) gameRankingService.rank(quizId);
        return new ResponseEntity<>(responseDto, HttpStatus.OK);
    }

    @Operation(summary = " 랭킹 수정(점수 수정)")
    @PutMapping("/ranking/put/")
    public ResponseEntity<ResponseDto<Void>> rankingPut(@RequestBody RankPutDto rankPutDto){
        ResponseDto<Void> responseDto = (ResponseDto<Void>) gameRankingService.rankPut(rankPutDto);
        return new ResponseEntity<>(responseDto, HttpStatus.OK);
    }

//    @GetMapping("/game/list")
//    public ResponseEntity<ResponseDto<List<GameListDto>>> getList(){
//        ResponseDto<List<GameListDto>> responseDto = gameListGetService.gameList();
//        return new ResponseEntity<>(responseDto, HttpStatus.OK);
//    }
    @Operation(summary = " ex) http://localhost:8080/api/v1/game/list/?page=1&size=5 이면 1(page)페이지에 quiz 5(size)개 보여줌")
    @GetMapping("/list/")
    public PageResponseDto<GameListDto> list(PageRequestDto pageRequestDto){
        log.info("list.......... "+pageRequestDto);
        return gameListGetService.getList(pageRequestDto);
    }

}
