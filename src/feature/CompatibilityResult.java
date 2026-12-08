package feature;

import java.util.List;
import java.util.Objects;

/** 이름·생년월일 검사는 점수를 담는다. MBTI 검사는 점수를 null로 두고 좋은 점과 주의할 점을 담는다. */
public final class CompatibilityResult {
    private final Integer score;
    private final List<String> goodPoints;
    private final List<String> cautionPoints;

    public CompatibilityResult(Integer score, List<String> goodPoints, List<String> cautionPoints) {
        this.score = score;
        this.goodPoints = List.copyOf(Objects.requireNonNull(goodPoints));
        this.cautionPoints = List.copyOf(Objects.requireNonNull(cautionPoints));
    }

    public static CompatibilityResult forScore(int score) {
        return new CompatibilityResult(score, List.of(), List.of());
    }

    public static CompatibilityResult forDescription(List<String> goodPoints, List<String> cautionPoints) {
        return new CompatibilityResult(null, goodPoints, cautionPoints);
    }

    public Integer getScore() { return score; }
    public List<String> getGoodPoints() { return goodPoints; }
    public List<String> getCautionPoints() { return cautionPoints; }
}
