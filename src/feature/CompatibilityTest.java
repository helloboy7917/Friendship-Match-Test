package feature;

import java.util.Arrays;

// 세 검사 모두 두 Person을 받아 CompatibilityResult를 돌려준다. 아래의 숫자 계산은 이름·생년월일 검사에서 함께 쓴다.
public abstract class CompatibilityTest {
    public abstract CompatibilityResult calculate(Person a, Person b);

    protected int calculateCompatibilityScore(int[] digitsA, int[] digitsB) {
        if (digitsA == null || digitsB == null || digitsA.length + digitsB.length < 2) {
            throw new IllegalArgumentException("계산하려면 숫자가 두 개 이상 필요합니다.");
        }
        // 처음 다른 위치의 숫자가 작은 배열을 먼저 둔다. 앞부분이 모두 같으면 짧은 배열이 먼저다.
        // 이렇게 시작 순서를 정해 두면 두 사람을 반대로 입력해도 같은 점수가 나온다.
        if (Arrays.compare(digitsA, digitsB) > 0) {
            int[] temp = digitsA;
            digitsA = digitsB;
            digitsB = temp;
        }
        // 두 배열에서 숫자를 하나씩 번갈아 꺼낸다. 한쪽이 짧으면 긴 쪽의 남은 숫자만 이어 붙인다.
        int[] digits = new int[digitsA.length + digitsB.length];
        int index = 0;
        for (int i = 0; i < Math.max(digitsA.length, digitsB.length); i++) {
            if (i < digitsA.length) digits[index++] = digitsA[i];
            if (i < digitsB.length) digits[index++] = digitsB[i];
        }
        // 예를 들어 [1, 3, 2, 4]는 [4, 5, 6], 다시 [9, 1]이 되어 91점이다.
        // 각 줄은 이전 줄보다 한 칸 짧다. 왼쪽부터 덮어쓰면 오른쪽 이웃은 아직 이전 줄의 값이다.
        for (int length = digits.length; length > 2; length--) {
            for (int i = 0; i < length - 1; i++) {
                // 예를 들어 8 + 7 = 15이면 % 10으로 일의 자리 5만 다음 줄에 남긴다.
                digits[i] = (digits[i] + digits[i + 1]) % 10;
            }
        }
        return digits[0] * 10 + digits[1];
    }
}
