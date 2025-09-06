package kdquiz.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Embeddable
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class Ranking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long Id;

    @Column
    String nickname;

    @Column
    Long quizId;

    @Column
    int score;

    @Column
    int ranking;
}
