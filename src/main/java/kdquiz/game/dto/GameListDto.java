package kdquiz.game.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class GameListDto {
    private Long id;
    private String title;
    private String fileUrl;
}
