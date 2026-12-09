package feature;


import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

// 각 사람의 생년월일을 여덟 숫자로 풀어, 이름 궁합과 같은 방식으로 두 배열을 합쳐 점수를 구한다.
public class BirthCompatibilityTest extends CompatibilityTest {
    @Override
    public CompatibilityResult calculate(Person a, Person b) {
        if (a == null || b == null) throw new IllegalArgumentException("두 사람이 필요합니다.");
        int[] first = toDigits(a.getBirthDate());
        int[] second = toDigits(b.getBirthDate());
        return CompatibilityResult.forScore(calculateCompatibilityScore(first, second));
    }

    private int[] toDigits(LocalDate date) {
        if (date == null || date.getYear() < 1 || date.getYear() > 9999) {
            throw new IllegalArgumentException("생년월일은 0001년부터 9999년 사이여야 합니다.");
        }
        // 2007-03-15를 20070315로 바꾸면 월과 일 앞의 0도 한 자리로 보존된다.
        // 각 문자에서 문자 0의 코드값을 빼면 공통 점수 계산기에 전달할 정수 한 자리가 된다.
        String formatted = date.format(DateTimeFormatter.BASIC_ISO_DATE);
        return formatted.chars().map(character -> character - '0').toArray();
    }
}
