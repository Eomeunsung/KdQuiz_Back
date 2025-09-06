package kdquiz.game.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class RankDto {
    private Long playId;
    private String nickname;
    private int score;
    private int rank;
}
