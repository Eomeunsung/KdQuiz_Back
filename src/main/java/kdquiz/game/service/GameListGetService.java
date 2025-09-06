package kdquiz.game.service;

import kdquiz.domain.Quiz;
import kdquiz.game.dto.GameListDto;
import kdquiz.game.dto.PageRequestDto;
import kdquiz.game.dto.PageResponseDto;
import kdquiz.quiz.repository.QuizRepository;
import lombok.extern.log4j.Log4j2;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Log4j2
@Service
public class GameListGetService {

    private final QuizRepository quizRepository;
    private final ModelMapper modelMapper;
    public GameListGetService(QuizRepository quizRepository, ModelMapper modelMapper) {
        this.quizRepository = quizRepository;
        this.modelMapper = modelMapper;
    }

//    @Transactional
//    public ResponseDto<List<GameListDto>> gameList(){
//        try{
//            List<Quiz> quizList = quizRepository.findAll();
//            List<GameListDto> gameListDto = new ArrayList<>();
//
//            for(Quiz quiz : quizList){
//                GameListDto game = new GameListDto();
//                game.setId(quiz.getId());
//                game.setTitle(quiz.getTitle());
//                gameListDto.add(game);
//            }
//            return ResponseDto.setSuccess("Q200", "게임 리스트 조회 성공", gameListDto);
//        }catch (Exception e){
//
//            return ResponseDto.setFailed("Q201", "게임 리스트 조회 실패");
//        }
//    }



//    @Transactional
//    public Page<Quiz> getList(PageRequestDto pageRequestDto){
//        Pageable pageable = PageRequest.of(pageRequestDto.getPage()-1,
//                pageRequestDto.getSize()
//                , Sort.by("created_at").descending());
//
//        Page<Quiz> quizPage = quizRepository.findAll(pageable);
//
//        List<Quiz> quizlist = quizPage.getContent();
//
//        long totalCount = quizPage.getTotalElements();
//        return new PageImpl<>(quizlist, pageable, totalCount);
//    }

    @Transactional
    public PageResponseDto<GameListDto> getList(PageRequestDto pageRequestDto) {
        System.out.println("Requested page: " + pageRequestDto.getPage());
        System.out.println("Requested size: " + pageRequestDto.getSize());

        Pageable pageable = PageRequest.of(pageRequestDto.getPage() - 1, pageRequestDto.getSize(), Sort.by("createdAt").descending());
        Page<Quiz> result = quizRepository.findAll(pageable);

        List<GameListDto> dtoList = result.getContent().stream()
                .map(quiz -> {
                    GameListDto dto = modelMapper.map(quiz, GameListDto.class);
                    // question 테이블의 이미지 URL을 dto에 설정
                    if (quiz.getQuestions() != null) {
                        dto.setFileUrl(quiz.getQuestions().get(0).getFileUrl());
                    }
                    return dto;
                })
                .collect(Collectors.toList());

        long totalCount = result.getTotalElements();

        PageResponseDto<GameListDto> responseDto = PageResponseDto.<GameListDto>withAll()
                .dtoList(dtoList)
                .pageRequestDto(pageRequestDto)
                .total(totalCount)
                .build();

        return responseDto;
    }

//    @Transactional
//    public PageResponseDto<GameListDto> getList(PageRequestDto pageRequestDto){
//        System.out.println("Requested page: " + pageRequestDto.getPage());
//        System.out.println("Requested size: " + pageRequestDto.getSize());
//        Pageable pageable = PageRequest.of(pageRequestDto.getPage()-1, pageRequestDto.getSize(), Sort.by("createdAt").descending());
//        Page<Quiz> result = quizRepository.findAll(pageable);
//        List<GameListDto> dtoList = result.getContent().stream()
//                .map(quiz -> modelMapper.map(quiz, GameListDto.class))
//                .collect(Collectors.toList());
//        log.info("resilt:  "+result);
//        long totalCount = result.getTotalElements();
//
//
//        PageResponseDto<GameListDto> responseDto =
//                PageResponseDto.<GameListDto>withAll()
//                        .dtoList(dtoList)
//                        .pageRequestDto(pageRequestDto)
//                        .total(totalCount)
//                        .build();
//        return responseDto;
//    }
}
