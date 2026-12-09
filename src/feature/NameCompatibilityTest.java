package feature;

// 두 이름을 각각 글자별 획수 배열로 바꾸고, 그 두 배열을 부모 클래스의 공통 점수 계산에 넘긴다.
public class NameCompatibilityTest extends CompatibilityTest {

    @Override
    public CompatibilityResult calculate(Person a, Person b) {
        int[] first = strokeCounts(a.getName());
        int[] second = strokeCounts(b.getName());
        return CompatibilityResult.forScore(calculateCompatibilityScore(first, second));
    }

    // 글자마다 초성·중성·종성의 획수 합을 구해 원래 글자 위치에 담는다.
    private int[] strokeCounts(String name) {
        int[] counts = new int[name.length()];
        for (int i = 0; i < counts.length; i++) {
            counts[i] = HangulStrokeCalculator.get_Namehuk(name.charAt(i));
        }
        return counts;
    }
}
