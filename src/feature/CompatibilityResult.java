package feature;

import java.util.List;

/** 이름·생년월일 검사는 점수를 담는다. MBTI 검사는 점수를 null로 두고 좋은 점과 주의할 점을 담는다. */
public final class CompatibilityResult {
    private final Integer score;
    private final List<String> goodPoints;
    private final List<String> cautionPoints;

    public CompatibilityResult(Integer score, List<String> goodPoints, List<String> cautionPoints) {
        this.score = score;
        // 설명 목록을 수정할 수 없는 형태로 복사해, 원본 목록을 바꿔도 이미 만든 검사 결과는 유지된다.
        this.goodPoints = List.copyOf(goodPoints);
        this.cautionPoints = List.copyOf(cautionPoints);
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
