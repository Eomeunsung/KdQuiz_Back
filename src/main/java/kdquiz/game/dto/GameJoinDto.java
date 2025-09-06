package kdquiz.game.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class GameJoinDto {
    private Long quizId;
    private String nickname;

}
