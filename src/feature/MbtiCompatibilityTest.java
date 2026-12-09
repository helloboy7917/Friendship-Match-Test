package feature;

import java.util.Objects;

// 두 유형을 확인한 뒤 JSON에 있는 조합별 설명을 가져와 좋은 점과 주의할 점으로 반환한다.
public class MbtiCompatibilityTest extends CompatibilityTest {
    private final MbtiDataManager dataManager;

    public MbtiCompatibilityTest(MbtiDataManager dataManager) {
        this.dataManager = Objects.requireNonNull(dataManager);
    }

    @Override
    public CompatibilityResult calculate(Person a, Person b) {
        String first = MbtiDataManager.normalizeType(a.getMbti());
        String second = MbtiDataManager.normalizeType(b.getMbti());
        if (!dataManager.isValidType(first) || !dataManager.isValidType(second)) {
            throw new IllegalArgumentException("올바른 MBTI 유형을 입력해 주세요.");
        }
        // 두 유형을 알파벳순으로 이어 JSON의 조합 키를 만든다.
        // 예를 들어 INFP와 ESTJ는 어느 쪽을 먼저 입력해도 ESTJ-INFP 항목을 조회한다.
        String key = first.compareTo(second) <= 0 ? first + "-" + second : second + "-" + first;
        MbtiCompatibilityData.Combination combination = dataManager.getCombination(key);
        return CompatibilityResult.forDescription(combination.goodPoints, combination.cautionPoints);
    }
}
