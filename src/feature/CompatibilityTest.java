package feature;

import java.util.Arrays;

public abstract class CompatibilityTest {
    public abstract CompatibilityResult calculate(Person a, Person b);

    protected int calculateCompatibilityScore(int[] digitsA, int[] digitsB) {
        if (digitsA == null || digitsB == null || digitsA.length + digitsB.length < 2) {
            throw new IllegalArgumentException("계산하려면 숫자가 두 개 이상 필요합니다.");
        }
        // 숫자 배열을 사전순으로 배치하면 입력 순서와 상관없이 같은 점수가 나온다.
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
                digits[i] = (digits[i] + digits[i + 1]) % 10;
            }
        }
        return digits[0] * 10 + digits[1];
    }
}
