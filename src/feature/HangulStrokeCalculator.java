package feature;

public class HangulStrokeCalculator {

    // 아래 세 표는 차례대로 초성·중성·종성의 획수다. 예를 들어 ‘가’는 각 표의 첫 값인 2 + 2 + 0으로 4획이다.
    protected static final int[] namehuk1 = {2, 4, 2, 3, 6, 5, 4, 4, 8, 2, 4, 1, 3, 6, 4, 3, 4, 4, 3};
    protected static final int[] namehuk2 = {2, 3, 3, 4, 2, 3, 3, 4, 2, 4, 5, 3, 3, 2, 4, 5, 3, 3, 1, 2, 1};
    protected static final int[] namehuk3 = {0, 2, 4, 4, 2, 5, 5, 3, 5, 7, 9, 9, 7, 9, 9, 8, 4, 4, 6, 2, 4, 1, 3, 4, 3, 4, 4, 3};

    public static int get_Namehuk(char n){
        int code = n - 44032; // 유니코드에서 ‘가’의 값은 44032이므로 ‘가’부터 몇 번째 음절인지 구한다.
        if (code<0 || code>11171){
            return 0; // ‘가’~‘힣’ 밖의 문자(예: ㄱ, A)는 획수 합에 0을 더한다.
        }

        // 완성형 한글은 초성 하나마다 중성 21개 × 종성 28가지가 반복된다.
        // 588로 나눈 몫이 초성 번호이고, 남은 범위를 28개씩 나누면 중성과 종성 번호가 나온다.
        // 종성 번호 0은 받침이 없는 경우이므로 세 번째 표의 첫 값은 0이다.
        int cho = code/588;
        int jung = (code%588)/28;
        int jong = code%28;

        return namehuk1[cho] + namehuk2[jung] + namehuk3[jong];
    }


}
