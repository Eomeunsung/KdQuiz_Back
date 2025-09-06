package kdquiz.game.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class RankPutDto {
    private Long playId;
    private int score;
}
